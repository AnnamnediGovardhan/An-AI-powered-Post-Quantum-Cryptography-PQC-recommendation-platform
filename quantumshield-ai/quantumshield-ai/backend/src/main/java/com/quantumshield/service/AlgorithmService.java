package com.quantumshield.service;

import com.quantumshield.domain.Algorithm;
import com.quantumshield.dto.AlgorithmDto;
import com.quantumshield.repository.AlgorithmRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class AlgorithmService {

    private final AlgorithmRepository repo;

    public AlgorithmService(AlgorithmRepository repo) { this.repo = repo; }

    public List<AlgorithmDto> findAll() {
        return repo.findAll().stream().map(this::toDto).toList();
    }

    public List<Algorithm> entities() { return repo.findAll(); }

    private AlgorithmDto toDto(Algorithm a) {
        return new AlgorithmDto(a.getId(), a.getCode(), a.getDisplayName(), a.getFamily(),
                a.getMathBasis(), a.getNistStandard(), a.getStandardStatus(), a.getSecurityLevel(),
                a.getPublicKeyBytes(), a.getArtifactBytes(), a.getOpsPerSecond(), a.getLongTermValidity());
    }
}
