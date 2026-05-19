package com.saparovamir.courseplatform.controller;

import com.saparovamir.courseplatform.dto.SaparovAmirPageResponse;
import com.saparovamir.courseplatform.dto.SaparovAmirUserRequest;
import com.saparovamir.courseplatform.dto.SaparovAmirUserResponse;
import com.saparovamir.courseplatform.entity.SaparovAmirUser;
import com.saparovamir.courseplatform.exception.SaparovAmirAccessDeniedException;
import com.saparovamir.courseplatform.exception.SaparovAmirResourceNotFoundException;
import com.saparovamir.courseplatform.repository.SaparovAmirUserRepository;
import com.saparovamir.courseplatform.service.SaparovAmirFileService;
import com.saparovamir.courseplatform.service.SaparovAmirUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "Users", description = "User management")
public class SaparovAmirUserController {
    private final SaparovAmirUserService userService;
    private final SaparovAmirFileService fileService;
    private final SaparovAmirUserRepository userRepository;

    @Operation(summary = "Get user by ID")
    @ApiResponse(responseCode = "200", description = "User found",
            content = @Content(schema = @Schema(implementation = SaparovAmirUserResponse.class)))
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('STUDENT','INSTRUCTOR','ADMIN')")
    public ResponseEntity<SaparovAmirUserResponse> getUserById(
            @Parameter(description = "User ID")
            @PathVariable Long id) {
        log.debug("Get user by id={}", id);
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @Operation(summary = "Update user profile")
    @ApiResponse(responseCode = "200", description = "Profile updated")
    @PutMapping("/{id}")
    public ResponseEntity<SaparovAmirUserResponse> updateProfile(
                                                                 @Parameter(description = "User ID")
                                                                 @PathVariable Long id,
                                                                 @Parameter(description = "Profile update")
                                                                 @Valid @RequestBody SaparovAmirUserRequest request,
                                                                 @AuthenticationPrincipal UserDetails userDetails) {
        log.debug("Update profile for id={}", id);
        validateOwnerOrAdmin(id, userDetails);
        return ResponseEntity.ok(userService.updateProfile(id, request));
    }

    @Operation(summary = "Upload user avatar")
    @ApiResponse(responseCode = "201", description = "Avatar uploaded")
    @PostMapping(value = "/{id}/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<String> uploadAvatar(@Parameter(description = "User ID")
                                               @PathVariable Long id,
                                               @Parameter(description = "Avatar file")
                                               @RequestPart("file") MultipartFile file,
                                               @AuthenticationPrincipal UserDetails userDetails) {
        log.debug("Upload avatar for id={}", id);
        validateOwnerOrAdmin(id, userDetails);
        String path = userService.uploadProfileImage(id, file);
        return ResponseEntity.status(HttpStatus.CREATED).body(path);
    }

    @Operation(summary = "Download avatar")
    @ApiResponse(responseCode = "200", description = "Avatar file")
    @GetMapping("/avatar/{filename}")
    public ResponseEntity<Resource> downloadAvatar(
            @Parameter(description = "Avatar filename")
            @PathVariable String filename) {
        log.debug("Download avatar filename={}", filename);
        Resource resource = fileService.downloadFile("avatars/" + filename);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(resource);
    }

    @Operation(summary = "Get all users")
    @ApiResponse(responseCode = "200", description = "Users page")
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SaparovAmirPageResponse<SaparovAmirUserResponse>> getAllUsers(
            @Parameter(hidden = true)
            Pageable pageable) {
        log.debug("Get all users page={}", pageable.getPageNumber());
        Page<SaparovAmirUserResponse> page = userService.getAllUsers(pageable);
        return ResponseEntity.ok(toPageResponse(page));
    }

    private void validateOwnerOrAdmin(Long id, UserDetails userDetails) {
        if (userDetails == null) {
            throw new SaparovAmirAccessDeniedException("Unauthorized");
        }
        SaparovAmirUser currentUser = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new SaparovAmirResourceNotFoundException("User not found"));
        boolean isAdmin = userDetails.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));
        if (!isAdmin && !currentUser.getId().equals(id)) {
            throw new SaparovAmirAccessDeniedException("Not allowed to update this profile");
        }
    }

    private SaparovAmirPageResponse<SaparovAmirUserResponse> toPageResponse(Page<SaparovAmirUserResponse> page) {
        return SaparovAmirPageResponse.<SaparovAmirUserResponse>builder()
                .content(page.getContent())
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }
}

