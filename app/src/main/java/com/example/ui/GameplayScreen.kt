package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ads.TestBannerAdBar
import com.example.game.GameCatalog
import com.example.game.GameUiState
import com.example.game.InteractiveCleaningStage
import com.example.game.SoundEngine
import com.example.game.ToolSkin
import com.example.game.ToyArtRenderer.drawToolGraphic
import com.example.ui.theme.DeepInk
import com.example.ui.theme.MintAccent
import com.example.ui.theme.SkyPrimary
import com.example.ui.theme.SoftInk
import com.example.ui.theme.SunnyGold
import kotlin.math.roundToInt

@Composable
fun GameplayScreen(
    state: GameUiState,
    soundEngine: SoundEngine,
    onProgressChanged: (Float) -> Unit,
    onStepCompleted: () -> Unit,
    onSelectSkin: (ToolSkin) -> Unit,
    onTogglePause: (Boolean) -> Unit,
    onToggleSound: () -> Unit,
    onToggleHaptics: () -> Unit,
    onToggleNoAds: () -> Unit,
    onTestInterstitial: () -> Unit,
    onRestart: () -> Unit,
    onNextToy: () -> Unit,
    onGoHome: () -> Unit,
    onWatchDoubleBonus: () -> Unit,
) {
    BackHandler {
        if (state.isPaused) onTogglePause(false) else onGoHome()
    }

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(state.activeToy.bgDrawable)
    } else null

    Box(modifier = Modifier.fillMaxSize()) {
        // Full-bleed atmospheric backdrop (soccer pitch / wooden workbench / playroom mat)
        AsyncImage(
            model = state.activeToy.bgDrawable,
            contentDescription = null,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )

        Column(modifier = Modifier.fillMaxSize()) {
            // Top HUD matching screenshot layout
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CoinPill(coins = state.coins)
                    Text(
                        text = state.activeToy.name,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(14.dp),
                        shadowElevation = 4.dp,
                        border = BorderStroke(1.5.dp, Color(0xFFDDE3EA)),
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onTogglePause(true) }
                            .testTag("pause_btn"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Pause,
                                contentDescription = stringResource(R.string.cd_pause),
                                tint = DeepInk,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                // No-Ads button + Step sequence strip + % meter
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Surface(
                        color = if (state.noAdsEnabled) MintAccent else Color.White,
                        shape = RoundedCornerShape(14.dp),
                        shadowElevation = 4.dp,
                        border = BorderStroke(1.5.dp, if (state.noAdsEnabled) Color.White else Color(0xFFE53935).copy(alpha = 0.55f)),
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onToggleNoAds)
                            .testTag("game_no_ads_btn"),
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Block,
                                contentDescription = stringResource(R.string.cd_no_ads),
                                tint = if (state.noAdsEnabled) Color.White else Color(0xFFE53935),
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = "ADS",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                                color = if (state.noAdsEnabled) Color.White else DeepInk,
                            )
                        }
                    }

                    // Step tool progression strip
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        state.activeToy.steps.forEachIndexed { idx, tool ->
                            val isActive = idx == state.stepIndex && !state.isLevelComplete
                            val isDone = idx < state.stepIndex || state.isLevelComplete
                            val skin = GameCatalog.defaultSkinFor(tool)
                            val tileSize = if (isActive) 62.dp else 44.dp
                            Box(contentAlignment = Alignment.TopEnd) {
                                Surface(
                                    color = if (isActive) skin.cardBg else Color(0xFFEFECE6),
                                    shape = RoundedCornerShape(if (isActive) 16.dp else 12.dp),
                                    shadowElevation = if (isActive) 6.dp else 2.dp,
                                    border = BorderStroke(
                                        width = if (isActive) 3.dp else 1.5.dp,
                                        color = if (isActive) MintAccent else Color.White.copy(alpha = 0.8f),
                                    ),
                                    modifier = Modifier.size(tileSize),
                                ) {
                                    Canvas(modifier = Modifier.fillMaxSize().padding(4.dp)) {
                                        drawToolGraphic(
                                            skin = if (isActive) state.activeSkin else skin,
                                            center = Offset(size.width / 2f, size.height / 2f),
                                            sizePx = minOf(size.width, size.height) * 0.85f,
                                            tiltDeg = -10f,
                                        )
                                    }
                                }
                                if (isDone) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = stringResource(R.string.cd_completed_step),
                                        tint = MintAccent,
                                        modifier = Modifier
                                            .size(18.dp)
                                            .background(Color.White, CircleShape),
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(48.dp))
                }
                // Live percentage pill & action hint centered right under active tool
                Spacer(modifier = Modifier.height(6.dp))
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Surface(
                        color = Color(0xCC12202E),
                        shape = CircleShape,
                    ) {
                        Text(
                            text = "${(state.stepProgress * 100).roundToInt()}%  •  ${state.activeTool.verbHint}",
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                        )
                    }
                }
            }

            // Interactive cleaning/repair canvas stage
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                InteractiveCleaningStage(
                    toy = state.activeToy,
                    activeTool = state.activeTool,
                    activeSkin = state.activeSkin,
                    stepKey = "${state.runCounter}_${state.activeToy.id.name}_${state.stepIndex}",
                    hapticsEnabled = state.hapticsEnabled,
                    soundEngine = soundEngine,
                    onProgressChanged = onProgressChanged,
                    onStepCompleted = onStepCompleted,
                )
            }

            // Bottom 3-card Tool Skin Selector (Equipped / Free / Ad) matching screenshot
            val skins = GameCatalog.skinsFor(state.activeTool)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .then(
                        if (!state.bannerVisible) Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                        else Modifier
                    ),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                skins.forEach { skin ->
                    val isEquipped = state.activeSkin.id == skin.id
                    val isUnlocked = !skin.requiresAd || state.unlockedSkinIds.contains(skin.id)
                    SkinCard(
                        skin = skin,
                        isEquipped = isEquipped,
                        isUnlocked = isUnlocked,
                        onClick = { onSelectSkin(skin) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            TestBannerAdBar(visible = state.bannerVisible)
        }

        // Pause Menu Dialog Overlay
        AnimatedVisibility(
            visible = state.isPaused,
            enter = fadeIn() + scaleIn(initialScale = 0.92f),
            exit = fadeOut(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xA60E1F2E)),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(26.dp),
                    shadowElevation = 10.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = stringResource(R.string.label_paused),
                            style = MaterialTheme.typography.headlineMedium,
                            color = DeepInk,
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        SettingSwitchRow(
                            label = stringResource(R.string.label_sound_fx),
                            checked = state.soundEnabled,
                            onCheckedChange = { onToggleSound() },
                        )
                        SettingSwitchRow(
                            label = stringResource(R.string.label_haptics),
                            checked = state.hapticsEnabled,
                            onCheckedChange = { onToggleHaptics() },
                        )
                        SettingSwitchRow(
                            label = stringResource(R.string.label_no_ads_test),
                            checked = state.noAdsEnabled,
                            onCheckedChange = { onToggleNoAds() },
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = { onTogglePause(false) },
                            colors = ButtonDefaults.buttonColors(containerColor = MintAccent),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("resume_btn"),
                        ) {
                            Icon(Icons.Rounded.PlayArrow, null)
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.label_resume))
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedButton(
                                onClick = onRestart,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("restart_btn"),
                            ) {
                                Icon(Icons.Rounded.Refresh, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Restart")
                            }
                            OutlinedButton(
                                onClick = onGoHome,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("home_btn"),
                            ) {
                                Icon(Icons.Rounded.Home, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Toys")
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = onTestInterstitial,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("test_interstitial_btn"),
                        ) {
                            Text(stringResource(R.string.label_test_interstitial))
                        }
                    }
                }
            }
        }

        // Sparkling Clean Level-Complete Overlay with 2x Bonus Rewarded Ad
        AnimatedVisibility(
            visible = state.isLevelComplete,
            enter = fadeIn() + scaleIn(initialScale = 0.88f),
            exit = fadeOut(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xB30E1F2E)),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(28.dp),
                    border = BorderStroke(3.dp, SunnyGold),
                    shadowElevation = 12.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            repeat(3) {
                                Icon(
                                    imageVector = Icons.Rounded.Stars,
                                    contentDescription = null,
                                    tint = SunnyGold,
                                    modifier = Modifier.size(40.dp),
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.label_awesome),
                            style = MaterialTheme.typography.headlineLarge,
                            color = DeepInk,
                        )
                        Text(
                            text = "${state.activeToy.name} restored! +${state.activeToy.rewardCoins} coins earned",
                            style = MaterialTheme.typography.bodyLarge,
                            color = SoftInk,
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = onWatchDoubleBonus,
                            enabled = !state.bonusClaimed,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SunnyGold,
                                contentColor = DeepInk,
                                disabledContainerColor = MintAccent.copy(alpha = 0.2f),
                                disabledContentColor = MintAccent,
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("claim_2x_ad_btn"),
                        ) {
                            Icon(
                                imageVector = if (state.bonusClaimed) Icons.Rounded.CheckCircle else Icons.Rounded.PlayArrow,
                                contentDescription = null,
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (state.bonusClaimed) {
                                    stringResource(R.string.label_claimed_2x)
                                } else {
                                    "${stringResource(R.string.label_claim_2x)} (+${state.activeToy.rewardCoins})"
                                },
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = onNextToy,
                            colors = ButtonDefaults.buttonColors(containerColor = SkyPrimary),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("next_toy_btn"),
                        ) {
                            Text(
                                text = stringResource(R.string.label_next_item),
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedButton(
                                onClick = onRestart,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f).height(48.dp),
                            ) {
                                Text(stringResource(R.string.label_replay))
                            }
                            OutlinedButton(
                                onClick = onGoHome,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f).height(48.dp),
                            ) {
                                Text(stringResource(R.string.label_workshop_home))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SkinCard(
    skin: ToolSkin,
    isEquipped: Boolean,
    isUnlocked: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = Color(0xFFFFF8E8),
        shape = RoundedCornerShape(18.dp),
        shadowElevation = if (isEquipped) 8.dp else 3.dp,
        border = BorderStroke(
            width = if (isEquipped) 3.dp else 2.dp,
            color = if (isEquipped) Color(0xFFFFF59D) else Color.White,
        ),
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("skin_card_${skin.id}"),
    ) {
        Column(
            modifier = Modifier.padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(skin.cardBg),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
                    drawToolGraphic(
                        skin = skin,
                        center = Offset(size.width / 2f, size.height / 2f),
                        sizePx = minOf(size.width, size.height) * 0.9f,
                        tiltDeg = -14f,
                    )
                }
            }
            Spacer(modifier = Modifier.height(5.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                when {
                    isEquipped -> {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = MintAccent,
                            modifier = Modifier.size(15.dp),
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = stringResource(R.string.label_equipped),
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                            color = DeepInk,
                            maxLines = 1,
                        )
                    }
                    isUnlocked -> {
                        Text(
                            text = stringResource(R.string.label_free),
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                            color = DeepInk,
                            maxLines = 1,
                        )
                    }
                    else -> {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = stringResource(R.string.cd_ad_badge),
                            tint = SkyPrimary,
                            modifier = Modifier.size(15.dp),
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = stringResource(R.string.label_ad),
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                            color = SkyPrimary,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = DeepInk,
        )
        Switch(checked = checked, onCheckedChange = { onCheckedChange() })
    }
}
