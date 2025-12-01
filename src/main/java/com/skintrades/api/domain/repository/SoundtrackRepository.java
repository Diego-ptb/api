package com.skintrades.api.domain.repository;

import com.skintrades.api.domain.Soundtrack;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface SoundtrackRepository extends JpaRepository<Soundtrack, String>, JpaSpecificationExecutor<Soundtrack> {
    org.springframework.data.domain.Page<Soundtrack> findByNameContainingIgnoreCase(String name,
            org.springframework.data.domain.Pageable pageable);
}
