package com.skintrades.api.domain.repository;

import com.skintrades.api.domain.UserInventory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface InventoryRepository
        extends JpaRepository<UserInventory, String>, JpaSpecificationExecutor<UserInventory> {
    Page<UserInventory> findByUserId(String userId, Pageable pageable);

    Page<UserInventory> findByUserIdAndStatus(String userId, String status, Pageable pageable);
}
