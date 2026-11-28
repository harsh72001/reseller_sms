package com.hti.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.hti.enums.BillingCycle;
import com.hti.enums.SubscriptionStatus;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Plan selected / bought by the user, with limits")
public class SubscriptionResponse {
    private Long id;
    private Long userId;
    private Long planId;
    private String planCode;
    private String planName;
    private BillingCycle billingCycle;
    private SubscriptionStatus status;
    private String currency;
    @Schema(description = "Price before discount")
    private BigDecimal listPrice;
    private BigDecimal discountPercent;
    @Schema(description = "Price after discount")
    private BigDecimal amountPayable;
    private PlanLimitsResponse limits;
    private LocalDate startDate;
    private LocalDate endDate;
}
