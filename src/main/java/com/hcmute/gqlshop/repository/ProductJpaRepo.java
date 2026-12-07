package com.hcmute.gqlshop.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.hcmute.gqlshop.domain.ProductRecord;

public interface ProductJpaRepo extends JpaRepository<ProductRecord, Long> {
    List<ProductRecord> findAllByOrderByPriceAsc();

    List<ProductRecord> findByCategoryIdOrderByPriceAsc(Long categoryId);

    long countByCategoryId(Long categoryId);

    Page<ProductRecord> findByNameContainingIgnoreCase(String keyword, Pageable pageable);

    Page<ProductRecord> findByCategoryId(Long categoryId, Pageable pageable);

    Page<ProductRecord> findByCategoryIdAndNameContainingIgnoreCase(Long categoryId, String keyword, Pageable pageable);
}
