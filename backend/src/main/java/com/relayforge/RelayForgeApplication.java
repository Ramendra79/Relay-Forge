package com.relayforge;

import java.time.ZoneOffset;
import java.util.TimeZone;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * RelayForge backend entry point.
 *
 * <p>Runs as a single deployable modular monolith. API, scheduler and worker runtimes
 * share this process for now; see {@code docs/decisions/0005-worker-runtime-separation.md}.
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class RelayForgeApplication {

    public static void main(String[] args) {
        // All timestamps are handled in UTC regardless of host configuration.
        TimeZone.setDefault(TimeZone.getTimeZone(ZoneOffset.UTC));
        SpringApplication.run(RelayForgeApplication.class, args);
    }
}
