/*
   DEVELOPMENT DATA RESET
   Deletes existing hotel-related data and seeds city-based hotels.
   Preserves application users.
   Do not run in production without an approved backup.
*/

SET XACT_ABORT ON;
BEGIN TRANSACTION;

/* Remove dependent records before hotels and cities. */
DELETE FROM dbo.payments;
DELETE FROM dbo.booking_rooms;
DELETE FROM dbo.bookings;
DELETE FROM dbo.rooms;
DELETE FROM dbo.room_types;
DELETE FROM dbo.hotels;
DELETE FROM dbo.cities;

DBCC CHECKIDENT ('dbo.cities', RESEED, 0) WITH NO_INFOMSGS;
DBCC CHECKIDENT ('dbo.hotels', RESEED, 0) WITH NO_INFOMSGS;
DBCC CHECKIDENT ('dbo.room_types', RESEED, 0) WITH NO_INFOMSGS;
DBCC CHECKIDENT ('dbo.rooms', RESEED, 0) WITH NO_INFOMSGS;

INSERT INTO dbo.cities (city_name, state, country, city_status)
VALUES
    ('Pune', 'Maharashtra', 'India', 'ACTIVE'),
    ('Bangalore', 'Karnataka', 'India', 'ACTIVE'),
    ('Hyderabad', 'Telangana', 'India', 'ACTIVE'),
    ('Mumbai', 'Maharashtra', 'India', 'ACTIVE');

INSERT INTO dbo.hotels (
    hotel_code,
    hotel_name,
    address_line1,
    city,
    country,
    city_id,
    hotel_status
)
SELECT seed.hotel_code,
       seed.hotel_name,
       seed.address_line1,
       city.city_name,
       city.country,
       city.city_id,
       'ACTIVE'
FROM (VALUES
    ('HMS-PUN-CENTRAL', 'Hotel Pune Central', 'Shivajinagar, Pune', 'Pune'),
    ('HMS-PUN-COLLECTION', 'Collection O Pune', 'Hinjewadi Phase 1, Pune', 'Pune'),
    ('HMS-PUN-GRAND', 'Grand Pune Hotel', 'Koregaon Park, Pune', 'Pune'),
    ('HMS-BLR-PALACE', 'Hotel Bangalore Palace', 'MG Road, Bangalore', 'Bangalore'),
    ('HMS-HYD-PLAZA', 'Hyderabad City Plaza', 'Banjara Hills, Hyderabad', 'Hyderabad'),
    ('HMS-MUM-MARINE', 'Mumbai Marine Hotel', 'Marine Drive, Mumbai', 'Mumbai')
) AS seed(hotel_code, hotel_name, address_line1, city_name)
JOIN dbo.cities city ON city.city_name = seed.city_name AND city.country = 'India';

INSERT INTO dbo.room_types (
    hotel_id,
    type_code,
    type_name,
    description,
    max_occupancy,
    base_nightly_rate
)
SELECT hotel.hotel_id,
       room_seed.type_code,
       room_seed.type_name,
       room_seed.description,
       room_seed.max_occupancy,
       room_seed.base_nightly_rate
FROM dbo.hotels hotel
CROSS JOIN (VALUES
    ('STD', 'Standard Room', 'Comfortable standard room', 2, 2500.00),
    ('DLX', 'Deluxe Room', 'Spacious deluxe room', 3, 4000.00),
    ('STE', 'Executive Suite', 'Executive suite with living area', 4, 6500.00)
) AS room_seed(type_code, type_name, description, max_occupancy, base_nightly_rate)
WHERE hotel.hotel_status = 'ACTIVE';

INSERT INTO dbo.rooms (
    hotel_id,
    room_type_id,
    room_number,
    floor_number,
    room_status
)
SELECT room_type.hotel_id,
       room_type.room_type_id,
       CONCAT(room_type.type_code, '-', room_number.number_value),
       room_type.floor_number,
       'AVAILABLE'
FROM (
    SELECT room_type_id, hotel_id, type_code,
           CASE type_code WHEN 'STD' THEN 1 WHEN 'DLX' THEN 2 ELSE 3 END AS floor_number
    FROM dbo.room_types
) room_type
CROSS JOIN (VALUES ('01'), ('02'), ('03')) room_number(number_value);

COMMIT TRANSACTION;
GO

/* Verification */
SELECT city_id, city_name, state, country, city_status
FROM dbo.cities
ORDER BY city_id;

SELECT hotel_id, hotel_name, city_id, city, country, hotel_status
FROM dbo.hotels
ORDER BY hotel_id;

SELECT hotel.hotel_name, city.city_name, COUNT(room.room_id) AS room_count
FROM dbo.hotels hotel
JOIN dbo.cities city ON city.city_id = hotel.city_id
JOIN dbo.rooms room ON room.hotel_id = hotel.hotel_id
GROUP BY hotel.hotel_name, city.city_name
ORDER BY city.city_name, hotel.hotel_name;
