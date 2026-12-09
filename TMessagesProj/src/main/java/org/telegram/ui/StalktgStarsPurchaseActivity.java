package org.telegram.ui;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Typeface;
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
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.LayoutHelper;

/**
 * STALKTG Stars catalogue, styled to fit Telegram's native purchase screens.
 * This is a visual/test flow only until a trusted backend and payment provider exist.
 */
public class StalktgStarsPurchaseActivity extends BaseFragment {
    private static final int[] PACKAGES = {50, 100, 250, 500, 1000};
    // Indicative UAH prices for UI testing only; no payment is processed.
    private static final int[] PACKAGE_PRICES_UAH = {50, 100, 250, 500, 1000};
    private final LinearLayout[] packageViews = new LinearLayout[PACKAGES.length];
    private int selectedPackage = 1;

    @Override
    public View createView(Context context) {
        ActionBar actionBar = getActionBar();
        actionBar.setBackButtonImage(R.drawable.ic_ab_back);
        actionBar.setTitle("Stars");
        actionBar.setAllowOverlayTitle(true);

        FrameLayout root = new FrameLayout(context);
        root.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        fragmentView = root;

        ScrollView scroll = new ScrollView(context);
        scroll.setFillViewport(true);
        root.addView(scroll, LayoutHelper.createFrame(
                LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT, Gravity.TOP, 0, 56, 0, 76));
        root.addView(actionBar, LayoutHelper.createFrame(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, Gravity.TOP));

        LinearLayout content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(16), dp(20), dp(16), dp(24));
        scroll.addView(content, new ScrollView.LayoutParams(
                ScrollView.LayoutParams.MATCH_PARENT, ScrollView.LayoutParams.WRAP_CONTENT));

        TextView star = text(context, "★", 48, true, Theme.key_windowBackgroundWhiteBlueText);
        star.setGravity(Gravity.CENTER);
        content.addView(star, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 2, 0, 4));

        TextView heading = text(context, "Купить Stars", 23, true,
                Theme.key_windowBackgroundWhiteBlackText);
        heading.setGravity(Gravity.CENTER);
        content.addView(heading, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 7));

        TextView subtitle = text(context,
                "Выберите количество звёзд для аккаунта STALKTG.",
                14, false, Theme.key_windowBackgroundWhiteGrayText);
        subtitle.setGravity(Gravity.CENTER);
        content.addView(subtitle, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 8, 0, 8, 22));

        TextView section = text(context, "Пакеты Stars", 15, true,
                Theme.key_windowBackgroundWhiteBlackText);
        content.addView(section, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 2, 0, 0, 10));

        for (int i = 0; i < PACKAGES.length; i++) {
            final int index = i;
            LinearLayout row = new LinearLayout(context);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setPadding(dp(16), dp(13), dp(16), dp(13));

            TextView amount = text(context, "★  " + PACKAGES[i] + " Stars", 16, true,
                    Theme.key_windowBackgroundWhiteBlackText);
            row.addView(amount, new LinearLayout.LayoutParams(0, LayoutHelper.WRAP_CONTENT, 1));

            TextView price = text(context, PACKAGE_PRICES_UAH[i] + " ₴", 15, true,
                    Theme.key_windowBackgroundWhiteGrayText);
            row.addView(price, new LinearLayout.LayoutParams(
                    LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT));

            row.setOnClickListener(v -> {
                selectedPackage = index;
                refreshPackages();
            });
            packageViews[i] = row;
            content.addView(row, LayoutHelper.createLinear(
                    LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 1));
        }
        refreshPackages();

        TextView currency = text(context, "Ориентировочные тестовые цены в украинской гривне (₴ UAH).",
                13, false, Theme.key_windowBackgroundWhiteGrayText);
        content.addView(currency, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 2, 13, 2, 0));

        TextView disclaimer = text(context,
                "STALKTG Stars — внутренняя валюта приложения, отдельно от официальных Telegram Stars.\n\nТестовые цены: оплата не проводится, звёзды не зачисляются.",
                12, false, Theme.key_windowBackgroundWhiteGrayText);
        content.addView(disclaimer, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 2, 8, 2, 0));

        TextView continueButton = text(context, "Продолжить", 16, true,
                Theme.key_windowBackgroundWhiteBlueText);
        continueButton.setGravity(Gravity.CENTER);
        continueButton.setBackground(Theme.createRoundRectDrawable(dp(12),
                Theme.getColor(Theme.key_windowBackgroundWhite)));
        continueButton.setOnClickListener(v -> {
            if (getParentActivity() == null) return;
            new AlertDialog.Builder(getParentActivity())
                    .setTitle("Покупка Stars")
                    .setMessage("Выбрано: " + PACKAGES[selectedPackage] + " STALKTG Stars.\n"
                            + "Цена: " + PACKAGE_PRICES_UAH[selectedPackage] + " ₴.\n\n"
                            + "Оплата пока находится в тестовом режиме. Это демонстрационные цены: деньги не списываются, "
                            + "звёзды на баланс не зачисляются.")
                    .setPositiveButton("Понятно", null)
                    .show();
        });
        root.addView(continueButton, LayoutHelper.createFrame(
                LayoutHelper.MATCH_PARENT, 52, Gravity.BOTTOM, 16, 0, 16, 12));

        return fragmentView;
    }

    private void refreshPackages() {
        for (int i = 0; i < PACKAGES.length; i++) {
            boolean selected = i == selectedPackage;
            packageViews[i].setBackground(Theme.createRoundRectDrawable(dp(12),
                    Theme.getColor(selected
                            ? Theme.key_windowBackgroundWhiteBlueText
                            : Theme.key_windowBackgroundWhite)));
            for (int j = 0; j < packageViews[i].getChildCount(); j++) {
                TextView child = (TextView) packageViews[i].getChildAt(j);
                child.setTextColor(Theme.getColor(selected
                        ? Theme.key_windowBackgroundWhite
                        : (j == 0 ? Theme.key_windowBackgroundWhiteBlackText
                                : Theme.key_windowBackgroundWhiteGrayText)));
            }
        }
    }

    private TextView text(Context context, String value, int size, boolean bold, int colorKey) {
        TextView view = new TextView(context);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(Theme.getColor(colorKey));
        if (bold) view.setTypeface(AndroidUtilities.bold());
        view.setLineSpacing(dp(2), 1.0f);
        return view;
    }
}
