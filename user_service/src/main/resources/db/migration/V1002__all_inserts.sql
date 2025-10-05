INSERT INTO user_service_db.time_zone (id, created_at, updated_at, display_name, observes_dst, offset_minutes, utc_offset, zone_id) VALUES (1, null, null, 'India Standard Time', false, 330, '+05:30', 'Asia/Kolkata');
INSERT INTO user_service_db.time_zone (id, created_at, updated_at, display_name, observes_dst, offset_minutes, utc_offset, zone_id) VALUES (2, null, null, 'Eastern Time', true, -300, '-05:00', 'America/New_York');
INSERT INTO user_service_db.time_zone (id, created_at, updated_at, display_name, observes_dst, offset_minutes, utc_offset, zone_id) VALUES (3, null, null, 'Greenwich Mean Time', true, 0, '+00:00', 'Europe/London');


SET @max_id = (SELECT MAX(id) FROM user_service_db.time_zone);
SET @next_id = IFNULL(@max_id, 0) + 1;
SET @sql = CONCAT('ALTER TABLE user_service_db.time_zone AUTO_INCREMENT = ', @next_id);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;


INSERT INTO user_service_db.countries (id, created_at, updated_at, continent, country_code, country_language, country_name, currency, currency_symbol, iso2, iso3, numeric_code, phone_code, time_zone_id) VALUES (1, null, null, 'Asia', 'IN', 'HINDI', 'India', 'INR', '₹', 'IN', 'IND', 356, 91, 1);
INSERT INTO user_service_db.countries (id, created_at, updated_at, continent, country_code, country_language, country_name, currency, currency_symbol, iso2, iso3, numeric_code, phone_code, time_zone_id) VALUES (2, null, null, 'Europe', 'GB', 'ENGLISH', 'United Kingdom', 'GBP', '£', 'GB', 'GBR', 826, 44, 3);
INSERT INTO user_service_db.countries (id, created_at, updated_at, continent, country_code, country_language, country_name, currency, currency_symbol, iso2, iso3, numeric_code, phone_code, time_zone_id) VALUES (3, null, null, 'North America', 'US', 'ENGLISH', 'United States', 'USD', '$', 'US', 'USA', 840, 1, 2);

SET @max_id = (SELECT MAX(id) FROM user_service_db.countries);
SET @next_id = IFNULL(@max_id, 0) + 1;
SET @sql = CONCAT('ALTER TABLE user_service_db.countries AUTO_INCREMENT = ', @next_id);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;


