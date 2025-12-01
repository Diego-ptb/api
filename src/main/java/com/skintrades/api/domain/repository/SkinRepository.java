package com.skintrades.api.domain.repository;

import com.skintrades.api.domain.Skin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface SkinRepository extends JpaRepository<Skin, String>, JpaSpecificationExecutor<Skin> {
    org.springframework.data.domain.Page<Skin> findByNameContainingIgnoreCase(String name,
            org.springframework.data.domain.Pageable pageable);
}
