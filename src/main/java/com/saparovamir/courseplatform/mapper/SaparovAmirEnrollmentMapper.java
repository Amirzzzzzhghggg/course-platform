package com.saparovamir.courseplatform.mapper;

import com.saparovamir.courseplatform.dto.SaparovAmirEnrollmentResponse;
import com.saparovamir.courseplatform.entity.SaparovAmirEnrollment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface SaparovAmirEnrollmentMapper {
    @Mapping(target = "courseTitle", expression = "java(enrollment.getCourse().getTitle())")
    @Mapping(target = "studentName", expression = "java(enrollment.getStudent().getFirstName() + \" \" + enrollment.getStudent().getLastName())")
    SaparovAmirEnrollmentResponse toResponse(SaparovAmirEnrollment enrollment);
}

