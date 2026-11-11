CREATE TABLE default_products
(
    name     VARCHAR(30) PRIMARY KEY,
    category VARCHAR(20) NOT NULL,
    CONSTRAINT chk_default_product_category
        CHECK (category IN ('PROTEIN', 'SEAFOOD', 'VEGETABLE', 'GRAINS', 'PASTA', 'SEASONINGS', 'SAUCES', 'OILS', 'DRY'))
);

INSERT INTO default_products (name, category) VALUES
    ('Carne', 'PROTEIN'),
    ('Frango', 'PROTEIN'),
    ('Prego', 'PROTEIN'),
    ('Atum', 'SEAFOOD'),
    ('Camarão', 'SEAFOOD'),
    ('Carpaccio de salmão', 'SEAFOOD'),
    ('Carpaccio de tilápia', 'SEAFOOD'),
    ('Ceviche', 'SEAFOOD'),
    ('Califórnia', 'SEAFOOD'),
    ('Filadélfia', 'SEAFOOD'),
    ('Hot roll', 'SEAFOOD'),
    ('Joy', 'SEAFOOD'),
    ('Kani', 'SEAFOOD'),
    ('Lula', 'SEAFOOD'),
    ('Ovas', 'SEAFOOD'),
    ('Pele', 'SEAFOOD'),
    ('Polpa de salmão', 'SEAFOOD'),
    ('Polvo', 'SEAFOOD'),
    ('Salmão', 'SEAFOOD'),
    ('Salmão grelhado', 'SEAFOOD'),
    ('Skin', 'SEAFOOD'),
    ('Sushi', 'SEAFOOD'),
    ('Sushi vitrine', 'SEAFOOD'),
    ('Tartar', 'SEAFOOD'),
    ('Tilápia', 'SEAFOOD'),
    ('Aipim', 'VEGETABLE'),
    ('Abacaxi', 'VEGETABLE'),
    ('Alface', 'VEGETABLE'),
    ('Alho', 'VEGETABLE'),
    ('Batata', 'VEGETABLE'),
    ('Brócolis', 'VEGETABLE'),
    ('Cebola roxa', 'VEGETABLE'),
    ('Cebolinha', 'VEGETABLE'),
    ('Cenoura', 'VEGETABLE'),
    ('Cenoura ralada', 'VEGETABLE'),
    ('Chuchu', 'VEGETABLE'),
    ('Chuchu ralado', 'VEGETABLE'),
    ('Couve', 'VEGETABLE'),
    ('Edamame', 'VEGETABLE'),
    ('Kiwi', 'VEGETABLE'),
    ('Legumes', 'VEGETABLE'),
    ('Limão', 'VEGETABLE'),
    ('Limão siciliano', 'VEGETABLE'),
    ('Manga', 'VEGETABLE'),
    ('Pepino', 'VEGETABLE'),
    ('Shimeji', 'VEGETABLE'),
    ('Sunomono', 'VEGETABLE'),
    ('Tomate cereja', 'VEGETABLE'),
    ('Wakame', 'VEGETABLE'),
    ('Açúcar', 'GRAINS'),
    ('Arroz', 'GRAINS'),
    ('Café', 'GRAINS'),
    ('Farinha panko', 'GRAINS'),
    ('Feijão', 'GRAINS'),
    ('Gohan', 'GRAINS'),
    ('Maisena', 'GRAINS'),
    ('Shari', 'GRAINS'),
    ('Geleia de goiaba', 'SAUCES'),
    ('Geleia de maracujá', 'SAUCES'),
    ('Geleia de morango', 'SAUCES'),
    ('Geleia de pimenta', 'SAUCES'),
    ('Maionese', 'SAUCES'),
    ('Molho de guioza', 'SAUCES'),
    ('Molho de harumaki', 'SAUCES'),
    ('Molho de manga', 'SAUCES'),
    ('Molho de maracujá', 'SAUCES'),
    ('Molho do chefe', 'SAUCES'),
    ('Molho ponzu', 'SAUCES'),
    ('Molho tarê', 'SAUCES'),
    ('Molho verde', 'SAUCES'),
    ('Shoyu', 'SAUCES'),
    ('Guioza', 'PASTA'),
    ('Harumaki', 'PASTA'),
    ('Ajinomoto', 'SEASONINGS'),
    ('Alho frito', 'SEASONINGS'),
    ('Corante', 'SEASONINGS'),
    ('Flor de sal', 'SEASONINGS'),
    ('Gengibre', 'SEASONINGS'),
    ('Gergelim', 'SEASONINGS'),
    ('Hondashi', 'SEASONINGS'),
    ('Sal', 'SEASONINGS'),
    ('Temperos', 'SEASONINGS'),
    ('Wasabi', 'SEASONINGS'),
    ('Azeite', 'OILS'),
    ('Amêndoas', 'DRY'),
    ('Amendoim', 'DRY'),
    ('Batata chips', 'DRY'),
    ('Batata crispy', 'DRY'),
    ('Castanha', 'DRY'),
    ('Cebola crispy', 'DRY'),
    ('Doritos', 'DRY'),
    ('Buble', 'DRY'),
    ('Casquinha', 'DRY'),
    ('Nori', 'DRY');

INSERT INTO products (id, name, restaurant_id, category, active, created_at, updated_at)
SELECT gen_random_uuid(), catalog.name, restaurant.id, catalog.category, TRUE, NOW(), NOW()
FROM restaurants restaurant
CROSS JOIN default_products catalog
WHERE restaurant.active IS TRUE
  AND NOT EXISTS (
      SELECT 1
      FROM products existing
      WHERE existing.restaurant_id = restaurant.id
        AND (
            BTRIM(existing.name) = catalog.name
            OR (catalog.name = 'Gohan' AND BTRIM(existing.name) = 'Goran')
        )
  )
ON CONFLICT (name, restaurant_id) DO NOTHING;
