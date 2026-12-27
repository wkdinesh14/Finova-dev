package com.finova.common.api;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api/v1/system")
public class SystemController {

    private final Environment environment;
    private final String version;

    public SystemController(Environment environment, @Value("${finova.version:0.1.0-SNAPSHOT}") String version) {
        this.environment = environment;
        this.version = version;
    }

    @GetMapping("/info")
    public SystemInfoResponse info() {
        return new SystemInfoResponse(
            "Finova Accounting API",
            version,
            System.getProperty("java.version"),
            Arrays.asList(environment.getActiveProfiles()),
            "UP",
            Instant.now()
        );
    }

    public record SystemInfoResponse(
        String service,
        String version,
        String javaVersion,
        List<String> profiles,
        String status,
        Instant timestamp
    ) {
    }
}