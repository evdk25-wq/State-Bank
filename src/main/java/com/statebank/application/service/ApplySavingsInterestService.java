package com.statebank.application.service;

import com.statebank.application.port.in.ApplySavingsInterestUseCase;
import com.statebank.application.port.out.AccountRepository;
import com.statebank.application.port.out.TransactionRepository;
import com.statebank.domain.exception.AccountNotFoundException;
import com.statebank.domain.exception.InvalidAccountOperationException;
import com.statebank.domain.model.Account;
import com.statebank.domain.model.SavingsAccount;
import com.statebank.domain.model.Transaction;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public class ApplySavingsInterestService implements ApplySavingsInterestUseCase {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final Clock clock;

    public ApplySavingsInterestService(
            AccountRepository accountRepository,
            TransactionRepository transactionRepository
    ) {
        this(accountRepository, transactionRepository, Clock.systemDefaultZone());
    }

    public ApplySavingsInterestService(
            AccountRepository accountRepository,
            TransactionRepository transactionRepository,
            Clock clock
    ) {
        this.accountRepository = Objects.requireNonNull(accountRepository);
        this.transactionRepository = Objects.requireNonNull(transactionRepository);
        this.clock = Objects.requireNonNull(clock);
    }

    @Override
    public Account applyInterest(String iban) {
        String normalizedIban = Account.normalizeIban(iban);
        Account account = accountRepository.findByIban(normalizedIban)
                .orElseThrow(() -> new AccountNotFoundException(normalizedIban));

        if (!(account instanceof SavingsAccount savingsAccount)) {
            throw new InvalidAccountOperationException(
                    "Interest can only be applied to a SavingsAccount: " + normalizedIban
            );
        }

        BigDecimal earnedInterest = savingsAccount.calculateInterest();
        if (earnedInterest.compareTo(BigDecimal.ZERO) > 0) {
            savingsAccount.applyInterest();
            Transaction interestTx = Transaction.deposit(
                    UUID.randomUUID().toString(),
                    savingsAccount.getIban(),
                    earnedInterest,
                    LocalDateTime.now(clock)
            );
            savingsAccount.recordTransaction(interestTx);
            transactionRepository.save(interestTx);
            accountRepository.save(savingsAccount);
        }

        return savingsAccount;
    }
}
