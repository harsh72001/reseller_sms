package com.hti.service.impl;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hti.entity.SubscriptionPlan;
import com.hti.enums.PlanStatus;
import com.hti.exception.BadRequestException;
import com.hti.exception.InternalServerException;
import com.hti.exception.NotFoundException;
import com.hti.repository.SubscriptionPlanRepository;
import com.hti.request.PlanRequest;
import com.hti.response.PlanResponse;
import com.hti.service.PlanService;
import com.hti.util.OnboardingMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class PlanServiceImpl implements PlanService {

    private final SubscriptionPlanRepository planRepository;
    private final OnboardingMapper mapper;

    @Override
    @Transactional
    public PlanResponse createPlan(PlanRequest request) {
        String code = request.getCode().trim().toUpperCase();
        if (planRepository.findByCode(code).isPresent()) {
            throw new BadRequestException("Plan code already exists");
        }
        SubscriptionPlan plan = new SubscriptionPlan();
        plan.setCode(code);
        apply(plan, request);
        return mapper.toPlanResponse(save(plan));
    }

    @Override
    @Transactional
    public PlanResponse updatePlan(Long planId, PlanRequest request) {
        SubscriptionPlan plan = findPlan(planId);
        String code = request.getCode().trim().toUpperCase();
        if (!code.equals(plan.getCode()) && planRepository.findByCode(code).isPresent()) {
            throw new BadRequestException("Plan code already exists");
        }
        plan.setCode(code);
        apply(plan, request);
        // Existing subscribers keep their own price / limit snapshot, so nothing else to update.
        return mapper.toPlanResponse(save(plan));
    }

    @Override
    @Transactional
    public void retirePlan(Long planId) {
        SubscriptionPlan plan = findPlan(planId);
        plan.setStatus(PlanStatus.RETIRED);
        planRepository.save(plan);
    }

    @Override
    @Transactional(readOnly = true)
    public PlanResponse getPlan(Long planId) {
        return mapper.toPlanResponse(findPlan(planId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PlanResponse> listActivePlans() {
        return planRepository.findByStatusOrderByMonthlyPriceAsc(PlanStatus.ACTIVE).stream()
                .map(mapper::toPlanResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PlanResponse> listAllPlans() {
        return planRepository.findAllByOrderByMonthlyPriceAsc().stream()
                .map(mapper::toPlanResponse)
                .collect(Collectors.toList());
    }

    // ------------------------------------------------------------------ helpers

    private SubscriptionPlan findPlan(Long planId) {
        return planRepository.findById(planId)
                .orElseThrow(() -> new NotFoundException("Plan not found"));
    }

    private SubscriptionPlan save(SubscriptionPlan plan) {
        try {
            return planRepository.save(plan);
        } catch (DataIntegrityViolationException e) {
            throw new BadRequestException("Plan code already exists");
        } catch (Exception e) {
            log.error("Failed to save plan {}", plan.getCode(), e);
            throw new InternalServerException("Something went wrong. Please try again");
        }
    }

    private void apply(SubscriptionPlan plan, PlanRequest r) {
        plan.setName(r.getName().trim());
        plan.setDescription(r.getDescription());
        plan.setCurrency(r.getCurrency().trim().toUpperCase());
        plan.setMonthlyPrice(r.getMonthlyPrice());
        plan.setYearlyPrice(r.getYearlyPrice());
        plan.setDiscountPercent(r.getDiscountPercent() == null ? BigDecimal.ZERO : r.getDiscountPercent());
        plan.setDiscountValidTill(r.getDiscountValidTill());
        plan.setDiscountLabel(r.getDiscountLabel());
        plan.setTpsLimit(r.getTpsLimit());
        plan.setMonthlyAllowanceM(r.getMonthlyAllowanceM());
        plan.setIncludedIps(r.getIncludedIps());
        plan.setExtraIpFee(r.getExtraIpFee());
        plan.setOverageRatePerM(r.getOverageRatePerM());
        plan.setMaxAdminRoles(r.getMaxAdminRoles());
        plan.setMaxSubAccounts(r.getMaxSubAccounts());
        plan.setSelfServe(r.getSelfServe() == null || r.getSelfServe());
        plan.setStatus(r.getStatus() == null ? PlanStatus.ACTIVE : r.getStatus());
    }
}
