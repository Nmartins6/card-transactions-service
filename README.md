# Card Transactions Service

Backend service that simulates card transaction authorization and transaction history in a financial context. The project was built to demonstrate practical backend skills with Java and Spring Boot while keeping the architecture clear, realistic, and easy to evolve.

## Business Context

When a card transaction reaches a payment system, the backend needs to answer a simple but important question: can this transaction be approved right now?

This project models that decision flow for debit and credit operations:

- debit transactions validate the account balance
- credit transactions validate the card available limit
- inactive cards are rejected
- declined attempts are still persisted for auditability
- every relevant authorization attempt creates an event log in MongoDB

The result is a portfolio project that fits well for Java backend roles in fintech, banking, payments, or transaction-heavy systems.

## Recruiter Snapshot

This repository demonstrates:

- Java 21
- Spring Boot
- REST API design
- Spring Data JPA
- PostgreSQL
- MongoDB
- Flyway migrations
- Docker and Docker Compose
- Unit tests with JUnit and Mockito
- Integration tests with H2 and MockMvc
- Clean Code and practical SOLID decisions
- Backend architecture with clear separation of responsibilities

## Main Features

- Transaction authorization with clear business rules
- Transaction history queries by card and by period
- Detailed transaction lookup by identifier
- Validation of account balance and card available limit
- Centralized exception handling and payload validation
- Event log persistence for traceability
- Dockerized local environment
- Demo seed data for quick local testing

## Architecture Overview

The project uses a single Spring Boot service with modular boundaries inspired by microservice design. It keeps the codebase simple enough for a portfolio project while separating concerns in a professional way.

```text
Client
  -> REST Controllers
      -> Transaction Service
          -> PostgreSQL (cards, accounts, transactions)
          -> MongoDB (transaction event logs)
```

### Layers

- `controller`: REST endpoints and HTTP request handling
- `service`: business rules, transaction orchestration, and validation flow
- `repository`: data access for PostgreSQL and MongoDB
- `domain`: entities, documents, and enums
- `dto`: input and output contracts
- `exception`: custom exceptions and global error handling
- `mapper`: conversion from domain objects to API responses

## Technologies

- Java 21
- Spring Boot 3.3
- Spring Web
- Spring Data JPA
- Spring Data MongoDB
- PostgreSQL
- MongoDB
- Flyway
- Maven Wrapper
- JUnit 5
- Mockito
- H2 Database
- Docker
- Docker Compose

## Project Structure

```text
card-transactions-service
├── docs
│   ├── api-examples.http
│   └── git-roadmap.md
├── src
│   ├── main
│   │   ├── java/com/portfolio/cardtransactions
│   │   │   ├── controller
│   │   │   ├── domain
│   │   │   ├── dto
│   │   │   ├── exception
│   │   │   ├── mapper
│   │   │   ├── repository
│   │   │   └── service
│   │   └── resources
│   │       ├── application.yml
│   │       └── db/migration
│   └── test
│       ├── java/com/portfolio/cardtransactions
│       └── resources/application-test.yml
├── Dockerfile
├── docker-compose.yml
├── mvnw
├── pom.xml
└── README.md
```

### Folder Notes

- `db/migration`: SQL scripts managed by Flyway
- `service/event`: MongoDB event publishing abstraction used for traceability
- `docs/api-examples.http`: ready-to-run HTTP examples for local testing
- `docs/git-roadmap.md`: branch and commit strategy used for this project

## Domain Model

The current domain covers the core objects needed for a realistic authorization flow:

- `Account`: stores account balance and owner information
- `Card`: links a card to an account and stores status and available credit limit
- `Transaction`: stores authorization attempts, status, type, amount, merchant, reference, and failure reason
- `TransactionStatus`: `APPROVED` or `DECLINED`
- `TransactionType`: `DEBIT` or `CREDIT`
- `TransactionEventLog`: MongoDB document used for event traceability

## Demo Seed Data

Flyway inserts a small dataset automatically for local exploration:

| Card purpose | Card ID | Notes |
| --- | --- | --- |
| Active card | `aaaaaaaa-1111-1111-1111-111111111111` | Account balance `2500.00`, available limit `3000.00` |
| Inactive card | `bbbbbbbb-2222-2222-2222-222222222222` | Useful for decline scenarios |
| Active card with low limit | `cccccccc-3333-3333-3333-333333333333` | Useful for insufficient limit scenarios |

## How To Run Locally

### Prerequisites

- Java 21
- Docker optional, if you want to start the databases quickly
- PostgreSQL and MongoDB available locally if you run the application outside Docker

### Environment Variables

The application already has sensible defaults for local development:

- `DB_URL=jdbc:postgresql://localhost:5432/card_transactions`
- `DB_USERNAME=card_user`
- `DB_PASSWORD=card_pass`
- `MONGODB_URI=mongodb://localhost:27017/card_transactions_logs`
- `SERVER_PORT=8080`

