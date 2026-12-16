# 0003: use VARCHAR + CHECK instead of native Postgres enums
Status: accepted (2026-12-11)
**Context:** Fixed value sets (status, severity, role, ...) need enforcing in the database. Postgres offers native ENUM types.
**Decision:** Store values as VARCHAR with a CHECK constraint, mapped to Java enums as strings.
**Alternatives:** Native ENUM. Rejected: needs extra Hibernate mapping, and adding a value requires `ALTER TYPE`.
**Consequences:** Values are redundant (Java and the Constraint), so a sync test is required