package com.saparovamir.courseplatform.service.impl;

import com.saparovamir.courseplatform.dto.SaparovAmirCourseRequest;
import com.saparovamir.courseplatform.dto.SaparovAmirCourseResponse;
import com.saparovamir.courseplatform.entity.SaparovAmirCategory;
import com.saparovamir.courseplatform.entity.SaparovAmirCourse;
import com.saparovamir.courseplatform.entity.SaparovAmirUser;
import com.saparovamir.courseplatform.exception.SaparovAmirResourceNotFoundException;
import com.saparovamir.courseplatform.mapper.SaparovAmirCourseMapper;
import com.saparovamir.courseplatform.repository.SaparovAmirCategoryRepository;
import com.saparovamir.courseplatform.repository.SaparovAmirCourseRepository;
import com.saparovamir.courseplatform.repository.SaparovAmirUserRepository;
import com.saparovamir.courseplatform.service.SaparovAmirCourseService;
import com.saparovamir.courseplatform.service.SaparovAmirFileService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;

@Slf4j
@Service
@RequiredArgsConstructor
public class SaparovAmirCourseServiceImpl implements SaparovAmirCourseService {
    private final SaparovAmirCourseRepository courseRepository;
    private final SaparovAmirCategoryRepository categoryRepository;
    private final SaparovAmirUserRepository userRepository;
    private final SaparovAmirCourseMapper courseMapper;
    private final SaparovAmirFileService fileService;

    @Override
    @Transactional
    public SaparovAmirCourseResponse createCourse(SaparovAmirCourseRequest request, Long instructorId) {
        SaparovAmirUser instructor = userRepository.findById(instructorId)
                .orElseThrow(() -> new SaparovAmirResourceNotFoundException("Instructor not found"));
        SaparovAmirCategory category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new SaparovAmirResourceNotFoundException("Category not found"));
        SaparovAmirCourse course = courseMapper.toEntity(request);
        course.setInstructor(instructor);
        course.setCategory(category);
        course.setPublished(false);
        SaparovAmirCourse saved = courseRepository.save(course);
        log.info("Course created: {}", saved.getTitle());
        return courseMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public SaparovAmirCourseResponse updateCourse(Long id, SaparovAmirCourseRequest request) {
        SaparovAmirCourse course = courseRepository.findById(id)
                .orElseThrow(() -> new SaparovAmirResourceNotFoundException("Course not found"));
        SaparovAmirCategory category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new SaparovAmirResourceNotFoundException("Category not found"));
        course.setTitle(request.getTitle());
        course.setDescription(request.getDescription());
        course.setPrice(request.getPrice());
        course.setCategory(category);
        log.info("Course updated: {}", course.getTitle());
        return courseMapper.toResponse(course);
    }

    @Override
    @Transactional
    public void deleteCourse(Long id) {
        if (!courseRepository.existsById(id)) {
            throw new SaparovAmirResourceNotFoundException("Course not found");
        }
        courseRepository.deleteById(id);
        log.info("Course deleted: {}", id);
    }

    @Override
    public SaparovAmirCourseResponse getCourseById(Long id) {
        SaparovAmirCourse course = courseRepository.findById(id)
                .orElseThrow(() -> new SaparovAmirResourceNotFoundException("Course not found"));
        return courseMapper.toResponse(course);
    }

    @Override
    public Page<SaparovAmirCourseResponse> searchCourses(String title, Long categoryId, BigDecimal minPrice,
                                                         BigDecimal maxPrice, Pageable pageable) {
        Page<SaparovAmirCourse> page;
        if (title != null && !title.isBlank()) {
            page = courseRepository.findByTitleContainingIgnoreCaseAndIsPublishedTrue(title, pageable);
        } else if (categoryId != null) {
            page = courseRepository.findByCategoryIdAndIsPublishedTrue(categoryId, pageable);
        } else if (minPrice != null && maxPrice != null) {
            page = courseRepository.findByPriceBetweenAndIsPublishedTrue(minPrice, maxPrice, pageable);
        } else {
            page = courseRepository.findByIsPublishedTrue(pageable);
        }
        return page.map(courseMapper::toResponse);
    }

    @Override
    @Transactional
    public SaparovAmirCourseResponse publishCourse(Long id) {
        SaparovAmirCourse course = courseRepository.findById(id)
                .orElseThrow(() -> new SaparovAmirResourceNotFoundException("Course not found"));
        if (course.isPublished()) {
            log.warn("Course already published: {}", course.getTitle());
            return courseMapper.toResponse(course);
        }
        course.setPublished(true);
        log.info("Course published: {}", course.getTitle());
        return courseMapper.toResponse(course);
    }

    @Override
    @Transactional
    public String uploadThumbnail(Long id, MultipartFile file) {
        SaparovAmirCourse course = courseRepository.findById(id)
                .orElseThrow(() -> new SaparovAmirResourceNotFoundException("Course not found"));
        String path = fileService.uploadFile(file, "thumbnails");
        course.setThumbnailPath(path);
        log.info("Thumbnail uploaded for course: {}", course.getTitle());
        return path;
    }
}

