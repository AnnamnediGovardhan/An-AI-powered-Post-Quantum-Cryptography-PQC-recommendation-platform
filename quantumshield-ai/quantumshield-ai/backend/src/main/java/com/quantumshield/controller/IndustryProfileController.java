package com.quantumshield.controller;

import com.quantumshield.dto.IndustryProfileDtos.*;
import com.quantumshield.security.AppUserDetails;
import com.quantumshield.service.IndustryProfileService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/profiles")
public class IndustryProfileController {

    private final IndustryProfileService service;
    public IndustryProfileController(IndustryProfileService service) { this.service = service; }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','ANALYST')")
    public ResponseEntity<Response> create(@AuthenticationPrincipal AppUserDetails me,
                                           @Valid @RequestBody CreateRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(me.getId(), req));
    }

    @GetMapping
    public List<Response> mine(@AuthenticationPrincipal AppUserDetails me) {
        return service.listForOwner(me.getId());
    }
}
