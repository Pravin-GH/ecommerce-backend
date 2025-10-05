INSERT INTO product_service_db.categories (id, created_at, updated_at, category_name, description, category_type) VALUES (1, 20250731145655, 20250731145655, 'Mobile', 'Mobile Phones', null);
INSERT INTO product_service_db.categories (id, created_at, updated_at, category_name, description, category_type) VALUES (2, 20250731145655, 20250731145655, 'Watch', 'Watches', null);
INSERT INTO product_service_db.categories (id, created_at, updated_at, category_name, description, category_type) VALUES (3, 20250731145655, 20250731145655, 'Headphone', 'Headphones', null);
INSERT INTO product_service_db.categories (id, created_at, updated_at, category_name, description, category_type) VALUES (4, 20250731145655, 20250731145655, 'Laptop', 'Laptops', null);
INSERT INTO product_service_db.categories (id, created_at, updated_at, category_name, description, category_type) VALUES (5, 20250731145655, 20250731145655, 'Tablet', 'Tablets', null);
INSERT INTO product_service_db.categories (id, created_at, updated_at, category_name, description, category_type) VALUES (6, 20250731145655, 20250731145655, 'Camera', 'Cameras', null);
INSERT INTO product_service_db.categories (id, created_at, updated_at, category_name, description, category_type) VALUES (7, 20250731145655, 20250731145655, 'TV', 'Televisions', null);
INSERT INTO product_service_db.categories (id, created_at, updated_at, category_name, description, category_type) VALUES (8, 20250731145655, 20250731145655, 'Refrigerator', 'Refrigerators', null);
INSERT INTO product_service_db.categories (id, created_at, updated_at, category_name, description, category_type) VALUES (9, 20250731145655, 20250731145655, 'Book', 'Books', null);
INSERT INTO product_service_db.categories (id, created_at, updated_at, category_name, description, category_type) VALUES (10, 20250731145655, 20250731145655, 'Shirt', 'Shirts', null);
INSERT INTO product_service_db.categories (id, created_at, updated_at, category_name, description, category_type) VALUES (11, 20250731145655, 20250731145655, 'Jeans', 'Jeans', null);
INSERT INTO product_service_db.categories (id, created_at, updated_at, category_name, description, category_type) VALUES (12, 20250731145655, 20250731145655, 'Shoes', 'Shoes', null);


SET @max_id = (SELECT MAX(id) FROM product_service_db.categories);
SET @next_id = IFNULL(@max_id, 0) + 1;
SET @sql = CONCAT('ALTER TABLE product_service_db.categories AUTO_INCREMENT = ', @next_id);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

