package com.saparovamir.courseplatform.controller;

import com.saparovamir.courseplatform.dto.SaparovAmirEnrollmentResponse;
import com.saparovamir.courseplatform.entity.SaparovAmirEnrollment;
import com.saparovamir.courseplatform.entity.SaparovAmirUser;
import com.saparovamir.courseplatform.exception.SaparovAmirAccessDeniedException;
import com.saparovamir.courseplatform.exception.SaparovAmirResourceNotFoundException;
import com.saparovamir.courseplatform.repository.SaparovAmirEnrollmentRepository;
import com.saparovamir.courseplatform.repository.SaparovAmirUserRepository;
import com.saparovamir.courseplatform.service.SaparovAmirEnrollmentService;
import com.saparovamir.courseplatform.service.SaparovAmirFileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@Slf4j
@RestController
@RequestMapping("/api/v1/enrollments")
@RequiredArgsConstructor
@Tag(name = "Enrollments", description = "Enrollment management")
public class SaparovAmirEnrollmentController {
    private final SaparovAmirEnrollmentService enrollmentService;
    private final SaparovAmirFileService fileService;
    private final SaparovAmirUserRepository userRepository;
    private final SaparovAmirEnrollmentRepository enrollmentRepository;

    @Operation(summary = "Enroll in course")
    @ApiResponse(responseCode = "201", description = "Enrolled",
            content = @Content(schema = @Schema(implementation = SaparovAmirEnrollmentResponse.class)))
    @PostMapping
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<SaparovAmirEnrollmentResponse> enroll(
                                                                @Parameter(description = "Course ID")
                                                                @RequestParam Long courseId,
                                                                @AuthenticationPrincipal UserDetails userDetails) {
        SaparovAmirUser user = getCurrentUser(userDetails);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(enrollmentService.enrollInCourse(user.getId(), courseId));
    }

    @Operation(summary = "Get my enrollments")
    @ApiResponse(responseCode = "200", description = "Enrollment list")
    @GetMapping("/my")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<List<SaparovAmirEnrollmentResponse>> getMyEnrollments(
            @AuthenticationPrincipal UserDetails userDetails) {
        SaparovAmirUser user = getCurrentUser(userDetails);
        return ResponseEntity.ok(enrollmentService.getMyEnrollments(user.getId()));
    }

    @Operation(summary = "Update enrollment progress")
    @ApiResponse(responseCode = "200", description = "Progress updated")
    @PutMapping("/{id}/progress")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<SaparovAmirEnrollmentResponse> updateProgress(
                                                                        @Parameter(description = "Enrollment ID")
                                                                        @PathVariable Long id,
                                                                        @Parameter(description = "Progress 0-100")
                                                                        @RequestParam int progress,
                                                                        @AuthenticationPrincipal UserDetails userDetails) {
        validateEnrollmentOwner(id, userDetails);
        return ResponseEntity.ok(enrollmentService.updateProgress(id, progress));
    }

    @Operation(summary = "Generate certificate")
    @ApiResponse(responseCode = "202", description = "Certificate generation started")
    @PostMapping("/{id}/certificate")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<String> generateCertificate(
                                                      @Parameter(description = "Enrollment ID")
                                                      @PathVariable Long id,
                                                      @AuthenticationPrincipal UserDetails userDetails) {
        validateEnrollmentOwner(id, userDetails);
        CompletableFuture<String> future = enrollmentService.generateCertificateAsync(id);
        return ResponseEntity.status(HttpStatus.ACCEPTED).body("Certificate generation started");
    }

    @Operation(summary = "Download certificate")
    @ApiResponse(responseCode = "200", description = "Certificate file")
    @GetMapping("/certificate/{filename}")
    @PreAuthorize("hasAnyRole('STUDENT','ADMIN')")
    public ResponseEntity<Resource> downloadCertificate(
                                                        @Parameter(description = "Certificate filename")
                                                        @PathVariable String filename,
                                                        @AuthenticationPrincipal UserDetails userDetails) {
        validateCertificateAccess(filename, userDetails);
        Resource resource = fileService.downloadFile("certificates/" + filename);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(resource);
    }

    private SaparovAmirUser getCurrentUser(UserDetails userDetails) {
        if (userDetails == null) {
            throw new SaparovAmirAccessDeniedException("Unauthorized");
        }
        return userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new SaparovAmirResourceNotFoundException("User not found"));
    }

    private void validateEnrollmentOwner(Long enrollmentId, UserDetails userDetails) {
        SaparovAmirUser user = getCurrentUser(userDetails);
        SaparovAmirEnrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new SaparovAmirResourceNotFoundException("Enrollment not found"));
        if (!enrollment.getStudent().getId().equals(user.getId())) {
            throw new SaparovAmirAccessDeniedException("Not owner of enrollment");
        }
    }

    private void validateCertificateAccess(String filename, UserDetails userDetails) {
        if (userDetails == null) {
            throw new SaparovAmirAccessDeniedException("Unauthorized");
        }
        boolean isAdmin = userDetails.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));
        if (isAdmin) {
            return;
        }
        String enrollmentIdPart = filename.replace("certificate-", "").replace(".txt", "");
        try {
            Long enrollmentId = Long.parseLong(enrollmentIdPart);
            validateEnrollmentOwner(enrollmentId, userDetails);
        } catch (NumberFormatException ex) {
            throw new SaparovAmirAccessDeniedException("Invalid certificate");
        }
    }
}

