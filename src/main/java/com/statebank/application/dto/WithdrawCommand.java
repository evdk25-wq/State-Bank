package com.statebank.application.dto;

import java.math.BigDecimal;

public record WithdrawCommand(String iban, BigDecimal amount) {
}
