package com.portfolio.cardtransactions.mapper;

import com.portfolio.cardtransactions.domain.entity.Transaction;
import com.portfolio.cardtransactions.dto.response.TransactionAuthorizationResponse;
import com.portfolio.cardtransactions.dto.response.TransactionDetailsResponse;
import com.portfolio.cardtransactions.dto.response.TransactionSummaryResponse;
import org.springframework.stereotype.Component;

@Component
public class TransactionMapper {

    public TransactionAuthorizationResponse toAuthorizationResponse(Transaction transaction) {
        return new TransactionAuthorizationResponse(
                transaction.getId(),
                transaction.getReference(),
                transaction.getTransactionStatus(),
                "Transaction authorized successfully",
                transaction.getAmount(),
                transaction.getTransactionType(),
                transaction.getAccount().getBalance(),
                transaction.getCard().getAvailableLimit(),
                transaction.getCreatedAt()
        );
    }

    public TransactionSummaryResponse toSummaryResponse(Transaction transaction) {
        return new TransactionSummaryResponse(
                transaction.getId(),
                transaction.getReference(),
                transaction.getMerchantName(),
                transaction.getAmount(),
                transaction.getTransactionType(),
                transaction.getTransactionStatus(),
                transaction.getCreatedAt()
        );
    }

    public TransactionDetailsResponse toDetailsResponse(Transaction transaction) {
        return new TransactionDetailsResponse(
                transaction.getId(),
                transaction.getCard().getId(),
                transaction.getCard().getCardNumberMask(),
                transaction.getAccount().getId(),
                transaction.getReference(),
                transaction.getMerchantName(),
                transaction.getAmount(),
                transaction.getTransactionType(),
                transaction.getTransactionStatus(),
                transaction.getFailureReason(),
                transaction.getCreatedAt()
        );
    }
}

