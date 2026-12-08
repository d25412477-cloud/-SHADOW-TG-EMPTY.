package org.telegram.messenger.stars;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Local-only STALKTG Stars prototype.
 * Demo balance has no monetary value and is not a wallet.
 * Never use local preferences to grant purchased currency.
 * Production purchases require a trusted backend and verified store receipts.
 */
public final class StarsDemoWallet {
    private static final String PREFS = "stalktg_stars_demo";
    private static final String BALANCE = "balance";
    private static final String HISTORY = "history";
    private static final int MAX_HISTORY = 50;
    private final SharedPreferences prefs;

    public StarsDemoWallet(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public synchronized long getBalance() {
        return Math.max(0L, prefs.getLong(BALANCE, 0L));
    }

    public synchronized boolean addDemoStars(long amount) {
        if (amount <= 0 || amount > 1_000_000L) return false;
        long before = getBalance();
        if (Long.MAX_VALUE - before < amount) return false;
        long after = before + amount;
        prefs.edit().putLong(BALANCE, after).apply();
        record("demo_add", amount, after);
        return true;
    }

    public synchronized boolean spendDemoStars(long amount) {
        long before = getBalance();
        if (amount <= 0 || before < amount) return false;
        long after = before - amount;
        prefs.edit().putLong(BALANCE, after).apply();
        record("demo_spend", -amount, after);
        return true;
    }

    public synchronized List<String> getHistory() {
        ArrayList<String> result = new ArrayList<>();
        try {
            JSONArray data = new JSONArray(prefs.getString(HISTORY, "[]"));
            for (int i = data.length() - 1; i >= 0; i--) {
                JSONObject row = data.optJSONObject(i);
                if (row != null) result.add(row.toString());
            }
        } catch (JSONException ignored) { }
        return Collections.unmodifiableList(result);
    }

    private void record(String type, long delta, long balanceAfter) {
        JSONArray data;
        try {
            data = new JSONArray(prefs.getString(HISTORY, "[]"));
        } catch (JSONException ignored) {
            data = new JSONArray();
        }
        JSONObject row = new JSONObject();
        try {
            row.put("type", type);
            row.put("delta", delta);
            row.put("balanceAfter", balanceAfter);
            row.put("time", System.currentTimeMillis());
            data.put(row);
        } catch (JSONException ignored) {
            return;
        }
        JSONArray trimmed = new JSONArray();
        for (int i = Math.max(0, data.length() - MAX_HISTORY); i < data.length(); i++) {
            trimmed.put(data.opt(i));
        }
        prefs.edit().putString(HISTORY, trimmed.toString()).apply();
    }
}
