package com.itrack.incidenttracker.incident;


import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Entity
@Table(name = "incidents")
public class Incident {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String title;
    private String description;

    @Enumerated(EnumType.STRING) private Severity severity;
    @Enumerated(EnumType.STRING) private IncidentStatus status;
    @Enumerated(EnumType.STRING) private ClosureReason closureReason;

    // plain IDs: no users entity yet
    private Long reporterId;
    private Long assigneeId;

    @CreationTimestamp private Instant createdAt;
    @UpdateTimestamp private Instant updatedAt;

    protected Incident() {}

    private Incident(String title, String description, Severity severity, IncidentStatus status, Long reporterId) {
        this.title = title;
        this.description = description;
        this.severity = severity;
        this.status = status;
        this.reporterId = reporterId;
    }

    public static Incident report(String title, String description, Severity severity, long reporterId) {
        return new Incident(title, description, severity, IncidentStatus.OPEN, reporterId);
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public Severity getSeverity() {
        return severity;
    }

    public IncidentStatus getStatus() {
        return status;
    }

    public ClosureReason getClosureReason() {
        return closureReason;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Long getAssigneeId() {
        return assigneeId;
    }

    public Long getReporterId() {
        return reporterId;
    }
}
