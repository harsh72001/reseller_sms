package com.hti.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.hti.enums.PlanStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Plan catalogue: prices (monthly / yearly), discount and limits of every plan. */
@Entity
@Table(name = "subscription_plan", uniqueConstraints =
        @UniqueConstraint(name = "uk_subscription_plan_code", columnNames = "code"))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubscriptionPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 30)
    private String code;

    @Column(nullable = false, length = 60)
    private String name;

    @Column(length = 255)
    private String description;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal monthlyPrice;

    /** Price for the full 12 months (e.g. 10 x monthly when 2 months are free). */
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal yearlyPrice;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal discountPercent;

    private LocalDate discountValidTill;

    @Column(length = 60)
    private String discountLabel;

    // ---- limits ----
    @Column(nullable = false)
    private Integer tpsLimit;

    /** Included segments per month, in millions. */
    @Column(nullable = false)
    private Integer monthlyAllowanceM;

    @Column(nullable = false)
    private Integer includedIps;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal extraIpFee;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal overageRatePerM;

    /** null = not defined yet. */
    private Integer maxAdminRoles;

    /** null = not defined yet. */
    private Integer maxSubAccounts;

    /** false = Contact Sales plan, cannot be bought online. */
    @Column(nullable = false)
    private boolean selfServe;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PlanStatus status;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
