package com.saparovamir.courseplatform.service.impl;

import com.saparovamir.courseplatform.dto.SaparovAmirEnrollmentResponse;
import com.saparovamir.courseplatform.entity.SaparovAmirCourse;
import com.saparovamir.courseplatform.entity.SaparovAmirEnrollment;
import com.saparovamir.courseplatform.entity.SaparovAmirUser;
import com.saparovamir.courseplatform.exception.SaparovAmirAlreadyExistsException;
import com.saparovamir.courseplatform.exception.SaparovAmirResourceNotFoundException;
import com.saparovamir.courseplatform.exception.SaparovAmirValidationException;
import com.saparovamir.courseplatform.mapper.SaparovAmirEnrollmentMapper;
import com.saparovamir.courseplatform.repository.SaparovAmirCourseRepository;
import com.saparovamir.courseplatform.repository.SaparovAmirEnrollmentRepository;
import com.saparovamir.courseplatform.repository.SaparovAmirUserRepository;
import com.saparovamir.courseplatform.service.SaparovAmirEnrollmentService;
import com.saparovamir.courseplatform.async.SaparovAmirCertificateAsyncService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SaparovAmirEnrollmentServiceImpl implements SaparovAmirEnrollmentService {
    private final SaparovAmirEnrollmentRepository enrollmentRepository;
    private final SaparovAmirCourseRepository courseRepository;
    private final SaparovAmirUserRepository userRepository;
    private final SaparovAmirEnrollmentMapper enrollmentMapper;
    private final SaparovAmirCertificateAsyncService certificateAsyncService;

    @Override
    @Transactional
    public SaparovAmirEnrollmentResponse enrollInCourse(Long studentId, Long courseId) {
        if (enrollmentRepository.existsByStudentIdAndCourseId(studentId, courseId)) {
            throw new SaparovAmirAlreadyExistsException("Already enrolled");
        }
        SaparovAmirUser student = userRepository.findById(studentId)
                .orElseThrow(() -> new SaparovAmirResourceNotFoundException("Student not found"));
        SaparovAmirCourse course = courseRepository.findById(courseId)
                .orElseThrow(() -> new SaparovAmirResourceNotFoundException("Course not found"));
        SaparovAmirEnrollment enrollment = SaparovAmirEnrollment.builder()
                .student(student)
                .course(course)
                .progress(0)
                .build();
        SaparovAmirEnrollment saved = enrollmentRepository.save(enrollment);
        log.info("User enrolled: {}", student.getEmail());
        return enrollmentMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public SaparovAmirEnrollmentResponse updateProgress(Long enrollmentId, int progress) {
        if (progress < 0 || progress > 100) {
            throw new SaparovAmirValidationException("Progress must be between 0 and 100");
        }
        SaparovAmirEnrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new SaparovAmirResourceNotFoundException("Enrollment not found"));
        enrollment.setProgress(progress);
        log.info("Enrollment progress updated: {}", enrollmentId);
        return enrollmentMapper.toResponse(enrollment);
    }

    @Override
    public List<SaparovAmirEnrollmentResponse> getMyEnrollments(Long studentId) {
        return enrollmentRepository.findByStudentId(studentId)
                .stream()
                .map(enrollmentMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public CompletableFuture<String> generateCertificateAsync(Long enrollmentId) {
        return certificateAsyncService.generateCertificate(enrollmentId);
    }
}

