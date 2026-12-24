package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundFeedback
import com.example.data.BoosterType
import com.example.data.DailyMissionEntity
import com.example.data.GameCatalog
import com.example.data.GameDatabase
import com.example.data.GameMode
import com.example.data.GameRepository
import com.example.data.PlayerProfileEntity
import com.example.data.RunSummary
import com.example.data.RunnerCharacter
import com.example.game.CreativeConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab {
    HOME,
    SHOP,
    MISSIONS,
    CREATIVE
}

data class GameUiState(
    val profile: PlayerProfileEntity = PlayerProfileEntity(),
    val ownedCharacterIds: Set<String> = setOf("kamil"),
    val boosterLevels: Map<String, Int> = BoosterType.entries.associate { it.id to 1 },
    val dailyMissions: List<DailyMissionEntity> = emptyList(),
    val currentTab: AppTab = AppTab.HOME,
    val isPlaying: Boolean = false,
    val lastRunNewBest: Boolean = false,
    val toastMessage: String? = null
) {
    val selectedMode: GameMode get() = GameMode.fromId(profile.selectedModeId)
    val selectedCharacter: RunnerCharacter get() = GameCatalog.characterById(profile.selectedCharacterId)
    val unclaimedMissionsCount: Int get() = dailyMissions.count { it.isCompleted && !it.isClaimed }
    val creativeConfig: CreativeConfig
        get() = CreativeConfig(
            godMode = profile.creativeGodMode,
            infiniteCoins = profile.creativeInfiniteCoins,
            magnetAlways = profile.creativeMagnetAlways,
            jetpackAlways = profile.creativeJetpackAlways,
            speedMultiplier = profile.creativeSpeedMultiplier,
            spawnObstacles = profile.creativeSpawnObstacles
        )
}

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = GameDatabase.getInstance(application).gameDao()
    private val repository = GameRepository(dao)
    val soundFeedback = SoundFeedback(application)

    private val _currentTab = MutableStateFlow(AppTab.HOME)
    private val _isPlaying = MutableStateFlow(false)
    private val _lastRunNewBest = MutableStateFlow(false)
    private val _toastMessage = MutableStateFlow<String?>(null)

    private val dbFlow = combine(
        repository.profile,
        repository.ownedCharacterIds,
        repository.boosterLevels,
        repository.dailyMissions
    ) { profile, owned, boosters, missions ->
        soundFeedback.soundEnabled = profile.soundEnabled
        soundFeedback.hapticsEnabled = profile.hapticsEnabled
        DbSnapshot(profile, owned, boosters, missions)
    }

    val uiState: StateFlow<GameUiState> = combine(
        dbFlow,
        _currentTab,
        _isPlaying,
        _lastRunNewBest,
        _toastMessage
    ) { db, tab, playing, newBest, toast ->
        GameUiState(
            profile = db.profile,
            ownedCharacterIds = db.owned,
            boosterLevels = db.boosters,
            dailyMissions = db.missions,
            currentTab = tab,
            isPlaying = playing,
            lastRunNewBest = newBest,
            toastMessage = toast
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = GameUiState()
    )

    private val _runSessionKey = MutableStateFlow(0)
    val runSessionKey: StateFlow<Int> = _runSessionKey.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
        }
    }

    fun selectTab(tab: AppTab) {
        _currentTab.value = tab
    }

    fun selectMode(mode: GameMode) {
        viewModelScope.launch {
            repository.selectMode(mode)
        }
    }

    fun startRun(overrideMode: GameMode? = null) {
        viewModelScope.launch {
            if (overrideMode != null) {
                repository.selectMode(overrideMode)
            }
            _lastRunNewBest.value = false
            _runSessionKey.value++
            _isPlaying.value = true
        }
    }

    fun exitRun(goToTab: AppTab? = null) {
        _isPlaying.value = false
        if (goToTab != null) {
            _currentTab.value = goToTab
        }
    }

    fun selectOrBuyCharacter(character: RunnerCharacter) {
        val state = uiState.value
        val isOwned = state.ownedCharacterIds.contains(character.id) || state.selectedMode.isCreative
        viewModelScope.launch {
            if (isOwned) {
                repository.selectCharacter(character.id)
                soundFeedback.playLaneSwitch()
                showToast("${character.name} seçildi!")
            } else {
                val ok = repository.buyCharacter(character)
                if (ok) {
                    soundFeedback.playPurchase()
                    showToast("${character.name} alındı və seçildi!")
                } else {
                    showToast("Yetərli qızıl sikkə yoxdur")
                }
            }
        }
    }

    fun upgradeBooster(booster: BoosterType) {
        val currentLevel = uiState.value.boosterLevels[booster.id] ?: 1
        viewModelScope.launch {
            val ok = repository.upgradeBooster(booster, currentLevel)
            if (ok) {
                soundFeedback.playPurchase()
                showToast("${booster.title} Lv.${currentLevel + 1} oldu!")
            } else if (currentLevel >= 5) {
                showToast("Artıq maksimum səviyyədədir")
            } else {
                showToast("Yetərli qızıl sikkə yoxdur")
            }
        }
    }

    fun buyHoverboardPack(count: Int, cost: Int) {
        viewModelScope.launch {
            val ok = repository.buyHoverboards(count, cost)
            if (ok) {
                soundFeedback.playPurchase()
                showToast("+$count Skeytbord əlavə edildi!")
            } else {
                showToast("Yetərli qızıl sikkə yoxdur")
            }
        }
    }

    fun claimMission(mission: DailyMissionEntity) {
        viewModelScope.launch {
            val ok = repository.claimMission(mission)
            if (ok) {
                soundFeedback.playPurchase()
                showToast("+${mission.rewardCoins} qızıl sikkə qazandın!")
            }
        }
    }

    fun refreshMissions() {
        viewModelScope.launch {
            repository.ensureDailyMissions(forceRefresh = true)
            showToast("Gündəlik tapşırıqlar yeniləndi!")
        }
    }

    fun grantCreativeCoins() {
        viewModelScope.launch {
            repository.grantCreativeCoins(50000)
            soundFeedback.playPurchase()
            showToast("+50,000 qızıl sikkə əlavə olundu!")
        }
    }

    fun unlockAllCharacters() {
        viewModelScope.launch {
            repository.unlockAllCharactersForCreative()
            soundFeedback.playPowerUp()
            showToast("Bütün personajlar açıldı!")
        }
    }

    fun maxAllBoosters() {
        viewModelScope.launch {
            repository.maxAllBoostersForCreative()
            soundFeedback.playPowerUp()
            showToast("Bütün gücləndiricilər MAX (Lv.5) oldu!")
        }
    }

    fun updateCreativeConfig(
        godMode: Boolean? = null,
        infiniteCoins: Boolean? = null,
        magnetAlways: Boolean? = null,
        jetpackAlways: Boolean? = null,
        speedMultiplier: Float? = null,
        spawnObstacles: Boolean? = null
    ) {
        viewModelScope.launch {
            repository.updateCreativeConfig(
                godMode = godMode,
                infiniteCoins = infiniteCoins,
                magnetAlways = magnetAlways,
                jetpackAlways = jetpackAlways,
                speedMultiplier = speedMultiplier,
                spawnObstacles = spawnObstacles
            )
        }
    }

    fun toggleSound(enabled: Boolean) {
        viewModelScope.launch { repository.updateSettings(soundEnabled = enabled) }
    }

    fun toggleHaptics(enabled: Boolean) {
        viewModelScope.launch { repository.updateSettings(hapticsEnabled = enabled) }
    }

    fun onRunFinished(summary: RunSummary) {
        viewModelScope.launch {
            val isNewBest = repository.recordRunFinished(summary)
            _lastRunNewBest.value = isNewBest
        }
    }

    fun showToast(message: String) {
        _toastMessage.value = message
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    override fun onCleared() {
        soundFeedback.release()
        super.onCleared()
    }

    private data class DbSnapshot(
        val profile: PlayerProfileEntity,
        val owned: Set<String>,
        val boosters: Map<String, Int>,
        val missions: List<DailyMissionEntity>
    )
}
