package com.portfolio.cardtransactions.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.portfolio.cardtransactions.dto.request.TransactionAuthorizationRequest;
import com.portfolio.cardtransactions.domain.enums.TransactionType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class TransactionControllerIntegrationTest {

    private static final String ACTIVE_CARD_ID = "aaaaaaaa-1111-1111-1111-111111111111";
    private static final String INACTIVE_CARD_ID = "bbbbbbbb-2222-2222-2222-222222222222";
    private static final String LOW_LIMIT_CARD_ID = "cccccccc-3333-3333-3333-333333333333";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldAuthorizeTransactionSuccessfully() throws Exception {
        TransactionAuthorizationRequest request = new TransactionAuthorizationRequest(
                java.util.UUID.fromString(ACTIVE_CARD_ID),
                "AUTH-INT-1001",
                "Book Store",
                new BigDecimal("120.00"),
                TransactionType.DEBIT
        );

        mockMvc.perform(post("/api/v1/transactions/authorize")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.reference", is("AUTH-INT-1001")))
                .andExpect(jsonPath("$.status", is("APPROVED")))
                .andExpect(jsonPath("$.availableBalance", is(2380.00)));
    }

    @Test
    void shouldReturnUnprocessableEntityWhenCardIsInactive() throws Exception {
        TransactionAuthorizationRequest request = new TransactionAuthorizationRequest(
                java.util.UUID.fromString(INACTIVE_CARD_ID),
                "AUTH-INT-1002",
                "Gas Station",
                new BigDecimal("50.00"),
                TransactionType.CREDIT
        );

        mockMvc.perform(post("/api/v1/transactions/authorize")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.errorCode", is("CARD_INACTIVE")))
                .andExpect(jsonPath("$.transactionId").isNotEmpty());
    }

    @Test
    void shouldReturnUnprocessableEntityWhenAvailableLimitIsInsufficient() throws Exception {
        TransactionAuthorizationRequest request = new TransactionAuthorizationRequest(
                java.util.UUID.fromString(LOW_LIMIT_CARD_ID),
                "AUTH-INT-1003",
                "Airline Tickets",
                new BigDecimal("180.00"),
                TransactionType.CREDIT
        );

        mockMvc.perform(post("/api/v1/transactions/authorize")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.errorCode", is("INSUFFICIENT_LIMIT")))
                .andExpect(jsonPath("$.message", is("Insufficient available limit")));
    }

    @Test
    void shouldReturnCardTransactionHistory() throws Exception {
        TransactionAuthorizationRequest firstRequest = new TransactionAuthorizationRequest(
                java.util.UUID.fromString(ACTIVE_CARD_ID),
                "AUTH-INT-2001",
                "Pharmacy",
                new BigDecimal("45.00"),
                TransactionType.DEBIT
        );

        TransactionAuthorizationRequest secondRequest = new TransactionAuthorizationRequest(
                java.util.UUID.fromString(ACTIVE_CARD_ID),
                "AUTH-INT-2002",
                "Cinema",
                new BigDecimal("60.00"),
                TransactionType.CREDIT
        );

        mockMvc.perform(post("/api/v1/transactions/authorize")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(firstRequest)));

        mockMvc.perform(post("/api/v1/transactions/authorize")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(secondRequest)));

        mockMvc.perform(get("/api/v1/cards/{cardId}/transactions", ACTIVE_CARD_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].reference").exists());
    }

    @Test
    void shouldReturnBadRequestForInvalidPayload() throws Exception {
        String invalidRequest = """
                {
                  "cardId": null,
                  "reference": "",
                  "merchantName": "",
                  "amount": 0,
                  "transactionType": null
                }
                """;

        mockMvc.perform(post("/api/v1/transactions/authorize")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidRequest))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode", is("VALIDATION_ERROR")))
                .andExpect(jsonPath("$.fieldErrors", hasSize(5)));
    }
}

