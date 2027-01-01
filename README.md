# PaySphere

PaySphere lets a demo operator move simulated credits among pre-seeded wallets, then inspect the posted transfer and each wallet's balance. It contains no real funds, card information or banking credentials. Built with AI assistance as a portfolio project.
username:operator
password:b28bb3332f8bbce72ed8fc0e96a00c23

## Live demo

[Explore the public PaySphere demo](https://paysphere-mustaq888.vercel.app/?demo=1). Browse fictional wallet balances and filter the sample transfer journal without signing in.

The [operator workspace](https://paysphere-mustaq888.vercel.app/) uses a private login and persists simulated transfers in Neon PostgreSQL. The deployment owner can find `DEMO_PASSWORD` in Render and sign in as `operator`. The live check posted a seven-credit transfer and verified it in the journal after a reload.

## Relationship to existing portfolio projects

Finora Ledger already implements a simulated wallet using Java HttpServer, JDBC and vanilla JavaScript. PaySphere is a Spring Boot and React modernization checkpoint for that portfolio topic. It models named wallets, authenticated administration and PostgreSQL-backed transfers with ordered row locks. Review and verify it as a modernization branch before deciding how to integrate it with the existing Finora demo. CrediKhaata covers shop customer credit and repayment, a separate workflow.

## Run locally

Use Java 21, Maven, Node 22 and a dedicated PostgreSQL 16 database. Create the empty database, then export the variables in .env.example in the backend shell. Set a BCrypt password hash with the Spring Security {bcrypt} prefix for the demo operator. The application does not load .env files automatically.

Run `mvn spring-boot:run` from the root. Flyway creates the tables and loads synthetic wallet balances. In a second terminal, run `npm ci` and `npm run dev` from frontend/. Open the Vite URL and enter the demo operator credentials. The Vite proxy forwards /api to Spring Boot. Credentials are held in frontend memory and cleared on sign-out. Use HTTPS and a same-origin API proxy in production.

## Routes

Overview shows the sum of credits. Wallets lists balances. Transfer posts credits between wallets. Journal shows up to 100 recent transfers and filters by wallet. The login screen authenticates the operator. This checkpoint uses a shared single-operator sandbox. Per-user wallet ownership, pagination beyond 100 transfers and production browser QA are pending.

## API and data model

All requests use HTTP Basic authentication. The /api/wallets endpoint returns simulated wallets. GET /api/transfers returns recent records. POST /api/transfers requires JSON containing requestId (UUID), sender and recipient wallet IDs, and credits (positive integer). The same request ID and payload returns the existing entry. Invalid input returns 400, missing wallets return 404, and rejected balances or conflicting IDs return 409. Unauthorized requests return 401.

React calls Spring MVC, which delegates writes to a transactional service and JPA repositories. PostgreSQL stores one wallet row per balance and one transfer entry referencing both wallets. The service locks wallets by ascending ID, validates balance and limit, and commits both balance updates with the immutable journal row. A duplicate primary key rolls the transaction back. PostgreSQL also enforces positive transfers, distinct wallets, valid references and balance bounds.

## Checks

Run `mvn verify` and `npm run build`. The CI recipe also exercises the live API with PostgreSQL, checks duplicate requests and insufficient balances, and restarts the API to confirm persistence. Run the SQL checks on a dedicated empty test database only. Apply the migration, run db-smoke.sql, restart PostgreSQL, then run db-reopen.sql.

Hosting is pending verification of free Spring Boot and PostgreSQL quotas and billing. No live URL has been assigned.
