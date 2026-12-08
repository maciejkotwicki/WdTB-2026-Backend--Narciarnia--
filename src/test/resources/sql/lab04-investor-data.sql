insert into user_account (email, display_name, role, created_at)
values ('investor-test@narciarnia.example', 'Investor Test', 'USER', current_timestamp);

insert into equipment_category (name, description, active, sort_order)
values ('Investor Test Category', 'Category for repository query tests', true, 99);

insert into equipment
    (name, brand, serial_number, size_label, daily_price, condition, active,
     min_height_cm, max_height_cm, recommended_level, category_id)
values ('Investor Test Ski', 'Test Brand', 'LAB4-SKI', '160 cm', 50.00, 'GOOD', true,
        150, 180, 'All levels',
        (select id from equipment_category where name = 'Investor Test Category'));

insert into customer (full_name, phone_number, date_of_birth, created_at, active, user_account_id)
values ('Investor Test', '+48 500 000 100', '1999-01-01', current_timestamp, true,
        (select id from user_account where email = 'investor-test@narciarnia.example'));

insert into reservation (start_date, end_date, status, created_at, notes, customer_id)
values (date '2026-12-20', date '2026-12-22', 'CONFIRMED', current_timestamp, 'Investor query fixture',
        (select id from customer where full_name = 'Investor Test'));

insert into reservation_item (reservation_id, equipment_id, daily_price, created_at)
values ((select id from reservation where notes = 'Investor query fixture'),
        (select id from equipment where serial_number = 'LAB4-SKI'), 50.00, current_timestamp);
