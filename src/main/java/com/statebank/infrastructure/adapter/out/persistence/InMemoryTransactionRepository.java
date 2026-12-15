package com.statebank.infrastructure.adapter.out.persistence;

import com.statebank.application.port.out.TransactionRepository;
import com.statebank.domain.model.Account;
import com.statebank.domain.model.Transaction;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class InMemoryTransactionRepository implements TransactionRepository {

    private final List<Transaction> ledger = new CopyOnWriteArrayList<>();

    @Override
    public Transaction save(Transaction transaction) {
        ledger.add(transaction);
        return transaction;
    }

    @Override
    public List<Transaction> findByIban(String iban) {
        String normalized = Account.normalizeIban(iban);
        return ledger.stream()
                .filter(tx -> normalized.equals(tx.sourceIban()) || normalized.equals(tx.targetIban()))
                .sorted(Comparator.comparing(Transaction::timestamp).reversed())
                .toList();
    }

    @Override
    public List<Transaction> findAll() {
        return ledger.stream()
                .sorted(Comparator.comparing(Transaction::timestamp).reversed())
                .toList();
    }
}
