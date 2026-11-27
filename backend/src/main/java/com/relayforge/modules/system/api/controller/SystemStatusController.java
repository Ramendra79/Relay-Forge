package com.relayforge.modules.system.api.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.relayforge.modules.system.api.dto.SystemStatusResponse;
import com.relayforge.modules.system.application.service.SystemStatusService;
import com.relayforge.shared.response.ApiResponse;
import com.relayforge.shared.web.ApiPaths;

@RestController
@RequestMapping(ApiPaths.V1 + "/system")
@Tag(name = "System", description = "Service reachability")
public class SystemStatusController {

    private final SystemStatusService systemStatusService;

    public SystemStatusController(SystemStatusService systemStatusService) {
        this.systemStatusService = systemStatusService;
    }

    @GetMapping("/status")
    @SecurityRequirements
    @Operation(summary = "Backend status", description = "Public endpoint used by clients to verify connectivity.")
    public ApiResponse<SystemStatusResponse> status() {
        return ApiResponse.of(systemStatusService.currentStatus());
    }
}
