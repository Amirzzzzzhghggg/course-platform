package com.saparovamir.courseplatform.controller;

import com.saparovamir.courseplatform.dto.SaparovAmirCourseRequest;
import com.saparovamir.courseplatform.dto.SaparovAmirCourseResponse;
import com.saparovamir.courseplatform.dto.SaparovAmirPageResponse;
import com.saparovamir.courseplatform.entity.SaparovAmirCourse;
import com.saparovamir.courseplatform.entity.SaparovAmirUser;
import com.saparovamir.courseplatform.exception.SaparovAmirAccessDeniedException;
import com.saparovamir.courseplatform.exception.SaparovAmirResourceNotFoundException;
import com.saparovamir.courseplatform.repository.SaparovAmirCourseRepository;
import com.saparovamir.courseplatform.repository.SaparovAmirUserRepository;
import com.saparovamir.courseplatform.service.SaparovAmirCourseService;
import com.saparovamir.courseplatform.service.SaparovAmirFileService;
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
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;

@Slf4j
@RestController
@RequestMapping("/api/v1/courses")
@RequiredArgsConstructor
@Tag(name = "Courses", description = "Course management")
public class SaparovAmirCourseController {
    private final SaparovAmirCourseService courseService;
    private final SaparovAmirFileService fileService;
    private final SaparovAmirCourseRepository courseRepository;
    private final SaparovAmirUserRepository userRepository;

    @Operation(summary = "Search courses")
    @ApiResponse(responseCode = "200", description = "Course page")
    @GetMapping
    public ResponseEntity<SaparovAmirPageResponse<SaparovAmirCourseResponse>> searchCourses(
            @Parameter(description = "Search title")
            @RequestParam(required = false) String title,
            @Parameter(description = "Category ID")
            @RequestParam(required = false) Long categoryId,
            @Parameter(description = "Minimum price")
            @RequestParam(required = false) BigDecimal minPrice,
            @Parameter(description = "Maximum price")
            @RequestParam(required = false) BigDecimal maxPrice,
            @Parameter(hidden = true)
            Pageable pageable) {
        log.debug("Search courses title={}, categoryId={}", title, categoryId);
        Page<SaparovAmirCourseResponse> page = courseService.searchCourses(title, categoryId, minPrice, maxPrice, pageable);
        return ResponseEntity.ok(toPageResponse(page));
    }

    @Operation(summary = "Get course by ID")
    @ApiResponse(responseCode = "200", description = "Course found",
            content = @Content(schema = @Schema(implementation = SaparovAmirCourseResponse.class)))
    @GetMapping("/{id}")
    public ResponseEntity<SaparovAmirCourseResponse> getCourseById(
            @Parameter(description = "Course ID")
            @PathVariable Long id) {
        log.debug("Get course by id={}", id);
        return ResponseEntity.ok(courseService.getCourseById(id));
    }

    @Operation(summary = "Create course")
    @ApiResponse(responseCode = "201", description = "Course created")
    @PostMapping
    @PreAuthorize("hasAnyRole('INSTRUCTOR','ADMIN')")
    public ResponseEntity<SaparovAmirCourseResponse> createCourse(
            @Parameter(description = "Course payload")
            @Valid @RequestBody SaparovAmirCourseRequest request,
                                                                  @AuthenticationPrincipal UserDetails userDetails) {
        SaparovAmirUser instructor = getCurrentUser(userDetails);
        log.debug("Create course by instructor={}", instructor.getEmail());
        return ResponseEntity.status(HttpStatus.CREATED).body(courseService.createCourse(request, instructor.getId()));
    }

    @Operation(summary = "Update course")
    @ApiResponse(responseCode = "200", description = "Course updated")
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('INSTRUCTOR','ADMIN')")
    public ResponseEntity<SaparovAmirCourseResponse> updateCourse(
                                                                  @Parameter(description = "Course ID")
                                                                  @PathVariable Long id,
                                                                  @Parameter(description = "Course payload")
                                                                  @Valid @RequestBody SaparovAmirCourseRequest request,
                                                                  @AuthenticationPrincipal UserDetails userDetails) {
        validateOwnerOrAdmin(id, userDetails);
        return ResponseEntity.ok(courseService.updateCourse(id, request));
    }

    @Operation(summary = "Delete course")
    @ApiResponse(responseCode = "204", description = "Course deleted")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('INSTRUCTOR','ADMIN')")
    public ResponseEntity<Void> deleteCourse(
                                             @Parameter(description = "Course ID")
                                             @PathVariable Long id,
                                             @AuthenticationPrincipal UserDetails userDetails) {
        validateOwnerOrAdmin(id, userDetails);
        courseService.deleteCourse(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Publish course")
    @ApiResponse(responseCode = "200", description = "Course published")
    @PostMapping("/{id}/publish")
    @PreAuthorize("hasAnyRole('INSTRUCTOR','ADMIN')")
    public ResponseEntity<SaparovAmirCourseResponse> publishCourse(
                                                                   @Parameter(description = "Course ID")
                                                                   @PathVariable Long id,
                                                                   @AuthenticationPrincipal UserDetails userDetails) {
        validateOwnerOrAdmin(id, userDetails);
        return ResponseEntity.ok(courseService.publishCourse(id));
    }

    @Operation(summary = "Upload course thumbnail")
    @ApiResponse(responseCode = "201", description = "Thumbnail uploaded")
    @PostMapping(value = "/{id}/thumbnail", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('INSTRUCTOR','ADMIN')")
    public ResponseEntity<String> uploadThumbnail(
                                                  @Parameter(description = "Course ID")
                                                  @PathVariable Long id,
                                                  @Parameter(description = "Thumbnail file")
                                                  @RequestPart("file") MultipartFile file,
                                                  @AuthenticationPrincipal UserDetails userDetails) {
        validateOwnerOrAdmin(id, userDetails);
        String path = courseService.uploadThumbnail(id, file);
        return ResponseEntity.status(HttpStatus.CREATED).body(path);
    }

    @Operation(summary = "Download course thumbnail")
    @ApiResponse(responseCode = "200", description = "Thumbnail file")
    @GetMapping("/thumbnail/{filename}")
    public ResponseEntity<Resource> downloadThumbnail(
            @Parameter(description = "Thumbnail filename")
            @PathVariable String filename) {
        Resource resource = fileService.downloadFile("thumbnails/" + filename);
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

    private SaparovAmirPageResponse<SaparovAmirCourseResponse> toPageResponse(Page<SaparovAmirCourseResponse> page) {
        return SaparovAmirPageResponse.<SaparovAmirCourseResponse>builder()
                .content(page.getContent())
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }
}

