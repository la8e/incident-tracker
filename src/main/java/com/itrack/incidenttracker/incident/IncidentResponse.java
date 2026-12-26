package com.itrack.incidenttracker.incident;

import java.time.Instant;

public record IncidentResponse(
        Long id,
        String title,
        String description,
        Severity severity,
        IncidentStatus status,
        ClosureReason closureReason,
        Long reporterId,
        Long assigneeId,
        Instant createdAt,
        Instant updatedAt) {

    public static IncidentResponse from(Incident incident) {
        return new IncidentResponse(
                incident.getId(),
                incident.getTitle(),
                incident.getDescription(),
                incident.getSeverity(),
                incident.getStatus(),
                incident.getClosureReason(),
                incident.getReporterId(),
                incident.getAssigneeId(),
                incident.getCreatedAt(),
                incident.getUpdatedAt());
    }
}
