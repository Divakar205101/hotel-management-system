/* Normalize existing hotel city text into a reusable city lookup table. */

IF OBJECT_ID(N'dbo.cities', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.cities (
        city_id BIGINT IDENTITY(1,1) NOT NULL,
        city_name VARCHAR(100) NOT NULL,
        state VARCHAR(100) NULL,
        country VARCHAR(100) NOT NULL,
        city_status VARCHAR(20) NOT NULL CONSTRAINT df_cities_status DEFAULT ('ACTIVE'),
        CONSTRAINT pk_cities PRIMARY KEY CLUSTERED (city_id),
        CONSTRAINT uq_cities_name_country UNIQUE (city_name, country),
        CONSTRAINT ck_cities_status CHECK (city_status IN ('ACTIVE', 'INACTIVE'))
    );
END;
GO

INSERT INTO dbo.cities (city_name, country, city_status)
SELECT DISTINCT hotel.city, hotel.country, 'ACTIVE'
FROM dbo.hotels hotel
WHERE NOT EXISTS (
    SELECT 1
    FROM dbo.cities city
    WHERE city.city_name = hotel.city
      AND city.country = hotel.country
);
GO

IF COL_LENGTH(N'dbo.hotels', N'city_id') IS NULL
    ALTER TABLE dbo.hotels ADD city_id BIGINT NULL;
GO

UPDATE hotel
SET city_id = city.city_id
FROM dbo.hotels hotel
JOIN dbo.cities city
  ON city.city_name = hotel.city
 AND city.country = hotel.country
WHERE hotel.city_id IS NULL;
GO

IF NOT EXISTS (SELECT 1 FROM sys.foreign_keys WHERE name = N'fk_hotels_cities')
    ALTER TABLE dbo.hotels ADD CONSTRAINT fk_hotels_cities FOREIGN KEY (city_id) REFERENCES dbo.cities (city_id);
GO

IF NOT EXISTS (SELECT 1 FROM dbo.hotels WHERE city_id IS NULL)
BEGIN
    IF EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'ix_hotels_city_status' AND object_id = OBJECT_ID(N'dbo.hotels'))
        DROP INDEX ix_hotels_city_status ON dbo.hotels;

    ALTER TABLE dbo.hotels ALTER COLUMN city_id BIGINT NOT NULL;
END;
GO

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'ix_cities_name_status' AND object_id = OBJECT_ID(N'dbo.cities'))
    CREATE INDEX ix_cities_name_status ON dbo.cities (city_name, city_status);
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'ix_hotels_city_status' AND object_id = OBJECT_ID(N'dbo.hotels'))
    CREATE INDEX ix_hotels_city_status ON dbo.hotels (city_id, hotel_status);
GO
