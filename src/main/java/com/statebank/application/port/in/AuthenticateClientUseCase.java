package com.statebank.application.port.in;

import com.statebank.application.dto.AuthChallengeResult;
import com.statebank.application.dto.AuthenticatedSessionResult;
import com.statebank.application.dto.LoginCommand;
import com.statebank.application.dto.VerifyOtpCommand;

public interface AuthenticateClientUseCase {

    AuthChallengeResult login(LoginCommand command);

    AuthenticatedSessionResult verifyOtp(VerifyOtpCommand command);
}
