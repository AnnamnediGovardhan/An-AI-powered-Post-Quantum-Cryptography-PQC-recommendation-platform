package com.quantumshield.controller;

import com.quantumshield.dto.AlgorithmDto;
import com.quantumshield.service.AlgorithmService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/algorithms")
public class AlgorithmController {

    private final AlgorithmService service;
    public AlgorithmController(AlgorithmService service) { this.service = service; }

    @GetMapping
    public List<AlgorithmDto> all() { return service.findAll(); }
}
