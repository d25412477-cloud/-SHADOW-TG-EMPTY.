# StalkerGram checkout prototype — sandbox only

This is a separate StalkerGram product checkout. It does not replace Telegram's native Stars purchase flow and cannot credit official Telegram Stars, Telegram Premium, or Telegram Gifts.

## Phase 1: safe sandbox prototype

The first runnable implementation must use a mock provider only:
- no real card entry;
- no bank redirects;
- no real-money charges;
- no claim that a simulated order is a real purchase;
- sandbox orders are visibly labelled TEST and never grant official Telegram entitlements.

## Proposed server contract

All endpoints require an authenticated server session. The Android app must not be trusted to supply a user identity, price, currency, or payment status.

- `GET /v1/stalktg/catalog` — return active StalkerGram-only products and server-calculated UAH prices.
- `POST /v1/stalktg/orders` — accept a product ID, quantity, and idempotency key; calculate the amount on the server and create a pending order.
- `GET /v1/stalktg/orders/{orderId}` — return the authenticated user's order status.
- `GET /v1/stalktg/history` — return the authenticated user's StalkerGram order history.
- `POST /v1/stalktg/webhooks/{provider}` — provider callback endpoint; production implementation must verify the provider signature, amount, currency, merchant order ID, and event idempotency before marking an order paid.

## Required order rules

1. Only the server creates an order and calculates its price from the trusted catalogue.
2. A client-side return URL, button click, or success screen never marks an order paid.
3. Production payment confirmation requires a valid signed provider webhook.
4. Webhook event IDs and merchant order IDs must be idempotent.
5. Ledger credits are append-only and issued once, after verified payment.
6. Refunds use compensating ledger entries; never erase payment history.
7. Do not store card numbers, CVV, banking passwords, or provider secrets in the APK or repository.

## Android integration boundary

Keep `StarsOptionsSheet` and `StarsController.buy(...)` unchanged. A future StalkerGram checkout must have its own clearly labelled entry point and product name, such as “StalkerGram balance”. It must not appear to be an alternative way to buy official Telegram Stars.

## Before production

A legal adult account owner must select and contract with the payment provider, control the merchant account, and approve the server hosting and compliance setup. Provider-specific implementation must follow that provider's current official documentation. Do not enable live charges until server authentication, signed webhooks, refunds, support, privacy disclosures, and reconciliation have been reviewed and tested.
