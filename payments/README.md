# STALKTG Payments — foundation

Status: **development blueprint only**. Currency: Ukrainian hryvnia (UAH), stored as integer kopiykas. This folder does not process payments and does not grant Stars, Premium, or Gifts.

## Product catalog

- **Stars** — STALKTG's own in-app points. They are not Telegram Stars and cannot be used for official Telegram purchases.
- **Premium** — a future STALKTG subscription. The current local Premium demo is not a paid subscription and does not grant official Telegram Premium.
- **Gifts** — STALKTG catalogue items. Delivery must happen only after a server-confirmed order.

Prices must be loaded from the trusted server catalogue. The Android client must never decide the price or mark an order as paid.

## Order lifecycle

`created -> pending_payment -> paid -> fulfilled`

Other terminal states: `cancelled`, `expired`, `refunded`, `failed`.

Only a verified provider webhook may transition an order to `paid`. The webhook handler must verify the provider signature, amount, currency, merchant order ID, and idempotency before updating the ledger and fulfilling an item. Never trust a success screen or callback from the Android app.

## Database

See [schema.sql](schema.sql). Monetary values use integer kopiykas (for example, 1 UAH = 100 kopiykas). Keep an immutable order/payment audit trail. Do not store card numbers, CVV, banking passwords, or provider secrets in the app or repository.

## Planned API

- `GET /v1/payments/catalog` — public product list and prices in UAH.
- `POST /v1/payments/orders` — create a pending order; server calculates its price.
- `GET /v1/payments/orders/{id}` — fetch the authenticated user's order.
- `GET /v1/payments/history` — fetch the authenticated user's payment history.
- `POST /v1/payments/webhooks/{provider}` — provider-only signed callback; not implemented yet.

Every user endpoint requires a server-verified session. Never accept a Telegram user ID supplied only in the request body as proof of identity.

## Before real payments

1. An adult account owner selects and contracts with a supported payment provider.
2. Implement server-side checkout creation and signed webhook verification using that provider's official documentation.
3. Add authentication, rate limits, fraud checks, refund handling, reconciliation, privacy notice, and support process.
4. Test with the provider's sandbox first. Do not collect or store card data.
5. Obtain the required legal/accounting review before accepting real money.

No provider is connected, no live payment can be made, and no real-money balance is created by this foundation.
