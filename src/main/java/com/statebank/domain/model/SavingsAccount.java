package com.statebank.domain.model;

import com.statebank.domain.exception.InsufficientFundsException;
import com.statebank.domain.exception.InvalidAmountException;

import java.math.BigDecimal;
import java.time.LocalDate;

public class SavingsAccount extends Account {

    private final BigDecimal interestRate;

    public SavingsAccount(
            Long id,
            String iban,
            BigDecimal initialBalance,
            LocalDate createdAt,
            BigDecimal interestRate
    ) {
        super(id, iban, initialBalance, createdAt);
        if (interestRate == null || interestRate.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidAmountException("Interest rate must be zero or positive");
        }
        if (initialBalance.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidAmountException("Savings account initial balance cannot be negative");
        }
        this.interestRate = interestRate;
    }

    public BigDecimal getInterestRate() {
        return interestRate;
    }

    public BigDecimal calculateInterest() {
        if (this.balance.compareTo(BigDecimal.ZERO) <= 0 || this.interestRate.compareTo(BigDecimal.ZERO) == 0) {
            return normalizeMoney(BigDecimal.ZERO);
        }
        return normalizeMoney(this.balance.multiply(this.interestRate));
    }

    public void applyInterest() {
        BigDecimal interest = calculateInterest();
        if (interest.compareTo(BigDecimal.ZERO) > 0) {
            this.balance = normalizeMoney(this.balance.add(interest));
        }
    }

    @Override
    public void withdraw(BigDecimal amount) {
        BigDecimal validAmount = validatePositiveAmount(amount);
        if (validAmount.compareTo(this.balance) > 0) {
            throw new InsufficientFundsException(getIban(), validAmount, this.balance);
        }
        this.balance = normalizeMoney(this.balance.subtract(validAmount));
    }

    @Override
    public String getAccountType() {
        return "SAVINGS";
    }
}
