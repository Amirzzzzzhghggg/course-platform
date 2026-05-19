package com.saparovamir.courseplatform.service.impl;

import com.saparovamir.courseplatform.dto.SaparovAmirAuthResponse;
import com.saparovamir.courseplatform.dto.SaparovAmirUserLoginRequest;
import com.saparovamir.courseplatform.dto.SaparovAmirUserRegisterRequest;
import com.saparovamir.courseplatform.entity.SaparovAmirUser;
import com.saparovamir.courseplatform.exception.SaparovAmirAlreadyExistsException;
import com.saparovamir.courseplatform.exception.SaparovAmirBadCredentialsException;
import com.saparovamir.courseplatform.mapper.SaparovAmirUserMapper;
import com.saparovamir.courseplatform.repository.SaparovAmirUserRepository;
import com.saparovamir.courseplatform.security.SaparovAmirJwtUtil;
import com.saparovamir.courseplatform.service.SaparovAmirAuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class SaparovAmirAuthServiceImpl implements SaparovAmirAuthService {
    private final SaparovAmirUserRepository userRepository;
    private final SaparovAmirUserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final SaparovAmirJwtUtil jwtUtil;

    @Override
    @Transactional
    public SaparovAmirAuthResponse register(SaparovAmirUserRegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new SaparovAmirAlreadyExistsException("Email already registered");
        }
        SaparovAmirUser user = userMapper.toEntity(request);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(request.getRole());
        SaparovAmirUser saved = userRepository.save(user);
        String token = jwtUtil.generateToken(new org.springframework.security.core.userdetails.User(
                saved.getEmail(), saved.getPassword(),
                java.util.List.of(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_" + saved.getRole().name()))));
        log.info("User registered: {}", saved.getEmail());
        return SaparovAmirAuthResponse.builder()
                .token(token)
                .userId(saved.getId())
                .email(saved.getEmail())
                .role(saved.getRole())
                .build();
    }

    @Override
    public SaparovAmirAuthResponse login(SaparovAmirUserLoginRequest request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));
        } catch (AuthenticationException ex) {
            throw new SaparovAmirBadCredentialsException("Invalid email or password");
        }
        SaparovAmirUser user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new SaparovAmirBadCredentialsException("Invalid email or password"));
        String token = jwtUtil.generateToken(new org.springframework.security.core.userdetails.User(
                user.getEmail(), user.getPassword(),
                java.util.List.of(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_" + user.getRole().name()))));
        log.info("User logged in: {}", user.getEmail());
        return SaparovAmirAuthResponse.builder()
                .token(token)
                .userId(user.getId())
                .email(user.getEmail())
                .role(user.getRole())
                .build();
    }
}

