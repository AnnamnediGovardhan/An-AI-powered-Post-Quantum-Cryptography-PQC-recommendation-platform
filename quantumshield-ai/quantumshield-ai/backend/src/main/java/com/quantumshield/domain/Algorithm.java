package com.quantumshield.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "algorithms")
public class Algorithm {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true) private String code;
    @Column(name = "display_name", nullable = false) private String displayName;
    @Column(nullable = false) private String family;
    @Column(name = "math_basis", nullable = false) private String mathBasis;
    @Column(name = "nist_standard") private String nistStandard;
    @Column(name = "standard_status", nullable = false) private String standardStatus;
    @Column(name = "security_level", nullable = false) private int securityLevel;
    @Column(name = "public_key_bytes", nullable = false) private int publicKeyBytes;
    @Column(name = "artifact_bytes", nullable = false) private int artifactBytes;
    @Column(name = "ops_per_second", nullable = false) private int opsPerSecond;
    @Column(name = "long_term_validity", nullable = false) private int longTermValidity;

    public Long getId() { return id; }
    public String getCode() { return code; }
    public String getDisplayName() { return displayName; }
    public String getFamily() { return family; }
    public String getMathBasis() { return mathBasis; }
    public String getNistStandard() { return nistStandard; }
    public String getStandardStatus() { return standardStatus; }
    public int getSecurityLevel() { return securityLevel; }
    public int getPublicKeyBytes() { return publicKeyBytes; }
    public int getArtifactBytes() { return artifactBytes; }
    public int getOpsPerSecond() { return opsPerSecond; }
    public int getLongTermValidity() { return longTermValidity; }
}
