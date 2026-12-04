-- Author:      Vladimir Kovtunov
-- Created:     05-12-2026
-- Version:     V2

ALTER TABLE orders
    ADD COLUMN pickup_point_id UUID,
    ADD COLUMN delivery_type   VARCHAR(20)

