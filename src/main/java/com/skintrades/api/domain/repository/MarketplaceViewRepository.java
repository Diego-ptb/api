package com.skintrades.api.domain.repository;

import com.skintrades.api.domain.MarketplaceView;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MarketplaceViewRepository extends JpaRepository<MarketplaceView, String> {

    long countByItemTypeAndCatalogItemId(String itemType, String catalogItemId);

    @Query("SELECT v.itemType as itemType, v.catalogItemId as catalogItemId, COUNT(v) as viewCount " +
            "FROM MarketplaceView v " +
            "GROUP BY v.itemType, v.catalogItemId " +
            "ORDER BY COUNT(v) DESC")
    List<Object[]> findMostViewed();
}
