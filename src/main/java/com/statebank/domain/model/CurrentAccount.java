package com.statebank.domain.model;

import com.statebank.domain.exception.InsufficientFundsException;
import com.statebank.domain.exception.InvalidAmountException;

import java.math.BigDecimal;
import java.time.LocalDate;

public class CurrentAccount extends Account {

    private final BigDecimal overdraftLimit;

    public CurrentAccount(
            Long id,
            String iban,
            BigDecimal initialBalance,
            LocalDate createdAt,
            BigDecimal overdraftLimit
    ) {
        super(id, iban, initialBalance, createdAt);
        if (overdraftLimit == null || overdraftLimit.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidAmountException("Overdraft limit must be zero or positive");
        }
        this.overdraftLimit = normalizeMoney(overdraftLimit);
    }

    public BigDecimal getOverdraftLimit() {
        return overdraftLimit;
    }

    @Override
    public void withdraw(BigDecimal amount) {
        BigDecimal validAmount = validatePositiveAmount(amount);
        BigDecimal availableFunds = normalizeMoney(this.balance.add(this.overdraftLimit));

        if (validAmount.compareTo(availableFunds) > 0) {
            throw new InsufficientFundsException(getIban(), validAmount, availableFunds);
        }

        this.balance = normalizeMoney(this.balance.subtract(validAmount));
    }

    @Override
    public String getAccountType() {
        return "CURRENT";
    }
}
