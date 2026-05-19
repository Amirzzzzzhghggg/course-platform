package com.saparovamir.courseplatform.service;

import com.saparovamir.courseplatform.dto.SaparovAmirEnrollmentResponse;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public interface SaparovAmirEnrollmentService {
    SaparovAmirEnrollmentResponse enrollInCourse(Long studentId, Long courseId);

    SaparovAmirEnrollmentResponse updateProgress(Long enrollmentId, int progress);

    List<SaparovAmirEnrollmentResponse> getMyEnrollments(Long studentId);

    CompletableFuture<String> generateCertificateAsync(Long enrollmentId);
}

