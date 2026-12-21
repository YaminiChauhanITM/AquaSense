package com.example.backend.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record WaterQualityReadingRequest(
        @NotBlank @Size(max = 150) String location,
        @NotNull @DecimalMin("0.0") @DecimalMax("14.0") BigDecimal ph,
        @NotNull @DecimalMin("0.0") BigDecimal totalDissolvedSolids,
        @NotNull @DecimalMin("0.0") BigDecimal turbidity,
        @NotNull @DecimalMin("-10.0") @DecimalMax("100.0") BigDecimal temperature) {
}
