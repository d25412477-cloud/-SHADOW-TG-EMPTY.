package org.telegram.ui;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.Components.LayoutHelper;

/**
 * STALKTG Stars catalogue. Visual-only purchase catalogue; real checkout is not connected yet.
 * These app credits are separate from official Telegram Stars.
 */
public class StalktgStarsPurchaseActivity extends BaseFragment {
    private static final int[] PACKAGES = {50, 100, 250, 500, 1000};
    // STALKTG display prices approved for this catalogue, in UAH.
    private static final int[] PRICES_UAH = {50, 100, 250, 500, 1000};
    private static final int BLUE = Color.rgb(51, 144, 236);
    private static final int TEXT = Color.rgb(34, 34, 34);
    private static final int MUTED = Color.rgb(112, 117, 121);
    private static final int LINE = Color.rgb(230, 233, 236);

    @Override
    public View createView(Context context) {
        ActionBar actionBar = getActionBar();
        actionBar.setBackButtonImage(R.drawable.ic_ab_back);
        actionBar.setTitle("Stars");
        actionBar.setAllowOverlayTitle(true);

        FrameLayout root = new FrameLayout(context);
        root.setBackgroundColor(Color.WHITE);
        fragmentView = root;

        ScrollView scroll = new ScrollView(context);
        scroll.setFillViewport(true);
        root.addView(scroll, LayoutHelper.createFrame(
                LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));

        LinearLayout content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(20), dp(18), dp(20), dp(24));
        scroll.addView(content, new ScrollView.LayoutParams(
                ScrollView.LayoutParams.MATCH_PARENT, ScrollView.LayoutParams.WRAP_CONTENT));

        TextView star = makeText(context, "★", 58, BLUE, true);
        star.setGravity(Gravity.CENTER);
        content.addView(star, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, dp(76), 0, 0, 0, 5));

        TextView title = makeText(context, "Stars", 24, TEXT, true);
        title.setGravity(Gravity.CENTER);
        content.addView(title, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 5));

        TextView subtitle = makeText(context,
                "Выберите количество Stars для StalkerGram", 14, MUTED, false);
        subtitle.setGravity(Gravity.CENTER);
        content.addView(subtitle, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, dp(12), 0, dp(12), 22));

        TextView section = makeText(context, "Выберите пакет", 14, MUTED, true);
        content.addView(section, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, dp(4), 0, 0, 8));

        LinearLayout list = new LinearLayout(context);
        list.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable listBackground = new GradientDrawable();
        listBackground.setColor(Color.WHITE);
        listBackground.setCornerRadius(dp(12));
        listBackground.setStroke(dp(1), LINE);
        list.setBackground(listBackground);
        content.addView(list, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        for (int i = 0; i < PACKAGES.length; i++) {
            final int index = i;
            LinearLayout row = new LinearLayout(context);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setPadding(dp(16), 0, dp(16), 0);
            row.setMinimumHeight(dp(62));

            TextView starIcon = makeText(context, "★", 23, BLUE, true);
            starIcon.setGravity(Gravity.CENTER);
            row.addView(starIcon, LayoutHelper.createLinear(34, 42, 0, 0, 12, 0));

            TextView amount = makeText(context, formatAmount(PACKAGES[i]) + " Stars", 16, TEXT, true);
            row.addView(amount, new LinearLayout.LayoutParams(0,
                    LayoutHelper.WRAP_CONTENT, 1));

            TextView price = makeText(context, formatPrice(PRICES_UAH[i]), 15, BLUE, true);
            price.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
            row.addView(price, LayoutHelper.createLinear(
                    LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT));

            row.setBackground(AndroidUtilities.getSelectorDrawable(Color.rgb(245, 248, 250), false));
            row.setOnClickListener(v -> showCheckoutNotice(index));
            list.addView(row, LayoutHelper.createLinear(
                    LayoutHelper.MATCH_PARENT, 62));

            if (i < PACKAGES.length - 1) {
                View divider = new View(context);
                divider.setBackgroundColor(LINE);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        LayoutHelper.MATCH_PARENT, dp(1));
                lp.leftMargin = dp(60);
                list.addView(divider, lp);
            }
        }

        TextView note = makeText(context,
                "Stars StalkerGram — внутренняя валюта приложения, отдельно от официальных Telegram Stars.",
                12, MUTED, false);
        note.setGravity(Gravity.CENTER);
        note.setPadding(dp(10), dp(16), dp(10), 0);
        content.addView(note, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        root.addView(actionBar, LayoutHelper.createFrame(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, Gravity.TOP));
        return fragmentView;
    }

    private void showCheckoutNotice(int index) {
        if (getParentActivity() == null) return;
        new AlertDialog.Builder(getParentActivity())
                .setTitle("Stars StalkerGram")
                .setMessage("Выбрано: " + formatAmount(PACKAGES[index]) + " Stars\n"
                        + "Цена: " + formatPrice(PRICES_UAH[index]) + "\n\n"
                        + "Собственная оплата StalkerGram ещё подключается. "
                        + "Сейчас деньги не списываются и Stars не зачисляются.")
                .setPositiveButton("Понятно", null)
                .show();
    }

    private String formatAmount(int amount) {
        return amount >= 1000 ? "1 000" : String.valueOf(amount);
    }

    private String formatPrice(int amount) {
        return String.format(java.util.Locale.US, "%,d", amount).replace(',', ' ') + ",00 ₴";
    }

    private TextView makeText(Context context, String value, int size, int color, boolean bold) {
        TextView view = new TextView(context);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        if (bold) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        view.setGravity(Gravity.CENTER_VERTICAL);
        return view;
    }
}
