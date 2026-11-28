package com.hti.controller;

import com.hti.request.PaymentConfirmRequest;
import com.hti.request.RenewRequest;
import com.hti.request.SelectPlanRequest;
import com.hti.response.PaymentResponse;
import com.hti.service.PaymentService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
@Tag(name = "Payments", description = "Payment history, renewal, plan upgrade / downgrade and payment result")
public class PaymentController {

    private final PaymentService paymentService;

    @GetMapping("/users/{userId}")
    @Operation(summary = "Payment history",
            description = "All payments of the user (new, renewal, upgrade, downgrade), latest first.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "History returned"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    public ResponseEntity<List<PaymentResponse>> getHistory(
            @Parameter(description = "User id", example = "1") @PathVariable Long userId) {
        return ResponseEntity.ok(paymentService.getHistory(userId));
    }

    @PostMapping("/users/{userId}/renew")
    @Operation(summary = "Renew plan",
            description = "Creates a PENDING renewal payment at the plan's current price. "
                    + "After payment success the validity is extended by one billing cycle.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Renewal payment created"),
            @ApiResponse(responseCode = "400", description = "Sign-up not complete, plan unavailable or payment already in progress"),
            @ApiResponse(responseCode = "401", description = "Account suspended"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    public ResponseEntity<PaymentResponse> renew(
            @Parameter(description = "User id", example = "1") @PathVariable Long userId,
            @RequestBody(required = false) RenewRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(paymentService.renew(userId, request));
    }

    @PostMapping("/users/{userId}/change-plan")
    @Operation(summary = "Upgrade or downgrade plan",
            description = "Creates a PENDING payment for the new plan. The type (UPGRADE / DOWNGRADE) is decided "
                    + "from the price of the new plan. After payment success the new plan and limits start immediately.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Payment created"),
            @ApiResponse(responseCode = "400", description = "Same plan, plan unavailable or payment already in progress"),
            @ApiResponse(responseCode = "401", description = "Account suspended"),
            @ApiResponse(responseCode = "404", description = "User or plan not found")
    })
    public ResponseEntity<PaymentResponse> changePlan(
            @Parameter(description = "User id", example = "1") @PathVariable Long userId,
            @Valid @RequestBody SelectPlanRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(paymentService.changePlan(userId, request));
    }

    @GetMapping("/{transactionRef}")
    @Operation(summary = "Get one transaction")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Transaction returned"),
            @ApiResponse(responseCode = "404", description = "Transaction not found")
    })
    public ResponseEntity<PaymentResponse> getTransaction(
            @Parameter(description = "Transaction reference", example = "TXN-4F8A21C9B7D03E55")
            @PathVariable String transactionRef) {
        return ResponseEntity.ok(paymentService.getTransaction(transactionRef));
    }

    @PostMapping("/{transactionRef}/confirm")
    @Operation(summary = "Payment result (gateway callback)",
            description = "Called by the payment gateway or billing system. SUCCESS activates the account (new signup), "
                    + "extends validity (renewal) or switches the plan (upgrade / downgrade). "
                    + "Secure this endpoint with gateway signature verification or an internal role.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Payment result saved"),
            @ApiResponse(responseCode = "400", description = "Invalid status or transaction already processed"),
            @ApiResponse(responseCode = "404", description = "Transaction not found")
    })
    public ResponseEntity<PaymentResponse> confirmPayment(
            @Parameter(description = "Transaction reference", example = "TXN-4F8A21C9B7D03E55")
            @PathVariable String transactionRef,
            @Valid @RequestBody PaymentConfirmRequest request) {
        return ResponseEntity.ok(paymentService.confirmPayment(transactionRef, request));
    }
}
