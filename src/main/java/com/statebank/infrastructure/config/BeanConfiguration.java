package com.statebank.infrastructure.config;

import com.statebank.application.port.in.ApplySavingsInterestUseCase;
import com.statebank.application.port.in.AuthenticateClientUseCase;
import com.statebank.application.port.in.DepositMoneyUseCase;
import com.statebank.application.port.in.GetAccountUseCase;
import com.statebank.application.port.in.GetClientUseCase;
import com.statebank.application.port.in.TransferMoneyUseCase;
import com.statebank.application.port.in.WithdrawMoneyUseCase;
import com.statebank.application.port.out.AccountRepository;
import com.statebank.application.port.out.ClientRepository;
import com.statebank.application.port.out.IbanGenerator;
import com.statebank.application.port.out.TransactionRepository;
import com.statebank.application.service.AccountQueryService;
import com.statebank.application.service.ApplySavingsInterestService;
import com.statebank.application.service.AuthenticateClientService;
import com.statebank.application.service.ClientQueryService;
import com.statebank.application.service.DepositMoneyService;
import com.statebank.application.service.TransferMoneyService;
import com.statebank.application.service.WithdrawMoneyService;
import com.statebank.infrastructure.adapter.out.generator.MockIbanGenerator;
import com.statebank.infrastructure.adapter.out.persistence.InMemoryAccountRepository;
import com.statebank.infrastructure.adapter.out.persistence.InMemoryClientRepository;
import com.statebank.infrastructure.adapter.out.persistence.InMemoryTransactionRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class BeanConfiguration {

    @Bean
    public Clock systemClock() {
        return Clock.systemDefaultZone();
    }

    @Bean
    public ClientRepository clientRepository() {
        return new InMemoryClientRepository();
    }

    @Bean
    public AccountRepository accountRepository() {
        return new InMemoryAccountRepository();
    }

    @Bean
    public TransactionRepository transactionRepository() {
        return new InMemoryTransactionRepository();
    }

    @Bean
    public IbanGenerator ibanGenerator(
            @Value("${statebank.mock.iban-country-code:FR}") String countryCode
    ) {
        return new MockIbanGenerator(countryCode);
    }

    @Bean
    public DepositMoneyUseCase depositMoneyUseCase(
            AccountRepository accountRepository,
            TransactionRepository transactionRepository,
            Clock clock
    ) {
        return new DepositMoneyService(accountRepository, transactionRepository, clock);
    }

    @Bean
    public WithdrawMoneyUseCase withdrawMoneyUseCase(
            AccountRepository accountRepository,
            TransactionRepository transactionRepository,
            Clock clock
    ) {
        return new WithdrawMoneyService(accountRepository, transactionRepository, clock);
    }

    @Bean
    public TransferMoneyUseCase transferMoneyUseCase(
            AccountRepository accountRepository,
            TransactionRepository transactionRepository,
            Clock clock
    ) {
        return new TransferMoneyService(accountRepository, transactionRepository, clock);
    }

    @Bean
    public ApplySavingsInterestUseCase applySavingsInterestUseCase(
            AccountRepository accountRepository,
            TransactionRepository transactionRepository,
            Clock clock
    ) {
        return new ApplySavingsInterestService(accountRepository, transactionRepository, clock);
    }

    @Bean
    public GetClientUseCase getClientUseCase(ClientRepository clientRepository) {
        return new ClientQueryService(clientRepository);
    }

    @Bean
    public GetAccountUseCase getAccountUseCase(
            AccountRepository accountRepository,
            TransactionRepository transactionRepository
    ) {
        return new AccountQueryService(accountRepository, transactionRepository);
    }

    @Bean
    public AuthenticateClientUseCase authenticateClientUseCase(ClientRepository clientRepository) {
        return new AuthenticateClientService(clientRepository);
    }
}
