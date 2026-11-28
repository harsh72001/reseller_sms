package com.hti.service;

import com.hti.request.SelectPlanRequest;
import com.hti.response.SubscriptionResponse;

public interface UserSubscriptionService {

    SubscriptionResponse selectPlan(Long userId, SelectPlanRequest request);

    SubscriptionResponse getSubscription(Long userId);
}
