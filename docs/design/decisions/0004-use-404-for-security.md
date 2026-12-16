# 0004: Return 404 for incidents the caller may not see
Status: accepted (2026-12-13)
**Context**: A reporter requesting someone else's report could receive 403 or 404.
**Decision**: 404 for both "doesn't exist" and "not yours". (RFC 9110)
**Alternatives**: 403. Rejected: confirms existence therefore leaks info.
**Consequences**: Harder debugging; both return same body.