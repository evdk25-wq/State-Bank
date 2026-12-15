package com.statebank.infrastructure.adapter.in.web.dto;

import jakarta.validation.constraints.NotBlank;

public record VerifyOtpRequest(
        @NotBlank(message = "Challenge id is required")
        String challengeId,

        @NotBlank(message = "OTP code is required")
        String code
) {
}
