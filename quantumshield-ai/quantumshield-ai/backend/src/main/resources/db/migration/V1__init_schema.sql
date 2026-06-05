-- ============================================================
-- QuantumShield AI — core schema
-- ============================================================

CREATE TABLE roles (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(50) NOT NULL UNIQUE        -- ROLE_ADMIN, ROLE_ANALYST, ROLE_VIEWER
);

CREATE TABLE users (
    id            BIGSERIAL PRIMARY KEY,
    username      VARCHAR(100) NOT NULL UNIQUE,
    email         VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    enabled       BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE user_roles (
    user_id  BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    role_id  BIGINT NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
    PRIMARY KEY (user_id, role_id)
);

-- NIST PQC algorithm catalog. Parameters are measurable/citable.
CREATE TABLE algorithms (
    id                  BIGSERIAL PRIMARY KEY,
    code                VARCHAR(40)  NOT NULL UNIQUE,   -- ML-KEM, ML-DSA, FN-DSA, SLH-DSA
    display_name        VARCHAR(120) NOT NULL,
    family              VARCHAR(40)  NOT NULL,          -- KEM / SIGNATURE
    math_basis          VARCHAR(60)  NOT NULL,          -- lattice / hash
    nist_standard       VARCHAR(40),                    -- FIPS 203/204/205/206-draft
    standard_status     VARCHAR(20)  NOT NULL,          -- FINAL / DRAFT
    security_level       INT          NOT NULL,          -- NIST level 1..5
    public_key_bytes    INT          NOT NULL,
    artifact_bytes      INT          NOT NULL,          -- signature or ciphertext size
    ops_per_second      INT          NOT NULL,          -- relative throughput proxy
    long_term_validity  INT          NOT NULL           -- 1..10 conservativeness score
);

-- Industry profiles: the constraints/weights that drive the QUBO.
CREATE TABLE industry_profiles (
    id                    BIGSERIAL PRIMARY KEY,
    owner_id              BIGINT      NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    name                  VARCHAR(120) NOT NULL,
    sector                VARCHAR(80)  NOT NULL,        -- Healthcare, Banking, Defense...
    -- normalized priority weights (0..1), validated to sum ~1 in the service
    weight_security       NUMERIC(4,3) NOT NULL,
    weight_speed          NUMERIC(4,3) NOT NULL,
    weight_size           NUMERIC(4,3) NOT NULL,
    weight_longevity      NUMERIC(4,3) NOT NULL,
    regulatory_notes      TEXT,
    created_at            TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE recommendations (
    id                     BIGSERIAL PRIMARY KEY,
    profile_id             BIGINT NOT NULL REFERENCES industry_profiles(id) ON DELETE CASCADE,
    requested_by           BIGINT NOT NULL REFERENCES users(id),
    recommended_algorithm  VARCHAR(40) NOT NULL,
    approximation_ratio    NUMERIC(6,4),
    solver                 VARCHAR(30) NOT NULL,        -- QAOA / EXACT / SA
    ranking_json           JSONB       NOT NULL,        -- full ranked list + scores
    explanation_json       JSONB       NOT NULL,        -- per-criterion contributions
    created_at             TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_profiles_owner ON industry_profiles(owner_id);
CREATE INDEX idx_recs_profile  ON recommendations(profile_id);
CREATE INDEX idx_recs_created  ON recommendations(created_at DESC);
