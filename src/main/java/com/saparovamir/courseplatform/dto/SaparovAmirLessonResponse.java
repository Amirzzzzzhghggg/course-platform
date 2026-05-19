package com.saparovamir.courseplatform.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SaparovAmirLessonResponse {
    private Long id;
    private String title;
    private String content;
    private int orderIndex;
    private int durationMinutes;
    private String videoPath;
}

