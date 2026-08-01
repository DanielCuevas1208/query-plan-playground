INSERT INTO customers (id, segment) VALUES
    (42, 'standard'),
    (73, 'business'),
    (91, 'standard')
ON CONFLICT (id) DO NOTHING;

INSERT INTO orders (id, customer_id, order_day, total) VALUES
    (1001, 42, DATE '2026-01-10', 24.50),
    (1002, 42, DATE '2026-01-11', 18.00),
    (1003, 73, DATE '2026-01-11', 60.00),
    (1004, 91, DATE '2026-01-12', 12.25)
ON CONFLICT (id) DO NOTHING;