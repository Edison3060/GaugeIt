package io.muzoo.ssc.gaugeit.ingest;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.HexFormat;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;
import tools.jackson.core.JacksonException;
import tools.jackson.core.StreamReadFeature;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

final class SyntheticMetricFixture {
    private static final int MAX_BYTES = 65_536;
    private static final long MAX_SAFE_INTEGER = 9_007_199_254_740_991L;
    private static final Pattern ID = Pattern.compile("[A-Za-z0-9_-]{1,64}");
    private static final JsonMapper JSON = JsonMapper.builder()
        .enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION)
        .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS).build();

    private SyntheticMetricFixture() {}

    static JsonNode read(byte[] bytes, String version, UUID tenant, Set<String> fields) {
        Objects.requireNonNull(tenant);
        if (bytes == null || bytes.length == 0 || bytes.length > MAX_BYTES) {
            throw new IllegalArgumentException("INVALID_SIZE");
        }
        JsonNode root;
        try {
            root = JSON.readTree(bytes);
        } catch (JacksonException invalid) {
            throw new IllegalArgumentException("INVALID_JSON");
        }
        requireFields(root, fields);
        if (!version.equals(text(root.get("schemaVersion")))
                || !root.get("synthetic").isBoolean() || !root.get("synthetic").booleanValue()) {
            throw new IllegalArgumentException("UNSUPPORTED_FIXTURE");
        }
        if (!tenant.toString().equals(text(root.get("tenantId")))) {
            throw new IllegalArgumentException("TENANT_MISMATCH");
        }
        return root;
    }

    static void requireFields(JsonNode node, Set<String> fields) {
        if (node == null || !node.isObject() || node.size() != fields.size()
                || fields.stream().anyMatch(field -> node.get(field) == null)) {
            throw new IllegalArgumentException("INVALID_FIELDS");
        }
    }

    static String text(JsonNode node) {
        return node.isString() ? node.asString() : null;
    }

    static String id(JsonNode node) {
        String value = text(node);
        if (value == null || !ID.matcher(value).matches()) {
            throw new IllegalArgumentException("INVALID_ID");
        }
        return value;
    }

    static boolean flag(JsonNode node) {
        if (!node.isBoolean()) throw new IllegalArgumentException("INVALID_BOOLEAN");
        return node.booleanValue();
    }

    static Long nullableCount(JsonNode node) {
        if (node.isNull()) return null;
        if (!node.isIntegralNumber() || !node.canConvertToLong()
                || node.longValue() < 0 || node.longValue() > MAX_SAFE_INTEGER) {
            throw new IllegalArgumentException("INVALID_COUNT");
        }
        return node.longValue();
    }

    static Instant utc(JsonNode node) {
        if (node.isString()) {
            try {
                Instant instant = Instant.parse(node.asString());
                if (instant.getNano() == 0 && instant.toString().equals(node.asString())) {
                    return instant;
                }
            } catch (DateTimeParseException invalid) {
                throw new IllegalArgumentException("INVALID_UTC");
            }
        }
        throw new IllegalArgumentException("INVALID_UTC");
    }

    static Instant cutoff(JsonNode node, Instant end) {
        Instant cutoff = utc(node);
        if (cutoff.isBefore(end)) throw new IllegalArgumentException("INVALID_CUTOFF");
        return cutoff;
    }

    static String sha256(byte[] bytes) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
        } catch (NoSuchAlgorithmException unavailable) {
            throw new IllegalStateException("SHA-256 unavailable", unavailable);
        }
    }
}
