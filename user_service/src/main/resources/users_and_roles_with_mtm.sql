show tables;
desc roles;

select * from users;
select * from roles;
select * from mtm_users_roles;
select * from user_session;
select * from user_status;
select * from flyway_schema_history;

SHOW COLUMNS FROM users;


INSERT INTO roles(id, role_name, role_description, created_at, updated_at, is_active)
VALUES
    (1, 'CUSTOMER', 'Customer role', NOW(), NOW(), 1),
    (2, 'ADMIN', 'Admin role', NOW(), NOW(), 1),
    (3, 'DEL_PARTNER', 'Delivery partner role', NOW(), NOW(), 1);


INSERT INTO users(id, title, first_name, last_name, address, city, state, zip_code, phone, email, password, is_active, is_verified)
VALUES
    (1001, 'Mr', 'FirstName', 'LastName', 'Address', 'City', 'State', '12345', '12345', '1@abc.com', 'password', 1,
     1),
    (1002, 'Mr', 'FirstName', 'LastName', 'Address', 'City', 'State', '12345', '12345', '2@abc.com', 'password', 1,
     1),
    (1003, 'Mr', 'FirstName', 'LastName', 'Address', 'City', 'State', '12345', '12345', '3@abc.com', 'password', 1,
     1),
    (1004, 'Mr', 'FirstName', 'LastName', 'Address', 'City', 'State', '12345', '12345', '4@abc.com', 'password', 1,
     1),
    (1005, 'Mr', 'FirstName', 'LastName', 'Address', 'City', 'State', '12345', '12345', '5@abc.com', 'password', 1,
     1),
    (1006, 'Mr', 'FirstName', 'LastName', 'Address', 'City', 'State', '12345', '12345', '6@abc.com', 'password', 1,
     1),
    (1007, 'Mr', 'FirstName', 'LastName', 'Address', 'City', 'State', '12345', '12345', '7@abc.com', 'password', 1,
     1),
    (1008, 'Mr', 'FirstName', 'LastName', 'Address', 'City', 'State', '12345', '12345', '8@abc.com', 'password', 1,
     1),
    (1009, 'Mr', 'FirstName', 'LastName', 'Address', 'City', 'State', '12345', '12345', '9@abc.com', 'password', 1,
     1),
    (1010, 'Mr', 'FirstName', 'LastName', 'Address', 'City', 'State', '12345', '12345', '10@abc.com', 'password', 1,
     1),
    (1011, 'Mr', 'FirstName', 'LastName', 'Address', 'City', 'State', '12345', '12345', '11@abc.com', 'password', 1,
     1),
    (1012, 'Mr', 'FirstName', 'LastName', 'Address', 'City', 'State', '12345', '12345', '12@abc.com', 'password', 1,
     1)

