package com.statebank.domain.exception;

public class AccountNotFoundException extends DomainException {

    public AccountNotFoundException(String iban) {
        super("ACCOUNT_NOT_FOUND", "Account not found for IBAN: " + iban);
    }
}
