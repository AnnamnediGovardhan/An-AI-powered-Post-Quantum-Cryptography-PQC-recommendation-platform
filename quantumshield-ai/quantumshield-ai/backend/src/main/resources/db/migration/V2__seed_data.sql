-- ============================================================
-- Seed data
-- ============================================================

INSERT INTO roles (name) VALUES ('ROLE_ADMIN'), ('ROLE_ANALYST'), ('ROLE_VIEWER');

-- Default admin. Password = "Admin@12345" (BCrypt). CHANGE IN PRODUCTION.
INSERT INTO users (username, email, password_hash, enabled)
VALUES ('admin', 'admin@quantumshield.ai',
        '$2a$10$Dow1Q7sBU0t1Fq3qg0pRuJ6kZ0qkqj7m1Yb3oQ8nQpQ6m9bqj0aK', TRUE);

INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r
WHERE u.username = 'admin' AND r.name = 'ROLE_ADMIN';

-- NIST PQC catalog. Sizes/levels reflect the standardized parameter sets;
-- treat ops_per_second / long_term_validity as relative engineering proxies
-- (replace with measured liboqs benchmarks for production accuracy).
INSERT INTO algorithms
  (code, display_name, family, math_basis, nist_standard, standard_status,
   security_level, public_key_bytes, artifact_bytes, ops_per_second, long_term_validity)
VALUES
  ('ML-KEM',  'ML-KEM-768 (Kyber)',       'KEM',       'lattice', 'FIPS 203',       'FINAL', 3, 1184,  1088, 9500, 7),
  ('ML-DSA',  'ML-DSA-65 (Dilithium)',    'SIGNATURE', 'lattice', 'FIPS 204',       'FINAL', 3, 1952,  3309, 4200, 7),
  ('FN-DSA',  'FN-DSA-512 (Falcon)',      'SIGNATURE', 'lattice', 'FIPS 206-draft', 'DRAFT', 1, 897,   666,  1800, 6),
  ('SLH-DSA', 'SLH-DSA-128f (SPHINCS+)',  'SIGNATURE', 'hash',    'FIPS 205',       'FINAL', 1, 32,    17088, 60,  10);
