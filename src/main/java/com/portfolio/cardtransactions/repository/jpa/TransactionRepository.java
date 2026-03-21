package com.portfolio.cardtransactions.repository.jpa;

import com.portfolio.cardtransactions.domain.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface TransactionRepository extends JpaRepository<Transaction, UUID> {

    List<Transaction> findAllByOrderByCreatedAtDesc();

    List<Transaction> findAllByCreatedAtBetweenOrderByCreatedAtDesc(Instant startDate, Instant endDate);

    List<Transaction> findAllByCreatedAtGreaterThanEqualOrderByCreatedAtDesc(Instant startDate);

    List<Transaction> findAllByCreatedAtLessThanEqualOrderByCreatedAtDesc(Instant endDate);

    List<Transaction> findAllByCardIdOrderByCreatedAtDesc(UUID cardId);

    List<Transaction> findAllByCardIdAndCreatedAtBetweenOrderByCreatedAtDesc(UUID cardId, Instant startDate, Instant endDate);

    List<Transaction> findAllByCardIdAndCreatedAtGreaterThanEqualOrderByCreatedAtDesc(UUID cardId, Instant startDate);

    List<Transaction> findAllByCardIdAndCreatedAtLessThanEqualOrderByCreatedAtDesc(UUID cardId, Instant endDate);
}

