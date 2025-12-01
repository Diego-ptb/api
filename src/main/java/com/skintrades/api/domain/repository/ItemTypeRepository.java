package com.skintrades.api.domain.repository;

import com.skintrades.api.domain.ItemType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ItemTypeRepository extends JpaRepository<ItemType, Long> {
    java.util.Optional<ItemType> findByNameIgnoreCase(String name);
}
