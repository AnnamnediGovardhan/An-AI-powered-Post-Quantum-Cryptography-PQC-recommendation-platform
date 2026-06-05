package com.quantumshield.controller;

import com.quantumshield.dto.RecommendationDtos.Response;
import com.quantumshield.security.AppUserDetails;
import com.quantumshield.service.RecommendationService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/recommendations")
public class RecommendationController {

    private final RecommendationService service;
    public RecommendationController(RecommendationService service) { this.service = service; }

    @PostMapping("/profiles/{profileId}")
    @PreAuthorize("hasAnyRole('ADMIN','ANALYST')")
    public Response recommend(@AuthenticationPrincipal AppUserDetails me,
                              @PathVariable Long profileId,
                              @RequestParam(defaultValue = "3") int qaoaReps) {
        return service.recommend(profileId, me.getId(), qaoaReps);
    }

    @GetMapping("/history")
    public Page<Response> history(@AuthenticationPrincipal AppUserDetails me,
                                  @RequestParam(defaultValue = "0") int page,
                                  @RequestParam(defaultValue = "20") int size) {
        return service.history(me.getId(), PageRequest.of(page, size));
    }
}
