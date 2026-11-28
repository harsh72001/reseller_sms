package com.hti.repository;

import com.hti.entity.SubscriptionPlan;
import com.hti.enums.PlanStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SubscriptionPlanRepository extends JpaRepository<SubscriptionPlan, Long> {

    Optional<SubscriptionPlan> findByCode(String code);

    List<SubscriptionPlan> findByStatusOrderByMonthlyPriceAsc(PlanStatus status);

    List<SubscriptionPlan> findAllByOrderByMonthlyPriceAsc();
}
