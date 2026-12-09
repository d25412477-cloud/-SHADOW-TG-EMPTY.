import http from "node:http";
import { randomUUID } from "node:crypto";

const json = (res, status, body) => {
  res.writeHead(status, {
    "content-type": "application/json; charset=utf-8",
    "cache-control": "no-store",
    "x-content-type-options": "nosniff"
  });
  res.end(JSON.stringify(body));
};

async function readJson(req) {
  let raw = "";
  for await (const chunk of req) {
    raw += chunk;
    if (raw.length > 16_384) throw new Error("Request body too large");
  }
  return raw ? JSON.parse(raw) : {};
}

export function createPaymentServer({
  catalog = [],
  authToken = "local-sandbox-user-token",
  sandboxConfirmEnabled = true
} = {}) {
  const products = new Map(catalog.map((item) => [item.productId, { ...item }]));
  const orders = new Map();
  const idempotency = new Map();
  const ledger = [];

  const server = http.createServer(async (req, res) => {
    try {
      const url = new URL(req.url ?? "/", "http://127.0.0.1");
      if (req.method === "GET" && url.pathname === "/health") {
        return json(res, 200, { ok: true, mode: "SANDBOX_ONLY" });
      }

      const isDevConfirm = req.method === "POST" &&
        url.pathname.startsWith("/v1/stalktg/dev/mock-confirm/");
      const needsAuth = url.pathname.startsWith("/v1/stalktg/") && !isDevConfirm;
      if (needsAuth && req.headers.authorization !== `Bearer ${authToken}`) {
        return json(res, 401, { error: "unauthorized" });
      }

      if (req.method === "GET" && url.pathname === "/v1/stalktg/catalog") {
        const active = [...products.values()]
          .filter((p) => p.active === true && Number.isSafeInteger(p.priceKopecks) && p.priceKopecks > 0)
          .map(({ productId, kind, title, description = "", priceKopecks, currency = "UAH", credits, assetCode }) =>
            ({ productId, kind, title, description, priceKopecks, currency, credits, assetCode }));
        return json(res, 200, { mode: "SANDBOX_ONLY", currency: "UAH", products: active });
      }

      if (req.method === "POST" && url.pathname === "/v1/stalktg/orders") {
        const body = await readJson(req);
        const userId = "sandbox-user";
        const product = products.get(body.productId);
        if (!product || product.active !== true || !Number.isSafeInteger(product.priceKopecks) ||
            product.priceKopecks <= 0 || !Number.isSafeInteger(product.credits) || product.credits <= 0 ||
            typeof product.assetCode !== "string" || !product.assetCode) {
          return json(res, 400, { error: "product_unavailable" });
        }
        const quantity = body.quantity;
        const key = body.idempotencyKey;
        if (!Number.isSafeInteger(quantity) || quantity < 1 || quantity > 100 ||
            typeof key !== "string" || key.length < 8 || key.length > 100) {
          return json(res, 400, { error: "invalid_order" });
        }
        const idKey = `${userId}:${key}`;
        const previous = idempotency.get(idKey);
        if (previous) return json(res, 200, { order: previous, reused: true });

        const amountKopecks = product.priceKopecks * quantity;
        if (!Number.isSafeInteger(amountKopecks)) return json(res, 400, { error: "amount_out_of_range" });
        const order = {
          orderId: randomUUID(), userId, productId: product.productId,
          productKind: product.kind, quantity, amountKopecks, currency: "UAH",
          credits: product.credits * quantity, assetCode: product.assetCode,
          status: "pending_payment", mode: "SANDBOX_ONLY",
          createdAt: new Date().toISOString()
        };
        orders.set(order.orderId, order);
        idempotency.set(idKey, order);
        return json(res, 201, { order, checkoutUrl: null,
          notice: "TEST ORDER ONLY — no money is charged." });
      }

      const orderMatch = url.pathname.match(/^\/v1\/stalktg\/orders\/([0-9a-f-]+)$/i);
      if (req.method === "GET" && orderMatch) {
        const order = orders.get(orderMatch[1]);
        if (!order || order.userId !== "sandbox-user") return json(res, 404, { error: "not_found" });
        return json(res, 200, { order });
      }

      if (req.method === "GET" && url.pathname === "/v1/stalktg/history") {
        return json(res, 200, { orders: [...orders.values()].filter((o) => o.userId === "sandbox-user") });
      }

      const confirmMatch = url.pathname.match(/^\/v1\/stalktg\/dev\/mock-confirm\/([0-9a-f-]+)$/i);
      if (req.method === "POST" && confirmMatch) {
        if (!sandboxConfirmEnabled || process.env.NODE_ENV === "production" ||
            req.headers["x-sandbox-confirm"] !== "local-test-only") {
          return json(res, 403, { error: "sandbox_confirmation_disabled" });
        }
        const order = orders.get(confirmMatch[1]);
        if (!order) return json(res, 404, { error: "not_found" });
        if (order.status !== "paid") {
          order.status = "paid";
          order.paidAt = new Date().toISOString();
          const alreadyCredited = ledger.some((entry) => entry.orderId === order.orderId);
          if (!alreadyCredited) ledger.push({
            ledgerId: randomUUID(), orderId: order.orderId,
            userId: order.userId, assetCode: order.assetCode,
            delta: order.credits, entryType: "sandbox_purchase_credit",
            createdAt: new Date().toISOString()
          });
        }
        return json(res, 200, { order, notice: "SIMULATED PAYMENT — not a real purchase." });
      }

      if (req.method === "GET" && url.pathname === "/v1/stalktg/wallet") {
        const totals = {};
        for (const entry of ledger) totals[entry.assetCode] = (totals[entry.assetCode] ?? 0) + entry.delta;
        return json(res, 200, { mode: "SANDBOX_ONLY", balances: totals, ledger });
      }

      return json(res, 404, { error: "not_found" });
    } catch (error) {
      const status = error.message === "Request body too large" ? 413 : 400;
      return json(res, status, { error: status === 413 ? "body_too_large" : "invalid_request" });
    }
  });
  return server;
}

const catalog = process.env.STALKTG_CATALOG_JSON
  ? JSON.parse(process.env.STALKTG_CATALOG_JSON)
  : [];
const port = Number(process.env.PORT || 8787);
const host = process.env.HOST || "127.0.0.1";

if (process.argv[1] && new URL(import.meta.url).pathname === process.argv[1]) {
  if (process.env.NODE_ENV === "production") {
    console.error("This mock server is sandbox-only and refuses production mode.");
    process.exit(1);
  }
  const server = createPaymentServer({ catalog });
  server.listen(port, host, () => {
    console.log(`StalkerGram payment sandbox listening at http://${host}:${port}`);
    console.log("SANDBOX ONLY: no real payments, no bank/card data.");
  });
}
