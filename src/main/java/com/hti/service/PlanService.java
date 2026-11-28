package com.hti.service;

import com.hti.request.PlanRequest;
import com.hti.response.PlanResponse;

import java.util.List;

public interface PlanService {

    PlanResponse createPlan(PlanRequest request);

    PlanResponse updatePlan(Long planId, PlanRequest request);

    /** Soft delete: plan becomes RETIRED, existing subscribers are not affected. */
    void retirePlan(Long planId);

    PlanResponse getPlan(Long planId);

    /** Plans that can be shown on the sign-up page (ACTIVE only). */
    List<PlanResponse> listActivePlans();

    List<PlanResponse> listAllPlans();
}
