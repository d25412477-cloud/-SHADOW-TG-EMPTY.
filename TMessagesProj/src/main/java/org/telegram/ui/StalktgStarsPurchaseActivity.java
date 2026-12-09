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
import org.telegram.ui.Components.LayoutHelper;

/**
 * STALKTG Stars catalogue, styled after Telegram's compact Stars purchase screen.
 * STALKTG credits are separate from official Telegram Stars. Test UI only.
 */
public class StalktgStarsPurchaseActivity extends BaseFragment {
    private static final int[] PACKAGES = {50, 100, 250, 500, 1000};
    // User-approved STALKTG display prices in UAH; not official Telegram prices.
    private static final int[] PACKAGE_PRICES_UAH = {50, 100, 250, 500, 1000};
    private static final int BG = Color.rgb(16, 24, 31);
    private static final int PANEL = Color.rgb(29, 41, 53);
    private static final int WHITE = Color.rgb(242, 245, 248);
    private static final int MUTED = Color.rgb(139, 151, 163);
    private static final int BLUE = Color.rgb(112, 190, 239);
    private static final int GOLD = Color.rgb(255, 184, 45);

    private final LinearLayout[] packageViews = new LinearLayout[PACKAGES.length];
    private int selectedPackage = -1;
    private LinearLayout extraOptions;
    private TextView extraOptionsTitle;

    @Override
    public View createView(Context context) {
        ActionBar actionBar = getActionBar();
        actionBar.setBackButtonImage(R.drawable.ic_ab_back);
        actionBar.setTitle(" ");
        actionBar.setAllowOverlayTitle(true);

        FrameLayout root = new FrameLayout(context);
        root.setBackgroundColor(BG);
        fragmentView = root;

        ScrollView scroll = new ScrollView(context);
        scroll.setFillViewport(false);
        scroll.setClipToPadding(false);
        root.addView(scroll, LayoutHelper.createFrame(
                LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT, Gravity.TOP));

        LinearLayout content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(0, dp(62), 0, dp(28));
        scroll.addView(content, new ScrollView.LayoutParams(
                ScrollView.LayoutParams.MATCH_PARENT, ScrollView.LayoutParams.WRAP_CONTENT));

        // Star illustration area.
        LinearLayout hero = new LinearLayout(context);
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setGravity(Gravity.CENTER);
        hero.setPadding(dp(18), dp(10), dp(18), dp(22));
        content.addView(hero, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        TextView sparklesTop = text(context, "✦    ✧      ✦   ✧    ✦", 23, true, GOLD);
        sparklesTop.setGravity(Gravity.CENTER);
        hero.addView(sparklesTop, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 0));

        TextView star = text(context, "★", 112, true, GOLD);
        star.setGravity(Gravity.CENTER);
        hero.addView(star, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, dp(145), 0, 0, 0, 0));

