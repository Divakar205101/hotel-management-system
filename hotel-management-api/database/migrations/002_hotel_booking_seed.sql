/* HotelMS deterministic seed data for availability and booking tests. */

SET XACT_ABORT ON;
BEGIN TRANSACTION;

INSERT INTO dbo.hotels (hotel_code, hotel_name, address_line1, city, country, hotel_status)
SELECT seed.hotel_code, seed.hotel_name, seed.address_line1, seed.city, seed.country, seed.hotel_status
FROM (VALUES
    ('HMS-NYC', 'HotelMS Central', '100 Madison Avenue', 'New York', 'USA', 'ACTIVE'),
    ('HMS-MAL', 'HotelMS Seaside', '25 Ocean Drive', 'Malibu', 'USA', 'ACTIVE'),
    ('HMS-ASP', 'HotelMS Mountain Lodge', '8 Alpine Way', 'Aspen', 'USA', 'ACTIVE')
) AS seed(hotel_code, hotel_name, address_line1, city, country, hotel_status)
WHERE NOT EXISTS (SELECT 1 FROM dbo.hotels existing WHERE existing.hotel_code = seed.hotel_code);

INSERT INTO dbo.room_types (hotel_id, type_code, type_name, description, max_occupancy, base_nightly_rate)
SELECT hotel.hotel_id, seed.type_code, seed.type_name, seed.description, seed.max_occupancy, seed.base_nightly_rate
FROM (VALUES
    ('HMS-NYC', 'STD', 'Standard King', 'Comfortable king room', 2, 149.00),
    ('HMS-NYC', 'DLX', 'Deluxe City View', 'High-floor city view room', 3, 219.00),
    ('HMS-NYC', 'STE', 'Executive Suite', 'Separate living area and city view', 4, 349.00),
    ('HMS-MAL', 'STD', 'Standard Garden', 'Quiet garden-facing room', 2, 179.00),
    ('HMS-MAL', 'DLX', 'Deluxe Ocean View', 'Ocean-facing deluxe room', 3, 269.00),
    ('HMS-MAL', 'STE', 'Seaside Suite', 'Suite with private balcony', 4, 429.00),
    ('HMS-ASP', 'STD', 'Standard Lodge', 'Warm lodge room', 2, 159.00),
    ('HMS-ASP', 'DLX', 'Deluxe Mountain View', 'Mountain-facing deluxe room', 3, 239.00),
    ('HMS-ASP', 'STE', 'Alpine Suite', 'Suite with fireplace and view', 4, 389.00)
) AS seed(hotel_code, type_code, type_name, description, max_occupancy, base_nightly_rate)
JOIN dbo.hotels hotel ON hotel.hotel_code = seed.hotel_code
WHERE NOT EXISTS (
    SELECT 1 FROM dbo.room_types existing
    WHERE existing.hotel_id = hotel.hotel_id AND existing.type_code = seed.type_code
);

INSERT INTO dbo.rooms (hotel_id, room_type_id, room_number, floor_number, room_status)
SELECT hotel.hotel_id, room_type.room_type_id, seed.room_number, seed.floor_number, seed.room_status
FROM (VALUES
    ('HMS-NYC', 'STD', '101', 1, 'AVAILABLE'), ('HMS-NYC', 'STD', '102', 1, 'AVAILABLE'), ('HMS-NYC', 'STD', '103', 1, 'AVAILABLE'),
    ('HMS-NYC', 'DLX', '201', 2, 'AVAILABLE'), ('HMS-NYC', 'DLX', '202', 2, 'AVAILABLE'), ('HMS-NYC', 'STE', '301', 3, 'AVAILABLE'),
    ('HMS-MAL', 'STD', '101', 1, 'AVAILABLE'), ('HMS-MAL', 'STD', '102', 1, 'AVAILABLE'), ('HMS-MAL', 'STD', '103', 1, 'AVAILABLE'),
    ('HMS-MAL', 'DLX', '201', 2, 'AVAILABLE'), ('HMS-MAL', 'DLX', '202', 2, 'AVAILABLE'), ('HMS-MAL', 'STE', '301', 3, 'AVAILABLE'),
    ('HMS-ASP', 'STD', '101', 1, 'AVAILABLE'), ('HMS-ASP', 'STD', '102', 1, 'AVAILABLE'), ('HMS-ASP', 'STD', '103', 1, 'AVAILABLE'),
    ('HMS-ASP', 'DLX', '201', 2, 'AVAILABLE'), ('HMS-ASP', 'DLX', '202', 2, 'AVAILABLE'), ('HMS-ASP', 'STE', '301', 3, 'AVAILABLE')
) AS seed(hotel_code, type_code, room_number, floor_number, room_status)
JOIN dbo.hotels hotel ON hotel.hotel_code = seed.hotel_code
JOIN dbo.room_types room_type ON room_type.hotel_id = hotel.hotel_id AND room_type.type_code = seed.type_code
WHERE NOT EXISTS (
    SELECT 1 FROM dbo.rooms existing
    WHERE existing.hotel_id = hotel.hotel_id AND existing.room_number = seed.room_number
);

