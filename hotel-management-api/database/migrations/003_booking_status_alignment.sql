/* Forward migration for databases that already applied 001_hotel_booking_schema.sql. */

IF OBJECT_ID(N'dbo.bookings', N'U') IS NOT NULL
BEGIN
    IF EXISTS (
        SELECT 1
        FROM sys.check_constraints
        WHERE name = N'ck_bookings_status'
          AND parent_object_id = OBJECT_ID(N'dbo.bookings')
    )
        ALTER TABLE dbo.bookings DROP CONSTRAINT ck_bookings_status;

    DECLARE @bookingStatusConstraint sysname;
    SELECT TOP (1) @bookingStatusConstraint = name
    FROM sys.check_constraints
    WHERE parent_object_id = OBJECT_ID(N'dbo.bookings')
      AND definition LIKE N'%booking_status%'
      AND name <> N'ck_bookings_status';

    IF @bookingStatusConstraint IS NOT NULL
    BEGIN
      DECLARE @dropBookingStatusConstraint nvarchar(500) =
        N'ALTER TABLE dbo.bookings DROP CONSTRAINT ' + QUOTENAME(@bookingStatusConstraint);
      EXEC(@dropBookingStatusConstraint);
    END;

    ALTER TABLE dbo.bookings ADD CONSTRAINT ck_bookings_status
        CHECK (booking_status IN ('PENDING', 'PAYMENT_PENDING', 'HOLD', 'CONFIRMED', 'CANCELLED', 'EXPIRED', 'FAILED'));
END;
GO
