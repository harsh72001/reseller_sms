package com.hti.request;

import com.hti.enums.TransactionStatus;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Payment result sent by the payment gateway / internal billing system")
public class PaymentConfirmRequest {

    @Schema(description = "SUCCESS or FAILED", example = "SUCCESS")
    @NotNull(message = "Payment status is required")
    private TransactionStatus status;

    @Schema(description = "Reference id from the payment gateway", example = "pay_Nf83kd92")
    @Size(max = 100, message = "Gateway reference is too long")
    private String gatewayReference;

    @Schema(description = "Reason when the payment failed")
    @Size(max = 255, message = "Failure reason is too long")
    private String failureReason;
}
