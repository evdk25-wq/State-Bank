package com.statebank.infrastructure.adapter.in.web.mapper;

import com.statebank.domain.model.Account;
import com.statebank.domain.model.Client;
import com.statebank.domain.model.CurrentAccount;
import com.statebank.domain.model.SavingsAccount;
import com.statebank.domain.model.Transaction;
import com.statebank.infrastructure.adapter.in.web.dto.AccountResponse;
import com.statebank.infrastructure.adapter.in.web.dto.ClientResponse;
import com.statebank.infrastructure.adapter.in.web.dto.TransactionResponse;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class BankingWebMapper {

    public ClientResponse toClientResponse(Client client) {
        List<AccountResponse> accountResponses = client.getAccounts().stream()
                .map(this::toAccountResponse)
                .toList();

        return new ClientResponse(
                client.getId(),
                client.getFirstName(),
                client.getLastName(),
                accountResponses
        );
    }

    public AccountResponse toAccountResponse(Account account) {
        BigDecimal overdraftLimit = (account instanceof CurrentAccount current)
                ? current.getOverdraftLimit()
                : null;
        BigDecimal interestRate = (account instanceof SavingsAccount savings)
                ? savings.getInterestRate()
                : null;

        return new AccountResponse(
                account.getId(),
                account.getIban(),
                account.getAccountType(),
                account.getBalance(),
                account.getCreatedAt(),
                overdraftLimit,
                interestRate
        );
    }

    public TransactionResponse toTransactionResponse(Transaction transaction) {
        return new TransactionResponse(
                transaction.id(),
                transaction.amount(),
                transaction.timestamp(),
                transaction.type(),
                transaction.sourceIban(),
                transaction.targetIban()
        );
    }
}
