package com.fraudshield.controller;

import com.fraudshield.dto.SimulatorDtos.*;
import com.fraudshield.simulator.TransactionSimulatorService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/simulator")
public class SimulatorController {

    private final TransactionSimulatorService simulatorService;

    public SimulatorController(TransactionSimulatorService simulatorService) {
        this.simulatorService = simulatorService;
    }

    @PostMapping("/start")
    public ResponseEntity<SimulatorStatus> start(@RequestBody SimulatorConfig config) {
        return ResponseEntity.ok(simulatorService.startSimulation(config));
    }

    @PostMapping("/stop")
    public ResponseEntity<SimulatorStatus> stop() {
        return ResponseEntity.ok(simulatorService.stopSimulation());
    }

    @PostMapping("/pause")
    public ResponseEntity<SimulatorStatus> pause() {
        return ResponseEntity.ok(simulatorService.pauseSimulation());
    }

    @PostMapping("/resume")
    public ResponseEntity<SimulatorStatus> resume() {
        return ResponseEntity.ok(simulatorService.resumeSimulation());
    }

    @GetMapping("/status")
    public ResponseEntity<SimulatorStatus> getStatus() {
        return ResponseEntity.ok(simulatorService.getStatus());
    }

    @PostMapping("/inject/{scenario}")
    public ResponseEntity<String> inject(@PathVariable String scenario) {
        simulatorService.injectScenario(scenario);
        return ResponseEntity.ok("Scenario injected: " + scenario);
    }
}
