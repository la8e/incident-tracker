### Entities
COL: TYPE, NULLABILITY, CONSTRAINTS

#### users:
- _id_: BIGINT, NOT NULL, PK, GENERATED ALWAYS AS IDENTITY
- _name_: VARCHAR(60), NOT NULL
- _email_: VARCHAR(254), NOT NULL, UNIQUE
- _password_hash_: VARCHAR(255), NOT NULL
- _role_: VARCHAR(20), NOT NULL
- _created_at_: TIMESTAMPTZ, NOT NULL, DEFAULT now()
- _active_: BOOLEAN, NOT NULL, DEFAULT true

##### Constraints
```sql
CONSTRAINT ck_users_role CHECK (role IN ('REPORTER', 'ANALYST', 'ADMIN'))
```

#### incidents:
- _id_: BIGINT, NOT NULL, PK, GENERATED ALWAYS AS IDENTITY
- _title_: VARCHAR(200), NOT NULL
- _description_: VARCHAR(5000), NOT NULL
- _created_at_: TIMESTAMPTZ, NOT NULL, DEFAULT now()
- _updated_at_: TIMESTAMPTZ, NOT NULL, DEFAULT now()
- _severity_: VARCHAR(20), NOT NULL
- _reporter_id_: BIGINT, NOT NULL, FK -> users.id,
- _assignee_id_: BIGINT, NULL, FK -> users.id
- _status_: VARCHAR(20), NOT NULL, DEFAULT 'OPEN'
- _closure_reason_: VARCHAR(20), NULL

##### Constraints
```sql
CONSTRAINT ck_incidents_severity CHECK (severity IN ('INFO', 'LOW', 'MEDIUM', 'HIGH', 'CRITICAL')),
CONSTRAINT ck_incidents_status CHECK (status IN ('OPEN', 'IN_PROGRESS', 'RESOLVED', 'CLOSED')),
CONSTRAINT ck_incidents_closure_reason CHECK (closure_reason IN ('FIXED', 'DUPLICATE', 'NO_IMPACT', 'WITHDRAWN', 'FALSE_POSITIVE')),
CONSTRAINT ck_incidents_closed_has_reason CHECK ((status = 'CLOSED') = (closure_reason IS NOT NULL)),
CONSTRAINT ck_incidents_withdrawn_unassigned CHECK (closure_reason <> 'WITHDRAWN' OR assignee_id IS NULL),
CONSTRAINT ck_incidents_open_unassigned CHECK (status <> 'OPEN' OR assignee_id IS NULL),
CONSTRAINT ck_incidents_working_has_assignee CHECK (status NOT IN ('IN_PROGRESS', 'RESOLVED') OR assignee_id IS NOT NULL)
```

#### comments:
- _id_: BIGINT, NOT NULL, PK, GENERATED ALWAYS AS IDENTITY
- _created_at_: TIMESTAMPTZ, NOT NULL, DEFAULT now()
- _body_: VARCHAR(1000), NOT NULL
- _incident_id_: BIGINT, NOT NULL, FK -> incidents.id
- _author_id_: BIGINT, NOT NULL, FK -> users.id

#### audit_log:
- _id_: BIGINT, NOT NULL, PK, GENERATED ALWAYS AS IDENTITY
- _actor_id_: BIGINT, NULL, FK -> users.id
- _action_: VARCHAR(30), NOT NULL
- _entity_type_: VARCHAR(20), NOT NULL
- _entity_id_: BIGINT, NOT NULL
- _old_value_: JSONB, NULL
- _new_value_: JSONB, NOT NULL
- _occurred_at_: TIMESTAMPTZ, NOT NULL, DEFAULT now()

##### Constraints
```sql
CONSTRAINT ck_audit_log_action CHECK (action IN (
'INCIDENT_CREATED', 'INCIDENT_UPDATED', 'SEVERITY_CHANGED', 'STATUS_CHANGED', 'ASSIGNEE_CHANGED', 'COMMENT_ADDED', 'USER_CREATED', 'USER_DEACTIVATED', 'ROLE_CHANGED')),
CONSTRAINT ck_audit_log_entity_type CHECK (entity_type IN ('USER', 'INCIDENT', 'COMMENT'))
```

#### status_history:
- _id_: BIGINT, NOT NULL, PK, GENERATED ALWAYS AS IDENTITY
- _incident_id_: BIGINT, NOT NULL, FK -> incidents.id
- _from_status_: VARCHAR(20), NULL
- _to_status_: VARCHAR(20), NOT NULL
- _changed_by_id_: BIGINT, NULL, FK -> users.id
- _changed_at_: TIMESTAMPTZ, NOT NULL, DEFAULT now()

##### Constraints
```sql
CONSTRAINT ck_status_history_from_status CHECK (from_status IN ('OPEN', 'IN_PROGRESS', 'RESOLVED')),
CONSTRAINT ck_status_history_to_status CHECK (to_status IN ('OPEN', 'IN_PROGRESS', 'RESOLVED', 'CLOSED'))
```

### indexes
```sql
incidents(reporter_id), incidents(assignee_id), incidents(status, severity)
comments(incident_id), status_history(incident_id)
audit_log(entity_type, entity_id), audit_log(actor_id), audit_log(occurred_at)
```

### Rules enforced in the service layer:
- assignee must be an active analyst
- emails are lowercased before saving


#### Relations
- a User reports many Incidents
- a User writes many Comments
- a User makes many status changes
- a User is the actor of many audit entries
- a User is assigned zero or more Incidents

- an Incident is reported by one User
- an Incident has zero or one assigned User
- an Incident has many Comments
- an Incident has many status changes

- a Comment is written by one User
- a Comment is linked to one Incident

#### ER Diagram
```mermaid
erDiagram
	USERS ||--o{ INCIDENTS : reports
	USERS |o--o{ INCIDENTS : "assigned to"
	USERS ||--o{ COMMENTS : writes
	USERS |o--o{ STATUS_HISTORY : changes
	USERS |o--o{ AUDIT_LOG : "acts in"
	INCIDENTS ||--o{ COMMENTS : has
	INCIDENTS ||--o{ STATUS_HISTORY : has
	
	USERS {
	  BIGINT id PK
    VARCHAR email UK
    VARCHAR name
    VARCHAR password_hash
    TIMESTAMPTZ created_at
    VARCHAR role
    BOOLEAN active
	}
	
	INCIDENTS {
    BIGINT id PK
    VARCHAR title
    VARCHAR description
    TIMESTAMPTZ created_at
    TIMESTAMPTZ updated_at
    VARCHAR severity
    BIGINT reporter_id FK
    BIGINT assignee_id FK
    VARCHAR status
    VARCHAR closure_reason
	}
	
	COMMENTS {
    BIGINT id PK
    BIGINT incident_id FK
    BIGINT author_id FK
    VARCHAR body
    TIMESTAMPTZ created_at
	}
	
	STATUS_HISTORY {
    BIGINT id PK
    BIGINT incident_id FK
    BIGINT changed_by_id FK
    VARCHAR from_status
    VARCHAR to_status
    TIMESTAMPTZ changed_at
	}
	
	AUDIT_LOG {
    BIGINT id PK
    BIGINT actor_id FK
    VARCHAR action
    BIGINT entity_id
    VARCHAR entity_type
    JSONB old_value
    JSONB new_value
    TIMESTAMPTZ occurred_at
	}
```
