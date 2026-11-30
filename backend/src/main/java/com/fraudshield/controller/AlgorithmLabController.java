package com.fraudshield.controller;

import com.fraudshield.dto.AlgorithmLabDtos.*;
import com.fraudshield.service.AlgorithmLabService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/lab")
public class AlgorithmLabController {

    private final AlgorithmLabService labService;

    public AlgorithmLabController(AlgorithmLabService labService) {
        this.labService = labService;
    }

    @PostMapping("/execute")
    public ResponseEntity<LabExecutionResponse> executeAlgorithm(@RequestBody LabExecutionRequest request) {
        return ResponseEntity.ok(labService.executeAlgorithm(request));
    }
}
