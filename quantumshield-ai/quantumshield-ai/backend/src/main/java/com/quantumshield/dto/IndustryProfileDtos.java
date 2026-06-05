package com.quantumshield.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;

public final class IndustryProfileDtos {
    public record CreateRequest(
        @NotBlank @Size(max = 120) String name,
        @NotBlank @Size(max = 80)  String sector,
        @NotNull @DecimalMin("0.0") @DecimalMax("1.0") BigDecimal weightSecurity,
        @NotNull @DecimalMin("0.0") @DecimalMax("1.0") BigDecimal weightSpeed,
        @NotNull @DecimalMin("0.0") @DecimalMax("1.0") BigDecimal weightSize,
        @NotNull @DecimalMin("0.0") @DecimalMax("1.0") BigDecimal weightLongevity,
        String regulatoryNotes) {}

    public record Response(
        Long id, String name, String sector,
        BigDecimal weightSecurity, BigDecimal weightSpeed,
        BigDecimal weightSize, BigDecimal weightLongevity,
        String regulatoryNotes, Instant createdAt) {}
}
