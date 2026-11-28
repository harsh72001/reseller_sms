package com.hti.controller;

import com.hti.request.SelectPlanRequest;
import com.hti.response.SubscriptionResponse;
import com.hti.service.UserSubscriptionService;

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
@RequestMapping("/api/v1/signup/{userId}/subscription")
@RequiredArgsConstructor
@Tag(name = "Sign Up - Subscription", description = "Plan selection (step 2) and the limits of the selected plan")
public class SubscriptionController {

    private final UserSubscriptionService subscriptionService;

    @PutMapping
    @Operation(summary = "Select plan (step 2)",
            description = "Saves the chosen plan and billing cycle. The response shows the payable amount after "
                    + "discount and the limits (TPS, monthly allowance, IPs, admin roles) of the plan. "
                    + "Calling it again changes the selection.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Plan selected"),
            @ApiResponse(responseCode = "400", description = "Plan not available, needs a sales quote or plan already active"),
            @ApiResponse(responseCode = "404", description = "User or plan not found")
    })
    public ResponseEntity<SubscriptionResponse> selectPlan(
            @Parameter(description = "User id", example = "1") @PathVariable Long userId,
            @Valid @RequestBody SelectPlanRequest request) {
        return ResponseEntity.ok(subscriptionService.selectPlan(userId, request));
    }

    @GetMapping
    @Operation(summary = "Get selected plan and limits",
            description = "Returns the user's subscription with price, validity dates and limits.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Subscription returned"),
            @ApiResponse(responseCode = "404", description = "User not found or no plan selected yet")
    })
    public ResponseEntity<SubscriptionResponse> getSubscription(
            @Parameter(description = "User id", example = "1") @PathVariable Long userId) {
        return ResponseEntity.ok(subscriptionService.getSubscription(userId));
    }
}
