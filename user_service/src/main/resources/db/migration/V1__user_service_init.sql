CREATE TABLE mtm_users_roles
(
    role_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL
);

CREATE TABLE roles
(
    id               BIGINT AUTO_INCREMENT NOT NULL,
    created_at       BIGINT NULL,
    updated_at       BIGINT NULL,
    role_name        VARCHAR(255) NOT NULL,
    role_description VARCHAR(255) NULL,
    is_active        BIT(1) NULL,
    CONSTRAINT pk_roles PRIMARY KEY (id)
);

CREATE TABLE user_session
(
    id         BIGINT AUTO_INCREMENT NOT NULL,
    created_at BIGINT NULL,
    updated_at BIGINT NULL,
    token      VARCHAR(255) NOT NULL,
    valid_by   BIGINT       NOT NULL,
    user_id    BIGINT       NOT NULL,
    email      VARCHAR(255) NOT NULL,
    is_active  BIT(1) NULL,
    CONSTRAINT pk_user_session PRIMARY KEY (id)
);

CREATE TABLE user_status
(
    id            BIGINT AUTO_INCREMENT NOT NULL,
    created_at    BIGINT NULL,
    updated_at    BIGINT NULL,
    status        VARCHAR(255) NOT NULL,
    `description` VARCHAR(255) NULL,
    role_type_id  BIGINT       NOT NULL,
    CONSTRAINT pk_user_status PRIMARY KEY (id)
);

CREATE TABLE users
(
    id           BIGINT AUTO_INCREMENT NOT NULL,
    created_at   BIGINT NULL,
    updated_at   BIGINT NULL,
    title        VARCHAR(255) NOT NULL,
    first_name   VARCHAR(255) NOT NULL,
    last_name    VARCHAR(255) NULL,
    address      VARCHAR(255) NULL,
    city         VARCHAR(255) NULL,
    state        VARCHAR(255) NULL,
    zip_code     VARCHAR(255) NULL,
    phone        VARCHAR(255) NOT NULL,
    email        VARCHAR(255) NOT NULL,
    password     VARCHAR(255) NOT NULL,
    is_active    BIT(1) NULL,
    is_verified  BIT(1) NULL,
    user_type_id BIGINT NULL,
    CONSTRAINT pk_users PRIMARY KEY (id)
);

ALTER TABLE roles
    ADD CONSTRAINT uc_roles_rolename UNIQUE (role_name);

ALTER TABLE user_session
    ADD CONSTRAINT uc_user_session_token UNIQUE (token);

ALTER TABLE user_status
    ADD CONSTRAINT uc_user_status_status UNIQUE (status);

ALTER TABLE users
    ADD CONSTRAINT uc_users_email UNIQUE (email);

ALTER TABLE users
    ADD CONSTRAINT FK_USERS_ON_USERTYPE FOREIGN KEY (user_type_id) REFERENCES user_status (id);

ALTER TABLE user_status
    ADD CONSTRAINT FK_USER_STATUS_ON_ROLETYPE FOREIGN KEY (role_type_id) REFERENCES roles (id);

ALTER TABLE mtm_users_roles
    ADD CONSTRAINT fk_mtmuserol_on_role FOREIGN KEY (role_id) REFERENCES roles (id);

ALTER TABLE mtm_users_roles
    ADD CONSTRAINT fk_mtmuserol_on_user FOREIGN KEY (user_id) REFERENCES users (id);