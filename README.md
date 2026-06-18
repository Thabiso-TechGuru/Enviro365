Here is the full README as one block:

```markdown
# Enviro365 Investments – Withdrawal Management System

A full-stack system for Enviro365 Investments that allows investors to log in, view their portfolios, submit withdrawal notices, and download CSV statements — built as part of the eTalente Junior Developer Assessment (2026).

---

## Tech Stack

**Backend**
- Java 21
- Spring Boot 4.0.7
- Spring Data JPA + Hibernate
- Spring Security
- JWT (jjwt 0.12.6)
- H2 in-memory database
- Lombok
- OpenCSV
- JUnit 5 + Mockito

**Frontend**
- Vue 3 (Composition API)
- Vue Router
- Pinia
- PrimeVue 4 (Aura theme) + PrimeIcons
- Axios

---

## Design Philosophy

This project was built with a layered, testable architecture in mind from the outset: entities are never exposed directly to the API (DTO layer), business rules live in a single, unit-tested service method, and every error path returns a consistent, structured response via global exception handling.

Authentication is stateless — every request carries a signed JWT token issued at login. Sensitive investor fields (ID number, name, email) are AES-256 encrypted at rest via a custom JPA AttributeConverter, so the H2 database never stores plain-text PII. The goal was production-grade structure at junior-assessment scope.

---

## Project Structure

```
com.enviro.assessment.junior.thabiso/
├── Enviro365InvestmentsWithdrawalApplication.java
├── DataSeeder.java
├── CorsConfig.java
├── controller/
│   ├── AuthController.java
│   ├── InvestorController.java
│   └── WithdrawalController.java
├── dto/
│   ├── AuthResponse.java
│   ├── LoginRequest.java
│   ├── InvestorDTO.java
│   ├── InvestmentProductDTO.java
│   ├── WithdrawalRequestDTO.java
│   └── WithdrawalNoticeDTO.java
├── exception/
│   ├── GlobalExceptionHandler.java
│   ├── InvalidWithdrawalException.java
│   └── ResourceNotFoundException.java
├── model/
│   ├── AppUser.java
│   ├── Investor.java
│   ├── InvestmentProduct.java
│   ├── WithdrawalNotice.java
│   └── ProductType.java
├── repository/
│   ├── AppUserRepository.java
│   ├── InvestorRepository.java
│   ├── InvestmentProductRepository.java
│   └── WithdrawalNoticeRepository.java
├── security/
│   ├── JwtUtil.java
│   ├── JwtFilter.java
│   └── SecurityConfig.java
├── service/
│   ├── AuthService.java
│   ├── InvestorService.java
│   └── WithdrawalService.java
└── util/
├── EncryptedStringConverter.java
└── EncryptionUtil.java
```

---

## Authentication

All endpoints except `/api/auth/login` require a valid JWT token in the Authorization header:

```
Authorization: Bearer <token>
```

Login with any seeded investor account:

| Email | Password |
|---|---|
| thabo.nkosi@enviro365.com | Password@123 |
| lerato.dlamini@enviro365.com | Password@123 |
| sipho.mokoena@enviro365.com | Password@123 |
| nomvula.zulu@enviro365.com | Password@123 |
| johan.van.der.merwe@enviro365.com | Password@123 |
| aisha.patel@enviro365.com | Password@123 |
| david.botha@enviro365.com | Password@123 |
| zanele.khumalo@enviro365.com | Password@123 |
| pieter.steyn@enviro365.com | Password@123 |
| naledi.mahlangu@enviro365.com | Password@123 |

---

## Business Rules

| Rule | Detail |
|---|---|
| Retirement age | Investor must be older than 65 to withdraw from a retirement product |
| Balance limit | Withdrawal amount cannot exceed the current product balance |
| 90% cap | No single withdrawal may exceed 90% of the current balance |

---

## API Endpoints

### Auth

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/login` | Returns JWT token + investor details |

**Request body:**
```json
{
  "email": "thabo.nkosi@enviro365.com",
  "password": "Password@123"
}
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "investorId": 1,
  "investorName": "Thabo"
}
```

### Investors

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/investors` | List all investors |
| GET | `/api/investors/{id}` | Get investor by ID with products |

**Response (single investor):**
```json
{
  "id": 1,
  "firstName": "Thabo",
  "lastName": "Nkosi",
  "email": "thabo.nkosi@enviro365.com",
  "age": 70,
  "products": [
    {
      "id": 1,
      "productName": "Retirement Annuity",
      "productType": "RETIREMENT",
      "currentBalance": 500000.00,
      "maximumWithdrawalAmount": 450000.00
    }
  ]
}
```

### Withdrawals

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/withdrawals` | Submit a withdrawal notice |
| GET | `/api/withdrawals/{investorId}` | Get withdrawal history |
| GET | `/api/withdrawals/{investorId}/export` | Download CSV statement |

**Withdrawal request body:**
```json
{
  "investorId": 1,
  "productId": 1,
  "amount": 50000.00
}
```

**Withdrawal response:**
```json
{
  "id": 1,
  "investorId": 1,
  "productId": 1,
  "amount": 50000.00,
  "status": "APPROVED",
  "createdAt": "2026-06-18T10:30:00"
}
```

**Error response (business rule violation):**
```json
{
  "error": "InvalidWithdrawalException",
  "message": "Investor must be older than 65 to withdraw from a retirement product.",
  "timestamp": "2026-06-18T10:30:00"
}
```

---

## Encryption

The following Investor fields are AES-256 encrypted at rest using a custom JPA AttributeConverter. The database never stores plain-text PII:

| Field | Encrypted |
|---|---|
| `idNumber` | Yes |
| `firstName` | Yes |
| `lastName` | Yes |
| `email` | Yes |
| `age` | No — used in business rule comparisons |

---

## Running the Project

### Prerequisites
- Java 21
- Node.js 18+
- Maven (or use the included `./mvnw` wrapper)

### Backend

```bash
cd enviro365-investments-withdrawal
./mvnw spring-boot:run
```

- Runs on `http://localhost:8080`
- H2 console available at `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:testdb`
- Username: `sa` — Password: *(leave blank)*

### Frontend

```bash
cd frontend
npm install
npm run dev
```

- Runs on `http://localhost:5173`

---

## Testing

```bash
./mvnw test
```

10 unit tests covering:
- Withdrawal validation (retirement age, balance limit, 90% cap)
- Service layer behaviour with Mockito mocks
- Edge cases (exact boundary values, null products)

---

## AI Usage Disclosure

This project was completed as part of the eTalente Junior Developer Assessment. AI tooling was used selectively to accelerate boilerplate generation, assist with UI polish, and support debugging. Core architectural decisions, business rule implementation, and system design are the developer's own work.

---

## Author

Thabiso — Junior Developer Assessment, eTalente / Enviro365 Investments, 2026
```
