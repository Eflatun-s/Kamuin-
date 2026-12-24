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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Skateboarding
import androidx.compose.material.icons.rounded.Upgrade
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.BoosterType
import com.example.data.GameCatalog
import com.example.data.RunnerCharacter
import com.example.game.CharacterAvatar
import com.example.ui.GameUiState
import com.example.ui.components.BoosterBadgeIcon
import com.example.ui.components.CoinBalancePill
import com.example.ui.components.HoverboardPill
import com.example.ui.theme.BorderGlow
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceElevated
import com.example.ui.theme.CoinGold
import com.example.ui.theme.MetroCyan
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.ModeCreativeColor
import com.example.ui.theme.StreetAmber
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ShopScreen(
    state: GameUiState,
    onSelectOrBuyCharacter: (RunnerCharacter) -> Unit,
    onUpgradeBooster: (BoosterType) -> Unit,
    onBuyHoverboards: (Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Characters, 1 = Boosters
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_shop_banner)
    } else null

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MidnightBg),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 7.5f)
            ) {
                AsyncImage(
                    model = R.drawable.img_shop_banner,
                    contentDescription = "Mağaza vitrini",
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
                                    MidnightBg.copy(alpha = 0.55f),
                                    MidnightBg.copy(alpha = 0.25f),
                                    MidnightBg
                                )
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "MAĞAZA",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Black
                    )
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
                }
            }
        }

        // Segmented Category Tabs
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(CardSurface)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                ShopTabButton(
                    label = "Personajlar (${GameCatalog.characters.size})",
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("shop_tab_characters")
                )
                ShopTabButton(
                    label = "Gücləndiricilər",
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("shop_tab_boosters")
                )
            }
        }

        if (selectedTab == 0) {
            if (state.selectedMode.isCreative) {
                item {
                    Surface(
                        color = ModeCreativeColor.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .border(1.dp, ModeCreativeColor.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                    ) {
                        Text(
                            text = "Kreativ mod aktivdir: bütün personajlar ödənişsiz seçilə bilər!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
            items(GameCatalog.characters, key = { it.id }) { character ->
                val isOwned = state.ownedCharacterIds.contains(character.id) || state.selectedMode.isCreative
                val isSelected = state.profile.selectedCharacterId == character.id
                CharacterShopCard(
                    character = character,
                    isOwned = isOwned,
                    isSelected = isSelected,
                    canAfford = state.profile.coins >= character.price,
                    onClick = { onSelectOrBuyCharacter(character) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        } else {
            // Hoverboard Consumables Pack
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Skeytbordlar (Qəzadan Xilas)",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        HoverboardPackCard(
                            title = "1× Skeytbord",
                            subtitle = "Toqquşmadan 1 dəfə qoruyur",
                            price = GameCatalog.HOVERBOARD_PRICE,
                            canAfford = state.profile.coins >= GameCatalog.HOVERBOARD_PRICE,
                            onBuy = { onBuyHoverboards(1, GameCatalog.HOVERBOARD_PRICE) },
                            modifier = Modifier.weight(1f)
                        )
                        HoverboardPackCard(
                            title = "5× Paket",
                            subtitle = "20% qənaətli fürsət!",
                            price = GameCatalog.HOVERBOARD_PACK_PRICE,
                            badge = "-20%",
                            canAfford = state.profile.coins >= GameCatalog.HOVERBOARD_PACK_PRICE,
                            onBuy = {
                                onBuyHoverboards(
                                    GameCatalog.HOVERBOARD_PACK_COUNT,
                                    GameCatalog.HOVERBOARD_PACK_PRICE
                                )
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            item {
                Text(
                    text = "Gücləndirici Səviyyələri",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }

            items(BoosterType.entries, key = { it.id }) { booster ->
                val level = state.boosterLevels[booster.id] ?: 1
                BoosterShopCard(
                    booster = booster,
                    level = level,
                    coins = state.profile.coins,
                    onUpgrade = { onUpgradeBooster(booster) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
    }
}

@Composable
private fun ShopTabButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) StreetAmber else Color.Transparent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) Color.White else TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun CharacterShopCard(
    character: RunnerCharacter,
    isOwned: Boolean,
    isSelected: Boolean,
    canAfford: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(
                        CardSurface,
                        if (isSelected) character.accentColor.copy(alpha = 0.22f) else character.bodyColor.copy(alpha = 0.14f)
                    )
                )
            )
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) character.accentColor else BorderGlow,
                shape = RoundedCornerShape(20.dp)
            )
            .clickable(onClick = onClick)
            .padding(12.dp)
            .testTag("character_card_${character.id}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(76.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(MidnightBg.copy(alpha = 0.72f)),
            contentAlignment = Alignment.Center
        ) {
            CharacterAvatar(character = character, modifier = Modifier.size(68.dp))
            if (!isOwned) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(MidnightBg.copy(alpha = 0.85f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = "Kilidli",
                        tint = CoinGold,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = character.name,
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
            Text(
                text = character.roleTitle,
                style = MaterialTheme.typography.labelSmall,
                color = MetroCyan
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = character.perkText,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                maxLines = 2
            )
        }
        Spacer(Modifier.width(8.dp))
        when {
            isSelected -> {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(SuccessGreen.copy(alpha = 0.2f))
                        .border(1.dp, SuccessGreen, RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "Seçilib",
                        tint = SuccessGreen,
                        modifier = Modifier.size(16.dp)
                    )
                    Text("Seçilib", style = MaterialTheme.typography.labelSmall, color = SuccessGreen)
                }
            }
            isOwned -> {
                Button(
                    onClick = onClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CardSurfaceElevated),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text("Seç", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                }
            }
            else -> {
                Button(
                    onClick = onClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (canAfford) StreetAmber else CardSurfaceElevated
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MonetizationOn,
                        contentDescription = null,
                        tint = if (canAfford) CoinGold else TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = character.price.toString(),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (canAfford) Color.White else TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun HoverboardPackCard(
    title: String,
    subtitle: String,
    price: Int,
    canAfford: Boolean,
    onBuy: () -> Unit,
    badge: String? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(CardSurface)
            .border(1.dp, MetroCyan.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
            .clickable(onClick = onBuy)
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Skateboarding,
                contentDescription = title,
                tint = MetroCyan,
                modifier = Modifier.size(28.dp)
            )
            if (badge != null) {
                Surface(color = SuccessGreen, shape = RoundedCornerShape(8.dp)) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = MidnightBg,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(text = title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
        Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary, maxLines = 2)
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(if (canAfford) StreetAmber else CardSurfaceElevated)
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.MonetizationOn,
                contentDescription = null,
                tint = if (canAfford) CoinGold else TextSecondary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = price.toString(),
                style = MaterialTheme.typography.labelLarge,
                color = if (canAfford) Color.White else TextSecondary
            )
        }
    }
}

@Composable
private fun BoosterShopCard(
    booster: BoosterType,
    level: Int,
    coins: Int,
    onUpgrade: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isMax = level >= 5
    val price = booster.upgradePrice(level)
    val canAfford = !isMax && coins >= price
    val durationSec = booster.durationAtLevel(level)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(CardSurface)
            .border(1.dp, BorderGlow, RoundedCornerShape(20.dp))
            .padding(14.dp)
            .testTag("booster_card_${booster.id}")
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            BoosterBadgeIcon(type = booster)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(booster.title, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                    Surface(
                        color = booster.accent.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (isMax) "MAX" else "Lv.$level",
                            style = MaterialTheme.typography.labelSmall,
                            color = booster.accent,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(booster.description, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                Text(
                    text = "Müddət: ${String.format("%.1f", durationSec)} san",
                    style = MaterialTheme.typography.labelSmall,
                    color = MetroCyan
                )
            }
            Spacer(Modifier.width(8.dp))
            if (isMax) {
                Surface(
                    color = SuccessGreen.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "MAX",
                        style = MaterialTheme.typography.labelLarge,
                        color = SuccessGreen,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            } else {
                Button(
                    onClick = onUpgrade,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (canAfford) StreetAmber else CardSurfaceElevated
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Upgrade,
                        contentDescription = null,
                        tint = if (canAfford) Color.White else TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(3.dp))
                    Text(
                        text = price.toString(),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (canAfford) Color.White else TextSecondary
                    )
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        // 5-segment upgrade bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            for (seg in 1..5) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(7.dp)
                        .clip(RoundedCornerShape(50))
                        .background(if (seg <= level) booster.accent else MidnightBg)
                )
            }
        }
    }
}
