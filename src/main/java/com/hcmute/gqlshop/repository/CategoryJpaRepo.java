package com.hcmute.gqlshop.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.hcmute.gqlshop.domain.CategoryRecord;

public interface CategoryJpaRepo extends JpaRepository<CategoryRecord, Long> {
    Page<CategoryRecord> findByNameContainingIgnoreCase(String keyword, Pageable pageable);

    Optional<CategoryRecord> findByNameIgnoreCase(String name);
}
