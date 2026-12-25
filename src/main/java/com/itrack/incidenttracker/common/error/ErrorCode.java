package com.itrack.incidenttracker.common.error;

import org.springframework.http.HttpStatus;

public enum ErrorCode {
    VALIDATION_FAILED(HttpStatus.BAD_REQUEST, "Validation failed"),
    MALFORMED_REQUEST(HttpStatus.BAD_REQUEST, "Malformed request body"),
    AUTHENTICATION_REQUIRED(HttpStatus.UNAUTHORIZED, "Authentication required"),
    INVALID_CREDENTIALS(HttpStatus.UNAUTHORIZED, "Invalid email or password"),
    ACCESS_DENIED(HttpStatus.FORBIDDEN, "Access denied"),
    INCIDENT_NOT_FOUND(HttpStatus.NOT_FOUND, "Incident not found"),
    USER_NOT_FOUND(HttpStatus.NOT_FOUND, "User not found"),
    ENDPOINT_NOT_FOUND(HttpStatus.NOT_FOUND, "Endpoint not found"),
    METHOD_NOT_ALLOWED(HttpStatus.METHOD_NOT_ALLOWED, "Action not supported"),
    INVALID_TRANSITION(HttpStatus.CONFLICT, "Transition from X to Y is not allowed"),
    EMAIL_ALREADY_EXISTS(HttpStatus.CONFLICT, "A user with this email already exists"),
    INCIDENT_NOT_EDITABLE(HttpStatus.CONFLICT, "Only OPEN incidents can be edited"),
    INCIDENT_CLOSED(HttpStatus.CONFLICT, "Closed incidents cannot be modified"),
    INCIDENT_ALREADY_ASSIGNED(HttpStatus.CONFLICT, "Incident is already assigned"),
    ASSIGNEE_NOT_ELIGIBLE(HttpStatus.CONFLICT, "Assignee is not an active analyst"),
    USER_ALREADY_INACTIVE(HttpStatus.CONFLICT, "User is already inactive"),
    SELF_DEACTIVATION(HttpStatus.CONFLICT, "You cannot deactivate your own account"),
    LAST_ADMIN(HttpStatus.CONFLICT, "Cannot remove the last active admin"),
    COMMENTS_NOT_ALLOWED(HttpStatus.CONFLICT, "Comments are not allowed until the incident is IN_PROGRESS"),
    UNSUPPORTED_MEDIA_TYPE(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Unsupported content format"),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected error occurred");


    private final HttpStatus httpStatus;
    private final String detail;

    ErrorCode(HttpStatus httpStatus, String detail) {
        this.httpStatus = httpStatus;
        this.detail = detail;
    }

    public HttpStatus getHttpStatus() {
        return httpStatus;
    }

    public String getDetail() {
        return detail;
    }
}
