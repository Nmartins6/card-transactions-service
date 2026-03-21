package com.portfolio.cardtransactions.service.event;

import com.portfolio.cardtransactions.domain.enums.TransactionEventType;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "app.event-logging.enabled", havingValue = "false")
public class NoOpTransactionEventPublisher implements TransactionEventPublisher {

    @Override
    public void publish(TransactionEventType eventType, TransactionEventPayload payload) {
    }
}

