package com.portfolio.cardtransactions.service.event;

import com.portfolio.cardtransactions.domain.document.TransactionEventLog;
import com.portfolio.cardtransactions.domain.enums.TransactionEventType;
import com.portfolio.cardtransactions.repository.mongo.TransactionEventLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
@ConditionalOnProperty(name = "app.event-logging.enabled", havingValue = "true", matchIfMissing = true)
public class MongoTransactionEventPublisher implements TransactionEventPublisher {

    private static final Logger LOGGER = LoggerFactory.getLogger(MongoTransactionEventPublisher.class);

    private final TransactionEventLogRepository transactionEventLogRepository;

    public MongoTransactionEventPublisher(TransactionEventLogRepository transactionEventLogRepository) {
        this.transactionEventLogRepository = transactionEventLogRepository;
    }

    @Override
    public void publish(TransactionEventType eventType, TransactionEventPayload payload) {
        TransactionEventLog eventLog = new TransactionEventLog();
        eventLog.setTransactionId(payload.transactionId());
        eventLog.setCardId(payload.cardId());
        eventLog.setReference(payload.reference());
        eventLog.setEventType(eventType);
        eventLog.setTransactionType(payload.transactionType());
        eventLog.setTransactionStatus(payload.transactionStatus());
        eventLog.setMessage(payload.message());
        eventLog.setFailureReason(payload.failureReason());
        eventLog.setCreatedAt(Instant.now());
        eventLog.setMetadata(buildMetadata(payload));

        try {
            transactionEventLogRepository.save(eventLog);
        } catch (Exception exception) {
            LOGGER.warn("Could not persist transaction event log for reference {}", payload.reference(), exception);
        }
    }

    private Map<String, String> buildMetadata(TransactionEventPayload payload) {
        Map<String, String> metadata = new LinkedHashMap<>();
        metadata.put("merchantName", payload.merchantName());
        metadata.put("amount", payload.amount().toPlainString());
        metadata.put("transactionType", payload.transactionType().name());
        metadata.put("transactionStatus", payload.transactionStatus().name());
        return metadata;
    }
}

