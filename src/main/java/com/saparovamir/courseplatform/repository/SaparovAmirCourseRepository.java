package com.saparovamir.courseplatform.repository;

import com.saparovamir.courseplatform.entity.SaparovAmirCourse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.math.BigDecimal;

public interface SaparovAmirCourseRepository extends JpaRepository<SaparovAmirCourse, Long> {
    Page<SaparovAmirCourse> findByTitleContainingIgnoreCaseAndIsPublishedTrue(String title, Pageable pageable);

    Page<SaparovAmirCourse> findByCategoryIdAndIsPublishedTrue(Long categoryId, Pageable pageable);

    Page<SaparovAmirCourse> findByInstructorId(Long instructorId, Pageable pageable);

    Page<SaparovAmirCourse> findByPriceBetweenAndIsPublishedTrue(BigDecimal min, BigDecimal max, Pageable pageable);

    Page<SaparovAmirCourse> findByIsPublishedTrue(Pageable pageable);
}

