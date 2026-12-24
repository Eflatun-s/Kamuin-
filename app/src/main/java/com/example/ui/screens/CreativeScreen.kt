package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Train
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.GameUiState
import com.example.ui.components.CoinBalancePill
import com.example.ui.theme.BorderGlow
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CoinGold
import com.example.ui.theme.MetroCyan
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.ModeCreativeAlt
import com.example.ui.theme.ModeCreativeColor
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun CreativeScreen(
    state: GameUiState,
    onGrantCoins: () -> Unit,
    onUnlockAllCharacters: () -> Unit,
    onMaxAllBoosters: () -> Unit,
    onUpdateConfig: (
        godMode: Boolean?,
        infiniteCoins: Boolean?,
        magnetAlways: Boolean?,
        jetpackAlways: Boolean?,
        speedMultiplier: Float?,
        spawnObstacles: Boolean?
    ) -> Unit,
    onStartCreativeRun: () -> Unit,
    modifier: Modifier = Modifier
) {
    val p = state.profile

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MidnightBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Iridescent Header Banner
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(ModeCreativeAlt, ModeCreativeColor, Color(0xFFEC4899))
                        )
                    )
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.22f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AllInclusive,
                            contentDescription = "Kreativ mod",
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    CoinBalancePill(coins = p.coins, isInfinite = p.creativeInfiniteCoins)
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "KREATİV MOD (HİYLƏ)",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = "Hər şey sonsuzdur: ölümsüzlük, limitsiz sikkə, bütün personajlar və güclər sərbəstdir!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.9f)
                )
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = onStartCreativeRun,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("start_creative_run_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = ModeCreativeAlt,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "KREATİV QAÇIŞA BAŞLA",
                        style = MaterialTheme.typography.labelLarge,
                        color = ModeCreativeAlt,
                        fontWeight = FontWeight.Black
                    )
                }
            }
        }

        // Instant Cheat Actions
        item {
            Text(
                text = "Bir Kliklə Hiylələr",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickCheatTile(
                    icon = Icons.Rounded.MonetizationOn,
                    title = "+50,000",
                    subtitle = "Qızıl sikkə",
                    accent = CoinGold,
                    onClick = onGrantCoins,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("cheat_coins_button")
                )
                QuickCheatTile(
                    icon = Icons.Rounded.Group,
                    title = "Bütün",
                    subtitle = "Personajları aç",
                    accent = MetroCyan,
                    onClick = onUnlockAllCharacters,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("cheat_unlock_all_button")
                )
                QuickCheatTile(
                    icon = Icons.Rounded.Bolt,
                    title = "MAX Lv.5",
                    subtitle = "Bütün güclər",
                    accent = ModeCreativeColor,
                    onClick = onMaxAllBoosters,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("cheat_max_boosters_button")
                )
            }
        }

        // Toggle Switches
        item {
            Text(
                text = "Qaçış İçi Hiylə Parametrləri",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
            Spacer(Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                CheatToggleRow(
                    icon = Icons.Rounded.Shield,
                    title = "Ölümsüzlük (God Mode)",
                    description = "Maneələrə dəysən belə oyun bitmir, qığılcımla dağılır.",
                    checked = p.creativeGodMode,
                    accent = ModeCreativeColor,
                    onCheckedChange = { onUpdateConfig(it, null, null, null, null, null) }
                )
                CheatToggleRow(
                    icon = Icons.Rounded.MonetizationOn,
                    title = "Sonsuz Sikkə Yağışı",
                    description = "Hər götürülən sikkəyə +10 əlavə bonus qızıl verir.",
                    checked = p.creativeInfiniteCoins,
                    accent = CoinGold,
                    onCheckedChange = { onUpdateConfig(null, it, null, null, null, null) }
                )
                CheatToggleRow(
                    icon = Icons.Rounded.AutoAwesome,
                    title = "Daimi Maqnit",
                    description = "Bütün sikkələri avtomatik özünə çəkir.",
                    checked = p.creativeMagnetAlways,
                    accent = Color(0xFFFF5252),
                    onCheckedChange = { onUpdateConfig(null, null, it, null, null, null) }
                )
                CheatToggleRow(
                    icon = Icons.Rounded.RocketLaunch,
                    title = "Daimi Reaktiv (Uçuş)",
                    description = "Qaçış boyu göydə uç və qızıl zolaqları topla!",
                    checked = p.creativeJetpackAlways,
                    accent = Color(0xFFFF9800),
                    onCheckedChange = { onUpdateConfig(null, null, null, it, null, null) }
                )
                CheatToggleRow(
                    icon = Icons.Rounded.Train,
                    title = "Maneələr Aktivdir",
                    description = "Bağlasan yalnız sikkə və gücləndiricilər gəlir.",
                    checked = p.creativeSpawnObstacles,
                    accent = MetroCyan,
                    onCheckedChange = { onUpdateConfig(null, null, null, null, null, it) }
                )
            }
        }

        // Speed Multiplier Slider
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(CardSurface)
                    .border(1.dp, BorderGlow, RoundedCornerShape(20.dp))
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Speed,
                            contentDescription = "Sürət",
                            tint = MetroCyan
                        )
                        Text(
                            text = "Qaçış Sürəti",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                    }
                    Text(
                        text = String.format("%.1fx", p.creativeSpeedMultiplier),
                        style = MaterialTheme.typography.titleLarge,
                        color = ModeCreativeColor,
                        fontWeight = FontWeight.Black
                    )
                }
                Slider(
                    value = p.creativeSpeedMultiplier,
                    onValueChange = { onUpdateConfig(null, null, null, null, it, null) },
                    valueRange = 0.5f..2.5f,
                    steps = 7,
                    colors = SliderDefaults.colors(
                        thumbColor = ModeCreativeColor,
                        activeTrackColor = ModeCreativeColor,
                        inactiveTrackColor = MidnightBg
                    )
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("0.5x Yavaş", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    Text("1.5x Sürətli", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    Text("2.5x İşıq", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                }
            }
        }
    }
}

@Composable
private fun QuickCheatTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(CardSurface)
            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = subtitle, tint = accent, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.height(6.dp))
        Text(text = title, style = MaterialTheme.typography.labelLarge, color = TextPrimary, fontWeight = FontWeight.Black)
        Text(text = subtitle, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
    }
}

@Composable
private fun CheatToggleRow(
    icon: ImageVector,
    title: String,
    description: String,
    checked: Boolean,
    accent: Color,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(CardSurface)
            .border(1.dp, if (checked) accent.copy(alpha = 0.5f) else BorderGlow, RoundedCornerShape(18.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(accent.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = title, tint = accent, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            Text(text = description, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        }
        Spacer(Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = accent,
                uncheckedTrackColor = MidnightBg
            )
        )
    }
}
