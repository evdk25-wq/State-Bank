package com.statebank.domain.model;

import com.statebank.domain.exception.InvalidAccountOperationException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ClientTest {

    @Test
    void shouldEncapsulateAccountsList() {
        Client client = new Client(1L, "Alice", "Martin");
        CurrentAccount account = new CurrentAccount(
                1L, "FR7611111111111111111111111",
                new BigDecimal("1000.00"), LocalDate.now(), new BigDecimal("200.00")
        );
        client.addAccount(account);

        assertThat(client.getAccounts()).hasSize(1);
        assertThatThrownBy(() -> client.getAccounts().clear())
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void shouldRejectDuplicateIbanOnSameClient() {
        Client client = new Client(1L, "Alice", "Martin");
        CurrentAccount first = new CurrentAccount(
                1L, "FR7611111111111111111111111",
                new BigDecimal("1000.00"), LocalDate.now(), new BigDecimal("200.00")
        );
        CurrentAccount duplicate = new CurrentAccount(
                2L, "FR7611111111111111111111111",
                new BigDecimal("500.00"), LocalDate.now(), new BigDecimal("200.00")
        );
        client.addAccount(first);

        assertThatThrownBy(() -> client.addAccount(duplicate))
                .isInstanceOf(InvalidAccountOperationException.class);
    }
}
