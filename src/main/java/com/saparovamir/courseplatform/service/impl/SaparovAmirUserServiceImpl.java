package com.saparovamir.courseplatform.service.impl;

import com.saparovamir.courseplatform.dto.SaparovAmirUserRequest;
import com.saparovamir.courseplatform.dto.SaparovAmirUserResponse;
import com.saparovamir.courseplatform.entity.SaparovAmirUser;
import com.saparovamir.courseplatform.exception.SaparovAmirResourceNotFoundException;
import com.saparovamir.courseplatform.mapper.SaparovAmirUserMapper;
import com.saparovamir.courseplatform.repository.SaparovAmirUserRepository;
import com.saparovamir.courseplatform.service.SaparovAmirFileService;
import com.saparovamir.courseplatform.service.SaparovAmirUserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@Service
@RequiredArgsConstructor
public class SaparovAmirUserServiceImpl implements SaparovAmirUserService {
    private final SaparovAmirUserRepository userRepository;
    private final SaparovAmirUserMapper userMapper;
    private final SaparovAmirFileService fileService;

    @Override
    public SaparovAmirUserResponse getUserById(Long id) {
        SaparovAmirUser user = userRepository.findById(id)
                .orElseThrow(() -> new SaparovAmirResourceNotFoundException("User not found"));
        return userMapper.toResponse(user);
    }

    @Override
    @Transactional
    public SaparovAmirUserResponse updateProfile(Long id, SaparovAmirUserRequest request) {
        SaparovAmirUser user = userRepository.findById(id)
                .orElseThrow(() -> new SaparovAmirResourceNotFoundException("User not found"));
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        log.info("User profile updated: {}", user.getEmail());
        return userMapper.toResponse(user);
    }

    @Override
    @Transactional
    public String uploadProfileImage(Long id, MultipartFile file) {
        SaparovAmirUser user = userRepository.findById(id)
                .orElseThrow(() -> new SaparovAmirResourceNotFoundException("User not found"));
        String path = fileService.uploadFile(file, "avatars");
        user.setProfileImagePath(path);
        log.info("User avatar updated: {}", user.getEmail());
        return path;
    }

    @Override
    public Page<SaparovAmirUserResponse> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable).map(userMapper::toResponse);
    }
}

