package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class RunSummary(
    val mode: GameMode,
    val score: Int,
    val coinsEarned: Int,
    val distanceMeters: Int,
    val jumps: Int,
    val rolls: Int,
    val trainsDodged: Int,
    val powerUpsCollected: Int,
    val hoverboardsUsed: Int
)

class GameRepository(private val dao: GameDao) {

    fun currentDayKey(): String {
        val formatter = SimpleDateFormat("yyyyMMdd", Locale.US)
        return formatter.format(Date())
    }

    val profile: Flow<PlayerProfileEntity> = dao.observeProfile().map { it ?: PlayerProfileEntity() }
    val ownedCharacterIds: Flow<Set<String>> = dao.observeOwnedCharacters().map { list ->
        list.map { it.characterId }.toSet() + "kamil"
    }
    val boosterLevels: Flow<Map<String, Int>> = dao.observeBoosterUpgrades().map { list ->
        val map = mutableMapOf<String, Int>()
        BoosterType.entries.forEach { map[it.id] = 1 }
        list.forEach { map[it.boosterId] = it.level.coerceIn(1, 5) }
        map
    }
    val dailyMissions: Flow<List<DailyMissionEntity>> = dao.observeMissionsForDay(currentDayKey())

    suspend fun ensureInitialized() {
        val existing = dao.getProfileOnce()
        if (existing == null) {
            dao.upsertProfile(PlayerProfileEntity())
        }
        dao.insertOwnedCharacter(OwnedCharacterEntity(characterId = "kamil"))
        BoosterType.entries.forEach { booster ->
            // Seed only if absent by reading? Safe check inside upsert only on fresh DB
            if (existing == null) {
                dao.upsertBoosterUpgrade(BoosterUpgradeEntity(booster.id, 1))
            }
        }
        ensureDailyMissions(forceRefresh = false)
    }

    suspend fun ensureDailyMissions(forceRefresh: Boolean = false) {
        val today = currentDayKey()
        val existing = dao.getMissionsForDayOnce(today)
        if (existing.isEmpty() || forceRefresh) {
            dao.deleteOldMissions(today)
            val seed = if (forceRefresh) {
                (System.currentTimeMillis() / 1000L).toInt()
            } else {
                today.hashCode()
            }
            val pool = MissionCatalog.pool
            val selected = pool.indices.toList()
                .sortedBy { idx -> ((idx * 31 + seed) * 17) and 0x7FFF }
                .take(4)
                .mapIndexed { order, poolIndex ->
                    val spec = pool[poolIndex]
                    DailyMissionEntity(
                        id = "${today}_${order}_${spec.type.name}",
                        dayKey = today,
                        type = spec.type.name,
                        title = spec.title,
                        description = spec.description,
                        target = spec.target,
                        progress = 0,
                        rewardCoins = spec.rewardCoins,
                        isClaimed = false
                    )
                }
            dao.upsertMissions(selected)
        }
    }

    suspend fun selectMode(mode: GameMode) {
        val p = dao.getProfileOnce() ?: PlayerProfileEntity()
        dao.upsertProfile(p.copy(selectedModeId = mode.id))
    }

    suspend fun selectCharacter(characterId: String) {
        val p = dao.getProfileOnce() ?: PlayerProfileEntity()
        dao.upsertProfile(p.copy(selectedCharacterId = characterId))
    }

    suspend fun buyCharacter(character: RunnerCharacter): Boolean {
        val p = dao.getProfileOnce() ?: PlayerProfileEntity()
        if (p.coins < character.price) return false
        dao.upsertProfile(p.copy(coins = p.coins - character.price, selectedCharacterId = character.id))
        dao.insertOwnedCharacter(OwnedCharacterEntity(characterId = character.id))
        return true
    }

    suspend fun upgradeBooster(booster: BoosterType, currentLevel: Int): Boolean {
        if (currentLevel >= 5) return false
        val cost = booster.upgradePrice(currentLevel)
        val p = dao.getProfileOnce() ?: PlayerProfileEntity()
        if (p.coins < cost) return false
        dao.upsertProfile(p.copy(coins = p.coins - cost))
        dao.upsertBoosterUpgrade(BoosterUpgradeEntity(booster.id, currentLevel + 1))
        return true
    }

    suspend fun buyHoverboards(count: Int, cost: Int): Boolean {
        val p = dao.getProfileOnce() ?: PlayerProfileEntity()
        if (p.coins < cost) return false
        dao.upsertProfile(p.copy(coins = p.coins - cost, hoverboards = p.hoverboards + count))
        return true
    }

    suspend fun grantCreativeCoins(amount: Int = 50000) {
        val p = dao.getProfileOnce() ?: PlayerProfileEntity()
        dao.upsertProfile(p.copy(coins = (p.coins + amount).coerceAtMost(9_999_999)))
    }

    suspend fun unlockAllCharactersForCreative() {
        GameCatalog.characters.forEach {
            dao.insertOwnedCharacter(OwnedCharacterEntity(characterId = it.id))
        }
    }

