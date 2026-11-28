package com.hti.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.hti.enums.PlanStatus;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Subscription plan with prices, discount and limits")
public class PlanResponse {
    private Long id;
    private String code;
    private String name;
    private String description;
    private String currency;
    private BigDecimal monthlyPrice;
    private BigDecimal yearlyPrice;
    @Schema(description = "Discount percent currently in effect (0 if none / expired)")
    private BigDecimal activeDiscountPercent;
    private String discountLabel;
    private LocalDate discountValidTill;
    @Schema(description = "Monthly price after the active discount")
    private BigDecimal effectiveMonthlyPrice;
    @Schema(description = "Yearly price after the active discount")
    private BigDecimal effectiveYearlyPrice;
    private boolean selfServe;
    private PlanStatus status;
    private PlanLimitsResponse limits;
}
