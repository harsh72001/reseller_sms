package com.hti.request;

import com.hti.enums.BillingCycle;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Renew the current plan")
public class RenewRequest {

    @Schema(description = "Optional. If empty the current billing cycle is used", example = "ANNUAL")
    private BillingCycle billingCycle;
}