    suspend fun maxAllBoostersForCreative() {
        BoosterType.entries.forEach {
            dao.upsertBoosterUpgrade(BoosterUpgradeEntity(it.id, 5))
        }
        val p = dao.getProfileOnce() ?: PlayerProfileEntity()
        dao.upsertProfile(p.copy(hoverboards = maxOf(p.hoverboards, 99)))
    }

    suspend fun updateSettings(soundEnabled: Boolean? = null, hapticsEnabled: Boolean? = null) {
        val p = dao.getProfileOnce() ?: PlayerProfileEntity()
        dao.upsertProfile(
            p.copy(
                soundEnabled = soundEnabled ?: p.soundEnabled,
                hapticsEnabled = hapticsEnabled ?: p.hapticsEnabled
            )
        )
    }

    suspend fun updateCreativeConfig(
        godMode: Boolean? = null,
        infiniteCoins: Boolean? = null,
        magnetAlways: Boolean? = null,
        jetpackAlways: Boolean? = null,
        speedMultiplier: Float? = null,
        spawnObstacles: Boolean? = null
    ) {
        val p = dao.getProfileOnce() ?: PlayerProfileEntity()
        dao.upsertProfile(
            p.copy(
                creativeGodMode = godMode ?: p.creativeGodMode,
                creativeInfiniteCoins = infiniteCoins ?: p.creativeInfiniteCoins,
                creativeMagnetAlways = magnetAlways ?: p.creativeMagnetAlways,
                creativeJetpackAlways = jetpackAlways ?: p.creativeJetpackAlways,
                creativeSpeedMultiplier = (speedMultiplier ?: p.creativeSpeedMultiplier).coerceIn(0.5f, 2.5f),
                creativeSpawnObstacles = spawnObstacles ?: p.creativeSpawnObstacles
            )
        )
    }

    suspend fun claimMission(mission: DailyMissionEntity): Boolean {
        if (!mission.isCompleted || mission.isClaimed) return false
        val p = dao.getProfileOnce() ?: PlayerProfileEntity()
        dao.upsertProfile(p.copy(coins = p.coins + mission.rewardCoins))
        dao.upsertMission(mission.copy(isClaimed = true))
        return true
    }

    suspend fun recordRunFinished(summary: RunSummary): Boolean {
        val p = dao.getProfileOnce() ?: PlayerProfileEntity()
        val prevBest = p.bestScoreFor(summary.mode)
        val isNewBest = summary.score > prevBest
        val newHoverboards = if (summary.mode.isCreative) {
            p.hoverboards
        } else {
            (p.hoverboards - summary.hoverboardsUsed).coerceAtLeast(0)
        }
        val earned = if (summary.mode.isCreative) summary.coinsEarned.coerceAtMost(5000) else summary.coinsEarned

        dao.upsertProfile(
            p.copy(
                coins = (p.coins + earned).coerceAtMost(9_999_999),
                hoverboards = newHoverboards,
                bestScoreEasy = if (summary.mode == GameMode.EASY) maxOf(p.bestScoreEasy, summary.score) else p.bestScoreEasy,
                bestScoreNormal = if (summary.mode == GameMode.NORMAL) maxOf(p.bestScoreNormal, summary.score) else p.bestScoreNormal,
                bestScoreHard = if (summary.mode == GameMode.HARD) maxOf(p.bestScoreHard, summary.score) else p.bestScoreHard,
                bestScoreCreative = if (summary.mode == GameMode.CREATIVE) maxOf(p.bestScoreCreative, summary.score) else p.bestScoreCreative,
                totalDistance = p.totalDistance + summary.distanceMeters,
                totalCoinsCollected = p.totalCoinsCollected + summary.coinsEarned,
                totalRuns = p.totalRuns + 1
            )
        )

        val today = currentDayKey()
        val missions = dao.getMissionsForDayOnce(today)
        if (missions.isNotEmpty()) {
            val updated = missions.map { m ->
                if (m.isClaimed) return@map m
                val nextProgress = when (runCatching { MissionType.valueOf(m.type) }.getOrNull()) {
                    MissionType.COLLECT_COINS -> m.progress + summary.coinsEarned
                    MissionType.RUN_DISTANCE -> m.progress + summary.distanceMeters
                    MissionType.JUMP_COUNT -> m.progress + summary.jumps
                    MissionType.ROLL_COUNT -> m.progress + summary.rolls
                    MissionType.DODGE_TRAINS -> m.progress + summary.trainsDodged
                    MissionType.USE_POWERUPS -> m.progress + summary.powerUpsCollected
                    MissionType.REACH_SCORE -> maxOf(m.progress, summary.score)
                    MissionType.PLAY_RUNS -> m.progress + 1
                    null -> m.progress
                }.coerceAtMost(m.target)
                m.copy(progress = nextProgress)
            }
            dao.upsertMissions(updated)
        }

        return isNewBest
    }
}
