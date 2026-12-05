package io.muzoo.ssc.gaugeit.domain;

import java.net.URI;
import java.util.regex.Pattern;

public record FrameworkVersion(Key key, URI publisherUrl) {
    public record Key(String frameworkId, String edition, String controlId) {
        private static final Pattern TOKEN = Pattern.compile("[A-Z0-9][A-Z0-9.-]*");

        public boolean isLookupKey() {
            return present(frameworkId, 32) && present(edition, 32) && present(controlId, 24);
        }

        private static boolean present(String value, int maxLength) {
            return value != null && value.length() <= maxLength && TOKEN.matcher(value).matches();
        }
    }

    public String usage() {
        return "REFERENCE_METADATA_ONLY";
    }
}
