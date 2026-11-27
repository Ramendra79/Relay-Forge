package com.relayforge.modules.system.application.service;

import java.time.Clock;
import java.time.Instant;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.info.BuildProperties;
import org.springframework.stereotype.Service;

import com.relayforge.modules.system.api.dto.SystemStatusResponse;

/**
 * Reports that the API process is up and serving requests. Dependency health (PostgreSQL, Redis)
 * is exposed separately via {@code /actuator/health/readiness}.
 */
@Service
public class SystemStatusService {

    private final Clock clock;
    private final String serviceName;
    private final String version;

    public SystemStatusService(
            Clock clock,
            @Value("${spring.application.name}") String serviceName,
            ObjectProvider<BuildProperties> buildProperties) {
        this.clock = clock;
        this.serviceName = serviceName;
        BuildProperties build = buildProperties.getIfAvailable();
        this.version = build != null ? build.getVersion() : "development";
    }

    public SystemStatusResponse currentStatus() {
        return new SystemStatusResponse(serviceName, version, "UP", Instant.now(clock));
    }
}
