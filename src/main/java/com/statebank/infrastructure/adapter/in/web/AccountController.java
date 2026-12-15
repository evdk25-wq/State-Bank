package com.statebank.infrastructure.adapter.in.web;

import com.statebank.application.dto.DepositCommand;
import com.statebank.application.dto.WithdrawCommand;
import com.statebank.application.port.in.ApplySavingsInterestUseCase;
import com.statebank.application.port.in.DepositMoneyUseCase;
import com.statebank.application.port.in.GetAccountUseCase;
import com.statebank.application.port.in.WithdrawMoneyUseCase;
import com.statebank.domain.model.Account;
import com.statebank.domain.model.Transaction;
import com.statebank.infrastructure.adapter.in.web.dto.AccountResponse;
import com.statebank.infrastructure.adapter.in.web.dto.AmountRequest;
import com.statebank.infrastructure.adapter.in.web.dto.TransactionResponse;
import com.statebank.infrastructure.adapter.in.web.mapper.BankingWebMapper;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final GetAccountUseCase getAccountUseCase;
    private final DepositMoneyUseCase depositMoneyUseCase;
    private final WithdrawMoneyUseCase withdrawMoneyUseCase;
    private final ApplySavingsInterestUseCase applySavingsInterestUseCase;
    private final BankingWebMapper mapper;

    public AccountController(
            GetAccountUseCase getAccountUseCase,
            DepositMoneyUseCase depositMoneyUseCase,
            WithdrawMoneyUseCase withdrawMoneyUseCase,
            ApplySavingsInterestUseCase applySavingsInterestUseCase,
            BankingWebMapper mapper
    ) {
        this.getAccountUseCase = getAccountUseCase;
        this.depositMoneyUseCase = depositMoneyUseCase;
        this.withdrawMoneyUseCase = withdrawMoneyUseCase;
        this.applySavingsInterestUseCase = applySavingsInterestUseCase;
        this.mapper = mapper;
    }

    @GetMapping("/{iban}")
    public ResponseEntity<AccountResponse> getAccount(@PathVariable String iban) {
        Account account = getAccountUseCase.getAccountByIban(iban);
        return ResponseEntity.ok(mapper.toAccountResponse(account));
    }

    @GetMapping("/{iban}/transactions")
    public ResponseEntity<List<TransactionResponse>> getAccountTransactions(@PathVariable String iban) {
        List<TransactionResponse> responses = getAccountUseCase.getAccountTransactions(iban).stream()
                .map(mapper::toTransactionResponse)
                .toList();
        return ResponseEntity.ok(responses);
    }

    @PostMapping("/{iban}/deposit")
    public ResponseEntity<TransactionResponse> deposit(
            @PathVariable String iban,
            @Valid @RequestBody AmountRequest request
    ) {
        Transaction tx = depositMoneyUseCase.deposit(new DepositCommand(iban, request.amount()));
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toTransactionResponse(tx));
    }

    @PostMapping("/{iban}/withdraw")
    public ResponseEntity<TransactionResponse> withdraw(
            @PathVariable String iban,
            @Valid @RequestBody AmountRequest request
    ) {
        Transaction tx = withdrawMoneyUseCase.withdraw(new WithdrawCommand(iban, request.amount()));
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toTransactionResponse(tx));
    }

    @PostMapping("/{iban}/apply-interest")
    public ResponseEntity<AccountResponse> applyInterest(@PathVariable String iban) {
        Account updated = applySavingsInterestUseCase.applyInterest(iban);
        return ResponseEntity.ok(mapper.toAccountResponse(updated));
    }
}
