package com.hti.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.hti.enums.BillingCycle;
import com.hti.enums.TransactionStatus;
import com.hti.enums.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** One row per payment attempt: new signup, renewal, upgrade or downgrade. */
@Entity
@Table(name = "payment_transaction",
        uniqueConstraints = @UniqueConstraint(name = "uk_payment_txn_ref", columnNames = "transactionRef"),
        indexes = @Index(name = "idx_payment_txn_user", columnList = "userId"))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 40)
    private String transactionRef;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private Long subscriptionId;

    /** Plan being bought (target plan for upgrade / downgrade). */
    @Column(nullable = false)
    private Long planId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TransactionType transactionType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BillingCycle billingCycle;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal planAmount;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal extraIpAmount;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, length = 3)
    private String currency;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TransactionStatus status;

    @Column(length = 100)
    private String gatewayReference;

    @Column(length = 255)
    private String failureReason;

    private LocalDateTime paidAt;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
