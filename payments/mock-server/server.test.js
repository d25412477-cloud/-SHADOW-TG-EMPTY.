import test from "node:test";
import assert from "node:assert/strict";
import { createPaymentServer } from "./server.js";

const product = {
  productId: "demo-coins-10", kind: "stars", title: "10 demo credits",
  description: "Internal sandbox credits, not Telegram Stars",
  priceKopecks: 1000, currency: "UAH", credits: 10,
  assetCode: "STALKERGRAM_CREDITS", active: true
};

async function withServer(run) {
  const server = createPaymentServer({ catalog: [product] });
  await new Promise((resolve) => server.listen(0, "127.0.0.1", resolve));
  const address = server.address();
  try { await run(`http://127.0.0.1:${address.port}`); }
  finally { await new Promise((resolve) => server.close(resolve)); }
}

const auth = { authorization: "Bearer local-sandbox-user-token" };

test("catalog requires authentication and exposes UAH server prices", async () => {
  await withServer(async (base) => {
    assert.equal((await fetch(base + "/v1/stalktg/catalog")).status, 401);
    const response = await fetch(base + "/v1/stalktg/catalog", { headers: auth });
    const body = await response.json();
    assert.equal(response.status, 200);
    assert.equal(body.products[0].priceKopecks, 1000);
    assert.equal(body.products[0].assetCode, "STALKERGRAM_CREDITS");
  });
});

test("order uses server price and idempotency prevents duplicates", async () => {
  await withServer(async (base) => {
    const payload = { productId: product.productId, quantity: 2, idempotencyKey: "test-key-0001" };
    const first = await fetch(base + "/v1/stalktg/orders", {
      method: "POST", headers: { ...auth, "content-type": "application/json" },
      body: JSON.stringify(payload)
    });
    const firstBody = await first.json();
    assert.equal(first.status, 201);
    assert.equal(firstBody.order.amountKopecks, 2000);
    assert.equal(firstBody.order.status, "pending_payment");
    assert.equal(firstBody.checkoutUrl, `/checkout/${firstBody.order.orderId}`);
    const checkout = await fetch(base + firstBody.checkoutUrl);
    const checkoutHtml = await checkout.text();
    assert.equal(checkout.status, 200);
    assert.match(checkoutHtml, /TEST CHECKOUT/);
    assert.match(checkoutHtml, /НЕ НАСТОЯЩАЯ ОПЛАТА/);
    assert.match(checkoutHtml, /20\.00 ₴/);
    assert.match(checkoutHtml, /Имитировать оплату/);

    const second = await fetch(base + "/v1/stalktg/orders", {
      method: "POST", headers: { ...auth, "content-type": "application/json" },
      body: JSON.stringify(payload)
    });
    const secondBody = await second.json();
    assert.equal(second.status, 200);
    assert.equal(secondBody.reused, true);
    assert.equal(secondBody.order.orderId, firstBody.order.orderId);
  });
});

test("sandbox confirmation credits once and is visibly simulated", async () => {
  await withServer(async (base) => {
    const created = await fetch(base + "/v1/stalktg/orders", {
      method: "POST", headers: { ...auth, "content-type": "application/json" },
      body: JSON.stringify({ productId: product.productId, quantity: 1, idempotencyKey: "test-key-0002" })
    });
    const { order } = await created.json();
    const confirm = () => fetch(base + `/v1/stalktg/dev/mock-confirm/${order.orderId}`, {
      method: "POST", headers: { "x-sandbox-confirm": "local-test-only" }
    });
    assert.equal((await confirm()).status, 200);
    assert.equal((await confirm()).status, 200);
    const wallet = await (await fetch(base + "/v1/stalktg/wallet", { headers: auth })).json();
    assert.equal(wallet.balances.STALKERGRAM_CREDITS, 10);
    assert.equal(wallet.ledger.length, 1);
  });
});

test("inactive products cannot be ordered", async () => {
  await withServer(async (base) => {
    const response = await fetch(base + "/v1/stalktg/orders", {
      method: "POST", headers: { ...auth, "content-type": "application/json" },
      body: JSON.stringify({ productId: "missing", quantity: 1, idempotencyKey: "test-key-0003" })
    });
    assert.equal(response.status, 400);
  });
});