INSERT INTO user_service_db.states (id, created_at, updated_at, iso_code, state_code, country_id, state_name) VALUES (1, null, null, 'IN-AP', 'AP', 1, 'Andhra Pradesh');
INSERT INTO user_service_db.states (id, created_at, updated_at, iso_code, state_code, country_id, state_name) VALUES (38, null, null, 'US-IL', 'CA', 3, 'Illinois');
INSERT INTO user_service_db.states (id, created_at, updated_at, iso_code, state_code, country_id, state_name) VALUES (54, null, null, 'IN-AR', 'AR', 1, 'Arunachal Pradesh');
INSERT INTO user_service_db.states (id, created_at, updated_at, iso_code, state_code, country_id, state_name) VALUES (55, null, null, 'IN-AS', 'AS', 1, 'Assam');
INSERT INTO user_service_db.states (id, created_at, updated_at, iso_code, state_code, country_id, state_name) VALUES (56, null, null, 'IN-BR', 'BR', 1, 'Bihar');
INSERT INTO user_service_db.states (id, created_at, updated_at, iso_code, state_code, country_id, state_name) VALUES (57, null, null, 'IN-CT', 'CT', 1, 'Chhattisgarh');
INSERT INTO user_service_db.states (id, created_at, updated_at, iso_code, state_code, country_id, state_name) VALUES (58, null, null, 'IN-GA', 'GA', 1, 'Goa');
INSERT INTO user_service_db.states (id, created_at, updated_at, iso_code, state_code, country_id, state_name) VALUES (59, null, null, 'IN-GJ', 'GJ', 1, 'Gujarat');
INSERT INTO user_service_db.states (id, created_at, updated_at, iso_code, state_code, country_id, state_name) VALUES (60, null, null, 'IN-HR', 'HR', 1, 'Haryana');
INSERT INTO user_service_db.states (id, created_at, updated_at, iso_code, state_code, country_id, state_name) VALUES (61, null, null, 'IN-HP', 'HP', 1, 'Himachal Pradesh');
INSERT INTO user_service_db.states (id, created_at, updated_at, iso_code, state_code, country_id, state_name) VALUES (62, null, null, 'IN-JH', 'JH', 1, 'Jharkhand');
INSERT INTO user_service_db.states (id, created_at, updated_at, iso_code, state_code, country_id, state_name) VALUES (63, null, null, 'IN-KA', 'KA', 1, 'Karnataka');
INSERT INTO user_service_db.states (id, created_at, updated_at, iso_code, state_code, country_id, state_name) VALUES (64, null, null, 'IN-KL', 'KL', 1, 'Kerala');
INSERT INTO user_service_db.states (id, created_at, updated_at, iso_code, state_code, country_id, state_name) VALUES (65, null, null, 'IN-MP', 'MP', 1, 'Madhya Pradesh');
INSERT INTO user_service_db.states (id, created_at, updated_at, iso_code, state_code, country_id, state_name) VALUES (66, null, null, 'IN-MH', 'MH', 1, 'Maharashtra');
INSERT INTO user_service_db.states (id, created_at, updated_at, iso_code, state_code, country_id, state_name) VALUES (67, null, null, 'IN-MN', 'MN', 1, 'Manipur');
INSERT INTO user_service_db.states (id, created_at, updated_at, iso_code, state_code, country_id, state_name) VALUES (68, null, null, 'IN-ML', 'ML', 1, 'Meghalaya');
INSERT INTO user_service_db.states (id, created_at, updated_at, iso_code, state_code, country_id, state_name) VALUES (69, null, null, 'IN-MZ', 'MZ', 1, 'Mizoram');
INSERT INTO user_service_db.states (id, created_at, updated_at, iso_code, state_code, country_id, state_name) VALUES (70, null, null, 'IN-NL', 'NL', 1, 'Nagaland');
INSERT INTO user_service_db.states (id, created_at, updated_at, iso_code, state_code, country_id, state_name) VALUES (71, null, null, 'IN-OD', 'OD', 1, 'Odisha');
INSERT INTO user_service_db.states (id, created_at, updated_at, iso_code, state_code, country_id, state_name) VALUES (72, null, null, 'IN-PB', 'PB', 1, 'Punjab');
INSERT INTO user_service_db.states (id, created_at, updated_at, iso_code, state_code, country_id, state_name) VALUES (73, null, null, 'IN-RJ', 'RJ', 1, 'Rajasthan');
INSERT INTO user_service_db.states (id, created_at, updated_at, iso_code, state_code, country_id, state_name) VALUES (74, null, null, 'IN-SK', 'SK', 1, 'Sikkim');
INSERT INTO user_service_db.states (id, created_at, updated_at, iso_code, state_code, country_id, state_name) VALUES (75, null, null, 'IN-TN', 'TN', 1, 'Tamil Nadu');
INSERT INTO user_service_db.states (id, created_at, updated_at, iso_code, state_code, country_id, state_name) VALUES (76, null, null, 'IN-TG', 'TG', 1, 'Telangana');
INSERT INTO user_service_db.states (id, created_at, updated_at, iso_code, state_code, country_id, state_name) VALUES (77, null, null, 'IN-TR', 'TR', 1, 'Tripura');
INSERT INTO user_service_db.states (id, created_at, updated_at, iso_code, state_code, country_id, state_name) VALUES (78, null, null, 'IN-UP', 'UP', 1, 'Uttar Pradesh');
INSERT INTO user_service_db.states (id, created_at, updated_at, iso_code, state_code, country_id, state_name) VALUES (79, null, null, 'IN-UT', 'UT', 1, 'Uttarakhand');
INSERT INTO user_service_db.states (id, created_at, updated_at, iso_code, state_code, country_id, state_name) VALUES (80, null, null, 'IN-WB', 'WB', 1, 'West Bengal');
INSERT INTO user_service_db.states (id, created_at, updated_at, iso_code, state_code, country_id, state_name) VALUES (81, null, null, 'IN-AN', 'AN', 1, 'Andaman and Nicobar Islands');
INSERT INTO user_service_db.states (id, created_at, updated_at, iso_code, state_code, country_id, state_name) VALUES (82, null, null, 'IN-CH', 'CH', 1, 'Chandigarh');
INSERT INTO user_service_db.states (id, created_at, updated_at, iso_code, state_code, country_id, state_name) VALUES (83, null, null, 'IN-DN', 'DN', 1, 'Dadra and Nagar Haveli and Daman and Diu');
INSERT INTO user_service_db.states (id, created_at, updated_at, iso_code, state_code, country_id, state_name) VALUES (84, null, null, 'IN-DL', 'DL', 1, 'Delhi');
INSERT INTO user_service_db.states (id, created_at, updated_at, iso_code, state_code, country_id, state_name) VALUES (85, null, null, 'IN-JK', 'JK', 1, 'Jammu and Kashmir');
INSERT INTO user_service_db.states (id, created_at, updated_at, iso_code, state_code, country_id, state_name) VALUES (86, null, null, 'IN-LA', 'LA', 1, 'Ladakh');
INSERT INTO user_service_db.states (id, created_at, updated_at, iso_code, state_code, country_id, state_name) VALUES (87, null, null, 'IN-LD', 'LD', 1, 'Lakshadweep');
INSERT INTO user_service_db.states (id, created_at, updated_at, iso_code, state_code, country_id, state_name) VALUES (88, null, null, 'IN-PY', 'PY', 1, 'Puducherry');
INSERT INTO user_service_db.states (id, created_at, updated_at, iso_code, state_code, country_id, state_name) VALUES (90, null, null, 'US-TX', 'TX', 3, 'Texas');
INSERT INTO user_service_db.states (id, created_at, updated_at, iso_code, state_code, country_id, state_name) VALUES (91, null, null, 'US-NY', 'NY', 3, 'New York');
INSERT INTO user_service_db.states (id, created_at, updated_at, iso_code, state_code, country_id, state_name) VALUES (92, null, null, 'US-FL', 'FL', 3, 'Florida');
INSERT INTO user_service_db.states (id, created_at, updated_at, iso_code, state_code, country_id, state_name) VALUES (93, null, null, 'GB-ENG', 'ENG', 2, 'England');
INSERT INTO user_service_db.states (id, created_at, updated_at, iso_code, state_code, country_id, state_name) VALUES (94, null, null, 'GB-SCT', 'SCT', 2, 'Scotland');
INSERT INTO user_service_db.states (id, created_at, updated_at, iso_code, state_code, country_id, state_name) VALUES (95, null, null, 'GB-WLS', 'WLS', 2, 'Wales');
INSERT INTO user_service_db.states (id, created_at, updated_at, iso_code, state_code, country_id, state_name) VALUES (96, null, null, 'GB-NIR', 'NIR', 2, 'Northern Ireland');
INSERT INTO user_service_db.states (id, created_at, updated_at, iso_code, state_code, country_id, state_name) VALUES (97, null, null, 'GB-LND', 'LND', 2, 'Greater London');