### Start Only The Databases With Docker

```bash
docker compose up -d postgres mongodb
```

### Run The Application

```bash
./mvnw spring-boot:run
```

Flyway runs automatically on startup and creates the schema plus the demo dataset.

## How To Run With Docker

```bash
docker compose up --build
```

Services started by the compose file:

- application on `http://localhost:8080`
- PostgreSQL on `localhost:5432`
- MongoDB on `localhost:27017`

## Running Tests

```bash
./mvnw test
```

### Test Scope

- unit tests validate the authorization rules with Mockito
- integration tests validate the REST API with MockMvc and H2
- MongoDB is disabled in the test profile so the integration suite stays focused on the main business flow

## Main Endpoints

| Method | Endpoint | Description |
| --- | --- | --- |
| `POST` | `/api/v1/transactions/authorize` | Authorize a debit or credit transaction |
| `GET` | `/api/v1/transactions` | List transactions with optional filters by `cardId`, `startDate`, and `endDate` |
| `GET` | `/api/v1/transactions/{id}` | Get transaction details by id |
| `GET` | `/api/v1/cards/{cardId}/transactions` | Get transaction history for a specific card |
| `GET` | `/api/v1/health` | Basic health endpoint |

## Request And Response Examples

More complete examples are available in [docs/api-examples.http](/home/nicolas/dev/card-transactions-service/docs/api-examples.http).

### Authorize Transaction

```http
POST /api/v1/transactions/authorize
Content-Type: application/json

{
  "cardId": "aaaaaaaa-1111-1111-1111-111111111111",
  "reference": "AUTH-API-1001",
  "merchantName": "Local Market",
  "amount": 89.90,
  "transactionType": "DEBIT"
}
```

```json
{
  "transactionId": "1d8dd0c7-c3d2-4a99-9b8b-4d28f997bc9d",
  "reference": "AUTH-API-1001",
  "status": "APPROVED",
  "message": "Transaction authorized successfully",
  "amount": 89.90,
  "transactionType": "DEBIT",
  "availableBalance": 2410.10,
  "availableLimit": 3000.00,
  "createdAt": "2026-03-21T16:00:00Z"
}
```

### Declined Authorization

```json
{
  "timestamp": "2026-03-21T16:00:00Z",
  "status": 422,
  "error": "Unprocessable Entity",
  "message": "Card is not active",
  "path": "/api/v1/transactions/authorize",
  "errorCode": "CARD_INACTIVE",
  "transactionId": "5f5c8c0a-0e17-44df-81aa-0e91dfd438d7",
  "fieldErrors": []
}
```

## Business Rules

- a transaction can only be authorized when the card status is `ACTIVE`
- debit transactions use the account balance for validation
- credit transactions use the card available limit for validation
- every transaction stores amount, type, status, reference, merchant, and timestamp
- failed transactions persist the failure reason
- relevant authorization attempts generate an event log in MongoDB
- transaction history can be queried globally, by card, and by time period

## Technical Decisions

- PostgreSQL is used for transactional data because the core entities need strong consistency.
- MongoDB is used for event logs because the log structure is flexible and fits traceability scenarios well.
- Declined authorizations are persisted, not ignored, to preserve audit history.
- Business rule violations return `422 Unprocessable Entity` and include a `transactionId` when an attempt was persisted.
- Event logging is best effort so a temporary logging issue does not block transaction authorization.
- H2 is used only in tests to keep integration feedback fast and easy to run locally.
- The project stays as a single service, but the package organization leaves room for future extraction by context.

## Error Handling

The API includes:

- Bean Validation for request payloads
- custom exceptions for business and resource errors
- a global exception handler for consistent error responses
- meaningful error codes such as `CARD_INACTIVE` and `INSUFFICIENT_LIMIT`

## Flyway Migrations

Flyway is enabled by default and runs automatically on application startup.

Main scripts:

- `V1__create_transaction_schema.sql`
- `V2__seed_demo_data.sql`

If you need to recreate the environment from scratch, remove the existing local volumes or database and start the application again.

## What I Learned

- how to model a financial authorization flow without overengineering the service
- how to separate transactional persistence from event logging in a practical way
- how to design API responses that work for both success and business decline scenarios
- how to combine unit tests and integration tests to validate business rules and API behavior
- how to keep a project portfolio-friendly by balancing code quality, realism, and simplicity

## Next Steps

- add idempotency support for repeated authorization references
- introduce pagination for large transaction histories
- publish events asynchronously with a queue for higher resilience
- add observability with metrics and structured logs
- create endpoints to inspect event logs for operational use
- add authentication and authorization for protected access

## Git Workflow

The branch and commit strategy used for this project is documented in [docs/git-roadmap.md](/home/nicolas/dev/card-transactions-service/docs/git-roadmap.md).

