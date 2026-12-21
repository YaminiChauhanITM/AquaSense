package com.example.backend.controller;

import com.example.backend.dto.WaterQualityReadingRequest;
import com.example.backend.dto.WaterQualityReadingResponse;
import com.example.backend.service.WaterQualityReadingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/water-quality/readings")
public class WaterQualityReadingController {
    private final WaterQualityReadingService readings;

    public WaterQualityReadingController(WaterQualityReadingService readings) {
        this.readings = readings;
    }

    @GetMapping
    public List<WaterQualityReadingResponse> list() {
        return readings.list();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','WATER_OFFICER')")
    public WaterQualityReadingResponse create(@Valid @RequestBody WaterQualityReadingRequest request,
                                              Authentication authentication) {
        return readings.create(request, authentication.getName());
    }
}
