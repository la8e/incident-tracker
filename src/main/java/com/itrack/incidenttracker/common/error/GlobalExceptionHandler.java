package com.itrack.incidenttracker.common.error;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.net.URI;
import java.time.Instant;
import java.util.List;

@RestControllerAdvice
class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ApiException.class)
    ResponseEntity<Object> handleApiException(ApiException ex, WebRequest req) {
        return responseFor(ex.getErrorCode(), ex.getMessage(), req);
    }

    @Override
    protected @Nullable ResponseEntity<Object> handleExceptionInternal(
            @NonNull Exception ex, @Nullable Object body, @NonNull HttpHeaders headers,
            @NonNull HttpStatusCode status, @NonNull WebRequest req) {
        ErrorCode code = codeFor(ex, status.value());
        ProblemDetail problem = problemFor(code, code.getDetail(), req);
        if (ex instanceof MethodArgumentNotValidException invalid) {
            problem.setProperty("errors", fieldViolations(invalid));
        }
        return super.handleExceptionInternal(ex, problem, headers, code.getHttpStatus(), req);
    }

    // TODO: this can bite when it's time to impl security :>
    @ExceptionHandler(Exception.class)
    ResponseEntity<Object> handleUnexpected(Exception ex, WebRequest req) {
        log.error("Unhandled exception on {}", req.getDescription(false), ex);
        ErrorCode code = ErrorCode.INTERNAL_ERROR;
        return responseFor(code, code.getDetail(), req);
    }

    record FieldViolationDto (String field, String message) {}
    private List<FieldViolationDto> fieldViolations(MethodArgumentNotValidException ex) {
        return ex.getBindingResult().getFieldErrors().stream()
                .map(e -> new FieldViolationDto(e.getField(), e.getDefaultMessage()))
                .toList();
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

    private ErrorCode codeFor(Exception ex, int status) {
        if (ex instanceof HttpMessageNotReadableException) {
            return ErrorCode.MALFORMED_REQUEST;
        }
        return switch (status) {
            case 400 -> ErrorCode.VALIDATION_FAILED;
            case 404 -> ErrorCode.ENDPOINT_NOT_FOUND;
            case 405 -> ErrorCode.METHOD_NOT_ALLOWED;
            case 415 -> ErrorCode.UNSUPPORTED_MEDIA_TYPE;
            // TODO: unmapped 4xx will bite here :>
            default -> ErrorCode.INTERNAL_ERROR;
        };
    }
}