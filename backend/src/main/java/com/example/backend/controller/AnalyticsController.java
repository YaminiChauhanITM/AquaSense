package com.example.backend.controller;

import com.example.backend.dto.DashboardSummary;
import com.example.backend.service.AnalyticsService;
import com.example.backend.service.SlaService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AnalyticsController {
    private final AnalyticsService analytics;
    private final SlaService sla;
    public AnalyticsController(AnalyticsService analytics,SlaService sla){this.analytics=analytics;this.sla=sla;}

    @GetMapping("/analytics")
    public DashboardSummary analytics(){return analytics.summary();}

    @GetMapping("/sla/breaches")
    public Map<String,Object> breaches(){return sla.breached();}
}
