package com.statebank.application.port.in;

import com.statebank.domain.model.Account;

public interface ApplySavingsInterestUseCase {

    Account applyInterest(String iban);
}
