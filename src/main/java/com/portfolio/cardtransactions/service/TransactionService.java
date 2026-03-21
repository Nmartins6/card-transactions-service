package com.portfolio.cardtransactions.service;

import com.portfolio.cardtransactions.domain.entity.Account;
import com.portfolio.cardtransactions.domain.entity.Card;
import com.portfolio.cardtransactions.domain.entity.Transaction;
import com.portfolio.cardtransactions.domain.enums.CardStatus;
import com.portfolio.cardtransactions.domain.enums.TransactionEventType;
import com.portfolio.cardtransactions.domain.enums.TransactionStatus;
import com.portfolio.cardtransactions.domain.enums.TransactionType;
import com.portfolio.cardtransactions.dto.request.TransactionAuthorizationRequest;
import com.portfolio.cardtransactions.exception.BadRequestException;
import com.portfolio.cardtransactions.exception.BusinessException;
import com.portfolio.cardtransactions.exception.ResourceNotFoundException;
import com.portfolio.cardtransactions.repository.jpa.AccountRepository;
import com.portfolio.cardtransactions.repository.jpa.CardRepository;
import com.portfolio.cardtransactions.repository.jpa.TransactionRepository;
import com.portfolio.cardtransactions.service.event.TransactionEventPayload;
import com.portfolio.cardtransactions.service.event.TransactionEventPublisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class TransactionService {

    private static final Logger LOGGER = LoggerFactory.getLogger(TransactionService.class);

    private final TransactionRepository transactionRepository;
    private final CardRepository cardRepository;
    private final AccountRepository accountRepository;
    private final TransactionEventPublisher transactionEventPublisher;

    public TransactionService(TransactionRepository transactionRepository,
                              CardRepository cardRepository,
                              AccountRepository accountRepository,
                              TransactionEventPublisher transactionEventPublisher) {
        this.transactionRepository = transactionRepository;
        this.cardRepository = cardRepository;
        this.accountRepository = accountRepository;
        this.transactionEventPublisher = transactionEventPublisher;
    }

    @Transactional(noRollbackFor = BusinessException.class)
    public Transaction authorizeTransaction(TransactionAuthorizationRequest request) {
        Card card = cardRepository.findById(request.cardId())
                .orElseThrow(() -> {
                    publishDeclinedEvent(null, request, "Card not found");
                    return new ResourceNotFoundException("Card", request.cardId().toString());
                });

        if (card.getStatus() != CardStatus.ACTIVE) {
            throw declineTransaction(card, request, "Card is not active", "CARD_INACTIVE");
        }

        if (request.transactionType() == TransactionType.DEBIT) {
            validateBalance(card, request);
        } else {
            validateAvailableLimit(card, request);
        }

        Transaction transaction = buildTransaction(card, request, TransactionStatus.APPROVED, null);

        applyFinancialUpdate(card, request);
        transactionRepository.save(transaction);

        LOGGER.info("Transaction approved. transactionId={}, reference={}", transaction.getId(), transaction.getReference());
        publishApprovedEvent(transaction);

        return transaction;
    }

    @Transactional(readOnly = true)
    public List<Transaction> getTransactions(UUID cardId, Instant startDate, Instant endDate) {
        validateDateRange(startDate, endDate);

        if (cardId != null) {
            ensureCardExists(cardId);
            return findTransactionsByCardAndPeriod(cardId, startDate, endDate);
        }

        return findTransactionsByPeriod(startDate, endDate);
    }

    @Transactional(readOnly = true)
    public Transaction getTransactionById(UUID transactionId) {
        return transactionRepository.findById(transactionId)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction", transactionId.toString()));
    }

    @Transactional(readOnly = true)
    public List<Transaction> getTransactionsByCardId(UUID cardId, Instant startDate, Instant endDate) {
        ensureCardExists(cardId);
        validateDateRange(startDate, endDate);
        return findTransactionsByCardAndPeriod(cardId, startDate, endDate);
    }

    private void validateBalance(Card card, TransactionAuthorizationRequest request) {
        if (card.getAccount().getBalance().compareTo(request.amount()) < 0) {
            throw declineTransaction(card, request, "Insufficient account balance", "INSUFFICIENT_BALANCE");
        }
    }

    private void validateAvailableLimit(Card card, TransactionAuthorizationRequest request) {
        if (card.getAvailableLimit().compareTo(request.amount()) < 0) {
            throw declineTransaction(card, request, "Insufficient available limit", "INSUFFICIENT_LIMIT");
        }
    }

    private void applyFinancialUpdate(Card card, TransactionAuthorizationRequest request) {
        Account account = card.getAccount();

        if (request.transactionType() == TransactionType.DEBIT) {
            account.setBalance(account.getBalance().subtract(request.amount()));
            account.setUpdatedAt(Instant.now());
            accountRepository.save(account);
            return;
        }

        card.setAvailableLimit(card.getAvailableLimit().subtract(request.amount()));
        card.setUpdatedAt(Instant.now());
        cardRepository.save(card);
    }

    private BusinessException declineTransaction(Card card, TransactionAuthorizationRequest request, String reason, String errorCode) {
        Transaction transaction = buildTransaction(card, request, TransactionStatus.DECLINED, reason);
        transactionRepository.save(transaction);

        LOGGER.warn("Transaction declined. transactionId={}, reference={}, reason={}",
                transaction.getId(),
                transaction.getReference(),
                reason);

        publishDeclinedEvent(transaction, request, reason);

        return new BusinessException(errorCode, reason, HttpStatus.UNPROCESSABLE_ENTITY, transaction.getId());
    }

    private Transaction buildTransaction(Card card,
                                         TransactionAuthorizationRequest request,
                                         TransactionStatus status,
                                         String failureReason) {
        Transaction transaction = new Transaction();
        transaction.setId(UUID.randomUUID());
        transaction.setCard(card);
        transaction.setAccount(card.getAccount());
        transaction.setReference(request.reference());
        transaction.setMerchantName(request.merchantName());
        transaction.setAmount(request.amount());
        transaction.setTransactionType(request.transactionType());
        transaction.setTransactionStatus(status);
        transaction.setFailureReason(failureReason);
        transaction.setCreatedAt(Instant.now());
        return transaction;
    }

    private List<Transaction> findTransactionsByPeriod(Instant startDate, Instant endDate) {
        if (startDate != null && endDate != null) {
            return transactionRepository.findAllByCreatedAtBetweenOrderByCreatedAtDesc(startDate, endDate);
        }

        if (startDate != null) {
            return transactionRepository.findAllByCreatedAtGreaterThanEqualOrderByCreatedAtDesc(startDate);
        }

        if (endDate != null) {
            return transactionRepository.findAllByCreatedAtLessThanEqualOrderByCreatedAtDesc(endDate);
        }

        return transactionRepository.findAllByOrderByCreatedAtDesc();
    }

    private List<Transaction> findTransactionsByCardAndPeriod(UUID cardId, Instant startDate, Instant endDate) {
        if (startDate != null && endDate != null) {
            return transactionRepository.findAllByCardIdAndCreatedAtBetweenOrderByCreatedAtDesc(cardId, startDate, endDate);
        }

        if (startDate != null) {
            return transactionRepository.findAllByCardIdAndCreatedAtGreaterThanEqualOrderByCreatedAtDesc(cardId, startDate);
        }

        if (endDate != null) {
            return transactionRepository.findAllByCardIdAndCreatedAtLessThanEqualOrderByCreatedAtDesc(cardId, endDate);
        }

        return transactionRepository.findAllByCardIdOrderByCreatedAtDesc(cardId);
    }

    private void validateDateRange(Instant startDate, Instant endDate) {
        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            throw new BadRequestException("startDate must be before or equal to endDate");
        }
    }

    private void ensureCardExists(UUID cardId) {
        if (!cardRepository.existsById(cardId)) {
            throw new ResourceNotFoundException("Card", cardId.toString());
        }
    }

    private void publishApprovedEvent(Transaction transaction) {
        transactionEventPublisher.publish(
                TransactionEventType.AUTHORIZATION_APPROVED,
                new TransactionEventPayload(
                        transaction.getId(),
                        transaction.getCard().getId(),
                        transaction.getReference(),
                        transaction.getMerchantName(),
                        transaction.getAmount(),
                        transaction.getTransactionType(),
                        transaction.getTransactionStatus(),
                        "Transaction approved",
                        null
                )
        );
    }

    private void publishDeclinedEvent(Transaction transaction, TransactionAuthorizationRequest request, String reason) {
        transactionEventPublisher.publish(
                TransactionEventType.AUTHORIZATION_DECLINED,
                new TransactionEventPayload(
                        transaction != null ? transaction.getId() : null,
                        request.cardId(),
                        request.reference(),
                        request.merchantName(),
                        request.amount(),
                        request.transactionType(),
                        TransactionStatus.DECLINED,
                        "Transaction declined",
                        reason
                )
        );
    }
}

