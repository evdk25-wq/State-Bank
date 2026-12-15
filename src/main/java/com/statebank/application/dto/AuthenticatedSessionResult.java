package com.statebank.application.dto;

public record AuthenticatedSessionResult(Long clientId, String clientName, String primaryIban) {
}
