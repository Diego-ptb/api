package com.skintrades.api.domain.repository;

import com.skintrades.api.domain.Listing;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ListingRepository extends JpaRepository<Listing, String>, JpaSpecificationExecutor<Listing> {
    Page<Listing> findByStatus(String status, Pageable pageable);

    Page<Listing> findByUserId(String userId, Pageable pageable);

    Page<Listing> findByUserIdAndStatus(String userId, String status, Pageable pageable);

    @Query(value = """
            WITH items AS (
                SELECT
                    l.id,
                    COALESCE(
                        s.name,
                        a.name,
                        s2.name,
                        s3.name,
                        c.name
                    ) AS item_name,
                    CASE
                        WHEN s.id IS NOT NULL THEN 'SKIN'
                        WHEN a.id IS NOT NULL THEN 'AGENT'
                        WHEN s2.id IS NOT NULL THEN 'SOUNDTRACK'
                        WHEN s3.id IS NOT NULL THEN 'STICKER'
                        WHEN c.id IS NOT NULL THEN 'CRATE'
                    END AS item_type
                FROM listings l
                JOIN user_inventory ui ON ui.id = l.inventory_item_id
                LEFT JOIN skins s ON ui.skin_id = s.id
                LEFT JOIN agents a ON ui.agent_id = a.id
                LEFT JOIN soundtracks s2 ON ui.soundtrack_id = s2.id
                LEFT JOIN stickers s3 ON ui.sticker_id = s3.id
                LEFT JOIN crates c ON ui.case_id = c.id
                WHERE l.status = 'ACTIVE'
                AND (
                    s.name ILIKE %:search% OR
                    a.name ILIKE %:search% OR
                    s2.name ILIKE %:search% OR
                    s3.name ILIKE %:search% OR
                    c.name ILIKE %:search%
                )
            )
            SELECT l.* FROM listings l
            JOIN items i ON l.id = i.id
            ORDER BY l.created_at DESC
            """, countQuery = """
            WITH items AS (
                SELECT
                    l.id,
                    COALESCE(
                        s.name,
                        a.name,
                        s2.name,
                        s3.name,
                        c.name
                    ) AS item_name
                FROM listings l
                JOIN user_inventory ui ON ui.id = l.inventory_item_id
                LEFT JOIN skins s ON ui.skin_id = s.id
                LEFT JOIN agents a ON ui.agent_id = a.id
                LEFT JOIN soundtracks s2 ON ui.soundtrack_id = s2.id
                LEFT JOIN stickers s3 ON ui.sticker_id = s3.id
                LEFT JOIN crates c ON ui.case_id = c.id
                WHERE l.status = 'ACTIVE'
                AND (
                    s.name ILIKE %:search% OR
                    a.name ILIKE %:search% OR
                    s2.name ILIKE %:search% OR
                    s3.name ILIKE %:search% OR
                    c.name ILIKE %:search%
                )
            )
            SELECT COUNT(*) FROM items
            """, nativeQuery = true)
    Page<Listing> findActiveListingsBySearch(@Param("search") String search, Pageable pageable);
}
