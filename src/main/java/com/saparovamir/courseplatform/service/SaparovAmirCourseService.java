package com.saparovamir.courseplatform.service;

import com.saparovamir.courseplatform.dto.SaparovAmirCourseRequest;
import com.saparovamir.courseplatform.dto.SaparovAmirCourseResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;

public interface SaparovAmirCourseService {
    SaparovAmirCourseResponse createCourse(SaparovAmirCourseRequest request, Long instructorId);

    SaparovAmirCourseResponse updateCourse(Long id, SaparovAmirCourseRequest request);

    void deleteCourse(Long id);

    SaparovAmirCourseResponse getCourseById(Long id);

    Page<SaparovAmirCourseResponse> searchCourses(String title, Long categoryId, BigDecimal minPrice,
                                                  BigDecimal maxPrice, Pageable pageable);

    SaparovAmirCourseResponse publishCourse(Long id);

    String uploadThumbnail(Long id, MultipartFile file);
}

