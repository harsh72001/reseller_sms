package com.hti.controller;

import com.hti.response.PlanResponse;
import com.hti.service.PlanService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/plans")
@RequiredArgsConstructor
@Tag(name = "Plans", description = "Plans shown on the sign-up page: monthly / yearly price, discount and limits")
public class PlanController {

    private final PlanService planService;

    @GetMapping
    @Operation(summary = "List available plans",
            description = "Returns ACTIVE plans with monthly and yearly price, the discount in effect and all limits.")
    @ApiResponse(responseCode = "200", description = "Plans returned")
    public ResponseEntity<List<PlanResponse>> listPlans() {
        return ResponseEntity.ok(planService.listActivePlans());
    }

    @GetMapping("/{planId}")
    @Operation(summary = "Get one plan")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Plan returned"),
            @ApiResponse(responseCode = "404", description = "Plan not found")
    })
    public ResponseEntity<PlanResponse> getPlan(
            @Parameter(description = "Plan id", example = "2") @PathVariable Long planId) {
        return ResponseEntity.ok(planService.getPlan(planId));
    }
}
