ALTER TABLE products DROP CONSTRAINT chk_product_category;
ALTER TABLE products ADD CONSTRAINT chk_product_category
    CHECK (category IN ('PROTEIN', 'SEAFOOD', 'VEGETABLE', 'GRAINS', 'PASTA', 'SEASONINGS', 'SAUCES', 'OILS', 'DRY', 'SHARI', 'SUSHI'));

ALTER TABLE default_products DROP CONSTRAINT chk_default_product_category;
ALTER TABLE default_products ADD CONSTRAINT chk_default_product_category
    CHECK (category IN ('PROTEIN', 'SEAFOOD', 'VEGETABLE', 'GRAINS', 'PASTA', 'SEASONINGS', 'SAUCES', 'OILS', 'DRY', 'SHARI', 'SUSHI'));

ALTER TABLE labels ADD COLUMN storage VARCHAR(20);
ALTER TABLE labels ADD COLUMN alert_window_hours INTEGER;
ALTER TABLE labels ADD COLUMN validity_started_at TIMESTAMP;
ALTER TABLE labels ADD CONSTRAINT chk_label_storage
    CHECK (storage IN ('AMBIENT', 'REFRIGERATED', 'FROZEN', 'DEEP_FROZEN'));
ALTER TABLE labels ADD CONSTRAINT chk_label_alert_window
    CHECK (alert_window_hours > 0);

UPDATE default_products SET category = 'SHARI' WHERE name = 'Shari';
UPDATE default_products SET category = 'SUSHI' WHERE name IN ('Sushi', 'Sushi vitrine');
UPDATE products SET category = 'SHARI' WHERE name = 'Shari';
UPDATE products SET category = 'SUSHI' WHERE name IN ('Sushi', 'Sushi vitrine');
