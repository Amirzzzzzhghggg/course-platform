package com.saparovamir.courseplatform.service.impl;

import com.saparovamir.courseplatform.dto.SaparovAmirLessonRequest;
import com.saparovamir.courseplatform.dto.SaparovAmirLessonResponse;
import com.saparovamir.courseplatform.entity.SaparovAmirCourse;
import com.saparovamir.courseplatform.entity.SaparovAmirLesson;
import com.saparovamir.courseplatform.exception.SaparovAmirResourceNotFoundException;
import com.saparovamir.courseplatform.mapper.SaparovAmirLessonMapper;
import com.saparovamir.courseplatform.repository.SaparovAmirCourseRepository;
import com.saparovamir.courseplatform.repository.SaparovAmirLessonRepository;
import com.saparovamir.courseplatform.service.SaparovAmirFileService;
import com.saparovamir.courseplatform.service.SaparovAmirLessonService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SaparovAmirLessonServiceImpl implements SaparovAmirLessonService {
    private final SaparovAmirLessonRepository lessonRepository;
    private final SaparovAmirCourseRepository courseRepository;
    private final SaparovAmirLessonMapper lessonMapper;
    private final SaparovAmirFileService fileService;

    @Override
    @Transactional
    public SaparovAmirLessonResponse addLesson(Long courseId, SaparovAmirLessonRequest request) {
        SaparovAmirCourse course = courseRepository.findById(courseId)
                .orElseThrow(() -> new SaparovAmirResourceNotFoundException("Course not found"));
        SaparovAmirLesson lesson = lessonMapper.toEntity(request);
        lesson.setCourse(course);
        SaparovAmirLesson saved = lessonRepository.save(lesson);
        log.info("Lesson added: {}", saved.getTitle());
        return lessonMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public SaparovAmirLessonResponse updateLesson(Long id, SaparovAmirLessonRequest request) {
        SaparovAmirLesson lesson = lessonRepository.findById(id)
                .orElseThrow(() -> new SaparovAmirResourceNotFoundException("Lesson not found"));
        lesson.setTitle(request.getTitle());
        lesson.setContent(request.getContent());
        lesson.setOrderIndex(request.getOrderIndex());
        lesson.setDurationMinutes(request.getDurationMinutes());
        log.info("Lesson updated: {}", lesson.getTitle());
        return lessonMapper.toResponse(lesson);
    }

    @Override
    @Transactional
    public void deleteLesson(Long id) {
        if (!lessonRepository.existsById(id)) {
            throw new SaparovAmirResourceNotFoundException("Lesson not found");
        }
        lessonRepository.deleteById(id);
        log.info("Lesson deleted: {}", id);
    }

    @Override
    public List<SaparovAmirLessonResponse> getLessonsByCourse(Long courseId) {
        return lessonRepository.findByCourseIdOrderByOrderIndex(courseId)
                .stream()
                .map(lessonMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public String uploadVideo(Long lessonId, MultipartFile file) {
        SaparovAmirLesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new SaparovAmirResourceNotFoundException("Lesson not found"));
        String path = fileService.uploadFile(file, "videos");
        lesson.setVideoPath(path);
        log.info("Video uploaded for lesson: {}", lesson.getTitle());
        return path;
    }
}

