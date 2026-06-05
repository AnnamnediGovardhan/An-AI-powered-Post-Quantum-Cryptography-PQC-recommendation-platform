package com.quantumshield.repository;

import com.quantumshield.domain.Recommendation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RecommendationRepository extends JpaRepository<Recommendation, Long> {
    Page<Recommendation> findByProfileIdOrderByCreatedAtDesc(Long profileId, Pageable pageable);
    Page<Recommendation> findByRequestedByOrderByCreatedAtDesc(Long requestedBy, Pageable pageable);
}
