package io.muzoo.ssc.gaugeit.ingest;

import io.muzoo.ssc.gaugeit.service.MetricCalculationService;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;
import tools.jackson.core.JacksonException;
import tools.jackson.core.StreamReadFeature;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

public final class RemediationFixtureParser {
    private static final String VERSION = "gaugeit.remediation.fixture.1";
    private static final int MAX_BYTES = 8192;
    private static final long MAX_SAFE_INTEGER = 9_007_199_254_740_991L;
    private static final Pattern METHOD_ID = Pattern.compile("[A-Za-z0-9_-]{1,64}");
    private static final Set<String> ROOT_FIELDS = Set.of("schemaVersion", "synthetic", "tenantId",
        "periodStartUtc", "periodEndUtc", "sourceCutoffUtc", "mttr", "sla");
    private static final JsonMapper JSON = JsonMapper.builder()
        .enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION)
        .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS).build();

    public record Review(UUID tenantId, Instant periodStartUtc, Instant periodEndUtc,
        Instant sourceCutoffUtc, MetricCalculationService.Result metrics) {}

    private RemediationFixtureParser() {}

    public static Review review(byte[] fixture, UUID localTenant) {
        Objects.requireNonNull(localTenant);
        if (fixture == null || fixture.length == 0 || fixture.length > MAX_BYTES) {
            throw new IllegalArgumentException("INVALID_SIZE");
        }
        JsonNode root;
        try {
            root = JSON.readTree(fixture);
        } catch (JacksonException invalid) {
            throw new IllegalArgumentException("INVALID_JSON");
        }
        requireFields(root, ROOT_FIELDS);
        if (!VERSION.equals(root.get("schemaVersion").textValue())
                || !root.get("synthetic").isBoolean() || !root.get("synthetic").booleanValue()) {
            throw new IllegalArgumentException("UNSUPPORTED_FIXTURE");
        }
        if (!localTenant.toString().equals(root.get("tenantId").textValue())) {
            throw new IllegalArgumentException("TENANT_MISMATCH");
        }

        Instant start = utc(root.get("periodStartUtc"));
        Instant end = utc(root.get("periodEndUtc"));
        Instant cutoff = utc(root.get("sourceCutoffUtc"));
        if (!start.isBefore(end) || cutoff.isBefore(end)) {
            throw new IllegalArgumentException("INVALID_REPORTING_WINDOW");
        }

        JsonNode mttr = root.get("mttr");
        JsonNode sla = root.get("sla");
        requireFields(mttr, Set.of("methodId", "totalResolutionSeconds", "resolvedTickets"));
        requireFields(sla, Set.of("methodId", "breaches", "assessedTickets"));
        var input = new MetricCalculationService.Aggregates(
            method(mttr.get("methodId")), amount(mttr.get("totalResolutionSeconds")),
            amount(mttr.get("resolvedTickets")), method(sla.get("methodId")),
            amount(sla.get("breaches")), amount(sla.get("assessedTickets")));
        return new Review(localTenant, start, end, cutoff, MetricCalculationService.calculate(input));
    }

    private static void requireFields(JsonNode node, Set<String> fields) {
        if (node == null || !node.isObject() || node.size() != fields.size()
                || fields.stream().anyMatch(field -> node.get(field) == null)) {
            throw new IllegalArgumentException("INVALID_FIELDS");
        }
    }

    private static Instant utc(JsonNode node) {
        if (node.isTextual()) {
            try {
                Instant instant = Instant.parse(node.textValue());
                if (instant.getNano() == 0 && instant.toString().equals(node.textValue())) {
                    return instant;
                }
            } catch (DateTimeParseException invalid) {
                throw new IllegalArgumentException("INVALID_UTC");
            }
        }
        throw new IllegalArgumentException("INVALID_UTC");
    }

    private static String method(JsonNode node) {
        if (node.isNull()) return null;
        String id = node.textValue();
        if (id == null || !METHOD_ID.matcher(id).matches()) {
            throw new IllegalArgumentException("INVALID_METHOD_ID");
        }
        return id;
    }

    private static Long amount(JsonNode node) {
        if (node.isNull()) return null;
        if (!node.isIntegralNumber() || !node.canConvertToLong()
                || node.longValue() < 0 || node.longValue() > MAX_SAFE_INTEGER) {
            throw new IllegalArgumentException("INVALID_REMEDIATION_COUNTS");
        }
        return node.longValue();
    }
}
