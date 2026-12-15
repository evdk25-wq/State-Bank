package com.statebank.infrastructure.adapter.in.web.dto;

import com.statebank.domain.model.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionResponse(
        String id,
        BigDecimal amount,
        LocalDateTime timestamp,
        TransactionType type,
        String sourceIban,
        String targetIban
) {
}