SET @max_id = (SELECT MAX(id) FROM user_service_db.states);
SET @next_id = IFNULL(@max_id, 0) + 1;
SET @sql = CONCAT('ALTER TABLE user_service_db.states AUTO_INCREMENT = ', @next_id);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

INSERT INTO user_service_db.cities (id, created_at, updated_at, state_id, city_name) VALUES (1, null, null, 66, 'Mumbai');
INSERT INTO user_service_db.cities (id, created_at, updated_at, state_id, city_name) VALUES (6, null, null, 63, 'Bengaluru');
INSERT INTO user_service_db.cities (id, created_at, updated_at, state_id, city_name) VALUES (9, null, null, 84, 'New Delhi');
INSERT INTO user_service_db.cities (id, created_at, updated_at, state_id, city_name) VALUES (10, null, null, 75, 'Chennai');
INSERT INTO user_service_db.cities (id, created_at, updated_at, state_id, city_name) VALUES (13, null, null, 76, 'Hyderabad');
INSERT INTO user_service_db.cities (id, created_at, updated_at, state_id, city_name) VALUES (14, null, null, 80, 'Kolkata');
INSERT INTO user_service_db.cities (id, created_at, updated_at, state_id, city_name) VALUES (15, null, null, 59, 'Ahmedabad');
INSERT INTO user_service_db.cities (id, created_at, updated_at, state_id, city_name) VALUES (17, null, null, 78, 'Lucknow');
INSERT INTO user_service_db.cities (id, created_at, updated_at, state_id, city_name) VALUES (19, null, null, 65, 'Indore');
INSERT INTO user_service_db.cities (id, created_at, updated_at, state_id, city_name) VALUES (24, null, null, 66, 'Pune');
INSERT INTO user_service_db.cities (id, created_at, updated_at, state_id, city_name) VALUES (25, null, null, 66, 'Nagpur');
INSERT INTO user_service_db.cities (id, created_at, updated_at, state_id, city_name) VALUES (26, null, null, 66, 'Nashik');
INSERT INTO user_service_db.cities (id, created_at, updated_at, state_id, city_name) VALUES (27, null, null, 66, 'Thane');
INSERT INTO user_service_db.cities (id, created_at, updated_at, state_id, city_name) VALUES (28, null, null, 63, 'Mysuru');
INSERT INTO user_service_db.cities (id, created_at, updated_at, state_id, city_name) VALUES (29, null, null, 63, 'Mangaluru');
INSERT INTO user_service_db.cities (id, created_at, updated_at, state_id, city_name) VALUES (30, null, null, 75, 'Coimbatore');
INSERT INTO user_service_db.cities (id, created_at, updated_at, state_id, city_name) VALUES (31, null, null, 75, 'Madurai');
INSERT INTO user_service_db.cities (id, created_at, updated_at, state_id, city_name) VALUES (35, null, null, 59, 'Surat');
INSERT INTO user_service_db.cities (id, created_at, updated_at, state_id, city_name) VALUES (37, null, null, 78, 'Kanpur');
INSERT INTO user_service_db.cities (id, created_at, updated_at, state_id, city_name) VALUES (39, null, null, 65, 'Bhopal');


