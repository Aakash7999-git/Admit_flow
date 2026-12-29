-- =============================================================================
-- V2: Create courses and batches tables with strict institution isolation
-- =============================================================================

CREATE TABLE courses (
    id             UUID         PRIMARY KEY,
    institution_id UUID         NOT NULL,
    course_name    VARCHAR(200) NOT NULL,
    course_code    VARCHAR(50)  NOT NULL,
    description    TEXT,
    status         VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE',
    created_at     TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at     TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_courses_institution
        FOREIGN KEY (institution_id) REFERENCES institutions (id) ON DELETE RESTRICT,
    CONSTRAINT uk_courses_institution_code
        UNIQUE (institution_id, course_code),
    -- Required target for composite FK from batches ensuring same-institution ownership.
    CONSTRAINT uk_courses_id_institution
        UNIQUE (id, institution_id),
    CONSTRAINT chk_courses_status
        CHECK (status IN ('ACTIVE', 'INACTIVE')),
    CONSTRAINT chk_courses_code_format
        CHECK (course_code ~ '^[A-Z0-9_-]+$')
);

CREATE UNIQUE INDEX uk_courses_institution_code_lower
    ON courses (institution_id, LOWER(course_code));
CREATE INDEX idx_courses_institution_id ON courses (institution_id);
CREATE INDEX idx_courses_institution_status ON courses (institution_id, status);

CREATE TABLE batches (
    id              UUID         PRIMARY KEY,
    institution_id  UUID         NOT NULL,
    course_id       UUID         NOT NULL,
    batch_name      VARCHAR(150) NOT NULL,
    academic_year   VARCHAR(20)  NOT NULL,
    start_date      DATE         NOT NULL,
    end_date        DATE         NOT NULL,
    intake_capacity INTEGER      NOT NULL,
    status          VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE',
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_batches_institution
        FOREIGN KEY (institution_id) REFERENCES institutions (id) ON DELETE RESTRICT,
    -- Composite FK guarantees a batch can NEVER reference a course owned by another institution.
    CONSTRAINT fk_batches_course_same_institution
        FOREIGN KEY (course_id, institution_id) REFERENCES courses (id, institution_id) ON DELETE RESTRICT,
    CONSTRAINT uk_batches_institution_course_name_year
        UNIQUE (institution_id, course_id, batch_name, academic_year),
    CONSTRAINT chk_batches_intake_capacity
        CHECK (intake_capacity > 0),
    CONSTRAINT chk_batches_date_range
        CHECK (end_date >= start_date),
    CONSTRAINT chk_batches_status
        CHECK (status IN ('ACTIVE', 'INACTIVE'))
);

CREATE INDEX idx_batches_institution_id ON batches (institution_id);
CREATE INDEX idx_batches_course_id ON batches (course_id);
CREATE INDEX idx_batches_institution_status ON batches (institution_id, status);
