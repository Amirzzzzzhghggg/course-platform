package com.saparovamir.courseplatform.dto;

import com.saparovamir.courseplatform.entity.SaparovAmirUserRole;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
public class SaparovAmirUserResponse {
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private SaparovAmirUserRole role;
    private Instant createdAt;
}

