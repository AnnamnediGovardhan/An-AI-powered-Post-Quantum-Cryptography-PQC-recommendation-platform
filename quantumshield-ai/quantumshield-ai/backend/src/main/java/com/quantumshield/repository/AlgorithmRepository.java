package com.quantumshield.repository;

import com.quantumshield.domain.Algorithm;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface AlgorithmRepository extends JpaRepository<Algorithm, Long> {
    Optional<Algorithm> findByCode(String code);
}
