package com.statebank.application.service;

import com.statebank.application.dto.DepositCommand;
import com.statebank.application.dto.WithdrawCommand;
import com.statebank.domain.exception.InvalidAccountOperationException;
import com.statebank.domain.model.Account;
import com.statebank.domain.model.CurrentAccount;
import com.statebank.domain.model.SavingsAccount;
import com.statebank.domain.model.Transaction;
import com.statebank.domain.model.TransactionType;
import com.statebank.infrastructure.adapter.out.persistence.InMemoryAccountRepository;
import com.statebank.infrastructure.adapter.out.persistence.InMemoryTransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AccountOperationsServiceTest {

    private static final String CURRENT_IBAN = "FR7611111111111111111111111";
    private static final String SAVINGS_IBAN = "FR7622222222222222222222222";

    private InMemoryAccountRepository accountRepository;
    private InMemoryTransactionRepository transactionRepository;
    private DepositMoneyService depositService;
    private WithdrawMoneyService withdrawService;
    private ApplySavingsInterestService applyInterestService;

    @BeforeEach
    void setUp() {
        accountRepository = new InMemoryAccountRepository();
        transactionRepository = new InMemoryTransactionRepository();
        depositService = new DepositMoneyService(accountRepository, transactionRepository);
        withdrawService = new WithdrawMoneyService(accountRepository, transactionRepository);
        applyInterestService = new ApplySavingsInterestService(accountRepository, transactionRepository);

        accountRepository.save(new CurrentAccount(
                1L, CURRENT_IBAN, new BigDecimal("500.00"), LocalDate.now(), new BigDecimal("300.00")
        ));
        accountRepository.save(new SavingsAccount(
                2L, SAVINGS_IBAN, new BigDecimal("2000.00"), LocalDate.now(), new BigDecimal("0.030")
        ));
    }

    @Test
    void shouldDepositAndRecordTransaction() {
        Transaction tx = depositService.deposit(new DepositCommand(CURRENT_IBAN, new BigDecimal("150.25")));

        assertThat(tx.type()).isEqualTo(TransactionType.DEPOSIT);
        assertThat(accountRepository.findByIban(CURRENT_IBAN).orElseThrow().getBalance())
                .isEqualByComparingTo("650.25");
        assertThat(transactionRepository.findByIban(CURRENT_IBAN)).hasSize(1);
    }

    @Test
    void shouldWithdrawAndRecordTransaction() {
        Transaction tx = withdrawService.withdraw(new WithdrawCommand(CURRENT_IBAN, new BigDecimal("600.00")));

        assertThat(tx.type()).isEqualTo(TransactionType.WITHDRAWAL);
        assertThat(accountRepository.findByIban(CURRENT_IBAN).orElseThrow().getBalance())
                .isEqualByComparingTo("-100.00");
    }

    @Test
    void shouldApplyInterestToSavingsAccountAndRecordDepositTransaction() {
        Account updated = applyInterestService.applyInterest(SAVINGS_IBAN);

        assertThat(updated.getBalance()).isEqualByComparingTo("2060.00");
        assertThat(transactionRepository.findByIban(SAVINGS_IBAN))
                .singleElement()
                .satisfies(tx -> {
                    assertThat(tx.type()).isEqualTo(TransactionType.DEPOSIT);
                    assertThat(tx.amount()).isEqualByComparingTo("60.00");
                });
    }

    @Test
    void shouldRejectApplyingInterestToCurrentAccount() {
        assertThatThrownBy(() -> applyInterestService.applyInterest(CURRENT_IBAN))
                .isInstanceOf(InvalidAccountOperationException.class);
    }
}
