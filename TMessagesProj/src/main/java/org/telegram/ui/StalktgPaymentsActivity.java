package org.telegram.ui;

import static org.telegram.messenger.AndroidUtilities.dp;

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
 * STALKTG Payments catalogue shell.
 *
 * This screen is intentionally display-only until a trusted backend and an
 * adult-managed payment provider are configured. It must never mark orders
 * paid or grant paid products from client-side actions.
 */
public class StalktgPaymentsActivity extends BaseFragment {
    private LinearLayout content;
    private TextView sectionStatus;

    @Override
    public View createView(Context context) {
        ActionBar actionBar = getActionBar();
        actionBar.setBackButtonImage(R.drawable.ic_ab_back);
        actionBar.setTitle("STALKTG Payments");
        actionBar.setAllowOverlayTitle(true);

        FrameLayout root = new FrameLayout(context);
        root.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        fragmentView = root;

        ScrollView scrollView = new ScrollView(context);
        scrollView.setFillViewport(true);
        scrollView.setClipToPadding(false);
        root.addView(scrollView, LayoutHelper.createFrame(
                LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT, Gravity.TOP, 0, 56, 0, 0));
        root.addView(actionBar, LayoutHelper.createFrame(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, Gravity.TOP));

        content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(16), dp(16), dp(16), dp(28));
        scrollView.addView(content, new ScrollView.LayoutParams(
                ScrollView.LayoutParams.MATCH_PARENT, ScrollView.LayoutParams.WRAP_CONTENT));

        TextView intro = text(context, "Платежи STALKTG", 23, true,
                Theme.key_windowBackgroundWhiteBlackText);
        content.addView(intro, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 8));

        TextView currency = text(context, "Основная валюта: украинская гривна (₴ UAH)",
                14, false, Theme.key_windowBackgroundWhiteGrayText2);
        content.addView(currency, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 14));

        addProductCard(context, "⭐  Stars",
                "Пакеты собственных STALKTG Stars. Это не официальные Telegram Stars.");
        addProductCard(context, "💎  Premium",
                "Подписка STALKTG. Не активирует официальный Telegram Premium.");
        addProductCard(context, "🎁  Gifts",
                "Каталог подарков STALKTG. Отправка станет доступна после подключения сервера.");

        TextView historyTitle = text(context, "История платежей", 18, true,
                Theme.key_windowBackgroundWhiteBlackText);
        content.addView(historyTitle, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 18, 0, 8));

        TextView history = text(context,
                "История пока пуста. Здесь будут отображаться подтверждённые сервером заказы.",
                14, false, Theme.key_windowBackgroundWhiteGrayText);
        addPanel(context, history);

        sectionStatus = text(context,
                "ТЕСТОВЫЙ РЕЖИМ\nПлатёжный провайдер не подключён. Покупки и списание денег отключены.",
                13, true, Theme.key_windowBackgroundWhiteBlackText);
        addPanel(context, sectionStatus);

        TextView security = text(context,
                "Безопасность: STALKTG не запрашивает данные банковской карты. "
                        + "Оплата появится только через защищённую страницу платёжного провайдера.",
                12, false, Theme.key_windowBackgroundWhiteGrayText);
        content.addView(security, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 12, 0, 0));

        return fragmentView;
    }

    private void addProductCard(Context context, String title, String description) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(14), dp(13), dp(14), dp(13));
        card.setBackground(Theme.createRoundRectDrawable(dp(14),
                Theme.getColor(Theme.key_windowBackgroundWhite)));

        TextView titleView = text(context, title, 17, true,
                Theme.key_windowBackgroundWhiteBlackText);
        card.addView(titleView, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        TextView descriptionView = text(context, description, 13, false,
                Theme.key_windowBackgroundWhiteGrayText);
        card.addView(descriptionView, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 6, 0, 0));

        TextView price = text(context, "Цена в ₴ будет загружаться с сервера",
                12, true, Theme.key_windowBackgroundWhiteBlueText);
        card.addView(price, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 10, 0, 0));

        content.addView(card, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 10));
    }

    private void addPanel(Context context, View child) {
        LinearLayout panel = new LinearLayout(context);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(14), dp(13), dp(14), dp(13));
        panel.setBackground(Theme.createRoundRectDrawable(dp(14),
                Theme.getColor(Theme.key_windowBackgroundWhite)));
        panel.addView(child, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        content.addView(panel, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 10));
    }

    private TextView text(Context context, String value, int size, boolean bold, int colorKey) {
        TextView view = new TextView(context);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(Theme.getColor(colorKey));
        if (bold) {
            view.setTypeface(AndroidUtilities.bold());
        }
        view.setGravity(Gravity.CENTER_VERTICAL);
        view.setLineSpacing(dp(2), 1.0f);
        return view;
    }
}
