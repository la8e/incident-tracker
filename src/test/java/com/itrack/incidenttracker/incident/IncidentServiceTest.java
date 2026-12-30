package com.itrack.incidenttracker.incident;

import com.itrack.incidenttracker.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

import static com.itrack.incidenttracker.support.TestUsers.insertUser;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
@Import(TestcontainersConfiguration.class)
class IncidentServiceTest {

    @Autowired private JdbcTemplate jdbc;
    @Autowired private IncidentService service;

    @Test
    void createReturnsAnOpenIncident() {
        long reporter = insertUser(jdbc, "REPORTER");
        IncidentResponse created = service.create(reporter,
                new CreateIncidentRequest("title", "desc", Severity.INFO));

        assertThat(created.id()).isNotNull();
        assertThat(created.status()).isEqualTo(IncidentStatus.OPEN);
        assertThat(created.reporterId()).isEqualTo(reporter);
        assertThat(created.assigneeId()).isNull();
    }

    @Test
    void createdIncidentIsPersisted() {
        long reporter = insertUser(jdbc, "REPORTER");
        IncidentResponse created = service.create(reporter,
                new CreateIncidentRequest("Suspicious Login",
                        "There was a login attempt ...",
                        Severity.HIGH));

        Map<String, Object> row = jdbc.queryForMap("SELECT * FROM incidents WHERE id=?", created.id());

        assertThat(row)
                .containsEntry("title", "Suspicious Login")
                .containsEntry("description", "There was a login attempt ...")
                .containsEntry("severity", "HIGH")
                .containsEntry("reporter_id", reporter)
                .containsEntry("assignee_id", null);
        assertThat(row.get("created_at")).isNotNull();
        assertThat(row.get("updated_at")).isNotNull();
    }
}
