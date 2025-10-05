CREATE TABLE cities
(
    id         BIGINT AUTO_INCREMENT NOT NULL,
    created_at BIGINT                NULL,
    updated_at BIGINT                NULL,
    city_name  VARCHAR(150)          NOT NULL,
    state_id   BIGINT                NOT NULL,
    CONSTRAINT pk_cities PRIMARY KEY (id)
);

CREATE TABLE countries
(
    id               BIGINT AUTO_INCREMENT NOT NULL,
    created_at       BIGINT                NULL,
    updated_at       BIGINT                NULL,
    country_code     VARCHAR(3)            NOT NULL,
    country_name     VARCHAR(120)          NOT NULL,
    country_language VARCHAR(255)          NULL,
    currency         VARCHAR(3)            NOT NULL,
    currency_symbol  VARCHAR(8)            NULL,
    continent        VARCHAR(255)          NULL,
    iso2             VARCHAR(255)          NULL,
    iso3             VARCHAR(3)            NULL,
    numeric_code     INT                   NULL,
    phone_code       INT                   NULL,
    time_zone_id     BIGINT                NULL,
    CONSTRAINT pk_countries PRIMARY KEY (id)
);

CREATE TABLE pin_codes
(
    id         BIGINT AUTO_INCREMENT NOT NULL,
    created_at BIGINT                NULL,
    updated_at BIGINT                NULL,
    code       VARCHAR(16)           NOT NULL,
    area       VARCHAR(150)          NULL,
    city_id    BIGINT                NOT NULL,
    CONSTRAINT pk_pin_codes PRIMARY KEY (id)
);

CREATE TABLE roles
(
    id               BIGINT AUTO_INCREMENT NOT NULL,
    created_at       BIGINT                NULL,
    updated_at       BIGINT                NULL,
    role_name        VARCHAR(255)          NOT NULL,
    role_description VARCHAR(255)          NULL,
    is_active        BIT(1)                NULL,
    CONSTRAINT pk_roles PRIMARY KEY (id)
);

CREATE TABLE states
(
    id         BIGINT AUTO_INCREMENT NOT NULL,
    created_at BIGINT                NULL,
    updated_at BIGINT                NULL,
    state_name VARCHAR(120)          NOT NULL,
    state_code VARCHAR(16)           NULL,
    iso_code   VARCHAR(16)           NULL,
    country_id BIGINT                NOT NULL,
    CONSTRAINT pk_states PRIMARY KEY (id)
);

CREATE TABLE time_zone
(
    id             BIGINT AUTO_INCREMENT NOT NULL,
    created_at     BIGINT                NULL,
    updated_at     BIGINT                NULL,
    zone_id        VARCHAR(64)           NOT NULL,
    display_name   VARCHAR(128)          NULL,
    utc_offset     VARCHAR(6)            NULL,
    offset_minutes INT                   NULL,
    observes_dst   BIT(1)                NULL,
    CONSTRAINT pk_timezone PRIMARY KEY (id)
);

CREATE TABLE user_addresses
(
    id           BIGINT AUTO_INCREMENT NOT NULL,
    created_at   BIGINT                NULL,
    updated_at   BIGINT                NULL,
    name         VARCHAR(100)          NOT NULL,
    phone        VARCHAR(20)           NOT NULL,
    line1        VARCHAR(255)          NOT NULL,
    line2        VARCHAR(255)          NULL,
    city_id      BIGINT                NOT NULL,
    state_id     BIGINT                NOT NULL,
    pin_code_id  BIGINT                NOT NULL,
    country_id   BIGINT                NOT NULL,
    landmark     VARCHAR(255)          NULL,
    address_type VARCHAR(20)           NOT NULL,
    user_id      BIGINT                NOT NULL,
    CONSTRAINT pk_user_addresses PRIMARY KEY (id)
);

CREATE TABLE user_roles
(
    role_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL
);

CREATE TABLE user_session
(
    id         BIGINT AUTO_INCREMENT NOT NULL,
    created_at BIGINT                NULL,
    updated_at BIGINT                NULL,
    token      VARCHAR(255)          NOT NULL,
    valid_by   BIGINT                NOT NULL,
    user_id    BIGINT                NOT NULL,
    is_active  BIT(1)                NOT NULL,
    email      VARCHAR(300)          NOT NULL,
    CONSTRAINT pk_user_session PRIMARY KEY (id)
);

CREATE TABLE user_status
(
    id            BIGINT AUTO_INCREMENT NOT NULL,
    created_at    BIGINT                NULL,
    updated_at    BIGINT                NULL,
    status        VARCHAR(255)          NOT NULL,
    `description` VARCHAR(255)          NULL,
    role_type_id  BIGINT                NOT NULL,
    CONSTRAINT pk_user_status PRIMARY KEY (id)
);

