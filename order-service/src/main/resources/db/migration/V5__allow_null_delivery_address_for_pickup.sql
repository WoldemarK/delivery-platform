-- Version: V5
-- Description: Allow null delivery address fields for pickup orders

ALTER TABLE orders
    ALTER COLUMN delivery_address DROP NOT NULL,
    ALTER COLUMN delivery_city DROP NOT NULL,
    ALTER COLUMN delivery_country_code DROP NOT NULL;