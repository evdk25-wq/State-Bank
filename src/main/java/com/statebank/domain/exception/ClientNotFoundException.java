package com.statebank.domain.exception;

public class ClientNotFoundException extends DomainException {

    public ClientNotFoundException(Long clientId) {
        super("CLIENT_NOT_FOUND", "Client not found with id: " + clientId);
    }
}
