package com.example.game.model

enum class HeroClass(
    val displayName: String,
    val title: String,
    val modelAsset: String,
    val baseHp: Float,
    val baseDamage: Float,
    val moveSpeed: Float,
    val attackRange: Float,
    val skillName: String,
    val skillCooldownSec: Float,
    val description: String,
) {
    VALERIA(
        displayName = "Valeria",
        title = "Crown Shieldmaiden",
        modelAsset = "models/heroes/hero_valeria.glb",
        baseHp = 140f,
        baseDamage = 28f,
        moveSpeed = 6.2f,
        attackRange = 2.8f,
        skillName = "Sunfire Cleave",
        skillCooldownSec = 6.5f,
        description = "High vitality, sweeping sword arcs, and heavy stagger.",
    ),
    LYRA(
        displayName = "Lyra",
        title = "Arcane Warden",
        modelAsset = "models/heroes/hero_lyra.glb",
        baseHp = 110f,
        baseDamage = 34f,
        moveSpeed = 6.7f,
        attackRange = 3.4f,
        skillName = "Aether Nova",
        skillCooldownSec = 5.0f,
        description = "Devastating arcane bursts with rapid skill recovery.",
    ),
    KAELEN(
        displayName = "Kaelen",
        title = "Valley Pathfinder",
        modelAsset = "models/heroes/hero_kaelen.glb",
        baseHp = 120f,
        baseDamage = 26f,
        moveSpeed = 7.2f,
        attackRange = 2.6f,
        skillName = "Tempest Surge",
        skillCooldownSec = 5.5f,
        description = "Fastest footwork, relentless strikes, and agile dodge rolls.",
    ),
}

enum class MonsterKind(
    val displayName: String,
    val modelAsset: String,
    val targetHeightMeters: Float,
    val maxHp: Float,
    val attackDamage: Float,
    val moveSpeed: Float,
    val attackRange: Float,
    val attackCooldownSec: Float,
    val goldReward: Int,
    val scoreReward: Int,
    val isBoss: Boolean = false,
) {
    SPIDER(
        displayName = "Thorn Spider",
        modelAsset = "models/monsters/spider.glb",
        targetHeightMeters = 1.05f,
        maxHp = 52f,
        attackDamage = 10f,
        moveSpeed = 4.6f,
        attackRange = 1.7f,
        attackCooldownSec = 1.4f,
        goldReward = 14,
        scoreReward = 100,
    ),
    SKELETON(
        displayName = "Risen Sentinel",
        modelAsset = "models/monsters/skeleton.glb",
        targetHeightMeters = 1.85f,
        maxHp = 75f,
        attackDamage = 14f,
        moveSpeed = 3.8f,
        attackRange = 2.0f,
        attackCooldownSec = 1.6f,
        goldReward = 20,
        scoreReward = 150,
    ),
    SNAKE(
        displayName = "Venomfang",
        modelAsset = "models/monsters/snake.glb",
        targetHeightMeters = 1.0f,
        maxHp = 48f,
        attackDamage = 12f,
        moveSpeed = 4.9f,
        attackRange = 1.8f,
        attackCooldownSec = 1.3f,
        goldReward = 16,
        scoreReward = 120,
    ),
    GHOST(
        displayName = "Dusk Wraith",
        modelAsset = "models/monsters/ghost.glb",
        targetHeightMeters = 1.9f,
        maxHp = 85f,
        attackDamage = 17f,
        moveSpeed = 4.4f,
        attackRange = 2.2f,
        attackCooldownSec = 1.5f,
        goldReward = 24,
        scoreReward = 200,
    ),
    PUMPKINHEAD(
        displayName = "Hollow Brute",
        modelAsset = "models/monsters/pumpkinhead.glb",
        targetHeightMeters = 2.25f,
        maxHp = 135f,
        attackDamage = 22f,
        moveSpeed = 3.3f,
        attackRange = 2.3f,
        attackCooldownSec = 2.0f,
        goldReward = 35,
        scoreReward = 280,
    ),
    RAPTOR(
        displayName = "Shadow Stalker",
        modelAsset = "models/monsters/raptor.glb",
        targetHeightMeters = 1.75f,
        maxHp = 105f,
        attackDamage = 19f,
        moveSpeed = 5.4f,
        attackRange = 2.1f,
        attackCooldownSec = 1.25f,
        goldReward = 30,
        scoreReward = 240,
    ),
    TREX_BOSS(
        displayName = "Rex of the Shattered Valley",
        modelAsset = "models/monsters/trex.glb",
        targetHeightMeters = 4.4f,
        maxHp = 520f,
        attackDamage = 32f,
        moveSpeed = 3.9f,
        attackRange = 3.6f,
        attackCooldownSec = 2.1f,
        goldReward = 180,
        scoreReward = 1500,
        isBoss = true,
    ),
}

