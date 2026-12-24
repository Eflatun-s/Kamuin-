package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "player_profile")
data class PlayerProfileEntity(
    @PrimaryKey val id: Int = 1,
    val coins: Int = 500,
    val hoverboards: Int = 3,
    val selectedCharacterId: String = "kamil",
    val selectedModeId: String = "normal",
    val bestScoreEasy: Int = 0,
    val bestScoreNormal: Int = 0,
    val bestScoreHard: Int = 0,
    val bestScoreCreative: Int = 0,
    val totalDistance: Int = 0,
    val totalCoinsCollected: Int = 0,
    val totalRuns: Int = 0,
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    // Creative mode cheat/sandbox toggles
    val creativeGodMode: Boolean = true,
    val creativeInfiniteCoins: Boolean = true,
    val creativeMagnetAlways: Boolean = true,
    val creativeJetpackAlways: Boolean = false,
    val creativeSpeedMultiplier: Float = 1.0f,
    val creativeSpawnObstacles: Boolean = true
) {
    fun bestScoreFor(mode: GameMode): Int = when (mode) {
        GameMode.EASY -> bestScoreEasy
        GameMode.NORMAL -> bestScoreNormal
        GameMode.HARD -> bestScoreHard
        GameMode.CREATIVE -> bestScoreCreative
    }
}

@Entity(tableName = "owned_characters")
data class OwnedCharacterEntity(
    @PrimaryKey val characterId: String,
    val unlockedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "booster_upgrades")
data class BoosterUpgradeEntity(
    @PrimaryKey val boosterId: String,
    val level: Int = 1
)

@Entity(tableName = "daily_missions")
data class DailyMissionEntity(
    @PrimaryKey val id: String,
    val dayKey: String,
    val type: String,
    val title: String,
    val description: String,
    val target: Int,
    val progress: Int,
    val rewardCoins: Int,
    val isClaimed: Boolean
) {
    val isCompleted: Boolean get() = progress >= target
}
