package com.relayforge.modules.system.api.dto;

import java.time.Instant;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Public, minimal service status. Deliberately excludes profiles, hosts and dependency details.
 */
@Schema(description = "Backend reachability information used by the frontend connectivity indicator")
public record SystemStatusResponse(
        @Schema(example = "relayforge-backend") String service,
        @Schema(example = "0.1.0-SNAPSHOT") String version,
        @Schema(example = "UP") String status,
        @Schema(description = "Current server time (UTC)") Instant serverTime) {
}
