package com.fraudshield.controller;

import com.fraudshield.dto.InvestigationDtos.*;
import com.fraudshield.service.InvestigationService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/investigations")
public class InvestigationController {

    private final InvestigationService investigationService;

    public InvestigationController(InvestigationService investigationService) {
        this.investigationService = investigationService;
    }

    @GetMapping
    public ResponseEntity<Page<CaseResponse>> getCases(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(investigationService.getCases(PageRequest.of(page, size)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CaseResponse> getCaseById(@PathVariable String id) {
        return ResponseEntity.ok(investigationService.getCaseById(id));
    }

    @PostMapping("/{id}/notes")
    public ResponseEntity<NoteResponse> addNote(
            @PathVariable String id,
            @Valid @RequestBody AddNoteRequest request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        String username = userDetails != null ? userDetails.getUsername() : "analyst";
        return ResponseEntity.ok(investigationService.addNote(id, request, username));
    }

    @PostMapping("/{id}/resolve")
    public ResponseEntity<CaseResponse> resolveCase(
            @PathVariable String id,
            @Valid @RequestBody ResolveCaseRequest request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        String username = userDetails != null ? userDetails.getUsername() : "analyst";
        return ResponseEntity.ok(investigationService.resolveCase(id, request, username));
    }
}
