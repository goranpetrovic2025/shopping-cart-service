-- Since we are using Single Table Inheritance for Price, we insert into the prices table using the price_type discriminator column.

-- 1. Create a Cart for customer1
INSERT INTO carts (id, customer_id, status, created_at, updated_at) 
VALUES ('c0a80121-7ac0-4b1a-8123-4e7890123456', 'customer1', 'OPEN', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 2. Create Prices (Valid UUIDs now)
INSERT INTO prices (id, price_type, amount, recurrence_period, recurrence_unit) 
VALUES ('a0a80121-7ac0-4b1a-8123-4e7890123456', 'RECURRING', 19.99, 1, 'MONTHS');

INSERT INTO prices (id, price_type, amount, recurrence_period, recurrence_unit) 
VALUES ('a0a80121-7ac0-4b1a-8123-4e7890123999', 'ONE_TIME', 499.00, NULL, NULL);

-- 3. Add Items
INSERT INTO cart_items (id, cart_id, price_id, offer_id, action) 
VALUES ('b0a80121-7ac0-4b1a-8123-4e7890123001', 'c0a80121-7ac0-4b1a-8123-4e7890123456', 'a0a80121-7ac0-4b1a-8123-4e7890123456', 'offerTv', 'ADD');

INSERT INTO cart_items (id, cart_id, price_id, offer_id, action) 
VALUES ('b0a80121-7ac0-4b1a-8123-4e7890123002', 'c0a80121-7ac0-4b1a-8123-4e7890123456', 'a0a80121-7ac0-4b1a-8123-4e7890123999', 'offerRadio', 'ADD');

-- 4. Records for Statistics - customer2
--INSERT INTO carts (id, customer_id, status, created_at, updated_at) 
--VALUES ('c0a80121-0000-0000-0000-000000000000', 'customer2', 'CHECKED_OUT', '2023-10-01 10:00:00', '2023-10-01 10:30:00');
--
--INSERT INTO prices (id, price_type, amount) 
--VALUES ('a0a80121-0000-0000-0000-000000000000', 'ONE_TIME', 50.00);
--
--INSERT INTO cart_items (id, cart_id, price_id, offer_id, action) 
--VALUES ('b0a80121-0000-0000-0000-000000000000', 'c0a80121-0000-0000-0000-000000000000', 'a0a80121-0000-0000-0000-000000000000', 'offerTv', 'ADD');