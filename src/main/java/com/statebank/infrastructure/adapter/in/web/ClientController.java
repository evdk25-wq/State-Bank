package com.statebank.infrastructure.adapter.in.web;

import com.statebank.application.port.in.GetClientUseCase;
import com.statebank.infrastructure.adapter.in.web.dto.ClientResponse;
import com.statebank.infrastructure.adapter.in.web.mapper.BankingWebMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/clients")
public class ClientController {

    private final GetClientUseCase getClientUseCase;
    private final BankingWebMapper mapper;

    public ClientController(GetClientUseCase getClientUseCase, BankingWebMapper mapper) {
        this.getClientUseCase = getClientUseCase;
        this.mapper = mapper;
    }

    @GetMapping
    public ResponseEntity<List<ClientResponse>> getAllClients() {
        List<ClientResponse> responses = getClientUseCase.getAllClients().stream()
                .map(mapper::toClientResponse)
                .toList();
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClientResponse> getClientById(@PathVariable Long id) {
        return ResponseEntity.ok(mapper.toClientResponse(getClientUseCase.getClientById(id)));
    }
}
