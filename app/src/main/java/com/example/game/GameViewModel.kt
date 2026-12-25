package com.example.game

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.ads.AdConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class ScreenMode {
    HUB,
    PLAY,
}

sealed class ActiveRewardRequest(val description: String) {
    data object FreeCoins : ActiveRewardRequest("Watch this test ad to earn +${AdConfig.REWARD_FREE_COINS} free coins.")
    data class DoubleBonus(val bonusCoins: Int) : ActiveRewardRequest("Double your reward with +$bonusCoins extra bonus coins!")
    data class UnlockSkin(val skin: ToolSkin) : ActiveRewardRequest("Unlock the ${skin.label} ${skin.toolKind.title} skin permanently.")
}

data class GameUiState(
    val screen: ScreenMode = ScreenMode.HUB,
    val coins: Int = 25,
    val noAdsEnabled: Boolean = false,
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val completedToyIds: Set<String> = emptySet(),
    val unlockedSkinIds: Set<String> = emptySet(),
    val equippedSkinsByTool: Map<ToolKind, String> = emptyMap(),
    val activeToy: ToyItem = GameCatalog.toys.first(),
    val stepIndex: Int = 0,
    val stepProgress: Float = 0f,
    val runCounter: Int = 0,
    val isPaused: Boolean = false,
    val isLevelComplete: Boolean = false,
    val bonusClaimed: Boolean = false,
    val rewardRequest: ActiveRewardRequest? = null,
    val showInterstitial: Boolean = false,
) {
    val activeTool: ToolKind
        get() = activeToy.steps.getOrElse(stepIndex) { activeToy.steps.last() }

    val activeSkin: ToolSkin
        get() {
            val equippedId = equippedSkinsByTool[activeTool]
            return GameCatalog.skinsFor(activeTool).firstOrNull { it.id == equippedId }
                ?: GameCatalog.defaultSkinFor(activeTool)
        }

    val bannerVisible: Boolean
        get() = !noAdsEnabled
}

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = GamePrefs(application.applicationContext)
    val soundEngine = SoundEngine().apply { enabled = prefs.soundEnabled }

    private val _state = MutableStateFlow(
        GameUiState(
            coins = prefs.coins,
            noAdsEnabled = prefs.noAdsEnabled,
            soundEnabled = prefs.soundEnabled,
            hapticsEnabled = prefs.hapticsEnabled,
            completedToyIds = prefs.getCompletedToyIds(),
            unlockedSkinIds = prefs.getUnlockedSkinIds(),
            equippedSkinsByTool = ToolKind.entries.associateWith { tool ->
                prefs.getEquippedSkin(tool.name, GameCatalog.defaultSkinFor(tool).id)
            },
        )
    )
    val state: StateFlow<GameUiState> = _state.asStateFlow()

    fun startToy(toy: ToyItem) {
        _state.update {
            it.copy(
                screen = ScreenMode.PLAY,
                activeToy = toy,
                stepIndex = 0,
                stepProgress = 0f,
                runCounter = it.runCounter + 1,
                isPaused = false,
                isLevelComplete = false,
                bonusClaimed = false,
            )
        }
    }

    fun goHome() {
        _state.update {
            it.copy(
                screen = ScreenMode.HUB,
                isPaused = false,
                isLevelComplete = false,
            )
        }
    }

    fun restartActiveToy() {
        val current = _state.value.activeToy
        startToy(current)
    }

    fun nextToy() {
        val currentIdx = GameCatalog.toys.indexOfFirst { it.id == _state.value.activeToy.id }
        val nextItem = GameCatalog.toys[(currentIdx + 1) % GameCatalog.toys.size]
        val shouldShowInterstitial = !_state.value.noAdsEnabled &&
            prefs.completedCount > 0 &&
            prefs.completedCount % AdConfig.INTERSTITIAL_EVERY_N_COMPLETIONS == 0
        startToy(nextItem)
        if (shouldShowInterstitial) {
            _state.update { it.copy(showInterstitial = true) }
        }
    }

    fun setStepProgress(progress: Float) {
        _state.update { it.copy(stepProgress = progress.coerceIn(0f, 1f)) }
    }

    fun onCurrentStepFinished() {
        val snap = _state.value
        val lastIdx = snap.activeToy.steps.lastIndex
        if (snap.stepIndex < lastIdx) {
            _state.update {
                it.copy(
                    stepIndex = it.stepIndex + 1,
                    stepProgress = 0f,
                )
            }
        } else {
            val newCoins = snap.coins + snap.activeToy.rewardCoins
            prefs.coins = newCoins
            prefs.completedCount += 1
            prefs.markToyCompleted(snap.activeToy.id.name)
            soundEngine.playLevelComplete()
            _state.update {
                it.copy(
                    coins = newCoins,
                    completedToyIds = prefs.getCompletedToyIds(),
                    isLevelComplete = true,
                    bonusClaimed = false,
                    stepProgress = 1f,
                )
            }
        }
    }

    fun selectSkin(skin: ToolSkin) {
        val unlocked = !skin.requiresAd || _state.value.unlockedSkinIds.contains(skin.id)
        if (unlocked) {
            prefs.setEquippedSkin(skin.toolKind.name, skin.id)
            soundEngine.playCoin()
            _state.update {
                it.copy(
                    equippedSkinsByTool = it.equippedSkinsByTool + (skin.toolKind to skin.id)
                )
            }
        } else {
            _state.update { it.copy(rewardRequest = ActiveRewardRequest.UnlockSkin(skin)) }
        }
    }

    fun togglePause(paused: Boolean) {
        _state.update { it.copy(isPaused = paused) }
    }

    fun toggleSound() {
        val next = !_state.value.soundEnabled
        prefs.soundEnabled = next
        soundEngine.enabled = next
        _state.update { it.copy(soundEnabled = next) }
    }

    fun toggleHaptics() {
        val next = !_state.value.hapticsEnabled
        prefs.hapticsEnabled = next
        _state.update { it.copy(hapticsEnabled = next) }
    }

    fun toggleNoAdsTest() {
        val next = !_state.value.noAdsEnabled
        prefs.noAdsEnabled = next
        _state.update { it.copy(noAdsEnabled = next) }
    }

    fun requestFreeCoinsAd() {
        _state.update { it.copy(rewardRequest = ActiveRewardRequest.FreeCoins) }
    }

    fun requestDoubleBonusAd() {
        val snap = _state.value
        if (snap.bonusClaimed) return
        _state.update {
            it.copy(rewardRequest = ActiveRewardRequest.DoubleBonus(snap.activeToy.rewardCoins))
        }
    }

    fun triggerTestInterstitial() {
        _state.update { it.copy(showInterstitial = true, isPaused = false) }
    }

    fun dismissInterstitial() {
        _state.update { it.copy(showInterstitial = false) }
    }

    fun dismissRewardAd() {
        _state.update { it.copy(rewardRequest = null) }
    }

    fun completeRewardAd() {
        val req = _state.value.rewardRequest ?: return
        soundEngine.playCoin()
        when (req) {
            is ActiveRewardRequest.FreeCoins -> {
                val updated = _state.value.coins + AdConfig.REWARD_FREE_COINS
                prefs.coins = updated
                _state.update { it.copy(coins = updated, rewardRequest = null) }
            }
            is ActiveRewardRequest.DoubleBonus -> {
                val updated = _state.value.coins + req.bonusCoins
                prefs.coins = updated
                _state.update {
                    it.copy(
                        coins = updated,
                        bonusClaimed = true,
                        rewardRequest = null,
                    )
                }
            }
            is ActiveRewardRequest.UnlockSkin -> {
                prefs.unlockSkin(req.skin.id)
                prefs.setEquippedSkin(req.skin.toolKind.name, req.skin.id)
                _state.update {
                    it.copy(
                        unlockedSkinIds = prefs.getUnlockedSkinIds(),
                        equippedSkinsByTool = it.equippedSkinsByTool + (req.skin.toolKind to req.skin.id),
                        rewardRequest = null,
                    )
                }
            }
        }
    }
}
