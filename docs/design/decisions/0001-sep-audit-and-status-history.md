# 0001: Separate the incident status history from the audit log
Status: accepted (2026-12-10)
**Context:** Status changes are both product data and compliance data (audit log).
**Decision:** Store status changes in a separate table while also including them in the audit log.
**Alternatives:** One generic event table. Rejected: every incident page would filter by entity type and parse JSON to render a timeline.
**Consequences:** each status change is written twice, so both writes must share one transaction..