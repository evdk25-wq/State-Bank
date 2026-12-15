package com.statebank.application.service;

import com.statebank.application.port.in.GetAccountUseCase;
import com.statebank.application.port.out.AccountRepository;
import com.statebank.application.port.out.TransactionRepository;
import com.statebank.domain.exception.AccountNotFoundException;
import com.statebank.domain.model.Account;
import com.statebank.domain.model.Transaction;

import java.util.List;
import java.util.Objects;

public class AccountQueryService implements GetAccountUseCase {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public AccountQueryService(AccountRepository accountRepository, TransactionRepository transactionRepository) {
        this.accountRepository = Objects.requireNonNull(accountRepository);
        this.transactionRepository = Objects.requireNonNull(transactionRepository);
    }

    @Override
    public Account getAccountByIban(String iban) {
        String normalizedIban = Account.normalizeIban(iban);
        return accountRepository.findByIban(normalizedIban)
                .orElseThrow(() -> new AccountNotFoundException(normalizedIban));
    }

    @Override
    public List<Transaction> getAccountTransactions(String iban) {
        Account account = getAccountByIban(iban);
        return transactionRepository.findByIban(account.getIban());
    }
}
