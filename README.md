# Incident Tracker

A REST API for reporting and triaging security incidents.
Spring Boot, PostgreSQL, JWT auth with roles (reporter, analyst, admin).

**Status:** M2 is in progress

## Prerequisites
- Java 25
- Docker (with Compose)

## Run locally
1. `cp .env.example .env` and change the password
2. `docker compose up -d db`
3. until auth arrives, a user must be created: `docker compose exec db psql -U incident_app -d incident_tracker -c "INSERT INTO users(name,email,password_hash,role) VALUES('dev','dev@local','x','REPORTER') RETURNING id"`
4. `./mvnw spring-boot:run`
5. check: `curl localhost:8080/actuator/health`

## Tests
`./mvnw verify` (Docker must be running)

## Documentation
- Requirements: docs/requirements.md
- Design: docs/design/ (data-model, API contract, decisions)

## License
MIT
