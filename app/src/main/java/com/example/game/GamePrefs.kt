package com.example.game

import android.content.Context
import android.content.SharedPreferences

/**
 * Local-only SharedPreferences store for coins, completed toys, skins, and test-ad settings.
 */
class GamePrefs(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("tidy_craft_prefs", Context.MODE_PRIVATE)

    var coins: Int
        get() = prefs.getInt(KEY_COINS, 25)
        set(value) = prefs.edit().putInt(KEY_COINS, value.coerceAtLeast(0)).apply()

    var noAdsEnabled: Boolean
        get() = prefs.getBoolean(KEY_NO_ADS, false)
        set(value) = prefs.edit().putBoolean(KEY_NO_ADS, value).apply()

    var soundEnabled: Boolean
        get() = prefs.getBoolean(KEY_SOUND, true)
        set(value) = prefs.edit().putBoolean(KEY_SOUND, value).apply()

    var hapticsEnabled: Boolean
        get() = prefs.getBoolean(KEY_HAPTICS, true)
        set(value) = prefs.edit().putBoolean(KEY_HAPTICS, value).apply()

    var completedCount: Int
        get() = prefs.getInt(KEY_COMPLETED_COUNT, 0)
        set(value) = prefs.edit().putInt(KEY_COMPLETED_COUNT, value).apply()

    fun getCompletedToyIds(): Set<String> =
        prefs.getStringSet(KEY_COMPLETED_TOYS, emptySet())?.toSet() ?: emptySet()

    fun markToyCompleted(toyId: String) {
        val next = getCompletedToyIds().toMutableSet().apply { add(toyId) }
        prefs.edit().putStringSet(KEY_COMPLETED_TOYS, next).apply()
    }

    fun getUnlockedSkinIds(): Set<String> =
        prefs.getStringSet(KEY_UNLOCKED_SKINS, emptySet())?.toSet() ?: emptySet()

    fun unlockSkin(skinId: String) {
        val next = getUnlockedSkinIds().toMutableSet().apply { add(skinId) }
        prefs.edit().putStringSet(KEY_UNLOCKED_SKINS, next).apply()
    }

    fun getEquippedSkin(toolKey: String, defaultId: String): String =
        prefs.getString("equipped_$toolKey", defaultId) ?: defaultId

    fun setEquippedSkin(toolKey: String, skinId: String) {
        prefs.edit().putString("equipped_$toolKey", skinId).apply()
    }

    companion object {
        private const val KEY_COINS = "coins"
        private const val KEY_NO_ADS = "no_ads_test"
        private const val KEY_SOUND = "sound_enabled"
        private const val KEY_HAPTICS = "haptics_enabled"
        private const val KEY_COMPLETED_COUNT = "completed_count"
        private const val KEY_COMPLETED_TOYS = "completed_toys"
        private const val KEY_UNLOCKED_SKINS = "unlocked_skins"
    }
}