SET @max_id = (SELECT MAX(id) FROM user_service_db.cities);
SET @next_id = IFNULL(@max_id, 0) + 1;
SET @sql = CONCAT('ALTER TABLE user_service_db.cities AUTO_INCREMENT = ', @next_id);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

INSERT INTO user_service_db.pin_codes (id, created_at, updated_at, area, code, city_id) VALUES (1, null, null, 'Fort', '400001', 1);
INSERT INTO user_service_db.pin_codes (id, created_at, updated_at, area, code, city_id) VALUES (2, null, null, 'Kalbadevi', '400002', 1);
INSERT INTO user_service_db.pin_codes (id, created_at, updated_at, area, code, city_id) VALUES (3, null, null, 'Mandvi', '400003', 1);
INSERT INTO user_service_db.pin_codes (id, created_at, updated_at, area, code, city_id) VALUES (4, null, null, 'MG Road', '560001', 6);
INSERT INTO user_service_db.pin_codes (id, created_at, updated_at, area, code, city_id) VALUES (5, null, null, 'Shivajinagar', '560002', 6);
INSERT INTO user_service_db.pin_codes (id, created_at, updated_at, area, code, city_id) VALUES (6, null, null, 'Connaught Place', '110001', 9);
INSERT INTO user_service_db.pin_codes (id, created_at, updated_at, area, code, city_id) VALUES (7, null, null, 'Darya Ganj', '110002', 9);
INSERT INTO user_service_db.pin_codes (id, created_at, updated_at, area, code, city_id) VALUES (8, null, null, 'George Town', '600001', 10);
INSERT INTO user_service_db.pin_codes (id, created_at, updated_at, area, code, city_id) VALUES (9, null, null, 'Anna Salai', '600002', 10);
INSERT INTO user_service_db.pin_codes (id, created_at, updated_at, area, code, city_id) VALUES (10, null, null, 'Hyderabad GPO', '500001', 13);
INSERT INTO user_service_db.pin_codes (id, created_at, updated_at, area, code, city_id) VALUES (11, null, null, 'Gandhi Bhavan', '500003', 13);
INSERT INTO user_service_db.pin_codes (id, created_at, updated_at, area, code, city_id) VALUES (12, null, null, 'BBD Bagh', '700001', 14);
INSERT INTO user_service_db.pin_codes (id, created_at, updated_at, area, code, city_id) VALUES (13, null, null, 'Beadon Street', '700007', 14);
INSERT INTO user_service_db.pin_codes (id, created_at, updated_at, area, code, city_id) VALUES (14, null, null, 'Lal Darwaja', '380001', 15);
INSERT INTO user_service_db.pin_codes (id, created_at, updated_at, area, code, city_id) VALUES (15, null, null, 'Navrangpura', '380006', 15);
INSERT INTO user_service_db.pin_codes (id, created_at, updated_at, area, code, city_id) VALUES (16, null, null, 'Hazratganj', '226001', 17);
INSERT INTO user_service_db.pin_codes (id, created_at, updated_at, area, code, city_id) VALUES (17, null, null, 'Indore GPO', '452001', 19);
INSERT INTO user_service_db.pin_codes (id, created_at, updated_at, area, code, city_id) VALUES (21, null, null, 'Shivajinagar', '411001', 24);
INSERT INTO user_service_db.pin_codes (id, created_at, updated_at, area, code, city_id) VALUES (22, null, null, 'Rasta Peth', '411002', 24);
INSERT INTO user_service_db.pin_codes (id, created_at, updated_at, area, code, city_id) VALUES (35, null, null, 'Ring Road', '395003', 35);
INSERT INTO user_service_db.pin_codes (id, created_at, updated_at, area, code, city_id) VALUES (37, null, null, 'Kanpur GPO', '208001', 37);

