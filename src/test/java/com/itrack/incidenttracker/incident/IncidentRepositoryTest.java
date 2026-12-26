package com.itrack.incidenttracker.incident;

import com.itrack.incidenttracker.TestcontainersConfiguration;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(TestcontainersConfiguration.class)
class IncidentRepositoryTest {
    @Autowired JdbcTemplate jdbc;
    @Autowired EntityManager em;
    @Autowired IncidentRepository repo;

    private Long insertUser(String email, String role) {
        return jdbc.queryForObject("""
                        INSERT INTO users (name, email, password_hash, role)
                        VALUES ('a', ?, 'b', ?) RETURNING id""",
                Long.class,
                email,
                role);
    }

    @Test
    void reportedIncidentIsRetrievedFromTheDB() {
        long reporterId = insertUser("u1@test.com", "REPORTER");
        Incident incident = repo.saveAndFlush(Incident.report("title", "desc",
                Severity.INFO, reporterId));
        em.clear();

        Incident retrieved = repo.findById(incident.getId()).orElseThrow();

        assertThat(retrieved.getId()).isNotNull();
        assertThat(retrieved.getTitle()).isEqualTo("title");
        assertThat(retrieved.getDescription()).isEqualTo("desc");
        assertThat(retrieved.getSeverity()).isEqualTo(Severity.INFO);
        assertThat(retrieved.getStatus()).isEqualTo(IncidentStatus.OPEN);
        assertThat(retrieved.getReporterId()).isEqualTo(reporterId);
        assertThat(retrieved.getAssigneeId()).isNull();
        assertThat(retrieved.getClosureReason()).isNull();
    }

    @Test
    void timestampsAreFilledOnInsert() {
        long reporterId = insertUser("u2@test.com", "REPORTER");
        Incident incident = repo.saveAndFlush(Incident.report("title", "desc",
                Severity.INFO, reporterId));
        em.clear();

        Incident retrieved = repo.findById(incident.getId()).orElseThrow();

        assertThat(retrieved.getCreatedAt()).isNotNull();
        assertThat(retrieved.getUpdatedAt()).isNotNull();
    }
}
