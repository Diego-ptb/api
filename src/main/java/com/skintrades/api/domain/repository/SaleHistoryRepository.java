package com.skintrades.api.domain.repository;

import com.skintrades.api.domain.SaleHistory;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface SaleHistoryRepository extends JpaRepository<SaleHistory, String> {

    List<SaleHistory> findByItemTypeAndCatalogItemIdOrderBySoldAtDesc(String itemType, String catalogItemId,
            Pageable pageable);

    @Query("SELECT AVG(s.price) FROM SaleHistory s WHERE s.itemType = :itemType AND s.catalogItemId = :catalogItemId")
    BigDecimal findAveragePriceByItemTypeAndCatalogItemId(String itemType, String catalogItemId);
}
