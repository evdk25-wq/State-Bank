package com.statebank.application.port.in;

import com.statebank.application.dto.TransferCommand;
import com.statebank.domain.model.Transaction;

public interface TransferMoneyUseCase {

    Transaction transfer(TransferCommand command);
}
