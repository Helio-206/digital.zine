package com.itel.fititel.domain.repository;

import com.itel.fititel.domain.entity.Payment;
import com.itel.fititel.domain.entity.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    boolean existsByUserIdAndEditionIdAndStatus(Long userId, Long editionId, PaymentStatus status);
}