        TextView sparklesBottom = text(context, "✧   ✦   ✧      ✦   ✧", 20, true, GOLD);
        sparklesBottom.setGravity(Gravity.CENTER);
        hero.addView(sparklesBottom, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 7));

        TextView heading = text(context, "Звёзды STALKTG", 25, true, WHITE);
        heading.setGravity(Gravity.CENTER);
        hero.addView(heading, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 8));

        TextView subtitle = text(context,
                "Звёзды STALKTG для подарков и возможностей внутри приложения",
                15, false, WHITE);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setMaxLines(2);
        hero.addView(subtitle, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, dp(28), 0, dp(28), 0));

        // Rounded catalogue panel, similar to Telegram's purchase sheet.
        LinearLayout panel = new LinearLayout(context);
        panel.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable panelBackground = new GradientDrawable();
        panelBackground.setColor(PANEL);
        panelBackground.setCornerRadii(new float[] {
                dp(28), dp(28), dp(28), dp(28), 0, 0, 0, 0
        });
        panel.setBackground(panelBackground);
        panel.setPadding(dp(20), dp(24), dp(20), dp(20));
        content.addView(panel, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        TextView choose = text(context, "Выберите количество", 17, true, BLUE);
        panel.addView(choose, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 12));

        for (int i = 0; i < PACKAGES.length; i++) {
            final int index = i;
            LinearLayout row = new LinearLayout(context);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setPadding(dp(2), 0, dp(2), 0);
            row.setMinimumHeight(dp(62));

            TextView starMark = text(context, "⭐", 23, true, GOLD);
            starMark.setGravity(Gravity.CENTER);
            row.addView(starMark, LayoutHelper.createLinear(34, 34, 0, 0, 12, 0));

            TextView amount = text(context, formatAmount(PACKAGES[i]) + " звёзд",
                    17, true, WHITE);
            row.addView(amount, new LinearLayout.LayoutParams(0,
                    LayoutHelper.WRAP_CONTENT, 1));

            TextView price = text(context, formatPrice(PACKAGE_PRICES_UAH[i]),
                    16, false, MUTED);
            row.addView(price, LayoutHelper.createLinear(
                    LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT));

            row.setOnClickListener(v -> {
                selectedPackage = index;
                refreshPackages();
                showTestConfirmation();
            });
            packageViews[i] = row;
            panel.addView(row, LayoutHelper.createLinear(
                    LayoutHelper.MATCH_PARENT, 62));

            if (i < PACKAGES.length - 1) {
                View divider = new View(context);
                divider.setBackgroundColor(Color.rgb(13, 21, 29));
                panel.addView(divider, new LinearLayout.LayoutParams(
                        LayoutHelper.MATCH_PARENT, dp(1)));
            }
        }

        LinearLayout optionsRow = new LinearLayout(context);
        optionsRow.setGravity(Gravity.CENTER_VERTICAL);
        optionsRow.setOrientation(LinearLayout.HORIZONTAL);
        optionsRow.setPadding(0, dp(12), 0, dp(8));
        extraOptionsTitle = text(context, "Дополнительные опции", 16, false, BLUE);
        optionsRow.addView(extraOptionsTitle, new LinearLayout.LayoutParams(
                0, LayoutHelper.WRAP_CONTENT, 1));
        TextView arrow = text(context, "⌄", 27, false, BLUE);
        arrow.setGravity(Gravity.CENTER);
        optionsRow.addView(arrow, LayoutHelper.createLinear(32, 32));
        optionsRow.setOnClickListener(v -> {
            boolean show = extraOptions.getVisibility() != View.VISIBLE;
            extraOptions.setVisibility(show ? View.VISIBLE : View.GONE);
            arrow.setText(show ? "⌃" : "⌄");
        });
        panel.addView(optionsRow, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        extraOptions = new LinearLayout(context);
        extraOptions.setOrientation(LinearLayout.VERTICAL);
        extraOptions.setVisibility(View.GONE);
        TextView optionInfo = text(context,
                "История покупок и дополнительные способы получения Stars появятся здесь позже.",
                13, false, MUTED);
        optionInfo.setPadding(0, dp(6), 0, dp(12));
        extraOptions.addView(optionInfo, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        panel.addView(extraOptions, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        View footerDivider = new View(context);
        footerDivider.setBackgroundColor(Color.rgb(13, 21, 29));
        panel.addView(footerDivider, new LinearLayout.LayoutParams(
                LayoutHelper.MATCH_PARENT, dp(1)));

        TextView disclaimer = text(context,
                "Покупая Stars STALKTG, вы принимаете условия их использования. "
                        + "Это внутренняя валюта STALKTG, не связанная с официальными Telegram Stars. "
                        + "Сейчас покупки работают только в демонстрационном режиме.",
                13, false, MUTED);
        disclaimer.setGravity(Gravity.CENTER);
        disclaimer.setPadding(dp(12), dp(18), dp(12), dp(8));
        panel.addView(disclaimer, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        root.addView(actionBar, LayoutHelper.createFrame(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, Gravity.TOP));
        return fragmentView;
    }

    private String formatAmount(int amount) {
        return amount >= 1000 ? "1 000" : String.valueOf(amount);
    }

    private String formatPrice(int amount) {
        return String.format(java.util.Locale.US, "%,d", amount).replace(',', ' ') + ",00 ₴";
    }

    private void refreshPackages() {
        for (int i = 0; i < PACKAGES.length; i++) {
            boolean selected = i == selectedPackage;
            packageViews[i].setBackgroundColor(selected
                    ? Color.rgb(37, 55, 70) : Color.TRANSPARENT);
        }
    }

    private void showTestConfirmation() {
        if (getParentActivity() == null) return;
        new AlertDialog.Builder(getParentActivity())
                .setTitle("Stars STALKTG")
                .setMessage("Выбрано: " + formatAmount(PACKAGES[selectedPackage])
                        + " Stars STALKTG.\nЦена: "
                        + formatPrice(PACKAGE_PRICES_UAH[selectedPackage]) + ".\n\n"
                        + "Демонстрационный режим: деньги не списываются, Stars не зачисляются.")
                .setPositiveButton("Понятно", null)
                .show();
    }

    private TextView text(Context context, String value, int size, boolean bold, int color) {
        TextView view = new TextView(context);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        if (bold) view.setTypeface(AndroidUtilities.bold());
        view.setGravity(Gravity.CENTER_VERTICAL);
        view.setLineSpacing(dp(1), 1.0f);
        return view;
    }
}
