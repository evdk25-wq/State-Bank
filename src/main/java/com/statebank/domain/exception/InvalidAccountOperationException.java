package com.statebank.domain.exception;

public class InvalidAccountOperationException extends DomainException {

    public InvalidAccountOperationException(String message) {
        super("INVALID_ACCOUNT_OPERATION", message);
    }
}
