package com.portfolio.cardtransactions.controller;

import com.portfolio.cardtransactions.dto.response.TransactionSummaryResponse;
import com.portfolio.cardtransactions.mapper.TransactionMapper;
import com.portfolio.cardtransactions.service.TransactionService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/cards")
public class CardTransactionController {

    private final TransactionService transactionService;
    private final TransactionMapper transactionMapper;

    public CardTransactionController(TransactionService transactionService, TransactionMapper transactionMapper) {
        this.transactionService = transactionService;
        this.transactionMapper = transactionMapper;
    }

    @GetMapping("/{cardId}/transactions")
    public List<TransactionSummaryResponse> getTransactionsByCardId(
            @PathVariable UUID cardId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant endDate) {
        return transactionService.getTransactionsByCardId(cardId, startDate, endDate)
                .stream()
                .map(transactionMapper::toSummaryResponse)
                .toList();
    }
}

