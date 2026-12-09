package org.telegram.ui;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.widget.AlertDialog;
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
 * StalkerGram's own catalogue prototype.
 * Test-only checkout: no real payment provider or money movement.
 */
public class StalktgPaymentsActivity extends BaseFragment {
    private LinearLayout content;
    private LinearLayout tabs;
    private TextView balanceView;
    private int selectedSection = 0;
    private long demoStarsBalance = 0;
    private final String[] sectionNames = {"Stars", "Premium", "Gifts"};
    private final int[] starAmounts = {50, 100, 250, 500, 1000};
    private final int[] starPrices = {50, 100, 250, 500, 1000};

    @Override
    public View createView(Context context) {
        ActionBar actionBar = getActionBar();
        actionBar.setBackButtonImage(R.drawable.ic_ab_back);
        actionBar.setTitle("StalkerGram");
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

        addBalancePanel(context);
        addSectionTabs(context);
        renderSection(context);
        return fragmentView;
    }

    private void addBalancePanel(Context context) {
        LinearLayout panel = new LinearLayout(context);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(16), dp(16), dp(16), dp(16));
        panel.setBackground(Theme.createRoundRectDrawable(dp(16),
                Theme.getColor(Theme.key_windowBackgroundWhite)));

        TextView caption = text(context, "ТЕСТОВЫЙ БАЛАНС STALKERGRAM", 12, true,
                Theme.key_windowBackgroundWhiteGrayText);
        panel.addView(caption, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        balanceView = text(context, "0 Stars", 30, true,
                Theme.key_windowBackgroundWhiteBlackText);
        panel.addView(balanceView, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 5, 0, 2));

