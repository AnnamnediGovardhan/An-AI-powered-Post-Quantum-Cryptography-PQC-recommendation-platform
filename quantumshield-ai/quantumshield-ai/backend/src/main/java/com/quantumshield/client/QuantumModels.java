package com.quantumshield.client;

import java.util.List;
import java.util.Map;

/** Wire contract with the Python QAOA microservice. */
public final class QuantumModels {

    public record AlgorithmFeature(
        String code, int securityLevel, int publicKeyBytes,
        int artifactBytes, int opsPerSecond, int longTermValidity) {}

    public record SolveRequest(
        List<AlgorithmFeature> algorithms,
        Map<String, Double> weights,   // security, speed, size, longevity
        int qaoaReps) {}

    public record RankedItem(String code, double score, int rank) {}
    public record Contribution(String criterion, double weight, double contribution) {}

    public record SolveResponse(
        String recommended, String solver, double approximationRatio,
        List<RankedItem> ranking, List<Contribution> explanation) {}
}
