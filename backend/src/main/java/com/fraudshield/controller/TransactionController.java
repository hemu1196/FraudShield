package com.fraudshield.controller;

import com.fraudshield.dto.TransactionDtos.*;
import com.fraudshield.service.TransactionProcessingService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/transactions")
public class TransactionController {

    private final TransactionProcessingService transactionService;

    public TransactionController(TransactionProcessingService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping("/ingest")
    public ResponseEntity<TransactionResponse> ingestTransaction(@Valid @RequestBody TransactionIngestRequest request) {
        return ResponseEntity.ok(transactionService.processTransaction(request));
    }

    @GetMapping
    public ResponseEntity<Page<TransactionResponse>> getTransactions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(page, Math.min(size, 100));
        return ResponseEntity.ok(transactionService.getTransactions(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TransactionResponse> getTransactionById(@PathVariable String id) {
        return ResponseEntity.ok(transactionService.getTransactionById(id));
    }
}
