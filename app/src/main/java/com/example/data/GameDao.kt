package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {
    @Query("SELECT * FROM player_profile WHERE id = 1")
    fun observeProfile(): Flow<PlayerProfileEntity?>

    @Query("SELECT * FROM player_profile WHERE id = 1")
    suspend fun getProfileOnce(): PlayerProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: PlayerProfileEntity)

    @Query("SELECT * FROM owned_characters")
    fun observeOwnedCharacters(): Flow<List<OwnedCharacterEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertOwnedCharacter(character: OwnedCharacterEntity)

    @Query("SELECT * FROM booster_upgrades")
    fun observeBoosterUpgrades(): Flow<List<BoosterUpgradeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBoosterUpgrade(upgrade: BoosterUpgradeEntity)

    @Query("SELECT * FROM daily_missions WHERE dayKey = :dayKey ORDER BY id ASC")
    fun observeMissionsForDay(dayKey: String): Flow<List<DailyMissionEntity>>

    @Query("SELECT * FROM daily_missions WHERE dayKey = :dayKey ORDER BY id ASC")
    suspend fun getMissionsForDayOnce(dayKey: String): List<DailyMissionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMissions(missions: List<DailyMissionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMission(mission: DailyMissionEntity)

    @Query("DELETE FROM daily_missions WHERE dayKey != :currentDayKey")
    suspend fun deleteOldMissions(currentDayKey: String)
}
