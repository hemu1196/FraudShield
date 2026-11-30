package com.fraudshield.controller;

import com.fraudshield.entity.FraudRuleEntity;
import com.fraudshield.service.RuleManagementService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/rules")
public class RuleController {

    private final RuleManagementService ruleService;

    public RuleController(RuleManagementService ruleService) {
        this.ruleService = ruleService;
    }

    @GetMapping
    public ResponseEntity<List<FraudRuleEntity>> getAllRules() {
        return ResponseEntity.ok(ruleService.getAllRules());
    }

    public record UpdateRuleRequest(int currentWeight, boolean enabled) {}

    @PutMapping("/{id}")
    public ResponseEntity<FraudRuleEntity> updateRule(
            @PathVariable String id,
            @RequestBody UpdateRuleRequest request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        String username = userDetails != null ? userDetails.getUsername() : "admin";
        return ResponseEntity.ok(ruleService.updateRule(id, request.currentWeight(), request.enabled(), username));
    }
}
