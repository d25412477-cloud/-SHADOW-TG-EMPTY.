package org.telegram.ui;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.app.AlertDialog;
import android.widget.FrameLayout;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.BillingController;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.R;
import org.telegram.tgnet.tl.TL_stars;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Stars.StarsController;

import java.util.ArrayList;

/**
 * StalkerGram catalogue preview.
 * Star amounts and displayed prices are read from Telegram's live Stars catalogue.
 * The button below is test-only and does not purchase official Telegram Stars.
 */
public class StalktgPaymentsActivity extends BaseFragment implements NotificationCenter.NotificationCenterDelegate {
    private LinearLayout content;
    private LinearLayout tabs;
    private TextView balanceView;
    private int selectedSection = 0;
    private long demoStarsBalance = 0;
    private final String[] sectionNames = {"Stars", "Premium", "Gifts"};

    @Override
    public boolean onFragmentCreate() {
        NotificationCenter.getInstance(currentAccount).addWeakObserver(this, NotificationCenter.starOptionsLoaded);
        StarsController.getInstance(currentAccount).getOptions();
        return super.onFragmentCreate();
    }

    @Override
    public void onFragmentDestroy() {
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.starOptionsLoaded);
        super.onFragmentDestroy();
    }

    @Override
    public void didReceivedNotification(int id, int account, Object... args) {
        if (id == NotificationCenter.starOptionsLoaded && selectedSection == 0 && content != null) {
            renderSection(getContext());
        }
    }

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

        TextView note = text(context, "Демонстрационный баланс · не баланс Telegram",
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
                    LinearLayout.LayoutParams.MATCH_PARENT, dp(2));
            indicatorParams.leftMargin = dp(14);
            indicatorParams.rightMargin = dp(14);
            tabContainer.addView(indicator, indicatorParams);

            tabs.addView(tabContainer, new LinearLayout.LayoutParams(0,
                    LayoutHelper.MATCH_PARENT, 1));
        }
    }

    private void renderSection(Context context) {
        if (context == null || content == null) return;
        while (content.getChildCount() > 2) {
            content.removeViewAt(2);
        }

        String title;
        String description;
        if (selectedSection == 0) {
            title = "Пакеты Stars";
            description = "Количество и цены загружаются из оригинального каталога Telegram.";
        } else if (selectedSection == 1) {
            title = "Premium";
            description = "Оригинальные варианты Telegram Premium остаются в официальном окне Telegram.";
        } else {
            title = "Подарки";
            description = "Оригинальный каталог и отправка подарков остаются в Telegram.";
        }

        TextView heading = text(context, title, 20, true,
                Theme.key_windowBackgroundWhiteBlackText);
        content.addView(heading, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 2, 0, 6));

        TextView subtitle = text(context, description, 13, false,
                Theme.key_windowBackgroundWhiteGrayText);
        content.addView(subtitle, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 14));

        if (selectedSection == 0) {
            ArrayList<TL_stars.TL_starsTopupOption> options =
                    StarsController.getInstance(currentAccount).getOptions();
            if (options == null || options.isEmpty()) {
                TextView loading = text(context, "Загружаем оригинальные пакеты и цены…",
                        14, false, Theme.key_windowBackgroundWhiteGrayText);
                content.addView(loading, LayoutHelper.createLinear(
                        LayoutHelper.MATCH_PARENT, 56));
            } else {
                for (TL_stars.TL_starsTopupOption option : options) {
                    String amount = option.stars + " Stars";
                    String price = option.loadingStorePrice ? "Загрузка цены…"
                            : BillingController.getInstance().formatCurrency(option.amount, option.currency);
                    addCatalogueRow(context, amount, price, option);
                }
            }
        } else {
            TextView info = text(context, "Откройте оригинальный раздел Telegram, чтобы увидеть доступные варианты.",
                    14, false, Theme.key_windowBackgroundWhiteGrayText);
            content.addView(info, LayoutHelper.createLinear(
                    LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 12));
        }

        TextView status = text(context,
                "ТЕСТОВЫЙ РЕЖИМ\nКнопка в этом макете только показывает тестовое подтверждение. Реальная покупка официальных Stars здесь не выполняется.",
                12, true, Theme.key_windowBackgroundWhiteGrayText);
        LinearLayout statusPanel = panel(context);
        statusPanel.addView(status, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        content.addView(statusPanel, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 8, 0, 0));
    }

    private void addCatalogueRow(Context context, String name, String priceText,
                                 TL_stars.TL_starsTopupOption option) {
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

        TextView buy = text(context, "Купить", 13, true,
                Theme.key_windowBackgroundWhiteBlueText);
        buy.setGravity(Gravity.CENTER);
        buy.setPadding(dp(12), 0, dp(4), 0);
        buy.setOnClickListener(v -> showTestCheckout(context, option.stars, priceText));
        row.addView(buy, LayoutHelper.createLinear(
                LayoutHelper.WRAP_CONTENT, LayoutHelper.MATCH_PARENT));

        content.addView(row, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 8));
    }

    private void showTestCheckout(Context context, long amount, String price) {
        LinearLayout page = new LinearLayout(context);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(18), dp(18), dp(18), dp(18));
        page.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));

        TextView heading = text(context, "Оплата", 22, true,
                Theme.key_windowBackgroundWhiteBlackText);
        page.addView(heading, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, dp(42)));

        LinearLayout product = new LinearLayout(context);
        product.setOrientation(LinearLayout.HORIZONTAL);
        product.setGravity(Gravity.CENTER_VERTICAL);
        product.setPadding(0, dp(12), 0, dp(12));

        TextView icon = new TextView(context);
        icon.setText("☢");
        icon.setTextSize(36);
        icon.setGravity(Gravity.CENTER);
        icon.setTextColor(0xFFFFD34E);
        icon.setBackground(Theme.createRoundRectDrawable(dp(12), 0xFF20251D));
        product.addView(icon, LayoutHelper.createLinear(dp(76), dp(76)));

        LinearLayout details = new LinearLayout(context);
        details.setOrientation(LinearLayout.VERTICAL);
        details.setPadding(dp(14), 0, 0, 0);
        TextView productName = text(context, "Поповнення балансу StalkerGram", 16, true,
                Theme.key_windowBackgroundWhiteBlackText);
        details.addView(productName, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        TextView productAmount = text(context, amount + " внутрішніх Stars", 14, false,
                Theme.key_windowBackgroundWhiteGrayText);
        details.addView(productAmount, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 5, 0, 0));
        TextView botName = text(context, "StalkerGram Bot · TEST", 13, false,
                Theme.key_windowBackgroundWhiteGrayText2);
        details.addView(botName, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 10, 0, 0));
        product.addView(details, new LinearLayout.LayoutParams(0,
                LayoutHelper.WRAP_CONTENT, 1));
        page.addView(product, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        View separator = new View(context);
        separator.setBackgroundColor(0xFFE7E7E7);
        page.addView(separator, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, dp(1), 0, 6, 0, 8));

        LinearLayout itemLine = new LinearLayout(context);
        itemLine.setGravity(Gravity.CENTER_VERTICAL);
        TextView itemLabel = text(context, amount + " Stars StalkerGram", 15, false,
                Theme.key_windowBackgroundWhiteGrayText);
        itemLine.addView(itemLabel, new LinearLayout.LayoutParams(0,
                dp(42), 1));
        TextView itemPrice = text(context, price, 15, false,
                Theme.key_windowBackgroundWhiteGrayText);
        itemLine.addView(itemPrice, LayoutHelper.createLinear(
                LayoutHelper.WRAP_CONTENT, dp(42)));
        page.addView(itemLine, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        LinearLayout totalLine = new LinearLayout(context);
        totalLine.setGravity(Gravity.CENTER_VERTICAL);
        TextView totalLabel = text(context, "Усього", 16, true,
                Theme.key_windowBackgroundWhiteBlackText);
        totalLine.addView(totalLabel, new LinearLayout.LayoutParams(0,
                dp(46), 1));
        TextView totalPrice = text(context, price, 16, true,
                Theme.key_windowBackgroundWhiteBlackText);
        totalLine.addView(totalPrice, LayoutHelper.createLinear(
                LayoutHelper.WRAP_CONTENT, dp(46)));
        page.addView(totalLine, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        TextView testNotice = text(context,
                "ТЕСТОВА ОПЛАТА. Реальные деньги не списываются. Stars начисляются только на демонстрационный баланс StalkerGram, не в Telegram.",
                12, true, Theme.key_windowBackgroundWhiteGrayText);
        testNotice.setPadding(0, dp(12), 0, dp(12));
        page.addView(testNotice, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        CheckBox terms = new CheckBox(context);
        terms.setText("Я принимаю Условия использования StalkerGram.");
        terms.setTextSize(14);
        page.addView(terms, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 4, 0, 12));

        TextView pay = text(context, "ОПЛАТИТЬ · TEST", 16, true,
                Theme.key_windowBackgroundWhiteGrayText);
        pay.setGravity(Gravity.CENTER);
        pay.setPadding(0, dp(13), 0, dp(13));
        pay.setBackground(Theme.createRoundRectDrawable(dp(5), 0xFF9AA0A6));
        pay.setEnabled(false);

        // Keep the checkout content scrollable on smaller phone screens so
        // the TEST payment button is reachable below the terms checkbox.
        ScrollView checkoutScroll = new ScrollView(context);
        checkoutScroll.setFillViewport(false);
        checkoutScroll.setClipToPadding(false);
        checkoutScroll.addView(page, new ScrollView.LayoutParams(
                ScrollView.LayoutParams.MATCH_PARENT, ScrollView.LayoutParams.WRAP_CONTENT));

        AlertDialog dialog = new AlertDialog.Builder(context)
                .setView(checkoutScroll)
                .setNegativeButton("Назад", null)
                .create();
        terms.setOnCheckedChangeListener((buttonView, checked) -> {
            pay.setEnabled(checked);
            pay.setTextColor(checked ? 0xFFFFFFFF : 0xFFECEFF1);
            pay.setBackground(Theme.createRoundRectDrawable(dp(5),
                    checked ? 0xFF4E9B63 : 0xFF9AA0A6));
        });
        pay.setOnClickListener(v -> {
            if (!terms.isChecked()) return;
            demoStarsBalance += amount;
            if (balanceView != null) {
                balanceView.setText(demoStarsBalance + " Stars · TEST");
            }
            dialog.dismiss();
            new AlertDialog.Builder(context)
                    .setTitle("Тестовый заказ подтверждён")
                    .setMessage(amount + " внутренних Stars StalkerGram добавлено в демонстрационный баланс. Реального платежа не было.")
                    .setPositiveButton("Готово", null)
                    .show();
        });
        page.addView(pay, LayoutHelper.createLinear(
                LayoutHelper.MATCH_PARENT, dp(52), 0, 8, 0, 0));
        dialog.show();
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
