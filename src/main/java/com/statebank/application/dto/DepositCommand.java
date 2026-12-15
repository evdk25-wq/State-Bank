package com.statebank.application.dto;

import java.math.BigDecimal;

public record DepositCommand(String iban, BigDecimal amount) {
}
