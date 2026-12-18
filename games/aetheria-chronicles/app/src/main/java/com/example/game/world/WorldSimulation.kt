package com.example.game.world

import com.example.game.audio.SfxType
import com.example.game.model.AnimState
import com.example.game.model.FloatingPopup
import com.example.game.model.HeroClass
import com.example.game.model.MonsterKind
import com.example.game.model.UpgradeState
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

data class Vec3(val x: Float, val y: Float, val z: Float)

data class PropPlacement(
    val id: String,
    val assetPath: String,
    val x: Float,
    val y: Float,
    val z: Float,
    val yawDeg: Float,
    val targetHeight: Float,
    val collisionRadius: Float = 0f,
)

data class CrystalNode(
    val id: Int,
    val x: Float,
    val y: Float,
    val z: Float,
    var collected: Boolean = false,
    var respawnTimer: Float = 0f,
)

data class MonsterEntity(
    val id: Int,
    val kind: MonsterKind,
    var x: Float,
    var y: Float,
    var z: Float,
    var yawRad: Float,
    var hp: Float,
    val maxHp: Float,
    var animState: AnimState = AnimState.IDLE,
    var animTimeSec: Float = 0f,
    var attackCooldown: Float = 0.6f,
    var hitFlashTimer: Float = 0f,
    var deathTimer: Float = 0f,
    var vx: Float = 0f,
    var vz: Float = 0f,
) {
    val isDead: Boolean get() = hp <= 0f
}

data class SimFeedback(
    val sfx: List<SfxType> = emptyList(),
    val hitHaptic: Boolean = false,
    val screenShakeImpulse: Float = 0f,
    val waveStarted: Int? = null,
    val victoryReached: Boolean = false,
    val defeatReached: Boolean = false,
)

/**
 * Pure Kotlin 3D gameplay simulation: hero locomotion, combo combat, dodge roll i-frames,
 * AoE skills, campfire sanctuary healing, shrine buffs, crystal pickups, and escalating waves.
 */
