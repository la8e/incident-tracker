# 0005: Use RFC 9457 Problem Details, with machine-readable codes, for errors
Status: accepted (2026-12-14)
**Context:** Without a standard, each endpoint could return a different error shape, forcing clients to  handle each in a different way.
**Decision:** All errors return `application/problem+json` (Spring `ProblemDetail`): `type, title, status, detail, instance`, and extensions `code` (defined in the catalog), `timestamp`, and `errors[]` for validation failures.
**Alternatives:** A custom shape. Rejected: reinvents a standard, and requires custom handlers. Raw framework errors. Rejected: can expose internals.
**Consequences:** Every new error needs a code and a catalog entry; `detail` must never expose internals; Spring Security's 401/403 need custom handlers with the same format.