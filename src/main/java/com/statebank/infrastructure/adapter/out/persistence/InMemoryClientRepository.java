package com.statebank.infrastructure.adapter.out.persistence;

import com.statebank.application.port.out.ClientRepository;
import com.statebank.domain.model.Client;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryClientRepository implements ClientRepository {

    private final Map<Long, Client> store = new ConcurrentHashMap<>();

    @Override
    public Client save(Client client) {
        store.put(client.getId(), client);
        return client;
    }

    @Override
    public Optional<Client> findById(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<Client> findAll() {
        return store.values().stream()
                .sorted(Comparator.comparing(Client::getId))
                .toList();
    }

    @Override
    public long count() {
        return store.size();
    }
}
