package com.statebank.application.service;

import com.statebank.application.dto.TransferCommand;
import com.statebank.domain.exception.AccountNotFoundException;
import com.statebank.domain.exception.InsufficientFundsException;
import com.statebank.domain.exception.SameAccountTransferException;
import com.statebank.domain.model.CurrentAccount;
import com.statebank.domain.model.SavingsAccount;
import com.statebank.domain.model.Transaction;
import com.statebank.domain.model.TransactionType;
import com.statebank.infrastructure.adapter.out.persistence.InMemoryAccountRepository;
import com.statebank.infrastructure.adapter.out.persistence.InMemoryTransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TransferMoneyServiceTest {

    private static final String SOURCE_IBAN = "FR7610000000000000000000001";
    private static final String TARGET_IBAN = "FR7620000000000000000000002";

    private InMemoryAccountRepository accountRepository;
    private InMemoryTransactionRepository transactionRepository;
    private TransferMoneyService transferService;

    @BeforeEach
    void setUp() {
        accountRepository = new InMemoryAccountRepository();
        transactionRepository = new InMemoryTransactionRepository();
        Clock fixedClock = Clock.fixed(Instant.parse("2026-01-15T10:30:00Z"), ZoneOffset.UTC);
        transferService = new TransferMoneyService(accountRepository, transactionRepository, fixedClock);

        accountRepository.save(new CurrentAccount(
                1L, SOURCE_IBAN, new BigDecimal("1000.00"), LocalDate.now(), new BigDecimal("200.00")
        ));
        accountRepository.save(new SavingsAccount(
                2L, TARGET_IBAN, new BigDecimal("500.00"), LocalDate.now(), new BigDecimal("0.025")
        ));
    }

    @Test
    void shouldTransferBetweenCurrentAndSavingsAccountsAndRecordLedger() {
        Transaction tx = transferService.transfer(
                new TransferCommand(SOURCE_IBAN, TARGET_IBAN, new BigDecimal("350.50"))
        );

        assertThat(tx.type()).isEqualTo(TransactionType.TRANSFER);
        assertThat(tx.amount()).isEqualByComparingTo("350.50");
        assertThat(tx.sourceIban()).isEqualTo(SOURCE_IBAN);
        assertThat(tx.targetIban()).isEqualTo(TARGET_IBAN);

        assertThat(accountRepository.findByIban(SOURCE_IBAN).orElseThrow().getBalance())
                .isEqualByComparingTo("649.50");
        assertThat(accountRepository.findByIban(TARGET_IBAN).orElseThrow().getBalance())
                .isEqualByComparingTo("850.50");
        assertThat(transactionRepository.findByIban(SOURCE_IBAN)).hasSize(1);
        assertThat(transactionRepository.findByIban(TARGET_IBAN)).hasSize(1);
    }

    @Test
    void shouldLeaveBothBalancesUnchangedWhenFundsAreInsufficient() {
        assertThatThrownBy(() -> transferService.transfer(
                new TransferCommand(SOURCE_IBAN, TARGET_IBAN, new BigDecimal("1250.00"))
        )).isInstanceOf(InsufficientFundsException.class);

        assertThat(accountRepository.findByIban(SOURCE_IBAN).orElseThrow().getBalance())
                .isEqualByComparingTo("1000.00");
        assertThat(accountRepository.findByIban(TARGET_IBAN).orElseThrow().getBalance())
                .isEqualByComparingTo("500.00");
        assertThat(transactionRepository.findAll()).isEmpty();
    }

    @Test
    void shouldRejectTransferToSameAccount() {
        assertThatThrownBy(() -> transferService.transfer(
                new TransferCommand(SOURCE_IBAN, SOURCE_IBAN, new BigDecimal("50.00"))
        )).isInstanceOf(SameAccountTransferException.class);
    }

    @Test
    void shouldThrowWhenTargetAccountDoesNotExist() {
        assertThatThrownBy(() -> transferService.transfer(
                new TransferCommand(SOURCE_IBAN, "FR7699999999999999999999999", new BigDecimal("50.00"))
        )).isInstanceOf(AccountNotFoundException.class);
    }
}
