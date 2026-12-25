# Tidy Craft

Original, copyright-safe Android toy & gadget cleaning and restoration game built with Kotlin and Jetpack Compose.

## Features
- 8 unique items to clean & fix: Star Ball, Turbo Racer, Cloud Bunny, Pocket Phone, Splash Duck, Tin Bot, Sky Rocket, and Arcade Pad.
- Multi-task tactile gameplay: Pump air, Scrub mud, Apply foam, Rinse water drops, Wipe dry, Tighten bolts, and Polish to sparkle.
- Bottom Tool Skin selector with Equipped / Free / Ad unlock tiers.
- Complete Test Ad suite (Banner, Rewarded 2x Bonus / Free Coins / Skin Unlock, Interstitial, and No-Ads test toggle) inside `app/src/main/java/com/example/ads/AdConfig.kt`.

## GitHub سے APK ڈاؤن لوڈ کرنے کا طریقہ (How to Download APK from GitHub)
1. اس پروجیکٹ کو GitHub پر Push کریں۔
2. اپنے GitHub repository میں **Actions** ٹیب کھولیں۔
3. **Build Android APK** workflow پر کلک کریں (اگر خود نہ چلے تو **Run workflow** بٹن دبائیں)۔
4. بلڈ مکمل ہونے کے بعد نیچے **Artifacts** سیکشن سے **TidyCraft-Debug-APK** ڈاؤن لوڈ کریں، unzip کریں، اور `app-debug.apk` فون میں انسٹال کر لیں۔

## Going Live on Google Play
- Replace the official Google AdMob test IDs in `app/src/main/java/com/example/ads/AdConfig.kt` with your live AdMob IDs and connect the Google Mobile Ads SDK (`com.google.android.gms:play-services-ads`).
