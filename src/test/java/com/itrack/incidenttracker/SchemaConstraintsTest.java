package com.itrack.incidenttracker;

import com.itrack.incidenttracker.incident.ClosureReason;
import com.itrack.incidenttracker.incident.IncidentStatus;
import com.itrack.incidenttracker.incident.Severity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
class SchemaConstraintsTest {
    @Autowired
    JdbcTemplate jdbc;

    private Long insertUser(String role) {
        return insertUser(UUID.randomUUID() + "@test.com", role);
    }

    private Long insertUser(String email, String role) {
        return jdbc.queryForObject("""
                        INSERT INTO users(name, email, password_hash, role)
                        VALUES ('a', ?, 'b', ?) RETURNING id""",
                Long.class,
                email,
                role);
    }

    private Long insertIncident(long reporterId, Severity severity) {
        return jdbc.queryForObject("""
                        INSERT INTO incidents(title, description, severity, reporter_id)
                        VALUES ('a', 'b', ?, ?) RETURNING id""",
                Long.class, severity.name(), reporterId);
    }

    private void assertRejectedBy(String constraint, String sql, Object... args) {
        var e = assertThrows(DataIntegrityViolationException.class, () -> jdbc.update(sql, args));
        assertTrue(e.getMostSpecificCause().getMessage().contains(constraint),
                () -> "expected rejection by " + constraint + " but got: " + e.getMostSpecificCause().getMessage());
    }

    // Tests for rejected behavior

    // incidents
    @Test
    void unknownStatusIsRejected() {
        long id = insertIncident(insertUser("REPORTER"), Severity.INFO);
        assertRejectedBy("ck_incidents_status",
                "UPDATE incidents SET status='DONE' WHERE id=?", id);
    }

    @Test
    void unknownSeverityIsRejected() {
        long id = insertIncident(insertUser("REPORTER"), Severity.INFO);
        assertRejectedBy("ck_incidents_severity",
                "UPDATE incidents SET severity='NA' WHERE id=?", id);
    }

    @Test
    void unknownClosureReasonIsRejected() {
        long incidentId = insertIncident(insertUser("REPORTER"), Severity.INFO);
        assertRejectedBy("ck_incidents_closure_reason",
                "UPDATE incidents SET status='CLOSED', closure_reason='NVM' WHERE id=?", incidentId);
    }

    @Test
    void closedWithoutReasonIsRejected() {
        long incidentId = insertIncident(insertUser("ADMIN"), Severity.INFO);
        assertRejectedBy("ck_incidents_closed_has_reason",
                "UPDATE incidents SET status='CLOSED' WHERE id=?", incidentId);
    }

    @Test
    void openWithAssigneeIsRejected() {
        long incidentId = insertIncident(insertUser("REPORTER"), Severity.INFO);
        long assigneeId = insertUser("ANALYST");
        assertRejectedBy("ck_incidents_open_unassigned",
                "UPDATE incidents SET assignee_id=? WHERE id=?", assigneeId, incidentId);
    }

    @Test
    void inProgressWithoutAssigneeIsRejected() {
        long reporter = insertUser("REPORTER");
        assertRejectedBy("ck_incidents_working_has_assignee",
                """
                        INSERT INTO incidents(title, description, severity, reporter_id, status)
                        VALUES ('a', 'b', 'LOW', ?, 'IN_PROGRESS')
                        """,
                reporter);
    }

    @Test
    void resolvedWithoutAssigneeIsRejected() {
        long incidentId = insertIncident(insertUser("REPORTER"), Severity.INFO);
        assertRejectedBy("ck_incidents_working_has_assignee",
                "UPDATE incidents SET status='RESOLVED' WHERE id=?", incidentId);
    }

    @Test
    void withdrawnWithAssigneeIsRejected() {
        long incidentId = insertIncident(insertUser("REPORTER"), Severity.INFO);
        long assigneeId = insertUser("ANALYST");
        assertRejectedBy("ck_incidents_withdrawn_unassigned",
                "UPDATE incidents SET assignee_id=?, status='CLOSED', closure_reason='WITHDRAWN' WHERE id=?",
                assigneeId,
                incidentId);
    }