/* Booking fixtures require an existing application user and never create or alter one. */
DECLARE @seedUserId BIGINT = (SELECT TOP (1) user_id FROM dbo.users ORDER BY user_id);

IF @seedUserId IS NOT NULL AND NOT EXISTS (SELECT 1 FROM dbo.bookings WHERE booking_reference IN ('SEED-CONFIRMED-001', 'SEED-HOLD-001', 'SEED-CANCELLED-001'))
BEGIN
    INSERT INTO dbo.bookings (booking_reference, user_id, booking_status, check_in_date, check_out_date, guest_count, total_amount, hold_expires_at, confirmed_at, cancelled_at, created_at, updated_at)
    VALUES
        ('SEED-CONFIRMED-001', @seedUserId, 'CONFIRMED', '2026-09-10', '2026-09-12', 2, 298.00, NULL, SYSUTCDATETIME(), NULL, SYSUTCDATETIME(), SYSUTCDATETIME()),
        ('SEED-HOLD-001', @seedUserId, 'HOLD', '2026-09-11', '2026-09-13', 2, 438.00, DATEADD(MINUTE, 15, SYSUTCDATETIME()), NULL, NULL, SYSUTCDATETIME(), SYSUTCDATETIME()),
        ('SEED-CANCELLED-001', @seedUserId, 'CANCELLED', '2026-09-10', '2026-09-12', 2, 478.00, NULL, NULL, SYSUTCDATETIME(), SYSUTCDATETIME(), SYSUTCDATETIME());

    DECLARE @confirmedBookingId BIGINT = (SELECT booking_id FROM dbo.bookings WHERE booking_reference = 'SEED-CONFIRMED-001');
    DECLARE @holdBookingId BIGINT = (SELECT booking_id FROM dbo.bookings WHERE booking_reference = 'SEED-HOLD-001');
    DECLARE @cancelledBookingId BIGINT = (SELECT booking_id FROM dbo.bookings WHERE booking_reference = 'SEED-CANCELLED-001');
    DECLARE @nycStandardRoomId BIGINT = (SELECT room_id FROM dbo.rooms room JOIN dbo.hotels hotel ON hotel.hotel_id = room.hotel_id WHERE hotel.hotel_code = 'HMS-NYC' AND room.room_number = '101');
    DECLARE @nycDeluxeRoomId BIGINT = (SELECT room_id FROM dbo.rooms room JOIN dbo.hotels hotel ON hotel.hotel_id = room.hotel_id WHERE hotel.hotel_code = 'HMS-NYC' AND room.room_number = '201');
    DECLARE @malibuStandardRoomId BIGINT = (SELECT room_id FROM dbo.rooms room JOIN dbo.hotels hotel ON hotel.hotel_id = room.hotel_id WHERE hotel.hotel_code = 'HMS-MAL' AND room.room_number = '101');

    INSERT INTO dbo.booking_rooms (booking_id, room_id, check_in_date, check_out_date, nightly_rate)
    VALUES
        (@confirmedBookingId, @nycStandardRoomId, '2026-09-10', '2026-09-12', 149.00),
        (@holdBookingId, @nycStandardRoomId, '2026-09-11', '2026-09-13', 219.00),
        (@cancelledBookingId, @malibuStandardRoomId, '2026-09-10', '2026-09-12', 239.00);

    INSERT INTO dbo.payments (booking_id, amount, currency_code, payment_status, provider_reference, paid_at, created_at)
    VALUES
        (@confirmedBookingId, 298.00, 'USD', 'PAID', 'SEED-PAYMENT-001', SYSUTCDATETIME(), SYSUTCDATETIME()),
        (@holdBookingId, 438.00, 'USD', 'PENDING', NULL, NULL, SYSUTCDATETIME()),
        (@cancelledBookingId, 478.00, 'USD', 'REFUNDED', 'SEED-PAYMENT-003', SYSUTCDATETIME(), SYSUTCDATETIME());
END;

COMMIT TRANSACTION;
GO
