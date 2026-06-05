package com.quantumshield.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.quantumshield.client.QuantumModels;
import com.quantumshield.client.QuantumServiceClient;
import com.quantumshield.domain.Algorithm;
import com.quantumshield.domain.IndustryProfile;
import com.quantumshield.domain.Recommendation;
import com.quantumshield.dto.RecommendationDtos.*;
import com.quantumshield.repository.RecommendationRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Builds the QUBO inputs from an industry profile + algorithm catalog, delegates
 * optimization to the Python QAOA microservice, then persists an auditable result.
 */
@Service
public class RecommendationService {

    private final QuantumServiceClient quantum;
    private final AlgorithmService algorithms;
    private final IndustryProfileService profiles;
    private final RecommendationRepository repo;
    private final ObjectMapper mapper;

    public RecommendationService(QuantumServiceClient quantum, AlgorithmService algorithms,
                                 IndustryProfileService profiles, RecommendationRepository repo,
                                 ObjectMapper mapper) {
        this.quantum = quantum;
        this.algorithms = algorithms;
        this.profiles = profiles;
        this.repo = repo;
        this.mapper = mapper;
    }

    @Transactional
    public Response recommend(Long profileId, Long userId, int qaoaReps) {
        IndustryProfile profile = profiles.getOwned(profileId, userId);

        List<QuantumModels.AlgorithmFeature> features = algorithms.entities().stream()
                .map(a -> new QuantumModels.AlgorithmFeature(
                        a.getCode(), a.getSecurityLevel(), a.getPublicKeyBytes(),
                        a.getArtifactBytes(), a.getOpsPerSecond(), a.getLongTermValidity()))
                .toList();

        Map<String, Double> weights = Map.of(
                "security",  profile.getWeightSecurity().doubleValue(),
                "speed",     profile.getWeightSpeed().doubleValue(),
                "size",      profile.getWeightSize().doubleValue(),
                "longevity", profile.getWeightLongevity().doubleValue());

        QuantumModels.SolveResponse solved =
                quantum.solve(new QuantumModels.SolveRequest(features, weights, qaoaReps));

        Recommendation rec = new Recommendation();
        rec.setProfile(profile);
        rec.setRequestedBy(userId);
        rec.setRecommendedAlgorithm(solved.recommended());
        rec.setSolver(solved.solver());
        rec.setApproximationRatio(BigDecimal.valueOf(solved.approximationRatio()));
        rec.setRankingJson(toJson(solved.ranking()));
        rec.setExplanationJson(toJson(solved.explanation()));
        repo.save(rec);

        return toDto(rec, solved);
    }

    @Transactional(readOnly = true)
    public Page<Response> history(Long userId, Pageable pageable) {
        return repo.findByRequestedByOrderByCreatedAtDesc(userId, pageable)
                .map(r -> toStoredDto(r));
    }

    // --- mapping helpers ---

    private Response toDto(Recommendation r, QuantumModels.SolveResponse s) {
        List<RankedAlgorithm> ranking = s.ranking().stream()
                .map(i -> new RankedAlgorithm(i.code(), i.score(), i.rank())).toList();
        List<CriterionContribution> expl = s.explanation().stream()
                .map(c -> new CriterionContribution(c.criterion(), c.weight(), c.contribution())).toList();
        return new Response(r.getId(), r.getProfile().getId(), r.getRecommendedAlgorithm(),
                r.getApproximationRatio(), r.getSolver(), ranking, expl, r.getCreatedAt());
    }

    private Response toStoredDto(Recommendation r) {
        try {
            List<RankedAlgorithm> ranking = mapper.readValue(r.getRankingJson(),
                    mapper.getTypeFactory().constructCollectionType(List.class, RankedAlgorithm.class));
            List<CriterionContribution> expl = mapper.readValue(r.getExplanationJson(),
                    mapper.getTypeFactory().constructCollectionType(List.class, CriterionContribution.class));
            return new Response(r.getId(), r.getProfile().getId(), r.getRecommendedAlgorithm(),
                    r.getApproximationRatio(), r.getSolver(), ranking, expl, r.getCreatedAt());
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Corrupt recommendation payload", e);
        }
    }

    private String toJson(Object o) {
        try { return mapper.writeValueAsString(o); }
        catch (JsonProcessingException e) { throw new IllegalStateException("Serialization failed", e); }
    }
}
