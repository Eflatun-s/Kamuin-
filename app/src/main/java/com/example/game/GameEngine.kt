package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.data.BoosterType
import com.example.data.GameMode
import com.example.data.RunnerCharacter
import com.example.ui.theme.CoinGold
import com.example.ui.theme.DangerRed
import com.example.ui.theme.MetroCyan
import com.example.ui.theme.ModeCreativeColor
import com.example.ui.theme.StreetAmber
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

class GameEngine(
    val mode: GameMode,
    val character: RunnerCharacter,
    private val boosterLevels: Map<String, Int>,
    initialHoverboards: Int,
    var creativeConfig: CreativeConfig = CreativeConfig(),
    private val onEvent: (GameEvent) -> Unit = {}
) {
    private var nextId = 1L
    private var rng = Random(System.currentTimeMillis())

    var phase: RunPhase = RunPhase.PLAYING
    var frameTick: Long = 0L

    // Player kinematics
    var targetLane: Int = 1
    var lanePos: Float = 1f
    var playerY: Float = 0f
    var playerVelY: Float = 0f
    var isRolling: Boolean = false
    var rollTimer: Float = 0f
    var runTime: Float = 0f
    var worldScroll: Float = 0f

    // Speed & progression
    var speed: Float = mode.baseSpeed
    var distanceFloat: Float = 0f
    var scoreFloat: Float = 0f
    var coins: Int = 0
    var hearts: Int = mode.startingHearts
    val maxHearts: Int = mode.startingHearts

    // Stats for missions
    var jumps: Int = 0
    var rolls: Int = 0
    var trainsDodged: Int = 0
    var powerUpsCollected: Int = 0
    var hoverboardsUsed: Int = 0

    // Hoverboard & timers
    var hoverboardsRemaining: Int = if (mode.isCreative) 999 else initialHoverboards
    var hoverboardTimer: Float = 0f
    var invincibleTimer: Float = 0f
    var screenShake: Float = 0f
    var crashFlash: Float = 0f

    // Booster timers & max durations
    var magnetTimer: Float = 0f
    var magnetMax: Float = durationFor(BoosterType.MAGNET)
    var jetpackTimer: Float = 0f
    var jetpackMax: Float = durationFor(BoosterType.JETPACK)
    var multiplierTimer: Float = 0f
    var multiplierMax: Float = durationFor(BoosterType.MULTIPLIER)
    var superShoesTimer: Float = 0f
    var superShoesMax: Float = durationFor(BoosterType.SUPER_SHOES)
    var shieldTimer: Float = 0f
    var shieldMax: Float = durationFor(BoosterType.SHIELD)

    // World lists
    val obstacles = mutableListOf<WorldObstacle>()
    val coinsList = mutableListOf<WorldCoin>()
    val powerUps = mutableListOf<WorldPowerUp>()
    val particles = mutableListOf<Particle>()
    val popups = mutableListOf<FloatingPopup>()

    private var spawnCooldown: Float = 0.7f
    private var jetpackCoinCooldown: Float = 0.14f
    private var powerUpCooldown: Float = 7.5f

    init {
        if (character.startsWithMagnet) {
            magnetTimer = 10f
            magnetMax = maxOf(magnetMax, 10f)
        }
        if (character.startsWithShield) {
            shieldTimer = durationFor(BoosterType.SHIELD)
            shieldMax = shieldTimer
        }
        if (mode.isCreative) {
            applyCreativeImmediate()
        }
        // Seed welcoming opening coins so first frame already looks alive
        seedOpeningRow()
    }

    private fun durationFor(type: BoosterType): Float =
        type.durationAtLevel(boosterLevels[type.id] ?: 1)

    private fun applyCreativeImmediate() {
        if (!mode.isCreative) return
        if (creativeConfig.magnetAlways) {
            magnetTimer = 999f
            magnetMax = 999f
        }
        if (creativeConfig.jetpackAlways) {
            jetpackTimer = 999f
            jetpackMax = 999f
        }
    }

    fun updateCreativeConfig(config: CreativeConfig) {
        creativeConfig = config
        if (mode.isCreative) {
            if (config.magnetAlways) {
                magnetTimer = 999f
                magnetMax = 999f
            } else if (magnetTimer > 100f) {
                magnetTimer = 0f
            }
            if (config.jetpackAlways) {
                jetpackTimer = 999f
                jetpackMax = 999f
            } else if (jetpackTimer > 100f) {
                jetpackTimer = 0f
            }
        }
    }

    private fun seedOpeningRow() {
        for (i in 0 until 6) {
            val z = 0.25f + i * 0.09f
            coinsList.add(WorldCoin(nextId++, 1, z, 0f))
        }
        obstacles.add(WorldObstacle(nextId++, 0, 0.85f, 0.18f, ObstacleKind.TRAIN_STATIONARY, 0))
        obstacles.add(WorldObstacle(nextId++, 2, 0.92f, 0.18f, ObstacleKind.TRAIN_STATIONARY, 1))
    }

    fun swipeLeft() {
        if (phase != RunPhase.PLAYING) return
        if (targetLane > 0) {
            targetLane--
            onEvent(GameEvent.LANE_SWITCH)
            spawnDust(lanePos, playerY, MetroCyan, 4)
        }
    }

    fun swipeRight() {
        if (phase != RunPhase.PLAYING) return
        if (targetLane < 2) {
            targetLane++
            onEvent(GameEvent.LANE_SWITCH)
            spawnDust(lanePos, playerY, MetroCyan, 4)
        }
    }

    fun jump() {
        if (phase != RunPhase.PLAYING) return
        if (jetpackTimer > 0f) return
        if (playerY <= 0.03f) {
            val baseJump = 2.65f
            val shoesBonus = if (superShoesTimer > 0f) 1.38f else 1.0f
            val charBonus = 1f + (character.jumpBonusPct / 100f)
            playerVelY = baseJump * shoesBonus * charBonus
            isRolling = false
            rollTimer = 0f
            jumps++
            onEvent(GameEvent.JUMP)
            spawnDust(lanePos, 0f, Color.White, 7)
        }
    }

    fun roll() {
        if (phase != RunPhase.PLAYING) return
        if (jetpackTimer > 0f) return
        if (playerY > 0.05f) {
            // Fast slam down like Subway Surfers
            playerVelY = -5.4f
        }
        isRolling = true
        rollTimer = 0.62f
        rolls++
        onEvent(GameEvent.ROLL)
        spawnDust(lanePos, 0f, StreetAmber, 6)
    }

    fun activateHoverboard() {
        if (phase != RunPhase.PLAYING) return
        if (hoverboardTimer > 0f) return
        if (!mode.isCreative && hoverboardsRemaining <= 0) return
        if (!mode.isCreative) {
            hoverboardsRemaining--
            hoverboardsUsed++
        }
        hoverboardTimer = if (mode.isCreative) 30f else 12f
        onEvent(GameEvent.POWER_UP)
        addPopup("SKEYTBORD!", lanePos, 0.35f, ModeCreativeColor)
        spawnBurst(lanePos, 0.1f, MetroCyan, 14)
    }

    fun triggerCreativePowerUp(type: BoosterType) {
        if (!mode.isCreative) return
        activatePowerUp(type)
    }

    fun pause() {
        if (phase == RunPhase.PLAYING) phase = RunPhase.PAUSED
    }

    fun resume() {
        if (phase == RunPhase.PAUSED) phase = RunPhase.PLAYING
    }

    fun step(rawDt: Float) {
        val dt = rawDt.coerceIn(0f, 0.045f)
        if (phase != RunPhase.PLAYING) {
            // Still gently fade flash/shake/particles when crashed
            if (phase == RunPhase.CRASHED) {
                crashFlash = (crashFlash - dt * 2.5f).coerceAtLeast(0f)
                screenShake = (screenShake - dt * 3f).coerceAtLeast(0f)
                updateParticles(dt)
            }
            return
        }

        frameTick++
        runTime += dt

        // Speed calculation
        val targetSpeed = if (mode.isCreative) {
            mode.baseSpeed * creativeConfig.speedMultiplier
        } else {
            minOf(mode.maxSpeed, speed + mode.acceleration * dt)
        }
        speed = if (jetpackTimer > 0f) maxOf(targetSpeed, 1.18f) else targetSpeed

        worldScroll += speed * dt * 2.2f

        // Smooth lane transition
        val laneDiff = targetLane - lanePos
        val laneLerpSpeed = 14.5f
        lanePos += laneDiff * minOf(1f, dt * laneLerpSpeed)

        // Vertical motion / Jetpack
        if (jetpackTimer > 0f) {
            val targetJetY = 1.12f
            playerY += (targetJetY - playerY) * minOf(1f, dt * 8f)
            playerVelY = 0f
            isRolling = false
            rollTimer = 0f
        } else {
            val gravity = if (superShoesTimer > 0f) 7.4f else 9.2f
            if (playerY > 0f || playerVelY > 0f) {
                playerVelY -= gravity * dt
                playerY += playerVelY * dt
                if (playerY <= 0f) {
                    playerY = 0f
                    playerVelY = 0f
                    spawnDust(lanePos, 0f, Color(0xFFCBD5E1), 5)
                }
            }
        }

        // Roll timer
        if (isRolling) {
            rollTimer -= dt
            if (rollTimer <= 0f) {
                isRolling = false
            }
        }

        // Decay timers
        if (invincibleTimer > 0f) invincibleTimer = (invincibleTimer - dt).coerceAtLeast(0f)
        if (hoverboardTimer > 0f) hoverboardTimer = (hoverboardTimer - dt).coerceAtLeast(0f)
        if (screenShake > 0f) screenShake = (screenShake - dt * 3.8f).coerceAtLeast(0f)
        if (crashFlash > 0f) crashFlash = (crashFlash - dt * 2.8f).coerceAtLeast(0f)

        if (!(mode.isCreative && creativeConfig.magnetAlways) && magnetTimer > 0f) {
            magnetTimer = (magnetTimer - dt).coerceAtLeast(0f)
        }
        if (!(mode.isCreative && creativeConfig.jetpackAlways) && jetpackTimer > 0f) {
            jetpackTimer = (jetpackTimer - dt).coerceAtLeast(0f)
        }
        if (multiplierTimer > 0f) multiplierTimer = (multiplierTimer - dt).coerceAtLeast(0f)
        if (superShoesTimer > 0f) superShoesTimer = (superShoesTimer - dt).coerceAtLeast(0f)
        if (shieldTimer > 0f) shieldTimer = (shieldTimer - dt).coerceAtLeast(0f)

        // Score & Distance
        val distDelta = speed * dt * 26f
        distanceFloat += distDelta
        val scoreBonus = 1f + (character.scoreBonusPct / 100f)
        scoreFloat += distDelta * mode.scoreMultiplier * scoreBonus

        // Spawning
        if (jetpackTimer > 0f) {
            jetpackCoinCooldown -= dt
            if (jetpackCoinCooldown <= 0f) {
                jetpackCoinCooldown = 0.13f
                val lane = rng.nextInt(3)
                for (l in 0..2) {
                    if (l == lane || rng.nextFloat() < 0.65f) {
                        coinsList.add(WorldCoin(nextId++, l, 1.0f, 1.12f))
                    }
                }
            }
        }

        if (!mode.isCreative || creativeConfig.spawnObstacles) {
            spawnCooldown -= dt
            if (spawnCooldown <= 0f) {
                spawnWave()
                val speedFactor = (mode.baseSpeed / speed).coerceIn(0.55f, 1.15f)
                spawnCooldown = mode.spawnIntervalBase * speedFactor * (0.85f + rng.nextFloat() * 0.35f)
            }
        } else {
            spawnCooldown -= dt
            if (spawnCooldown <= 0f) {
                spawnCoinPatternOnly()
                spawnCooldown = 0.85f
            }
        }

        powerUpCooldown -= dt
        if (powerUpCooldown <= 0f) {
            powerUpCooldown = (if (mode.isCreative) 4.2f else 8.5f) + rng.nextFloat() * 4.5f
            spawnPowerUp()
        }

        // Update world objects & collisions
        updateObstacles(dt)
        updateCoins(dt)
        updatePowerUps(dt)
        updateParticles(dt)
        updatePopups(dt)
    }

    private fun spawnWave() {
        val pattern = rng.nextInt(100)
        when {
            pattern < 28 -> {
                // Single or double parked train with safe lane & coins
                val safeLane = rng.nextInt(3)
                val secondTrain = rng.nextFloat() < if (mode == GameMode.HARD) 0.72f else 0.45f
                for (lane in 0..2) {
                    if (lane == safeLane) continue
                    if (lane != (safeLane + 1) % 3 && !secondTrain) continue
                    obstacles.add(
                        WorldObstacle(
                            id = nextId++,
                            lane = lane,
                            z = 1.02f,
                            lengthZ = 0.22f,
                            kind = ObstacleKind.TRAIN_STATIONARY,
                            colorVariant = rng.nextInt(3)
                        )
                    )
                }
                spawnCoinLine(safeLane, 1.0f, 5, 0f)
            }
            pattern < 50 -> {
                // Approaching moving express train!
                val trainLane = rng.nextInt(3)
                obstacles.add(
                    WorldObstacle(
                        id = nextId++,
                        lane = trainLane,
                        z = 1.05f,
                        lengthZ = 0.21f,
                        kind = ObstacleKind.TRAIN_MOVING,
                        colorVariant = 2
                    )
                )
                val coinLane = (trainLane + 1 + rng.nextInt(2)) % 3
                spawnCoinLine(coinLane, 1.0f, 5, 0f)
            }
            pattern < 72 -> {
                // Low jump barriers (1 or 2 lanes) with arc coins overhead
                val lanes = listOf(0, 1, 2).shuffled(rng).take(if (rng.nextFloat() < 0.55f) 2 else 1)
                lanes.forEach { lane ->
                    obstacles.add(
                        WorldObstacle(
                            id = nextId++,
                            lane = lane,
                            z = 1.0f,
                            lengthZ = 0.045f,
                            kind = ObstacleKind.BARRIER_LOW,
                            colorVariant = 0
                        )
                    )
                    // Jump arc coins
                    coinsList.add(WorldCoin(nextId++, lane, 0.93f, 0.36f))
                    coinsList.add(WorldCoin(nextId++, lane, 1.0f, 0.52f))
                    coinsList.add(WorldCoin(nextId++, lane, 1.07f, 0.36f))
                }
            }
            pattern < 90 -> {
                // High gantry barrier (roll under!) with ground coins
                val lane = rng.nextInt(3)
                obstacles.add(
                    WorldObstacle(
                        id = nextId++,
                        lane = lane,
                        z = 1.0f,
                        lengthZ = 0.045f,
                        kind = ObstacleKind.BARRIER_HIGH,
                        colorVariant = 0
                    )
                )
                spawnCoinLine(lane, 0.95f, 3, 0f)
                // Add a side train sometimes in Normal/Hard
                if (mode != GameMode.EASY && rng.nextFloat() < 0.5f) {
                    val sideLane = (lane + 1 + rng.nextInt(2)) % 3
                    obstacles.add(
                        WorldObstacle(
                            id = nextId++,
                            lane = sideLane,
                            z = 1.02f,
                            lengthZ = 0.20f,
                            kind = ObstacleKind.TRAIN_STATIONARY,
                            colorVariant = rng.nextInt(3)
                        )
                    )
                }
            }
            else -> {
                // Exciting mixed combo: one train, one low barrier, one open coin lane
                val order = listOf(0, 1, 2).shuffled(rng)
                obstacles.add(WorldObstacle(nextId++, order[0], 1.02f, 0.20f, ObstacleKind.TRAIN_STATIONARY, rng.nextInt(3)))
                obstacles.add(WorldObstacle(nextId++, order[1], 1.0f, 0.045f, ObstacleKind.BARRIER_LOW, 0))
                spawnCoinLine(order[2], 1.0f, 5, 0f)
            }
        }
    }

    private fun spawnCoinPatternOnly() {
        val lane = rng.nextInt(3)
        spawnCoinLine(lane, 1.0f, 6, if (jetpackTimer > 0f) 1.12f else 0f)
    }

    private fun spawnCoinLine(lane: Int, startZ: Float, count: Int, heightLevel: Float) {
        for (i in 0 until count) {
            coinsList.add(WorldCoin(nextId++, lane, startZ + i * 0.068f, heightLevel))
        }
    }

    private fun spawnPowerUp() {
        val lane = rng.nextInt(3)
        val types = BoosterType.entries
        val pick = types[rng.nextInt(types.size)]
        powerUps.add(WorldPowerUp(nextId++, lane, 1.02f, pick))
    }

    private fun updateObstacles(dt: Float) {
        val it = obstacles.iterator()
        while (it.hasNext()) {
            val obs = it.next()
            val extraSpeed = if (obs.kind == ObstacleKind.TRAIN_MOVING) 0.42f else 0f
            obs.z -= (speed + extraSpeed) * dt * 0.72f

            // Track dodged trains for daily missions
            if (!obs.dodged && obs.z < -0.02f &&
                (obs.kind == ObstacleKind.TRAIN_STATIONARY || obs.kind == ObstacleKind.TRAIN_MOVING)
            ) {
                obs.dodged = true
                trainsDodged++
            }

            // Collision check around player plane (z near 0)
            val obsFront = obs.z
            val obsBack = obs.z + obs.lengthZ
            val inZ = obsFront < 0.032f && obsBack > -0.015f
            val inLane = abs(lanePos - obs.lane) < 0.44f

            if (inZ && inLane && jetpackTimer <= 0.1f && invincibleTimer <= 0f) {
                val cleared = when (obs.kind) {
                    ObstacleKind.BARRIER_LOW -> playerY > 0.34f
                    ObstacleKind.BARRIER_HIGH -> isRolling || playerY > 0.86f
                    ObstacleKind.TRAIN_STATIONARY, ObstacleKind.TRAIN_MOVING -> playerY > 0.78f
                }
                if (!cleared) {
                    handleCollision(obs)
                    it.remove()
                    continue
                }
            }

            if (obsBack < -0.18f) {
                it.remove()
            }
        }
    }

    private fun handleCollision(obs: WorldObstacle) {
        if (mode.isCreative && creativeConfig.godMode) {
            // Creative cheat mode bounces obstacles into rainbow sparks!
            spawnBurst(obs.lane.toFloat(), 0.25f, ModeCreativeColor, 16)
            addPopup("ÖLÜMSÜZ!", lanePos, 0.38f, ModeCreativeColor)
            screenShake = 0.22f
            onEvent(GameEvent.SHIELD_SAVE)
            return
        }

        if (hoverboardTimer > 0f) {
            hoverboardTimer = 0f
            invincibleTimer = 1.4f
            clearNearbyObstacles()
            screenShake = 0.55f
            spawnBurst(lanePos, 0.18f, MetroCyan, 20)
            addPopup("XİLAS OLDU!", lanePos, 0.36f, MetroCyan)
            onEvent(GameEvent.SHIELD_SAVE)
            return
        }

        if (shieldTimer > 0f) {
            shieldTimer = 0f
            invincibleTimer = 1.5f
            clearNearbyObstacles()
            screenShake = 0.5f
            spawnBurst(lanePos, 0.2f, Color(0xFF7C4DFF), 20)
            addPopup("QALXAN QIRILDI!", lanePos, 0.36f, Color(0xFF7C4DFF))
            onEvent(GameEvent.SHIELD_SAVE)
            return
        }

        if (hearts > 1) {
            hearts--
            invincibleTimer = 1.8f
            clearNearbyObstacles()
            screenShake = 0.65f
            crashFlash = 0.55f
            addPopup("-1 CAN!", lanePos, 0.36f, DangerRed)
            onEvent(GameEvent.SHIELD_SAVE)
            return
        }

        // Crash / Game Over
        hearts = 0
        phase = RunPhase.CRASHED
        screenShake = 1.0f
        crashFlash = 0.9f
        spawnBurst(lanePos, playerY + 0.15f, DangerRed, 28)
        onEvent(GameEvent.CRASH)
    }

    private fun clearNearbyObstacles() {
        obstacles.removeAll { it.z < 0.32f }
    }

    private fun updateCoins(dt: Float) {
        val it = coinsList.iterator()
        while (it.hasNext()) {
            val coin = it.next()
            coin.z -= speed * dt * 0.72f

            val magnetActive = magnetTimer > 0f
            if (magnetActive && coin.z in -0.04f..0.48f) {
                coin.magnetLerp = (coin.magnetLerp + dt * 7.5f).coerceAtMost(1f)
                coin.visualLane += (lanePos - coin.visualLane) * minOf(1f, dt * 13f)
            } else {
                coin.visualLane = coin.lane.toFloat()
            }

            val distZ = abs(coin.z)
            val distX = abs(lanePos - coin.visualLane)
            val distY = abs(playerY - coin.heightLevel)

            val collectRadiusX = if (magnetActive) 0.85f else 0.52f
            val collectRadiusZ = if (magnetActive) 0.08f else 0.055f
            val collectRadiusY = if (magnetActive || jetpackTimer > 0f) 0.95f else 0.52f

            if (!coin.collected && distZ < collectRadiusZ && distX < collectRadiusX && distY < collectRadiusY) {
                coin.collected = true
                val baseVal = mode.coinMultiplier * (if (multiplierTimer > 0f) 2 else 1)
                val charBonus = if (character.coinBonusPct > 0 && rng.nextInt(100) < character.coinBonusPct) 1 else 0
                val creativeBonus = if (mode.isCreative && creativeConfig.infiniteCoins) 10 else 0
                val gain = baseVal + charBonus + creativeBonus
                coins += gain
                scoreFloat += gain * 4f
                spawnBurst(lanePos, playerY + 0.14f, CoinGold, 5)
                if (frameTick % 2L == 0L) onEvent(GameEvent.COIN)
                it.remove()
                continue
            }

            if (coin.z < -0.14f) {
                it.remove()
            }
        }
    }

    private fun updatePowerUps(dt: Float) {
        val it = powerUps.iterator()
        while (it.hasNext()) {
            val pu = it.next()
            pu.z -= speed * dt * 0.72f

            if (!pu.collected && abs(pu.z) < 0.06f && abs(lanePos - pu.lane) < 0.52f &&
                (jetpackTimer > 0f || abs(playerY - 0.12f) < 0.6f)
            ) {
                pu.collected = true
                activatePowerUp(pu.type)
                powerUpsCollected++
                it.remove()
                continue
            }

            if (pu.z < -0.14f) {
                it.remove()
            }
        }
    }

    private fun activatePowerUp(type: BoosterType) {
        val dur = durationFor(type)
        when (type) {
            BoosterType.MAGNET -> {
                magnetMax = maxOf(dur, 1f)
                magnetTimer = maxOf(magnetTimer, dur)
            }
            BoosterType.JETPACK -> {
                jetpackMax = maxOf(dur, 1f)
                jetpackTimer = maxOf(jetpackTimer, dur)
            }
            BoosterType.MULTIPLIER -> {
                multiplierMax = maxOf(dur, 1f)
                multiplierTimer = maxOf(multiplierTimer, dur)
            }
            BoosterType.SUPER_SHOES -> {
                superShoesMax = maxOf(dur, 1f)
                superShoesTimer = maxOf(superShoesTimer, dur)
            }
            BoosterType.SHIELD -> {
                shieldMax = maxOf(dur, 1f)
                shieldTimer = maxOf(shieldTimer, dur)
            }
        }
        onEvent(GameEvent.POWER_UP)
        addPopup("${type.title}!", lanePos, 0.38f, type.accent)
        spawnBurst(lanePos, playerY + 0.18f, type.accent, 14)
    }

    private fun spawnDust(lane: Float, y: Float, color: Color, count: Int) {
        repeat(count) {
            val angle = rng.nextFloat() * Math.PI.toFloat() * 2f
            val spd = 0.08f + rng.nextFloat() * 0.22f
            particles.add(
                Particle(
                    x = (lane - 1f) * 0.28f,
                    y = y,
                    vx = cos(angle) * spd,
                    vy = sin(angle) * spd * 0.6f + 0.08f,
                    color = color,
                    life = 0.38f + rng.nextFloat() * 0.22f,
                    maxLife = 0.6f,
                    size = 4f + rng.nextFloat() * 5f
                )
            )
        }
    }

    private fun spawnBurst(lane: Float, y: Float, color: Color, count: Int) {
        repeat(count) {
            val angle = rng.nextFloat() * Math.PI.toFloat() * 2f
            val spd = 0.22f + rng.nextFloat() * 0.55f
            particles.add(
                Particle(
                    x = (lane - 1f) * 0.28f,
                    y = y,
                    vx = cos(angle) * spd,
                    vy = sin(angle) * spd,
                    color = color,
                    life = 0.45f + rng.nextFloat() * 0.25f,
                    maxLife = 0.7f,
                    size = 5f + rng.nextFloat() * 7f
                )
            )
        }
    }

    private fun addPopup(text: String, lane: Float, yOffset: Float, color: Color) {
        popups.add(
            FloatingPopup(
                id = nextId++,
                text = text,
                normX = (lane - 1f) * 0.25f,
                normY = yOffset,
                color = color,
                life = 0.95f,
                maxLife = 0.95f
            )
        )
    }

    private fun updateParticles(dt: Float) {
        val it = particles.iterator()
        while (it.hasNext()) {
            val p = it.next()
            p.x += p.vx * dt
            p.y += p.vy * dt
            p.life -= dt
            if (p.life <= 0f) it.remove()
        }
    }

    private fun updatePopups(dt: Float) {
        val it = popups.iterator()
        while (it.hasNext()) {
            val pop = it.next()
            pop.normY += dt * 0.28f
            pop.life -= dt
            if (pop.life <= 0f) it.remove()
        }
    }

    fun snapshot(): ActiveRunSnapshot = ActiveRunSnapshot(
        frameTick = frameTick,
        phase = phase,
        mode = mode,
        characterId = character.id,
        score = scoreFloat.toInt(),
        coins = coins,
        distanceMeters = distanceFloat.toInt(),
        hearts = hearts,
        maxHearts = maxHearts,
        hoverboardsRemaining = hoverboardsRemaining,
        hoverboardActive = hoverboardTimer > 0f,
        magnetRatio = if (magnetTimer > 0f) (magnetTimer / magnetMax).coerceIn(0f, 1f) else 0f,
        jetpackRatio = if (jetpackTimer > 0f) (jetpackTimer / jetpackMax).coerceIn(0f, 1f) else 0f,
        multiplierRatio = if (multiplierTimer > 0f) (multiplierTimer / multiplierMax).coerceIn(0f, 1f) else 0f,
        superShoesRatio = if (superShoesTimer > 0f) (superShoesTimer / superShoesMax).coerceIn(0f, 1f) else 0f,
        shieldRatio = if (shieldTimer > 0f) (shieldTimer / shieldMax).coerceIn(0f, 1f) else 0f,
        isCreative = mode.isCreative,
        speedKmh = (speed * 62f).toInt(),
        jumps = jumps,
        rolls = rolls,
        trainsDodged = trainsDodged,
        powerUpsCollected = powerUpsCollected,
        hoverboardsUsed = hoverboardsUsed
    )
}
