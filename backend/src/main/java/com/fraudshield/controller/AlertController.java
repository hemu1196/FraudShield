package com.fraudshield.controller;

import com.fraudshield.dto.AlertDtos.*;
import com.fraudshield.service.AlertService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/alerts")
public class AlertController {

    private final AlertService alertService;

    public AlertController(AlertService alertService) {
        this.alertService = alertService;
    }

    @GetMapping
    public ResponseEntity<Page<AlertResponse>> getAlerts(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(alertService.getAlerts(status, PageRequest.of(page, size)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AlertResponse> getAlertById(@PathVariable String id) {
        return ResponseEntity.ok(alertService.getAlertById(id));
    }

    @PostMapping("/{id}/assign")
    public ResponseEntity<AlertResponse> assignAlert(
            @PathVariable String id,
            @RequestBody AssignAlertRequest request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        String targetAnalyst = (request != null && request.analystUsername() != null)
                ? request.analystUsername()
                : (userDetails != null ? userDetails.getUsername() : "analyst");
        String operator = userDetails != null ? userDetails.getUsername() : "system";
        return ResponseEntity.ok(alertService.assignAlert(id, targetAnalyst, operator));
    }

    @PostMapping("/{id}/resolve")
    public ResponseEntity<AlertResponse> resolveAlert(
            @PathVariable String id,
            @RequestBody ResolveAlertRequest request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        String operator = userDetails != null ? userDetails.getUsername() : "system";
        return ResponseEntity.ok(alertService.resolveAlert(id, request, operator));
    }
}
