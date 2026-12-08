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
 * STALKTG's own Stars catalogue. This is separate from official Telegram Stars.
 * Checkout stays disabled until a trusted backend and adult-managed provider
 * are configured; this screen never grants balance or reports a fake payment.
 */
public class StalktgStarsPurchaseActivity extends BaseFragment {
    private static final int[] PACKAGES = {50, 100, 250, 500, 1000};
    private final TextView[] packageViews = new TextView[PACKAGES.length];
    private int selectedPackage = 1;

    @Override
    public View createView(Context context) {
        ActionBar actionBar = getActionBar();
        actionBar.setBackButtonImage(R.drawable.ic_ab_back);
        actionBar.setTitle("Купить Stars");
        actionBar.setAllowOverlayTitle(true);

        FrameLayout root = new FrameLayout(context);
        root.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        fragmentView = root;

        ScrollView scroll = new ScrollView(context);
        scroll.setFillViewport(true);
        root.addView(scroll, LayoutHelper.createFrame(
                LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT, Gravity.TOP, 0, 56, 0, 0));
        root.addView(actionBar, LayoutHelper.createFrame(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, Gravity.TOP));

        LinearLayout content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(16), dp(18), dp(16), dp(28));
        scroll.addView(content, new ScrollView.LayoutParams(
                ScrollView.LayoutParams.MATCH_PARENT, ScrollView.LayoutParams.WRAP_CONTENT));

        TextView heading = text(context, "STALKTG Stars", 24, true,
                Theme.key_windowBackgroundWhiteBlackText);
        content.addView(heading, params());

        TextView subtitle = text(context,
                "Выбери пакет звёзд для своего аккаунта STALKTG.",
                14, false, Theme.key_windowBackgroundWhiteGrayText);
        content.addView(subtitle, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 5, 0, 18));

        TextView currency = text(context, "Оплата в украинской гривне · ₴ UAH",
                13, true, Theme.key_windowBackgroundWhiteBlueText);
        content.addView(currency, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 12));

        for (int i = 0; i < PACKAGES.length; i++) {
            final int index = i;
            TextView option = text(context, "", 17, true,
                    Theme.key_windowBackgroundWhiteBlackText);
            option.setPadding(dp(16), dp(15), dp(16), dp(15));
            option.setGravity(Gravity.CENTER_VERTICAL);
            option.setOnClickListener(v -> {
                selectedPackage = index;
                refreshPackages();
            });
            packageViews[i] = option;
            content.addView(option, LayoutHelper.createLinear(
                    LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 9));
        }
        refreshPackages();

        TextView continueButton = text(context, "Продолжить", 16, true,
                Theme.key_windowBackgroundWhiteBlackText);
        continueButton.setGravity(Gravity.CENTER);
        continueButton.setPadding(dp(16), dp(15), dp(16), dp(15));
        continueButton.setBackground(Theme.createRoundRectDrawable(dp(14),
                Theme.getColor(Theme.key_windowBackgroundWhiteBlueText)));
        continueButton.setTextColor(0xffffffff);
        continueButton.setOnClickListener(v -> {
            if (getParentActivity() == null) return;
            new AlertDialog.Builder(getParentActivity())
                    .setTitle("STALKTG Payments")
                    .setMessage("Пакет: " + PACKAGES[selectedPackage] + " STALKTG Stars.\n\n"
                            + "Тестовый экран: платёжный провайдер ещё не подключён. "
                            + "Списание денег и зачисление звёзд пока отключены.")
                    .setPositiveButton("Понятно", null)
                    .show();
        });
        content.addView(continueButton, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 12, 0, 0));

        TextView note = text(context,
                "Это собственные STALKTG Stars, не официальные Telegram Stars. "
                        + "Реальная оплата появится после подключения защищённого сервера "
                        + "и платёжного провайдера. Данные банковских карт приложение не собирает.",
                12, false, Theme.key_windowBackgroundWhiteGrayText);
        content.addView(note, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 14, 0, 0));

        return fragmentView;
    }

    private void refreshPackages() {
        for (int i = 0; i < PACKAGES.length; i++) {
            boolean selected = i == selectedPackage;
            packageViews[i].setText((selected ? "✓  " : "") + PACKAGES[i]
                    + " Stars\nЦена будет загружаться с сервера");
            packageViews[i].setBackground(Theme.createRoundRectDrawable(dp(13),
                    Theme.getColor(selected
                            ? Theme.key_windowBackgroundWhiteBlueText
                            : Theme.key_windowBackgroundWhite)));
            packageViews[i].setTextColor(Theme.getColor(selected
                    ? Theme.key_windowBackgroundWhite
                    : Theme.key_windowBackgroundWhiteBlackText));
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

    private LinearLayout.LayoutParams params() {
        return LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 0);
    }
}
