package com.itrack.incidenttracker.incident;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class IncidentService {
    private final IncidentRepository repo;

    public IncidentService(IncidentRepository repo) {
        this.repo = repo;
    }

    @Transactional
    public IncidentResponse create(long reporterId, CreateIncidentRequest request) {
        Incident saved = repo.save(Incident.report(request.title(), request.description(), request.severity(), reporterId));
        return IncidentResponse.from(saved);
    }
}
