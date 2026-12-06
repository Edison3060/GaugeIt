package io.muzoo.ssc.gaugeit.ingest;

import io.muzoo.ssc.gaugeit.domain.MetricValue;
import io.muzoo.ssc.gaugeit.domain.MttrMetrics;
import io.muzoo.ssc.gaugeit.domain.PostureSnapshot;
import io.muzoo.ssc.gaugeit.domain.TicketTrendMetrics;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.HexFormat;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.core.StreamReadConstraints;
import tools.jackson.core.StreamReadFeature;
import tools.jackson.core.json.JsonFactory;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/** Strictly private synthetic fixture adapter; not a PatchIt production contract or HTTP importer. */
@Component
public final class PatchItMetricsParser {
    public static final int MAX_BYTES = 8192;
    public static final int MAX_EXPORT_BYTES = 262_144;
    private static final int MAX_NESTING_DEPTH = 4;
    private static final Pattern ID = Pattern.compile("[A-Za-z0-9_-]{1,64}");
    private static final Pattern EXPORT_SNAPSHOT_ID = Pattern.compile("[A-Za-z0-9_.:-]{1,128}");
    private static final Pattern UTC = Pattern.compile("\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}Z");
    private static final Pattern FLEX_UTC = Pattern.compile("\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}(?:\\.\\d{1,9})?Z");
    private static final long MAX_SAFE_INTEGER = 9_007_199_254_740_991L;
    private static final Set<String> ROOT = Set.of("schemaVersion", "sourceApp", "synthetic",
        "snapshotId", "tenantId", "periodStartUtc", "periodEndUtc", "sourceCutoffUtc",
        "population", "provenance");
    private static final Set<String> TREND_ROOT = Stream.concat(ROOT.stream(), Stream.of("tickets"))
        .collect(Collectors.toUnmodifiableSet());
    private static final Set<String> TICKETS = Set.of("methodId", "populationAtCutoff",
        "openAtCutoff", "verifiedResolvedInWindow", "slaEvaluatedAtCutoff", "slaBreachedAtCutoff");
    private static final Set<String> TICKETS_WITH_MTTR = Stream.concat(TICKETS.stream(), Stream.of("mttr"))
        .collect(Collectors.toUnmodifiableSet());
    private static final Set<String> MTTR = Set.of("methodId", "cohortId", "policyRevision",
        "totalResolutionSeconds", "resolvedTickets");
    private static final Set<String> POP = Set.of("methodId", "eligibleAssets", "affectedAssets", "excludedAssets");
    private static final JsonMapper STRICT_JSON = JsonMapper.builder(JsonFactory.builder()
        .streamReadConstraints(StreamReadConstraints.builder().maxNestingDepth(MAX_NESTING_DEPTH).build())
        .build())
        .enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION)
        .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS).build();
    private static final JsonMapper EXPORT_JSON = JsonMapper.builder(JsonFactory.builder()
        .streamReadConstraints(StreamReadConstraints.builder().maxNestingDepth(8).build())
        .build())
        .enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION)
        .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS).build();

    public record Parsed(PostureSnapshot snapshot, String sourceTenantId, int sourceBytes) { }

    public record SeverityBreakdown(long critical, long high, long medium, long low, long info) { }

    public record ParsedPatchItExport(PostureSnapshot snapshot, SeverityBreakdown severity,
                                      long riskAccepted, long reopenedInPeriod, int sourceBytes) { }

    public boolean isPatchItExport(byte[] originalBytes) {
        if (originalBytes == null || originalBytes.length == 0 || originalBytes.length > MAX_EXPORT_BYTES) {
            return false;
        }
        try {
            JsonNode root = EXPORT_JSON.readTree(originalBytes);
            return root != null && root.isObject()
                && PostureSnapshot.PATCHIT_EXPORT_VERSION.equals(root.path("schemaVersion").asString(""));
        } catch (JacksonException ignored) {
            return false;
        }
    }

    public ParsedPatchItExport parsePatchItExport(byte[] originalBytes, UUID localTenant) {
        Objects.requireNonNull(localTenant, "localTenant");
        if (originalBytes == null || originalBytes.length == 0 || originalBytes.length > MAX_EXPORT_BYTES) {
            throw invalid("INVALID_SIZE");
        }
        JsonNode root;
        try {
            root = EXPORT_JSON.readTree(originalBytes);
        } catch (JacksonException ex) {
            throw invalid("INVALID_JSON");
        }
        if (root == null || !root.isObject()) throw invalid("INVALID_FIELDS");
        if (!PostureSnapshot.PATCHIT_EXPORT_VERSION.equals(root.path("schemaVersion").asString(""))) {
            throw invalid("UNKNOWN_VERSION");
        }
        JsonNode provenance = root.get("provenance");
        if (provenance == null || !provenance.isObject()
            || !"PatchIt".equals(provenance.path("sourceApp").asString(""))) {
            throw invalid("INVALID_SOURCE");
        }
        String snapshotId = root.path("snapshotId").asString("");
        if (!EXPORT_SNAPSHOT_ID.matcher(snapshotId).matches()) {
            throw invalid("INVALID_ID");
        }
        JsonNode period = root.get("period");
        if (period == null || !period.isObject()) throw invalid("INVALID_WINDOW");
        Instant start = flexUtc(period.get("startUtc"));
        Instant end = flexUtc(period.get("endExclusiveUtc"));
        Instant cutoff = flexUtc(root.get("sourceCutoffUtc"));
        if (!start.isBefore(end)) throw invalid("INVALID_WINDOW");
        if (cutoff.isBefore(start)) throw invalid("INVALID_CUTOFF");

        JsonNode denominator = root.get("denominator");
        JsonNode exclusions = root.get("exclusions");
        JsonNode summary = root.get("summary");
        if (denominator == null || !denominator.isObject()
            || exclusions == null || !exclusions.isObject()
            || summary == null || !summary.isObject()) {
            throw invalid("INVALID_FIELDS");
        }
        long eligibleAssets = nonNegCount(denominator, "eligibleAssets");
        long eligibleTickets = nonNegCount(denominator, "eligibleTickets");
        long excludedAssets = nonNegCount(exclusions, "unenrolledAssets")
            + nonNegCount(exclusions, "retiredAssets");
        long affectedAssets = nonNegCount(summary, "exposedAssetsAtCutoff");
        if (affectedAssets > eligibleAssets) throw invalid("INVALID_COUNTS");

        long openTickets = nonNegCount(summary, "openTicketsAtCutoff");
        long verifiedClosed = nonNegCount(summary, "verifiedClosedInPeriod");
        long reopened = nonNegCount(summary, "reopenedInPeriod");
        long slaBreaches = nonNegCount(summary, "observedSlaBreachesInPeriod");
        long unknownDue = nonNegCount(summary, "unknownDueAtCutoff");
        long riskAccepted = nonNegCount(summary, "riskAcceptedAtCutoff");
        long slaEvaluated = Math.max(slaBreaches, Math.max(0L, eligibleTickets - unknownDue));

        JsonNode bySev = summary.get("openBySeverity");
        long critical = bySev != null && bySev.isObject() ? nonNegCount(bySev, "CRITICAL") : 0L;
        long high = bySev != null && bySev.isObject() ? nonNegCount(bySev, "HIGH") : 0L;
        long medium = bySev != null && bySev.isObject() ? nonNegCount(bySev, "MEDIUM") : 0L;
        long low = bySev != null && bySev.isObject() ? nonNegCount(bySev, "LOW") : 0L;
        long info = bySev != null && bySev.isObject() ? nonNegCount(bySev, "INFO") : 0L;

        String methodology = root.path("methodology").asString("patchit-posture-metrics/0");
        if (methodology.isBlank() || methodology.length() > 128) methodology = "patchit-posture-metrics/0";
        String assurance = provenance.path("assurance").asString("UNSIGNED_PREVIEW");
        if (assurance.isBlank() || assurance.length() > 128) assurance = "UNSIGNED_PREVIEW";

        MttrMetrics mttr = null;
        JsonNode meanNode = summary.get("meanVerifiedRemediationSeconds");
        if (meanNode != null && !meanNode.isNull() && meanNode.isIntegralNumber() && verifiedClosed > 0) {
            long meanSecs = meanNode.longValue();
            if (meanSecs >= 0 && verifiedClosed <= MAX_SAFE_INTEGER / Math.max(1L, meanSecs)) {
                mttr = new MttrMetrics("synthetic-import-to-verified-v1", "synthetic-all-verified-v1",
                    "synthetic-policy-v1", meanSecs * verifiedClosed, verifiedClosed);
            }
        }
        long ticketPop = Math.max(eligibleTickets, Math.max(openTickets, Math.max(verifiedClosed, slaEvaluated)));
        TicketTrendMetrics tickets = new TicketTrendMetrics(
            ticketPop, openTickets, verifiedClosed, slaEvaluated, slaBreaches, mttr);

        String digest;
        try {
            digest = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(originalBytes));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 unavailable", ex);
        }

        PostureSnapshot snapshot = new PostureSnapshot(
            localTenant, snapshotId, "PatchIt", PostureSnapshot.PATCHIT_EXPORT_VERSION,
            assurance, digest, start, end, cutoff, "UTC",
            new MetricValue(methodology, eligibleAssets, affectedAssets, excludedAssets),
            null, tickets);
        return new ParsedPatchItExport(snapshot, new SeverityBreakdown(critical, high, medium, low, info),
            riskAccepted, reopened, originalBytes.length);
    }

    private static Instant flexUtc(JsonNode node) {
        if (node == null || !node.isString()) throw invalid("INVALID_UTC");
        String value = node.asString();
        if (!FLEX_UTC.matcher(value).matches()) throw invalid("INVALID_UTC");
        try {
            return Instant.parse(value);
        } catch (DateTimeParseException ex) {
            throw invalid("INVALID_UTC");
        }
    }

    private static long nonNegCount(JsonNode node, String field) {
        JsonNode child = node.get(field);
        if (child == null || child.isNull()) return 0L;
        if (!child.isIntegralNumber() || !child.canConvertToLong()) throw invalid("INVALID_COUNTS");
        long val = child.longValue();
        if (val < 0 || val > MAX_SAFE_INTEGER) throw invalid("INVALID_COUNTS");
        return val;
    }

    public Parsed parse(byte[] originalBytes, UUID localTenant, String provisionedSourceTenant) {
        Objects.requireNonNull(localTenant, "localTenant");
        if (originalBytes == null || originalBytes.length == 0 || originalBytes.length > MAX_BYTES) {
            throw invalid("INVALID_SIZE");
        }
        if (provisionedSourceTenant == null || !ID.matcher(provisionedSourceTenant).matches()) {
            throw invalid("TENANT_MISMATCH");
        }
        JsonNode root;
        try {
            root = STRICT_JSON.readTree(originalBytes);
        } catch (JacksonException ex) {
            throw invalid("INVALID_JSON");
        }
        JsonNode versionNode = root != null && root.isObject() ? root.get("schemaVersion") : null;
        String declaredVersion = versionNode != null && versionNode.isTextual() ? versionNode.textValue() : null;
        boolean hasMttr = PostureSnapshot.PROVISIONAL_MTTR_VERSION.equals(declaredVersion);
        boolean trend = hasMttr || PostureSnapshot.PROVISIONAL_TREND_VERSION.equals(declaredVersion);
        exactFields(root, trend ? TREND_ROOT : ROOT);
        String version = text(root, "schemaVersion", "UNKNOWN_VERSION");
        if (!trend && !PostureSnapshot.PROVISIONAL_VERSION.equals(version)) {
            throw invalid("UNKNOWN_VERSION");
        }
        if (!"PatchIt-mock".equals(text(root, "sourceApp", "INVALID_SOURCE"))
            || root.get("synthetic") == null || !root.get("synthetic").isBoolean()
            || !root.get("synthetic").booleanValue()) {
            throw invalid("NON_SYNTHETIC_SOURCE");
        }
        String id = identifier(root, "snapshotId", "INVALID_ID");
        String sourceTenant = identifier(root, "tenantId", "INVALID_ID");
        if (!sourceTenant.equals(provisionedSourceTenant)) throw invalid("TENANT_MISMATCH");
        Instant start = utc(root, "periodStartUtc");
        Instant end = utc(root, "periodEndUtc");
        Instant cutoff = utc(root, "sourceCutoffUtc");
        if (!start.isBefore(end)) throw invalid("INVALID_WINDOW");
        if (cutoff.isBefore(start)) throw invalid("INVALID_CUTOFF");
        JsonNode population = root.get("population");
        exactFields(population, POP);
        if (!MetricValue.PROVISIONAL_METHOD.equals(text(population, "methodId", "UNKNOWN_METHOD"))) {
            throw invalid("UNKNOWN_METHOD");
        }
        long eligible = count(population, "eligibleAssets");
        long affected = count(population, "affectedAssets");
        long excluded = count(population, "excludedAssets");
        if (affected > eligible) throw invalid("INVALID_COUNTS");
        TicketTrendMetrics tickets = trend ? ticketMetrics(root.get("tickets"), hasMttr) : null;
        JsonNode provenance = root.get("provenance");
        exactFields(provenance, Set.of("producerRevision"));
        String revision = identifier(provenance, "producerRevision", "INVALID_PROVENANCE");
        String digest;
        try {
            digest = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(originalBytes));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 unavailable", ex);
        }
        var snapshot = new PostureSnapshot(localTenant, id, "PatchIt-mock",
            version, revision, digest, start, end, cutoff,
            "UTC", new MetricValue(MetricValue.PROVISIONAL_METHOD, eligible, affected, excluded), null, tickets);
        return new Parsed(snapshot, sourceTenant, originalBytes.length);
    }

    private static TicketTrendMetrics ticketMetrics(JsonNode node, boolean hasMttr) {
        exactFields(node, hasMttr ? TICKETS_WITH_MTTR : TICKETS);
        if (!TicketTrendMetrics.METHOD.equals(text(node, "methodId", "UNKNOWN_METHOD"))) {
            throw invalid("UNKNOWN_METHOD");
        }
        return new TicketTrendMetrics(count(node, "populationAtCutoff"), count(node, "openAtCutoff"),
            count(node, "verifiedResolvedInWindow"), count(node, "slaEvaluatedAtCutoff"),
            count(node, "slaBreachedAtCutoff"),
            hasMttr ? mttrMetrics(node.get("mttr")) : null);
    }

    private static MttrMetrics mttrMetrics(JsonNode node) {
        exactFields(node, MTTR);
        return new MttrMetrics(text(node, "methodId", "UNKNOWN_METHOD"), text(node, "cohortId", "UNKNOWN_METHOD"),
            text(node, "policyRevision", "UNKNOWN_METHOD"), count(node, "totalResolutionSeconds"),
            count(node, "resolvedTickets"));
    }

    private static void exactFields(JsonNode value, Set<String> required) {
        if (value == null || !value.isObject()) throw invalid("INVALID_FIELDS");
        if (value.size() != required.size()) throw invalid("INVALID_FIELDS");
        for (String field : required) {
            if (value.get(field) == null) throw invalid("INVALID_FIELDS");
        }
    }

    private static String text(JsonNode node, String key, String code) {
        JsonNode field = node.get(key);
        if (field == null || !field.isTextual()) throw invalid(code);
        return field.textValue();
    }

    private static String identifier(JsonNode node, String key, String code) {
        String value = text(node, key, code);
        if (!ID.matcher(value).matches()) throw invalid(code);
        return value;
    }

    private static Instant utc(JsonNode node, String key) {
        String literal = text(node, key, "INVALID_UTC");
        if (!UTC.matcher(literal).matches()) throw invalid("INVALID_UTC");
        try {
            Instant parsed = Instant.parse(literal);
            if (!literal.equals(parsed.toString())) throw invalid("INVALID_UTC");
            return parsed;
        } catch (DateTimeParseException ex) {
            throw invalid("INVALID_UTC");
        }
    }

    private static long count(JsonNode node, String field) {
        JsonNode value = node.get(field);
        if (value == null || !value.isIntegralNumber() || !value.canConvertToLong()) {
            throw invalid("INVALID_COUNTS");
        }
        long n = value.longValue();
        if (n < 0 || n > MAX_SAFE_INTEGER) throw invalid("INVALID_COUNTS");
        return n;
    }

    private static IllegalArgumentException invalid(String code) {
        return new IllegalArgumentException(code);
    }
}
