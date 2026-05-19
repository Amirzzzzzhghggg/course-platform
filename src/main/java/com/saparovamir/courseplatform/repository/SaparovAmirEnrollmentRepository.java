package com.saparovamir.courseplatform.repository;

import com.saparovamir.courseplatform.entity.SaparovAmirEnrollment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SaparovAmirEnrollmentRepository extends JpaRepository<SaparovAmirEnrollment, Long> {
    List<SaparovAmirEnrollment> findByStudentId(Long studentId);

    List<SaparovAmirEnrollment> findByCourseId(Long courseId);

    boolean existsByStudentIdAndCourseId(Long studentId, Long courseId);
}

