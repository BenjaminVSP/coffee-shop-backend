CREATE TABLE menu_category (
    id          BIGINT NOT NULL AUTO_INCREMENT COMMENT 'PK',
    code        VARCHAR(64) NOT NULL COMMENT 'Public category ID, e.g. beverages',
    name        VARCHAR(100) NOT NULL COMMENT 'Category name',
    deleted     TINYINT NOT NULL DEFAULT 0 COMMENT 'Logical deletion: 0 = not deleted, 1 = deleted',
    created_at  DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT 'Created time',
    updated_at  DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
                ON UPDATE CURRENT_TIMESTAMP(6) COMMENT 'Last updated time',

    PRIMARY KEY (id),
    UNIQUE KEY uk_menu_category_code (code)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci
  COMMENT = 'Menu categories';

CREATE TABLE menu_item (
    id          BIGINT NOT NULL AUTO_INCREMENT COMMENT 'PK',
    code        VARCHAR(64) NOT NULL COMMENT 'Public item ID, e.g. cappuccino',
    category_id BIGINT NOT NULL COMMENT 'Internal primary key of the category',
    name        VARCHAR(120) NOT NULL COMMENT 'Item name',
    price_minor BIGINT NOT NULL COMMENT 'Current unit price in integer minor units',
    enabled     BOOLEAN NOT NULL DEFAULT TRUE COMMENT 'Sales enabled; availability also depends on stock',
    deleted     TINYINT NOT NULL DEFAULT 0 COMMENT 'Logical deletion: 0 = not deleted, 1 = deleted',
    created_at  DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT 'Created time',
    updated_at  DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
                ON UPDATE CURRENT_TIMESTAMP(6) COMMENT 'Last updated time',

    PRIMARY KEY (id),
    UNIQUE KEY uk_menu_item_code (code),
    KEY ix_menu_item_category_id (category_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci
  COMMENT = 'Menu items';

CREATE TABLE menu_item_stock (
    id              BIGINT NOT NULL AUTO_INCREMENT COMMENT 'PK',
    item_id         BIGINT NOT NULL COMMENT 'Internal primary key of the item',
    available_stock INT NOT NULL DEFAULT 0 COMMENT 'Current stock; order creation does not reserve or deduct stock',
    deleted         TINYINT NOT NULL DEFAULT 0 COMMENT 'Logical deletion: 0 = not deleted, 1 = deleted',
    created_at      DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT 'Created time',
    updated_at      DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
                    ON UPDATE CURRENT_TIMESTAMP(6) COMMENT 'Last updated time',

    PRIMARY KEY (id),
    UNIQUE KEY uk_menu_item_stock_item_id (item_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci
  COMMENT = 'At most one stock row per item; create it together with the item';

CREATE TABLE combo_offer (
    id                 BIGINT NOT NULL AUTO_INCREMENT COMMENT 'PK',
    code               VARCHAR(64) NOT NULL COMMENT 'Public offer ID, e.g. coffee-pastry',
    name               VARCHAR(120) NOT NULL COMMENT 'Offer name',
    first_item_id      BIGINT NOT NULL COMMENT 'Internal primary key of the first item',
    second_item_id     BIGINT NOT NULL COMMENT 'Internal primary key of the second item',
    bundle_price_minor BIGINT NOT NULL COMMENT 'Fixed total price for the item pair, not a discount amount',
    active             TINYINT NOT NULL DEFAULT 1 COMMENT 'Offer status: 0 = inactive, 1 = active',
    deleted            TINYINT NOT NULL DEFAULT 0 COMMENT 'Logical deletion: 0 = not deleted, 1 = deleted',
    created_at         DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT 'Created time',
    updated_at         DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
                       ON UPDATE CURRENT_TIMESTAMP(6) COMMENT 'Last updated time',

    PRIMARY KEY (id),
    KEY ix_combo_offer_first_item_id (first_item_id),
    KEY ix_combo_offer_second_item_id (second_item_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci
  COMMENT = 'Fixed-price bundle offer for two distinct items';
