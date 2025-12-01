package com.skintrades.api.domain.repository;

import com.skintrades.api.domain.Crate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface CrateRepository extends JpaRepository<Crate, String>, JpaSpecificationExecutor<Crate> {
    org.springframework.data.domain.Page<Crate> findByNameContainingIgnoreCase(String name,
            org.springframework.data.domain.Pageable pageable);
}
