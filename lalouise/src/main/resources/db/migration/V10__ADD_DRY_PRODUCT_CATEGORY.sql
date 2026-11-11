ALTER TABLE products DROP CONSTRAINT chk_product_category;

ALTER TABLE products ADD CONSTRAINT chk_product_category
    CHECK (category IN ('PROTEIN', 'SEAFOOD', 'VEGETABLE', 'GRAINS', 'PASTA', 'SEASONINGS', 'SAUCES', 'OILS', 'DRY'));
