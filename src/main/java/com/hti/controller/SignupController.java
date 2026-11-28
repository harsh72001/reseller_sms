package com.hti.controller;

import com.hti.request.SignupProfileRequest;
import com.hti.response.PaymentResponse;
import com.hti.response.SignupStatusResponse;
import com.hti.response.UserResponse;
import com.hti.service.PaymentService;
import com.hti.service.UserService;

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

@RestController
@RequestMapping("/api/v1/signup")
@RequiredArgsConstructor
@Tag(name = "Sign Up", description = "Draft sign-up of a reseller: profile, progress and final submit")
public class SignupController {

    private final UserService userService;
    private final PaymentService paymentService;

    @PostMapping("/draft")
    @Operation(summary = "Start sign-up (step 1)",
            description = "Saves username, mobile and email as a DRAFT user. "
                    + "If the same details already belong to a draft, that draft is returned so the user can continue.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Draft created"),
            @ApiResponse(responseCode = "400", description = "Invalid input or username / email / mobile already used")
    })
    public ResponseEntity<UserResponse> createDraft(@Valid @RequestBody SignupProfileRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.createDraft(request));
    }

    @GetMapping("/{userId}")
    @Operation(summary = "Get user details", description = "Returns the saved details, including the default domain.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User found"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    public ResponseEntity<UserResponse> getUser(
            @Parameter(description = "User id", example = "1") @PathVariable Long userId) {
        return ResponseEntity.ok(userService.getUser(userId));
    }

    @PutMapping("/{userId}")
    @Operation(summary = "Update profile (step 1)",
            description = "Changes username, mobile or email. Allowed only while sign-up is in DRAFT. "
                    + "If the default domain is selected it is updated with the new username.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Profile updated"),
            @ApiResponse(responseCode = "400", description = "Invalid input, value already used or sign-up already complete"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    public ResponseEntity<UserResponse> updateProfile(
            @Parameter(description = "User id", example = "1") @PathVariable Long userId,
            @Valid @RequestBody SignupProfileRequest request) {
        return ResponseEntity.ok(userService.updateProfile(userId, request));
    }

    @DeleteMapping("/{userId}")
    @Operation(summary = "Delete an incomplete sign-up",
            description = "Removes the draft user with its plan, domain / IP and unpaid payments.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Draft deleted"),
            @ApiResponse(responseCode = "400", description = "Sign-up is already complete"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    public ResponseEntity<Void> deleteDraft(
            @Parameter(description = "User id", example = "1") @PathVariable Long userId) {
        userService.deleteDraft(userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{userId}/status")
    @Operation(summary = "Sign-up progress",
            description = "Shows which steps are complete and the nextStep. "
                    + "Frontend uses this to send a user with half-filled sign-up to the unfinished form.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Progress returned"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    public ResponseEntity<SignupStatusResponse> getStatus(
            @Parameter(description = "User id", example = "1") @PathVariable Long userId) {
        return ResponseEntity.ok(userService.getStatus(userId));
    }

    @PostMapping("/{userId}/submit")
    @Operation(summary = "Submit sign-up (final step)",
            description = "Checks that plan and domain / IP are filled, then creates a PENDING payment "
                    + "(plan amount + extra IP charge). The account becomes ACTIVE after the payment is confirmed.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Pending payment created (or existing one returned)"),
            @ApiResponse(responseCode = "400", description = "A previous step is not filled"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    public ResponseEntity<PaymentResponse> submit(
            @Parameter(description = "User id", example = "1") @PathVariable Long userId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(paymentService.submitSignup(userId));
    }
}
