package com.statebank.application.dto;

import java.math.BigDecimal;

public record TransferCommand(String sourceIban, String targetIban, BigDecimal amount) {
}
