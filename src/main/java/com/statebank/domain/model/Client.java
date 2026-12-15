package com.statebank.domain.model;

import com.statebank.domain.exception.InvalidAccountOperationException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Client {

    private final Long id;
    private final String firstName;
    private final String lastName;
    private final List<Account> accounts;

    public Client(Long id, String firstName, String lastName) {
        if (id == null || id <= 0) {
            throw new InvalidAccountOperationException("Client id must be positive");
        }
        if (firstName == null || firstName.isBlank()) {
            throw new InvalidAccountOperationException("Client firstName must not be blank");
        }
        if (lastName == null || lastName.isBlank()) {
            throw new InvalidAccountOperationException("Client lastName must not be blank");
        }

        this.id = id;
        this.firstName = firstName.trim();
        this.lastName = lastName.trim();
        this.accounts = new ArrayList<>();
    }

    public void addAccount(Account account) {
        Objects.requireNonNull(account, "Account must not be null");
        boolean alreadyAttached = accounts.stream()
                .anyMatch(existing -> existing.getIban().equals(account.getIban()));
        if (alreadyAttached) {
            throw new InvalidAccountOperationException(
                    "Account with IBAN " + account.getIban() + " is already attached to client " + id
            );
        }
        this.accounts.add(account);
    }

    public List<Account> getAccounts() {
        return Collections.unmodifiableList(accounts);
    }

    public Long getId() {
        return id;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }
}
