-- Seed catalog (idempotent: only inserts if products table is empty)
INSERT INTO products (name, description, price, category, image_url, stock)
SELECT * FROM (VALUES
  ('Mechanical Keyboard',  'Hot-swappable 75% keyboard with PBT keycaps.',          129.00, 'electronics', 'https://picsum.photos/seed/kb/400/300',     20),
  ('Noise-Cancel Headphones','Over-ear ANC, 30h battery.',                          199.00, 'electronics', 'https://picsum.photos/seed/hp/400/300',     15),
  ('Espresso Beans 1kg',  'Single-origin Ethiopian, medium roast.',                  24.50, 'grocery',     'https://picsum.photos/seed/co/400/300',     50),
  ('Yoga Mat',             '6mm cushioned, eco-friendly TPE.',                       39.00, 'fitness',     'https://picsum.photos/seed/yo/400/300',     30),
  ('Notebook A5',          'Dotted, 240 pages, hard cover.',                         12.00, 'stationery',  'https://picsum.photos/seed/nb/400/300',     80),
  ('Desk Lamp',            'Warm/cool LED, USB-C charging.',                         45.00, 'home',        'https://picsum.photos/seed/dl/400/300',     25)
) AS v(name, description, price, category, image_url, stock)
WHERE NOT EXISTS (SELECT 1 FROM products);