class WorldSimulation(
    private val terrain: TerrainHeightSampler,
    private val rng: Random = Random(42),
) {
    val campfirePos = Vec3(3.2f, 0f, -2.8f)
    val shrinePos = Vec3(-5.0f, 0f, 6.5f)
    val cottagePos = Vec3(-9.5f, 0f, -8.5f)
    val arenaRadius = 44f

    var heroClass: HeroClass = HeroClass.VALERIA
        private set

    var playerX = 0f
        private set
    var playerY = 0f
        private set
    var playerZ = 2f
        private set
    var playerYawRad = 0f
        private set
    var playerAnimState = AnimState.IDLE
        private set
    var playerAnimTime = 0f
        private set

    var hp = 140f
        private set
    var maxHp = 140f
        private set
    var stamina = 100f
        private set
    val maxStamina = 100f

    var wave = 1
        private set
    val maxWaves = 5
    var totalKills = 0
        private set
    var gold = 40
        private set
    var shardsCollected = 0
        private set
    var score = 0
        private set

    var upgrades = UpgradeState()
        private set

    var skillCooldownRemaining = 0f
        private set
    var shrineBuffSeconds = 0f
        private set
    var nearCampfire = false
        private set
    var nearShrine = false
        private set

    var bannerMessage: String? = null
        private set
    private var bannerTimer = 0f

    private var attackAnimTimer = 0f
    private var attackCooldownTimer = 0f
    private var rollTimer = 0f
    private var rollDirX = 0f
    private var rollDirZ = 1f
    private var invulnTimer = 0f
    private var footstepTimer = 0f
    private var campfireHealTick = 0f
    private var waveIntermissionTimer = 0f
    private var pendingWaveToSpawn = 0
    private var nextEntityId = 1
    private var nextPopupId = 1L
    private var maxActiveMonsters = 10

    val monsters = mutableListOf<MonsterEntity>()
    val crystals = mutableListOf<CrystalNode>()
    val worldProps = mutableListOf<PropPlacement>()
    val popups = mutableListOf<FloatingPopup>()

    // Companion states
    var owlX = -5.0f
    var owlY = 4.2f
    var owlZ = 6.5f
    var owlYaw = 0f
    var owlTime = 0f

    var foxX = -5.5f
    var foxY = 0f
    var foxZ = -6.0f
    var foxYaw = 1.2f
    var foxTime = 0f

    // Input state
    private var joyX = 0f
    private var joyY = 0f
    var cameraYawRad = 0f
    var cameraPitchRad = 0.42f

    // 3D -> 2D projection matrix cache updated by renderer
    var projectionCallback: ((wx: Float, wy: Float, wz: Float) -> Pair<Float, Float>?)? = null

    init {
        buildStaticWorld()
        startNewRun(HeroClass.VALERIA)
    }

    fun setMaxActiveMonsters(cap: Int) {
        maxActiveMonsters = cap.coerceIn(6, 16)
    }

    fun setJoystickInput(x: Float, y: Float) {
        joyX = x.coerceIn(-1f, 1f)
        joyY = y.coerceIn(-1f, 1f)
    }

    private fun buildStaticWorld() {
        worldProps.clear()
        fun addProp(id: String, asset: String, x: Float, z: Float, yaw: Float, h: Float, col: Float = 0f) {
            worldProps += PropPlacement(
                id = id,
                assetPath = asset,
                x = x,
                y = terrain.sampleHeight(x, z),
                z = z,
                yawDeg = yaw,
                targetHeight = h,
                collisionRadius = col,
            )
        }

        // Sanctuary Village Core
        addProp("cottage", "models/world/cottage_medieval.glb", cottagePos.x, cottagePos.z, 38f, 5.4f, 3.6f)
        addProp("campfire", "models/world/campfire.glb", campfirePos.x, campfirePos.z, 0f, 1.3f, 0.9f)
        addProp("shrine", "models/world/obelisk_shrine.glb", shrinePos.x, shrinePos.z, 15f, 3.6f, 1.1f)
        addProp("crate_1", "models/world/crate_supply.glb", -6.0f, -5.2f, 20f, 1.0f, 0.7f)
        addProp("crate_2", "models/world/crate_supply.glb", -4.7f, -5.5f, 75f, 0.9f, 0.6f)
        addProp("chest_sanctuary", "models/world/chest_loot.glb", -11.0f, -4.0f, 45f, 1.1f, 0.7f)
        addProp("beacon_center", "models/world/quest_beacon.glb", 0f, -12f, 0f, 2.2f, 0.6f)

        // Ancient Ruin Pillars marking arena perimeter
        for (i in 0 until 8) {
            val angle = (i * 2.0 * PI / 8.0).toFloat()
            val rx = cos(angle) * 26f
            val rz = sin(angle) * 26f
            addProp("pillar_$i", "models/world/ruin_pillar.glb", rx, rz, i * 45f, 4.2f, 1.0f)
        }

        // Forest Ring (Oak & Pine trees + Boulders + Bushes)
        val treeRng = Random(101)
        for (i in 0 until 26) {
            val angle = (i * 2.0 * PI / 26.0).toFloat() + treeRng.nextFloat() * 0.14f
            val dist = 21f + treeRng.nextFloat() * 22f
            val tx = cos(angle) * dist
            val tz = sin(angle) * dist
            val isOak = i % 2 == 0
            addProp(
                id = "tree_$i",
                asset = if (isOak) "models/world/tree_oak.glb" else "models/world/tree_pine.glb",
                x = tx,
                z = tz,
                yaw = treeRng.nextFloat() * 360f,
                h = if (isOak) 5.6f + treeRng.nextFloat() * 1.6f else 6.4f + treeRng.nextFloat() * 1.8f,
                col = 0.85f,
            )
        }

        for (i in 0 until 12) {
            val angle = (i * 2.0 * PI / 12.0).toFloat() + 0.25f
            val dist = 15f + treeRng.nextFloat() * 24f
            val rx = cos(angle) * dist
            val rz = sin(angle) * dist
            addProp("rock_$i", "models/world/rock_boulder.glb", rx, rz, treeRng.nextFloat() * 360f, 1.6f + treeRng.nextFloat() * 1.1f, 1.1f)
        }

        for (i in 0 until 10) {
            val angle = (i * 2.0 * PI / 10.0).toFloat() + 0.1f
            val dist = 11f + treeRng.nextFloat() * 14f
            addProp("bush_$i", "models/world/bush_berry.glb", cos(angle) * dist, sin(angle) * dist, treeRng.nextFloat() * 360f, 1.1f, 0f)
        }

        addProp("lake_1", "models/world/water_lake.glb", 22f, 18f, 0f, 0.35f, 0f)
    }

    fun startNewRun(hero: HeroClass) {
        heroClass = hero
        upgrades = UpgradeState()
        maxHp = hero.baseHp
        hp = maxHp
        stamina = maxStamina
        wave = 1
        totalKills = 0
        gold = 40
        shardsCollected = 0
        score = 0
        skillCooldownRemaining = 0f
        shrineBuffSeconds = 0f
        attackAnimTimer = 0f
        attackCooldownTimer = 0f
        rollTimer = 0f
        invulnTimer = 0f
        waveIntermissionTimer = 0f
        pendingWaveToSpawn = 0
        playerX = 0f
        playerZ = 2f
        playerY = terrain.sampleHeight(playerX, playerZ)
        playerYawRad = 0f
        playerAnimState = AnimState.IDLE
        monsters.clear()
        popups.clear()
        spawnCrystals()
        spawnWave(1)
        showBanner("Wave 1 — Defend the Valley!", 3.2f)
    }

    private fun spawnCrystals() {
        crystals.clear()
        val spots = listOf(
            10f to -6f, -12f to 4f, 14f to 10f, -15f to -14f,
            4f to 16f, -18f to 15f, 19f to -12f, 0f to -18f,
        )
        spots.forEachIndexed { idx, (cx, cz) ->
            crystals += CrystalNode(
                id = idx + 1,
                x = cx,
                y = terrain.sampleHeight(cx, cz),
                z = cz,
            )
        }
    }

    private fun spawnWave(waveNumber: Int) {
        val desiredCount = when (waveNumber) {
            1 -> 5
            2 -> 7
            3 -> 9
            4 -> 11
            else -> 6 // Wave 5 Boss + escorts
        }.coerceAtMost(maxActiveMonsters)

        if (waveNumber == 5) {
            spawnMonsterAtRing(MonsterKind.TREX_BOSS, 28f)
        }

        for (i in 0 until desiredCount) {
            val kind = when (waveNumber) {
                1 -> if (i % 2 == 0) MonsterKind.SPIDER else MonsterKind.SKELETON
                2 -> when (i % 3) {
                    0 -> MonsterKind.SKELETON
                    1 -> MonsterKind.SNAKE
                    else -> MonsterKind.GHOST
                }
                3 -> when (i % 3) {
                    0 -> MonsterKind.GHOST
                    1 -> MonsterKind.PUMPKINHEAD
                    else -> MonsterKind.RAPTOR
                }
                4 -> when (i % 4) {
                    0 -> MonsterKind.PUMPKINHEAD
                    1 -> MonsterKind.RAPTOR
                    2 -> MonsterKind.SKELETON
                    else -> MonsterKind.GHOST
                }
                else -> if (i % 2 == 0) MonsterKind.RAPTOR else MonsterKind.SKELETON
            }
            spawnMonsterAtRing(kind, 22f + rng.nextFloat() * 14f)
        }
    }

    private fun spawnMonsterAtRing(kind: MonsterKind, radius: Float) {
        val angle = rng.nextFloat() * (2f * PI.toFloat())
        val mx = (cos(angle) * radius).coerceIn(-arenaRadius + 4f, arenaRadius - 4f)
        val mz = (sin(angle) * radius).coerceIn(-arenaRadius + 4f, arenaRadius - 4f)
        monsters += MonsterEntity(
            id = nextEntityId++,
            kind = kind,
            x = mx,
            y = terrain.sampleHeight(mx, mz),
            z = mz,
            yawRad = atan2(playerX - mx, playerZ - mz),
            hp = kind.maxHp,
            maxHp = kind.maxHp,
            attackCooldown = 0.7f + rng.nextFloat() * 0.5f,
        )
    }

    fun triggerAttack(): SimFeedback {
        if (hp <= 0f || attackCooldownTimer > 0f || rollTimer > 0f) return SimFeedback()
        attackCooldownTimer = 0.42f
        attackAnimTimer = 0.36f
        playerAnimState = AnimState.ATTACK
        playerAnimTime = 0f

        val sfx = mutableListOf(SfxType.SWORD)
        var hitAny = false
        var shake = 0f

        val dmgMult = upgrades.damageMultiplier() * (if (shrineBuffSeconds > 0f) 1.35f else 1f)
        val baseDmg = heroClass.baseDamage * dmgMult
        val fwdX = sin(playerYawRad)
        val fwdZ = cos(playerYawRad)
        val reach = heroClass.attackRange

        for (m in monsters) {
            if (m.isDead) continue
            val dx = m.x - playerX
            val dz = m.z - playerZ
            val dist = sqrt(dx * dx + dz * dz)
            if (dist <= reach + (if (m.kind.isBoss) 1.6f else 0.4f)) {
                val dot = if (dist > 0.01f) (dx / dist) * fwdX + (dz / dist) * fwdZ else 1f
                if (dot >= -0.15f || dist < 1.6f) {
                    val isCrit = rng.nextFloat() < 0.22f
                    val dmg = baseDmg * (if (isCrit) 1.65f else (0.92f + rng.nextFloat() * 0.16f))
                    applyDamageToMonster(m, dmg, dx, dz, dist, isCrit)
                    hitAny = true
                    shake = if (isCrit) 0.35f else 0.18f
                }
            }
        }

        if (hitAny) sfx += SfxType.HIT
        return SimFeedback(sfx = sfx, hitHaptic = hitAny, screenShakeImpulse = shake)
    }

    fun triggerRoll(): SimFeedback {
        if (hp <= 0f || rollTimer > 0f || stamina < 24f) return SimFeedback()
        stamina -= 24f
        rollTimer = 0.38f
        invulnTimer = 0.46f
        playerAnimState = AnimState.ROLL
        playerAnimTime = 0f

        val mag = sqrt(joyX * joyX + joyY * joyY)
        if (mag > 0.15f) {
            val (wx, wz) = cameraRelativeDir(joyX, joyY)
            rollDirX = wx
            rollDirZ = wz
            playerYawRad = atan2(wx, wz)
        } else {
            rollDirX = sin(playerYawRad)
            rollDirZ = cos(playerYawRad)
        }
        return SimFeedback(sfx = listOf(SfxType.FOOTSTEP))
    }

    fun triggerSkill(): SimFeedback {
        if (hp <= 0f || skillCooldownRemaining > 0f) return SimFeedback()
        skillCooldownRemaining = heroClass.skillCooldownSec * upgrades.cooldownMultiplier()
        attackAnimTimer = 0.48f
        playerAnimState = AnimState.ATTACK
        playerAnimTime = 0f

        val sfx = mutableListOf(SfxType.BUILD)
        val dmgMult = upgrades.damageMultiplier() * (if (shrineBuffSeconds > 0f) 1.35f else 1f)
        val skillDmg = heroClass.baseDamage * 2.3f * dmgMult
        var hitCount = 0

        for (m in monsters) {
            if (m.isDead) continue
            val dx = m.x - playerX
            val dz = m.z - playerZ
            val dist = sqrt(dx * dx + dz * dz)
            if (dist <= 6.2f) {
                applyDamageToMonster(m, skillDmg, dx, dz, dist, isCrit = true, knockback = 9.5f)
                hitCount++
            }
        }

        // Heal slightly on Arcane Nova cast
        val healAmt = (maxHp * 0.12f).coerceAtLeast(15f)
        val prevHp = hp
        hp = (hp + healAmt).coerceAtMost(maxHp)
        if (hp > prevHp) {
            addPopup("+${(hp - prevHp).toInt()} HP", playerX, playerY + 2.2f, playerZ, isHeal = true)
        }
        if (hitCount > 0) sfx += SfxType.HIT
        return SimFeedback(sfx = sfx, hitHaptic = true, screenShakeImpulse = 0.55f)
    }

    private fun applyDamageToMonster(
        m: MonsterEntity,
        dmg: Float,
        dx: Float,
        dz: Float,
        dist: Float,
        isCrit: Boolean,
        knockback: Float = 5.0f,
    ) {
        m.hp = (m.hp - dmg).coerceAtLeast(0f)
        m.hitFlashTimer = 0.18f
        if (dist > 0.05f && !m.kind.isBoss) {
            m.vx += (dx / dist) * knockback
            m.vz += (dz / dist) * knockback
        }
        addPopup(
            text = if (isCrit) "${dmg.toInt()}!" else "${dmg.toInt()}",
            wx = m.x,
            wy = m.y + m.kind.targetHeightMeters + 0.4f,
            wz = m.z,
            isCrit = isCrit,
        )
        if (m.isDead) {
            m.animState = AnimState.DEATH
            m.animTimeSec = 0f
            totalKills++
            gold += m.kind.goldReward
            score += m.kind.scoreReward
            addPopup("+${m.kind.goldReward}g", m.x, m.y + 1.5f, m.z, isGold = true)
        } else {
            m.animState = AnimState.HIT
            m.animTimeSec = 0f
        }
    }

    fun purchaseUpgrade(slot: String): Boolean {
        val cost = when (slot) {
            "blade" -> upgrades.nextBladeCost()
            "vitality" -> upgrades.nextVitalityCost()
            "swiftness" -> upgrades.nextSwiftnessCost()
            "arcane" -> upgrades.nextArcaneCost()
            else -> return false
        }
        if (gold < cost) return false
        gold -= cost
        upgrades = when (slot) {
            "blade" -> upgrades.copy(bladeLevel = upgrades.bladeLevel + 1)
            "vitality" -> {
                val next = upgrades.copy(vitalityLevel = upgrades.vitalityLevel + 1)
                val newMax = heroClass.baseHp + next.bonusHp()
                val diff = newMax - maxHp
                maxHp = newMax
                hp = (hp + diff).coerceAtMost(maxHp)
                next
            }
            "swiftness" -> upgrades.copy(swiftnessLevel = upgrades.swiftnessLevel + 1)
            "arcane" -> upgrades.copy(arcaneLevel = upgrades.arcaneLevel + 1)
            else -> upgrades
        }
        return true
    }

    fun step(dtRaw: Float): SimFeedback {
        val dt = dtRaw.coerceIn(0f, 0.05f)
        val sfx = mutableListOf<SfxType>()
        var hitHaptic = false
        var shake = 0f
        var waveStarted: Int? = null
        var victoryReached = false
        var defeatReached = false

        // Timers
        if (attackCooldownTimer > 0f) attackCooldownTimer = (attackCooldownTimer - dt).coerceAtLeast(0f)
        if (attackAnimTimer > 0f) attackAnimTimer = (attackAnimTimer - dt).coerceAtLeast(0f)
        if (skillCooldownRemaining > 0f) skillCooldownRemaining = (skillCooldownRemaining - dt).coerceAtLeast(0f)
        if (invulnTimer > 0f) invulnTimer = (invulnTimer - dt).coerceAtLeast(0f)
        if (shrineBuffSeconds > 0f) shrineBuffSeconds = (shrineBuffSeconds - dt).coerceAtLeast(0f)
        if (bannerTimer > 0f) {
            bannerTimer -= dt
            if (bannerTimer <= 0f) bannerMessage = null
        }

        // Update popups
        val popIter = popups.listIterator()
        while (popIter.hasNext()) {
            val p = popIter.next()
            val nextAge = p.ageSec + dt
            if (nextAge >= 0.85f) {
                popIter.remove()
            } else {
                popIter.set(p.copy(ageSec = nextAge, screenYFraction = p.screenYFraction - dt * 0.06f))
            }
        }

        // Companions gentle idle/circle
        owlTime += dt
        owlX = shrinePos.x + cos(owlTime * 0.55f) * 3.8f
        owlZ = shrinePos.z + sin(owlTime * 0.55f) * 3.8f
        owlY = terrain.sampleHeight(owlX, owlZ) + 4.4f + sin(owlTime * 2.1f) * 0.35f
        owlYaw = atan2(-sin(owlTime * 0.55f), cos(owlTime * 0.55f))

        foxTime += dt
        foxX = cottagePos.x + 4.2f + cos(foxTime * 0.35f) * 2.2f
        foxZ = cottagePos.z + 3.0f + sin(foxTime * 0.35f) * 2.2f
        foxY = terrain.sampleHeight(foxX, foxZ)
        foxYaw = atan2(-sin(foxTime * 0.35f), cos(foxTime * 0.35f))

        if (hp <= 0f) {
            playerAnimState = AnimState.DEATH
            playerAnimTime += dt
            return SimFeedback()
        }

        // Player Locomotion
        stamina = (stamina + 20f * dt).coerceAtMost(maxStamina)

        if (rollTimer > 0f) {
            rollTimer = (rollTimer - dt).coerceAtLeast(0f)
            val rollSpeed = heroClass.moveSpeed * upgrades.speedMultiplier() * 2.15f
            movePlayerWithCollision(rollDirX * rollSpeed * dt, rollDirZ * rollSpeed * dt)
            playerAnimState = AnimState.ROLL
        } else {
            val mag = sqrt(joyX * joyX + joyY * joyY)
            if (mag > 0.1f) {
                val (wx, wz) = cameraRelativeDir(joyX, joyY)
                val buffMult = if (shrineBuffSeconds > 0f) 1.20f else 1f
                val speed = heroClass.moveSpeed * upgrades.speedMultiplier() * buffMult * mag.coerceAtMost(1f)
                movePlayerWithCollision(wx * speed * dt, wz * speed * dt)
                playerYawRad = lerpAngle(playerYawRad, atan2(wx, wz), (dt * 12f).coerceAtMost(1f))
                if (attackAnimTimer <= 0f) playerAnimState = AnimState.RUN

                footstepTimer += dt
                if (footstepTimer >= 0.36f) {
                    footstepTimer = 0f
                    sfx += SfxType.FOOTSTEP
                }
            } else if (attackAnimTimer <= 0f) {
                playerAnimState = AnimState.IDLE
            }
        }
        playerY = terrain.sampleHeight(playerX, playerZ)
        playerAnimTime += dt

        // Campfire Healing & Shrine Buff
        val distCamp = distXZ(playerX, playerZ, campfirePos.x, campfirePos.z)
        nearCampfire = distCamp <= 4.8f
        if (nearCampfire && hp < maxHp) {
            campfireHealTick += dt
            if (campfireHealTick >= 1.0f) {
                campfireHealTick = 0f
                val heal = 10f
                hp = (hp + heal).coerceAtMost(maxHp)
                addPopup("+${heal.toInt()} HP", playerX, playerY + 2.1f, playerZ, isHeal = true)
                sfx += SfxType.CAMPFIRE
            }
        } else {
            campfireHealTick = 0.5f
        }

        val distShrine = distXZ(playerX, playerZ, shrinePos.x, shrinePos.z)
        nearShrine = distShrine <= 3.6f
        if (nearShrine && shrineBuffSeconds < 5f) {
            shrineBuffSeconds = 20f
            showBanner("Shrine Blessing: +35% Power & Speed!", 2.5f)
            sfx += SfxType.PICKUP
        }

        // Crystal Pickups
        for (c in crystals) {
            if (c.collected) {
                c.respawnTimer -= dt
                if (c.respawnTimer <= 0f) c.collected = false
            } else if (distXZ(playerX, playerZ, c.x, c.z) <= 1.9f) {
                c.collected = true
                c.respawnTimer = 25f
                gold += 15
                shardsCollected++
                score += 50
                hp = (hp + 10f).coerceAtMost(maxHp)
                addPopup("+15g", c.x, c.y + 1.5f, c.z, isGold = true)
                sfx += SfxType.PICKUP
            }
        }

        // Monster AI & Combat
        val mIter = monsters.listIterator()
        var aliveCount = 0
        while (mIter.hasNext()) {
            val m = mIter.next()
            m.animTimeSec += dt
            if (m.hitFlashTimer > 0f) m.hitFlashTimer = (m.hitFlashTimer - dt).coerceAtLeast(0f)

            if (m.isDead) {
                m.deathTimer += dt
                if (m.deathTimer >= 1.25f) {
                    mIter.remove()
                }
                continue
            }
            aliveCount++

            // Knockback decay
            if (abs(m.vx) > 0.05f || abs(m.vz) > 0.05f) {
                m.x = (m.x + m.vx * dt).coerceIn(-arenaRadius, arenaRadius)
                m.z = (m.z + m.vz * dt).coerceIn(-arenaRadius, arenaRadius)
                val decay = (1f - dt * 6f).coerceAtLeast(0f)
                m.vx *= decay
                m.vz *= decay
            }

            if (m.attackCooldown > 0f) m.attackCooldown = (m.attackCooldown - dt).coerceAtLeast(0f)

            val dx = playerX - m.x
            val dz = playerZ - m.z
            val dist = sqrt(dx * dx + dz * dz)
            if (dist > 0.05f) {
                val targetYaw = atan2(dx, dz)
                m.yawRad = lerpAngle(m.yawRad, targetYaw, (dt * 7f).coerceAtMost(1f))
            }

            if (dist > m.kind.attackRange) {
                if (m.hitFlashTimer <= 0f) {
                    m.x = (m.x + (dx / dist) * m.kind.moveSpeed * dt).coerceIn(-arenaRadius, arenaRadius)
                    m.z = (m.z + (dz / dist) * m.kind.moveSpeed * dt).coerceAtLeast(-arenaRadius).coerceAtMost(arenaRadius)
                    m.animState = AnimState.RUN
                }
            } else {
                if (m.attackCooldown <= 0f) {
                    m.attackCooldown = m.kind.attackCooldownSec
                    m.animState = AnimState.ATTACK
                    m.animTimeSec = 0f
                    if (invulnTimer <= 0f) {
                        val dmg = m.kind.attackDamage
                        hp = (hp - dmg).coerceAtLeast(0f)
                        invulnTimer = 0.25f
                        hitHaptic = true
                        shake = if (m.kind.isBoss) 0.55f else 0.28f
                        sfx += SfxType.HIT
                        addPopup("-${dmg.toInt()}", playerX, playerY + 2.0f, playerZ)
                        if (hp <= 0f) {
                            defeatReached = true
                        }
                    }
                } else if (m.animState != AnimState.ATTACK || m.animTimeSec > 0.55f) {
                    m.animState = AnimState.IDLE
                }
            }
            m.y = terrain.sampleHeight(m.x, m.z)
        }

        // Wave progression
        if (aliveCount == 0 && !defeatReached) {
            if (wave >= maxWaves && pendingWaveToSpawn == 0) {
                victoryReached = true
                score += 500
            } else if (pendingWaveToSpawn == 0) {
                pendingWaveToSpawn = wave + 1
                waveIntermissionTimer = 2.6f
                showBanner("Wave $wave Cleared! Preparing Wave $pendingWaveToSpawn…", 2.4f)
            } else {
                waveIntermissionTimer -= dt
                if (waveIntermissionTimer <= 0f) {
                    wave = pendingWaveToSpawn
                    pendingWaveToSpawn = 0
                    spawnWave(wave)
                    waveStarted = wave
                    val label = if (wave == 5) "BOSS WAVE: Rex of the Valley!" else "Wave $wave — Hold the Line!"
                    showBanner(label, 3.2f)
                }
            }
        }

        return SimFeedback(
            sfx = sfx,
            hitHaptic = hitHaptic,
            screenShakeImpulse = shake,
            waveStarted = waveStarted,
            victoryReached = victoryReached,
            defeatReached = defeatReached,
        )
    }

    private fun movePlayerWithCollision(dx: Float, dz: Float) {
        var nx = (playerX + dx).coerceIn(-arenaRadius, arenaRadius)
        var nz = (playerZ + dz).coerceIn(-arenaRadius, arenaRadius)
        for (prop in worldProps) {
            if (prop.collisionRadius <= 0f) continue
            val pdx = nx - prop.x
            val pdz = nz - prop.z
            val d = sqrt(pdx * pdx + pdz * pdz)
            val minD = prop.collisionRadius + 0.55f
            if (d < minD && d > 0.001f) {
                nx = prop.x + (pdx / d) * minD
                nz = prop.z + (pdz / d) * minD
            }
        }
        playerX = nx
        playerZ = nz
    }

    private fun cameraRelativeDir(jx: Float, jy: Float): Pair<Float, Float> {
        // Camera sits behind player along -sin(yaw), -cos(yaw); forward on screen (jy < 0) moves +forward
        val fwdX = sin(cameraYawRad)
        val fwdZ = cos(cameraYawRad)
        val rightX = -cos(cameraYawRad)
        val rightZ = sin(cameraYawRad)
        val wx = rightX * jx + fwdX * (-jy)
        val wz = rightZ * jx + fwdZ * (-jy)
        val len = sqrt(wx * wx + wz * wz).coerceAtLeast(0.001f)
        return (wx / len) to (wz / len)
    }

    private fun addPopup(
        text: String,
        wx: Float,
        wy: Float,
        wz: Float,
        isHeal: Boolean = false,
        isCrit: Boolean = false,
        isGold: Boolean = false,
    ) {
        val projected = projectionCallback?.invoke(wx, wy, wz) ?: (0.5f to 0.42f)
        popups += FloatingPopup(
            id = nextPopupId++,
            text = text,
            screenXFraction = projected.first.coerceIn(0.12f, 0.88f),
            screenYFraction = projected.second.coerceIn(0.12f, 0.78f),
            isHeal = isHeal,
            isCrit = isCrit,
            isGold = isGold,
        )
    }

    fun showBanner(msg: String, durationSec: Float = 2.5f) {
        bannerMessage = msg
        bannerTimer = durationSec
    }

    fun activeBoss(): MonsterEntity? = monsters.firstOrNull { it.kind.isBoss && !it.isDead }

    fun aliveMonsterCount(): Int = monsters.count { !it.isDead }

    private fun distXZ(ax: Float, az: Float, bx: Float, bz: Float): Float {
        val dx = ax - bx
        val dz = az - bz
        return sqrt(dx * dx + dz * dz)
    }

    private fun lerpAngle(a: Float, b: Float, t: Float): Float {
        var diff = (b - a) % (2f * PI.toFloat())
        if (diff > PI) diff -= 2f * PI.toFloat()
        if (diff < -PI) diff += 2f * PI.toFloat()
        return a + diff * t
    }
}
