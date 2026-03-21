package com.portfolio.cardtransactions.repository.jpa;

import com.portfolio.cardtransactions.domain.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface AccountRepository extends JpaRepository<Account, UUID> {
}

