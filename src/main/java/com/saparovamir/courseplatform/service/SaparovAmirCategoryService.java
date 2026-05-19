package com.saparovamir.courseplatform.service;

import com.saparovamir.courseplatform.dto.SaparovAmirCategoryRequest;
import com.saparovamir.courseplatform.dto.SaparovAmirCategoryResponse;

import java.util.List;

public interface SaparovAmirCategoryService {
    List<SaparovAmirCategoryResponse> getAllCategories();

    SaparovAmirCategoryResponse createCategory(SaparovAmirCategoryRequest request);

    SaparovAmirCategoryResponse updateCategory(Long id, SaparovAmirCategoryRequest request);

    void deleteCategory(Long id);
}

