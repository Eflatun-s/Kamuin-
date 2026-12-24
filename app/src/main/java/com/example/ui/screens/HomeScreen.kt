package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.GameMode
import com.example.game.CharacterAvatar
import com.example.ui.GameUiState
import com.example.ui.components.CoinBalancePill
import com.example.ui.components.HoverboardPill
import com.example.ui.theme.BorderGlow
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceElevated
import com.example.ui.theme.CoinGold
import com.example.ui.theme.MetroCyan
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.ModeCreativeAlt
import com.example.ui.theme.ModeCreativeColor
import com.example.ui.theme.StreetAmber
import com.example.ui.theme.StreetAmberDark
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun HomeScreen(
    state: GameUiState,
    onSelectMode: (GameMode) -> Unit,
    onStartGame: () -> Unit,
    onOpenShop: () -> Unit,
    onOpenCreative: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_hero_banner)
    } else null

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MidnightBg),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Banner with Top Balance Strip
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 10.5f)
            ) {
                AsyncImage(
                    model = R.drawable.img_hero_banner,
                    contentDescription = "Metro Qaçış əsas səhnə",
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    MidnightBg.copy(alpha = 0.65f),
                                    Color.Transparent,
                                    MidnightBg.copy(alpha = 0.96f)
                                )
                            )
                        )
                )

                // Top status strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CoinBalancePill(
                            coins = state.profile.coins,
                            isInfinite = state.selectedMode.isCreative && state.profile.creativeInfiniteCoins
                        )
                        HoverboardPill(
                            count = state.profile.hoverboards,
                            isInfinite = state.selectedMode.isCreative
                        )
                    }
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(CardSurface.copy(alpha = 0.78f))
                            .testTag("settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "Parametrlər",
                            tint = TextPrimary
                        )
                    }
                }

                // Game title at bottom of hero
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            color = StreetAmber,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "SONSUZ QAÇIŞ",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        if (state.selectedMode.isCreative) {
                            Surface(
                                color = ModeCreativeColor,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "KREATİV ∞",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "METRO QAÇIŞ",
                        style = MaterialTheme.typography.displayLarge,
                        color = TextPrimary
                    )
                }
            }
        }

        // Primary Play CTA
        item {
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                Button(
                    onClick = onStartGame,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(62.dp)
                        .testTag("start_game_button"),
                    shape = RoundedCornerShape(20.dp),
                    contentPadding = PaddingValues(0.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                brush = if (state.selectedMode.isCreative) {
                                    Brush.horizontalGradient(listOf(ModeCreativeColor, ModeCreativeAlt))
                                } else {
                                    Brush.horizontalGradient(listOf(StreetAmber, StreetAmberDark))
                                },
                                shape = RoundedCornerShape(20.dp)
                            )
                            .border(
                                width = 1.5.dp,
                                color = Color.White.copy(alpha = 0.28f),
                                shape = RoundedCornerShape(20.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(32.dp)
                            )
                            Text(
                                text = "QAÇIŞA BAŞLA • ${state.selectedMode.title.uppercase()}",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }
                }
            }
        }

        // Selected Character Spotlight
        item {
            val char = state.selectedCharacter
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(CardSurface, char.bodyColor.copy(alpha = 0.24f))
                        )
                    )
                    .border(1.dp, BorderGlow, RoundedCornerShape(22.dp))
                    .clickable(onClick = onOpenShop)
                    .padding(14.dp)
                    .testTag("selected_character_card"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(MidnightBg.copy(alpha = 0.7f)),
                    contentAlignment = Alignment.Center
                ) {
                    CharacterAvatar(
                        character = char,
                        modifier = Modifier.size(66.dp)
                    )
                }
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = char.name,
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                    Text(
                        text = char.roleTitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MetroCyan
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = char.perkText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(CardSurfaceElevated)
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "Dəyiş",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextPrimary
                    )
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = "Personaj mağazası",
                        tint = MetroCyan,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // 4 Game Modes Header + 2x2 Grid
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Oyun Modunu Seç",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "4 mod",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ModeCard(
                        mode = GameMode.EASY,
                        icon = Icons.Rounded.Star,
                        bestScore = state.profile.bestScoreEasy,
                        selected = state.selectedMode == GameMode.EASY,
                        onClick = { onSelectMode(GameMode.EASY) },
                        modifier = Modifier.weight(1f)
                    )
                    ModeCard(
                        mode = GameMode.NORMAL,
                        icon = Icons.Rounded.Speed,
                        bestScore = state.profile.bestScoreNormal,
                        selected = state.selectedMode == GameMode.NORMAL,
                        onClick = { onSelectMode(GameMode.NORMAL) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ModeCard(
                        mode = GameMode.HARD,
                        icon = Icons.Rounded.LocalFireDepartment,
                        bestScore = state.profile.bestScoreHard,
                        selected = state.selectedMode == GameMode.HARD,
                        onClick = { onSelectMode(GameMode.HARD) },
                        modifier = Modifier.weight(1f)
                    )
                    ModeCard(
                        mode = GameMode.CREATIVE,
                        icon = Icons.Rounded.AllInclusive,
                        bestScore = state.profile.bestScoreCreative,
                        selected = state.selectedMode == GameMode.CREATIVE,
                        onClick = { onSelectMode(GameMode.CREATIVE) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Quick Creative Cheat Hint Card
        item {
            AnimatedVisibility(visible = state.selectedMode.isCreative) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(ModeCreativeAlt.copy(alpha = 0.25f), ModeCreativeColor.copy(alpha = 0.25f))
                            )
                        )
                        .border(1.dp, ModeCreativeColor.copy(alpha = 0.6f), RoundedCornerShape(18.dp))
                        .clickable(onClick = onOpenCreative)
                        .padding(14.dp)
                        .testTag("open_creative_panel_card"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(ModeCreativeColor.copy(alpha = 0.25f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = "Kreativ hiylə paneli",
                            tint = Color.White
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Kreativ Hiylə Paneli Aktivdir",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "Ölümsüzlük, sürət və sonsuz sikkə ayarlarını tənzimlə",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = ModeCreativeColor
                    )
                }
            }
        }
    }
}

@Composable
private fun ModeCard(
    mode: GameMode,
    icon: ImageVector,
    bestScore: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg = if (selected) {
        Brush.verticalGradient(listOf(mode.accent.copy(alpha = 0.28f), CardSurface))
    } else {
        Brush.verticalGradient(listOf(CardSurface, CardSurface))
    }
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(bg)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) mode.accent else BorderGlow,
                shape = RoundedCornerShape(20.dp)
            )
            .clickable(onClick = onClick)
            .padding(14.dp)
            .testTag("mode_card_${mode.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(mode.accent.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = mode.title,
                    tint = mode.accent,
                    modifier = Modifier.size(22.dp)
                )
            }
            Surface(
                color = mode.accent.copy(alpha = 0.18f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = mode.badge,
                    style = MaterialTheme.typography.labelSmall,
                    color = mode.accent,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = mode.title,
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = mode.description,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            lineHeight = 16.sp
        )
        Spacer(Modifier.height(8.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.EmojiEvents,
                contentDescription = null,
                tint = CoinGold,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = "Rekord: $bestScore",
                style = MaterialTheme.typography.labelSmall,
                color = CoinGold
            )
        }
    }
}
