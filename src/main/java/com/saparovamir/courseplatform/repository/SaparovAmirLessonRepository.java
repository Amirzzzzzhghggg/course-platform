package com.saparovamir.courseplatform.repository;

import com.saparovamir.courseplatform.entity.SaparovAmirLesson;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SaparovAmirLessonRepository extends JpaRepository<SaparovAmirLesson, Long> {
    List<SaparovAmirLesson> findByCourseIdOrderByOrderIndex(Long courseId);
}

