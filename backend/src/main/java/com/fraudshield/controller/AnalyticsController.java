package com.fraudshield.controller;

import com.fraudshield.dto.AnalyticsDtos.*;
import com.fraudshield.service.AnalyticsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/analytics")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/overview")
    public ResponseEntity<OverviewMetrics> getOverview() {
        return ResponseEntity.ok(analyticsService.getOverviewMetrics());
    }

    @GetMapping("/trends")
    public ResponseEntity<List<TrendPoint>> getTrends() {
        return ResponseEntity.ok(analyticsService.getTrends());
    }

    @GetMapping("/top-risky-accounts")
    public ResponseEntity<List<RiskyAccountDto>> getTopRiskyAccounts() {
        return ResponseEntity.ok(analyticsService.getTopRiskyAccounts());
    }
}
