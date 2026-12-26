package com.itrack.incidenttracker.incident;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class IncidentResponseTest {

    @Test
    void responseMapsEveryFieldOfTheIncident() {
        Incident incident = Incident.report("title", "desc", Severity.LOW, 3L);
        Instant created = Instant.parse("2000-01-01T12:00:00Z");
        Instant updated = Instant.parse("2000-02-02T12:00:00Z");
        ReflectionTestUtils.setField(incident, "id", 1L);
        ReflectionTestUtils.setField(incident, "assigneeId", 5L);
        ReflectionTestUtils.setField(incident, "closureReason", ClosureReason.FIXED);
        ReflectionTestUtils.setField(incident, "createdAt", created);
        ReflectionTestUtils.setField(incident, "updatedAt", updated);

        IncidentResponse incidentResponse = IncidentResponse.from(incident);

        assertThat(incidentResponse.id()).isEqualTo(1L);
        assertThat(incidentResponse.title()).isEqualTo("title");
        assertThat(incidentResponse.description()).isEqualTo("desc");
        assertThat(incidentResponse.severity()).isEqualTo(Severity.LOW);
        assertThat(incidentResponse.status()).isEqualTo(IncidentStatus.OPEN);
        assertThat(incidentResponse.closureReason()).isEqualTo(ClosureReason.FIXED);
        assertThat(incidentResponse.reporterId()).isEqualTo(3L);
        assertThat(incidentResponse.assigneeId()).isEqualTo(5L);
        assertThat(incidentResponse.createdAt()).isEqualTo(created);
        assertThat(incidentResponse.updatedAt()).isEqualTo(updated);
    }
}
