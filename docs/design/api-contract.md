### Endpoints

| Method | Path                                 | Who                                                         | In                                                                           | Success                                   | Errors                  | Story        |
|--------|--------------------------------------|-------------------------------------------------------------|------------------------------------------------------------------------------|-------------------------------------------|-------------------------|--------------|
| POST   | `/api/v1/incidents`                  | any role                                                    | body `{title, description, severity}`                                        | 201 + incident                            | 400, 401                | US-01        |
| GET    | `/api/v1/incidents`                  | any, reporter own only                                      | query `status, severity, assigneeId (or "me"), page, size, sort`             | 200 + page of incidents                   | 400, 401                | US-02, US-05 |
| GET    | `/api/v1/incidents/{id}`             | any, reporter own only                                      | none                                                                         | 200 + incident                            | 401, 404                | US-02, US-04 |
| PATCH  | `/api/v1/incidents/{id}`             | reporter, own, OPEN                                         | body `{title?, description?}`                                                | 200 + incident                            | 400, 401, 403, 404, 409 | US-16        |
| PUT    | `/api/v1/incidents/{id}/severity`    | analyst, admin                                              | body `{severity}`                                                            | 200 + incident                            | 400, 401, 403, 404, 409 | US-11        |
| POST   | `/api/v1/incidents/{id}/transitions` | reporter (own, OPEN->CLOSED), assignee, admin               | body `{toStatus, closureReason?}`                                            | 200 + incident                            | 400, 401, 403, 404, 409 | US-03, US-07 |
| PUT    | `/api/v1/incidents/{id}/assignee`    | admin (any active analyst), analyst (self, unassigned only) | body `{assigneeId}`                                                          | 200 + incident                            | 400, 401, 403, 404, 409 | US-12, US-15 |
| POST   | `/api/v1/incidents/{id}/comments`    | any, reporter own, IN_PROGRESS+                             | body `{body}`                                                                | 201 + comment                             | 400, 401, 403, 404, 409 | US-06, US-14 |
| GET    | `/api/v1/incidents/{id}/comments`    | any, reporter own only                                      | query `page, size`                                                           | 200 + comments                            | 401, 404                | US-02, US-04 |
| GET    | `/api/v1/incidents/{id}/history`     | any, reporter own only                                      | none                                                                         | 200 + entries                             | 401,  404               | US-04        |
| GET    | `/api/v1/users`                      | admin                                                       | none                                                                         | 200 + users DTO                           | 401, 403                | US-08        |
| POST   | `/api/v1/users`                      | admin                                                       | body `{name, email, password, role}`                                         | 201 + user DTO                            | 400, 401, 403, 409      | US-08        |
| PATCH  | `/api/v1/users/{id}`                 | admin                                                       | body `{role}`                                                                | 200 + user DTO                            | 400, 401, 403, 404, 409 | US-09        |
| POST   | `/api/v1/users/{id}/deactivate`      | admin                                                       | none                                                                         | 200 + user DTO                            | 401, 403, 404, 409      | US-08        |
| GET    | `/api/v1/audit-log`                  | admin                                                       | query `(entityType, entityId)?, actorId?, action?, from?, to?, page?, size?` | 200 + log                                 | 400, 401, 403           | US-10        |
| POST   | `/api/v1/auth/login`                 | any                                                         | body `{email, password}`                                                     | 200 + {accessToken, tokenType, expiresIn} | 400, 401                | US-13        |

- `/transitions`: accepts {IN_PROGRESS, RESOLVED, CLOSED} (IN_PROGRESS only from RESOLVED).
- `/transitions`: `closureReason` is required when `toStatus=CLOSED` for analyst/admin, omitted for reporter.
  Otherwise, 400.
- Pagination: format `sort=createdAt,desc` (allowed fields: `createdAt`, `severity`). **default size** 10, **max** 100.
- Audit-log params: `entityId` is only valid together with `entityType`

### Error response format:

#### Catalog

