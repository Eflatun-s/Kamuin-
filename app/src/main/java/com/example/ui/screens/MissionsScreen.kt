package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Train
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.DailyMissionEntity
import com.example.data.MissionType
import com.example.ui.GameUiState
import com.example.ui.components.CoinBalancePill
import com.example.ui.components.StatBadge
import com.example.ui.components.formatCompactNumber
import com.example.ui.theme.BorderGlow
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CoinGold
import com.example.ui.theme.MetroCyan
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.ModeEasyColor
import com.example.ui.theme.ModeHardColor
import com.example.ui.theme.ModeNormalColor
import com.example.ui.theme.StreetAmber
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun MissionsScreen(
    state: GameUiState,
    onClaimMission: (DailyMissionEntity) -> Unit,
    onRefreshMissions: () -> Unit,
    modifier: Modifier = Modifier
) {
    val completedCount = state.dailyMissions.count { it.isCompleted }
    val totalCount = state.dailyMissions.size.coerceAtLeast(1)
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_city_skyline)
    } else null

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MidnightBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header with twilight skyline artwork
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 7f)
                    .clip(RoundedCornerShape(24.dp))
                    .border(1.dp, MetroCyan.copy(alpha = 0.4f), RoundedCornerShape(24.dp))
            ) {
                AsyncImage(
                    model = R.drawable.img_city_skyline,
                    contentDescription = "Şəhər mənzərəsi",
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
                                    MidnightBg.copy(alpha = 0.35f),
                                    MidnightBg.copy(alpha = 0.88f)
                                )
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CoinBalancePill(coins = state.profile.coins)
                    IconButton(
                        onClick = onRefreshMissions,
                        modifier = Modifier.testTag("refresh_missions_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Tapşırıqları yenilə",
                            tint = MetroCyan
                        )
                    }
                }
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Text(
                        text = "GÜNDƏLİK TAPŞIRIQLAR",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = "Tapşırıqları bitir və qızıl sikkə qazan",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }
        }

        // Daily Progress Banner
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(CardSurface, MetroCyan.copy(alpha = 0.2f))
                        )
                    )
                    .border(1.dp, MetroCyan.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Bugünkü irəliləyiş",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "$completedCount / $totalCount",
                        style = MaterialTheme.typography.titleLarge,
                        color = MetroCyan,
                        fontWeight = FontWeight.Black
                    )
                }
                Spacer(Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { completedCount.toFloat() / totalCount.toFloat() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(50)),
                    color = MetroCyan,
                    trackColor = MidnightBg
                )
            }
        }

        // Mission List
        items(state.dailyMissions, key = { it.id }) { mission ->
            DailyMissionCard(
                mission = mission,
                onClaim = { onClaimMission(mission) }
            )
        }

        // Lifetime Statistics & Records
        item {
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Ümumi Statistika & Rekordlar",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatBadge(
                    icon = Icons.Rounded.Route,
                    label = "Cəmi məsafə",
                    value = "${formatCompactNumber(state.profile.totalDistance)} m",
                    accent = MetroCyan,
                    modifier = Modifier.weight(1f)
                )
                StatBadge(
                    icon = Icons.Rounded.MonetizationOn,
                    label = "Cəmi sikkə",
                    value = formatCompactNumber(state.profile.totalCoinsCollected),
                    accent = CoinGold,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatBadge(
                    icon = Icons.Rounded.EmojiEvents,
                    label = "Asan rekord",
                    value = state.profile.bestScoreEasy.toString(),
                    accent = ModeEasyColor,
                    modifier = Modifier.weight(1f)
                )
                StatBadge(
                    icon = Icons.Rounded.EmojiEvents,
                    label = "Normal rekord",
                    value = state.profile.bestScoreNormal.toString(),
                    accent = ModeNormalColor,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatBadge(
                    icon = Icons.Rounded.EmojiEvents,
                    label = "Çətin rekord",
                    value = state.profile.bestScoreHard.toString(),
                    accent = ModeHardColor,
                    modifier = Modifier.weight(1f)
                )
                StatBadge(
                    icon = Icons.Rounded.DirectionsRun,
                    label = "Cəmi qaçış",
                    value = state.profile.totalRuns.toString(),
                    accent = StreetAmber,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun DailyMissionCard(
    mission: DailyMissionEntity,
    onClaim: () -> Unit
) {
    val ratio = (mission.progress.toFloat() / mission.target.coerceAtLeast(1)).coerceIn(0f, 1f)
    val icon = missionIcon(mission.type)
    val accent = when {
        mission.isClaimed -> SuccessGreen
        mission.isCompleted -> CoinGold
        else -> MetroCyan
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(CardSurface)
            .border(
                width = if (mission.isCompleted && !mission.isClaimed) 1.5.dp else 1.dp,
                color = if (mission.isCompleted && !mission.isClaimed) CoinGold else BorderGlow,
                shape = RoundedCornerShape(20.dp)
            )
            .padding(14.dp)
            .testTag("mission_card_${mission.type}")
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (mission.isClaimed) Icons.Rounded.CheckCircle else icon,
                    contentDescription = mission.title,
                    tint = accent,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = mission.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Text(
                    text = mission.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
            Spacer(Modifier.width(8.dp))
            when {
                mission.isClaimed -> {
                    Surface(
                        color = SuccessGreen.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "Alındı",
                            style = MaterialTheme.typography.labelSmall,
                            color = SuccessGreen,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
                mission.isCompleted -> {
                    Button(
                        onClick = onClaim,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CoinGold),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("claim_mission_${mission.type}")
                    ) {
                        Text(
                            text = "+${mission.rewardCoins}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MidnightBg,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
                else -> {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(CoinGold.copy(alpha = 0.12f))
                            .padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MonetizationOn,
                            contentDescription = null,
                            tint = CoinGold,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = mission.rewardCoins.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            color = CoinGold
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            LinearProgressIndicator(
                progress = { ratio },
                modifier = Modifier
                    .weight(1f)
                    .height(8.dp)
                    .clip(RoundedCornerShape(50)),
                color = accent,
                trackColor = MidnightBg
            )
            Text(
                text = "${mission.progress} / ${mission.target}",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }
    }
}

private fun missionIcon(typeStr: String): ImageVector =
    when (runCatching { MissionType.valueOf(typeStr) }.getOrNull()) {
        MissionType.COLLECT_COINS -> Icons.Rounded.MonetizationOn
        MissionType.RUN_DISTANCE -> Icons.Rounded.Route
        MissionType.JUMP_COUNT -> Icons.Rounded.DirectionsRun
        MissionType.ROLL_COUNT -> Icons.Rounded.Flag
        MissionType.DODGE_TRAINS -> Icons.Rounded.Train
        MissionType.USE_POWERUPS -> Icons.Rounded.AutoAwesome
        MissionType.REACH_SCORE -> Icons.Rounded.EmojiEvents
        MissionType.PLAY_RUNS -> Icons.Rounded.Flag
        null -> Icons.Rounded.Flag
    }
