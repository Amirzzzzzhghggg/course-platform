package com.saparovamir.courseplatform.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class SaparovAmirCourseResponse {
    private Long id;
    private String title;
    private String description;
    private BigDecimal price;
    private String instructorName;
    private String categoryName;
    private int lessonCount;
    private int enrollmentCount;
    private boolean isPublished;
}

