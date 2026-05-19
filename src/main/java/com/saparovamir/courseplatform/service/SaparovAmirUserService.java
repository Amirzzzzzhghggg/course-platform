package com.saparovamir.courseplatform.service;

import com.saparovamir.courseplatform.dto.SaparovAmirUserRequest;
import com.saparovamir.courseplatform.dto.SaparovAmirUserResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

public interface SaparovAmirUserService {
    SaparovAmirUserResponse getUserById(Long id);

    SaparovAmirUserResponse updateProfile(Long id, SaparovAmirUserRequest request);

    String uploadProfileImage(Long id, MultipartFile file);

    Page<SaparovAmirUserResponse> getAllUsers(Pageable pageable);
}

