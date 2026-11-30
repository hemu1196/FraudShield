package com.fraudshield.dto;

import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;
import java.time.Instant;
import java.util.List;

public class InvestigationDtos {

    public record CaseResponse(
            String id,
            String alertId,
            String caseNumber,
            String assignedAnalyst,
            String status,
            String resolution,
            String resolutionReason,
            Instant createdAt,
            Instant updatedAt,
            List<NoteResponse> notes
    ) implements Serializable {}

    public record NoteResponse(
            Long id,
            String caseId,
            String authorUsername,
            String noteText,
            Instant createdAt
    ) implements Serializable {}

    public record AddNoteRequest(
            @NotBlank(message = "Note text cannot be empty") String noteText
    ) implements Serializable {}

    public record ResolveCaseRequest(
            @NotBlank(message = "Resolution is required") String resolution, // CONFIRMED_FRAUD, FALSE_POSITIVE
            @NotBlank(message = "Resolution reason is required") String resolutionReason
    ) implements Serializable {}
}
