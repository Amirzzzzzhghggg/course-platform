package com.saparovamir.courseplatform.dto;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
public class SaparovAmirEnrollmentResponse {
    private Long id;
    private String courseTitle;
    private String studentName;
    private Instant enrolledAt;
    private int progress;
    private String certificatePath;
}