INSERT INTO user_service_db.pin_codes (id, created_at, updated_at, area, code, city_id) VALUES (38, null, null,'Locality 1', '111111',25);
INSERT INTO user_service_db.pin_codes (id, created_at, updated_at, area, code, city_id) VALUES (39, null, null,'Locality 1', '111112',26);
INSERT INTO user_service_db.pin_codes (id, created_at, updated_at, area, code, city_id) VALUES (40, null, null,'Locality 1', '111113',27);
INSERT INTO user_service_db.pin_codes (id, created_at, updated_at, area, code, city_id) VALUES (41, null, null,
                                                                                                'Locality 1', '111114',27);
INSERT INTO user_service_db.pin_codes (id, created_at, updated_at, area, code, city_id) VALUES (42, null, null,
                                                                                                'Locality 1', '111115',29);
INSERT INTO user_service_db.pin_codes (id, created_at, updated_at, area, code, city_id) VALUES (43, null, null,
                                                                                                'Locality 1', '111116',30);
INSERT INTO user_service_db.pin_codes (id, created_at, updated_at, area, code, city_id) VALUES (44, null, null,
                                                                                                'Locality 1', '111117',31);
INSERT INTO user_service_db.pin_codes (id, created_at, updated_at, area, code, city_id) VALUES (45, null, null,
                                                                                                'Locality 1', '111118',39);

SET @max_id = (SELECT MAX(id) FROM user_service_db.pin_codes);
SET @next_id = IFNULL(@max_id, 0) + 1;
SET @sql = CONCAT('ALTER TABLE user_service_db.pin_codes AUTO_INCREMENT = ', @next_id);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;



INSERT INTO user_service_db.roles (is_active, created_at, id, updated_at, role_description, role_name) VALUES (true, 20250731163519, 1, 20250731163519, 'Customer role', 'CUSTOMER');
INSERT INTO user_service_db.roles (is_active, created_at, id, updated_at, role_description, role_name) VALUES (true, 20250731163519, 2, 20250731163519, 'Admin role', 'ADMIN');
INSERT INTO user_service_db.roles (is_active, created_at, id, updated_at, role_description, role_name) VALUES (true, 20250731163519, 3, 20250731163519, 'Delivery partner role', 'DEL_PARTNER');


SET @max_id = (SELECT MAX(id) FROM user_service_db.roles);
SET @next_id = IFNULL(@max_id, 0) + 1;
SET @sql = CONCAT('ALTER TABLE user_service_db.roles AUTO_INCREMENT = ', @next_id);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

