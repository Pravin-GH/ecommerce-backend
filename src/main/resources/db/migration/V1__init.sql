CREATE TABLE `1_mapped_sc_instructors`
(
    id           BIGINT AUTO_INCREMENT NOT NULL,
    name         VARCHAR(255) NULL,
    email        VARCHAR(255) NULL,
    password     VARCHAR(255) NULL,
    company_name VARCHAR(255) NULL,
    experience DOUBLE NOT NULL,
    avg_rating DOUBLE NOT NULL,
    CONSTRAINT pk_1_mapped_sc_instructors PRIMARY KEY (id)
);

CREATE TABLE `1_mapped_sc_mentor`
(
    id           BIGINT AUTO_INCREMENT NOT NULL,
    name         VARCHAR(255) NULL,
    email        VARCHAR(255) NULL,
    password     VARCHAR(255) NULL,
    company_name VARCHAR(255) NULL,
    experience DOUBLE NOT NULL,
    avg_rating DOUBLE NOT NULL,
    CONSTRAINT pk_1_mapped_sc_mentor PRIMARY KEY (id)
);

CREATE TABLE `1_mapped_sc_ta`
(
    id                 BIGINT AUTO_INCREMENT NOT NULL,
    name               VARCHAR(255) NULL,
    email              VARCHAR(255) NULL,
    password           VARCHAR(255) NULL,
    number_of_sessions INT NOT NULL,
    avg_rating DOUBLE NOT NULL,
    CONSTRAINT pk_1_mapped_sc_ta PRIMARY KEY (id)
);

CREATE TABLE `2_jt_instructors`
(
    id             BIGINT NOT NULL,
    company_name   VARCHAR(255) NULL,
    expertise_area VARCHAR(255) NULL,
    experience DOUBLE NOT NULL,
    avg_rating DOUBLE NOT NULL,
    CONSTRAINT pk_2_jt_instructors PRIMARY KEY (id)
);

CREATE TABLE `2_jt_mentor`
(
    id           BIGINT NOT NULL,
    company_name VARCHAR(255) NULL,
    experience DOUBLE NOT NULL,
    avg_rating DOUBLE NOT NULL,
    CONSTRAINT pk_2_jt_mentor PRIMARY KEY (id)
);

CREATE TABLE `2_jt_ta`
(
    id                 BIGINT NOT NULL,
    number_of_sessions INT    NOT NULL,
    avg_rating DOUBLE NOT NULL,
    expertise_area     VARCHAR(255) NULL,
    CONSTRAINT pk_2_jt_ta PRIMARY KEY (id)
);

CREATE TABLE `2_jt_user`
(
    id       BIGINT AUTO_INCREMENT NOT NULL,
    name     VARCHAR(255) NULL,
    email    VARCHAR(255) NULL,
    password VARCHAR(255) NULL,
    CONSTRAINT pk_2_jt_user PRIMARY KEY (id)
);

CREATE TABLE `3_tpc_instructor`
(
    id           BIGINT NOT NULL,
    name         VARCHAR(255) NULL,
    email        VARCHAR(255) NULL,
    password     VARCHAR(255) NULL,
    company_name VARCHAR(255) NULL,
    experience DOUBLE NOT NULL,
    avg_rating DOUBLE NOT NULL,
    CONSTRAINT pk_3_tpc_instructor PRIMARY KEY (id)
);

CREATE TABLE `3_tpc_mentor`
(
    id           BIGINT NOT NULL,
    name         VARCHAR(255) NULL,
    email        VARCHAR(255) NULL,
    password     VARCHAR(255) NULL,
    company_name VARCHAR(255) NULL,
    experience DOUBLE NOT NULL,
    avg_rating DOUBLE NOT NULL,
    CONSTRAINT pk_3_tpc_mentor PRIMARY KEY (id)
);

CREATE TABLE `3_tpc_ta`
(
    id                 BIGINT NOT NULL,
    name               VARCHAR(255) NULL,
    email              VARCHAR(255) NULL,
    password           VARCHAR(255) NULL,
    number_of_sessions INT    NOT NULL,
    avg_rating DOUBLE NOT NULL,
    CONSTRAINT pk_3_tpc_ta PRIMARY KEY (id)
);

CREATE TABLE `3_tpc_user`
(
    id       BIGINT NOT NULL,
    name     VARCHAR(255) NULL,
    email    VARCHAR(255) NULL,
    password VARCHAR(255) NULL,
    CONSTRAINT pk_3_tpc_user PRIMARY KEY (id)
);

CREATE TABLE `4_st_user`
(
    id                 BIGINT AUTO_INCREMENT NOT NULL,
    user_type          INT NULL,
    name               VARCHAR(255) NULL,
    email              VARCHAR(255) NULL,
    password           VARCHAR(255) NULL,
    company_name       VARCHAR(255) NULL,
    experience DOUBLE NOT NULL,
    avg_rating DOUBLE NOT NULL,
    number_of_sessions INT NOT NULL,
    CONSTRAINT pk_4_st_user PRIMARY KEY (id)
);

CREATE TABLE categories
(
    id            BIGINT       NOT NULL,
    created_at    BIGINT NULL,
    updated_at    BIGINT       NOT NULL,
    category_name VARCHAR(255) NOT NULL,
    `description` VARCHAR(255) NULL,
    CONSTRAINT pk_categories PRIMARY KEY (id)
);

CREATE TABLE products
(
    id            BIGINT NOT NULL,
    created_at    BIGINT NULL,
    updated_at    BIGINT NOT NULL,
    title         VARCHAR(255) NULL,
    `description` VARCHAR(255) NULL,
    price DOUBLE NULL,
    image_url     VARCHAR(255) NULL,
    category_id   BIGINT NOT NULL,
    CONSTRAINT pk_products PRIMARY KEY (id)
);

ALTER TABLE categories
    ADD CONSTRAINT uc_categories_categoryname UNIQUE (category_name);

ALTER TABLE `2_jt_instructors`
    ADD CONSTRAINT FK_2_JT_INSTRUCTORS_ON_ID FOREIGN KEY (id) REFERENCES `2_jt_user` (id);

ALTER TABLE `2_jt_mentor`
    ADD CONSTRAINT FK_2_JT_MENTOR_ON_ID FOREIGN KEY (id) REFERENCES `2_jt_user` (id);

ALTER TABLE `2_jt_ta`
    ADD CONSTRAINT FK_2_JT_TA_ON_ID FOREIGN KEY (id) REFERENCES `2_jt_user` (id);

ALTER TABLE products
    ADD CONSTRAINT FK_PRODUCTS_ON_CATEGORY FOREIGN KEY (category_id) REFERENCES categories (id);