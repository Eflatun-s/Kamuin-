package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.data.BoosterType
import com.example.data.GameMode
import com.example.data.RunnerCharacter

enum class RunPhase {
    PLAYING,
    PAUSED,
    CRASHED
}

enum class ObstacleKind {
    TRAIN_STATIONARY,
    TRAIN_MOVING,
    BARRIER_LOW,
    BARRIER_HIGH
}

data class WorldObstacle(
    val id: Long,
    val lane: Int,
    var z: Float,
    val lengthZ: Float,
    val kind: ObstacleKind,
    val colorVariant: Int,
    var dodged: Boolean = false
)

data class WorldCoin(
    val id: Long,
    val lane: Int,
    var z: Float,
    val heightLevel: Float = 0f,
    var collected: Boolean = false,
    var magnetLerp: Float = 0f,
    var visualLane: Float = lane.toFloat()
)

data class WorldPowerUp(
    val id: Long,
    val lane: Int,
    var z: Float,
    val type: BoosterType,
    var collected: Boolean = false
)

data class Particle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    val color: Color,
    var life: Float,
    val maxLife: Float,
    val size: Float
)

data class FloatingPopup(
    val id: Long,
    val text: String,
    val normX: Float,
    var normY: Float,
    val color: Color,
    var life: Float,
    val maxLife: Float
)

data class CreativeConfig(
    val godMode: Boolean = true,
    val infiniteCoins: Boolean = true,
    val magnetAlways: Boolean = true,
    val jetpackAlways: Boolean = false,
    val speedMultiplier: Float = 1.0f,
    val spawnObstacles: Boolean = true
)

enum class GameEvent {
    COIN,
    JUMP,
    ROLL,
    LANE_SWITCH,
    POWER_UP,
    SHIELD_SAVE,
    CRASH
}

data class ActiveRunSnapshot(
    val frameTick: Long = 0L,
    val phase: RunPhase = RunPhase.PLAYING,
    val mode: GameMode = GameMode.NORMAL,
    val characterId: String = "kamil",
    val score: Int = 0,
    val coins: Int = 0,
    val distanceMeters: Int = 0,
    val hearts: Int = 1,
    val maxHearts: Int = 1,
    val hoverboardsRemaining: Int = 0,
    val hoverboardActive: Boolean = false,
    val magnetRatio: Float = 0f,
    val jetpackRatio: Float = 0f,
    val multiplierRatio: Float = 0f,
    val superShoesRatio: Float = 0f,
    val shieldRatio: Float = 0f,
    val isCreative: Boolean = false,
    val speedKmh: Int = 42,
    val jumps: Int = 0,
    val rolls: Int = 0,
    val trainsDodged: Int = 0,
    val powerUpsCollected: Int = 0,
    val hoverboardsUsed: Int = 0
)
