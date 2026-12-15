package com.statebank.infrastructure.adapter.in.web;

import com.statebank.application.dto.TransferCommand;
import com.statebank.application.port.in.TransferMoneyUseCase;
import com.statebank.domain.model.Transaction;
import com.statebank.infrastructure.adapter.in.web.dto.TransactionResponse;
import com.statebank.infrastructure.adapter.in.web.dto.TransferRequest;
import com.statebank.infrastructure.adapter.in.web.mapper.BankingWebMapper;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/transfers")
public class TransferController {

    private final TransferMoneyUseCase transferMoneyUseCase;
    private final BankingWebMapper mapper;

    public TransferController(TransferMoneyUseCase transferMoneyUseCase, BankingWebMapper mapper) {
        this.transferMoneyUseCase = transferMoneyUseCase;
        this.mapper = mapper;
    }

    @PostMapping
    public ResponseEntity<TransactionResponse> transfer(@Valid @RequestBody TransferRequest request) {
        Transaction transaction = transferMoneyUseCase.transfer(
                new TransferCommand(request.sourceIban(), request.targetIban(), request.amount())
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toTransactionResponse(transaction));
    }
}
