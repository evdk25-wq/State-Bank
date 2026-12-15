package com.statebank.application.service;

import com.statebank.application.dto.AuthChallengeResult;
import com.statebank.application.dto.AuthenticatedSessionResult;
import com.statebank.application.dto.LoginCommand;
import com.statebank.application.dto.VerifyOtpCommand;
import com.statebank.domain.exception.AuthenticationFailedException;
import com.statebank.domain.model.Client;
import com.statebank.domain.model.CurrentAccount;
import com.statebank.infrastructure.adapter.out.persistence.InMemoryClientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AuthenticateClientServiceTest {

    private static final String DEMO_IBAN = "FR7612345678901234567890123";

    private AuthenticateClientService authService;

    @BeforeEach
    void setUp() {
        InMemoryClientRepository clientRepository = new InMemoryClientRepository();
        Client client = new Client(1L, "Alice", "Martin");
        client.addAccount(new CurrentAccount(
                1L, DEMO_IBAN, new BigDecimal("1000.00"), LocalDate.now(), new BigDecimal("200.00")
        ));
        clientRepository.save(client);

        authService = new AuthenticateClientService(clientRepository);
    }

    @Test
    void shouldAuthenticateByIbanAndVerifyOtp() {
        AuthChallengeResult challenge = authService.login(new LoginCommand(DEMO_IBAN, "secret123"));
        AuthenticatedSessionResult session = authService.verifyOtp(
                new VerifyOtpCommand(challenge.challengeId(), challenge.demoOtpHint())
        );

        assertThat(session.clientId()).isEqualTo(1L);
        assertThat(session.primaryIban()).isEqualTo(DEMO_IBAN);
    }

    @Test
    void shouldAuthenticateByNumericCustomerId() {
        AuthChallengeResult challenge = authService.login(new LoginCommand("1", "secret123"));

        assertThat(challenge.clientId()).isEqualTo(1L);
        assertThat(challenge.challengeId()).isNotBlank();
    }

    @Test
    void shouldRejectInvalidOtpCode() {
        AuthChallengeResult challenge = authService.login(new LoginCommand("1", "secret123"));

        assertThatThrownBy(() -> authService.verifyOtp(new VerifyOtpCommand(challenge.challengeId(), "999999")))
                .isInstanceOf(AuthenticationFailedException.class);
    }

    @Test
    void shouldRejectUnknownClient() {
        assertThatThrownBy(() -> authService.login(new LoginCommand("FR7600000000000000000000000", "secret123")))
                .isInstanceOf(AuthenticationFailedException.class);
    }
}
