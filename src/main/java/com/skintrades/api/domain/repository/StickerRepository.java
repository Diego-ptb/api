package com.skintrades.api.domain.repository;

import com.skintrades.api.domain.Sticker;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface StickerRepository extends JpaRepository<Sticker, String>, JpaSpecificationExecutor<Sticker> {
    org.springframework.data.domain.Page<Sticker> findByNameContainingIgnoreCase(String name,
            org.springframework.data.domain.Pageable pageable);
}
