package com.quantumshield.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "industry_profiles")
public class IndustryProfile {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id")
    private User owner;

    @Column(nullable = false) private String name;
    @Column(nullable = false) private String sector;

    @Column(name = "weight_security", nullable = false)  private BigDecimal weightSecurity;
    @Column(name = "weight_speed", nullable = false)     private BigDecimal weightSpeed;
    @Column(name = "weight_size", nullable = false)      private BigDecimal weightSize;
    @Column(name = "weight_longevity", nullable = false) private BigDecimal weightLongevity;

    @Column(name = "regulatory_notes") private String regulatoryNotes;
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public User getOwner() { return owner; }
    public void setOwner(User owner) { this.owner = owner; }
    public String getName() { return name; }
    public void setName(String v) { this.name = v; }
    public String getSector() { return sector; }
    public void setSector(String v) { this.sector = v; }
    public BigDecimal getWeightSecurity() { return weightSecurity; }
    public void setWeightSecurity(BigDecimal v) { this.weightSecurity = v; }
    public BigDecimal getWeightSpeed() { return weightSpeed; }
    public void setWeightSpeed(BigDecimal v) { this.weightSpeed = v; }
    public BigDecimal getWeightSize() { return weightSize; }
    public void setWeightSize(BigDecimal v) { this.weightSize = v; }
    public BigDecimal getWeightLongevity() { return weightLongevity; }
    public void setWeightLongevity(BigDecimal v) { this.weightLongevity = v; }
    public String getRegulatoryNotes() { return regulatoryNotes; }
    public void setRegulatoryNotes(String v) { this.regulatoryNotes = v; }
    public Instant getCreatedAt() { return createdAt; }
}
