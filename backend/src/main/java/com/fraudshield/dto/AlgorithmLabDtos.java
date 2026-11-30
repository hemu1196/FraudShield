package com.fraudshield.dto;

import java.io.Serializable;
import java.util.Map;

public class AlgorithmLabDtos {

    public record LabExecutionRequest(
            String algorithmName, // DUPLICATE, VELOCITY, WELFORD, HAVERSINE, GRAPH_CYCLE, UNION_FIND, PRIORITY_QUEUE, TOP_K, BINARY_SEARCH
            Map<String, Object> inputParameters
    ) implements Serializable {}

    public record LabExecutionResponse(
            String algorithmName,
            String timeComplexity,
            String spaceComplexity,
            long executionTimeNanos,
            Object outputData,
            String educationalExplanation,
            String interviewTakeaway
    ) implements Serializable {}
}
