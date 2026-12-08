-- Demo accounts plus the actual solo project author and two clearly identified sample customers.
insert into user_account (email, display_name, role, created_at) values
    ('ola@student.merito.pl', 'Ola', 'USER', current_timestamp),
    ('kuba@student.merito.pl', 'Kuba', 'USER', current_timestamp),
    ('firma@example.com', 'Firma', 'PARTNER', current_timestamp),
    ('admin@example.com', 'Admin', 'ADMIN', current_timestamp),
    ('s855508@student.wroclaw.merito.pl', 'Maciej Kotwicki', 'USER', current_timestamp),
    ('klient1@narciarnia.example', 'Alicja Nowak', 'USER', current_timestamp),
    ('klient2@narciarnia.example', 'Piotr Zielinski', 'USER', current_timestamp);

insert into equipment_category (name, description, active, sort_order) values
    ('Narty', 'Narty zjazdowe dla różnych poziomów zaawansowania', true, 1),
    ('Buty narciarskie', 'Buty dopasowane do długości i szerokości stopy', true, 2),
    ('Kaski', 'Kaski ochronne w różnych rozmiarach', true, 3);

insert into equipment
    (name, brand, serial_number, size_label, daily_price, condition, active,
     min_height_cm, max_height_cm, recommended_level, category_id)
values
    ('Narty Redster X5', 'Atomic', 'NAR-SKI-001', '160 cm', 75.00, 'VERY_GOOD', true,
     155, 175, 'Początkujący i średniozaawansowany', (select id from equipment_category where name = 'Narty')),
    ('Buty Hawx Prime', 'Atomic', 'NAR-BOOT-001', '27.5', 45.00, 'GOOD', true,
     165, 185, 'Wszystkie poziomy', (select id from equipment_category where name = 'Buty narciarskie')),
    ('Kask Obex', 'POC', 'NAR-HELM-001', 'M', 25.00, 'NEW', true,
     150, 190, 'Wszystkie poziomy', (select id from equipment_category where name = 'Kaski'));

insert into customer (full_name, phone_number, date_of_birth, created_at, active, user_account_id) values
    ('Maciej Kotwicki', '+48 500 000 001', '2000-01-01', current_timestamp, true,
     (select id from user_account where email = 's855508@student.wroclaw.merito.pl')),
    ('Alicja Nowak', '+48 500 000 002', '1998-06-15', current_timestamp, true,
     (select id from user_account where email = 'klient1@narciarnia.example')),
    ('Piotr Zielinski', '+48 500 000 003', '1995-09-20', current_timestamp, true,
     (select id from user_account where email = 'klient2@narciarnia.example'));

insert into reservation (start_date, end_date, status, created_at, notes, customer_id) values
    (date '2026-12-20', date '2026-12-23', 'CONFIRMED', current_timestamp, 'Rezerwacja demonstracyjna',
     (select id from customer where full_name = 'Maciej Kotwicki')),
    (date '2026-12-24', date '2026-12-26', 'PENDING', current_timestamp, 'Oczekuje na potwierdzenie',
     (select id from customer where full_name = 'Alicja Nowak')),
    (date '2026-11-10', date '2026-11-12', 'COMPLETED', current_timestamp, 'Zakończona rezerwacja przykładowa',
     (select id from customer where full_name = 'Piotr Zielinski'));

insert into reservation_item (reservation_id, equipment_id, daily_price, created_at) values
    ((select r.id from reservation r join customer c on r.customer_id = c.id where c.full_name = 'Maciej Kotwicki'),
     (select id from equipment where serial_number = 'NAR-SKI-001'), 75.00, current_timestamp),
    ((select r.id from reservation r join customer c on r.customer_id = c.id where c.full_name = 'Alicja Nowak'),
     (select id from equipment where serial_number = 'NAR-BOOT-001'), 45.00, current_timestamp),
    ((select r.id from reservation r join customer c on r.customer_id = c.id where c.full_name = 'Piotr Zielinski'),
     (select id from equipment where serial_number = 'NAR-HELM-001'), 25.00, current_timestamp);