| status | code                        | when                                                            | detail                                                       |
|--------|-----------------------------|-----------------------------------------------------------------|--------------------------------------------------------------|
| 400    | `VALIDATION_FAILED`         | Invalid field values (blank, too long, out of range) or params  | `Validation failed` + `errors[]`                             |
| 400    | `MALFORMED_REQUEST`         | Unparseable JSON, or a value incompatible with the field's type | `Malformed request body`                                     |
| 401    | `AUTHENTICATION_REQUIRED`   | Missing, invalid, or expired token                              | `Authentication required`                                    |
| 401    | `INVALID_CREDENTIALS`       | Bad login (incl. deactivated user)                              | `Invalid email or password`                                  |
| 403    | `ACCESS_DENIED`             | Role can't call this endpoint                                   | `Access denied`                                              |
| 404    | `INCIDENT_NOT_FOUND`        | Missing or not yours                                            | `Incident not found`                                         |
| 404    | `USER_NOT_FOUND`            | Missing user                                                    | `User not found`                                             |
| 404    | `ENDPOINT_NOT_FOUND`        | Unknown path                                                    | `Endpoint not found`                                         |
| 405    | `METHOD_NOT_ALLOWED`        | Wrong HTTP method                                               | `Action not supported`                                       |
| 409    | `INVALID_TRANSITION`        | Lifecycle violation                                             | `Transition from X to Y is not allowed`                      |
| 409    | `EMAIL_ALREADY_EXISTS`      | Duplicate email                                                 | `A user with this email already exists`                      |
| 409    | `INCIDENT_NOT_EDITABLE`     | Edit on a non-OPEN incident                                     | `Only OPEN incidents can be edited`                          |
| 409    | `INCIDENT_CLOSED`           | Change to a CLOSED incident                                     | `Closed incidents cannot be modified`                        |
| 409    | `INCIDENT_ALREADY_ASSIGNED` | Self-assign on assigned incident                                | `Incident is already assigned`                               |
| 409    | `ASSIGNEE_NOT_ELIGIBLE`     | Target isn't an active analyst                                  | `Assignee is not an active analyst`                          |
| 409    | `USER_ALREADY_INACTIVE`     | Deactivating an inactive user                                   | `User is already inactive`                                   |
| 409    | `SELF_DEACTIVATION`         | Admin deactivates themselves                                    | `You cannot deactivate your own account`                     |
| 409    | `LAST_ADMIN`                | Demoting the last active admin                                  | `Cannot remove the last active admin`                        |
| 409    | `COMMENTS_NOT_ALLOWED`      | Reporter comments before IN_PROGRESS                            | `Comments are not allowed until the incident is IN_PROGRESS` |
| 415    | `UNSUPPORTED_MEDIA_TYPE`    | Wrong content type                                              | `Unsupported content format`                                 |
| 500    | `INTERNAL_ERROR`            | Internal server error                                           | `Unexpected error occurred`                                  |

#### JSON format (RFC 9457: Problem Details)

- added extensions:
    - **errors[]**: A field may appear more than once, once per violation.
    - **timestamp**: ISO 8601.
    - **code**: machine-readable error codes.
- errors returned as: `Content-Type: application/problem+json`

##### examples:

```json
{
  "type": "about:blank",
  "title": "Bad Request",
  "status": 400,
  "detail": "Validation failed",
  "instance": "/api/v1/incidents",
  "code": "VALIDATION_FAILED",
  "timestamp": "2026-12-10T00:00:00Z",
  "errors": [
    {
      "field": "title",
      "message": "must not be blank"
    },
    {
      "field": "description",
      "message": "size must be between 1 and 5000"
    }
  ]
}
```

```json
{
  "type": "about:blank",
  "title": "Conflict",
  "status": 409,
  "detail": "Incident is already assigned",
  "instance": "/api/v1/incidents/67/assignee",
  "code": "INCIDENT_ALREADY_ASSIGNED",
  "timestamp": "2026-12-10T00:00:00Z"
}
```
