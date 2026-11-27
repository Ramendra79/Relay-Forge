package com.relayforge.config;

import java.time.Duration;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Application-specific configuration, bound from {@code relayforge.*} and validated at startup.
 * Invalid or missing values stop the application before it accepts traffic.
 */
@Validated
@ConfigurationProperties(prefix = "relayforge")
public record RelayForgeProperties(
        @Valid @NotNull Security security,
        @Valid @NotNull Cors cors) {

    public record Security(@Valid @NotNull Jwt jwt) {
    }

    /**
     * JWT validation settings. Tokens are HMAC-SHA256 signed; issuance arrives with the auth module.
     */
    public record Jwt(
            @NotBlank(message = "JWT_SECRET must be set")
            @Size(min = 32, message = "JWT_SECRET must be at least 32 characters")
            String secret,
            @NotBlank String issuer,
            @NotNull Duration clockSkew) {

        @AssertTrue(message = "JWT_SECRET must be set to a real secret, not a placeholder")
        public boolean isSecretConfigured() {
            return secret == null || !(secret.startsWith("${") || secret.startsWith("change-me"));
        }

        @Override
        public String toString() {
            return "Jwt[secret=******, issuer=" + issuer + ", clockSkew=" + clockSkew + "]";
        }
    }

    /**
     * CORS settings. Only exact origins are accepted; wildcards are rejected.
     */
    public record Cors(
            @NotEmpty(message = "CORS_ALLOWED_ORIGINS must list at least one origin")
            List<@NotBlank @Pattern(
                    regexp = "^https?://[^*\\s/]+$",
                    message = "CORS origins must be exact scheme://host[:port] values without wildcards or paths")
                    String> allowedOrigins,
            @NotNull Duration maxAge) {
    }
}
