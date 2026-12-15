package com.statebank.infrastructure.bootstrap;

import com.statebank.application.port.out.AccountRepository;
import com.statebank.application.port.out.ClientRepository;
import com.statebank.application.port.out.IbanGenerator;
import com.statebank.application.port.out.TransactionRepository;
import com.statebank.domain.model.Account;
import com.statebank.domain.model.Client;
import com.statebank.domain.model.CurrentAccount;
import com.statebank.domain.model.SavingsAccount;
import com.statebank.domain.model.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.UUID;

@Component
public class MockBankDataInitializer implements ApplicationRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(MockBankDataInitializer.class);

    private static final List<String> FIRST_NAMES = List.of(
            "Alice", "Arthur", "Camille", "Chloé", "Clara", "Emma", "Gabriel", "Hugo", "Inès", "Jules",
            "Léo", "Lina", "Louis", "Lucas", "Manon", "Nathan", "Noah", "Raphaël", "Sarah", "Thomas"
    );

    private static final List<String> LAST_NAMES = List.of(
            "Bernard", "Dubois", "Durand", "Fournier", "Garcia", "Girard", "Lambert", "Laurent", "Lefebvre", "Leroy",
            "Martin", "Michel", "Moreau", "Morel", "Petit", "Richard", "Robert", "Roux", "Simon", "Thomas"
    );

    private static final BigDecimal[] OVERDRAFT_OPTIONS = {
            new BigDecimal("200.00"),
            new BigDecimal("500.00"),
            new BigDecimal("1000.00")
    };

    private static final BigDecimal[] INTEREST_RATES = {
            new BigDecimal("0.020"),
            new BigDecimal("0.025"),
            new BigDecimal("0.030"),
            new BigDecimal("0.035")
    };

    private final ClientRepository clientRepository;
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final IbanGenerator ibanGenerator;
    private final int clientCount;

    public MockBankDataInitializer(
            ClientRepository clientRepository,
            AccountRepository accountRepository,
            TransactionRepository transactionRepository,
            IbanGenerator ibanGenerator,
            @Value("${statebank.mock.client-count:100}") int clientCount
    ) {
        this.clientRepository = clientRepository;
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.ibanGenerator = ibanGenerator;
        this.clientCount = clientCount;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (clientRepository.count() > 0) {
            return;
        }
        seedMockData();
    }

    public void seedMockData() {
        Random random = new Random(42L);
        List<String[]> uniqueNamePairs = buildShuffledNamePairs(random);

        long accountIdSeq = 1L;
        List<Account> createdCurrentAccounts = new ArrayList<>();

        for (int i = 0; i < clientCount; i++) {
            long clientId = i + 1L;
            String[] pair = uniqueNamePairs.get(i % uniqueNamePairs.size());
            Client client = new Client(clientId, pair[0], pair[1]);

            LocalDate createdAt = LocalDate.now().minusDays(30L + random.nextInt(700));
            BigDecimal currentBalance = randomAmount(random, 250, 12500);
            BigDecimal overdraftLimit = OVERDRAFT_OPTIONS[random.nextInt(OVERDRAFT_OPTIONS.length)];

            CurrentAccount currentAccount = new CurrentAccount(
                    accountIdSeq++,
                    ibanGenerator.generate(),
                    currentBalance,
                    createdAt,
                    overdraftLimit
            );
            seedInitialHistory(currentAccount, random);
            client.addAccount(currentAccount);
            accountRepository.save(currentAccount);
            createdCurrentAccounts.add(currentAccount);

            if (random.nextInt(10) < 7) {
                BigDecimal savingsBalance = randomAmount(random, 500, 35000);
                BigDecimal interestRate = INTEREST_RATES[random.nextInt(INTEREST_RATES.length)];
                SavingsAccount savingsAccount = new SavingsAccount(
                        accountIdSeq++,
                        ibanGenerator.generate(),
                        savingsBalance,
                        createdAt.plusDays(random.nextInt(25)),
                        interestRate
                );
                seedInitialHistory(savingsAccount, random);
                client.addAccount(savingsAccount);
                accountRepository.save(savingsAccount);
            }

            clientRepository.save(client);
        }

        if (createdCurrentAccounts.size() >= 2) {
            int transferCount = Math.min(createdCurrentAccounts.size(), 40);
            for (int i = 0; i < transferCount; i++) {
                Account source = createdCurrentAccounts.get(i);
                Account target = createdCurrentAccounts.get((i + 1) % createdCurrentAccounts.size());
                BigDecimal amount = randomAmount(random, 20, 200);
                if (source.getBalance().compareTo(amount) >= 0) {
                    LocalDateTime timestamp = LocalDateTime.now().minusHours(2L + random.nextInt(240));
                    Transaction tx = Transaction.transfer(
                            UUID.randomUUID().toString(),
                            source.getIban(),
                            target.getIban(),
                            amount,
                            timestamp
                    );
                    source.recordTransaction(tx);
                    target.recordTransaction(tx);
                    transactionRepository.save(tx);
                }
            }
        }

        LOGGER.info(
                "State Bank initialized with {} mock clients, {} accounts, and {} ledger transactions.",
                clientRepository.count(),
                accountRepository.findAll().size(),
                transactionRepository.findAll().size()
        );
        if (!createdCurrentAccounts.isEmpty()) {
            LOGGER.info(
                    "Demo login ready -> Customer ID: 1 | IBAN: {} | Password: any 6+ chars | OTP: 123456",
                    createdCurrentAccounts.get(0).getIban()
            );
        }
    }

    private void seedInitialHistory(Account account, Random random) {
        LocalDateTime openingTime = account.getCreatedAt().atTime(9 + random.nextInt(8), random.nextInt(60));
        Transaction initialDeposit = Transaction.deposit(
                UUID.randomUUID().toString(),
                account.getIban(),
                account.getBalance(),
                openingTime
        );
        account.recordTransaction(initialDeposit);
        transactionRepository.save(initialDeposit);

        if (random.nextBoolean() && account.getBalance().compareTo(new BigDecimal("100.00")) > 0) {
            BigDecimal sampleWithdrawal = randomAmount(random, 15, 90);
            Transaction withdrawal = Transaction.withdrawal(
                    UUID.randomUUID().toString(),
                    account.getIban(),
                    sampleWithdrawal,
                    LocalDateTime.now().minusDays(1L + random.nextInt(20))
            );
            account.recordTransaction(withdrawal);
            transactionRepository.save(withdrawal);
        }
    }

    private List<String[]> buildShuffledNamePairs(Random random) {
        List<String[]> pairs = new ArrayList<>(FIRST_NAMES.size() * LAST_NAMES.size());
        for (String first : FIRST_NAMES) {
            for (String last : LAST_NAMES) {
                pairs.add(new String[]{first, last});
            }
        }
        Collections.shuffle(pairs, random);
        return pairs;
    }

    private BigDecimal randomAmount(Random random, int minUnits, int maxUnits) {
        int cents = (minUnits * 100) + random.nextInt((maxUnits - minUnits) * 100);
        return BigDecimal.valueOf(cents, 2).setScale(2, RoundingMode.HALF_UP);
    }
}
