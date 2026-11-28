package com.hti.service.impl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hti.entity.PaymentTransaction;
import com.hti.entity.ResellerUser;
import com.hti.entity.SubscriptionPlan;
import com.hti.entity.UserNetworkConfig;
import com.hti.entity.UserSubscription;
import com.hti.enums.BillingCycle;
import com.hti.enums.PlanStatus;
import com.hti.enums.SubscriptionStatus;
import com.hti.enums.TransactionStatus;
import com.hti.enums.TransactionType;
import com.hti.enums.UserStatus;
import com.hti.exception.BadRequestException;
import com.hti.exception.InternalServerException;
import com.hti.exception.NotFoundException;
import com.hti.exception.UnauthorizedException;
import com.hti.repository.PaymentTransactionRepository;
import com.hti.repository.ResellerUserRepository;
import com.hti.repository.SubscriptionPlanRepository;
import com.hti.repository.UserNetworkConfigRepository;
import com.hti.repository.UserSubscriptionRepository;
import com.hti.request.PaymentConfirmRequest;
import com.hti.request.RenewRequest;
import com.hti.request.SelectPlanRequest;
import com.hti.response.PaymentResponse;
import com.hti.service.PaymentService;
import com.hti.util.OnboardingMapper;
import com.hti.util.PricingHelper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final ResellerUserRepository userRepository;
    private final SubscriptionPlanRepository planRepository;
    private final UserSubscriptionRepository subscriptionRepository;
    private final UserNetworkConfigRepository networkRepository;
    private final PaymentTransactionRepository paymentRepository;
    private final PricingHelper pricing;
    private final OnboardingMapper mapper;

    // ------------------------------------------------------------------ create payments

    @Override
    @Transactional
    public PaymentResponse submitSignup(Long userId) {
        ResellerUser user = findUser(userId);
        if (user.getStatus() != UserStatus.DRAFT) {
            throw new BadRequestException("Sign-up is already complete");
        }
        UserSubscription sub = subscriptionRepository.findByUserId(userId)
                .orElseThrow(() -> new BadRequestException("Please select a plan to continue"));
        UserNetworkConfig net = networkRepository.findByUserId(userId)
                .orElseThrow(() -> new BadRequestException("Please choose your domain and IP to continue"));

        // Pressing "Pay" twice must not create two payments.
        Optional<PaymentTransaction> pending = paymentRepository
                .findByUserIdAndTransactionTypeAndStatus(userId, TransactionType.NEW, TransactionStatus.PENDING)
                .stream().findFirst();
        if (pending.isPresent()) {
            return mapper.toPaymentResponse(pending.get());
        }

        SubscriptionPlan plan = planRepository.findById(sub.getPlanId())
                .filter(p -> p.getStatus() == PlanStatus.ACTIVE)
                .orElseThrow(() -> new BadRequestException(
                        "Selected plan is no longer available. Please choose another plan"));

        // Amount is taken from the snapshot the user saw when selecting the plan.
        BigDecimal extraIpAmount = pricing.extraIpAmount(
                net.getIpCount(), sub.getIncludedIps(), sub.getExtraIpFee(), sub.getBillingCycle());
        PaymentTransaction txn = newTransaction(userId, sub.getId(), plan.getId(), TransactionType.NEW,
                sub.getBillingCycle(), sub.getAmountPayable(), extraIpAmount, sub.getCurrency());
        return mapper.toPaymentResponse(paymentRepository.save(txn));
    }

    @Override
    @Transactional
    public PaymentResponse renew(Long userId, RenewRequest request) {
        ResellerUser user = findUser(userId);
        ensureCanPay(user);
        UserSubscription sub = findSubscription(userId);
        ensureNoPendingPayment(userId);

        SubscriptionPlan plan = planRepository.findById(sub.getPlanId())
                .filter(p -> p.getStatus() == PlanStatus.ACTIVE)
                .orElseThrow(() -> new BadRequestException(
                        "Your plan is no longer available. Please choose a new plan"));
        BillingCycle cycle = (request != null && request.getBillingCycle() != null)
                ? request.getBillingCycle() : sub.getBillingCycle();

        return createPendingPayment(sub, plan, TransactionType.RENEWAL, cycle);
    }

    @Override
    @Transactional
    public PaymentResponse changePlan(Long userId, SelectPlanRequest request) {
        ResellerUser user = findUser(userId);
        ensureCanPay(user);
        UserSubscription sub = findSubscription(userId);
        ensureNoPendingPayment(userId);

        SubscriptionPlan target = planRepository.findById(request.getPlanId())
                .orElseThrow(() -> new NotFoundException("Plan not found"));
        if (target.getStatus() != PlanStatus.ACTIVE) {
            throw new BadRequestException("This plan is no longer available");
        }
        if (!target.isSelfServe()) {
            throw new BadRequestException("This plan needs a sales quote. Please contact us");
        }
        if (target.getId().equals(sub.getPlanId()) && request.getBillingCycle() == sub.getBillingCycle()) {
            throw new BadRequestException("You are already on this plan");
        }

        // Compare list prices to decide upgrade or downgrade.
        boolean upgrade = planRepository.findById(sub.getPlanId())
                .map(current -> target.getMonthlyPrice().compareTo(current.getMonthlyPrice()) >= 0)
                .orElse(true);
        TransactionType type = upgrade ? TransactionType.UPGRADE : TransactionType.DOWNGRADE;

        return createPendingPayment(sub, target, type, request.getBillingCycle());
    }

    // ------------------------------------------------------------------ payment result

    @Override
    @Transactional
    public PaymentResponse confirmPayment(String transactionRef, PaymentConfirmRequest request) {
        TransactionStatus result = request.getStatus();
        if (result != TransactionStatus.SUCCESS && result != TransactionStatus.FAILED) {
            throw new BadRequestException("Status must be SUCCESS or FAILED");
        }

        // Row lock: a gateway callback that arrives twice is processed only once.
        PaymentTransaction txn = paymentRepository.findForUpdateByRef(transactionRef)
                .orElseThrow(() -> new NotFoundException("Transaction not found"));
        if (txn.getStatus() != TransactionStatus.PENDING) {
            throw new BadRequestException("This transaction is already processed");
        }

        txn.setGatewayReference(request.getGatewayReference());
        if (result == TransactionStatus.FAILED) {
            txn.setStatus(TransactionStatus.FAILED);
            txn.setFailureReason(request.getFailureReason());
            return mapper.toPaymentResponse(paymentRepository.save(txn));
        }

        txn.setStatus(TransactionStatus.SUCCESS);
        txn.setPaidAt(LocalDateTime.now());
        applySuccessfulPayment(txn);
        return mapper.toPaymentResponse(paymentRepository.save(txn));
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentResponse getTransaction(String transactionRef) {
        return paymentRepository.findByTransactionRef(transactionRef)
                .map(mapper::toPaymentResponse)
                .orElseThrow(() -> new NotFoundException("Transaction not found"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentResponse> getHistory(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new NotFoundException("User not found");
        }
        return paymentRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(mapper::toPaymentResponse)
                .collect(Collectors.toList());
    }

    // ------------------------------------------------------------------ helpers

    /** Updates user / subscription after a successful payment, depending on the transaction type. */
    private void applySuccessfulPayment(PaymentTransaction txn) {
        Long userId = txn.getUserId();
        LocalDate today = LocalDate.now();
        UserSubscription sub = findSubscription(userId);

        switch (txn.getTransactionType()) {
            case NEW: {
                ResellerUser user = findUser(userId);
                sub.setStatus(SubscriptionStatus.ACTIVE);
                sub.setStartDate(today);
                sub.setEndDate(pricing.addCycle(today, sub.getBillingCycle()));
                user.setStatus(UserStatus.ACTIVE);
                userRepository.save(user);
                break;
            }
            case RENEWAL: {
                SubscriptionPlan plan = findPlan(txn.getPlanId());
                pricing.applyPlan(sub, plan, txn.getBillingCycle());
                sub.setAmountPayable(txn.getPlanAmount());
                // Renewing before expiry extends from the old end date, no day is lost.
                LocalDate base = (sub.getEndDate() != null && sub.getEndDate().isAfter(today))
                        ? sub.getEndDate() : today;
                sub.setStatus(SubscriptionStatus.ACTIVE);
                sub.setEndDate(pricing.addCycle(base, txn.getBillingCycle()));
                break;
            }
            case UPGRADE:
            case DOWNGRADE: {
                SubscriptionPlan plan = findPlan(txn.getPlanId());
                pricing.applyPlan(sub, plan, txn.getBillingCycle());
                sub.setAmountPayable(txn.getPlanAmount());
                sub.setStatus(SubscriptionStatus.ACTIVE);
                // New plan starts today with a full period (no proration yet).
                sub.setStartDate(today);
                sub.setEndDate(pricing.addCycle(today, txn.getBillingCycle()));
                break;
            }
            default:
                throw new InternalServerException("Something went wrong. Please try again");
        }
        subscriptionRepository.save(sub);
    }

    private PaymentResponse createPendingPayment(UserSubscription sub, SubscriptionPlan plan,
                                                 TransactionType type, BillingCycle cycle) {
        BigDecimal planAmount = pricing.payable(plan, cycle);
        BigDecimal extraIpAmount = networkRepository.findByUserId(sub.getUserId())
                .map(n -> pricing.extraIpAmount(n.getIpCount(), plan.getIncludedIps(), plan.getExtraIpFee(), cycle))
                .orElse(BigDecimal.ZERO.setScale(2));
        PaymentTransaction txn = newTransaction(sub.getUserId(), sub.getId(), plan.getId(), type, cycle,
                planAmount, extraIpAmount, plan.getCurrency());
        return mapper.toPaymentResponse(paymentRepository.save(txn));
    }

    private PaymentTransaction newTransaction(Long userId, Long subscriptionId, Long planId, TransactionType type,
                                              BillingCycle cycle, BigDecimal planAmount, BigDecimal extraIpAmount,
                                              String currency) {
        return PaymentTransaction.builder()
                .transactionRef("TXN-" + UUID.randomUUID().toString().replace("-", "")
                        .substring(0, 16).toUpperCase())
                .userId(userId)
                .subscriptionId(subscriptionId)
                .planId(planId)
                .transactionType(type)
                .billingCycle(cycle)
                .planAmount(planAmount)
                .extraIpAmount(extraIpAmount)
                .amount(planAmount.add(extraIpAmount))
                .currency(currency)
                .status(TransactionStatus.PENDING)
                .build();
    }

    private void ensureCanPay(ResellerUser user) {
        if (user.getStatus() == UserStatus.DRAFT) {
            throw new BadRequestException("Please complete your sign-up first");
        }
        if (user.getStatus() == UserStatus.SUSPENDED) {
            throw new UnauthorizedException("Your account is suspended. Please contact support");
        }
    }

    private void ensureNoPendingPayment(Long userId) {
        if (paymentRepository.existsByUserIdAndStatus(userId, TransactionStatus.PENDING)) {
            throw new BadRequestException("You already have a payment in progress");
        }
    }

    private ResellerUser findUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));
    }

    private UserSubscription findSubscription(Long userId) {
        return subscriptionRepository.findByUserId(userId)
                .orElseThrow(() -> new NotFoundException("No plan found for this user"));
    }

    private SubscriptionPlan findPlan(Long planId) {
        return planRepository.findById(planId)
                .orElseThrow(() -> new NotFoundException("Plan not found"));
    }
}
