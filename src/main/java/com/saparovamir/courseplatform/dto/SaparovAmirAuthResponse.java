package com.saparovamir.courseplatform.dto;

import com.saparovamir.courseplatform.entity.SaparovAmirUserRole;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SaparovAmirAuthResponse {
    private String token;
    @Builder.Default
    private String tokenType = "Bearer";
    private Long userId;
    private String email;
    private SaparovAmirUserRole role;
}

