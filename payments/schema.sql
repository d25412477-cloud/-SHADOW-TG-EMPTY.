-- STALKTG Payments foundation — PostgreSQL
-- UAH values are integer kopiykas. This schema does not process payments.

CREATE TYPE stalktg_order_status AS ENUM (
  'created',
  'pending_payment',
  'paid',
  'fulfilled',
  'cancelled',
  'expired',
  'refunded',
  'failed'
);

CREATE TYPE stalktg_product_kind AS ENUM ('stars', 'premium', 'gift');

CREATE TABLE payment_products (
  product_id TEXT PRIMARY KEY,
  kind stalktg_product_kind NOT NULL,
  title TEXT NOT NULL,
  description TEXT NOT NULL DEFAULT '',
  price_kopecks BIGINT NOT NULL CHECK (price_kopecks >= 0),
  currency CHAR(3) NOT NULL DEFAULT 'UAH' CHECK (currency = 'UAH'),
  quantity BIGINT NOT NULL DEFAULT 1 CHECK (quantity > 0),
  active BOOLEAN NOT NULL DEFAULT TRUE,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE payment_orders (
  order_id UUID PRIMARY KEY,
  user_id BIGINT NOT NULL,
  product_id TEXT NOT NULL REFERENCES payment_products(product_id),
  product_kind stalktg_product_kind NOT NULL,
  quantity BIGINT NOT NULL CHECK (quantity > 0),
  amount_kopecks BIGINT NOT NULL CHECK (amount_kopecks >= 0),
  currency CHAR(3) NOT NULL DEFAULT 'UAH' CHECK (currency = 'UAH'),
  status stalktg_order_status NOT NULL DEFAULT 'created',
  provider TEXT,
  provider_order_id TEXT,
  idempotency_key TEXT NOT NULL,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  paid_at TIMESTAMPTZ,
  fulfilled_at TIMESTAMPTZ,
  UNIQUE (user_id, idempotency_key),
  UNIQUE (provider, provider_order_id)
);

CREATE INDEX payment_orders_user_history_idx
  ON payment_orders (user_id, created_at DESC);

CREATE TABLE payment_events (
  event_id UUID PRIMARY KEY,
  order_id UUID NOT NULL REFERENCES payment_orders(order_id),
  provider TEXT NOT NULL,
  provider_event_id TEXT NOT NULL,
  event_type TEXT NOT NULL,
  verified BOOLEAN NOT NULL DEFAULT FALSE,
  payload_sha256 CHAR(64) NOT NULL,
  received_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  UNIQUE (provider, provider_event_id)
);

-- Append-only ledger. Never edit or delete a posted entry to "fix" a balance;
-- add a compensating entry and preserve the audit trail.
CREATE TABLE wallet_ledger (
  ledger_id UUID PRIMARY KEY,
  user_id BIGINT NOT NULL,
  order_id UUID REFERENCES payment_orders(order_id),
  asset_code TEXT NOT NULL,
  delta BIGINT NOT NULL CHECK (delta <> 0),
  entry_type TEXT NOT NULL CHECK (entry_type IN (
    'purchase_credit', 'gift_debit', 'gift_credit', 'refund_reversal', 'admin_adjustment'
  )),
  created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX wallet_ledger_user_history_idx
  ON wallet_ledger (user_id, created_at DESC);

-- Do not expose database credentials to Android. Grant the application DB role
-- only the minimum required permissions. Enforce append-only ledger writes
-- with database permissions/triggers in the deployed environment.
