package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.ModeCreativeColor
import com.example.ui.theme.ModeEasyColor
import com.example.ui.theme.ModeHardColor
import com.example.ui.theme.ModeNormalColor

enum class GameMode(
    val id: String,
    val title: String,
    val badge: String,
    val description: String,
    val baseSpeed: Float,
    val maxSpeed: Float,
    val acceleration: Float,
    val scoreMultiplier: Float,
    val coinMultiplier: Int,
    val spawnIntervalBase: Float,
    val startingHearts: Int,
    val accent: Color,
    val isCreative: Boolean = false
) {
    EASY(
        id = "easy",
        title = "Asan",
        badge = "1x XAL",
        description = "Rahat temp, 2 can və daha az maneə — başlanğıc üçün idealdır.",
        baseSpeed = 0.56f,
        maxSpeed = 0.92f,
        acceleration = 0.004f,
        scoreMultiplier = 1f,
        coinMultiplier = 1,
        spawnIntervalBase = 1.15f,
        startingHearts = 2,
        accent = ModeEasyColor
    ),
    NORMAL(
        id = "normal",
        title = "Normal",
        badge = "2x XAL",
        description = "Klassik sonsuz metro qaçışı: balanslı sürət və həyəcan.",
        baseSpeed = 0.72f,
        maxSpeed = 1.28f,
        acceleration = 0.007f,
        scoreMultiplier = 2f,
        coinMultiplier = 1,
        spawnIntervalBase = 0.90f,
        startingHearts = 1,
        accent = ModeNormalColor
    ),
    HARD(
        id = "hard",
        title = "Çətin",
        badge = "4x XAL",
        description = "Yüksək sürət, sıx qatarlar və ikiqat qızıl sikkə mükafatı!",
        baseSpeed = 0.92f,
        maxSpeed = 1.62f,
        acceleration = 0.011f,
        scoreMultiplier = 4f,
        coinMultiplier = 2,
        spawnIntervalBase = 0.68f,
        startingHearts = 1,
        accent = ModeHardColor
    ),
    CREATIVE(
        id = "creative",
        title = "Kreativ",
        badge = "SONSUZ ∞",
        description = "Hiylə modu: sonsuz sikkə, ölümsüzlük, bütün personajlar və güclər açıqdır!",
        baseSpeed = 0.78f,
        maxSpeed = 1.6f,
        acceleration = 0.0f,
        scoreMultiplier = 5f,
        coinMultiplier = 5,
        spawnIntervalBase = 0.85f,
        startingHearts = 999,
        accent = ModeCreativeColor,
        isCreative = true
    );

    companion object {
        fun fromId(id: String): GameMode = entries.firstOrNull { it.id == id } ?: NORMAL
    }
}

enum class BoosterType(
    val id: String,
    val title: String,
    val description: String,
    val baseDurationSec: Float,
    val durationPerLevelSec: Float,
    val basePrice: Int,
    val accent: Color
) {
    MAGNET(
        id = "magnet",
        title = "Maqnit",
        description = "Bütün zolaqlardakı qızıl sikkələri özünə çəkir.",
        baseDurationSec = 7f,
        durationPerLevelSec = 2.5f,
        basePrice = 300,
        accent = Color(0xFFFF5252)
    ),
    JETPACK(
        id = "jetpack",
        title = "Reaktiv",
        description = "Maneələrin üstündən uç və sikkə yağışını topla!",
        baseDurationSec = 6f,
        durationPerLevelSec = 2f,
        basePrice = 500,
        accent = Color(0xFFFF9800)
    ),
    MULTIPLIER(
        id = "multiplier",
        title = "2x Sikkə",
        description = "Topladığın hər qızıl sikkə ikiqat sayılır.",
        baseDurationSec = 8f,
        durationPerLevelSec = 2.5f,
        basePrice = 400,
        accent = Color(0xFFFFD54F)
    ),
    SUPER_SHOES(
        id = "super_shoes",
        title = "Super Ayaqqabı",
        description = "Qatarların belə üstündən rahat tullan!",
        baseDurationSec = 8f,
        durationPerLevelSec = 2.5f,
        basePrice = 350,
        accent = Color(0xFF00E5FF)
    ),
    SHIELD(
        id = "shield",
        title = "Qalxan",
        description = "Bir toqquşmadan xilas edir və yolu təmizləyir.",
        baseDurationSec = 10f,
        durationPerLevelSec = 3f,
        basePrice = 450,
        accent = Color(0xFF7C4DFF)
    );

    fun durationAtLevel(level: Int): Float =
        baseDurationSec + (level.coerceIn(1, 5) - 1) * durationPerLevelSec

    fun upgradePrice(currentLevel: Int): Int =
        if (currentLevel >= 5) 0 else (basePrice * currentLevel * 1.35f).toInt()
}

data class RunnerCharacter(
    val id: String,
    val name: String,
    val roleTitle: String,
    val perkText: String,
    val price: Int,
    val bodyColor: Color,
    val jacketColor: Color,
    val accentColor: Color,
    val pantsColor: Color,
    val hairColor: Color,
    val shoeColor: Color,
    val skinColor: Color,
    val isDefault: Boolean = false,
    val coinBonusPct: Int = 0,
    val jumpBonusPct: Int = 0,
    val scoreBonusPct: Int = 0,
    val startsWithShield: Boolean = false,
    val startsWithMagnet: Boolean = false
)

object GameCatalog {
    const val HOVERBOARD_PRICE = 150
    const val HOVERBOARD_PACK_PRICE = 600
    const val HOVERBOARD_PACK_COUNT = 5

