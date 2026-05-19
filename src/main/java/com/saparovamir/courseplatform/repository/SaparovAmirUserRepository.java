package com.saparovamir.courseplatform.repository;

import com.saparovamir.courseplatform.entity.SaparovAmirUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SaparovAmirUserRepository extends JpaRepository<SaparovAmirUser, Long> {
    Optional<SaparovAmirUser> findByEmail(String email);

    boolean existsByEmail(String email);
}

