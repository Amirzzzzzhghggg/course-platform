package com.saparovamir.courseplatform.repository;

import com.saparovamir.courseplatform.entity.SaparovAmirCategory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SaparovAmirCategoryRepository extends JpaRepository<SaparovAmirCategory, Long> {
    boolean existsByName(String name);
}

