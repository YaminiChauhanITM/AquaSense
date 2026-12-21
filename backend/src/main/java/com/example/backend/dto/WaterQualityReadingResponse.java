package com.example.backend.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record WaterQualityReadingResponse(
        Long id,
        String location,
        BigDecimal ph,
        BigDecimal totalDissolvedSolids,
        BigDecimal turbidity,
        BigDecimal temperature,
        LocalDateTime measuredAt) {
}
