package com.itrack.incidenttracker.incident;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

class CreateIncidentRequestTest {

    private static final ValidatorFactory FACTORY = Validation.buildDefaultValidatorFactory();
    private static final Validator validator = FACTORY.getValidator();

    private Set<String> violated(String title, String description, Severity severity) {
        return validator.validate(new CreateIncidentRequest(title, description, severity)).stream()
                .map(v -> v.getPropertyPath().toString())
                .collect(Collectors.toSet());
    }

    @Test
    void validRequestHasNoViolations() {
        assertThat(violated("title", "desc", Severity.INFO)).isEmpty();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "  ")
    void blankTitleIsRejected(String title) {
        assertThat(violated(title, "desc", Severity.INFO)).containsExactly("title");
    }

    @Test
    void titleOverTheLimitIsRejected() {
        assertThat(violated("x".repeat(201), "desc", Severity.INFO)).containsExactly("title");
    }

    @Test
    void titleAtTheLimitIsAccepted() {
        assertThat(violated("x".repeat(200), "desc", Severity.INFO)).isEmpty();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "  ")
    void blankDescriptionIsRejected(String description) {
        assertThat(violated("title", description, Severity.INFO)).containsExactly("description");
    }

    @Test
    void descriptionOverTheLimitIsRejected() {
        assertThat(violated("title", "x".repeat(5001), Severity.INFO)).containsExactly("description");
    }

    @Test
    void descriptionAtTheLimitIsAccepted() {
        assertThat(violated("title", "x".repeat(5000), Severity.INFO)).isEmpty();
    }

    @Test
    void nullSeverityIsRejected() {
        assertThat(violated("title", "desc", null)).containsExactly("severity");
    }

    @AfterAll
    static void close() {
        FACTORY.close();
    }
}
