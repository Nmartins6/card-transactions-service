# Git Workflow And Delivery Plan

This project was structured with a simple but realistic workflow for a junior backend developer who wants to show organization, incremental delivery, and clean history.

## Branch Strategy

- `main`: stable branch, reserved for release-ready code.
- `develop`: integration branch used to consolidate completed work.
- `feature/project-setup`: Spring Boot bootstrap, base configuration, project structure, and build tooling.
- `feature/transaction-core`: domain modeling, authorization rules, persistence, REST endpoints, and error handling.
- `feature/testing-and-delivery`: unit tests, integration tests, Docker, request examples, and final documentation.
- `feature/angular-frontend`: Angular frontend, dashboard, authorization form, transaction history screen, and full-stack Docker setup.
- `fix/test-profile-mongo-repositories`: small follow-up fix to isolate MongoDB from the H2 integration test profile.

## Suggested Delivery Sequence

1. Create `develop` from `main`.
2. Open `feature/project-setup` from `develop`.
3. Merge `feature/project-setup` into `develop`.
4. Open `feature/transaction-core` from `develop`.
5. Merge `feature/transaction-core` into `develop`.
6. Open `feature/testing-and-delivery` from `develop`.
7. Merge `feature/testing-and-delivery` into `develop`.
8. Open `fix/test-profile-mongo-repositories` from `develop` if test isolation needs adjustment.
9. Open `feature/angular-frontend` from `develop` to add a simple but realistic UI for the backend flows.
10. Merge `feature/angular-frontend` into `develop`.
11. Merge `develop` into `main` when the project is ready for showcase.

## Commit Roadmap

These are the commit messages used as a reference for a clean, human and incremental history:

1. `chore: initialize Spring Boot project`
2. `chore: add application profiles and Flyway setup`
3. `feat: model account card and transaction entities`
4. `feat: implement transaction authorization rules`
5. `feat: add transaction history endpoints`
6. `feat: persist transaction event logs in MongoDB`
7. `test: add unit tests for transaction service`
8. `test: add integration tests for transaction endpoints`
9. `chore: add Docker support`
10. `fix: disable Mongo repositories in test profile`
11. `docs: improve README with architecture and usage`
12. `feat: initialize Angular frontend workspace`
13. `feat: add transaction dashboard and authorization UI`
14. `feat: add transaction history page`
15. `chore: add frontend Docker setup`
16. `docs: update README for full-stack usage`

## Why This Flow Works Well

- The first branch keeps the project bootstrap isolated and easy to review.
- The business branch focuses on domain and API behavior without mixing documentation noise.
- The delivery branch groups verifications and operational files that are usually reviewed together.
- The fix branch reflects a realistic adjustment found while validating the integration environment.
- The frontend branch stays isolated from the backend core so the UI can evolve without mixing business-rule commits.
