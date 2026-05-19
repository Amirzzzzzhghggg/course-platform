package com.saparovamir.courseplatform.mapper;

import com.saparovamir.courseplatform.dto.SaparovAmirCourseRequest;
import com.saparovamir.courseplatform.dto.SaparovAmirCourseResponse;
import com.saparovamir.courseplatform.entity.SaparovAmirCourse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface SaparovAmirCourseMapper {
    @Mapping(target = "instructorName", expression = "java(course.getInstructor().getFirstName() + \" \" + course.getInstructor().getLastName())")
    @Mapping(target = "categoryName", expression = "java(course.getCategory().getName())")
    @Mapping(target = "lessonCount", expression = "java(course.getLessons() == null ? 0 : course.getLessons().size())")
    @Mapping(target = "enrollmentCount", expression = "java(course.getEnrollments() == null ? 0 : course.getEnrollments().size())")
    SaparovAmirCourseResponse toResponse(SaparovAmirCourse course);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "thumbnailPath", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "isPublished", ignore = true)
    @Mapping(target = "instructor", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "lessons", ignore = true)
    @Mapping(target = "enrollments", ignore = true)
    SaparovAmirCourse toEntity(SaparovAmirCourseRequest request);
}

