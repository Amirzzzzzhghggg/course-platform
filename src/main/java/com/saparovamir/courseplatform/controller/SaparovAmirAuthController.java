package com.saparovamir.courseplatform.controller;

import com.saparovamir.courseplatform.dto.SaparovAmirAuthResponse;
import com.saparovamir.courseplatform.dto.SaparovAmirUserLoginRequest;
import com.saparovamir.courseplatform.dto.SaparovAmirUserRegisterRequest;
import com.saparovamir.courseplatform.service.SaparovAmirAuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Auth", description = "Authentication endpoints")
public class SaparovAmirAuthController {
    private final SaparovAmirAuthService authService;

    @Operation(summary = "Register a new user")
    @ApiResponse(responseCode = "201", description = "User registered",
            content = @Content(schema = @Schema(implementation = SaparovAmirAuthResponse.class)))
    @PostMapping("/register")
    public ResponseEntity<SaparovAmirAuthResponse> register(
            @Parameter(description = "Registration request")
            @Valid @RequestBody SaparovAmirUserRegisterRequest request) {
        log.debug("Register request for email={}", request.getEmail());
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    @Operation(summary = "Login user")
    @ApiResponse(responseCode = "200", description = "Login success",
            content = @Content(schema = @Schema(implementation = SaparovAmirAuthResponse.class)))
    @PostMapping("/login")
    public ResponseEntity<SaparovAmirAuthResponse> login(
            @Parameter(description = "Login request")
            @Valid @RequestBody SaparovAmirUserLoginRequest request) {
        log.debug("Login request for email={}", request.getEmail());
        return ResponseEntity.ok(authService.login(request));
    }
}

