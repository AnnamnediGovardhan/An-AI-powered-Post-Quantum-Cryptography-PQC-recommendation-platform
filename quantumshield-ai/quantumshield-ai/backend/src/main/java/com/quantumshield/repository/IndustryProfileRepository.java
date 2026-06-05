package com.quantumshield.repository;

import com.quantumshield.domain.IndustryProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface IndustryProfileRepository extends JpaRepository<IndustryProfile, Long> {
    List<IndustryProfile> findByOwnerId(Long ownerId);
}
