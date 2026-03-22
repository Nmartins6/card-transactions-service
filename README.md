# Card Transactions Service

Full-stack portfolio project that simulates a card transaction platform in a financial context. The backend is responsible for authorization, validation, transaction history, and event traceability, while the Angular frontend offers a clean interface to exercise the main flows end to end.

## Business Context

When a card transaction reaches a payment system, the platform needs to answer one critical question quickly and reliably: should this transaction be approved right now?

This project models that decision flow with a practical scope:

- debit transactions validate available account balance
- credit transactions validate available card limit
- inactive cards are rejected
- declined attempts are still persisted for auditability
- every relevant authorization attempt creates an event log for traceability

The result is a realistic portfolio piece for Java backend roles in fintech, banking, payments, or transaction-heavy systems, now complemented by a lightweight Angular UI for demonstration.

## Recruiter Snapshot

This repository demonstrates:

- Java 21
- Spring Boot
- REST API design
- Spring Data JPA
- PostgreSQL
- MongoDB
- Flyway migrations
- Angular 20
- Docker and Docker Compose
- Unit tests with JUnit and Mockito
- Integration tests with H2 and MockMvc
- Clean Code and practical SOLID decisions
- Backend architecture with clear separation of responsibilities

## What The System Does

- authorizes debit and credit transactions using explicit business rules
- validates active card status, account balance, and available card limit
- stores transaction history with status, amount, reference, type, and failure reason
- persists traceability events in MongoDB
- exposes REST endpoints for authorization, history, and health checks
- offers an Angular dashboard to visualize status, run authorizations, and inspect history

## Architecture Overview

The project keeps the backend as a single Spring Boot service with modular boundaries inspired by microservices. This preserves clarity for a portfolio repository without adding unnecessary distributed-system complexity.

```text
Angular Frontend
  -> REST API
      -> Spring Boot Application
          -> Service Layer
              -> PostgreSQL (accounts, cards, transactions)
              -> MongoDB (transaction event logs)
```

### Backend Layers

- `controller`: HTTP entry points and request handling
- `service`: business rules, orchestration, and transaction flow
- `repository`: access to relational and document storage
- `domain`: JPA entities, Mongo documents, and enums
- `dto`: request and response contracts
- `exception`: custom exceptions and centralized error handling
- `mapper`: conversion between domain and API responses

### Frontend Scope

- `dashboard`: API health and recent transaction overview
- `authorize`: transaction submission form with backend feedback
- `transactions`: history filters and transaction details

## Technologies

### Backend

- Java 21
- Spring Boot 3.3
- Spring Web
- Spring Data JPA
- Spring Data MongoDB
- PostgreSQL
- MongoDB
- Flyway
- Maven Wrapper

### Frontend

- Angular 20
- TypeScript
- SCSS
- Angular HttpClient
- Reactive Forms

### Quality And Tooling

- JUnit 5
- Mockito
- H2 Database
- Docker
- Docker Compose
- Git and GitHub workflow

## Project Structure

```text
card-transactions-service
├── docs
│   ├── api-examples.http
│   └── git-roadmap.md
├── frontend
│   ├── src/app
│   │   ├── core
│   │   └── features
│   ├── Dockerfile
│   ├── nginx.conf
│   └── package.json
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

- `docs/api-examples.http`: ready-to-run HTTP examples for the REST API
- `docs/git-roadmap.md`: branch and commit strategy used in the project
- `frontend/src/app/core`: frontend models and API services
- `frontend/src/app/features`: dashboard, authorization, and history screens
- `src/main/resources/db/migration`: Flyway schema and seed data

## Domain Model

The current domain covers the core objects needed for a realistic authorization flow:

- `Account`: stores account balance and owner information
- `Card`: links a card to an account and stores status and available credit limit
- `Transaction`: stores authorization attempts, status, type, amount, merchant, reference, and failure reason
- `TransactionStatus`: `APPROVED` or `DECLINED`
- `TransactionType`: `DEBIT` or `CREDIT`
- `TransactionEventLog`: MongoDB document used for traceability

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
- Node.js 20 LTS or 22 LTS
- npm 10+
- Docker optional, if you want to start databases quickly
- PostgreSQL and MongoDB available locally if you run the backend outside Docker

### Backend Environment Variables

The backend already has sensible defaults for local development:

- `DB_URL=jdbc:postgresql://localhost:5432/card_transactions`
- `DB_USERNAME=card_user`
- `DB_PASSWORD=card_pass`
- `MONGODB_URI=mongodb://localhost:27017/card_transactions_logs`
- `SERVER_PORT=8080`

### Start Only The Databases With Docker

```bash
docker compose up -d postgres mongodb
```

### Run The Backend

```bash
./mvnw spring-boot:run
```

### Run The Angular Frontend

```bash
cd frontend
npm install
npm start
```

The UI runs on `http://localhost:4200` and proxies `/api` requests to the backend on `http://localhost:8080`.

## How To Run With Docker

```bash
docker compose up --build
```

Services started by the compose file:

- frontend on `http://localhost:4200`
- backend API on `http://localhost:8080`
- PostgreSQL on `localhost:5432`
- MongoDB on `localhost:27017`

The frontend container serves the Angular build through Nginx and forwards `/api` requests to the Spring Boot service.

## Running Tests

### Backend Tests

```bash
./mvnw test
```

### Frontend Build Validation

```bash
cd frontend
npm run build
```

### Test Scope

- unit tests validate the transaction authorization rules with Mockito
- integration tests validate the REST API with MockMvc and H2
- frontend build validation confirms the Angular application compiles correctly
- MongoDB is disabled in the backend test profile so the integration suite stays focused on the main business flow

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

## Frontend Experience

The Angular application was designed to support the same manual checks a reviewer would likely perform when opening the repository for the first time:

- overview page with backend health and latest transactions
- authorization page connected directly to the API
- transaction history page with filters and detail inspection
- demo cards visible in the sidebar for quick scenario selection

This keeps the project useful for both technical reviewers and non-technical stakeholders who prefer a visual walkthrough over direct API calls.

## Technical Decisions

- **Single backend service with modular boundaries**: keeps the code easy to understand while still showing separation of responsibilities.
- **PostgreSQL + MongoDB**: relational data remains transactional, while event logs stay isolated in a document store.
- **Flyway for schema and seed control**: makes the local environment reproducible and easy to review.
- **Angular as a thin client**: the UI demonstrates consumption of the REST API without moving business rules away from the backend.
- **Relative `/api` calls in the frontend**: simplifies local development with a proxy and production usage with Nginx.
- **Docker Compose for the full stack**: helps reviewers run the project quickly with minimal setup.

## What This Project Demonstrates

- Java with practical object modeling and service orchestration
- Spring Boot for REST API development
- JPA repositories and relational persistence
- PostgreSQL modeling for transaction data
- MongoDB usage for operational event logs
- Angular integration with backend APIs
- Dockerized local environment
- Automated testing for service and API flows
- Clean Code and moderate SOLID application
- Clear backend package organization

## Next Steps

- add authentication and role-based access to the frontend
- introduce pagination for transaction history
- add frontend unit tests for the main screens
- publish structured domain events to a message broker
- add metrics and observability with Prometheus and Grafana
- create CI workflows for build, test, and image validation

## Key Learnings

- clear business rules matter more than complex architecture in financial backends
- traceability becomes more valuable when both successful and failed attempts are stored consistently
- a simple frontend can make a backend portfolio project easier to understand during reviews
- Docker and seed data significantly improve the first-run experience for recruiters and peers
- incremental branches and small commits make the project history easier to explain in interviews
