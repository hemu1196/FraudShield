package com.fraudshield.controller;

import com.fraudshield.dto.GraphDtos.*;
import com.fraudshield.service.GraphAnalyticsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/graph")
public class GraphController {

    private final GraphAnalyticsService graphService;

    public GraphController(GraphAnalyticsService graphService) {
        this.graphService = graphService;
    }

    @GetMapping("/network")
    public ResponseEntity<NetworkGraphResponse> getNetwork(
            @RequestParam(required = false) String rootAccount,
            @RequestParam(defaultValue = "3") int maxHops
    ) {
        return ResponseEntity.ok(graphService.getNetworkGraph(rootAccount, maxHops));
    }
}
