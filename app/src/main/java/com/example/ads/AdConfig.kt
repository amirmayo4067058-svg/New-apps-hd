package com.example.ads

/**
 * Centralized Google AdMob Test Unit IDs.
 *
 * When publishing Tidy Craft to Google Play:
 * 1. Add the Google Mobile Ads SDK (`com.google.android.gms:play-services-ads`)
 * 2. Replace these official test IDs with your live AdMob App & Unit IDs
 * 3. Connect `BannerAdStrip`, `RewardedAdOverlay`, and `InterstitialAdOverlay`
 *    to the real AdMob callbacks in place of the test preview UI.
 */
object AdConfig {
    const val IS_TEST_MODE = true

    // Official Google AdMob Android Test IDs (safe for testing, never earn real revenue)
    const val TEST_APP_ID = "ca-app-pub-3940256099942544~3347511713"
    const val BANNER_UNIT_ID = "ca-app-pub-3940256099942544/6300978111"
    const val INTERSTITIAL_UNIT_ID = "ca-app-pub-3940256099942544/1033173712"
    const val REWARDED_UNIT_ID = "ca-app-pub-3940256099942544/5224354917"

    const val REWARD_FREE_COINS = 100
    const val INTERSTITIAL_EVERY_N_COMPLETIONS = 2
}
