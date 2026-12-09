package org.telegram.ui;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Color;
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
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.LayoutHelper;

/**
 * STALKTG Stars package selector. Compact Telegram-inspired native layout.
 * Test catalogue only: it does not process payments or credit a balance.
 */
public class StalktgStarsPurchaseActivity extends BaseFragment {
    private static final int[] PACKAGES = {50, 100, 250, 500, 1000};
    // User-approved display prices in UAH. These are STALKTG test prices, not Telegram prices.
    private static final int[] PACKAGE_PRICES_UAH = {50, 100, 250, 500, 1000};
    private final LinearLayout[] packageViews = new LinearLayout[PACKAGES.length];
    private TextView continueButton;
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
        scroll.setClipToPadding(false);
        root.addView(scroll, LayoutHelper.createFrame(
                LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT, Gravity.TOP, 0, 56, 0, 78));
        root.addView(actionBar, LayoutHelper.createFrame(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, Gravity.TOP));

        LinearLayout content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(16), dp(18), dp(16), dp(18));
        scroll.addView(content, new ScrollView.LayoutParams(
                ScrollView.LayoutParams.MATCH_PARENT, ScrollView.LayoutParams.WRAP_CONTENT));

        TextView star = text(context, "★", 42, true, Theme.key_windowBackgroundWhiteBlueText);
        star.setGravity(Gravity.CENTER);
        content.addView(star, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 4));

        TextView heading = text(context, "Купить Stars", 22, true,
                Theme.key_windowBackgroundWhiteBlackText);
        heading.setGravity(Gravity.CENTER);
        content.addView(heading, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 5));

        TextView subtitle = text(context,
                "Выберите количество звёзд",
                14, false, Theme.key_windowBackgroundWhiteGrayText);
        subtitle.setGravity(Gravity.CENTER);
        content.addView(subtitle, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 20));

        LinearLayout list = new LinearLayout(context);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setBackground(Theme.createRoundRectDrawable(dp(12),
                Theme.getColor(Theme.key_windowBackgroundWhite)));
        content.addView(list, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        for (int i = 0; i < PACKAGES.length; i++) {
            final int index = i;
            LinearLayout row = new LinearLayout(context);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setPadding(dp(14), 0, dp(14), 0);
            row.setMinimumHeight(dp(58));

            TextView starMark = text(context, "★", 20, true,
                    Theme.key_windowBackgroundWhiteBlueText);
            starMark.setGravity(Gravity.CENTER);
            row.addView(starMark, LayoutHelper.createLinear(28, 28, 0, 0, 12, 0));

            TextView amount = text(context, formatAmount(PACKAGES[i]) + " Stars", 16, true,
                    Theme.key_windowBackgroundWhiteBlackText);
            row.addView(amount, new LinearLayout.LayoutParams(0,
                    LayoutHelper.WRAP_CONTENT, 1));

            TextView price = text(context, PACKAGE_PRICES_UAH[i] + " ₴", 15, true,
                    Theme.key_windowBackgroundWhiteBlackText);
            row.addView(price, LayoutHelper.createLinear(
                    LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT));

            row.setOnClickListener(v -> {
                selectedPackage = index;
                refreshPackages();
            });
            packageViews[i] = row;
            list.addView(row, LayoutHelper.createLinear(
                    LayoutHelper.MATCH_PARENT, 58));
            if (i < PACKAGES.length - 1) {
                View divider = new View(context);
                divider.setBackgroundColor(Theme.getColor(Theme.key_divider));
                list.addView(divider, new LinearLayout.LayoutParams(
                        LayoutHelper.MATCH_PARENT, dp(1)));
            }
        }
        refreshPackages();

        TextView currency = text(context,
                "Цены указаны в украинских гривнах (UAH).",
                13, false, Theme.key_windowBackgroundWhiteGrayText);
        content.addView(currency, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 2, 12, 2, 0));

        TextView disclaimer = text(context,
                "Это тестовые пакеты STALKTG, отдельно от официальных Telegram Stars. Оплата и зачисление пока не выполняются.",
                12, false, Theme.key_windowBackgroundWhiteGrayText);
        content.addView(disclaimer, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 2, 7, 2, 8));

        continueButton = text(context, getContinueText(), 16, true,
                Theme.key_windowBackgroundWhite);
        continueButton.setGravity(Gravity.CENTER);
        GradientDrawable buttonBackground = new GradientDrawable();
        buttonBackground.setColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueText));
        buttonBackground.setCornerRadius(dp(10));
        continueButton.setBackground(buttonBackground);
        continueButton.setOnClickListener(v -> showTestConfirmation());
        root.addView(continueButton, LayoutHelper.createFrame(
                LayoutHelper.MATCH_PARENT, 48, Gravity.BOTTOM, 16, 0, 16, 12));

        return fragmentView;
    }

    private String formatAmount(int amount) {
        return amount >= 1000 ? "1 000" : String.valueOf(amount);
    }

    private String getContinueText() {
        return "Продолжить · " + PACKAGE_PRICES_UAH[selectedPackage] + " ₴";
    }

    private void refreshPackages() {
        for (int i = 0; i < PACKAGES.length; i++) {
            boolean selected = i == selectedPackage;
            packageViews[i].setBackground(Theme.createSelectorDrawable(
                    Theme.getColor(Theme.key_listSelector), 0));
            TextView amount = (TextView) packageViews[i].getChildAt(1);
            TextView price = (TextView) packageViews[i].getChildAt(2);
            amount.setTextColor(Theme.getColor(selected
                    ? Theme.key_windowBackgroundWhiteBlueText
                    : Theme.key_windowBackgroundWhiteBlackText));
            price.setTextColor(Theme.getColor(selected
                    ? Theme.key_windowBackgroundWhiteBlueText
                    : Theme.key_windowBackgroundWhiteBlackText));
            packageViews[i].setSelected(selected);
        }
        if (continueButton != null) {
            continueButton.setText(getContinueText());
        }
    }

    private void showTestConfirmation() {
        if (getParentActivity() == null) return;
        new AlertDialog.Builder(getParentActivity())
                .setTitle("Покупка Stars")
                .setMessage("Выбрано: " + formatAmount(PACKAGES[selectedPackage])
                        + " STALKTG Stars.\nЦена: "
                        + PACKAGE_PRICES_UAH[selectedPackage] + " ₴.\n\n"
                        + "Тестовый режим: деньги не списываются, Stars не зачисляются.")
                .setPositiveButton("Понятно", null)
                .show();
    }

    private TextView text(Context context, String value, int size, boolean bold, int colorKey) {
        TextView view = new TextView(context);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(Theme.getColor(colorKey));
        if (bold) view.setTypeface(AndroidUtilities.bold());
        view.setGravity(Gravity.CENTER_VERTICAL);
        view.setLineSpacing(dp(1), 1.0f);
        return view;
    }
}
