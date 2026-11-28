package com.hti.controller;

import com.hti.request.PlanRequest;
import com.hti.response.PlanResponse;
import com.hti.service.PlanService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Plan management. Protect /api/v1/admin/** with your admin role in the security config. */
@RestController
@RequestMapping("/api/v1/admin/plans")
@RequiredArgsConstructor
@Tag(name = "Plans (Admin)", description = "Create and manage subscription plans, prices, discounts and limits")
public class AdminPlanController {

    private final PlanService planService;

    @PostMapping
    @Operation(summary = "Create a plan",
            description = "Defines monthly price, yearly price, discount and limits of a plan.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Plan created"),
            @ApiResponse(responseCode = "400", description = "Invalid input or plan code already exists")
    })
    public ResponseEntity<PlanResponse> createPlan(@Valid @RequestBody PlanRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(planService.createPlan(request));
    }

    @PutMapping("/{planId}")
    @Operation(summary = "Update a plan",
            description = "Changes price / discount / limits. Existing subscribers keep their old price and limits "
                    + "until they renew or change plan.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Plan updated"),
            @ApiResponse(responseCode = "400", description = "Invalid input or plan code already exists"),
            @ApiResponse(responseCode = "404", description = "Plan not found")
    })
    public ResponseEntity<PlanResponse> updatePlan(
            @Parameter(description = "Plan id", example = "2") @PathVariable Long planId,
            @Valid @RequestBody PlanRequest request) {
        return ResponseEntity.ok(planService.updatePlan(planId, request));
    }

    @DeleteMapping("/{planId}")
    @Operation(summary = "Retire a plan",
            description = "The plan is hidden from new sign-ups (status RETIRED). Existing subscribers are not affected.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Plan retired"),
            @ApiResponse(responseCode = "404", description = "Plan not found")
    })
    public ResponseEntity<Void> retirePlan(
            @Parameter(description = "Plan id", example = "2") @PathVariable Long planId) {
        planService.retirePlan(planId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    @Operation(summary = "List all plans", description = "Includes RETIRED and Contact Sales plans.")
    @ApiResponse(responseCode = "200", description = "Plans returned")
    public ResponseEntity<List<PlanResponse>> listAllPlans() {
        return ResponseEntity.ok(planService.listAllPlans());
    }

    @GetMapping("/{planId}")
    @Operation(summary = "Get one plan (any status)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Plan returned"),
            @ApiResponse(responseCode = "404", description = "Plan not found")
    })
    public ResponseEntity<PlanResponse> getPlan(
            @Parameter(description = "Plan id", example = "2") @PathVariable Long planId) {
        return ResponseEntity.ok(planService.getPlan(planId));
    }
}
