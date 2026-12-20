CREATE TABLE users (
  id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  name          VARCHAR(60) NOT NULL,
  email         VARCHAR(254) UNIQUE NOT NULL,
  password_hash VARCHAR(255) NOT NULL,
  role          VARCHAR(20) NOT NULL,
  active        BOOLEAN NOT NULL DEFAULT true,
  created_at    TIMESTAMPTZ NOT NULL DEFAULT now(),

  CONSTRAINT ck_users_role CHECK (role IN ('REPORTER', 'ANALYST', 'ADMIN'))
);

CREATE TABLE incidents (
  id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  title          VARCHAR(200) NOT NULL,
  description    VARCHAR(5000) NOT NULL,
  severity       VARCHAR(20) NOT NULL,
  status         VARCHAR(20) NOT NULL DEFAULT 'OPEN',
  closure_reason VARCHAR(20),
  reporter_id    BIGINT NOT NULL REFERENCES users(id),
  assignee_id    BIGINT REFERENCES users(id),
  created_at     TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at     TIMESTAMPTZ NOT NULL DEFAULT now(),

  CONSTRAINT ck_incidents_severity             CHECK (severity IN ('INFO', 'LOW', 'MEDIUM', 'HIGH', 'CRITICAL')),
  CONSTRAINT ck_incidents_status               CHECK (status IN ('OPEN', 'IN_PROGRESS', 'RESOLVED', 'CLOSED')),
  CONSTRAINT ck_incidents_closure_reason       CHECK (closure_reason IN ('FIXED', 'DUPLICATE', 'NO_IMPACT', 'WITHDRAWN', 'FALSE_POSITIVE')),
  CONSTRAINT ck_incidents_closed_has_reason    CHECK ((status = 'CLOSED') = (closure_reason IS NOT NULL)),
  CONSTRAINT ck_incidents_withdrawn_unassigned CHECK (closure_reason <> 'WITHDRAWN' OR assignee_id IS NULL),
  CONSTRAINT ck_incidents_open_unassigned      CHECK (status <> 'OPEN' OR assignee_id IS NULL),
  CONSTRAINT ck_incidents_working_has_assignee CHECK (status NOT IN ('IN_PROGRESS', 'RESOLVED') OR assignee_id IS NOT NULL)
);

CREATE INDEX idx_incidents_reporter        ON incidents (reporter_id);
CREATE INDEX idx_incidents_assignee        ON incidents (assignee_id);
CREATE INDEX idx_incidents_status_severity ON incidents (status, severity);

CREATE TABLE status_history (
  id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  from_status   VARCHAR(20),
  to_status     VARCHAR(20) NOT NULL,
  incident_id   BIGINT NOT NULL REFERENCES incidents(id),
  changed_by_id BIGINT REFERENCES users(id),
  changed_at    TIMESTAMPTZ NOT NULL DEFAULT now(),

  CONSTRAINT ck_status_history_from_status CHECK (from_status IN ('OPEN', 'IN_PROGRESS', 'RESOLVED')),
  CONSTRAINT ck_status_history_to_status   CHECK (to_status IN ('OPEN', 'IN_PROGRESS', 'RESOLVED', 'CLOSED'))
);

CREATE INDEX idx_status_history_incident ON status_history (incident_id);

CREATE TABLE audit_log (
  id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  actor_id    BIGINT REFERENCES users(id),
  action      VARCHAR(30) NOT NULL,
  entity_type VARCHAR(20) NOT NULL,
  entity_id   BIGINT NOT NULL, -- Polymorphic: no FK; depends on entity_type
  old_value   JSONB,
  new_value   JSONB NOT NULL,
  occurred_at TIMESTAMPTZ NOT NULL DEFAULT now(),

  CONSTRAINT ck_audit_log_action      CHECK (action IN (
                'INCIDENT_CREATED', 'INCIDENT_UPDATED', 'SEVERITY_CHANGED', 'STATUS_CHANGED',
                'ASSIGNEE_CHANGED', 'COMMENT_ADDED', 'USER_CREATED', 'USER_DEACTIVATED', 'ROLE_CHANGED')),
  CONSTRAINT ck_audit_log_entity_type CHECK (entity_type IN ('USER', 'INCIDENT', 'COMMENT'))
);

CREATE INDEX idx_audit_log_entity      ON audit_log (entity_type, entity_id);
CREATE INDEX idx_audit_log_actor       ON audit_log (actor_id);
CREATE INDEX idx_audit_log_occurred_at ON audit_log (occurred_at);
