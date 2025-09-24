DELETE FROM offers;
DELETE FROM products;

INSERT INTO products (sku, name, unit_price) VALUES
                                                 ('APPLE', 'Apple', 30),
                                                 ('BANANA', 'Banana', 50),
                                                 ('PEACH', 'Peach', 60),
                                                 ('KIWI', 'Kiwi', 20);

INSERT INTO offers (sku, type, qty, price) VALUES
                                               ('APPLE', 'MULTI_BUY', 2, 45),
                                               ('BANANA', 'MULTI_BUY', 3, 130);
