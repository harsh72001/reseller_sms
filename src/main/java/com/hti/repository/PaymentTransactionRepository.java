package com.hti.repository;

import com.hti.entity.PaymentTransaction;
import com.hti.enums.TransactionStatus;
import com.hti.enums.TransactionType;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentTransactionRepository extends JpaRepository<PaymentTransaction, Long> {

    Optional<PaymentTransaction> findByTransactionRef(String transactionRef);

    /** Row lock so a payment callback that arrives twice cannot be processed twice. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from PaymentTransaction t where t.transactionRef = :ref")
    Optional<PaymentTransaction> findForUpdateByRef(@Param("ref") String ref);

    List<PaymentTransaction> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<PaymentTransaction> findByUserIdAndTransactionTypeAndStatus(Long userId, TransactionType type,
                                                                     TransactionStatus status);

    boolean existsByUserIdAndStatus(Long userId, TransactionStatus status);

    void deleteByUserId(Long userId);

    /** Cancels unpaid transactions of a type (used when the user changes plan / IPs before paying). */
    default void cancelPending(Long userId, TransactionType type) {
        List<PaymentTransaction> pending =
                findByUserIdAndTransactionTypeAndStatus(userId, type, TransactionStatus.PENDING);
        pending.forEach(t -> {
            t.setStatus(TransactionStatus.CANCELLED);
            t.setFailureReason("Details changed before payment");
        });
        saveAll(pending);
    }
}
