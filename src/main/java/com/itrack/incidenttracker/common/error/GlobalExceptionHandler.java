package com.itrack.incidenttracker.common.error;

import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.net.URI;
import java.time.Instant;

@RestControllerAdvice
class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(ApiException.class)
    ResponseEntity<Object> handleApiException(ApiException ex, WebRequest req) {
        return responseFor(ex.getErrorCode(), ex.getMessage(), req);
    }

    private ResponseEntity<Object> responseFor(ErrorCode code, String detail, WebRequest req) {
        return ResponseEntity.status(code.getHttpStatus()).body(problemFor(code, detail, req));
    }

    private ProblemDetail problemFor(ErrorCode code, String detail, WebRequest req) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(code.getHttpStatus(), detail);
        problem.setProperty("type", "about:blank");
        problem.setProperty("code", code.name());
        problem.setProperty("timestamp", Instant.now());
        problem.setInstance(URI.create(((ServletWebRequest) req).getRequest().getRequestURI()));
        return problem;
    }
}
