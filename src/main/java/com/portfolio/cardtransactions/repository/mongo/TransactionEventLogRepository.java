package com.portfolio.cardtransactions.repository.mongo;

import com.portfolio.cardtransactions.domain.document.TransactionEventLog;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface TransactionEventLogRepository extends MongoRepository<TransactionEventLog, String> {
}

