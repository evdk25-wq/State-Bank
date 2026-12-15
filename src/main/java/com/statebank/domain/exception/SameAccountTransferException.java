package com.statebank.domain.exception;

public class SameAccountTransferException extends DomainException {

    public SameAccountTransferException(String iban) {
        super("SAME_ACCOUNT_TRANSFER", "Source and target accounts must be different: " + iban);
    }
}
