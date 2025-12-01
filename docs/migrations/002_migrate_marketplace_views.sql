-- Migration script to update marketplace_views data after changing tracking logic
-- This script converts views tracked by listing ID to views tracked by catalog item type and ID

-- Step 1: Create a temporary table to store the mapping
DROP TABLE IF EXISTS listing_to_catalog_mapping;
CREATE TEMPORARY TABLE listing_to_catalog_mapping (
    view_id varchar(255),
    listing_id varchar(255),
    catalog_item_type varchar(50),
    catalog_item_id varchar(255)
);

INSERT INTO listing_to_catalog_mapping
SELECT
    mv.id as view_id,
    mv.catalog_item_id as listing_id,
    CASE
        WHEN ui.skin_id IS NOT NULL THEN 'Skin'
        WHEN ui.soundtrack_id IS NOT NULL THEN 'Soundtrack'
        WHEN ui.case_id IS NOT NULL THEN 'Crate'
        WHEN ui.agent_id IS NOT NULL THEN 'Agent'
        WHEN ui.sticker_id IS NOT NULL THEN 'Sticker'
        ELSE NULL
    END as catalog_item_type,
    CASE
        WHEN ui.skin_id IS NOT NULL THEN CAST(ui.skin_id AS varchar)
        WHEN ui.soundtrack_id IS NOT NULL THEN CAST(ui.soundtrack_id AS varchar)
        WHEN ui.case_id IS NOT NULL THEN CAST(ui.case_id AS varchar)
        WHEN ui.agent_id IS NOT NULL THEN CAST(ui.agent_id AS varchar)
        WHEN ui.sticker_id IS NOT NULL THEN CAST(ui.sticker_id AS varchar)
        ELSE NULL
    END as catalog_item_id
FROM marketplace_views mv
JOIN listings l ON CAST(mv.catalog_item_id AS bigint) = l.id
JOIN user_inventory ui ON CAST(l.inventory_item_id AS varchar) = ui.id
WHERE mv.item_type = 'listing';

-- Step 2: Update the marketplace_views table with the correct item_type and catalog_item_id
UPDATE marketplace_views
SET
    item_type = (
        SELECT catalog_item_type
        FROM listing_to_catalog_mapping
        WHERE view_id = marketplace_views.id
    ),
    catalog_item_id = (
        SELECT catalog_item_id
        FROM listing_to_catalog_mapping
        WHERE view_id = marketplace_views.id
    )
WHERE id IN (
    SELECT view_id
    FROM listing_to_catalog_mapping
    WHERE catalog_item_type IS NOT NULL
);

-- Step 3: Remove any views that couldn't be mapped (orphaned listings)
DELETE FROM marketplace_views
WHERE item_type = 'listing' AND id NOT IN (
    SELECT view_id
    FROM listing_to_catalog_mapping
    WHERE catalog_item_type IS NOT NULL
);

-- Step 4: Clean up - drop temporary table
DROP TEMPORARY TABLE listing_to_catalog_mapping;

-- Optional: Create indexes for better performance on the updated data
CREATE INDEX IF NOT EXISTS idx_marketplace_views_item_type_catalog_id
ON marketplace_views(item_type, catalog_item_id);

-- Verify the migration
SELECT
    item_type,
    COUNT(*) as view_count
FROM marketplace_views
GROUP BY item_type
ORDER BY item_type;