### user stories
**US-01**: As a reporter, I want to create an incident so that the security team knows about it.

_Acceptance criteria_:
- Incident has title, description and initial severity
- New incident's start state is OPEN
- Reporter is automatically set to the logged-in user
- Title is required, max 200 chars
- Description is required, max length 5000 chars

**US-02**: As a reporter, I want to view my reports so that I can track their progress.

_Acceptance criteria_:
- Can only view their own reports
- Accessing someone else's reports returns 404

**US-03**: As a reporter, I want to withdraw my report while it's still OPEN so that I can close false-positive.

_Acceptance criteria_:
- Can only change their own reports
- only their OPEN reports can be changed to CLOSED
- reason for closure is set to WITHDRAWN automatically

**US-04**: As an analyst, I want to view incident's details (with comments and status history) so that I can process them.

_Acceptance criteria_:
- Can Access any incident's details

**US-05**: As an analyst, I want to filter incidents by severity and status so that I can prioritize handling.

_Acceptance criteria_:
- filters: severity, status, assignee (incl. "me") - any combo.
- Results are paginated (10/page)
- sort: createdAt or severity, either direction: default newest first
- Reporters calling this endpoint only get their own incidents 

**US-06**: As an analyst, I want to comment on incidents so that I can write notes and communicate with the reporter for more info.

_Acceptance criteria_:
- Can add comments to reports
- Comment body is required, max length 1000 char
- Can see reporter replys
- Comments are not allowed on CLOSED Incidents.

**US-07**: As an analyst, I want to be able to change incident status so that I can reflect the current incident state.

_Acceptance criteria_:
- can change status from: IN_PROGRESS -> CLOSED, IN_PROGRESS -> RESOLVED, RESOLVED -> CLOSED, RESOLVED -> IN_PROGRESS.
- Transitions not in the lifecycle table are rejected with an error; nothing changes.
- CLOSED is terminal: no transition out, no edits, no new assignments
- Closing requires a reason: reporters cannot choose one (WITHDRAWN is set automatically). analysts/admins choose from FALSE_POSITIVE, DUPLICATE, NO_IMPACT, FIXED. WITHDRAWN cannot be chosen manually
- Every status change is recorded in the incident's status history

**US-08**: As an admin, I want to Create/deactivate accounts so that I can on-board/off-board.

_Acceptance criteria_:
- Only admin has the privilege to create accounts
- Can only create new user if not exists (email)
- Can only deactivate an active account
- IN_PROGRESS incidents assigned to the user go back to OPEN and are unassigned.
- Cannot deactivate his own account (prevent locked-out)

**US-09**: As an admin, I want to be able to change user's role so that I can promote or demote users.

_Acceptance criteria_:
- A user has exactly one role
- Cannot remove the admin role from the last active admin
- Role change takes effect on the user's next login

**US-10**: As an admin, I want to be able to view the audit log so that I can comply with auditors.

_Acceptance criteria_:
- Every incident creation, edit, comment, status change, user creation/deactivation, assignment and role change produce and audit entry
- Each entry records: who, what action, which entity, when, old value -> new value
- Audit entries cannot be edited or deleted through any endpoint
- Admin can filter the log by incident, user, and date range

**US-11**: As an Analyst I want to be able to edit incident severity so that I can reflect the real impact

_Acceptance criteria_:
- Can change severity to the appropriate level

**US-12**: As an admin, I want to Assign incidents to analysts so that I can efficiently hand incidents to who can handle it better.

_Acceptance criteria_:
- Can assign incidents to active analysts only
- Can reassign an incident to a different analyst
- Assigned incidents automatically move from OPEN -> IN_PROGRESS

**US-13**: As a user, I want to log in so that I can access the system according to my role.

_Acceptance criteria_:
- Valid credentials return a JWT; invalid ones return 401 with a generic message
- Deactivated users cannot log in (token expires after 15 min)
- Requests without a valid token are rejected with 401

**US-14**: As a reporter, I want to be able to comment on my reports so that I can reply to the analyst and further describe the problem if needed.

_Acceptance criteria_:
- Comment body is required, max length 1000 char
- Can comment on his own reports only
- Can only comment after the report becomes IN_PROGRESS
- Comments are not allowed on CLOSED Incidents

**US-15**: As an analyst, I want to self-assign incidents so that I can handle incidents when the admin isn't available or there is a lot of incidents.

_Acceptance criteria_:
- the analyst is active
- the incident has not been assigned yet
- analyst can only assign to themselves

**US-16**: As a reporter, I want to edit reports so that I can add any missing details or better describe the incident

_Acceptance criteria_:
- can only edit his own reports
- the report state is OPEN

### Enumerations
- status: OPEN, IN_PROGRESS, RESOLVED, CLOSED
- severity: INFO, LOW, MEDIUM, HIGH, CRITICAL
- closure reason: FIXED, DUPLICATE, NO_IMPACT, WITHDRAWN, FALSE_POSITIVE
- role: REPORTER, ANALYST, ADMIN

### Permission Matrix

| Action                        | Reporter                        | Analyst       | Admin |
| ----------------------------- | ------------------------------- | ------------- | ----- |
| Create incident               | yes                             | yes           | yes   |
| View incident                 | own only                        | yes           | yes   |
| Change status                 | own, OPEN -> CLOSED only        | Assigned only | yes   |
| Edit incident (title/desc)    | own, OPEN only                  | no            | no    |
| Change severity               | no                              | yes           | yes   |
| Delete incident               | no                              | no            | no    |
| Assign incident to an analyst | no                              | self-only     | yes   |
| Comment on incident           | own only                        | yes           | yes   |
| View comments                 | own only, analyst/admin replies | yes           | yes   |
| Create/deactivate users       | no                              | no            | yes   |
| Change user's role            | no                              | no            | yes   |
| View audit log                | no                              | no            | yes   |

### Incident Lifecycle

| From        | To          | Who                    | Meaning                                     |
| ----------- | ----------- | ---------------------- | ------------------------------------------- |
| OPEN        | IN_PROGRESS | system (on assignment) | assigned; not set directly via /transitions |
| OPEN        | CLOSED      | reporter (own), admin  | False positive / withdrawn / duplicate      |
| IN_PROGRESS | RESOLVED    | assignee/admin         | handled                                     |
| IN_PROGRESS | OPEN        | system                 | assignment revoked                          |
| IN_PROGRESS | CLOSED      | assignee/admin         | not real/no impact                          |
| RESOLVED    | CLOSED      | assignee/admin         | finalized                                   |
| RESOLVED    | IN_PROGRESS | assignee/admin         | persisted after the fix                     |

### Invariant
- OPEN -> has no assignee
- IN_PROGRESS or RESOLVED -> has an assignee
- CLOSED -> has a closure reason
- WITHDRAWN -> no assignee (withdrawal only happens while OPEN)

### Out of Scope
- Email/Slack notifications
- File Attachments
- Internal (analyst-only) comments
- SLA timers
