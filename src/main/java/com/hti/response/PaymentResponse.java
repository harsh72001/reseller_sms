package com.hti.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.hti.enums.BillingCycle;
import com.hti.enums.TransactionStatus;
import com.hti.enums.TransactionType;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Payment transaction")
public class PaymentResponse {
    private String transactionRef;
    private Long userId;
    private Long planId;
    private TransactionType transactionType;
    private BillingCycle billingCycle;
    private BigDecimal planAmount;
    private BigDecimal extraIpAmount;
    @Schema(description = "Total payable = planAmount + extraIpAmount")
    private BigDecimal amount;
    private String currency;
    private TransactionStatus status;
    private String gatewayReference;
    private String failureReason;
    private LocalDateTime createdAt;
    private LocalDateTime paidAt;
}
