# Incident Tracker

A REST API for reporting and triaging security incidents.
Spring Boot, PostgreSQL, JWT auth with roles (reporter, analyst, admin).

**Status:** M1, project skeleton (see docs/roadmap.md)

## Prerequisites
- Java 25
- Docker (with Compose)

## Run locally
1. `cp .env.example .env` and change the password
2. `docker compose up -d db`
3. `./mvnw spring-boot:run`
4. check: `curl localhost:8080/actuator/health`

## Tests
`./mvnw verify` (currently needs the database running)

## Documentation
- Requirements: docs/requirements.md
- Design: docs/design/ (data-model, API contract, decisions)

# License
MIT