enum class QualityPreset(val label: String) {
    AUTO("Auto (Adaptive)"),
    PERFORMANCE("Performance"),
    BALANCED("Balanced"),
    HIGH("High"),
}

enum class FpsTarget(val label: String, val fps: Int) {
    AUTO("Auto (30-60)", 60),
    FPS_30("30 FPS (Saver)", 30),
    FPS_45("45 FPS", 45),
    FPS_60("60 FPS", 60),
}

enum class GameScreenState {
    TITLE,
    PLAYING,
    PAUSED,
    FORGE,
    SETTINGS,
    CREDITS,
    VICTORY,
    DEFEAT,
}

enum class AnimState {
    IDLE,
    RUN,
    ATTACK,
    ROLL,
    HIT,
    DEATH,
}

data class GameSettings(
    val qualityPreset: QualityPreset = QualityPreset.AUTO,
    val fpsTarget: FpsTarget = FpsTarget.AUTO,
    val dynamicResolutionEnabled: Boolean = true,
    val dynamicFpsEnabled: Boolean = true,
    val showPerfHud: Boolean = true,
    val masterVolume: Float = 0.8f,
    val hapticsEnabled: Boolean = true,
    val cameraSensitivity: Float = 1.0f,
)

data class PerformanceStats(
    val currentFps: Int = 60,
    val avgFrameTimeMs: Float = 16.6f,
    val resolutionScale: Float = 1.0f,
    val targetFps: Int = 60,
    val shadowsEnabled: Boolean = true,
    val antiAliasingEnabled: Boolean = true,
    val maxActiveMonsters: Int = 10,
    val ramUsedMb: Int = 0,
    val deviceTotalRamMb: Int = 4096,
    val tierLabel: String = "Balanced",
)

data class UpgradeState(
    val bladeLevel: Int = 0,
    val vitalityLevel: Int = 0,
    val swiftnessLevel: Int = 0,
    val arcaneLevel: Int = 0,
) {
    fun nextBladeCost(): Int = 35 + bladeLevel * 30
    fun nextVitalityCost(): Int = 30 + vitalityLevel * 25
    fun nextSwiftnessCost(): Int = 30 + swiftnessLevel * 25
    fun nextArcaneCost(): Int = 40 + arcaneLevel * 35

    fun damageMultiplier(): Float = 1f + bladeLevel * 0.22f
    fun bonusHp(): Float = vitalityLevel * 25f
    fun speedMultiplier(): Float = 1f + swiftnessLevel * 0.08f
    fun cooldownMultiplier(): Float = (1f - arcaneLevel * 0.10f).coerceAtLeast(0.5f)
}

data class FloatingPopup(
    val id: Long,
    val text: String,
    val screenXFraction: Float,
    val screenYFraction: Float,
    val isHeal: Boolean = false,
    val isCrit: Boolean = false,
    val isGold: Boolean = false,
    val ageSec: Float = 0f,
)

data class GameHudState(
    val screen: GameScreenState = GameScreenState.TITLE,
    val selectedHero: HeroClass = HeroClass.VALERIA,
    val hp: Float = 140f,
    val maxHp: Float = 140f,
    val stamina: Float = 100f,
    val maxStamina: Float = 100f,
    val skillCooldownRemaining: Float = 0f,
    val skillCooldownTotal: Float = 6.5f,
    val wave: Int = 1,
    val maxWaves: Int = 5,
    val enemiesRemaining: Int = 0,
    val totalKills: Int = 0,
    val gold: Int = 0,
    val shardsCollected: Int = 0,
    val score: Int = 0,
    val bestScore: Int = 0,
    val bestWave: Int = 0,
    val nearCampfire: Boolean = false,
    val nearShrine: Boolean = false,
    val shrineBuffSeconds: Float = 0f,
    val bossName: String? = null,
    val bossHpFraction: Float = 0f,
    val bannerMessage: String? = null,
    val upgrades: UpgradeState = UpgradeState(),
    val popups: List<FloatingPopup> = emptyList(),
    val perf: PerformanceStats = PerformanceStats(),
    val isWorldLoading: Boolean = true,
)
