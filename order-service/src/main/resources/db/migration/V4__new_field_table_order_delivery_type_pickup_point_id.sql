-- Author:      Vladimir Kovtunov
-- Created:     05-12-2026
-- Version:     V2

ALTER TABLE orders
    ADD COLUMN pickup_point_id UUID,
    ADD COLUMN delivery_type VARCHAR(30);

UPDATE orders SET delivery_type = 'HOME_DELIVERY';

ALTER TABLE orders
    ALTER COLUMN delivery_type SET NOT NULL;

ALTER TABLE orders
    ADD CONSTRAINT chk_orders_delivery_type
        CHECK (delivery_type IN ('PICKUP', 'HOME_DELIVERY'));

