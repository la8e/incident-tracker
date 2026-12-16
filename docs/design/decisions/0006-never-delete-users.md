# 0006: Deactivate users instead of deleting them 
Status: accepted (2026-12-13)
**Context:** Users are referenced by incidents, comments, status history, and audit entries, and the audit log must stay intact.
**Decision:** Users are never deleted, only deactivated.
**Alternatives:** Hard delete. Rejected: breaks foreign keys and traceability.
**Consequences:** Conflicts with erasure requests; anonymization would be a later feature; queries must consider `active` only.