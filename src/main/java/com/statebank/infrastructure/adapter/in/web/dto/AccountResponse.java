package com.statebank.infrastructure.adapter.in.web.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record AccountResponse(
        Long id,
        String iban,
        String accountType,
        BigDecimal balance,
        LocalDate createdAt,
        BigDecimal overdraftLimit,
        BigDecimal interestRate
) {
}
