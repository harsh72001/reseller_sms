package com.hti.util;

import com.hti.entity.PaymentTransaction;
import com.hti.entity.ResellerUser;
import com.hti.entity.SubscriptionPlan;
import com.hti.entity.UserNetworkConfig;
import com.hti.entity.UserSubscription;
import com.hti.response.NetworkConfigResponse;
import com.hti.response.PaymentResponse;
import com.hti.response.PlanLimitsResponse;
import com.hti.response.PlanResponse;
import com.hti.response.SubscriptionResponse;
import com.hti.response.UserResponse;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class OnboardingMapper {

    private final PricingHelper pricing;

    @Value("${domain:example.com}")
    private String platformDomain;

    public String defaultDomain(String username) {
        return username + "." + platformDomain;
    }

    public UserResponse toUserResponse(ResellerUser user) {
        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .mobile(user.getMobile())
                .email(user.getEmail())
                .status(user.getStatus())
                .defaultDomain(defaultDomain(user.getUsername()))
                .createdAt(user.getCreatedAt())
                .build();
    }

    public PlanResponse toPlanResponse(SubscriptionPlan plan) {
        BigDecimal discount = pricing.activeDiscountPercent(plan);
        return PlanResponse.builder()
                .id(plan.getId())
                .code(plan.getCode())
                .name(plan.getName())
                .description(plan.getDescription())
                .currency(plan.getCurrency())
                .monthlyPrice(plan.getMonthlyPrice())
                .yearlyPrice(plan.getYearlyPrice())
                .activeDiscountPercent(discount)
                .discountLabel(discount.signum() > 0 ? plan.getDiscountLabel() : null)
                .discountValidTill(discount.signum() > 0 ? plan.getDiscountValidTill() : null)
                .effectiveMonthlyPrice(pricing.applyDiscount(plan.getMonthlyPrice(), discount))
                .effectiveYearlyPrice(pricing.applyDiscount(plan.getYearlyPrice(), discount))
                .selfServe(plan.isSelfServe())
                .status(plan.getStatus())
                .limits(PlanLimitsResponse.builder()
                        .tpsLimit(plan.getTpsLimit())
                        .monthlyAllowanceM(plan.getMonthlyAllowanceM())
                        .includedIps(plan.getIncludedIps())
                        .extraIpFee(plan.getExtraIpFee())
                        .overageRatePerM(plan.getOverageRatePerM())
                        .maxAdminRoles(plan.getMaxAdminRoles())
                        .maxSubAccounts(plan.getMaxSubAccounts())
                        .build())
                .build();
    }

    public SubscriptionResponse toSubscriptionResponse(UserSubscription sub) {
        return SubscriptionResponse.builder()
                .id(sub.getId())
                .userId(sub.getUserId())
                .planId(sub.getPlanId())
                .planCode(sub.getPlanCode())
                .planName(sub.getPlanName())
                .billingCycle(sub.getBillingCycle())
                .status(sub.getStatus())
                .currency(sub.getCurrency())
                .listPrice(sub.getListPrice())
                .discountPercent(sub.getDiscountPercent())
                .amountPayable(sub.getAmountPayable())
                .limits(PlanLimitsResponse.builder()
                        .tpsLimit(sub.getTpsLimit())
                        .monthlyAllowanceM(sub.getMonthlyAllowanceM())
                        .includedIps(sub.getIncludedIps())
                        .extraIpFee(sub.getExtraIpFee())
                        .overageRatePerM(sub.getOverageRatePerM())
                        .maxAdminRoles(sub.getMaxAdminRoles())
                        .maxSubAccounts(sub.getMaxSubAccounts())
                        .build())
                .startDate(sub.getStartDate())
                .endDate(sub.getEndDate())
                .build();
    }

    public NetworkConfigResponse toNetworkResponse(UserNetworkConfig net, int includedIps) {
        return NetworkConfigResponse.builder()
                .userId(net.getUserId())
                .domainType(net.getDomainType())
                .domainName(net.getDomainName())
                .ipCountryCode(net.getIpCountryCode())
                .ipCount(net.getIpCount())
                .includedIps(includedIps)
                .extraIps(Math.max(0, net.getIpCount() - includedIps))
                .build();
    }

    public PaymentResponse toPaymentResponse(PaymentTransaction txn) {
        return PaymentResponse.builder()
                .transactionRef(txn.getTransactionRef())
                .userId(txn.getUserId())
                .planId(txn.getPlanId())
                .transactionType(txn.getTransactionType())
                .billingCycle(txn.getBillingCycle())
                .planAmount(txn.getPlanAmount())
                .extraIpAmount(txn.getExtraIpAmount())
                .amount(txn.getAmount())
                .currency(txn.getCurrency())
                .status(txn.getStatus())
                .gatewayReference(txn.getGatewayReference())
                .failureReason(txn.getFailureReason())
                .createdAt(txn.getCreatedAt())
                .paidAt(txn.getPaidAt())
                .build();
    }
}
