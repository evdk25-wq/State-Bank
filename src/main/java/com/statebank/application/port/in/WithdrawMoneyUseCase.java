package com.statebank.application.port.in;

import com.statebank.application.dto.WithdrawCommand;
import com.statebank.domain.model.Transaction;

public interface WithdrawMoneyUseCase {

    Transaction withdraw(WithdrawCommand command);
}
