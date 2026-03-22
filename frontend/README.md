# Card Transactions Frontend

Angular application that complements the Spring Boot backend and makes the main transaction flows easier to validate during manual tests and portfolio reviews.

## What This Frontend Covers

- operational dashboard with API health and recent activity
- transaction authorization form connected to the backend
- transaction history screen with filters and details
- local proxy for `/api` requests during development
- production-ready static build served with Nginx in Docker

## Local Development

Recommended runtime:

- Node.js 20 LTS or 22 LTS
- npm 10+

Install dependencies:

```bash
npm install
```

Start the development server:

```bash
npm start
```

The app runs on `http://localhost:4200` and proxies API calls to `http://localhost:8080`.

## Build

```bash
npm run build
```

## Test

```bash
npm test
```

## Docker

The root `docker-compose.yml` already includes the frontend service. Run the full stack from the repository root:

```bash
docker compose up --build
```
