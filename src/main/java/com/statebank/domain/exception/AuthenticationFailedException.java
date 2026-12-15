package com.statebank.domain.exception;

public class AuthenticationFailedException extends DomainException {

    public AuthenticationFailedException(String message) {
        super("AUTHENTICATION_FAILED", message);
    }
}
