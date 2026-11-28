package com.hti.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.hti.enums.BillingCycle;
import com.hti.enums.SubscriptionStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * The plan a user has chosen / bought. Price and limits are copied (snapshot) from the plan
 * so later changes in subscription_plan never affect an existing user.
 */
@Entity
@Table(name = "user_subscription", uniqueConstraints =
        @UniqueConstraint(name = "uk_user_subscription_user", columnNames = "userId"))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserSubscription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private Long planId;

    @Column(nullable = false, length = 30)
    private String planCode;

    @Column(nullable = false, length = 60)
    private String planName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BillingCycle billingCycle;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SubscriptionStatus status;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal listPrice;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal discountPercent;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amountPayable;

    // ---- limits snapshot ----
    @Column(nullable = false)
    private Integer tpsLimit;

    @Column(nullable = false)
    private Integer monthlyAllowanceM;

    @Column(nullable = false)
    private Integer includedIps;

    private Integer maxAdminRoles;

    private Integer maxSubAccounts;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal overageRatePerM;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal extraIpFee;

    private LocalDate startDate;

    private LocalDate endDate;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @Version
    private Long version;
}
