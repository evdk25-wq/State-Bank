package com.statebank.infrastructure.adapter.in.web;

import com.statebank.application.dto.AuthChallengeResult;
import com.statebank.application.dto.AuthenticatedSessionResult;
import com.statebank.application.dto.LoginCommand;
import com.statebank.application.dto.VerifyOtpCommand;
import com.statebank.application.port.in.AuthenticateClientUseCase;
import com.statebank.infrastructure.adapter.in.web.dto.LoginRequest;
import com.statebank.infrastructure.adapter.in.web.dto.VerifyOtpRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticateClientUseCase authenticateClientUseCase;

    public AuthController(AuthenticateClientUseCase authenticateClientUseCase) {
        this.authenticateClientUseCase = authenticateClientUseCase;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthChallengeResult> login(@Valid @RequestBody LoginRequest request) {
        AuthChallengeResult result = authenticateClientUseCase.login(
                new LoginCommand(request.iban(), request.password())
        );
        return ResponseEntity.ok(result);
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<AuthenticatedSessionResult> verifyOtp(@Valid @RequestBody VerifyOtpRequest request) {
        AuthenticatedSessionResult result = authenticateClientUseCase.verifyOtp(
                new VerifyOtpCommand(request.challengeId(), request.code())
        );
        return ResponseEntity.ok(result);
    }
}
