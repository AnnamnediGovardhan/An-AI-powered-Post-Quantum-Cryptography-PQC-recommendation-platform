package com.quantumshield.client;

import com.quantumshield.exception.QuantumServiceException;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.time.Duration;

@Component
public class QuantumServiceClient {

    private final WebClient webClient;
    private final Duration timeout;

    public QuantumServiceClient(WebClient quantumWebClient,
                                org.springframework.core.env.Environment env) {
        this.webClient = quantumWebClient;
        this.timeout = Duration.ofSeconds(
                env.getProperty("quantumshield.quantum-service.timeout-seconds", Long.class, 30L));
    }

    public QuantumModels.SolveResponse solve(QuantumModels.SolveRequest request) {
        try {
            return webClient.post()
                    .uri("/solve")
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(QuantumModels.SolveResponse.class)
                    .timeout(timeout)
                    .block();
        } catch (WebClientResponseException e) {
            throw new QuantumServiceException(
                    "Quantum service returned " + e.getStatusCode() + ": " + e.getResponseBodyAsString(), e);
        } catch (Exception e) {
            throw new QuantumServiceException("Failed to reach quantum service: " + e.getMessage(), e);
        }
    }
}
