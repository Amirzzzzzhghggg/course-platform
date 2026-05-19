package com.saparovamir.courseplatform.mapper;

import com.saparovamir.courseplatform.dto.SaparovAmirLessonRequest;
import com.saparovamir.courseplatform.dto.SaparovAmirLessonResponse;
import com.saparovamir.courseplatform.entity.SaparovAmirLesson;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface SaparovAmirLessonMapper {
    SaparovAmirLessonResponse toResponse(SaparovAmirLesson lesson);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "videoPath", ignore = true)
    @Mapping(target = "course", ignore = true)
    SaparovAmirLesson toEntity(SaparovAmirLessonRequest request);
}

