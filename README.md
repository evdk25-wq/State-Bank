<p><img src="StateBank.png" alt="State Bank application preview" style="max-width:100%;height:auto"></p>

# State Bank

A banking application developed as part of my computer science curriculum to apply **Clean Architecture**, **SOLID principles**, Object-Oriented Programming in Java, and Client-Server REST communication.

The project simulates a backend banking system managing 100 mock clients with strictly isolated business logic, exposed through a Spring Boot REST API and a lightweight web interface.

---

## Technical Stack

* **Backend:** Java 21, Spring Boot 3.4 (REST API, Bean Validation), Maven
* **Architecture:** Clean Architecture (Domain / Application / Infrastructure) & SOLID patterns
* **Frontend:** HTML5, CSS3, Vanilla JavaScript (ES6+, Fetch API)
* **Testing:** JUnit 5, AssertJ, Spring MockMvc
* **Modeling:** UML 2.0 designed with Gaphor

---

## Architecture & Design

The backend enforces the **Dependency Rule**: all dependencies point inward (`infrastructure` -> `application` -> `domain`). Both `domain` and `application` are pure Java packages with zero Spring or framework annotations.

### Clean Architecture Layers

* **Domain (`com.statebank.domain`)**: Pure business entities (`Client`, abstract `Account`, `CurrentAccount`, `SavingsAccount`, immutable `Transaction` record, `TransactionType`) and custom business exceptions (`InsufficientFundsException`, `AccountNotFoundException`, `ClientNotFoundException`, `InvalidAmountException`, `SameAccountTransferException`, `InvalidAccountOperationException`, `AuthenticationFailedException`).
* **Application (`com.statebank.application`)**: Focused input ports (Use Cases), output ports (Repository & Generator interfaces), immutable command/result DTOs, and pure Java orchestration services.
* **Infrastructure (`com.statebank.infrastructure`)**: Spring Boot configuration (`BeanConfiguration` as Composition Root), thread-safe in-memory repository adapters, mock IBAN generator, startup data seeder (100 clients), REST controllers, web DTO mappers, and global HTTP exception handling.

### SOLID Principles Applied

* **Single Responsibility (SRP):** Each entity guards its own invariants, each Use Case handles one business operation, and each controller exposes one resource.
* **Open/Closed (OCP):** New account types (extending `Account`) or IBAN formats (implementing `IbanGenerator`) can be added without modifying existing use cases.
* **Liskov Substitution (LSP):** `CurrentAccount` and `SavingsAccount` are fully interchangeable anywhere an `Account` is processed (deposits, withdrawals, transfers).
* **Interface Segregation (ISP):** Driving ports are split per Use Case (`DepositMoneyUseCase`, `WithdrawMoneyUseCase`, `TransferMoneyUseCase`, `ApplySavingsInterestUseCase`, `GetClientUseCase`, `GetAccountUseCase`, `AuthenticateClientUseCase`).
* **Dependency Inversion (DIP):** High-level use cases depend exclusively on output port interfaces (`ClientRepository`, `AccountRepository`, `TransactionRepository`), wired to concrete adapters in `BeanConfiguration`.

### UML Class Diagram

<p><img src="UMLSchema.png" alt="UML Class Diagram" style="max-width:100%;height:auto"></p>

* `Client` holds an encapsulated list of `Account` instances.
* Abstract `Account` is specialized into `CurrentAccount` (authorized overdraft management) and `SavingsAccount` (interest rate calculation and no overdraft).
* Immutable `Transaction` (`record`) logs every `DEPOSIT`, `WITHDRAWAL`, and `TRANSFER`.

---

## Project Structure

```text
src/
├── main/
│   ├── java/com/statebank/
│   │   ├── StateBankApplication.java
│   │   ├── domain/
│   │   │   ├── model/              # Client, Account, CurrentAccount, SavingsAccount, Transaction, TransactionType
│   │   │   └── exception/          # Pure domain business exceptions
│   │   ├── application/
│   │   │   ├── dto/                # Use Case commands and auth results
│   │   │   ├── port/
│   │   │   │   ├── in/             # Segregated Use Case interfaces (ISP)
│   │   │   │   └── out/            # Repository & IbanGenerator ports (DIP)
│   │   │   └── service/            # Pure Java Use Case implementations
│   │   └── infrastructure/
│   │       ├── config/             # BeanConfiguration (Composition Root) & CORS/view routing
│   │       ├── bootstrap/          # Startup seeding of 100 mock clients
│   │       └── adapter/
│   │           ├── in/web/         # REST controllers, DTOs, mapper, GlobalExceptionHandler
│   │           └── out/            # In-memory repositories & MockIbanGenerator
│   └── resources/
│       ├── application.properties
│       └── static/                 # Served login and dashboard web UI (HTML/CSS/JS)
└── test/
    └── java/com/statebank/         # Pure Domain tests, Application tests, REST integration tests
```

---

## Key Features

* **Startup Mock Data Seeding:** Automatically initializes 100 unique clients with realistic `CurrentAccount` and `SavingsAccount` balances, unique `FR76` IBANs, and initial transaction histories.
* **Monetary Precision:** Exclusive use of `BigDecimal` normalized to 2 decimal places (`RoundingMode.HALF_UP`) to eliminate floating-point rounding errors.
* **Strict Business Validation:** Rejects zero/negative amounts, self-transfers, unauthorized overdrafts, and unknown IBANs with structured JSON error payloads (`400`, `401`, `404`).
* **Interactive Web UI:** Two-step authentication flow (`login.html` with 2FA OTP) leading to a responsive asynchronous dashboard (`dashboard.html`) using the Fetch API.

---

## REST API Endpoints

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/auth/login` | Validate customer ID / IBAN & password and issue a 2FA challenge |
| `POST` | `/api/auth/verify-otp` | Verify 6-digit OTP code and start client session |
| `GET` | `/api/clients` | List all 100 seeded clients |
| `GET` | `/api/clients/{id}` | Get client details and attached accounts |
| `GET` | `/api/accounts/{iban}` | Get account details |
| `GET` | `/api/accounts/{iban}/transactions` | Get immutable transaction ledger for an account |
| `POST` | `/api/accounts/{iban}/deposit` | Deposit funds (`{"amount": 100.00}`) |
| `POST` | `/api/accounts/{iban}/withdraw` | Withdraw funds (`{"amount": 50.00}`) |
| `POST` | `/api/accounts/{iban}/apply-interest` | Apply accrued interest to a `SavingsAccount` |
| `POST` | `/api/transfers` | Transfer funds (`{"sourceIban": "...", "targetIban": "...", "amount": 25.00}`) |

---

## Getting Started

### Prerequisites

* Java 21+
* Maven 3.9+

### Run Tests

```bash
mvn test
```

### Run the Application

```bash
mvn spring-boot:run
```

Then open **`http://localhost:8080`** in your browser:

* **Customer number / IBAN:** `1` (or any ID from `1` to `100`, or the demo IBAN printed in startup logs)
* **Password:** any string with at least 6 characters (e.g. `secret123`)
* **2FA OTP code:** `123456`
