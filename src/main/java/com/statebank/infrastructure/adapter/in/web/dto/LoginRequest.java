package com.statebank.infrastructure.adapter.in.web.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "Customer number or IBAN is required")
        String iban,

        @NotBlank(message = "Password is required")
        String password
) {
}
