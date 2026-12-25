package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ads.TestInterstitialAdOverlay
import com.example.ads.TestRewardedAdOverlay
import com.example.game.GameViewModel
import com.example.game.ScreenMode
import com.example.ui.GameplayScreen
import com.example.ui.WorkshopHubScreen
import com.example.ui.theme.TidyCraftTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TidyCraftTheme {
                val vm: GameViewModel = viewModel()
                val state by vm.state.collectAsStateWithLifecycle()

                Box(modifier = Modifier.fillMaxSize()) {
                    when (state.screen) {
                        ScreenMode.HUB -> WorkshopHubScreen(
                            state = state,
                            onSelectToy = vm::startToy,
                            onWatchFreeCoinsAd = vm::requestFreeCoinsAd,
                            onToggleNoAds = vm::toggleNoAdsTest,
                            onToggleSound = vm::toggleSound,
                        )
                        ScreenMode.PLAY -> GameplayScreen(
                            state = state,
                            soundEngine = vm.soundEngine,
                            onProgressChanged = vm::setStepProgress,
                            onStepCompleted = vm::onCurrentStepFinished,
                            onSelectSkin = vm::selectSkin,
                            onTogglePause = vm::togglePause,
                            onToggleSound = vm::toggleSound,
                            onToggleHaptics = vm::toggleHaptics,
                            onToggleNoAds = vm::toggleNoAdsTest,
                            onTestInterstitial = vm::triggerTestInterstitial,
                            onRestart = vm::restartActiveToy,
                            onNextToy = vm::nextToy,
                            onGoHome = vm::goHome,
                            onWatchDoubleBonus = vm::requestDoubleBonusAd,
                        )
                    }

                    state.rewardRequest?.let { req ->
                        TestRewardedAdOverlay(
                            rewardDescription = req.description,
                            onRewardEarned = vm::completeRewardAd,
                            onDismiss = vm::dismissRewardAd,
                        )
                    }

                    if (state.showInterstitial) {
                        TestInterstitialAdOverlay(onDismiss = vm::dismissInterstitial)
                    }
                }
            }
        }
    }
}
