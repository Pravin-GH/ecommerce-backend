CREATE TABLE categories
(
    id            BIGINT       NOT NULL,
    created_at    BIGINT       NULL,
    updated_at    BIGINT       NOT NULL,
    category_name VARCHAR(255) NOT NULL,
    `description` VARCHAR(255) NULL,
    category_type VARCHAR(255) NULL,
    CONSTRAINT pk_categories PRIMARY KEY (id)
);

CREATE TABLE product
(
    id            BIGINT        NOT NULL,
    created_at    BIGINT        NULL,
    updated_at    BIGINT        NOT NULL,
    title         VARCHAR(255)  NULL,
    `description` VARCHAR(1000) NULL,
    price         DOUBLE        NULL,
    image_url     VARCHAR(1000) NULL,
    category_id   BIGINT        NOT NULL,
    CONSTRAINT pk_product PRIMARY KEY (id)
);

ALTER TABLE categories
    ADD CONSTRAINT uc_categories_categoryname UNIQUE (category_name);

ALTER TABLE product
    ADD CONSTRAINT FK_PRODUCT_ON_CATEGORY FOREIGN KEY (category_id) REFERENCES categories (id);