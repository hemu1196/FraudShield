package com.fraudshield.service;

import com.fraudshield.dto.InvestigationDtos.*;
import com.fraudshield.entity.InvestigationCaseEntity;
import com.fraudshield.entity.InvestigationNoteEntity;
import com.fraudshield.exception.ResourceNotFoundException;
import com.fraudshield.repository.InvestigationCaseRepository;
import com.fraudshield.repository.InvestigationNoteRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class InvestigationService {

    private final InvestigationCaseRepository caseRepository;
    private final InvestigationNoteRepository noteRepository;
    private final AuditLogService auditLogService;

    public InvestigationService(
            InvestigationCaseRepository caseRepository,
            InvestigationNoteRepository noteRepository,
            AuditLogService auditLogService
    ) {
        this.caseRepository = caseRepository;
        this.noteRepository = noteRepository;
        this.auditLogService = auditLogService;
    }

    @Transactional(readOnly = true)
    public Page<CaseResponse> getCases(Pageable pageable) {
        return caseRepository.findAllByOrderByCreatedAtDesc(pageable).map(this::toDto);
    }

    @Transactional(readOnly = true)
    public CaseResponse getCaseById(String caseId) {
        InvestigationCaseEntity entity = caseRepository.findById(caseId)
                .orElseThrow(() -> new ResourceNotFoundException("Case not found: " + caseId));
        return toDto(entity);
    }

    @Transactional
    public NoteResponse addNote(String caseId, AddNoteRequest request, String username) {
        if (!caseRepository.existsById(caseId)) {
            throw new ResourceNotFoundException("Case not found: " + caseId);
        }

        InvestigationNoteEntity note = new InvestigationNoteEntity();
        note.setCaseId(caseId);
        note.setAuthorUsername(username);
        note.setNoteText(request.noteText());
        note.setCreatedAt(Instant.now());

        InvestigationNoteEntity saved = noteRepository.save(note);
        auditLogService.record(username, "ADD_NOTE", "CASE", caseId, "Added investigation note", null);

        return new NoteResponse(saved.getId(), saved.getCaseId(), saved.getAuthorUsername(), saved.getNoteText(), saved.getCreatedAt());
    }

    @Transactional
    public CaseResponse resolveCase(String caseId, ResolveCaseRequest request, String username) {
        InvestigationCaseEntity icase = caseRepository.findById(caseId)
                .orElseThrow(() -> new ResourceNotFoundException("Case not found: " + caseId));

        icase.setStatus("CLOSED");
        icase.setResolution(request.resolution());
        icase.setResolutionReason(request.resolutionReason());
        icase.setUpdatedAt(Instant.now());

        InvestigationCaseEntity saved = caseRepository.save(icase);
        auditLogService.record(username, "RESOLVE_CASE", "CASE", caseId, request.resolution() + ": " + request.resolutionReason(), null);

        return toDto(saved);
    }

    private CaseResponse toDto(InvestigationCaseEntity entity) {
        List<NoteResponse> notes = noteRepository.findByCaseIdOrderByCreatedAtAsc(entity.getId()).stream()
                .map(n -> new NoteResponse(n.getId(), n.getCaseId(), n.getAuthorUsername(), n.getNoteText(), n.getCreatedAt()))
                .collect(Collectors.toList());

        return new CaseResponse(
                entity.getId(),
                entity.getAlertId(),
                entity.getCaseNumber(),
                entity.getAssignedAnalyst(),
                entity.getStatus(),
                entity.getResolution(),
                entity.getResolutionReason(),
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                notes
        );
    }
}
