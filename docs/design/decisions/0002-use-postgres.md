# 0002: Use PostgreSQL
Status: accepted (2026-12-11)
**Context:** We need a database with relational integrity, constraints, consistent transactions.
**Decision:** PostgreSQL (mature, strong constraints, JSONB for audit values).
**Alternatives:** MySql (viable), MongoDB (domain is relational), SQLite (not suited to a networked service).
**Consequences:** Requires a running DB server and schema migrations.