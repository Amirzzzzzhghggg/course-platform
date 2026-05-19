package com.saparovamir.courseplatform.async;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Slf4j
@Service
public class SaparovAmirEmailAsyncService {
    @Async("saparovAmirTaskExecutor")
    public void sendEnrollmentConfirmation(String email, String courseTitle) {
        try {
            Thread.sleep(1000);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
        log.info("Enrollment confirmation sent to {} for course {}", email, courseTitle);
    }

    @Async("saparovAmirTaskExecutor")
    public void sendPaymentConfirmation(String email, BigDecimal amount) {
        try {
            Thread.sleep(500);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
        log.info("Payment confirmation sent to {} for amount {}", email, amount);
    }
}