        TextView note = text(context, "Демонстрационные внутренние Stars · не Telegram Stars",
                13, false, Theme.key_windowBackgroundWhiteGrayText2);
        panel.addView(note, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        content.addView(panel, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 16));
    }

    private void addSectionTabs(Context context) {
        tabs = new LinearLayout(context);
        tabs.setOrientation(LinearLayout.HORIZONTAL);
        tabs.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        content.addView(tabs, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, 48, 0, 0, 0, 16));
        updateTabs(context);
    }

    private void updateTabs(Context context) {
        tabs.removeAllViews();
        for (int i = 0; i < sectionNames.length; i++) {
            final int index = i;
            LinearLayout tabContainer = new LinearLayout(context);
            tabContainer.setOrientation(LinearLayout.VERTICAL);
            tabContainer.setGravity(Gravity.CENTER_HORIZONTAL);
            tabContainer.setOnClickListener(v -> {
                selectedSection = index;
                updateTabs(context);
                renderSection(context);
            });

            TextView tab = text(context, sectionNames[i], 14, i == selectedSection,
                    i == selectedSection ? Theme.key_windowBackgroundWhiteBlueText
                            : Theme.key_windowBackgroundWhiteGrayText);
            tab.setGravity(Gravity.CENTER);
            tabContainer.addView(tab, new LinearLayout.LayoutParams(
                    LayoutHelper.MATCH_PARENT, 0, 1));

            View indicator = new View(context);
            if (i == selectedSection) {
                indicator.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueText));
            }
            LinearLayout.LayoutParams indicatorParams = new LinearLayout.LayoutParams(
                    LayoutHelper.MATCH_PARENT, dp(2));
            indicatorParams.leftMargin = dp(14);
            indicatorParams.rightMargin = dp(14);
            tabContainer.addView(indicator, indicatorParams);

            tabs.addView(tabContainer, new LinearLayout.LayoutParams(0,
                    LayoutHelper.MATCH_PARENT, 1));
        }
    }

    private void renderSection(Context context) {
        while (content.getChildCount() > 2) {
            content.removeViewAt(2);
        }

        String title;
        String description;
        String[] items;
        if (selectedSection == 0) {
            title = "Пакеты Stars";
            description = "Внутренние Stars StalkerGram. Они не являются официальными Telegram Stars.";
            items = new String[]{"50 Stars", "100 Stars", "250 Stars", "500 Stars", "1000 Stars"};
        } else if (selectedSection == 1) {
            title = "Premium StalkerGram";
            description = "Отдельные возможности внутри StalkerGram. Не активирует Telegram Premium.";
            items = new String[]{"1 месяц", "3 месяца", "6 месяцев", "12 месяцев"};
        } else {
            title = "Подарки";
            description = "Каталог подарков StalkerGram. Покупка пока отключена в тестовой версии.";
            items = new String[]{"Обычные подарки", "Редкие подарки", "Особые подарки"};
        }

        TextView heading = text(context, title, 20, true,
                Theme.key_windowBackgroundWhiteBlackText);
        content.addView(heading, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 2, 0, 6));

        TextView subtitle = text(context, description, 13, false,
                Theme.key_windowBackgroundWhiteGrayText);
        content.addView(subtitle, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 14));

        for (int i = 0; i < items.length; i++) {
            if (selectedSection == 0) {
                addCatalogueRow(context, items[i], starPrices[i] + " ₴", i);
            } else {
                addCatalogueRow(context, items[i], "Скоро", -1);
            }
        }

        TextView status = text(context,
                "ТЕСТОВЫЙ РЕЖИМ\nКнопка покупки только имитирует подтверждение. Деньги не списываются, банковские данные не вводятся.",
                12, true, Theme.key_windowBackgroundWhiteGrayText);
        LinearLayout statusPanel = panel(context);
        statusPanel.addView(status, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        content.addView(statusPanel, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 8, 0, 0));
    }

    private void addCatalogueRow(Context context, String name, String priceText, int starIndex) {
        LinearLayout row = panel(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        TextView nameView = text(context, name, 15, true,
                Theme.key_windowBackgroundWhiteBlackText);
        row.addView(nameView, new LinearLayout.LayoutParams(0, dp(48), 1));

        TextView price = text(context, priceText, 13, true,
                Theme.key_windowBackgroundWhiteGrayText);
        price.setGravity(Gravity.CENTER_VERTICAL | Gravity.RIGHT);
        row.addView(price, LayoutHelper.createLinear(
                LayoutHelper.WRAP_CONTENT, LayoutHelper.MATCH_PARENT));

        if (starIndex >= 0) {
            TextView buy = text(context, "Купить", 13, true,
                    Theme.key_windowBackgroundWhiteBlueText);
            buy.setGravity(Gravity.CENTER);
            buy.setPadding(dp(12), 0, dp(4), 0);
            buy.setOnClickListener(v -> showTestCheckout(context, starIndex));
            row.addView(buy, LayoutHelper.createLinear(
                    LayoutHelper.WRAP_CONTENT, LayoutHelper.MATCH_PARENT));
        }

        content.addView(row, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 8));
    }

    private void showTestCheckout(Context context, int index) {
        int amount = starAmounts[index];
        int price = starPrices[index];
        new AlertDialog.Builder(context)
                .setTitle("Заказ StalkerGram · TEST")
                .setMessage("Пакет: " + amount + " Stars\nСумма: " + price + " ₴\n\nЭто тестовая покупка. Реального списания денег не будет. Официальные Telegram Stars не начисляются.")
                .setNegativeButton("Отмена", null)
                .setPositiveButton("Имитировать оплату", (dialog, which) -> {
                    demoStarsBalance += amount;
                    if (balanceView != null) {
                        balanceView.setText(demoStarsBalance + " Stars · TEST");
                    }
                    new AlertDialog.Builder(context)
                            .setTitle("Тест пройден")
                            .setMessage("Заказ #" + amount + "-" + price + " подтверждён только в демонстрации. Деньги не списывались.")
                            .setPositiveButton("Готово", null)
                            .show();
                })
                .show();
    }

    private LinearLayout panel(Context context) {
        LinearLayout panel = new LinearLayout(context);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(14), dp(11), dp(14), dp(11));
        panel.setBackground(Theme.createRoundRectDrawable(dp(13),
                Theme.getColor(Theme.key_windowBackgroundWhite)));
        return panel;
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
