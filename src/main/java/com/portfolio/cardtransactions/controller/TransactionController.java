package com.portfolio.cardtransactions.controller;

import com.portfolio.cardtransactions.dto.request.TransactionAuthorizationRequest;
import com.portfolio.cardtransactions.dto.response.TransactionAuthorizationResponse;
import com.portfolio.cardtransactions.dto.response.TransactionDetailsResponse;
import com.portfolio.cardtransactions.dto.response.TransactionSummaryResponse;
import com.portfolio.cardtransactions.mapper.TransactionMapper;
import com.portfolio.cardtransactions.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/transactions")
public class TransactionController {

    private final TransactionService transactionService;
    private final TransactionMapper transactionMapper;

    public TransactionController(TransactionService transactionService, TransactionMapper transactionMapper) {
        this.transactionService = transactionService;
        this.transactionMapper = transactionMapper;
    }

    @PostMapping("/authorize")
    public ResponseEntity<TransactionAuthorizationResponse> authorize(@Valid @RequestBody TransactionAuthorizationRequest request) {
        TransactionAuthorizationResponse response = transactionMapper.toAuthorizationResponse(
                transactionService.authorizeTransaction(request)
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public List<TransactionSummaryResponse> getTransactions(
            @RequestParam(required = false) UUID cardId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant endDate) {
        return transactionService.getTransactions(cardId, startDate, endDate)
                .stream()
                .map(transactionMapper::toSummaryResponse)
                .toList();
    }

    @GetMapping("/{id}")
    public TransactionDetailsResponse getTransactionById(@PathVariable UUID id) {
        return transactionMapper.toDetailsResponse(transactionService.getTransactionById(id));
    }
}

