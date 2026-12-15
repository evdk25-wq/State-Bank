package com.statebank.infrastructure.adapter.out.persistence;

import com.statebank.application.port.out.AccountRepository;
import com.statebank.domain.model.Account;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryAccountRepository implements AccountRepository {

    private final Map<String, Account> store = new ConcurrentHashMap<>();

    @Override
    public Account save(Account account) {
        store.put(Account.normalizeIban(account.getIban()), account);
        return account;
    }

    @Override
    public Optional<Account> findByIban(String iban) {
        String normalized = Account.normalizeIban(iban);
        if (normalized.isEmpty()) {
            return Optional.empty();
        }
        return Optional.ofNullable(store.get(normalized));
    }

    @Override
    public List<Account> findAll() {
        return store.values().stream()
                .sorted(Comparator.comparing(Account::getId))
                .toList();
    }
}
