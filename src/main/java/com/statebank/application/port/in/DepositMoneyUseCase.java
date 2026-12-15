package com.statebank.application.port.in;

import com.statebank.application.dto.DepositCommand;
import com.statebank.domain.model.Transaction;

public interface DepositMoneyUseCase {

    Transaction deposit(DepositCommand command);
}
