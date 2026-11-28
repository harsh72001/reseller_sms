package com.hti.service;

import com.hti.request.PaymentConfirmRequest;
import com.hti.request.RenewRequest;
import com.hti.request.SelectPlanRequest;
import com.hti.response.PaymentResponse;

import java.util.List;

public interface PaymentService {

    /** Final sign-up step: creates the PENDING payment for the draft user. */
    PaymentResponse submitSignup(Long userId);

    PaymentResponse renew(Long userId, RenewRequest request);

    /** Creates a pending UPGRADE or DOWNGRADE payment, depending on the target plan price. */
    PaymentResponse changePlan(Long userId, SelectPlanRequest request);

    /** Called by the payment gateway / billing system with the payment result. */
    PaymentResponse confirmPayment(String transactionRef, PaymentConfirmRequest request);

    PaymentResponse getTransaction(String transactionRef);

    List<PaymentResponse> getHistory(Long userId);
}
