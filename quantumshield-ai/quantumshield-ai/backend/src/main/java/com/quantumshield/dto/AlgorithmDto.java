package com.quantumshield.dto;

public record AlgorithmDto(
    Long id, String code, String displayName, String family, String mathBasis,
    String nistStandard, String standardStatus, int securityLevel,
    int publicKeyBytes, int artifactBytes, int opsPerSecond, int longTermValidity) {}
