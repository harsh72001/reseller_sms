package com.hti.util;

import com.hti.entity.SubscriptionPlan;
import com.hti.entity.UserSubscription;
import com.hti.enums.BillingCycle;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/** All price / date calculations in one place. */
@Component
public class PricingHelper {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    public BigDecimal listPrice(SubscriptionPlan plan, BillingCycle cycle) {
        return cycle == BillingCycle.ANNUAL ? plan.getYearlyPrice() : plan.getMonthlyPrice();
    }

    /** Discount of the plan if it is still valid today, otherwise 0. */
    public BigDecimal activeDiscountPercent(SubscriptionPlan plan) {
        BigDecimal percent = plan.getDiscountPercent();
        if (percent == null || percent.signum() <= 0) {
            return BigDecimal.ZERO;
        }
        LocalDate till = plan.getDiscountValidTill();
        if (till != null && LocalDate.now().isAfter(till)) {
            return BigDecimal.ZERO;
        }
        return percent;
    }

    public BigDecimal applyDiscount(BigDecimal price, BigDecimal percent) {
        BigDecimal factor = HUNDRED.subtract(percent).divide(HUNDRED, 6, RoundingMode.HALF_UP);
        return price.multiply(factor).setScale(2, RoundingMode.HALF_UP);
    }

    /** Plan price payable for the cycle after the active discount. */
    public BigDecimal payable(SubscriptionPlan plan, BillingCycle cycle) {
        return applyDiscount(listPrice(plan, cycle), activeDiscountPercent(plan));
    }

    /** Extra IPs are charged per month, so an annual cycle pays 12 months of the fee. */
    public BigDecimal extraIpAmount(int ipCount, int includedIps, BigDecimal extraIpFee, BillingCycle cycle) {
        long extraIps = Math.max(0, ipCount - includedIps);
        long months = cycle == BillingCycle.ANNUAL ? 12 : 1;
        return extraIpFee.multiply(BigDecimal.valueOf(extraIps * months)).setScale(2, RoundingMode.HALF_UP);
    }

    public LocalDate addCycle(LocalDate from, BillingCycle cycle) {
        return from.plusMonths(cycle == BillingCycle.ANNUAL ? 12 : 1);
    }

    /** Copies price and limits of the plan into the user's subscription (snapshot). */
    public void applyPlan(UserSubscription sub, SubscriptionPlan plan, BillingCycle cycle) {
        BigDecimal discount = activeDiscountPercent(plan);
        sub.setPlanId(plan.getId());
        sub.setPlanCode(plan.getCode());
        sub.setPlanName(plan.getName());
        sub.setBillingCycle(cycle);
        sub.setCurrency(plan.getCurrency());
        sub.setListPrice(listPrice(plan, cycle));
        sub.setDiscountPercent(discount);
        sub.setAmountPayable(applyDiscount(listPrice(plan, cycle), discount));
        sub.setTpsLimit(plan.getTpsLimit());
        sub.setMonthlyAllowanceM(plan.getMonthlyAllowanceM());
        sub.setIncludedIps(plan.getIncludedIps());
        sub.setMaxAdminRoles(plan.getMaxAdminRoles());
        sub.setMaxSubAccounts(plan.getMaxSubAccounts());
        sub.setOverageRatePerM(plan.getOverageRatePerM());
        sub.setExtraIpFee(plan.getExtraIpFee());
    }
}
