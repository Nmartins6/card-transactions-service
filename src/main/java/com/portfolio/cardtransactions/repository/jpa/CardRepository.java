package com.portfolio.cardtransactions.repository.jpa;

import com.portfolio.cardtransactions.domain.entity.Card;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CardRepository extends JpaRepository<Card, UUID> {
}

