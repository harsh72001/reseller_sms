package com.hti.service.impl;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hti.entity.ResellerUser;
import com.hti.entity.SubscriptionPlan;
import com.hti.entity.UserSubscription;
import com.hti.enums.PlanStatus;
import com.hti.enums.SubscriptionStatus;
import com.hti.enums.TransactionType;
import com.hti.enums.UserStatus;
import com.hti.exception.BadRequestException;
import com.hti.exception.InternalServerException;
import com.hti.exception.NotFoundException;
import com.hti.repository.PaymentTransactionRepository;
import com.hti.repository.ResellerUserRepository;
import com.hti.repository.SubscriptionPlanRepository;
import com.hti.repository.UserSubscriptionRepository;
import com.hti.request.SelectPlanRequest;
import com.hti.response.SubscriptionResponse;
import com.hti.service.UserSubscriptionService;
import com.hti.util.OnboardingMapper;
import com.hti.util.PricingHelper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserSubscriptionServiceImpl implements UserSubscriptionService {

    private final ResellerUserRepository userRepository;
    private final SubscriptionPlanRepository planRepository;
    private final UserSubscriptionRepository subscriptionRepository;
    private final PaymentTransactionRepository paymentRepository;
    private final PricingHelper pricing;
    private final OnboardingMapper mapper;

    @Override
    @Transactional
    public SubscriptionResponse selectPlan(Long userId, SelectPlanRequest request) {
        ResellerUser user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));
        if (user.getStatus() != UserStatus.DRAFT) {
            throw new BadRequestException("Plan is already active. Use upgrade to change your plan");
        }

        SubscriptionPlan plan = planRepository.findById(request.getPlanId())
                .orElseThrow(() -> new NotFoundException("Plan not found"));
        if (plan.getStatus() != PlanStatus.ACTIVE) {
            throw new BadRequestException("This plan is no longer available");
        }
        if (!plan.isSelfServe()) {
            throw new BadRequestException("This plan needs a sales quote. Please contact us");
        }

        UserSubscription sub = subscriptionRepository.findByUserId(userId).orElseGet(() ->
                UserSubscription.builder().userId(userId).build());
        pricing.applyPlan(sub, plan, request.getBillingCycle());
        sub.setStatus(SubscriptionStatus.DRAFT);

        // A payment created for the old choice is no longer valid.
        paymentRepository.cancelPending(userId, TransactionType.NEW);

        try {
            return mapper.toSubscriptionResponse(subscriptionRepository.save(sub));
        } catch (DataIntegrityViolationException e) {
            throw new BadRequestException("Plan is already selected. Please refresh and try again");
        } catch (Exception e) {
            log.error("Failed to save subscription for user {}", userId, e);
            throw new InternalServerException("Something went wrong. Please try again");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public SubscriptionResponse getSubscription(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new NotFoundException("User not found");
        }
        return subscriptionRepository.findByUserId(userId)
                .map(mapper::toSubscriptionResponse)
                .orElseThrow(() -> new NotFoundException("No plan selected yet"));
    }
}
