-- =============================================================================
-- V3: Create institution-scoped staff_roles table
-- =============================================================================
-- Role definitions are intentionally separated from authentication credentials
-- and future staff membership mappings so no duplicate user table is introduced.

CREATE TABLE staff_roles (
    id             UUID         PRIMARY KEY,
    institution_id UUID         NOT NULL,
    role_name      VARCHAR(100) NOT NULL,
    role_code      VARCHAR(50)  NOT NULL,
    description    TEXT,
    is_active      BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at     TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at     TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_staff_roles_institution
        FOREIGN KEY (institution_id) REFERENCES institutions (id) ON DELETE RESTRICT,
    CONSTRAINT uk_staff_roles_institution_code
        UNIQUE (institution_id, role_code),
    CONSTRAINT chk_staff_roles_code_format
        CHECK (role_code ~ '^[A-Z0-9_]+$')
);

CREATE UNIQUE INDEX uk_staff_roles_institution_code_lower
    ON staff_roles (institution_id, LOWER(role_code));
CREATE INDEX idx_staff_roles_institution_id ON staff_roles (institution_id);
CREATE INDEX idx_staff_roles_institution_active ON staff_roles (institution_id, is_active);
