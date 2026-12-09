import http from "node:http";
import { randomUUID } from "node:crypto";

const html = (res, status, body) => {
  res.writeHead(status, {
    "content-type": "text/html; charset=utf-8",
    "cache-control": "no-store",
    "x-content-type-options": "nosniff",
    "content-security-policy": "default-src 'none'; style-src 'unsafe-inline'; script-src 'unsafe-inline'; connect-src 'self'; base-uri 'none'; form-action 'none'"
  });
  res.end(body);
};

const escapeHtml = (value) => String(value).replace(/[&<>"']/g, (char) => ({
  "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;"
}[char]));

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

      const checkoutMatch = url.pathname.startsWith("/checkout/") ? { 1: url.pathname.slice("/checkout/".length) } : null;
      if (req.method === "GET" && checkoutMatch) {
        const order = orders.get(checkoutMatch[1]);
        if (!order) return html(res, 404, "<!doctype html><title>Заказ не найден</title><h1>Заказ не найден</h1>");
        const amount = (order.amountKopecks / 100).toFixed(2);
        const safeId = escapeHtml(order.orderId);
        const safeTitle = escapeHtml(products.get(order.productId)?.title ?? order.productId);
        const status = order.status === "paid" ? "ТЕСТ УСПЕШНО СИМУЛИРОВАН" : "ОЖИДАЕТ ТЕСТОВОГО ПОДТВЕРЖДЕНИЯ";
        return html(res, 200, `<!doctype html>
<html lang="ru"><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<title>StalkerGram Checkout — TEST</title>
<style>
*{box-sizing:border-box}body{margin:0;background:#101512;color:#eef3ee;font:16px system-ui,sans-serif;display:grid;min-height:100vh;place-items:center;padding:20px}
main{width:min(100%,420px);background:#1b241e;border:1px solid #39483d;border-radius:22px;padding:24px}
.mark{color:#b7d6a2;font-weight:800;letter-spacing:2px}.test{display:inline-block;background:#5b4920;color:#ffe6a3;padding:6px 10px;border-radius:7px;font-size:12px;font-weight:800}
h1{font-size:25px;margin:18px 0 8px}.muted{color:#aab8ad}.line{display:flex;justify-content:space-between;gap:12px;padding:14px 0;border-bottom:1px solid #39483d}
.total{font-size:25px;font-weight:800}.notice{background:#2b352d;padding:12px;border-radius:10px;color:#d6e2d7;font-size:13px;line-height:1.45;margin:18px 0}
button{width:100%;border:0;border-radius:12px;padding:15px;background:#a9ca8d;color:#142015;font-size:16px;font-weight:800}
button:disabled{opacity:.55}#result{margin-top:14px;color:#cce6bd}
</style>
<main><div class="mark">☢ STALKERGRAM</div><p class="test">TEST CHECKOUT · НЕ НАСТОЯЩАЯ ОПЛАТА</p>
<h1>Подтверждение заказа</h1><p class="muted">Тестовая страница покупки</p>
<div class="line"><span>Товар</span><strong>${safeTitle}</strong></div>
<div class="line"><span>Количество</span><strong>${order.quantity}</strong></div>
<div class="line"><span>Номер заказа</span><strong>${safeId.slice(0,8)}</strong></div>
<div class="line"><span>К оплате</span><strong class="total">${amount} ₴</strong></div>
<div class="notice">Это демонстрация. Деньги не списываются, банковские данные не запрашиваются. Подтверждение изменит только тестовый статус заказа.</div>
<p id="status" class="muted">${status}</p>
<button id="confirm" ${order.status === "paid" ? "disabled" : ""}>Имитировать оплату (TEST)</button>
<div id="result" role="status"></div></main>
<script>
const id=${JSON.stringify(order.orderId)};
document.getElementById("confirm").addEventListener("click",async()=>{
 const button=document.getElementById("confirm"), result=document.getElementById("result");
 button.disabled=true; result.textContent="Проверяем тестовый заказ…";
 try{
  const response=await fetch("/v1/stalktg/dev/mock-confirm/"+encodeURIComponent(id),{method:"POST",headers:{"x-sandbox-confirm":"local-test-only"}});
  const data=await response.json();
  if(!response.ok) throw new Error(data.error||"Не удалось подтвердить");
  document.getElementById("status").textContent="ТЕСТ УСПЕШНО СИМУЛИРОВАН";
  result.textContent="Готово. Реального списания не было.";
 }catch(error){result.textContent=error.message;button.disabled=false;}
});
</script></html>`);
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
        return json(res, 201, { order, checkoutUrl: `/checkout/${order.orderId}`,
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
