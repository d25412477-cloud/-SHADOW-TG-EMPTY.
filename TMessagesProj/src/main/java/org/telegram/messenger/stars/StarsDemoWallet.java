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
 * Local-only Stars prototype for UI development.
 *
 * IMPORTANT:
 * - This is demo storage, not a real wallet.
 * - SharedPreferences can be edited or cleared on the device.
 * - Never use this class to grant purchased Stars or authorize purchases.
 * - A production wallet must be backed by a trusted server and verified receipts.
 */
public final class StarsDemoWallet {
    private static final String PREFS = "stalktg_stars_demo";
    private static final String KEY_BALANCE = "balance";
    private static final String KEY_HISTORY = "history";
    private static final int MAX_HISTORY = 50;

    private final SharedPreferences preferences;

    public StarsDemoWallet(Context context) {
        preferences = context.getApplicationContext()
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    /** Returns the local demo balance. It has no monetary value. */
    public synchronized long getBalance() {
        return Math.max(0L, preferences.getLong(KEY_BALANCE, 0L));
    }

    /**
     * Adds demo Stars for testing screens only.
     * This method must not be connected to a real payment button.
     */
    public synchronized boolean addDemoStars(long amount) {
        if (amount <= 0 || amount > 1_000_000L) {
            return false;
        }
        long current = getBalance();
        if (Long.MAX_VALUE - current < amount) {
            return false;
        }
        long updated = current + amount;
        preferences.edit().putLong(KEY_BALANCE, updated).apply();
        appendHistory("demo_add", amount, updated);
        return true;
    }

    /** Spends demo Stars locally. Returns false when the amount is invalid or insufficient. */
    public synchronized boolean spendDemoStars(long amount) {
        if (amount <= 0) {
            return false;
        }
        long current = getBalance();
        if (current < amount) {
            return false;
        }
        long updated = current - amount;
        preferences.edit().putLong(KEY_BALANCE, updated).apply();
        appendHistory("demo_spend", -amount, updated);
        return true;
    }

    /** Returns a copy of the recent demo transaction history, newest first. */
    public synchronized List<String> getHistory() {
        String raw = preferences.getString(KEY_HISTORY, "[]");
        ArrayList<String> result = new ArrayList<>();
        try {
            JSONArray array = new JSONArray(raw);
            for (int i = array.length() - 1; i >= 0; i--) {
                JSONObject item = array.optJSONObject(i);
                if (item != null) {
                    result.add(item.toString());
                }
            }
        } catch (JSONException ignored) {
            // A damaged demo history should not prevent the app from opening.
        }
        return Collections.unmodifiableList(result);
    }

    private void appendHistory(String type, long delta, long balanceAfter) {
        JSONArray array;
        try {
            array = new JSONArray(preferences.getString(KEY_HISTORY, "[]"));
        } catch (JSONException ignored) {
            array = new JSONArray();
        }

        JSONObject item = new JSONObject();
        try {
            item.put("type", type);
            item.put("delta", delta);
            item.put("balanceAfter", balanceAfter);
            item.put("time", System.currentTimeMillis());
            array.put(item);
        } catch (JSONException ignored) {
            return;
        }

        JSONArray trimmed = new JSONArray();
        int start = Math.max(0, array.length() - MAX_HISTORY);
        for (int i = start; i < array.length(); i++) {
            trimmed.put(array.opt(i));
        }
        preferences.edit().putString(KEY_HISTORY, trimmed.toString()).apply();
    }
}
