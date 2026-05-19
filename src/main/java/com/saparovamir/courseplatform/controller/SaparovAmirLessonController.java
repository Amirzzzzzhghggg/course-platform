package com.saparovamir.courseplatform.controller;

import com.saparovamir.courseplatform.dto.SaparovAmirLessonRequest;
import com.saparovamir.courseplatform.dto.SaparovAmirLessonResponse;
import com.saparovamir.courseplatform.entity.SaparovAmirCourse;
import com.saparovamir.courseplatform.entity.SaparovAmirLesson;
import com.saparovamir.courseplatform.entity.SaparovAmirUser;
import com.saparovamir.courseplatform.exception.SaparovAmirAccessDeniedException;
import com.saparovamir.courseplatform.exception.SaparovAmirResourceNotFoundException;
import com.saparovamir.courseplatform.repository.SaparovAmirCourseRepository;
import com.saparovamir.courseplatform.repository.SaparovAmirEnrollmentRepository;
import com.saparovamir.courseplatform.repository.SaparovAmirLessonRepository;
import com.saparovamir.courseplatform.repository.SaparovAmirUserRepository;
import com.saparovamir.courseplatform.service.SaparovAmirFileService;
import com.saparovamir.courseplatform.service.SaparovAmirLessonService;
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
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/courses/{courseId}/lessons")
@RequiredArgsConstructor
@Tag(name = "Lessons", description = "Lesson management")
public class SaparovAmirLessonController {
    private final SaparovAmirLessonService lessonService;
    private final SaparovAmirFileService fileService;
    private final SaparovAmirCourseRepository courseRepository;
    private final SaparovAmirLessonRepository lessonRepository;
    private final SaparovAmirEnrollmentRepository enrollmentRepository;
    private final SaparovAmirUserRepository userRepository;

    @Operation(summary = "Get lessons by course")
    @ApiResponse(responseCode = "200", description = "Lesson list",
            content = @Content(schema = @Schema(implementation = SaparovAmirLessonResponse.class)))
    @GetMapping
    @PreAuthorize("hasAnyRole('STUDENT','INSTRUCTOR','ADMIN')")
    public ResponseEntity<List<SaparovAmirLessonResponse>> getLessonsByCourse(
                                                                             @Parameter(description = "Course ID")
                                                                             @PathVariable Long courseId,
                                                                             @AuthenticationPrincipal UserDetails userDetails) {
        validateEnrolledOrInstructor(courseId, userDetails);
        return ResponseEntity.ok(lessonService.getLessonsByCourse(courseId));
    }

    @Operation(summary = "Add lesson")
    @ApiResponse(responseCode = "201", description = "Lesson created")
    @PostMapping
    @PreAuthorize("hasAnyRole('INSTRUCTOR','ADMIN')")
    public ResponseEntity<SaparovAmirLessonResponse> addLesson(
                                                               @Parameter(description = "Course ID")
                                                               @PathVariable Long courseId,
                                                               @Parameter(description = "Lesson payload")
                                                               @Valid @RequestBody SaparovAmirLessonRequest request,
                                                               @AuthenticationPrincipal UserDetails userDetails) {
        validateOwnerOrAdmin(courseId, userDetails);
        return ResponseEntity.status(HttpStatus.CREATED).body(lessonService.addLesson(courseId, request));
    }

    @Operation(summary = "Update lesson")
    @ApiResponse(responseCode = "200", description = "Lesson updated")
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('INSTRUCTOR','ADMIN')")
    public ResponseEntity<SaparovAmirLessonResponse> updateLesson(
                                                                  @Parameter(description = "Course ID")
                                                                  @PathVariable Long courseId,
                                                                  @Parameter(description = "Lesson ID")
                                                                  @PathVariable Long id,
                                                                  @Parameter(description = "Lesson payload")
                                                                  @Valid @RequestBody SaparovAmirLessonRequest request,
                                                                  @AuthenticationPrincipal UserDetails userDetails) {
        validateOwnerOrAdmin(courseId, userDetails);
        return ResponseEntity.ok(lessonService.updateLesson(id, request));
    }

    @Operation(summary = "Delete lesson")
    @ApiResponse(responseCode = "204", description = "Lesson deleted")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('INSTRUCTOR','ADMIN')")
    public ResponseEntity<Void> deleteLesson(@Parameter(description = "Course ID")
                                             @PathVariable Long courseId,
                                             @Parameter(description = "Lesson ID")
                                             @PathVariable Long id,
                                             @AuthenticationPrincipal UserDetails userDetails) {
        validateOwnerOrAdmin(courseId, userDetails);
        lessonService.deleteLesson(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Upload lesson video")
    @ApiResponse(responseCode = "201", description = "Video uploaded")
    @PostMapping(value = "/{id}/video", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('INSTRUCTOR','ADMIN')")
    public ResponseEntity<String> uploadVideo(
                                              @Parameter(description = "Course ID")
                                              @PathVariable Long courseId,
                                              @Parameter(description = "Lesson ID")
                                              @PathVariable Long id,
                                              @Parameter(description = "Video file")
                                              @RequestPart("file") MultipartFile file,
                                              @AuthenticationPrincipal UserDetails userDetails) {
        validateOwnerOrAdmin(courseId, userDetails);
        String path = lessonService.uploadVideo(id, file);
        return ResponseEntity.status(HttpStatus.CREATED).body(path);
    }

    @Operation(summary = "Download lesson video")
    @ApiResponse(responseCode = "200", description = "Video file")
    @GetMapping("/video/{filename}")
    @PreAuthorize("hasAnyRole('STUDENT','INSTRUCTOR','ADMIN')")
    public ResponseEntity<Resource> downloadVideo(@Parameter(description = "Course ID")
                                                  @PathVariable Long courseId,
                                                  @Parameter(description = "Video filename")
                                                  @PathVariable String filename,
                                                  @AuthenticationPrincipal UserDetails userDetails) {
        validateEnrolledOrInstructor(courseId, userDetails);
        Resource resource = fileService.downloadFile("videos/" + filename);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(resource);
    }

    private void validateOwnerOrAdmin(Long courseId, UserDetails userDetails) {
        SaparovAmirUser currentUser = getCurrentUser(userDetails);
        boolean isAdmin = userDetails.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));
        if (isAdmin) {
            return;
        }
        SaparovAmirCourse course = courseRepository.findById(courseId)
                .orElseThrow(() -> new SaparovAmirResourceNotFoundException("Course not found"));
        if (!course.getInstructor().getId().equals(currentUser.getId())) {
            throw new SaparovAmirAccessDeniedException("Not owner of course");
        }
    }

    private void validateEnrolledOrInstructor(Long courseId, UserDetails userDetails) {
        SaparovAmirUser currentUser = getCurrentUser(userDetails);
        boolean isInstructor = userDetails.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_INSTRUCTOR"));
        boolean isAdmin = userDetails.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));
        if (isAdmin || isInstructor) {
            return;
        }
        boolean enrolled = enrollmentRepository.existsByStudentIdAndCourseId(currentUser.getId(), courseId);
        if (!enrolled) {
            throw new SaparovAmirAccessDeniedException("Not enrolled in course");
        }
    }

    private SaparovAmirUser getCurrentUser(UserDetails userDetails) {
        if (userDetails == null) {
            throw new SaparovAmirAccessDeniedException("Unauthorized");
        }
        return userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new SaparovAmirResourceNotFoundException("User not found"));
    }
}

