package io.muzoo.ssc.gaugeit.domain;

import java.util.Arrays;
import java.util.Optional;

public enum RemediationMethod {
    FIXTURE_V1("fixture-remediation-v1");

    private final String id;

    RemediationMethod(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }

    public static Optional<RemediationMethod> find(String id) {
        return Arrays.stream(values()).filter(method -> method.id.equals(id)).findFirst();
    }
}
