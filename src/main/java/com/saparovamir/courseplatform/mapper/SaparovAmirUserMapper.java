package com.saparovamir.courseplatform.mapper;

import com.saparovamir.courseplatform.dto.SaparovAmirUserRegisterRequest;
import com.saparovamir.courseplatform.dto.SaparovAmirUserResponse;
import com.saparovamir.courseplatform.entity.SaparovAmirUser;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface SaparovAmirUserMapper {
    SaparovAmirUserResponse toResponse(SaparovAmirUser user);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "profileImagePath", ignore = true)
    @Mapping(target = "enrollments", ignore = true)
    @Mapping(target = "courses", ignore = true)
    SaparovAmirUser toEntity(SaparovAmirUserRegisterRequest request);
}

