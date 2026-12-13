/* Forward migration for payment SUCCESS status. */

IF OBJECT_ID(N'dbo.payments', N'U') IS NOT NULL
BEGIN
    IF EXISTS (SELECT 1 FROM sys.check_constraints WHERE name = N'ck_payments_status' AND parent_object_id = OBJECT_ID(N'dbo.payments'))
        ALTER TABLE dbo.payments DROP CONSTRAINT ck_payments_status;

    ALTER TABLE dbo.payments ADD CONSTRAINT ck_payments_status
        CHECK (payment_status IN ('PENDING', 'AUTHORIZED', 'SUCCESS', 'PAID', 'FAILED', 'REFUNDED'));
END;
GO
