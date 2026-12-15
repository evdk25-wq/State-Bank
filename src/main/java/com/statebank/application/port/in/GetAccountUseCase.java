package com.statebank.application.port.in;

import com.statebank.domain.model.Account;
import com.statebank.domain.model.Transaction;

import java.util.List;

public interface GetAccountUseCase {

    Account getAccountByIban(String iban);

    List<Transaction> getAccountTransactions(String iban);
}
