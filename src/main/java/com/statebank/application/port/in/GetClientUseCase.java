package com.statebank.application.port.in;

import com.statebank.domain.model.Client;

import java.util.List;

public interface GetClientUseCase {

    Client getClientById(Long clientId);

    List<Client> getAllClients();
}
