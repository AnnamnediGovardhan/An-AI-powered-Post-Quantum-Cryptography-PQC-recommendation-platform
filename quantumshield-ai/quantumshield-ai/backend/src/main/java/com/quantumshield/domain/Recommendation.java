package com.quantumshield.domain;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "recommendations")
public class Recommendation {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "profile_id")
    private IndustryProfile profile;

    @Column(name = "requested_by", nullable = false)
    private Long requestedBy;

    @Column(name = "recommended_algorithm", nullable = false)
    private String recommendedAlgorithm;

    @Column(name = "approximation_ratio")
    private BigDecimal approximationRatio;

    @Column(nullable = false)
    private String solver;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "ranking_json", nullable = false, columnDefinition = "jsonb")
    private String rankingJson;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "explanation_json", nullable = false, columnDefinition = "jsonb")
    private String explanationJson;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public IndustryProfile getProfile() { return profile; }
    public void setProfile(IndustryProfile p) { this.profile = p; }
    public Long getRequestedBy() { return requestedBy; }
    public void setRequestedBy(Long v) { this.requestedBy = v; }
    public String getRecommendedAlgorithm() { return recommendedAlgorithm; }
    public void setRecommendedAlgorithm(String v) { this.recommendedAlgorithm = v; }
    public BigDecimal getApproximationRatio() { return approximationRatio; }
    public void setApproximationRatio(BigDecimal v) { this.approximationRatio = v; }
    public String getSolver() { return solver; }
    public void setSolver(String v) { this.solver = v; }
    public String getRankingJson() { return rankingJson; }
    public void setRankingJson(String v) { this.rankingJson = v; }
    public String getExplanationJson() { return explanationJson; }
    public void setExplanationJson(String v) { this.explanationJson = v; }
    public Instant getCreatedAt() { return createdAt; }
}