    @Test
    void titleLongerThan200IsRejected() {
        long userId = insertUser("REPORTER");
        assertRejectedBy("too long",
                "INSERT INTO incidents (title, description, reporter_id, severity) VALUES (?, 'a', ?, 'INFO')",
                "t".repeat(201), userId);
    }

    @Test
    void descriptionLongerThan5000IsRejected() {
        long userId = insertUser("REPORTER");
        assertRejectedBy("too long",
                "INSERT INTO incidents (title, description, severity, reporter_id) VALUES ('b', ?, 'LOW', ?)",
                "z".repeat(5001),
                userId);
    }

    // users

    @Test
    void unknownRoleIsRejected() {
        long id = insertUser("ANALYST");
        assertRejectedBy("ck_users_role",
                "UPDATE users SET role='OWNER' WHERE id=?", id);
    }

    @Test
    void duplicateEmailIsRejected() {
        insertUser("x@test.com", "ADMIN");
        assertRejectedBy("users_email_key", """
                INSERT INTO users (name, email, password_hash, role)
                VALUES ('a', ?, 'b', 'ADMIN')""", "x@test.com");
    }

    @Test
    void deletingUserWithIncidentsIsRejected() {
        long reporterId = insertUser("REPORTER");
        insertIncident(reporterId, Severity.INFO);
        assertRejectedBy("incidents_reporter_id_fkey",
                "DELETE FROM users WHERE id=?", reporterId);
    }

    @Test
    void nameLongerThan60IsRejected() {
        assertRejectedBy("too long",
                "INSERT INTO users (name, email, password_hash, role) VALUES (?, 'e', 'p', 'ADMIN')",
                "y".repeat(61));
    }

    @Test
    void emailLongerThan254IsRejected() {
        assertRejectedBy("too long",
                "INSERT INTO users (name, email, password_hash, role) VALUES ('x', ?, 'p', 'ADMIN')",
                "q".repeat(255));
    }

    // status history

    @Test
    void closedAsFromStatusIsRejected() {
        long id = insertIncident(insertUser("ANALYST"), Severity.INFO);
        assertRejectedBy("ck_status_history_from_status", """
                    INSERT INTO status_history (incident_id, from_status, to_status)
                    VALUES (?, 'CLOSED', 'OPEN')
                """, id);
    }

    @Test
    void invalidHistoryToStatusIsRejected() {
        long id = insertIncident(insertUser("ANALYST"), Severity.INFO);
        assertRejectedBy("ck_status_history_to_status", """
                    INSERT INTO status_history (incident_id, from_status, to_status)
                    VALUES (?, 'OPEN', 'NA')
                """, id);
    }

    @Test
    void nullToStatusIsRejected() {
        long incidentId = insertIncident(insertUser("ADMIN"), Severity.INFO);
        assertRejectedBy(
                "null value in column \"to_status\" of relation \"status_history\" violates not-null constraint",
                "INSERT INTO status_history (incident_id, to_status) VALUES (?, NULL)",
                incidentId);
    }

    // audit log

    @Test
    void nullNewValueIsRejected() {
        long userId = insertUser("ADMIN");
        assertRejectedBy("null value in column \"new_value\" of relation \"audit_log\" violates not-null constraint", """
                        INSERT INTO audit_log (entity_type, entity_id, action, new_value)
                        VALUES ('USER', ?, 'USER_CREATED', NULL)""",
                userId);
    }

    @Test
    void unknownAuditActionIsRejected() {
        long id = insertUser("ANALYST");
        assertRejectedBy("ck_audit_log_action", """
                INSERT INTO audit_log (action, entity_type, entity_id, new_value)
                VALUES ('USER_DELETED', 'USER', ?, '{}'::jsonb)""", id);
    }

