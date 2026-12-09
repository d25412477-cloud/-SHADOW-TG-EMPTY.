# STALKTG Payments — foundation

Status: **development blueprint only**. No payment provider is connected and this folder does not process payments.

## Original Telegram Stars

StalkerGram keeps Telegram's original Stars purchase screen, server-provided package catalogue, quantities, prices, and visual design unchanged.

The native purchase action calls Telegram's `StarsController.buy(...)`. This is Telegram's official purchase flow. A third-party StalkerGram payment provider cannot be substituted here and still credit the user's official Telegram Stars balance. Do not redirect this action to a custom checkout, fabricate a successful purchase, or change the catalogue/prices.

Official Telegram Stars must continue to be purchased through payment methods supported by Telegram for the user's platform and region.

## Separate StalkerGram payments

A custom provider can only be used for a separate StalkerGram product or internal balance. Such credits must be clearly identified as StalkerGram credits, not Telegram Stars, and must not be represented as official Telegram Premium or official Telegram Gifts.

No separate checkout is currently connected or available in the app. Do not add a custom purchase button or alter the original Stars sheet without explicit product approval.

## Secure payment requirements

Before any real-money StalkerGram checkout is enabled:

1. An adult account owner selects and contracts with a supported payment provider.
2. Implement server-side checkout creation and signed webhook verification using that provider's official documentation.
3. Add authentication, rate limits, fraud checks, refund handling, reconciliation, privacy notice, and support process.
4. Test with the provider's sandbox first. Do not collect or store card data.
5. Obtain the required legal/accounting review before accepting real money.

The Android client must never decide the price or mark an order as paid. Only a verified provider webhook may confirm payment. Never trust a success screen or callback from the Android app. Never embed provider secrets in the APK or repository.

No provider is connected, no live payment can be made, and no real-money balance is created by this foundation.
