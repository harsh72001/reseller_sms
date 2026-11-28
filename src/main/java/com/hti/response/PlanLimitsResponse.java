package com.hti.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Limits of a plan")
public class PlanLimitsResponse {
    @Schema(description = "Max segments per second")
    private Integer tpsLimit;
    @Schema(description = "Included segments per month in millions")
    private Integer monthlyAllowanceM;
    private Integer includedIps;
    @Schema(description = "Charge per extra IP per month")
    private BigDecimal extraIpFee;
    @Schema(description = "Charge per extra 1M segments above the allowance")
    private BigDecimal overageRatePerM;
    @Schema(description = "null = not defined")
    private Integer maxAdminRoles;
    @Schema(description = "null = not defined")
    private Integer maxSubAccounts;
}
