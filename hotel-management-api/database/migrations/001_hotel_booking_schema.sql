/* HotelMS hotel availability and booking schema for SQL Server. */

IF OBJECT_ID(N'dbo.payments', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.payments (
        payment_id BIGINT IDENTITY(1,1) NOT NULL,
        booking_id BIGINT NOT NULL,
        amount DECIMAL(12,2) NOT NULL,
        currency_code CHAR(3) NOT NULL CONSTRAINT df_payments_currency DEFAULT ('USD'),
        payment_status VARCHAR(20) NOT NULL,
        provider_reference VARCHAR(100) NULL,
        paid_at DATETIME2(3) NULL,
        created_at DATETIME2(3) NOT NULL CONSTRAINT df_payments_created_at DEFAULT (SYSUTCDATETIME()),
        CONSTRAINT pk_payments PRIMARY KEY CLUSTERED (payment_id),
        CONSTRAINT ck_payments_amount CHECK (amount >= 0),
        CONSTRAINT ck_payments_status CHECK (payment_status IN ('PENDING', 'AUTHORIZED', 'SUCCESS', 'PAID', 'FAILED', 'REFUNDED'))
    );
END;
GO

IF OBJECT_ID(N'dbo.booking_rooms', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.booking_rooms (
        booking_room_id BIGINT IDENTITY(1,1) NOT NULL,
        booking_id BIGINT NOT NULL,
        room_id BIGINT NOT NULL,
        check_in_date DATE NOT NULL,
        check_out_date DATE NOT NULL,
        nightly_rate DECIMAL(12,2) NOT NULL,
        CONSTRAINT pk_booking_rooms PRIMARY KEY CLUSTERED (booking_room_id),
        CONSTRAINT uq_booking_rooms_booking_room UNIQUE (booking_id, room_id),
        CONSTRAINT ck_booking_rooms_dates CHECK (check_out_date > check_in_date),
        CONSTRAINT ck_booking_rooms_rate CHECK (nightly_rate >= 0)
    );
END;
GO

IF OBJECT_ID(N'dbo.bookings', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.bookings (
        booking_id BIGINT IDENTITY(1,1) NOT NULL,
        booking_reference VARCHAR(30) NOT NULL,
        user_id BIGINT NOT NULL,
        booking_status VARCHAR(20) NOT NULL,
        check_in_date DATE NOT NULL,
        check_out_date DATE NOT NULL,
        guest_count INT NOT NULL,
        total_amount DECIMAL(12,2) NOT NULL,
        hold_expires_at DATETIME2(3) NULL,
        confirmed_at DATETIME2(3) NULL,
        cancelled_at DATETIME2(3) NULL,
        created_at DATETIME2(3) NOT NULL CONSTRAINT df_bookings_created_at DEFAULT (SYSUTCDATETIME()),
        updated_at DATETIME2(3) NOT NULL CONSTRAINT df_bookings_updated_at DEFAULT (SYSUTCDATETIME()),
        CONSTRAINT pk_bookings PRIMARY KEY CLUSTERED (booking_id),
        CONSTRAINT uq_bookings_reference UNIQUE (booking_reference),
        CONSTRAINT ck_bookings_status CHECK (booking_status IN ('PENDING', 'PAYMENT_PENDING', 'HOLD', 'CONFIRMED', 'CANCELLED', 'EXPIRED', 'FAILED')),
        CONSTRAINT ck_bookings_dates CHECK (check_out_date > check_in_date),
        CONSTRAINT ck_bookings_guests CHECK (guest_count > 0),
        CONSTRAINT ck_bookings_total CHECK (total_amount >= 0),
        CONSTRAINT ck_bookings_hold_expiry CHECK (booking_status <> 'HOLD' OR hold_expires_at IS NOT NULL)
    );
END;
GO

IF OBJECT_ID(N'dbo.rooms', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.rooms (
        room_id BIGINT IDENTITY(1,1) NOT NULL,
        hotel_id BIGINT NOT NULL,
        room_type_id BIGINT NOT NULL,
        room_number VARCHAR(20) NOT NULL,
        floor_number INT NULL,
        room_status VARCHAR(20) NOT NULL CONSTRAINT df_rooms_status DEFAULT ('AVAILABLE'),
        CONSTRAINT pk_rooms PRIMARY KEY CLUSTERED (room_id),
        CONSTRAINT uq_rooms_hotel_number UNIQUE (hotel_id, room_number),
        CONSTRAINT ck_rooms_status CHECK (room_status IN ('AVAILABLE', 'OUT_OF_SERVICE', 'MAINTENANCE'))
    );
END;
GO

IF OBJECT_ID(N'dbo.room_types', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.room_types (
        room_type_id BIGINT IDENTITY(1,1) NOT NULL,
        hotel_id BIGINT NOT NULL,
        type_code VARCHAR(30) NOT NULL,
        type_name VARCHAR(100) NOT NULL,
        description VARCHAR(500) NULL,
        max_occupancy INT NOT NULL,
        base_nightly_rate DECIMAL(12,2) NOT NULL,
        CONSTRAINT pk_room_types PRIMARY KEY CLUSTERED (room_type_id),
        CONSTRAINT uq_room_types_hotel_code UNIQUE (hotel_id, type_code),
        CONSTRAINT ck_room_types_occupancy CHECK (max_occupancy > 0),
        CONSTRAINT ck_room_types_rate CHECK (base_nightly_rate >= 0)
    );
END;
GO

IF OBJECT_ID(N'dbo.hotels', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.hotels (
        hotel_id BIGINT IDENTITY(1,1) NOT NULL,
        hotel_code VARCHAR(30) NOT NULL,
        hotel_name VARCHAR(150) NOT NULL,
        address_line1 VARCHAR(200) NOT NULL,
        city VARCHAR(100) NOT NULL,
        country VARCHAR(100) NOT NULL,
        hotel_status VARCHAR(20) NOT NULL CONSTRAINT df_hotels_status DEFAULT ('ACTIVE'),
        CONSTRAINT pk_hotels PRIMARY KEY CLUSTERED (hotel_id),
        CONSTRAINT uq_hotels_code UNIQUE (hotel_code),
        CONSTRAINT ck_hotels_status CHECK (hotel_status IN ('ACTIVE', 'INACTIVE'))
    );
END;
GO

IF NOT EXISTS (SELECT 1 FROM sys.foreign_keys WHERE name = N'fk_room_types_hotels')
    ALTER TABLE dbo.room_types ADD CONSTRAINT fk_room_types_hotels FOREIGN KEY (hotel_id) REFERENCES dbo.hotels (hotel_id);
GO
IF NOT EXISTS (SELECT 1 FROM sys.foreign_keys WHERE name = N'fk_rooms_hotels')
    ALTER TABLE dbo.rooms ADD CONSTRAINT fk_rooms_hotels FOREIGN KEY (hotel_id) REFERENCES dbo.hotels (hotel_id);
GO
IF NOT EXISTS (SELECT 1 FROM sys.foreign_keys WHERE name = N'fk_rooms_room_types')
    ALTER TABLE dbo.rooms ADD CONSTRAINT fk_rooms_room_types FOREIGN KEY (room_type_id) REFERENCES dbo.room_types (room_type_id);
GO
IF NOT EXISTS (SELECT 1 FROM sys.foreign_keys WHERE name = N'fk_bookings_users')
    ALTER TABLE dbo.bookings ADD CONSTRAINT fk_bookings_users FOREIGN KEY (user_id) REFERENCES dbo.users (user_id);
GO
IF NOT EXISTS (SELECT 1 FROM sys.foreign_keys WHERE name = N'fk_booking_rooms_bookings')
    ALTER TABLE dbo.booking_rooms ADD CONSTRAINT fk_booking_rooms_bookings FOREIGN KEY (booking_id) REFERENCES dbo.bookings (booking_id);
GO
IF NOT EXISTS (SELECT 1 FROM sys.foreign_keys WHERE name = N'fk_booking_rooms_rooms')
    ALTER TABLE dbo.booking_rooms ADD CONSTRAINT fk_booking_rooms_rooms FOREIGN KEY (room_id) REFERENCES dbo.rooms (room_id);
GO
IF NOT EXISTS (SELECT 1 FROM sys.foreign_keys WHERE name = N'fk_payments_bookings')
    ALTER TABLE dbo.payments ADD CONSTRAINT fk_payments_bookings FOREIGN KEY (booking_id) REFERENCES dbo.bookings (booking_id);
GO

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'ix_rooms_type_status' AND object_id = OBJECT_ID(N'dbo.rooms'))
    CREATE INDEX ix_rooms_type_status ON dbo.rooms (room_type_id, room_status) INCLUDE (hotel_id, room_number);
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'ix_rooms_hotel_type' AND object_id = OBJECT_ID(N'dbo.rooms'))
    CREATE INDEX ix_rooms_hotel_type ON dbo.rooms (hotel_id, room_type_id) INCLUDE (room_status, room_number);
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'ix_bookings_user_status' AND object_id = OBJECT_ID(N'dbo.bookings'))
    CREATE INDEX ix_bookings_user_status ON dbo.bookings (user_id, booking_status, check_in_date DESC);
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'ix_booking_rooms_availability' AND object_id = OBJECT_ID(N'dbo.booking_rooms'))
    CREATE INDEX ix_booking_rooms_availability ON dbo.booking_rooms (room_id, check_in_date, check_out_date) INCLUDE (booking_id);
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'ix_bookings_active_dates' AND object_id = OBJECT_ID(N'dbo.bookings'))
    CREATE INDEX ix_bookings_active_dates ON dbo.bookings (booking_status, check_in_date, check_out_date) INCLUDE (hold_expires_at);
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'ix_payments_booking_status' AND object_id = OBJECT_ID(N'dbo.payments'))
    CREATE INDEX ix_payments_booking_status ON dbo.payments (booking_id, payment_status);
GO

/* Availability predicate for application queries:
   booking_status = CONFIRMED OR (booking_status = HOLD AND hold_expires_at > SYSUTCDATETIME())
   AND check_in_date < @requested_check_out
   AND check_out_date > @requested_check_in.
*/
