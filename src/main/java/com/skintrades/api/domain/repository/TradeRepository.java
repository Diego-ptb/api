package com.skintrades.api.domain.repository;

import com.skintrades.api.domain.Trade;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface TradeRepository extends JpaRepository<Trade, String> {
    @Query("SELECT t FROM Trade t WHERE t.initiator.id = :userId OR t.target.id = :userId")
    Page<Trade> findByUserId(String userId, Pageable pageable);

    @Query("SELECT t FROM Trade t WHERE (t.initiator.id = :userId OR t.target.id = :userId) AND t.status = :status")
    Page<Trade> findByUserIdAndStatus(String userId, String status, Pageable pageable);
}