    @Test
    void unknownAuditLogEntityTypeIsRejected() {
        long id = insertUser("ANALYST");
        assertRejectedBy("ck_audit_log_entity_type", """
                INSERT INTO audit_log (action, entity_type, entity_id, new_value)
                VALUES ('USER_CREATED', 'ACTOR', ?, '{}'::jsonb)""", id);
    }

    @Test
    void auditLogWithoutEntityIdIsRejected() {
        assertRejectedBy("entity_id", """
                INSERT INTO audit_log (action, entity_type, new_value)
                VALUES ('USER_CREATED', 'USER', '{}'::jsonb)""");
    }

    // Tests for accepted behavior

    // incidents
    @Test
    void titleExactly200IsAccepted() {
        long reporterId = insertUser("REPORTER");
        long incidentId = insertIncident(reporterId, Severity.INFO);
        jdbc.update("UPDATE incidents SET title=? WHERE id=?",
                "t".repeat(200), incidentId);
        assertEquals(200, jdbc.queryForObject(
                "SELECT LENGTH(title) from incidents WHERE id=?", Long.class, incidentId));
    }

    @Test
    void descriptionExactly5000IsAccepted() {
        long reporterId = insertUser("REPORTER");
        long incidentId = insertIncident(reporterId, Severity.INFO);
        jdbc.update("UPDATE incidents SET description=? WHERE id=?",
                "z".repeat(5000), incidentId);
        assertEquals(5000, jdbc.queryForObject(
                "SELECT LENGTH(description) FROM incidents WHERE id=?", Long.class, incidentId));
    }

    @Test
    void defaultIncidentStatusIsAccepted() {
        long incidentId = insertIncident(insertUser("REPORTER"), Severity.INFO);
        String status = jdbc.queryForObject("SELECT status FROM incidents WHERE id=?",
                String.class,
                incidentId);
        assertEquals("OPEN", status);
    }

    @Test
    void openIncidentClosedWithoutAssigneeIsAccepted() {
        long id = insertIncident(insertUser("REPORTER"), Severity.INFO);
        jdbc.update("UPDATE incidents SET status='CLOSED', closure_reason='WITHDRAWN' WHERE id=?", id);
        String status = jdbc.queryForObject("SELECT status FROM incidents WHERE id=?", String.class, id);
        assertEquals("CLOSED", status);
    }

    @ParameterizedTest
    @EnumSource(Severity.class)
    void everySeverityIsAccepted(Severity severity) {
        insertIncident(insertUser("REPORTER"), severity);
    }

    @Test
    void resolvedWithAssigneeIsAccepted() {
        long id = insertIncident(insertUser("REPORTER"), Severity.INFO);
        long assigneeId = insertUser("ADMIN");
        jdbc.update("UPDATE incidents SET assignee_id=?, status='RESOLVED' WHERE id=?", assigneeId, id);
        String newStatus = jdbc.queryForObject("SELECT status FROM incidents WHERE id=?", String.class, id);
        assertEquals("RESOLVED", newStatus);
    }

    @Test
    void assignmentRevokedIsAccepted() {
        long id = insertIncident(insertUser("REPORTER"), Severity.INFO);
        long assigneeId = insertUser("ADMIN");
        jdbc.update("UPDATE incidents SET assignee_id=?, status='IN_PROGRESS' WHERE id=?", assigneeId, id);
        jdbc.update("UPDATE incidents SET status='OPEN', assignee_id=null WHERE id=?", id);
        String newStatus = jdbc.queryForObject("SELECT status FROM incidents WHERE id=?", String.class, id);
        assertEquals("OPEN", newStatus);
    }

    @Test
    void assigneeRemainsAfterClosedIsAccepted() {
        long id = insertIncident(insertUser("REPORTER"), Severity.INFO);
        long assigneeId = insertUser("ADMIN");
        jdbc.update("UPDATE incidents SET assignee_id=?, status='IN_PROGRESS' WHERE id=?", assigneeId, id);
        jdbc.update("UPDATE incidents SET status='CLOSED', closure_reason='FIXED' WHERE id=?", id);
        Long returnedId = jdbc.queryForObject("SELECT assignee_id FROM incidents WHERE id=?", Long.class, id);
        assertEquals(assigneeId, returnedId);
    }

