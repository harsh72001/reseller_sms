package com.hti.request;

import com.hti.enums.BillingCycle;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Plan and billing cycle chosen by the user (also used for upgrade / downgrade)")
public class SelectPlanRequest {

    @Schema(description = "Id of the plan from GET /api/v1/plans", example = "2")
    @NotNull(message = "Please select a plan")
    private Long planId;

    @Schema(description = "MONTHLY or ANNUAL", example = "ANNUAL")
    @NotNull(message = "Please select a billing cycle")
    private BillingCycle billingCycle;
}
