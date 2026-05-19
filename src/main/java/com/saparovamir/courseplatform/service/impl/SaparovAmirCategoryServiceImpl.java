package com.saparovamir.courseplatform.service.impl;

import com.saparovamir.courseplatform.dto.SaparovAmirCategoryRequest;
import com.saparovamir.courseplatform.dto.SaparovAmirCategoryResponse;
import com.saparovamir.courseplatform.entity.SaparovAmirCategory;
import com.saparovamir.courseplatform.exception.SaparovAmirAlreadyExistsException;
import com.saparovamir.courseplatform.exception.SaparovAmirResourceNotFoundException;
import com.saparovamir.courseplatform.mapper.SaparovAmirCategoryMapper;
import com.saparovamir.courseplatform.repository.SaparovAmirCategoryRepository;
import com.saparovamir.courseplatform.service.SaparovAmirCategoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SaparovAmirCategoryServiceImpl implements SaparovAmirCategoryService {
    private final SaparovAmirCategoryRepository categoryRepository;
    private final SaparovAmirCategoryMapper categoryMapper;

    @Override
    public List<SaparovAmirCategoryResponse> getAllCategories() {
        return categoryRepository.findAll().stream()
                .map(categoryMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public SaparovAmirCategoryResponse createCategory(SaparovAmirCategoryRequest request) {
        if (categoryRepository.existsByName(request.getName())) {
            throw new SaparovAmirAlreadyExistsException("Category already exists");
        }
        SaparovAmirCategory category = categoryMapper.toEntity(request);
        SaparovAmirCategory saved = categoryRepository.save(category);
        log.info("Category created: {}", saved.getName());
        return categoryMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public SaparovAmirCategoryResponse updateCategory(Long id, SaparovAmirCategoryRequest request) {
        SaparovAmirCategory category = categoryRepository.findById(id)
                .orElseThrow(() -> new SaparovAmirResourceNotFoundException("Category not found"));
        category.setName(request.getName());
        category.setDescription(request.getDescription());
        log.info("Category updated: {}", category.getName());
        return categoryMapper.toResponse(category);
    }

    @Override
    @Transactional
    public void deleteCategory(Long id) {
        if (!categoryRepository.existsById(id)) {
            throw new SaparovAmirResourceNotFoundException("Category not found");
        }
        categoryRepository.deleteById(id);
        log.info("Category deleted: {}", id);
    }
}

