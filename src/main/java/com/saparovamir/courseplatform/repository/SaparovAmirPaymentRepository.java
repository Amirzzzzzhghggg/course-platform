package com.saparovamir.courseplatform.repository;

import com.saparovamir.courseplatform.entity.SaparovAmirPayment;
import com.saparovamir.courseplatform.entity.SaparovAmirPaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SaparovAmirPaymentRepository extends JpaRepository<SaparovAmirPayment, Long> {
    List<SaparovAmirPayment> findByUserId(Long userId);

    List<SaparovAmirPayment> findByUserIdAndStatus(Long userId, SaparovAmirPaymentStatus status);
}

