package com.statebank.domain.model;

import com.statebank.domain.exception.InvalidAccountOperationException;
import com.statebank.domain.exception.InvalidAmountException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public abstract class Account {

    protected static final int MONETARY_SCALE = 2;
    protected static final RoundingMode ROUNDING_MODE = RoundingMode.HALF_UP;

    private final Long id;
    private final String iban;
    protected BigDecimal balance;
    private final LocalDate createdAt;
    private final List<Transaction> transactions;

    protected Account(Long id, String iban, BigDecimal initialBalance, LocalDate createdAt) {
        if (id == null || id <= 0) {
            throw new InvalidAccountOperationException("Account id must be positive");
        }
        if (iban == null || iban.isBlank()) {
            throw new InvalidAccountOperationException("Account IBAN must not be blank");
        }
        if (initialBalance == null) {
            throw new InvalidAmountException("Initial balance must not be null");
        }
        Objects.requireNonNull(createdAt, "Account creation date must not be null");

        this.id = id;
        this.iban = normalizeIban(iban);
        this.balance = normalizeMoney(initialBalance);
        this.createdAt = createdAt;
        this.transactions = new ArrayList<>();
    }

    public abstract void withdraw(BigDecimal amount);

    public void deposit(BigDecimal amount) {
        BigDecimal validAmount = validatePositiveAmount(amount);
        this.balance = normalizeMoney(this.balance.add(validAmount));
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public Long getId() {
        return id;
    }

    public String getIban() {
        return iban;
    }

    public LocalDate getCreatedAt() {
        return createdAt;
    }

    public void recordTransaction(Transaction transaction) {
        Objects.requireNonNull(transaction, "Transaction must not be null");
        this.transactions.add(transaction);
    }

    public List<Transaction> getTransactions() {
        return Collections.unmodifiableList(transactions);
    }

    public abstract String getAccountType();

    protected static BigDecimal validatePositiveAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidAmountException("Amount must be strictly positive");
        }
        return normalizeMoney(amount);
    }

    protected static BigDecimal normalizeMoney(BigDecimal value) {
        return value.setScale(MONETARY_SCALE, ROUNDING_MODE);
    }

    public static String normalizeIban(String rawIban) {
        return rawIban == null ? "" : rawIban.replaceAll("\\s+", "").toUpperCase();
    }
}