INSERT INTO product_service_db.product (id, created_at, updated_at, title, description, price, image_url, category_id) VALUES (1, 20250731145700, 20250731145700, 'iPhone 16', 'Display: 6.1-inch all-screen OLED display (Super Retina XDR display)
Storage: 128GB Storage
Processor: A18 chip with 5-core GPU
Operating System: iOS 18
Camera: 48MP Main + 12MP Ultra Wide Primary Camera | 12 MP Front Camera
Battery: MagSafe wireless charging up to 25W
Highlights: Built for Apple Intelligence, Action Button, Camera Controls, IP68 Splash, Water and Dust Resistant, Crash Detection', 69900, 'https://store.storeimages.cdn-apple.com/1/as-images.apple.com/is/iphone-16-model-unselect-gallery-2-202409_GEO_EMEA?wid=5120&hei=2880&fmt=webp&qlt=90&.v=ZnlzVUZzRWd3dlg0RllqbHhQSUpKTGdzSmpObkZCM3MrNmJ5SkhESlNDaTRsZHptRHdjK2NIOFlUUDJ5S2xadXovdld4NkVCZ3JUZXJyZ1dUb1MwM0dKTG1lVWJJT2RXQWE0Mm9rU1V0V0JSNXFLK0h5b1JvQ1paR2lkY0xUcHlmOFV2cXQ2eTRMVFRwZ0FxUnBuSzFR&traceId=1', 1);
INSERT INTO product_service_db.product (id, created_at, updated_at, title, description, price, image_url, category_id) VALUES (2, 20250731145700, 20250731145700, 'iPhone 16 Plus', 'BUILT FOR APPLE INTELLIGENCE — Apple Intelligence is the personal intelligence system that helps you write, express yourself and get things done effortlessly. With groundbreaking privacy protections, it gives you peace of mind that no one else can access your data — not even Apple.
TAKE TOTAL CAMERA CONTROL — quickly access camera tools, like zoom or depth of field
GET FURTHER AND CLOSER — The improved Ultra Wide camera with autofocus
PHOTOGRAPHIC STYLES — The latest-generation Photographic Styles give you greater creative flexibility
SUPER-SMART A18 CHIP — A18 jumps two generations ahead of the A16 Bionic chip in iPhone 15. It enables Apple Intelligence, powers advanced photo and video features, and supports console-level gaming, with exceptional power efficiency.', 79900, 'https://store.storeimages.cdn-apple.com/1/as-images.apple.com/is/iphone-16-finish-select-202409-6-7inch_GEO_EMEA?wid=5120&hei=2880&fmt=webp&qlt=90&.v=UXp1U3VDY3IyR1hNdHZwdFdOLzg1V0tFK1lhSCtYSGRqMUdhR284NTN4OE52ME9MWitvN2sxcU1HZHdUbkRtOVpGQnBBWVp4a3ZSd0Y4NzlDUVE4dUoyTGQvczVjTzVnd1B6UVQwaE1kY2c5cUJDKzFza3hRK2d2cDJFeDFJbmlIUGRud0xZdnU1K2g0cVkxdlEwZWh3&traceId=1', 1);
INSERT INTO product_service_db.product (id, created_at, updated_at, title, description, price, image_url, category_id) VALUES (3, 20250731145700, 20250731145700, 'iPhone Air', 'The all-new iPhone Air is so impossibly thin and light that it nearly disappears in your hand.
At 5.6 millimetre and weighing just 165 grams,4 it’s the thinnest iPhone ever
— even with a large, immersive 16.63 cm (6.5″) display and the power of the A19 Pro chip.
It’s a paradox you have to hold to believe.
A19 Pro chip, N1 chip, C1X modem', 119900, 'https://store.storeimages.cdn-apple.com/1/as-images.apple.com/is/iphone-air-finish-unselect-gallery-1-202509_GEO_EMEA?wid=5120&hei=2880&fmt=webp&qlt=90&.v=NUpaQVl1bitSNmJWZUdKdi9QZHhsR3J2UHBBV3orM3VMYVQ4cFJXZmQxVzZhTHJkRit4dmNvT3JoY0NOUVJTRnkwdVFSV09pcktsRHViVExZS1gwS3c3b3pFWnhZZ2g0M0pRR0pEdHVSRUVyZ3JGNlhWRm92OXBXT2FQSVNsRTZyYU4vMVkvbTdqT0FiL3NnNnJmQVB3&traceId=1', 1);
INSERT INTO product_service_db.product (id, created_at, updated_at, title, description, price, image_url, category_id) VALUES (4, 20250731145700, 20250731145700, 'iPhone 16e', 'BUILT FOR APPLE INTELLIGENCE — Personal, private, powerful. Write, express yourself and get things done effortlessly.
A18 CHIP. FAST INTO THE FUTURE — A18 chip empowers Apple Intelligence, gaming and iOS updates
SUPERSIZED BATTERY LIFE — Text, browse and binge movies: up to 26 hours of video playback
CAMERAS — The 2-in-1 camera system has a 48MP Fusion camera for super-high-resolution photos and a 2x optical-quality Telephoto
DURABLE DESIGN. BRILLIANT DISPLAY — Stunning 15.40 cm (6.1″) Super Retina XDR display. Ceramic Shield front, tougher than any smartphone glass.
ACTION BUTTON — Get quick, customisable access to your favourite apps and features
MAKE IT YOURS — With iOS 18, you can customise your Home Screen and Lock Screen
PRIVACY. THAT’S IPHONE — Use Face ID to securely unlock, sign in and pay', 35000, 'https://store.storeimages.cdn-apple.com/1/as-images.apple.com/is/iphone-16e-finish-unselect-gallery-1-202502_GEO_EMEA?wid=5120&hei=2880&fmt=webp&qlt=90&.v=bGxrMXRYSllVRTZGbi82ZklwWis2MnJ2UHBBV3orM3VMYVQ4cFJXZmQxWGZNWmFhT21IZ3FqU1Z3N0hPMGdxUnkwdVFSV09pcktsRHViVExZS1gwS3c3b3pFWnhZZ2g0M0pRR0pEdHVSRUZyTVBJWHJaWGVMYXNkUWVnRHEwajVDV2RkS1g1R3UwZWdDNHZJSEFjckl3&traceId=1', 1);
INSERT INTO product_service_db.product (id, created_at, updated_at, title, description, price, image_url, category_id) VALUES (5, 20250731145700, 20250731145700, 'iPhone 17', '15.9 cm (6.3″) display with ProMotion up to 120Hz. footnote ¹ Ceramic Shield 2 front with 3x better scratch resistance. Aluminium and glass design.

A19 chip with 5‑core GPU. Powers everything you do on iPhone.

iOS 26 and Apple Intelligence. New look. Smarter features. footnote ³

18MP Center Stage front camera. Flexible ways to frame your shot. Smarter group selfies, Dual Capture video for simultaneous front and rear recording and more.

Capture super‑high‑resolution shots by default with the 48MP Dual Fusion camera system, featuring 2x optical‑quality zoom.

All‑day battery life with up to 30 hours of video playback. footnote ²', 82900, 'https://store.storeimages.cdn-apple.com/1/as-images.apple.com/is/iphone-17-digitalmat-gallery-3-202509_GEO_EMEA?wid=728&hei=666&fmt=p-jpg&qlt=95&.v=SVhTK013TmU5bXcxZm9yb0hnWkxGU0JYMGNRelI2WXAyb0IycFNGSFF5QXlNUWtzZldTWFRVcW9XNGZ1blhXOWVkZGptNUJaWitJZ3gyOURkSTlZQ3VCc3FjamJwVXJjd2U3WEc3Smc2MXlGem14VW03UFJhblcxR0hTQmw0VzRmbW94YnYxc1YvNXZ4emJGL0IxNFp3', 1);
INSERT INTO product_service_db.product (id, created_at, updated_at, title, description, price, image_url, category_id) VALUES (6, 20250731145700, 20250731145700, 'Galaxy S25 Ultra', '17.42 cm full rectangle / 17.22 cm rounded corners
Dynamic AMOLED 2X
Rear Camera - Resolution (Multiple) 200.0 MP + 50.0 MP + 50.0 MP + 10.0 MP
Number of SIM: Dual-SIM
SIM size: Nano-SIM (4FF), Embedded-SIM
SIM Slot Type: SIM 1 + SIM 2 / SIM 1 + eSIM / Dual eSIM

USB Interface: USB Type-C, USB Version: USB 3.2 Gen 1
Location Technology: GPS, Glonass, Beidou, Galileo, QZSS
Battery: Up to 31 hours', 129999, 'https://images.samsung.com/in/smartphones/galaxy-s25-ultra/buy/product_color_gray_PC.png?imbypass=true', 1);
INSERT INTO product_service_db.product (id, created_at, updated_at, title, description, price, image_url, category_id) VALUES (7, 20250731145700, 20250731145700, 'Samsung Galaxy S22', '15.64 cm full rectangle / 15.23 cm rounded corners
2340 x 1080 (FHD+)
50.0 MP + 10.0 MP + 12.0 MP
4000 mAH, Up to 29 hours
Octa-Core, 12 GB Memory', 74999, 'https://images.samsung.com/in/smartphones/galaxy-s25/buy/product_color_navy_PC.png?imbypass=true', 1);
INSERT INTO product_service_db.product (id, created_at, updated_at, title, description, price, image_url, category_id) VALUES (8, 20250731145700, 20250731145700, 'Apple Watch Ultra 3', 'Your ultimate running companion with advanced metrics, training load and the best GPS in a sports watch.1
The longest battery life of any Apple Watch. Up to 42 hours of normal use.2
Our largest, most advanced Apple Watch display emits more light at wider angles3 — making it even brighter and easier to read.
Introducing sleep score, an easy way to track and help improve the quality of your sleep.', 89900, 'https://store.storeimages.cdn-apple.com/1/as-images.apple.com/is/ultra-case-unselect-gallery-1-202509_GEO_IN?wid=5120&hei=3280&fmt=p-jpg&qlt=80&.v=aTVJSEliNW9jb25zalBlTm16VmMxcWpkNHRJWDMzcTg3NWRxV0pydTcvSzhEekNMRU1SeExKdFlXRTRiT28vd0tZMGFKbG9yanhQdjZDS1dZUFFhRWJZc3g4ZkhUVEc0bFNFL1l3MHJZd1VaVjJXYnlNb3NGL3BGRmdqYms4Tzk', 2);
INSERT INTO product_service_db.product (id, created_at, updated_at, title, description, price, image_url, category_id) VALUES (9, 20250731145700, 20250731145700, 'Apple Watch SE 3 (40mm)', 'A new Always‑On display lets you read the time and more without raising your wrist.
Introducing sleep score — an easy way to track and help improve the quality of your zzz.
New wrist temperature sensing gives you richer health insights in the Vitals app.1
Enjoy all‑day, 18‑hour battery life.2 Then recharge up to 2x as quickly with new fast charging.3
With glass that’s 4x more resistant to cracks,4 the display on Apple Watch SE 3 is made for your oops, whoops and uh‑ohs.
Keep help close at hand with safety features like Crash Detection and Fall Detection.5', 25900, 'https://store.storeimages.cdn-apple.com/1/as-images.apple.com/is/se-case-unselect-gallery-1-202509_GEO_IN?wid=5120&hei=3280&fmt=p-jpg&qlt=80&.v=Rmt2NDRBcDRCNVhOcFJTSzZLRU92WlVTRWk4UllCemZya05RQUd4OC9lSzlwSVJaRDNsaVBEZmZzODMrOUVuM3pvSEo2UzBKSm5BUmFETEIwa1Jzd1BXdlJRYjdSZWJHVUh4aFVDb0hhVVh0OWxhM2JXOEZldTVjOWlhRW9TYk0', 2);
INSERT INTO product_service_db.product (id, created_at, updated_at, title, description, price, image_url, category_id) VALUES (10, 20250731145700, 20250731145700, 'Apple Watch Series 11', 'Introducing sleep score — an easy way to track and help improve the quality of your zzz.
Up to 24 hours of battery life.1 Do the things you love for longer.
A glass display that’s 2x more scratch resistant than Series 10.2 Tough just got tougher.
Boost your fitness with personalised audible motivation in real time.3 Smart.
Now with 5G for faster performance on the go.4 Waiting is so yesterday.', 46900, 'https://store.storeimages.cdn-apple.com/1/as-images.apple.com/is/s11-case-unselect-gallery-1-202509_GEO_EMEA?wid=5120&hei=3280&fmt=p-jpg&qlt=80&.v=WldDSmZlQ1ladGVha0lMWUJJK2M4ZHlVRllKam5abHNZRGludXlMbytKNnlQNnpvcXJIQkJkK2tmWlRKZ2VFUEtZMGFKbG9yanhQdjZDS1dZUFFhRWJZc3g4ZkhUVEc0bFNFL1l3MHJZd1VWM1RhYnhQbmFkTzhLVmk2MWY2TDU', 2);
INSERT INTO product_service_db.product (id, created_at, updated_at, title, description, price, image_url, category_id) VALUES (11, 20250731145700, 20250731145700, 'Samsung Galaxy Watch 8', 'Samsung Watch', 35999, 'https://images.samsung.com/is/image/samsung/p6pim/in/f2507/gallery/in-galaxy-watch8-l330-sm-l330nzsains-thumb-547660161', 2);
INSERT INTO product_service_db.product (id, created_at, updated_at, title, description, price, image_url, category_id) VALUES (12, 20250731145700, 20250731145700, 'iMac (24")', 'A stunning all-in-one desktop for creativity and productivity
4.5K Retina display with 500 nits of brightness delivers sharp and vibrant detail
Apple M4 chip
Built for Apple Intelligence
Up to 6 ports: 2x Thunderbolt / USB 4 or 4x Thunderbolt 4, Gigabit Ethernet, headphone jack', 134900, 'https://www.apple.com/v/imac/u/images/overview/closer-look/colors_pf_blue__bshbmf5v5rki_xlarge.jpg', 4);
INSERT INTO product_service_db.product (id, created_at, updated_at, title, description, price, image_url, category_id) VALUES (13, 20250731145700, 20250731145700, 'Apple Macbook Pro (16")', 'The most advanced Mac laptops for demanding workflows
Apple M4, M4 Pro or M4 Max chip
Up to 24 hours battery life
7 ports: 3x Thunderbolt 4 (USB-C) or 3x Thunderbolt 5 (USB-C), HDMI, SDXC, headphone jack, MagSafe', 249900, 'https://www.apple.com/in/macbook-pro/images/overview/welcome/hero_apple_intelligence_headline__d3q0g47xl682_large.png', 4);
INSERT INTO product_service_db.product (id, created_at, updated_at, title, description, price, image_url, category_id) VALUES (14, 20250731145700, 20250731145700, 'Apple Macbook Air (15")', 'MacBook Air is the world’s most popular laptop for a reasons.
It delivers up to 18 hours of battery life.
The M4 chip unlocks a whole new level of performance for work and play.
Apple Intelligence is built in to help you get things done effortlessly.
And it now comes in a stunning Sky Blue colour.
With the perfectly portable MacBook Air, you’ll be ready to take on just about anything, anywhere.
Performance and battery life M4. The chip that zips
Apple Intelligence. Do more. Effort less
Two perfectly portable sizes. The 13″ MacBook Air is the ultimate on-the-go laptop, and the 15″ MacBook Air gives you even more space onscreen for multitasking.3
Remarkably light and just over a centimetre thin, MacBook Air fits easily into your on-the-go lifestyle — and your bag. MacBook Air with M4 is made with over 50% recycled materials and has a durable recycled aluminium enclosure', 124000, 'https://www.apple.com/v/macbook-air/u/images/overview/design/color/design_top_skyblue__eepkvlvjzcia_large.jpg', 4);
INSERT INTO product_service_db.product (id, created_at, updated_at, title, description, price, image_url, category_id) VALUES (15, 20250731145700, 20250731145700, 'Apple Macbook Pro (14")', 'The most advanced Mac laptops for demanding workflows
Apple M4, M4 Pro or M4 Max chip
Up to 24 hours battery life
7 ports: 3x Thunderbolt 4 (USB-C) or 3x Thunderbolt 5 (USB-C), HDMI, SDXC, headphone jack, MagSafe', 169900, 'https://www.apple.com/in/macbook-pro/images/overview/welcome/hero_apple_intelligence_headline__d3q0g47xl682_large.png', 4);
INSERT INTO product_service_db.product (id, created_at, updated_at, title, description, price, image_url, category_id) VALUES (16, 20250731145700, 20250731145700, 'Apple Macbook Air (13")', 'MacBook Air is the world’s most popular laptop for a reasons.
It delivers up to 18 hours of battery life.
The M4 chip unlocks a whole new level of performance for work and play.
Apple Intelligence is built in to help you get things done effortlessly.
And it now comes in a stunning Sky Blue colour.
With the perfectly portable MacBook Air, you’ll be ready to take on just about anything, anywhere.
Performance and battery life M4. The chip that zips
Apple Intelligence. Do more. Effort less
Two perfectly portable sizes. The 13″ MacBook Air is the ultimate on-the-go laptop, and the 15″ MacBook Air gives you even more space onscreen for multitasking.3
Remarkably light and just over a centimetre thin, MacBook Air fits easily into your on-the-go lifestyle — and your bag. MacBook Air with M4 is made with over 50% recycled materials and has a durable recycled aluminium enclosure', 99900, 'https://www.apple.com/v/macbook-air/u/images/overview/design/color/design_top_midnight__fvf2p6124tqq_large.jpg', 4);
INSERT INTO product_service_db.product (id, created_at, updated_at, title, description, price, image_url, category_id) VALUES (17, 20250731145700, 20250731145700, 'AirPods Pro 3', 'The world’s best in‑ear Active Noise Cancellation. Up to 2x more than AirPods Pro 2
An exceptional spatial listening experience, with high-definition, three-dimensional audio
All-new heart rate sensing. Now you can track your heart rate and calories burned during workouts
Redesigned from the inside out for a more secure fit and better acoustic performance
Live Translation helps you communicate across languages
Get up to 8 hours of listening time with Active Noise Cancellation on a single charge
', 25900, 'https://store.storeimages.cdn-apple.com/1/as-images.apple.com/is/airpods-pro-3-hero-select-202509?wid=976&hei=916&fmt=jpeg&qlt=90&.v=cmp4MmZ6OWxOeHNNTXh4SzlBNUpEb1RucE9zZTI5eEREaWZpY29lSld3eWVDYXovZDMyN1dXU211bjZoVlVUcWJGcXNRQnFCV0w3WVRjTExvdm1ic1YxRUxFRmRlWDBITzhnRmZ5OTRmaVdKTExiOEFsRmxtQ2Nua0tRSC83MkI', 3);
INSERT INTO product_service_db.product (id, created_at, updated_at, title, description, price, image_url, category_id) VALUES (18, 20250731145700, 20250731145700, 'Apple Mac mini', 'All‑new ultra-compact design. Front and back ports.
Fits, flexes and flies in any setup.
Built for Apple Intelligence. Personal, private, powerful
M4, M4 Pro. Next‑level performance.
Game‑changing graphics. More power to you.
', 59900, 'https://www.apple.com/v/mac-mini/aa/images/overview/welcome/hero_endframe__d9kro8y76v42_large.jpg', 4);
INSERT INTO product_service_db.product (id, created_at, updated_at, title, description, price, image_url, category_id) VALUES (19, 20250731145700, 20250731145700, 'Apple AirPods 4 with Active Noise Cancellation', 'Introducing AirPods 4.
Two models redesigned for exceptional fit and audio performance.
Available with Active Noise Cancellation — a first for this design.
The powerful H2 chip delivers clearer calls with Voice Isolation and a new, hands-free way to interact with Siri.
Personalised Spatial Audio with dynamic head tracking places sound all around you.
Rated IP54 dust, sweat and water resistant.
USB-C charging and up to 30 hours of listening time using the case. ', 17900, 'https://store.storeimages.cdn-apple.com/1/as-images.apple.com/is/airpods-4-hero-select-202409?wid=976&hei=916&fmt=jpeg&qlt=90&.v=NFNYUnZEZG9WdmVKZzdXRW9IVzNoQVV5N29UUE5sYkU5bzFjbnV4MlZFL2kyVU55U21PWTMyajVGNTlWWnhwak14MXJScFRZN3Y5OWZsRXVrN1k4cFZyQ2FPOWYvcVVkNFcyRXFtUGhFUW8', 3);
INSERT INTO product_service_db.product (id, created_at, updated_at, title, description, price, image_url, category_id) VALUES (20, 20250731145700, 20250731145700, 'AirPods Max', 'The ultimate over-ear personal listening experience — available in five fresh colours
High-fidelity sound. Exhilarating audio with deep bass, expansive mids and crisp highs
Pro-level Active Noise Cancellation.1 Removes unwanted noise so you can immerse yourself in the music
Over-ear design. From canopy to cushion, built for unequalled fit and comfort
USB‑C. Charging is fast and easy with the one‑cable convenience of USB‑C', 59900, 'https://store.storeimages.cdn-apple.com/1/as-images.apple.com/is/airpods-max-select-202409-blue_FV1?wid=976&hei=916&fmt=jpeg&qlt=90&.v=azQxRkVJKzd6V3J0aGNqWFhLMzBmaVZsckZUTTZZd1pFb3lRTGNlYkF0Yy9BSXRGSWdwVEs0NXdLd3JPRVQ3TGROL2hTdHRlcnVBMFhCNlFSVHgrS01jL2RQeWJYZ1FmWXUzRFBMSzJrTlJTZy9JeUNjV2pzbzd6anYzTldHVWw', 3);
INSERT INTO product_service_db.product (id, created_at, updated_at, title, description, price, image_url, category_id) VALUES (21, 20250731145700, 20250731145700, 'Apple Airpods 4', 'AirPods 4 with Active Noise Cancellation also available — a first for this design
Live Translation helps you communicate across languages
Clearer calls with Voice Isolation and a hands-free way to interact with Siri
Power up with USB‑C, an Apple Watch charger or a Qi‑certified charger', 12900, 'https://store.storeimages.cdn-apple.com/1/as-images.apple.com/is/airpods-4-hero-select-202409?wid=976&hei=916&fmt=jpeg&qlt=90&.v=NFNYUnZEZG9WdmVKZzdXRW9IVzNoQVV5N29UUE5sYkU5bzFjbnV4MlZFL2kyVU55U21PWTMyajVGNTlWWnhwak14MXJScFRZN3Y5OWZsRXVrN1k4cFZyQ2FPOWYvcVVkNFcyRXFtUGhFUW8', 3);
INSERT INTO product_service_db.product (id, created_at, updated_at, title, description, price, image_url, category_id) VALUES (22, 20250731145700, 20250731145700, 'Nike Shoes', 'Nike Shoes', 5000, 'URL', 12);
INSERT INTO product_service_db.product (id, created_at, updated_at, title, description, price, image_url, category_id) VALUES (23, 20250731145700, 20250731145700, 'Addidas Shoes', 'Addidas Shoes', 4900, 'URL', 12);
INSERT INTO product_service_db.product (id, created_at, updated_at, title, description, price, image_url, category_id) VALUES (24, 20250731145700, 20250731145700, 'Puma Shoes', 'Puma Shoes', 5100, 'URL', 12);
INSERT INTO product_service_db.product (id, created_at, updated_at, title, description, price, image_url, category_id) VALUES (25, 20250731145700, 20250731145700, 'Levis Jeans', 'Levis Jeans', 1100, 'URL', 11);
INSERT INTO product_service_db.product (id, created_at, updated_at, title, description, price, image_url, category_id) VALUES (26, 20250731145700, 20250731145700, 'Pepe Jeans', 'Pepe Jeans', 1200, 'URL', 11);
INSERT INTO product_service_db.product (id, created_at, updated_at, title, description, price, image_url, category_id) VALUES (27, 20250731145700, 20250731145700, 'Lacoste Jeans', 'Lacoste Jeans', 999, 'URL', 11);
INSERT INTO product_service_db.product (id, created_at, updated_at, title, description, price, image_url, category_id) VALUES (28, 20250731145700, 20250731145700, 'Levis Shirt', 'Levis Shirt', 800, 'URL', 10);
INSERT INTO product_service_db.product (id, created_at, updated_at, title, description, price, image_url, category_id) VALUES (29, 20250731145700, 20250731145700, 'Pepe Shirt', 'Pepe Shirt', 850, 'URL', 10);
INSERT INTO product_service_db.product (id, created_at, updated_at, title, description, price, image_url, category_id) VALUES (30, 20250731145700, 20250731145700, 'Samsung Vision AI Smart TV', '2.14 m (85) Neo QLED QN950F 8K Samsung Vision AI Smart TV', 783490, 'https://images.samsung.com/is/image/samsung/p6pim/in/qa85qn950fuxxl/gallery/in-qled-qn950f-qa85qn950fuxxl-545965034?$684_547_PNG$', 7);
INSERT INTO product_service_db.product (id, created_at, updated_at, title, description, price, image_url, category_id) VALUES (31, 20250731145700, 20250731145700, 'LG TV', 'LG TV', 436401, 'https://www.lg.com/content/dam/channel/wcms/in/images/tv-images/new/OLED77C56LA_2010x1334_2.jpg/jcr:content/renditions/thum-1600x1062.jpeg', 7);
INSERT INTO product_service_db.product (id, created_at, updated_at, title, description, price, image_url, category_id) VALUES (32, 20250731145700, 20250731145700, 'Sony TV', 'Sony TV', 367900, 'https://sony.scene7.com/is/image/sonyglobalsolutions/TVFY25_BRAVIA8II_Cinema_Overarch_D?$largeImage$&fmt=png-alpha', 7);
INSERT INTO product_service_db.product (id, created_at, updated_at, title, description, price, image_url, category_id) VALUES (33, 20250731145700, 20250731145700, 'Xiaomi TV', 'Xiaomi TV', 89999, 'https://i03.appmifile.com/329_item_in/10/04/2025/b3eae843ac2e2c3de64baa8f2e7482f7.jpg?thumb=1&f=webp&q=85', 7);
INSERT INTO product_service_db.product (id, created_at, updated_at, title, description, price, image_url, category_id) VALUES (34, 20250731145700, 20250731145700, 'Samsung Refrigerator', 'Samsung Refrigerator', 279990, 'https://images.samsung.com/is/image/samsung/p6pim/in/rm90f66cnctl/gallery/in-4-door-french-door-refrigerators-with-ai-home-and-ai-hybrid-cooling-rm90f66cnctl-548045057?$684_547_PNG$', 8);
INSERT INTO product_service_db.product (id, created_at, updated_at, title, description, price, image_url, category_id) VALUES (35, 20250731145700, 20250731145700, 'LG Refrigerator', 'LG Refrigerator', 35000, 'URL', 8);
INSERT INTO product_service_db.product (id, created_at, updated_at, title, description, price, image_url, category_id) VALUES (36, 20250731145700, 20250731145700, 'Atomic Habit', 'Atomic Habit Book', 350, 'https://m.media-amazon.com/images/I/81F90H7hnML._SL1500_.jpg', 9);
INSERT INTO product_service_db.product (id, created_at, updated_at, title, description, price, image_url, category_id) VALUES (40, 20250731145700, 20250731145700, 'iPhone 17 Pro', '15.9 cm (6.3″) display with ProMotion up to 120Hz. footnote ¹ Ceramic Shield 2 front with 3x better scratch resistance. Forged aluminium unibody design.

A19 Pro chip with 6‑core GPU. Vapour cooled. Lightning fast.

iOS 26 and Apple Intelligence. New look. Smarter features. footnote ³

Breakthrough battery life with up to 31 hours of video playback. footnote ²

The ultimate pro camera system. With all new 48MP rear cameras and 8x optical‑quality zoom — the widest zoom range ever in an iPhone.

18MP Center Stage front camera. Flexible ways to frame your shot. Smarter group selfies, Dual Capture video for simultaneous front and rear recording and more.', 134900, 'https://store.storeimages.cdn-apple.com/1/as-images.apple.com/is/iphone-17pro-digitalmat-gallery-5-202509?wid=728&hei=666&fmt=p-jpg&qlt=95&.v=ekJPc2lPUlRuRk50SkcyOVdnU1d0TjFla0N0Znl3UThxdjB3SW91ZDVJeG1hWkZ6UHNRSXhlQnZJMURpUmV1QW8xUkhYejcxalRvY0FPQVpMcmoxMDlLQzdVZ2V3VnpqcXFKTGxlK1dFUXd4Rk93cTVVSFlGbVRWU3pObzNJOVI', 1);


SET @max_id = (SELECT MAX(id) FROM product_service_db.product);
SET @next_id = IFNULL(@max_id, 0) + 1;
SET @sql = CONCAT('ALTER TABLE product_service_db.product AUTO_INCREMENT = ', @next_id);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
