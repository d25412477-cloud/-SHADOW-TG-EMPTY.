package org.telegram.messenger;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Local-only prototype for the STALKTG Stars interface.
 *
 * IMPORTANT: This is a UI-development demo, not a real wallet.
 * SharedPreferences can be changed on the device and must never be used
 * as the source of truth for purchases, transfers, refunds, or paid goods.
 * Real balances require a trusted backend and verified payment receipts.
 */
public final class StalktgDemoStarsWallet {
    private static final String PREFS = "stalktg_demo_stars";
    private static final String KEY_BALANCE = "balance";
    private static final String KEY_HISTORY = "history";
    private static final int HISTORY_LIMIT = 50;

    private final SharedPreferences preferences;

    public StalktgDemoStarsWallet(Context context) {
        preferences = context.getApplicationContext()
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    /** Returns the local demo balance. It has no monetary value. */
    public synchronized long getDemoBalance() {
        return Math.max(0L, preferences.getLong(KEY_BALANCE, 0L));
    }

    /**
     * Adds demo-only Stars for interface testing.
     * This method must not be connected to a real purchase flow.
     */
    public synchronized boolean addDemoStars(long amount, String note) {
        if (amount <= 0L || amount > 1_000_000L) {
            return false;
        }
        long current = getDemoBalance();
        if (Long.MAX_VALUE - current < amount) {
            return false;
        }
        long updated = current + amount;
        preferences.edit().putLong(KEY_BALANCE, updated).apply();
        appendHistory("demo_credit", amount, updated, note);
        return true;
    }

    /**
     * Spends demo-only Stars for local UI testing.
     * This does not authorize or deliver any real item.
     */
    public synchronized boolean spendDemoStars(long amount, String note) {
        if (amount <= 0L) {
            return false;
        }
        long current = getDemoBalance();
        if (amount > current) {
            return false;
        }
        long updated = current - amount;
        preferences.edit().putLong(KEY_BALANCE, updated).apply();
        appendHistory("demo_debit", -amount, updated, note);
        return true;
    }

    /** Returns a defensive copy of the local demo transaction history. */
    public synchronized JSONArray getDemoHistory() {
        String raw = preferences.getString(KEY_HISTORY, "[]");
        try {
            return new JSONArray(raw == null ? "[]" : raw);
        } catch (JSONException ignored) {
            return new JSONArray();
        }
    }

    private void appendHistory(String type, long change, long balance, String note) {
        JSONArray oldHistory = getDemoHistory();
        JSONArray nextHistory = new JSONArray();
        int start = Math.max(0, oldHistory.length() - HISTORY_LIMIT + 1);
        for (int i = start; i < oldHistory.length(); i++) {
            JSONObject item = oldHistory.optJSONObject(i);
            if (item != null) {
                nextHistory.put(item);
            }
        }
        JSONObject entry = new JSONObject();
        try {
            entry.put("type", type);
            entry.put("change", change);
            entry.put("balance_after", balance);
            entry.put("note", note == null ? "" : note);
            entry.put("created_at", System.currentTimeMillis());
            nextHistory.put(entry);
            preferences.edit().putString(KEY_HISTORY, nextHistory.toString()).apply();
        } catch (JSONException ignored) {
            // Keep the demo balance usable even if history serialization fails.
        }
    }
}
