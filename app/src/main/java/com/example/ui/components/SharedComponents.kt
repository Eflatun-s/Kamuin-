package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Skateboarding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.BoosterType
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CoinGold
import com.example.ui.theme.MetroCyan
import com.example.ui.theme.TextPrimary

@Composable
fun CoinBalancePill(
    coins: Int,
    isInfinite: Boolean = false,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(CardSurface.copy(alpha = 0.92f))
            .border(1.dp, CoinGold.copy(alpha = 0.45f), RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.MonetizationOn,
            contentDescription = "Qızıl sikkələr",
            tint = CoinGold,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(5.dp))
        Text(
            text = if (isInfinite) "∞" else formatCompactNumber(coins),
            style = MaterialTheme.typography.labelLarge,
            color = CoinGold,
            fontWeight = FontWeight.Black
        )
    }
}

@Composable
fun HoverboardPill(
    count: Int,
    isInfinite: Boolean = false,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(CardSurface.copy(alpha = 0.92f))
            .border(1.dp, MetroCyan.copy(alpha = 0.45f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.Skateboarding,
            contentDescription = "Skeytbordlar",
            tint = MetroCyan,
            modifier = Modifier.size(17.dp)
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = if (isInfinite) "∞" else count.toString(),
            style = MaterialTheme.typography.labelLarge,
            color = TextPrimary
        )
    }
}

@Composable
fun BoosterBadgeIcon(
    type: BoosterType,
    modifier: Modifier = Modifier
) {
    val icon = boosterIcon(type)
    Box(
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(type.accent.copy(alpha = 0.18f))
            .border(1.5.dp, type.accent.copy(alpha = 0.65f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = type.title,
            tint = type.accent,
            modifier = Modifier.size(26.dp)
        )
    }
}

fun boosterIcon(type: BoosterType): ImageVector = when (type) {
    BoosterType.MAGNET -> Icons.Rounded.AutoAwesome
    BoosterType.JETPACK -> Icons.Rounded.RocketLaunch
    BoosterType.MULTIPLIER -> Icons.Rounded.MonetizationOn
    BoosterType.SUPER_SHOES -> Icons.Rounded.DirectionsRun
    BoosterType.SHIELD -> Icons.Rounded.Shield
}

@Composable
fun StatBadge(
    icon: ImageVector,
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(accent.copy(alpha = 0.12f))
            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = accent,
            modifier = Modifier.size(18.dp)
        )
        androidx.compose.foundation.layout.Column {
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge,
                color = TextPrimary,
                fontWeight = FontWeight.Black
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = accent
            )
        }
    }
}

fun formatCompactNumber(value: Int): String = when {
    value >= 1_000_000 -> String.format("%.1fM", value / 1_000_000f)
    value >= 10_000 -> String.format("%.1fK", value / 1_000f)
    else -> value.toString()
}
