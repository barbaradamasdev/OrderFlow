CREATE TABLE orders (
    id BIGINT PRIMARY KEY,
    customer_code BIGINT NOT NULL,
    amount NUMERIC(19, 2) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_orders_amount CHECK (amount >= 0)
);