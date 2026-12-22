package com.itrack.incidenttracker;

import com.itrack.incidenttracker.common.error.ErrorCode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ErrorCodeCatalogTest {
    @ParameterizedTest
    @CsvSource(delimiter = '|', textBlock = """
            VALIDATION_FAILED         | 400 | Validation failed
            MALFORMED_REQUEST         | 400 | Malformed request body
            AUTHENTICATION_REQUIRED   | 401 | Authentication required
            INVALID_CREDENTIALS       | 401 | Invalid email or password
            ACCESS_DENIED             | 403 | Access denied
            INCIDENT_NOT_FOUND        | 404 | Incident not found
            USER_NOT_FOUND            | 404 | User not found
            ENDPOINT_NOT_FOUND        | 404 | Endpoint not found
            METHOD_NOT_ALLOWED        | 405 | Action not supported
            INVALID_TRANSITION        | 409 | Transition from X to Y is not allowed
            EMAIL_ALREADY_EXISTS      | 409 | A user with this email already exists
            INCIDENT_NOT_EDITABLE     | 409 | Only OPEN incidents can be edited
            INCIDENT_CLOSED           | 409 | Closed incidents cannot be modified
            INCIDENT_ALREADY_ASSIGNED | 409 | Incident is already assigned
            ASSIGNEE_NOT_ELIGIBLE     | 409 | Assignee is not an active analyst
            USER_ALREADY_INACTIVE     | 409 | User is already inactive
            SELF_DEACTIVATION         | 409 | You cannot deactivate your own account
            LAST_ADMIN                | 409 | Cannot remove the last active admin
            COMMENTS_NOT_ALLOWED      | 409 | Comments are not allowed until the incident is IN_PROGRESS
            UNSUPPORTED_MEDIA_TYPE    | 415 | Unsupported content format
            INTERNAL_ERROR            | 500 | Unexpected error occurred
            """)
    void matchesCatalogEntries(ErrorCode code, int status, String detail) {
        assertEquals(status, code.getHttpStatus().value());
        assertEquals(detail, code.getDetail());
    }

    @Test
    void correctEntryCount() {
        assertEquals(21, ErrorCode.values().length);
    }
}
