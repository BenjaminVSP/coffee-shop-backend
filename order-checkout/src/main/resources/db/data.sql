START TRANSACTION;

INSERT INTO menu_category (code, name, deleted)
VALUES
    ('beverages', 'Beverages', 0),
    ('bakery', 'Bakery', 0);

INSERT INTO menu_item (code, category_id, name, price_minor, enabled, deleted)
VALUES
    ('cappuccino', (SELECT id FROM menu_category WHERE code = 'beverages' AND deleted = 0), 'Cappuccino', 450, TRUE, 0),
    ('croissant', (SELECT id FROM menu_category WHERE code = 'bakery' AND deleted = 0), 'Croissant', 350, TRUE, 0),
    ('cookie', (SELECT id FROM menu_category WHERE code = 'bakery' AND deleted = 0), 'Cookie', 250, TRUE, 0);

INSERT INTO menu_item_stock (item_id, available_stock, deleted)
VALUES
    ((SELECT id FROM menu_item WHERE code = 'cappuccino' AND deleted = 0), 10, 0),
    ((SELECT id FROM menu_item WHERE code = 'croissant' AND deleted = 0), 8, 0),
    ((SELECT id FROM menu_item WHERE code = 'cookie' AND deleted = 0), 12, 0);

INSERT INTO combo_offer (
    code, name, first_item_id, second_item_id, bundle_price_minor, active, deleted
)
VALUES (
    'coffee-pastry',
    'Coffee and pastry',
    (SELECT id FROM menu_item WHERE code = 'cappuccino' AND deleted = 0 AND enabled = TRUE),
    (SELECT id FROM menu_item WHERE code = 'croissant' AND deleted = 0 AND enabled = TRUE),
    700,
    1,
    0
);

COMMIT;
