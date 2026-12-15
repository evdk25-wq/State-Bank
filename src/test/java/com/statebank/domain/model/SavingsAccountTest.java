package com.statebank.domain.model;

import com.statebank.domain.exception.InsufficientFundsException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SavingsAccountTest {

    @Test
    void shouldApplyInterestWithHalfUpRounding() {
        SavingsAccount account = new SavingsAccount(
                2L, "FR7699999999999999999999999",
                new BigDecimal("1000.00"), LocalDate.now(), new BigDecimal("0.025")
        );

        account.applyInterest();

        assertThat(account.getBalance()).isEqualByComparingTo("1025.00");
    }

    @Test
    void shouldForbidOverdraftOnSavingsAccount() {
        SavingsAccount account = new SavingsAccount(
                2L, "FR7699999999999999999999999",
                new BigDecimal("500.00"), LocalDate.now(), new BigDecimal("0.03")
        );

        assertThatThrownBy(() -> account.withdraw(new BigDecimal("500.01")))
                .isInstanceOf(InsufficientFundsException.class);
        assertThat(account.getBalance()).isEqualByComparingTo("500.00");
    }
}
