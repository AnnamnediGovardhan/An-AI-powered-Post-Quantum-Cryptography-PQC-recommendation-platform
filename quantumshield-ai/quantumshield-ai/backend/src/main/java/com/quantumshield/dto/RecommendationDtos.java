package com.quantumshield.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public final class RecommendationDtos {
    // Returned to the client
    public record Response(
        Long id, Long profileId, String recommendedAlgorithm,
        BigDecimal approximationRatio, String solver,
        List<RankedAlgorithm> ranking, List<CriterionContribution> explanation,
        Instant createdAt) {}

    public record RankedAlgorithm(String code, double score, int rank) {}
    public record CriterionContribution(String criterion, double weight, double contribution) {}
}
