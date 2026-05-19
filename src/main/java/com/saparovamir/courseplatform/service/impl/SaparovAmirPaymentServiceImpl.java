package com.saparovamir.courseplatform.service.impl;

import com.saparovamir.courseplatform.async.SaparovAmirEmailAsyncService;
import com.saparovamir.courseplatform.dto.SaparovAmirPaymentRequest;
import com.saparovamir.courseplatform.dto.SaparovAmirPaymentResponse;
import com.saparovamir.courseplatform.entity.SaparovAmirCourse;
import com.saparovamir.courseplatform.entity.SaparovAmirPayment;
import com.saparovamir.courseplatform.entity.SaparovAmirPaymentStatus;
import com.saparovamir.courseplatform.entity.SaparovAmirUser;
import com.saparovamir.courseplatform.exception.SaparovAmirResourceNotFoundException;
import com.saparovamir.courseplatform.mapper.SaparovAmirPaymentMapper;
import com.saparovamir.courseplatform.repository.SaparovAmirCourseRepository;
import com.saparovamir.courseplatform.repository.SaparovAmirPaymentRepository;
import com.saparovamir.courseplatform.repository.SaparovAmirUserRepository;
import com.saparovamir.courseplatform.service.SaparovAmirPaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SaparovAmirPaymentServiceImpl implements SaparovAmirPaymentService {
    private final SaparovAmirPaymentRepository paymentRepository;
    private final SaparovAmirCourseRepository courseRepository;
    private final SaparovAmirUserRepository userRepository;
    private final SaparovAmirPaymentMapper paymentMapper;
    private final SaparovAmirEmailAsyncService emailAsyncService;

    @Override
    @Transactional
    public SaparovAmirPaymentResponse processPayment(SaparovAmirPaymentRequest request, Long userId) {
        SaparovAmirUser user = userRepository.findById(userId)
                .orElseThrow(() -> new SaparovAmirResourceNotFoundException("User not found"));
        SaparovAmirCourse course = courseRepository.findById(request.getCourseId())
                .orElseThrow(() -> new SaparovAmirResourceNotFoundException("Course not found"));
        SaparovAmirPayment payment = SaparovAmirPayment.builder()
                .user(user)
                .course(course)
                .amount(course.getPrice())
                .paymentMethod(request.getPaymentMethod())
                .status(SaparovAmirPaymentStatus.COMPLETED)
                .transactionId(UUID.randomUUID().toString())
                .paidAt(Instant.now())
                .build();
        SaparovAmirPayment saved = paymentRepository.save(payment);
        log.info("Payment processed: {}", saved.getTransactionId());
        emailAsyncService.sendPaymentConfirmation(user.getEmail(), saved.getAmount());
        return paymentMapper.toResponse(saved);
    }

    @Override
    public List<SaparovAmirPaymentResponse> getPaymentHistory(Long userId) {
        return paymentRepository.findByUserId(userId)
                .stream()
                .map(paymentMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public Page<SaparovAmirPaymentResponse> getAllPayments(Pageable pageable) {
        return paymentRepository.findAll(pageable).map(paymentMapper::toResponse);
    }

    @Override
    public void sendPaymentConfirmationAsync(Long paymentId) {
        SaparovAmirPayment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new SaparovAmirResourceNotFoundException("Payment not found"));
        emailAsyncService.sendPaymentConfirmation(payment.getUser().getEmail(), payment.getAmount());
    }
}

