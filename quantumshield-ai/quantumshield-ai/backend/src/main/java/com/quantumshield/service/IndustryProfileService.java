package com.quantumshield.service;

import com.quantumshield.domain.IndustryProfile;
import com.quantumshield.domain.User;
import com.quantumshield.dto.IndustryProfileDtos.*;
import com.quantumshield.exception.ResourceNotFoundException;
import com.quantumshield.repository.IndustryProfileRepository;
import com.quantumshield.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@Transactional
public class IndustryProfileService {

    private static final BigDecimal TOLERANCE = new BigDecimal("0.02");

    private final IndustryProfileRepository repo;
    private final UserRepository users;

    public IndustryProfileService(IndustryProfileRepository repo, UserRepository users) {
        this.repo = repo;
        this.users = users;
    }

    public Response create(Long ownerId, CreateRequest req) {
        validateWeights(req);
        User owner = users.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        IndustryProfile p = new IndustryProfile();
        p.setOwner(owner);
        p.setName(req.name());
        p.setSector(req.sector());
        p.setWeightSecurity(req.weightSecurity());
        p.setWeightSpeed(req.weightSpeed());
        p.setWeightSize(req.weightSize());
        p.setWeightLongevity(req.weightLongevity());
        p.setRegulatoryNotes(req.regulatoryNotes());
        return toDto(repo.save(p));
    }

    @Transactional(readOnly = true)
    public List<Response> listForOwner(Long ownerId) {
        return repo.findByOwnerId(ownerId).stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public IndustryProfile getOwned(Long profileId, Long ownerId) {
        IndustryProfile p = repo.findById(profileId)
                .orElseThrow(() -> new ResourceNotFoundException("Profile not found: " + profileId));
        if (!p.getOwner().getId().equals(ownerId)) {
            throw new ResourceNotFoundException("Profile not found: " + profileId); // avoid leaking existence
        }
        return p;
    }

    private void validateWeights(CreateRequest r) {
        BigDecimal sum = r.weightSecurity().add(r.weightSpeed())
                .add(r.weightSize()).add(r.weightLongevity())
                .setScale(3, RoundingMode.HALF_UP);
        if (sum.subtract(BigDecimal.ONE).abs().compareTo(TOLERANCE) > 0) {
            throw new IllegalArgumentException("Priority weights must sum to ~1.0 (got " + sum + ")");
        }
    }

    private Response toDto(IndustryProfile p) {
        return new Response(p.getId(), p.getName(), p.getSector(),
                p.getWeightSecurity(), p.getWeightSpeed(), p.getWeightSize(),
                p.getWeightLongevity(), p.getRegulatoryNotes(), p.getCreatedAt());
    }
}
