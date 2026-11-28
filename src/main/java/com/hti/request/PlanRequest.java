package com.hti.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.hti.enums.PlanStatus;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Create / update a subscription plan (admin)")
public class PlanRequest {

    @Schema(description = "Unique plan code", example = "PRO")
    @NotBlank(message = "Plan code is required")
    @Pattern(regexp = "^[A-Za-z0-9_]{2,30}$", message = "Plan code: 2-30 letters, numbers or underscore")
    private String code;

    @Schema(example = "Pro")
    @NotBlank(message = "Plan name is required")
    @Size(max = 60, message = "Plan name is too long")
    private String name;

    @Size(max = 255, message = "Description is too long")
    private String description;

    @Schema(example = "USD")
    @NotBlank(message = "Currency is required")
    @Pattern(regexp = "^[A-Za-z]{3}$", message = "Currency must be a 3-letter code")
    private String currency;

    @Schema(description = "Price for 1 month", example = "999.00")
    @NotNull(message = "Monthly price is required")
    @DecimalMin(value = "0.01", message = "Monthly price must be greater than 0")
    private BigDecimal monthlyPrice;

    @Schema(description = "Price for 12 months (e.g. 10 x monthly = 2 months free)", example = "9990.00")
    @NotNull(message = "Yearly price is required")
    @DecimalMin(value = "0.01", message = "Yearly price must be greater than 0")
    private BigDecimal yearlyPrice;

    @Schema(description = "Promo discount in percent, default 0", example = "10")
    @DecimalMin(value = "0", message = "Discount cannot be negative")
    @DecimalMax(value = "100", message = "Discount cannot be more than 100")
    private BigDecimal discountPercent;

    @Schema(description = "Last date the discount is valid. Empty = no end date")
    private LocalDate discountValidTill;

    @Schema(example = "Launch offer")
    @Size(max = 60, message = "Discount label is too long")
    private String discountLabel;

    @Schema(description = "Max segments per second", example = "400")
    @NotNull(message = "TPS limit is required")
    @Min(value = 1, message = "TPS limit must be at least 1")
    private Integer tpsLimit;

    @Schema(description = "Included segments per month in millions", example = "40")
    @NotNull(message = "Monthly allowance is required")
    @Min(value = 1, message = "Monthly allowance must be at least 1")
    private Integer monthlyAllowanceM;

    @Schema(example = "1")
    @NotNull(message = "Included IPs is required")
    @Min(value = 0, message = "Included IPs cannot be negative")
    private Integer includedIps;

    @Schema(description = "Charge per extra IP per month", example = "15.00")
    @NotNull(message = "Extra IP fee is required")
    @DecimalMin(value = "0", message = "Extra IP fee cannot be negative")
    private BigDecimal extraIpFee;

    @Schema(description = "Charge per extra 1M segments above the allowance", example = "30.00")
    @NotNull(message = "Overage rate is required")
    @DecimalMin(value = "0", message = "Overage rate cannot be negative")
    private BigDecimal overageRatePerM;

    @Min(value = 0, message = "Admin roles cannot be negative")
    private Integer maxAdminRoles;

    @Min(value = 0, message = "Sub accounts cannot be negative")
    private Integer maxSubAccounts;

    @Schema(description = "false = Contact Sales plan, hidden from online purchase. Default true")
    private Boolean selfServe;

    @Schema(description = "Default ACTIVE")
    private PlanStatus status;
}
