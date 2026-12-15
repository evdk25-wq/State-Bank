package com.statebank.domain.model;

import com.statebank.domain.exception.InsufficientFundsException;
import com.statebank.domain.exception.InvalidAmountException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CurrentAccountTest {

    @Test
    void shouldDepositWithExactBigDecimalPrecision() {
        CurrentAccount account = new CurrentAccount(
                1L, "FR7612345678901234567890123",
                new BigDecimal("0.10"), LocalDate.now(), new BigDecimal("500.00")
        );

        account.deposit(new BigDecimal("0.20"));

        assertThat(account.getBalance()).isEqualByComparingTo("0.30");
    }

    @Test
    void shouldAllowWithdrawalWithinOverdraftLimit() {
        CurrentAccount account = new CurrentAccount(
                1L, "FR7612345678901234567890123",
                new BigDecimal("100.00"), LocalDate.now(), new BigDecimal("500.00")
        );

        account.withdraw(new BigDecimal("450.00"));

        assertThat(account.getBalance()).isEqualByComparingTo("-350.00");
    }

    @Test
    void shouldRejectWithdrawalExceedingOverdraftLimit() {
        CurrentAccount account = new CurrentAccount(
                1L, "FR7612345678901234567890123",
                new BigDecimal("100.00"), LocalDate.now(), new BigDecimal("200.00")
        );

        assertThatThrownBy(() -> account.withdraw(new BigDecimal("300.01")))
                .isInstanceOf(InsufficientFundsException.class);
        assertThat(account.getBalance()).isEqualByComparingTo("100.00");
    }

    @Test
    void shouldRejectZeroOrNegativeAmounts() {
        CurrentAccount account = new CurrentAccount(
                1L, "FR7612345678901234567890123",
                new BigDecimal("100.00"), LocalDate.now(), new BigDecimal("200.00")
        );

        assertThatThrownBy(() -> account.deposit(BigDecimal.ZERO))
                .isInstanceOf(InvalidAmountException.class);
        assertThatThrownBy(() -> account.withdraw(new BigDecimal("-10.00")))
                .isInstanceOf(InvalidAmountException.class);
    }
}
