package com.itrack.incidenttracker.incident;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class IncidentTest {

    @Test
    void incidentStartOpen() {
        Incident incident = Incident.report("test", "test", Severity.INFO, 4L);
        assertThat(incident.getStatus()).isEqualTo(IncidentStatus.OPEN);
        assertThat(incident.getClosureReason()).isNull();
    }

    @Test
    void incidentStartUnassigned() {
        Incident incident = Incident.report("test", "test", Severity.INFO, 5L);
        assertThat(incident.getAssigneeId()).isNull();
    }

    @Test
    void reportedIncidentInitWithGivenValues() {
        Incident incident = Incident.report("test", "test", Severity.INFO, 6L);
        assertThat(incident.getTitle()).isEqualTo("test");
        assertThat(incident.getDescription()).isEqualTo("test");
        assertThat(incident.getSeverity()).isEqualTo(Severity.INFO);
        assertThat(incident.getReporterId()).isEqualTo(6L);
    }
}
