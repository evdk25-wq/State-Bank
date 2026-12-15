package com.statebank.domain.model;

import com.statebank.domain.exception.InvalidAccountOperationException;
import com.statebank.domain.exception.InvalidAmountException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Objects;

public record Transaction(
        String id,
        BigDecimal amount,
        LocalDateTime timestamp,
        TransactionType type,
        String sourceIban,
        String targetIban
) {

    public Transaction {
        if (id == null || id.isBlank()) {
            throw new InvalidAccountOperationException("Transaction id must not be blank");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidAmountException("Transaction amount must be strictly positive");
        }
        Objects.requireNonNull(timestamp, "Transaction timestamp must not be null");
        Objects.requireNonNull(type, "Transaction type must not be null");

        amount = amount.setScale(2, RoundingMode.HALF_UP);
    }

    public static Transaction deposit(String id, String targetIban, BigDecimal amount, LocalDateTime timestamp) {
        return new Transaction(id, amount, timestamp, TransactionType.DEPOSIT, null, targetIban);
    }

    public static Transaction withdrawal(String id, String sourceIban, BigDecimal amount, LocalDateTime timestamp) {
        return new Transaction(id, amount, timestamp, TransactionType.WITHDRAWAL, sourceIban, null);
    }

    public static Transaction transfer(
            String id,
            String sourceIban,
            String targetIban,
            BigDecimal amount,
            LocalDateTime timestamp
    ) {
        return new Transaction(id, amount, timestamp, TransactionType.TRANSFER, sourceIban, targetIban);
    }
}
