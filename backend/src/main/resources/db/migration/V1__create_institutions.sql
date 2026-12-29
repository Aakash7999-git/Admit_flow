-- =============================================================================
-- V1: Create institutions table (multi-tenant root entity)
-- =============================================================================

CREATE TABLE institutions (
    id               UUID         PRIMARY KEY,
    name             VARCHAR(200) NOT NULL,
    institution_code VARCHAR(50)  NOT NULL,
    email            VARCHAR(255),
    phone            VARCHAR(30),
    address          TEXT,
    status           VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE',
    created_at       TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at       TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by       VARCHAR(100) NOT NULL DEFAULT 'system',
    updated_by       VARCHAR(100) NOT NULL DEFAULT 'system',

    CONSTRAINT uk_institutions_code UNIQUE (institution_code),
    CONSTRAINT chk_institutions_status CHECK (status IN ('ACTIVE', 'INACTIVE')),
    CONSTRAINT chk_institutions_code_format CHECK (institution_code ~ '^[A-Z0-9_-]+$')
);

-- Ensure case-insensitive uniqueness on institution_code as an extra safeguard.
CREATE UNIQUE INDEX uk_institutions_code_lower ON institutions (LOWER(institution_code));
CREATE INDEX idx_institutions_status ON institutions (status);
