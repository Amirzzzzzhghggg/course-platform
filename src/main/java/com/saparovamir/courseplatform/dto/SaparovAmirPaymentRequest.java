package com.saparovamir.courseplatform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SaparovAmirPaymentRequest {
    @NotNull
    private Long courseId;

    @NotBlank
    private String paymentMethod;
}

