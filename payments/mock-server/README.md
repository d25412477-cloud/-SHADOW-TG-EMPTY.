# StalkerGram payment mock server

**Sandbox only. This does not accept money and does not connect to Telegram.**

This isolated Node.js server lets developers test the future StalkerGram-only checkout API without entering card or bank details. It binds to `127.0.0.1` by default and keeps orders and balances in memory; restarting it clears all test data.

## Run locally

Requires Node.js 20 or newer.

```sh
npm test
npm start
```

Optional catalogue is supplied by the server operator through `STALKTG_CATALOG_JSON`. Prices are integer Ukrainian kopiykas and are calculated by the server, never accepted from the Android client. Example for local testing only:

```sh
STALKTG_CATALOG_JSON='[{"productId":"demo-coins-10","kind":"stars","title":"10 demo credits","description":"Not Telegram Stars","priceKopecks":1000,"currency":"UAH","credits":10,"assetCode":"STALKERGRAM_CREDITS","active":true}]' npm start
```

The local test token is `local-sandbox-user-token`. It is intentionally unsuitable for deployment.

## Routes

- `GET /health`
- `GET /v1/stalktg/catalog`
- `POST /v1/stalktg/orders`
- `GET /v1/stalktg/orders/:orderId`
- `GET /v1/stalktg/history`
- `GET /v1/stalktg/wallet`
- `POST /v1/stalktg/dev/mock-confirm/:orderId` — local simulation only; requires header `x-sandbox-confirm: local-test-only`.

Every response is labelled `SANDBOX_ONLY` where applicable. The mock confirmation route is disabled when `NODE_ENV=production`. The server refuses to start in production mode.

## Not production-ready

This server has no persistent database, real user authentication, payment provider, signed provider webhook, refunds, reconciliation, rate limiting, or deployment configuration. Do not expose it to the internet or use it to accept real money. Production checkout requires a legal adult account owner to select a provider and control the merchant and hosting accounts. Provider secrets must stay on the server, never in the APK or GitHub.
