package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ads.TestBannerAdBar
import com.example.game.GameCatalog
import com.example.game.GameUiState
import com.example.game.ToyArtRenderer.drawToy
import com.example.game.ToyItem
import com.example.ui.theme.CreamCard
import com.example.ui.theme.DeepInk
import com.example.ui.theme.MintAccent
import com.example.ui.theme.SkyContainer
import com.example.ui.theme.SkyPrimary
import com.example.ui.theme.SoftInk
import com.example.ui.theme.SunnyGold
import com.example.ui.theme.SunnyGoldDark

@Composable
fun WorkshopHubScreen(
    state: GameUiState,
    onSelectToy: (ToyItem) -> Unit,
    onWatchFreeCoinsAd: () -> Unit,
    onToggleNoAds: () -> Unit,
    onToggleSound: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFFCDEEFF), Color(0xFFFFF8E8), Color(0xFFE7F7EC))
                )
            ),
    ) {
        // Top status-bar-safe HUD
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            CoinPill(coins = state.coins)
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    color = if (state.noAdsEnabled) MintAccent else Color.White,
                    shape = CircleShape,
                    shadowElevation = 3.dp,
                    border = BorderStroke(1.5.dp, if (state.noAdsEnabled) Color.White else Color(0xFFE53935).copy(alpha = 0.45f)),
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onToggleNoAds)
                        .testTag("hub_no_ads_btn"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Block,
                            contentDescription = stringResource(R.string.cd_no_ads),
                            tint = if (state.noAdsEnabled) Color.White else Color(0xFFE53935),
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
                Surface(
                    color = Color.White,
                    shape = CircleShape,
                    shadowElevation = 3.dp,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onToggleSound)
                        .testTag("hub_sound_btn"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (state.soundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                            contentDescription = stringResource(R.string.cd_sound),
                            tint = SkyPrimary,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }
        }

        // Scrollable Workshop Grid
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 152.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .then(
                    if (!state.bannerVisible) Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                    else Modifier
                ),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(modifier = Modifier.padding(bottom = 6.dp)) {
                    Text(
                        text = stringResource(R.string.label_workshop),
                        style = MaterialTheme.typography.displayLarge,
                        color = DeepInk,
                    )
                    Text(
                        text = stringResource(R.string.label_workshop_subtitle),
                        style = MaterialTheme.typography.bodyLarge,
                        color = SoftInk,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    // Rewarded Ad +100 Free Coins promo banner
                    Surface(
                        color = Color(0xFF193C5A),
                        shape = RoundedCornerShape(20.dp),
                        shadowElevation = 4.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(SunnyGold),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Stars,
                                    contentDescription = stringResource(R.string.cd_coin_icon),
                                    tint = DeepInk,
                                    modifier = Modifier.size(26.dp),
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.label_free_coins),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = SunnyGold,
                                )
                                Text(
                                    text = "${state.completedToyIds.size}/${GameCatalog.toys.size} toys sparkling clean",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White.copy(alpha = 0.85f),
                                )
                            }
                            Button(
                                onClick = onWatchFreeCoinsAd,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SunnyGold,
                                    contentColor = DeepInk,
                                ),
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("free_coins_ad_btn"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(2.dp))
                                Text(
                                    text = stringResource(R.string.label_watch_ad),
                                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                                )
                            }
                        }
                    }
                }
            }

            items(GameCatalog.toys, key = { it.id.name }) { toy ->
                val isDone = state.completedToyIds.contains(toy.id.name)
                ToyCard(
                    toy = toy,
                    completed = isDone,
                    onClick = { onSelectToy(toy) },
                )
            }
            item(span = { GridItemSpan(maxLineSpan) }) {
                Spacer(modifier = Modifier.height(10.dp))
            }
        }

        TestBannerAdBar(visible = state.bannerVisible)
    }
}

@Composable
fun CoinPill(
    coins: Int,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = Color.White,
        shape = CircleShape,
        shadowElevation = 4.dp,
        border = BorderStroke(2.dp, SunnyGold),
        modifier = modifier.height(42.dp),
    ) {
        Row(
            modifier = Modifier.padding(start = 6.dp, end = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(Brush.radialGradient(listOf(Color(0xFFFFEE58), SunnyGoldDark))),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Stars,
                    contentDescription = stringResource(R.string.cd_coin_icon),
                    tint = Color.White,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = coins.toString(),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = DeepInk,
            )
        }
    }
}

@Composable
private fun ToyCard(
    toy: ToyItem,
    completed: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        color = CreamCard,
        shape = RoundedCornerShape(22.dp),
        shadowElevation = 4.dp,
        border = BorderStroke(2.dp, if (completed) MintAccent else toy.accentColor.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag("toy_card_${toy.id.name.lowercase()}"),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(toy.accentColor.copy(alpha = 0.25f), SkyContainer.copy(alpha = 0.55f))
                        )
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val r = minOf(size.width, size.height) * 0.36f
                    drawToy(toy.id, Offset(size.width / 2f, size.height * 0.53f), r, inflationFactor = 1f)
                }
                if (completed) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = stringResource(R.string.cd_completed_step),
                        tint = MintAccent,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .size(24.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = toy.name,
                style = MaterialTheme.typography.titleMedium,
                color = DeepInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${toy.steps.size} tasks • +${toy.rewardCoins} coins",
                style = MaterialTheme.typography.labelMedium,
                color = SoftInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
