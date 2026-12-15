package com.statebank.application.dto;

public record VerifyOtpCommand(String challengeId, String otpCode) {
}
