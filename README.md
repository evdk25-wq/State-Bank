# State Bank

Banking simulator built with Java 21 and Spring Boot. At startup, it seeds 100 mock clients with current/savings accounts and transaction histories in memory, then exposes them through a REST API and a vanilla JS interface.

![State Bank dashboard](StateBank.png)

![State Bank login](StateBank-login.png)

## Stack

- Java 21, Spring Boot 3.4, Maven
- HTML, CSS, vanilla JS (Fetch API)
- JUnit 5, AssertJ, MockMvc

## Architecture

The backend splits into three packages under `com.statebank`:

- `domain` - entities (`Client`, `Account`, `CurrentAccount`, `SavingsAccount`, immutable `Transaction` record) and business exceptions. Pure Java, uses `BigDecimal` for all balances.
- `application` - use cases (`Deposit`, `Withdraw`, `Transfer`, `ApplySavingsInterest`, auth, queries) depending only on repository interfaces. Still pure Java, no Spring annotations.
- `infrastructure` - Spring Boot wiring (`BeanConfiguration`), in-memory repositories, startup mock seeder, REST controllers, DTO mappers, and exception handling.

![UML Class Diagram](UMLSchema.png)

## API

| Method | Endpoint | Notes |
| :--- | :--- | :--- |
| `POST` | `/api/auth/login` | Login with client ID or IBAN + password |
| `POST` | `/api/auth/verify-otp` | 6-digit 2FA check |
| `GET` | `/api/clients` | List all clients |
| `GET` | `/api/clients/{id}` | Client details and accounts |
| `GET` | `/api/accounts/{iban}` | Account details |
| `GET` | `/api/accounts/{iban}/transactions` | Account ledger |
| `POST` | `/api/accounts/{iban}/deposit` | `{"amount": 100.00}` |
| `POST` | `/api/accounts/{iban}/withdraw` | `{"amount": 50.00}` |
| `POST` | `/api/accounts/{iban}/apply-interest` | Savings accounts only |
| `POST` | `/api/transfers` | `{"sourceIban": "...", "targetIban": "...", "amount": 25.00}` |

## Run locally

```bash
mvn test
mvn spring-boot:run
```

Open `http://localhost:8080`:

- Customer ID / IBAN: `1` (or any ID from `1` to `100`, or the IBAN logged at startup)
- Password: any 6+ characters
- OTP: `123456`
