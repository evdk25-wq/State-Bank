package com.statebank.application.service;

import com.statebank.application.dto.TransferCommand;
import com.statebank.application.port.in.TransferMoneyUseCase;
import com.statebank.application.port.out.AccountRepository;
import com.statebank.application.port.out.TransactionRepository;
import com.statebank.domain.exception.AccountNotFoundException;
import com.statebank.domain.exception.SameAccountTransferException;
import com.statebank.domain.model.Account;
import com.statebank.domain.model.Transaction;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public class TransferMoneyService implements TransferMoneyUseCase {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final Clock clock;

    public TransferMoneyService(AccountRepository accountRepository, TransactionRepository transactionRepository) {
        this(accountRepository, transactionRepository, Clock.systemDefaultZone());
    }

    public TransferMoneyService(
            AccountRepository accountRepository,
            TransactionRepository transactionRepository,
            Clock clock
    ) {
        this.accountRepository = Objects.requireNonNull(accountRepository);
        this.transactionRepository = Objects.requireNonNull(transactionRepository);
        this.clock = Objects.requireNonNull(clock);
    }

    @Override
    public Transaction transfer(TransferCommand command) {
        Objects.requireNonNull(command, "TransferCommand must not be null");

        String sourceIban = Account.normalizeIban(command.sourceIban());
        String targetIban = Account.normalizeIban(command.targetIban());

        if (sourceIban.equals(targetIban)) {
            throw new SameAccountTransferException(sourceIban);
        }

        Account sourceAccount = accountRepository.findByIban(sourceIban)
                .orElseThrow(() -> new AccountNotFoundException(sourceIban));
        Account targetAccount = accountRepository.findByIban(targetIban)
                .orElseThrow(() -> new AccountNotFoundException(targetIban));

        sourceAccount.withdraw(command.amount());
        targetAccount.deposit(command.amount());

        Transaction transaction = Transaction.transfer(
                UUID.randomUUID().toString(),
                sourceAccount.getIban(),
                targetAccount.getIban(),
                command.amount(),
                LocalDateTime.now(clock)
        );
        sourceAccount.recordTransaction(transaction);
        targetAccount.recordTransaction(transaction);

        accountRepository.save(sourceAccount);
        accountRepository.save(targetAccount);
        return transactionRepository.save(transaction);
    }
}
