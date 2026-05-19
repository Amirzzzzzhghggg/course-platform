package com.saparovamir.courseplatform.mapper;

import com.saparovamir.courseplatform.dto.SaparovAmirCategoryRequest;
import com.saparovamir.courseplatform.dto.SaparovAmirCategoryResponse;
import com.saparovamir.courseplatform.entity.SaparovAmirCategory;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface SaparovAmirCategoryMapper {
    SaparovAmirCategoryResponse toResponse(SaparovAmirCategory category);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "courses", ignore = true)
    SaparovAmirCategory toEntity(SaparovAmirCategoryRequest request);
}

