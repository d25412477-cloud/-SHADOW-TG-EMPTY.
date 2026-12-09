-- STALKTG Stars starter catalogue.
-- Prices are stored in integer kopiykas: 50 UAH = 5000.
-- This seeds the server-side catalogue only; it does not enable checkout or credit balances.
INSERT INTO payment_products
  (product_id, kind, title, description, price_kopecks, currency, quantity, active)
VALUES
  ('stalktg_stars_50',   'stars', '50 Stars',   'STALKTG in-app Stars',  5000, 'UAH',  50, TRUE),
  ('stalktg_stars_100',  'stars', '100 Stars',  'STALKTG in-app Stars', 10000, 'UAH', 100, TRUE),
  ('stalktg_stars_250',  'stars', '250 Stars',  'STALKTG in-app Stars', 25000, 'UAH', 250, TRUE),
  ('stalktg_stars_500',  'stars', '500 Stars',  'STALKTG in-app Stars', 50000, 'UAH', 500, TRUE),
  ('stalktg_stars_1000', 'stars', '1000 Stars', 'STALKTG in-app Stars',100000, 'UAH',1000, TRUE)
ON CONFLICT (product_id) DO UPDATE SET
  title = EXCLUDED.title,
  description = EXCLUDED.description,
  price_kopecks = EXCLUDED.price_kopecks,
  currency = EXCLUDED.currency,
  quantity = EXCLUDED.quantity,
  active = EXCLUDED.active,
  updated_at = now();
