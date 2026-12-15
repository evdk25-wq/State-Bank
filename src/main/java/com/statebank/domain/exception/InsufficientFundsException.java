package com.statebank.domain.exception;

import java.math.BigDecimal;

public class InsufficientFundsException extends DomainException {

    public InsufficientFundsException(String iban, BigDecimal requestedAmount, BigDecimal availableAmount) {
        super(
                "INSUFFICIENT_FUNDS",
                String.format(
                        "Insufficient funds on account %s: requested %s, available %s",
                        iban, requestedAmount, availableAmount
                )
        );
    }
}
