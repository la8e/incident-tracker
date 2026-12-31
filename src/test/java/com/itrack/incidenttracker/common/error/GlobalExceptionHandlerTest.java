package com.itrack.incidenttracker.common.error;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.web.bind.annotation.*;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = GlobalExceptionHandlerTest.ErrorTestController.class)
@Import(GlobalExceptionHandlerTest.ErrorTestController.class)
class GlobalExceptionHandlerTest {

    @Autowired MockMvc mockMvc;

    @RestController
    static class ErrorTestController {

        @GetMapping("/test/api-error/{code}")
        void apiError(@PathVariable ErrorCode code) {
            throw new ApiException(code);
        }

        @GetMapping("/test/api-error-detail")
        void apiErrorDetail() {
            throw new ApiException(ErrorCode.INVALID_TRANSITION, "Transition from OPEN to RESOLVED is not allowed");
        }

        @GetMapping("/test/leak")
        void leak() {
            throw new IllegalStateException("leaked secrets");
        }

        @GetMapping("/test/get-only")
        void getOnly() {}

        record Payload(@NotBlank @Size(min = 3) String title) {}
        @PostMapping("/test/validate")
        void validate(@Valid @RequestBody Payload payload) {}
    }

    private void assertProblem(ResultActions res, ErrorCode code, String path) throws Exception {
        assertProblem(res, code, code.getDetail(), path);
    }

    private void assertProblem(ResultActions res, ErrorCode code, String detail, String path) throws Exception {
        res.andExpect(status().is(code.getHttpStatus().value()))
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
                .andExpect(jsonPath("$.type").value("about:blank"))
                .andExpect(jsonPath("$.title").value(code.getHttpStatus().getReasonPhrase()))
                .andExpect(jsonPath("$.status").value(code.getHttpStatus().value()))
                .andExpect(jsonPath("$.detail").value(detail))
                .andExpect(jsonPath("$.instance").value(path))
                .andExpect(jsonPath("$.code").value(code.name()))
                .andExpect(jsonPath("$.timestamp").value(matchesPattern("\\d{4}-\\d{2}-\\d{2}T.*Z")));
    }

    @ParameterizedTest
    @EnumSource(ErrorCode.class)
    void apiExceptionsUseTheCatalogFormat(ErrorCode code) throws Exception {
        String path = "/test/api-error/" + code.name();
        assertProblem(mockMvc.perform(get(path)), code, path);
    }

    @Test
    void validationFailureListsInvalidFields() throws Exception {
        String path = "/test/validate";
        var res = mockMvc.perform(post(path)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\": \"\"}"));
        assertProblem(res, ErrorCode.VALIDATION_FAILED, path);
        res.andExpect(jsonPath("$.errors[?(@.field == 'title')]", hasSize(2)));
    }

    @Test
    void invalidTransition() throws Exception {
        String path = "/test/api-error-detail";
        assertProblem(mockMvc.perform(get(path)),
                ErrorCode.INVALID_TRANSITION,
                "Transition from OPEN to RESOLVED is not allowed",
                path);
    }

    @Test
    void malformedJsonRequestIsRejected() throws Exception {
        String path = "/test/validate";
        assertProblem(mockMvc.perform(post(path)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":}")),
                ErrorCode.MALFORMED_REQUEST,
                path);
    }

    @Test
    void unsupportedMediaTypeIsRejected() throws Exception {
        String path = "/test/validate";
        assertProblem(mockMvc.perform(post(path)
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("{\"title\": \"test\"}")),
                ErrorCode.UNSUPPORTED_MEDIA_TYPE,
                path);
    }

    @Test
    void unsupportedHttpMethodIsRejected() throws Exception {
        String path = "/test/get-only";
        assertProblem(mockMvc.perform(post(path)), ErrorCode.METHOD_NOT_ALLOWED, path);
    }

    @Test
    void unknownPathIsRejected() throws Exception {
        String path = "/test/secrets";
        assertProblem(mockMvc.perform(get(path)), ErrorCode.ENDPOINT_NOT_FOUND, path);
    }

    @Test
    void unexpectedExceptionDoesNotLeakInternals() throws Exception {
        String path = "/test/leak";
        var res = mockMvc.perform(get(path));
        assertProblem(res, ErrorCode.INTERNAL_ERROR, path);
        res.andExpect(content().string(not(anyOf(
                containsString("leaked secrets"),
                containsString("IllegalStateException"),
                containsString("at com.")))));
    }
}
