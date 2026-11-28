package com.hti.response;

import com.hti.enums.SignupStep;
import com.hti.enums.UserStatus;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Sign-up progress. Frontend redirects the user to nextStep")
public class SignupStatusResponse {
    private Long userId;
    private UserStatus userStatus;
    private boolean profileDone;
    private boolean subscriptionDone;
    private boolean networkDone;
    private boolean paymentDone;
    private SignupStep nextStep;
    @Schema(description = "Short, user friendly hint for the next step")
    private String message;
}
