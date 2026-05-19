package com.saparovamir.courseplatform.service;

import com.saparovamir.courseplatform.dto.SaparovAmirLessonRequest;
import com.saparovamir.courseplatform.dto.SaparovAmirLessonResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface SaparovAmirLessonService {
    SaparovAmirLessonResponse addLesson(Long courseId, SaparovAmirLessonRequest request);

    SaparovAmirLessonResponse updateLesson(Long id, SaparovAmirLessonRequest request);

    void deleteLesson(Long id);

    List<SaparovAmirLessonResponse> getLessonsByCourse(Long courseId);

    String uploadVideo(Long lessonId, MultipartFile file);
}

