package com.saparovamir.courseplatform.mapper;

import com.saparovamir.courseplatform.dto.SaparovAmirPaymentResponse;
import com.saparovamir.courseplatform.entity.SaparovAmirPayment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface SaparovAmirPaymentMapper {
    @Mapping(target = "courseTitle", expression = "java(payment.getCourse().getTitle())")
    SaparovAmirPaymentResponse toResponse(SaparovAmirPayment payment);
}

