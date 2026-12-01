-- Author:      Vladimir Kovtunov
-- Created:     02-12-2026
-- Version:     V1

ALTER TABLE order_items
    ADD COLUMN product_id UUID;
