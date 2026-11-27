package com.relayforge;

import static org.hamcrest.Matchers.startsWith;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Map;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.relayforge.config.RelayForgeProperties;
import com.relayforge.shared.web.CorrelationIdFilter;
import com.relayforge.support.IntegrationTest;

@IntegrationTest
@Import(SecurityAccessIT.SecuredTestController.class)
class SecurityAccessIT {

    private static final String ADMIN_PATH = "/api/v1/test-only/admin";
    private static final String AUTHENTICATED_PATH = "/api/v1/test-only/me";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RelayForgeProperties properties;

    @Test
    void systemStatusIsPublic() throws Exception {
        mockMvc.perform(get("/api/v1/system/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.service").value("relayforge-backend"))
                .andExpect(jsonPath("$.data.status").value("UP"))
                .andExpect(header().exists(CorrelationIdFilter.HEADER_NAME));
    }

    @Test
    void protectedEndpointWithoutTokenReturnsProblemDetails401() throws Exception {
        mockMvc.perform(get(AUTHENTICATED_PATH))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string(HttpHeaders.WWW_AUTHENTICATE, startsWith("Bearer")))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("urn:relayforge:problem:unauthorized"))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.correlationId").isNotEmpty());
    }

    @Test
    void unknownApiPathIsDeniedBeforeRouting() throws Exception {
        mockMvc.perform(get("/api/v1/does-not-exist"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void malformedTokenIsRejected() throws Exception {
        mockMvc.perform(get(AUTHENTICATED_PATH).header(HttpHeaders.AUTHORIZATION, "Bearer not-a-jwt"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.type").value("urn:relayforge:problem:unauthorized"));
    }

    @Test
    void validSignedTokenIsAccepted() throws Exception {
        String token = signedToken(properties.security().jwt().issuer(), Instant.now().plusSeconds(300), List.of("ADMIN"));

        mockMvc.perform(get(ADMIN_PATH).header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.subject").value("user-123"));
    }

    @Test
    void expiredTokenIsRejected() throws Exception {
        String token = signedToken(properties.security().jwt().issuer(), Instant.now().minusSeconds(600), List.of("ADMIN"));

        mockMvc.perform(get(ADMIN_PATH).header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void tokenFromForeignIssuerIsRejected() throws Exception {
        String token = signedToken("someone-else", Instant.now().plusSeconds(300), List.of("ADMIN"));

        mockMvc.perform(get(ADMIN_PATH).header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void authenticatedUserWithoutRoleIsForbidden() throws Exception {
        mockMvc.perform(get(ADMIN_PATH).with(jwt().authorities(new SimpleGrantedAuthority("ROLE_USER"))))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("urn:relayforge:problem:forbidden"));
    }

    @Test
    void authenticatedUserReachesProtectedEndpoint() throws Exception {
        mockMvc.perform(get(AUTHENTICATED_PATH).with(jwt()))
                .andExpect(status().isOk());
    }

    @Test
    void apiDocsAreNotPublicOutsideDev() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void corsPreflightAllowsConfiguredOrigin() throws Exception {
        mockMvc.perform(options("/api/v1/system/status")
                        .header(HttpHeaders.ORIGIN, "http://localhost:3000")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:3000"));
    }

    @Test
    void corsPreflightRejectsUnknownOrigin() throws Exception {
        mockMvc.perform(options("/api/v1/system/status")
                        .header(HttpHeaders.ORIGIN, "https://evil.example")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET"))
                .andExpect(status().isForbidden());
    }

    @Test
    void securityHeadersArePresent() throws Exception {
        mockMvc.perform(get("/api/v1/system/status"))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                .andExpect(header().string("X-Frame-Options", "DENY"));
    }

    private String signedToken(String issuer, Instant expiresAt, List<String> roles) throws JOSEException {
        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .subject("user-123")
                .issuer(issuer)
                .issueTime(Date.from(expiresAt.minusSeconds(600)))
                .expirationTime(Date.from(expiresAt))
                .claim("roles", roles)
                .build();
        SignedJWT jwt = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), claims);
        jwt.sign(new MACSigner(properties.security().jwt().secret().getBytes(StandardCharsets.UTF_8)));
        return jwt.serialize();
    }

    /** Test-only endpoints exercising authentication and role checks. */
    @RestController
    public static class SecuredTestController {

        @GetMapping(AUTHENTICATED_PATH)
        public Map<String, String> me() {
            return Map.of("result", "ok");
        }

        @GetMapping(ADMIN_PATH)
        @PreAuthorize("hasRole('ADMIN')")
        public Map<String, String> admin(Authentication authentication) {
            return Map.of("subject", authentication.getName());
        }
    }
}
