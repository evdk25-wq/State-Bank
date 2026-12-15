package com.statebank.application.dto;

public record AuthChallengeResult(String challengeId, Long clientId, String clientName, String demoOtpHint) {
}
