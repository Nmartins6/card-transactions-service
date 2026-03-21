package com.portfolio.cardtransactions.service;

import com.portfolio.cardtransactions.domain.entity.Account;
import com.portfolio.cardtransactions.domain.entity.Card;
import com.portfolio.cardtransactions.domain.entity.Transaction;
import com.portfolio.cardtransactions.domain.enums.CardStatus;
import com.portfolio.cardtransactions.domain.enums.TransactionEventType;
import com.portfolio.cardtransactions.domain.enums.TransactionStatus;
import com.portfolio.cardtransactions.domain.enums.TransactionType;
import com.portfolio.cardtransactions.dto.request.TransactionAuthorizationRequest;
import com.portfolio.cardtransactions.exception.BusinessException;
import com.portfolio.cardtransactions.repository.jpa.AccountRepository;
import com.portfolio.cardtransactions.repository.jpa.CardRepository;
import com.portfolio.cardtransactions.repository.jpa.TransactionRepository;
import com.portfolio.cardtransactions.service.event.TransactionEventPayload;
import com.portfolio.cardtransactions.service.event.TransactionEventPublisher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private CardRepository cardRepository;

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TransactionEventPublisher transactionEventPublisher;

    @InjectMocks
    private TransactionService transactionService;

    @Captor
    private ArgumentCaptor<Transaction> transactionCaptor;

    @Captor
    private ArgumentCaptor<TransactionEventType> eventTypeCaptor;

    @Captor
    private ArgumentCaptor<TransactionEventPayload> eventPayloadCaptor;

    private Account account;
    private Card activeCard;
    private Card inactiveCard;

    @BeforeEach
    void setUp() {
        account = new Account(
                UUID.fromString("11111111-1111-1111-1111-111111111111"),
                "Ana Silva",
                new BigDecimal("1500.00"),
                "BRL",
                Instant.now(),
                Instant.now()
        );

        activeCard = new Card(
                UUID.fromString("aaaaaaaa-1111-1111-1111-111111111111"),
                account,
                "4111 **** **** 1024",
                "Ana Silva",
                "VISA",
                CardStatus.ACTIVE,
                new BigDecimal("3000.00"),
                new BigDecimal("3000.00"),
                Instant.now(),
                Instant.now()
        );

        inactiveCard = new Card(
                UUID.fromString("bbbbbbbb-2222-2222-2222-222222222222"),
                account,
                "5555 **** **** 2048",
                "Ana Silva",
                "MASTERCARD",
                CardStatus.INACTIVE,
                new BigDecimal("1000.00"),
                new BigDecimal("1000.00"),
                Instant.now(),
                Instant.now()
        );

        when(transactionRepository.save(any(Transaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void shouldAuthorizeDebitTransactionWhenCardIsActiveAndBalanceIsEnough() {
        TransactionAuthorizationRequest request = new TransactionAuthorizationRequest(
                activeCard.getId(),
                "AUTH-1001",
                "Supermarket Demo",
                new BigDecimal("125.50"),
                TransactionType.DEBIT
        );

        when(cardRepository.findById(activeCard.getId())).thenReturn(Optional.of(activeCard));
        when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Transaction transaction = transactionService.authorizeTransaction(request);

        assertThat(transaction.getTransactionStatus()).isEqualTo(TransactionStatus.APPROVED);
        assertThat(account.getBalance()).isEqualByComparingTo("1374.50");

        verify(transactionRepository).save(transactionCaptor.capture());
        verify(transactionEventPublisher).publish(eventTypeCaptor.capture(), eventPayloadCaptor.capture());

        assertThat(transactionCaptor.getValue().getReference()).isEqualTo("AUTH-1001");
        assertThat(eventTypeCaptor.getValue()).isEqualTo(TransactionEventType.AUTHORIZATION_APPROVED);
        assertThat(eventPayloadCaptor.getValue().transactionStatus()).isEqualTo(TransactionStatus.APPROVED);
    }

    @Test
    void shouldDeclineTransactionWhenCardIsInactive() {
        TransactionAuthorizationRequest request = new TransactionAuthorizationRequest(
                inactiveCard.getId(),
                "AUTH-1002",
                "Streaming Service",
                new BigDecimal("49.90"),
                TransactionType.CREDIT
        );

        when(cardRepository.findById(inactiveCard.getId())).thenReturn(Optional.of(inactiveCard));

        assertThatThrownBy(() -> transactionService.authorizeTransaction(request))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Card is not active");

        verify(transactionRepository).save(transactionCaptor.capture());
        verify(transactionEventPublisher).publish(eventTypeCaptor.capture(), eventPayloadCaptor.capture());
        verify(accountRepository, never()).save(any(Account.class));

        assertThat(transactionCaptor.getValue().getTransactionStatus()).isEqualTo(TransactionStatus.DECLINED);
        assertThat(transactionCaptor.getValue().getFailureReason()).isEqualTo("Card is not active");
        assertThat(eventTypeCaptor.getValue()).isEqualTo(TransactionEventType.AUTHORIZATION_DECLINED);
    }

    @Test
    void shouldDeclineCreditTransactionWhenAvailableLimitIsInsufficient() {
        activeCard.setAvailableLimit(new BigDecimal("30.00"));

        TransactionAuthorizationRequest request = new TransactionAuthorizationRequest(
                activeCard.getId(),
                "AUTH-1003",
                "Electronics Shop",
                new BigDecimal("90.00"),
                TransactionType.CREDIT
        );

        when(cardRepository.findById(activeCard.getId())).thenReturn(Optional.of(activeCard));

        assertThatThrownBy(() -> transactionService.authorizeTransaction(request))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Insufficient available limit");

        verify(transactionRepository).save(transactionCaptor.capture());
        verify(transactionEventPublisher).publish(eventTypeCaptor.capture(), eventPayloadCaptor.capture());

        assertThat(transactionCaptor.getValue().getTransactionStatus()).isEqualTo(TransactionStatus.DECLINED);
        assertThat(transactionCaptor.getValue().getFailureReason()).isEqualTo("Insufficient available limit");
        assertThat(eventTypeCaptor.getValue()).isEqualTo(TransactionEventType.AUTHORIZATION_DECLINED);
    }
}

