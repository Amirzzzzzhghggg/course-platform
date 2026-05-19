package com.saparovamir.courseplatform.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class SaparovAmirLessonRequest {
    @NotBlank
    @Size(max = 200)
    private String title;

    @NotBlank
    private String content;

    @NotNull
    @Min(0)
    private Integer orderIndex;

    @NotNull
    @Min(1)
    private Integer durationMinutes;
}

