-- V3: disabled-by-default offline-provisioned identities. No public registration or seeded user.
-- One member belongs to exactly one GaugeIt-local tenant during provisional v0.
CREATE TABLE app_users (
    username VARCHAR(100) PRIMARY KEY,
    password_hash VARCHAR(100) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT app_username_nonempty CHECK (length(trim(username)) BETWEEN 3 AND 100),
    CONSTRAINT app_password_is_bcrypt CHECK (
        length(password_hash) = 60
        AND substring(password_hash FROM 1 FOR 4) IN ('$2a$', '$2b$', '$2y$')
    )
);
CREATE TABLE tenant_memberships (
    username VARCHAR(100) PRIMARY KEY REFERENCES app_users (username) ON DELETE RESTRICT,
    tenant_id UUID NOT NULL REFERENCES tenant_scopes (tenant_id) ON DELETE RESTRICT,
    role VARCHAR(24) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT provisional_role CHECK (role IN ('CISO', 'REVIEWER', 'BOARD_VIEWER'))
);
CREATE INDEX tenant_memberships_by_tenant ON tenant_memberships (tenant_id, role);
