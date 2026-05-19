package com.saparovamir.courseplatform.controller;

import com.saparovamir.courseplatform.dto.SaparovAmirCategoryRequest;
import com.saparovamir.courseplatform.dto.SaparovAmirCategoryResponse;
import com.saparovamir.courseplatform.service.SaparovAmirCategoryService;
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
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/categories")
@RequiredArgsConstructor
@Tag(name = "Categories", description = "Category management")
public class SaparovAmirCategoryController {
    private final SaparovAmirCategoryService categoryService;

    @Operation(summary = "Get all categories")
    @ApiResponse(responseCode = "200", description = "Category list",
            content = @Content(schema = @Schema(implementation = SaparovAmirCategoryResponse.class)))
    @GetMapping
    public ResponseEntity<List<SaparovAmirCategoryResponse>> getAllCategories() {
        log.debug("Get categories");
        return ResponseEntity.ok(categoryService.getAllCategories());
    }

    @Operation(summary = "Create category")
    @ApiResponse(responseCode = "201", description = "Category created")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SaparovAmirCategoryResponse> createCategory(
            @Parameter(description = "Category payload")
            @Valid @RequestBody SaparovAmirCategoryRequest request) {
        log.debug("Create category name={}", request.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(categoryService.createCategory(request));
    }

    @Operation(summary = "Update category")
    @ApiResponse(responseCode = "200", description = "Category updated")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SaparovAmirCategoryResponse> updateCategory(
                                                                      @Parameter(description = "Category ID")
                                                                      @PathVariable Long id,
                                                                      @Parameter(description = "Category payload")
                                                                      @Valid @RequestBody SaparovAmirCategoryRequest request) {
        return ResponseEntity.ok(categoryService.updateCategory(id, request));
    }

    @Operation(summary = "Delete category")
    @ApiResponse(responseCode = "204", description = "Category deleted")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteCategory(
            @Parameter(description = "Category ID")
            @PathVariable Long id) {
        categoryService.deleteCategory(id);
        return ResponseEntity.noContent().build();
    }
}

