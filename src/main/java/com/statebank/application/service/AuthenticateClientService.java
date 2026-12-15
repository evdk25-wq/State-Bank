package com.statebank.application.service;

import com.statebank.application.dto.AuthChallengeResult;
import com.statebank.application.dto.AuthenticatedSessionResult;
import com.statebank.application.dto.LoginCommand;
import com.statebank.application.dto.VerifyOtpCommand;
import com.statebank.application.port.in.AuthenticateClientUseCase;
import com.statebank.application.port.out.ClientRepository;
import com.statebank.domain.exception.AuthenticationFailedException;
import com.statebank.domain.model.Account;
import com.statebank.domain.model.Client;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class AuthenticateClientService implements AuthenticateClientUseCase {

    private static final int MIN_PASSWORD_LENGTH = 6;
    private static final String DEMO_OTP_CODE = "123456";

    private final ClientRepository clientRepository;
    private final Map<String, PendingChallenge> pendingChallenges = new ConcurrentHashMap<>();

    public AuthenticateClientService(ClientRepository clientRepository) {
        this.clientRepository = Objects.requireNonNull(clientRepository);
    }

    @Override
    public AuthChallengeResult login(LoginCommand command) {
        if (command == null || command.identifier() == null || command.identifier().isBlank()) {
            throw new AuthenticationFailedException("Customer number or IBAN is required");
        }
        if (command.password() == null || command.password().length() < MIN_PASSWORD_LENGTH) {
            throw new AuthenticationFailedException("Invalid credentials");
        }

        Client client = resolveClient(command.identifier())
                .orElseThrow(() -> new AuthenticationFailedException("Unknown customer number or IBAN"));

        String primaryIban = client.getAccounts().isEmpty()
                ? null
                : client.getAccounts().get(0).getIban();

        String challengeId = UUID.randomUUID().toString();
        pendingChallenges.put(
                challengeId,
                new PendingChallenge(client.getId(), client.getFullName(), primaryIban, DEMO_OTP_CODE)
        );

        return new AuthChallengeResult(challengeId, client.getId(), client.getFullName(), DEMO_OTP_CODE);
    }

    @Override
    public AuthenticatedSessionResult verifyOtp(VerifyOtpCommand command) {
        if (command == null || command.challengeId() == null || command.otpCode() == null) {
            throw new AuthenticationFailedException("OTP verification data is incomplete");
        }

        PendingChallenge challenge = pendingChallenges.get(command.challengeId());
        if (challenge == null) {
            throw new AuthenticationFailedException("Authentication session expired or unknown");
        }

        String submitted = command.otpCode().trim();
        if (!challenge.expectedOtp().equals(submitted)) {
            throw new AuthenticationFailedException("Invalid 6-digit OTP code");
        }

        pendingChallenges.remove(command.challengeId());
        return new AuthenticatedSessionResult(challenge.clientId(), challenge.clientName(), challenge.primaryIban());
    }

    private Optional<Client> resolveClient(String rawIdentifier) {
        String trimmed = rawIdentifier.trim();

        if (trimmed.matches("\\d+")) {
            try {
                long clientId = Long.parseLong(trimmed);
                return clientRepository.findById(clientId);
            } catch (NumberFormatException ignored) {
                return Optional.empty();
            }
        }

        String normalizedIban = Account.normalizeIban(trimmed);
        return clientRepository.findAll().stream()
                .filter(client -> client.getAccounts().stream()
                        .anyMatch(acc -> acc.getIban().equals(normalizedIban)))
                .findFirst();
    }

    private record PendingChallenge(Long clientId, String clientName, String primaryIban, String expectedOtp) {
    }
}