    // WITHDRAWN is excluded; it requires an unassigned incident.
    @ParameterizedTest
    @EnumSource(value = ClosureReason.class, mode = EnumSource.Mode.EXCLUDE, names = "WITHDRAWN")
    void everyClosureReasonIsAccepted(ClosureReason testReason) {
        long id = insertIncident(insertUser("REPORTER"), Severity.INFO);
        long assignee = insertUser("ANALYST");
        jdbc.update("UPDATE incidents SET assignee_id=?, status='CLOSED', closure_reason=? WHERE id=?",
                assignee, testReason.name(), id);
        assertEquals(testReason,
                jdbc.queryForObject("SELECT closure_reason FROM incidents WHERE id=?", ClosureReason.class, id));
    }

    // users
    @Test
    void nameExactly60IsAccepted() {
        long id = insertUser("ADMIN");
        jdbc.update("UPDATE users SET name=? WHERE id=?",
                "y".repeat(60), id);
        assertEquals(60, jdbc.queryForObject(
                "SELECT LENGTH(name) from users WHERE id=?", Integer.class, id));
    }

    @Test
    void emailExactly254IsAccepted() {
        long id = insertUser("ADMIN");
        jdbc.update("UPDATE users SET email=? WHERE id=?",
                "q".repeat(254), id);
        assertEquals(254, jdbc.queryForObject(
                "SELECT LENGTH(email) from users WHERE id=?", Integer.class, id));
    }

    @ParameterizedTest
    @ValueSource(strings = {"REPORTER", "ANALYST", "ADMIN"})
    void everyUserRoleIsAccepted(String role) {
        insertUser(role);
    }

    @Test
    void newUserIsActive() {
        long userId = insertUser("REPORTER");
        Boolean isActive = jdbc.queryForObject("SELECT active FROM users WHERE id=?",
                Boolean.class,
                userId);
        assertEquals(true, isActive);
    }

    // status history
    @ParameterizedTest
    @EnumSource(value = IncidentStatus.class, mode = EnumSource.Mode.EXCLUDE, names = "CLOSED")
    void everyAllowedFromStatusIsAccepted(IncidentStatus from) {
        long id = insertIncident(insertUser("ANALYST"), Severity.INFO);
        jdbc.update("""
                INSERT INTO status_history (incident_id, from_status, to_status) VALUES (?, ?, 'CLOSED')""", id, from.name());
        assertEquals(1, jdbc.queryForObject(
                "SELECT count(*) FROM status_history WHERE from_status=? AND incident_id=?",
                Integer.class, from.name(), id));
    }

    @ParameterizedTest
    @EnumSource(IncidentStatus.class)
    void everyAllowedToStatusIsAccepted(IncidentStatus to) {
        long id = insertIncident(insertUser("ANALYST"), Severity.INFO);
        jdbc.update("""
                INSERT INTO status_history (incident_id, to_status) VALUES (?, ?)""", id, to.name());
        assertEquals(1, jdbc.queryForObject(
                "SELECT count(*) FROM status_history WHERE to_status=? AND incident_id=?",
                Integer.class, to.name(), id));
    }

    // audit log
    @ParameterizedTest
    @ValueSource(strings = {"INCIDENT_CREATED", "INCIDENT_UPDATED",
            "SEVERITY_CHANGED", "STATUS_CHANGED", "ASSIGNEE_CHANGED",
            "COMMENT_ADDED", "USER_CREATED", "USER_DEACTIVATED", "ROLE_CHANGED"})
    void everyAuditLogActionIsAccepted(String action) {
        long id = insertUser("ANALYST");
        jdbc.update("""
                        INSERT INTO audit_log (action, entity_type, entity_id, new_value)
                        VALUES (?, 'USER', ?, '{}'::jsonb)""",
                action, id);
        Integer rows = jdbc.queryForObject(
                "SELECT count(*) FROM audit_log WHERE action=? AND entity_id=?",
                Integer.class, action, id);
        assertEquals(1, rows);
    }
}
