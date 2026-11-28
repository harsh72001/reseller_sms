package com.hti.controller;

import com.hti.request.NetworkConfigRequest;
import com.hti.response.NetworkConfigResponse;
import com.hti.service.NetworkConfigService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/signup/{userId}/network")
@RequiredArgsConstructor
@Tag(name = "Sign Up - Domain & IP", description = "Domain and IP country selection (step 3)")
public class NetworkConfigController {

    private final NetworkConfigService networkConfigService;

    @PutMapping
    @Operation(summary = "Select domain and IP (step 3)",
            description = "DEFAULT domain is username.<platform domain> (for example acmesms.example.com). "
                    + "CUSTOM uses the domain entered by the user. ipCountryCode is the country the IPs should belong to. "
                    + "IPs above the plan's included IPs are charged extra. A plan must be selected first.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Domain and IP saved"),
            @ApiResponse(responseCode = "400", description = "Plan not selected, invalid domain / country or domain already used"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    public ResponseEntity<NetworkConfigResponse> saveNetworkConfig(
            @Parameter(description = "User id", example = "1") @PathVariable Long userId,
            @Valid @RequestBody NetworkConfigRequest request) {
        return ResponseEntity.ok(networkConfigService.saveNetworkConfig(userId, request));
    }

    @GetMapping
    @Operation(summary = "Get selected domain and IP")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Selection returned"),
            @ApiResponse(responseCode = "404", description = "User not found or not selected yet")
    })
    public ResponseEntity<NetworkConfigResponse> getNetworkConfig(
            @Parameter(description = "User id", example = "1") @PathVariable Long userId) {
        return ResponseEntity.ok(networkConfigService.getNetworkConfig(userId));
    }
}