    val characters: List<RunnerCharacter> = listOf(
        RunnerCharacter(
            id = "kamil",
            name = "Kamil",
            roleTitle = "Şəhər Qaçışı",
            perkText = "Klassik balanslı sürət",
            price = 0,
            bodyColor = Color(0xFF0EA5E9),
            jacketColor = Color(0xFF0284C7),
            accentColor = Color(0xFFFF7A1A),
            pantsColor = Color(0xFF1E293B),
            hairColor = Color(0xFF271810),
            shoeColor = Color(0xFFFF7A1A),
            skinColor = Color(0xFFF1C29B),
            isDefault = true
        ),
        RunnerCharacter(
            id = "aylin",
            name = "Aylin",
            roleTitle = "Neon Ulduz",
            perkText = "+15% qızıl sikkə bonusu",
            price = 600,
            bodyColor = Color(0xFFEC4899),
            jacketColor = Color(0xFFDB2777),
            accentColor = Color(0xFF00E5FF),
            pantsColor = Color(0xFF312E81),
            hairColor = Color(0xFF3B1D2E),
            shoeColor = Color(0xFF00E5FF),
            skinColor = Color(0xFFF4C9AA),
            coinBonusPct = 15
        ),
        RunnerCharacter(
            id = "resad",
            name = "Rəşad",
            roleTitle = "Qızıl Sürət",
            perkText = "Qaçışa 10s Maqnitlə başlayır",
            price = 1200,
            bodyColor = Color(0xFFF59E0B),
            jacketColor = Color(0xFFD97706),
            accentColor = Color(0xFFFFF176),
            pantsColor = Color(0xFF0F172A),
            hairColor = Color(0xFF1C1917),
            shoeColor = Color(0xFFFFD54F),
            skinColor = Color(0xFFE6B18A),
            startsWithMagnet = true
        ),
        RunnerCharacter(
            id = "nigar",
            name = "Nigar",
            roleTitle = "Külək Ninja",
            perkText = "+18% daha hündür tullanma",
            price = 2200,
            bodyColor = Color(0xFF10B981),
            jacketColor = Color(0xFF059669),
            accentColor = Color(0xFFA7F3D0),
            pantsColor = Color(0xFF0F172A),
            hairColor = Color(0xFF111827),
            shoeColor = Color(0xFF34D399),
            skinColor = Color(0xFFF2C6A0),
            jumpBonusPct = 18
        ),
        RunnerCharacter(
            id = "tural",
            name = "Tural",
            roleTitle = "Metro Əfsanəsi",
            perkText = "Qaçışa pulsuz Qalxanla başlayır",
            price = 3800,
            bodyColor = Color(0xFFEF4444),
            jacketColor = Color(0xFFDC2626),
            accentColor = Color(0xFFFFFFFF),
            pantsColor = Color(0xFF1F2937),
            hairColor = Color(0xFF292524),
            shoeColor = Color(0xFFF8FAFC),
            skinColor = Color(0xFFE8B58D),
            startsWithShield = true
        ),
        RunnerCharacter(
            id = "zehra",
            name = "Zəhra",
            roleTitle = "Kiber Pilot",
            perkText = "+35% xal və neon iz effekti",
            price = 6000,
            bodyColor = Color(0xFF8B5CF6),
            jacketColor = Color(0xFF7C3AED),
            accentColor = Color(0xFF00E5FF),
            pantsColor = Color(0xFF1E1B4B),
            hairColor = Color(0xFFE879F9),
            shoeColor = Color(0xFFE040FB),
            skinColor = Color(0xFFF5CCA8),
            scoreBonusPct = 35
        )
    )

    fun characterById(id: String): RunnerCharacter =
        characters.firstOrNull { it.id == id } ?: characters.first()
}

enum class MissionType {
    COLLECT_COINS,
    RUN_DISTANCE,
    JUMP_COUNT,
    ROLL_COUNT,
    DODGE_TRAINS,
    USE_POWERUPS,
    REACH_SCORE,
    PLAY_RUNS
}

data class MissionSpec(
    val type: MissionType,
    val title: String,
    val description: String,
    val target: Int,
    val rewardCoins: Int
)

object MissionCatalog {
    val pool: List<MissionSpec> = listOf(
        MissionSpec(MissionType.COLLECT_COINS, "Qızıl Ovçusu", "Ümumilikdə 120 qızıl sikkə topla", 120, 220),
        MissionSpec(MissionType.RUN_DISTANCE, "Uzaq Yol", "Cəmi 600 metr məsafə qət et", 600, 250),
        MissionSpec(MissionType.JUMP_COUNT, "Hava Akrobatı", "Maneələrdən 20 dəfə tullan", 20, 180),
        MissionSpec(MissionType.ROLL_COUNT, "Sürətli Sürüş", "15 dəfə yerə sürüşüb keç", 15, 180),
        MissionSpec(MissionType.DODGE_TRAINS, "Qatar Ustası", "12 qatardan uğurla yayın", 12, 260),
        MissionSpec(MissionType.USE_POWERUPS, "Güc Toplayan", "5 gücləndirici əşya götür", 5, 240),
        MissionSpec(MissionType.REACH_SCORE, "Rekord Hədəfi", "Tək qaçışda 1500 xal yığ", 1500, 350),
        MissionSpec(MissionType.PLAY_RUNS, "Məşq Vaxtı", "3 qaçış tamamla", 3, 200)
    )
}
