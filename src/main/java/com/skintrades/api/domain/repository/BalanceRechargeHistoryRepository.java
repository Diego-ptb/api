package com.skintrades.api.domain.repository;

import com.skintrades.api.domain.BalanceRechargeHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BalanceRechargeHistoryRepository extends JpaRepository<BalanceRechargeHistory, String> {
    List<BalanceRechargeHistory> findByUserIdOrderByCreatedAtDesc(String userId);
}