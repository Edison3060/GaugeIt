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
    private static final int MAX_NESTING_DEPTH = 4;
    private static final Pattern ID = Pattern.compile("[A-Za-z0-9_-]{1,64}");
    private static final Pattern UTC = Pattern.compile("\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}Z");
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

    public record Parsed(PostureSnapshot snapshot, String sourceTenantId, int sourceBytes) { }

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
