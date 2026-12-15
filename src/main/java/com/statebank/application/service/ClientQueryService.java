package com.statebank.application.service;

import com.statebank.application.port.in.GetClientUseCase;
import com.statebank.application.port.out.ClientRepository;
import com.statebank.domain.exception.ClientNotFoundException;
import com.statebank.domain.model.Client;

import java.util.List;
import java.util.Objects;

public class ClientQueryService implements GetClientUseCase {

    private final ClientRepository clientRepository;

    public ClientQueryService(ClientRepository clientRepository) {
        this.clientRepository = Objects.requireNonNull(clientRepository);
    }

    @Override
    public Client getClientById(Long clientId) {
        return clientRepository.findById(clientId)
                .orElseThrow(() -> new ClientNotFoundException(clientId));
    }

    @Override
    public List<Client> getAllClients() {
        return clientRepository.findAll();
    }
}
