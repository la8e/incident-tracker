package com.itrack.incidenttracker.incident;

import com.itrack.incidenttracker.common.error.ErrorCode;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.time.Instant;

import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(IncidentController.class)
class IncidentControllerTest {

    private static final String BODY = """
            {"title": "title", "description": "desc", "severity": "LOW"}
            """;

    @Autowired MockMvc mockMvc;
    @MockitoBean IncidentService service;

    private IncidentResponse createdIncident(long id) {
        Instant timestamp = Instant.parse("2026-02-02T12:00:00Z");
        return new IncidentResponse(id, "title", "desc", Severity.LOW, IncidentStatus.OPEN,
                null, 1L, null, timestamp, timestamp);
    }

    private ResultActions postIncident(String body) throws Exception {
        return mockMvc.perform(post("/api/v1/incidents")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }

    @Test
    void validRequestCreatesAnIncident() throws Exception {
        when(service.create(anyLong(), any(CreateIncidentRequest.class))).thenReturn(createdIncident(8L));

        postIncident(BODY)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(8))
                .andExpect(jsonPath("$.status").value("OPEN"));
    }

    @Test
    void createdIncidentIsLocatedByItsId() throws Exception {
        when(service.create(anyLong(), any(CreateIncidentRequest.class))).thenReturn(createdIncident(8L));

        postIncident(BODY)
                .andExpect(header().string(HttpHeaders.LOCATION, endsWith("/api/v1/incidents/8")));
    }

    @Test
    void serviceReceivesRequestWithStubUser() throws Exception {
        when(service.create(anyLong(), any(CreateIncidentRequest.class))).thenReturn(createdIncident(8L));

        postIncident(BODY);

        verify(service).create(1L, new CreateIncidentRequest("title", "desc", Severity.LOW));
    }

    @Test
    void blankTitleIsRejected() throws Exception {
        when(service.create(anyLong(), any(CreateIncidentRequest.class))).thenReturn(createdIncident(8L));

        postIncident("""
                {"title": "", "description": "desc", "severity": "LOW"}
                """)
                .andExpect(status().is(ErrorCode.VALIDATION_FAILED.getHttpStatus().value()))
                .andExpect(jsonPath("$.code").value(ErrorCode.VALIDATION_FAILED.name()))
                .andExpect(jsonPath("$.errors[?(@.field == 'title')]").exists());

        verifyNoInteractions(service);
    }

    @Test
    void unknownSeverityIsMalformed() throws Exception {
        when(service.create(anyLong(), any(CreateIncidentRequest.class))).thenReturn(createdIncident(8L));

        postIncident("""
                {"title": "title", "description": "desc", "severity": "URGENT"}
                """)
                .andExpect(status().is(ErrorCode.MALFORMED_REQUEST.getHttpStatus().value()))
                .andExpect(jsonPath("$.code").value(ErrorCode.MALFORMED_REQUEST.name()));
        verifyNoInteractions(service);
    }
}