CREATE TABLE users
(
    id           BIGINT AUTO_INCREMENT NOT NULL,
    created_at   BIGINT                NULL,
    updated_at   BIGINT                NULL,
    title        VARCHAR(255)          NOT NULL,
    first_name   VARCHAR(255)          NOT NULL,
    last_name    VARCHAR(255)          NULL,
    phone        VARCHAR(255)          NOT NULL,
    profession   VARCHAR(255)          NULL,
    email        VARCHAR(255)          NOT NULL,
    password     VARCHAR(255)          NOT NULL,
    is_active    BIT(1)                NULL,
    is_verified  BIT(1)                NULL,
    user_type_id BIGINT                NULL,
    CONSTRAINT pk_users PRIMARY KEY (id)
);

ALTER TABLE roles
    ADD CONSTRAINT uc_roles_rolename UNIQUE (role_name);

ALTER TABLE time_zone
    ADD CONSTRAINT uc_timezone_zoneid UNIQUE (zone_id);

ALTER TABLE user_addresses
    ADD CONSTRAINT uc_user_addresses_user UNIQUE (user_id);

ALTER TABLE user_session
    ADD CONSTRAINT uc_user_session_token UNIQUE (token);

ALTER TABLE user_status
    ADD CONSTRAINT uc_user_status_status UNIQUE (status);

ALTER TABLE users
    ADD CONSTRAINT uc_users_email UNIQUE (email);

ALTER TABLE cities
    ADD CONSTRAINT uk_cities_state_name UNIQUE (state_id, city_name);

ALTER TABLE countries
    ADD CONSTRAINT uk_countries_code UNIQUE (country_code);

ALTER TABLE countries
    ADD CONSTRAINT uk_countries_iso2 UNIQUE (iso2);

ALTER TABLE countries
    ADD CONSTRAINT uk_countries_iso3 UNIQUE (iso3);

ALTER TABLE countries
    ADD CONSTRAINT uk_countries_numeric UNIQUE (numeric_code);

ALTER TABLE pin_codes
    ADD CONSTRAINT uk_pincode_code UNIQUE (code);

ALTER TABLE states
    ADD CONSTRAINT uk_states_country_code UNIQUE (country_id, state_code);

ALTER TABLE states
    ADD CONSTRAINT uk_states_country_name UNIQUE (country_id, state_name);

CREATE INDEX idx_cities_name ON cities (city_name);

CREATE INDEX idx_countries_name ON countries (country_name);

CREATE INDEX idx_countries_phone_code ON countries (phone_code);

CREATE INDEX idx_pincode_code ON pin_codes (code);

CREATE INDEX idx_states_name ON states (state_name);

ALTER TABLE cities
    ADD CONSTRAINT FK_CITIES_ON_STATE FOREIGN KEY (state_id) REFERENCES states (id);

CREATE INDEX idx_cities_state ON cities (state_id);

ALTER TABLE countries
    ADD CONSTRAINT FK_COUNTRIES_ON_TIME_ZONE FOREIGN KEY (time_zone_id) REFERENCES time_zone (id);

ALTER TABLE pin_codes
    ADD CONSTRAINT FK_PIN_CODES_ON_CITY FOREIGN KEY (city_id) REFERENCES cities (id);

CREATE INDEX idx_pincode_city ON pin_codes (city_id);

ALTER TABLE states
    ADD CONSTRAINT FK_STATES_ON_COUNTRY FOREIGN KEY (country_id) REFERENCES countries (id);

CREATE INDEX idx_states_country ON states (country_id);

ALTER TABLE users
    ADD CONSTRAINT FK_USERS_ON_USERTYPE FOREIGN KEY (user_type_id) REFERENCES user_status (id);

ALTER TABLE user_addresses
    ADD CONSTRAINT FK_USER_ADDRESSES_ON_CITY FOREIGN KEY (city_id) REFERENCES cities (id);

ALTER TABLE user_addresses
    ADD CONSTRAINT FK_USER_ADDRESSES_ON_COUNTRY FOREIGN KEY (country_id) REFERENCES countries (id);

ALTER TABLE user_addresses
    ADD CONSTRAINT FK_USER_ADDRESSES_ON_PIN_CODE FOREIGN KEY (pin_code_id) REFERENCES pin_codes (id);

ALTER TABLE user_addresses
    ADD CONSTRAINT FK_USER_ADDRESSES_ON_STATE FOREIGN KEY (state_id) REFERENCES states (id);

ALTER TABLE user_addresses
    ADD CONSTRAINT FK_USER_ADDRESSES_ON_USER FOREIGN KEY (user_id) REFERENCES users (id);

ALTER TABLE user_status
    ADD CONSTRAINT FK_USER_STATUS_ON_ROLETYPE FOREIGN KEY (role_type_id) REFERENCES roles (id);

ALTER TABLE user_roles
    ADD CONSTRAINT fk_userol_on_role FOREIGN KEY (role_id) REFERENCES roles (id);

ALTER TABLE user_roles
    ADD CONSTRAINT fk_userol_on_user FOREIGN KEY (user_id) REFERENCES users (id);