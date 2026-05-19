package com.saparovamir.courseplatform.service;

import com.saparovamir.courseplatform.dto.SaparovAmirPaymentRequest;
import com.saparovamir.courseplatform.dto.SaparovAmirPaymentResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface SaparovAmirPaymentService {
    SaparovAmirPaymentResponse processPayment(SaparovAmirPaymentRequest request, Long userId);

    List<SaparovAmirPaymentResponse> getPaymentHistory(Long userId);

    Page<SaparovAmirPaymentResponse> getAllPayments(Pageable pageable);

    void sendPaymentConfirmationAsync(Long paymentId);
}

