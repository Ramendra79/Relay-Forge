package com.relayforge.shared.exception;

import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.relayforge.shared.web.CorrelationIdFilter;

/**
 * Unit test for the Problem Details contract; no Spring context, database or Docker required.
 */
class GlobalExceptionHandlerTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new FailingController())
                .setControllerAdvice(new GlobalExceptionHandler())
                .addFilters(new CorrelationIdFilter())
                .build();
    }

    @Test
    void resourceNotFoundBecomes404Problem() throws Exception {
        UUID id = UUID.randomUUID();

        mockMvc.perform(get("/things/{id}", id).header(CorrelationIdFilter.HEADER_NAME, "test-correlation-id"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("urn:relayforge:problem:resource-not-found"))
                .andExpect(jsonPath("$.title").value("Resource not found"))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Thing '" + id + "' was not found."))
                .andExpect(jsonPath("$.instance").value("/things/" + id))
                .andExpect(jsonPath("$.correlationId").value("test-correlation-id"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void conflictBecomes409Problem() throws Exception {
        mockMvc.perform(post("/conflict"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.type").value("urn:relayforge:problem:conflict"));
    }

    @Test
    void invalidBodyBecomes400WithFieldErrorsAndNoRejectedValues() throws Exception {
        mockMvc.perform(post("/things")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"secret\":\"zQwX\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type").value("urn:relayforge:problem:validation-failed"))
                .andExpect(jsonPath("$.errors.length()").value(2))
                .andExpect(jsonPath("$.errors[0].field").value("name"))
                .andExpect(jsonPath("$.errors[1].field").value("secret"))
                .andExpect(content().string(not(containsString("zQwX"))));
    }

    @Test
    void malformedJsonBecomes400() throws Exception {
        mockMvc.perform(post("/things").contentType(MediaType.APPLICATION_JSON).content("{not json"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.correlationId").exists());
    }

    @Test
    void authenticationFailureBecomes401() throws Exception {
        mockMvc.perform(get("/unauthenticated"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.type").value("urn:relayforge:problem:unauthorized"))
                .andExpect(content().string(not(containsString("token expired"))));
    }

    @Test
    void accessDeniedBecomes403() throws Exception {
        mockMvc.perform(get("/forbidden"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.type").value("urn:relayforge:problem:forbidden"));
    }

    @Test
    void unexpectedExceptionBecomes500WithoutLeakingDetails() throws Exception {
        mockMvc.perform(get("/boom"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.type").value("urn:relayforge:problem:internal-error"))
                .andExpect(content().string(not(containsString("database password"))));
    }

    record CreateThingRequest(@NotBlank String name, @Size(min = 8) String secret) {
    }

    @RestController
    static class FailingController {

        @GetMapping("/things/{id}")
        String find(@PathVariable UUID id) {
            throw new ResourceNotFoundException("Thing", id);
        }

        @PostMapping("/things")
        String create(@Valid @RequestBody CreateThingRequest request) {
            return "created";
        }

        @PostMapping("/conflict")
        String conflict() {
            throw new ConflictException("Thing already exists.");
        }

        @GetMapping("/unauthenticated")
        String unauthenticated() {
            throw new BadCredentialsException("token expired");
        }

        @GetMapping("/forbidden")
        String forbidden() {
            throw new AccessDeniedException("no");
        }

        @GetMapping("/boom")
        String boom() {
            throw new IllegalStateException("database password is hunter2");
        }
    }
}
