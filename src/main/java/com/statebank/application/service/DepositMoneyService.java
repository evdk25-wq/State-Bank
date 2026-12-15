package com.statebank.application.service;

import com.statebank.application.dto.DepositCommand;
import com.statebank.application.port.in.DepositMoneyUseCase;
import com.statebank.application.port.out.AccountRepository;
import com.statebank.application.port.out.TransactionRepository;
import com.statebank.domain.exception.AccountNotFoundException;
import com.statebank.domain.model.Account;
import com.statebank.domain.model.Transaction;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public class DepositMoneyService implements DepositMoneyUseCase {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final Clock clock;

    public DepositMoneyService(AccountRepository accountRepository, TransactionRepository transactionRepository) {
        this(accountRepository, transactionRepository, Clock.systemDefaultZone());
    }

    public DepositMoneyService(
            AccountRepository accountRepository,
            TransactionRepository transactionRepository,
            Clock clock
    ) {
        this.accountRepository = Objects.requireNonNull(accountRepository);
        this.transactionRepository = Objects.requireNonNull(transactionRepository);
        this.clock = Objects.requireNonNull(clock);
    }

    @Override
    public Transaction deposit(DepositCommand command) {
        Objects.requireNonNull(command, "DepositCommand must not be null");

        String normalizedIban = Account.normalizeIban(command.iban());
        Account account = accountRepository.findByIban(normalizedIban)
                .orElseThrow(() -> new AccountNotFoundException(normalizedIban));

        account.deposit(command.amount());

        Transaction transaction = Transaction.deposit(
                UUID.randomUUID().toString(),
                account.getIban(),
                command.amount(),
                LocalDateTime.now(clock)
        );
        account.recordTransaction(transaction);

        accountRepository.save(account);
        return transactionRepository.save(transaction);
    }
}
