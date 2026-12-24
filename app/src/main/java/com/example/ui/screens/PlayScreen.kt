package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Skateboarding
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.audio.SoundFeedback
import com.example.data.BoosterType
import com.example.data.RunSummary
import com.example.game.ActiveRunSnapshot
import com.example.game.GameEngine
import com.example.game.GameEvent
import com.example.game.RunPhase
import com.example.game.renderGameWorld
import com.example.ui.AppTab
import com.example.ui.GameUiState
import com.example.ui.components.boosterIcon
import com.example.ui.theme.BorderGlow
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CoinGold
import com.example.ui.theme.DangerRed
import com.example.ui.theme.MetroCyan
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.ModeCreativeAlt
import com.example.ui.theme.ModeCreativeColor
import com.example.ui.theme.StreetAmber
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.abs

@Composable
fun PlayScreen(
    state: GameUiState,
    sessionKey: Int,
    soundFeedback: SoundFeedback,
    onRunFinished: (RunSummary) -> Unit,
    onRestart: () -> Unit,
    onExit: (AppTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val engine = remember(sessionKey) {
        GameEngine(
            mode = state.selectedMode,
            character = state.selectedCharacter,
            boosterLevels = state.boosterLevels,
            initialHoverboards = state.profile.hoverboards,
            creativeConfig = state.creativeConfig,
            onEvent = { event ->
                when (event) {
                    GameEvent.COIN -> soundFeedback.playCoin()
                    GameEvent.JUMP -> soundFeedback.playJump()
                    GameEvent.ROLL -> soundFeedback.playRoll()
                    GameEvent.LANE_SWITCH -> soundFeedback.playLaneSwitch()
                    GameEvent.POWER_UP -> soundFeedback.playPowerUp()
                    GameEvent.SHIELD_SAVE -> soundFeedback.playShieldBreak()
                    GameEvent.CRASH -> soundFeedback.playCrash()
                }
            }
        )
    }

    var snapshot by remember(sessionKey) { mutableStateOf(engine.snapshot()) }
    var reportedFinish by remember(sessionKey) { mutableStateOf(false) }

    // Keep creative config synced live
    LaunchedEffect(state.creativeConfig) {
        engine.updateCreativeConfig(state.creativeConfig)
    }

    // 60fps simulation loop
    LaunchedEffect(engine) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                val dt = if (lastNanos == 0L) 0.016f else (frameNanos - lastNanos) / 1_000_000_000f
                lastNanos = frameNanos
                engine.step(dt)
                snapshot = engine.snapshot()

                if (engine.phase == RunPhase.CRASHED && !reportedFinish) {
                    reportedFinish = true
                    onRunFinished(
                        RunSummary(
                            mode = engine.mode,
                            score = engine.scoreFloat.toInt(),
                            coinsEarned = engine.coins,
                            distanceMeters = engine.distanceFloat.toInt(),
                            jumps = engine.jumps,
                            rolls = engine.rolls,
                            trainsDodged = engine.trainsDodged,
                            powerUpsCollected = engine.powerUpsCollected,
                            hoverboardsUsed = engine.hoverboardsUsed
                        )
                    )
                }
            }
        }
    }

    BackHandler {
        when (engine.phase) {
            RunPhase.PLAYING -> engine.pause()
            RunPhase.PAUSED -> engine.resume()
            RunPhase.CRASHED -> onExit(AppTab.HOME)
        }
    }

    // Gesture accumulators
    var totalDragX by remember { mutableFloatStateOf(0f) }
    var totalDragY by remember { mutableFloatStateOf(0f) }
    var dragTriggered by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MidnightBg)
            .pointerInput(engine) {
                detectTapGestures(
                    onDoubleTap = { engine.activateHoverboard() }
                )
            }
            .pointerInput(engine) {
                detectDragGestures(
                    onDragStart = {
                        totalDragX = 0f
                        totalDragY = 0f
                        dragTriggered = false
                    },
                    onDragEnd = {
                        dragTriggered = false
                    },
                    onDragCancel = {
                        dragTriggered = false
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        if (dragTriggered) return@detectDragGestures
                        totalDragX += dragAmount.x
                        totalDragY += dragAmount.y
                        val threshold = 42f
                        if (abs(totalDragX) > threshold || abs(totalDragY) > threshold) {
                            if (abs(totalDragX) > abs(totalDragY)) {
                                if (totalDragX > 0) engine.swipeRight() else engine.swipeLeft()
                            } else {
                                if (totalDragY < 0) engine.jump() else engine.roll()
                            }
                            dragTriggered = true
                        }
                    }
                )
            }
    ) {
        // Real-time 3D perspective Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Read frameTick so Canvas redraws smoothly every frame
            val unusedTick = snapshot.frameTick
            if (unusedTick >= 0L) {
                renderGameWorld(engine)
            }
        }

        // Top HUD Strip
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 14.dp, vertical = 10.dp)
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
                    IconButton(
                        onClick = {
                            if (engine.phase == RunPhase.PLAYING) engine.pause() else engine.resume()
                        },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MidnightBg.copy(alpha = 0.65f))
                            .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape)
                            .testTag("pause_game_button")
                    ) {
                        Icon(
                            imageVector = if (snapshot.phase == RunPhase.PAUSED) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                            contentDescription = "Dayandır",
                            tint = Color.White
                        )
                    }

                    // Hearts or Creative badge
                    if (snapshot.isCreative) {
                        Surface(
                            color = ModeCreativeColor.copy(alpha = 0.85f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AllInclusive,
                                    contentDescription = "Kreativ mod",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (state.creativeConfig.godMode) "ÖLÜMSÜZ" else "KREATİV",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White
                                )
                            }
                        }
                    } else if (snapshot.maxHearts > 1) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            repeat(snapshot.maxHearts) { idx ->
                                Icon(
                                    imageVector = Icons.Rounded.Favorite,
                                    contentDescription = "Can",
                                    tint = if (idx < snapshot.hearts) DangerRed else Color.White.copy(alpha = 0.25f),
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }

                // Score & Coins HUD
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = snapshot.score.toString().padStart(6, '0'),
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Black
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "${snapshot.distanceMeters} m",
                            style = MaterialTheme.typography.labelSmall,
                            color = MetroCyan
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MonetizationOn,
                                contentDescription = "Sikkə",
                                tint = CoinGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = snapshot.coins.toString(),
                                style = MaterialTheme.typography.labelLarge,
                                color = CoinGold,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }
            }

            // Active Booster Timer Pills
            Spacer(Modifier.height(8.dp))
            ActiveBoostersBar(snapshot = snapshot)
        }

        // Bottom Controls Overlay (Touch Buttons + Hoverboard + Creative Cheat Triggers)
        if (snapshot.phase == RunPhase.PLAYING) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Quick Creative Power-Up Cheat Bar
                if (snapshot.isCreative) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(MidnightBg.copy(alpha = 0.72f))
                            .border(1.dp, ModeCreativeColor.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BoosterType.entries.forEach { booster ->
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(booster.accent.copy(alpha = 0.25f))
                                    .border(1.dp, booster.accent, CircleShape)
                                    .clickable { engine.triggerCreativePowerUp(booster) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = boosterIcon(booster),
                                    contentDescription = booster.title,
                                    tint = booster.accent,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }

                // Compact On-Screen D-Pad Helpers + Hoverboard CTA (great for emulator & one-handed play!)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MiniControlBtn(Icons.Rounded.KeyboardArrowLeft, "Sola") { engine.swipeLeft() }
                        MiniControlBtn(Icons.Rounded.KeyboardArrowUp, "Tullan") { engine.jump() }
                        MiniControlBtn(Icons.Rounded.KeyboardArrowDown, "Sürüş") { engine.roll() }
                        MiniControlBtn(Icons.Rounded.KeyboardArrowRight, "Sağa") { engine.swipeRight() }
                    }

                    // Hoverboard button
                    val canUseBoard = snapshot.isCreative || snapshot.hoverboardsRemaining > 0
                    Box(
                        modifier = Modifier
                            .height(52.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                if (snapshot.hoverboardActive) ModeCreativeColor
                                else if (canUseBoard) MetroCyan.copy(alpha = 0.85f)
                                else MidnightBg.copy(alpha = 0.6f)
                            )
                            .border(1.5.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(50))
                            .clickable(enabled = canUseBoard) { engine.activateHoverboard() }
                            .padding(horizontal = 14.dp)
                            .testTag("hoverboard_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Skateboarding,
                                contentDescription = "Skeytbord aktiv et",
                                tint = MidnightBg,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = if (snapshot.isCreative) "∞" else snapshot.hoverboardsRemaining.toString(),
                                style = MaterialTheme.typography.labelLarge,
                                color = MidnightBg,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }
            }
        }

        // PAUSED Overlay
        if (snapshot.phase == RunPhase.PAUSED) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MidnightBg.copy(alpha = 0.72f)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth(0.84f)
                        .clip(RoundedCornerShape(28.dp))
                        .background(CardSurface)
                        .border(1.5.dp, BorderGlow, RoundedCornerShape(28.dp))
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "DAYANDIRILDI",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = "Xal: ${snapshot.score} • Sikkə: ${snapshot.coins}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = CoinGold
                    )
                    Spacer(Modifier.height(4.dp))
                    Button(
                        onClick = { engine.resume() },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = StreetAmber),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        Icon(Icons.Rounded.PlayArrow, null)
                        Spacer(Modifier.width(6.dp))
                        Text("DAVAM ET", fontWeight = FontWeight.Black)
                    }
                    OutlinedButton(
                        onClick = onRestart,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Icon(Icons.Rounded.Refresh, null, tint = MetroCyan)
                        Spacer(Modifier.width(6.dp))
                        Text("YENİDƏN BAŞLA", color = TextPrimary)
                    }
                    OutlinedButton(
                        onClick = { onExit(AppTab.HOME) },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Icon(Icons.Rounded.Home, null, tint = TextSecondary)
                        Spacer(Modifier.width(6.dp))
                        Text("ANA SƏHİFƏ", color = TextSecondary)
                    }
                }
            }
        }

        // GAME OVER Overlay
        if (snapshot.phase == RunPhase.CRASHED) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MidnightBg.copy(alpha = 0.80f)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth(0.88f)
                        .clip(RoundedCornerShape(28.dp))
                        .background(
                            Brush.verticalGradient(listOf(CardSurface, MidnightBg))
                        )
                        .border(1.5.dp, StreetAmber.copy(alpha = 0.65f), RoundedCornerShape(28.dp))
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (state.lastRunNewBest) {
                        Surface(
                            color = CoinGold,
                            shape = RoundedCornerShape(50)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.EmojiEvents,
                                    contentDescription = "Yeni rekord",
                                    tint = MidnightBg,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "YENİ REKORD!",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MidnightBg,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                    }

                    Text(
                        text = "QAÇIŞ BİTDİ",
                        style = MaterialTheme.typography.displayMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Black
                    )

                    Text(
                        text = snapshot.score.toString(),
                        style = MaterialTheme.typography.displayLarge,
                        color = MetroCyan,
                        fontWeight = FontWeight.Black
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        RunResultMetric("Sikkə", "+${snapshot.coins}", CoinGold)
                        RunResultMetric("Məsafə", "${snapshot.distanceMeters} m", MetroCyan)
                        RunResultMetric("Qatar", snapshot.trainsDodged.toString(), StreetAmber)
                    }

                    Spacer(Modifier.height(6.dp))

                    Button(
                        onClick = onRestart,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (snapshot.isCreative) ModeCreativeAlt else StreetAmber
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("play_again_button")
                    ) {
                        Icon(Icons.Rounded.Refresh, null)
                        Spacer(Modifier.width(8.dp))
                        Text("YENİDƏN QAÇ", fontWeight = FontWeight.Black)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onExit(AppTab.SHOP) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Storefront, null, tint = CoinGold, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Mağaza", color = TextPrimary)
                        }
                        OutlinedButton(
                            onClick = { onExit(AppTab.HOME) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Home, null, tint = TextSecondary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Əsas", color = TextSecondary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ActiveBoostersBar(snapshot: ActiveRunSnapshot) {
    val active = buildList {
        if (snapshot.magnetRatio > 0f) add(BoosterType.MAGNET to snapshot.magnetRatio)
        if (snapshot.jetpackRatio > 0f) add(BoosterType.JETPACK to snapshot.jetpackRatio)
        if (snapshot.multiplierRatio > 0f) add(BoosterType.MULTIPLIER to snapshot.multiplierRatio)
        if (snapshot.superShoesRatio > 0f) add(BoosterType.SUPER_SHOES to snapshot.superShoesRatio)
        if (snapshot.shieldRatio > 0f) add(BoosterType.SHIELD to snapshot.shieldRatio)
    }
    if (active.isEmpty()) return
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        active.forEach { (type, ratio) ->
            Column(
                modifier = Modifier
                    .width(56.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MidnightBg.copy(alpha = 0.72f))
                    .border(1.dp, type.accent.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = boosterIcon(type),
                    contentDescription = type.title,
                    tint = type.accent,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(Modifier.height(3.dp))
                LinearProgressIndicator(
                    progress = { ratio },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(50)),
                    color = type.accent,
                    trackColor = Color.White.copy(alpha = 0.16f)
                )
            }
        }
    }
}

@Composable
private fun MiniControlBtn(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(MidnightBg.copy(alpha = 0.56f))
            .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = Color.White.copy(alpha = 0.9f),
            modifier = Modifier.size(26.dp)
        )
    }
}

@Composable
private fun RunResultMetric(label: String, value: String, accent: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            color = accent,
            fontWeight = FontWeight.Black
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )
    }
}
