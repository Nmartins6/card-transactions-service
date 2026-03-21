package com.portfolio.cardtransactions.service.event;

import com.portfolio.cardtransactions.domain.enums.TransactionEventType;

public interface TransactionEventPublisher {

    void publish(TransactionEventType eventType, TransactionEventPayload payload);
}

