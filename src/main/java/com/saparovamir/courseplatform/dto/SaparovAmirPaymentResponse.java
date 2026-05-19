package com.saparovamir.courseplatform.dto;

import com.saparovamir.courseplatform.entity.SaparovAmirPaymentStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder
public class SaparovAmirPaymentResponse {
    private Long id;
    private BigDecimal amount;
    private SaparovAmirPaymentStatus status;
    private String paymentMethod;
    private Instant paidAt;
    private String courseTitle;
}

