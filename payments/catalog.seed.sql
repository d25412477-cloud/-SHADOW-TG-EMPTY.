-- STALKTG internal Stars catalogue (development seed only).
-- Amounts are UAH kopiykas: 1 UAH = 100 kopiykas.
-- These are STALKTG app credits, not official Telegram Stars.
-- The server must load prices from this table; never trust client-supplied prices.

INSERT INTO payment_products
  (product_id, kind, title, description, price_kopecks, currency, quantity, active)
VALUES
  ('stalktg_stars_50',   'stars', '50 Stars',   '50 internal STALKTG Stars',   5000,   'UAH', 50,   TRUE),
  ('stalktg_stars_100',  'stars', '100 Stars',  '100 internal STALKTG Stars',  10000,  'UAH', 100,  TRUE),
  ('stalktg_stars_250',  'stars', '250 Stars',  '250 internal STALKTG Stars',  25000,  'UAH', 250,  TRUE),
  ('stalktg_stars_500',  'stars', '500 Stars',  '500 internal STALKTG Stars',  50000,  'UAH', 500,  TRUE),
  ('stalktg_stars_1000', 'stars', '1 000 Stars','1 000 internal STALKTG Stars',100000, 'UAH', 1000, TRUE)
ON CONFLICT (product_id) DO UPDATE SET
  title = EXCLUDED.title,
  description = EXCLUDED.description,
  price_kopecks = EXCLUDED.price_kopecks,
  currency = EXCLUDED.currency,
  quantity = EXCLUDED.quantity,
  active = EXCLUDED.active,
  updated_at = now();
