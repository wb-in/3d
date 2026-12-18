package com.example.game.ui

import android.app.Application
import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.SurfaceView
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.game.audio.SfxType
import com.example.game.audio.SoundEngine
import com.example.game.data.SettingsRepository
import com.example.game.model.GameHudState
import com.example.game.model.GameScreenState
import com.example.game.model.GameSettings
import com.example.game.model.HeroClass
import com.example.game.perf.PerformanceGovernor
import com.example.game.render.FilamentEngineController
import com.example.game.world.SimFeedback
import com.example.game.world.TerrainHeightSampler
import com.example.game.world.WorldSimulation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class GameViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = SettingsRepository(app)
    private val soundEngine = SoundEngine(app)
    private val governor = PerformanceGovernor(app)
    private val terrain = TerrainHeightSampler.fromGlbAsset(app.assets)
    private val simulation = WorldSimulation(terrain)

    private var bestScore = 0
    private var bestWave = 0
    private var screenBeforeOverlay = GameScreenState.TITLE
    private var hudSyncTimer = 0f

    private val _settings = MutableStateFlow(GameSettings())
    val settings: StateFlow<GameSettings> = _settings.asStateFlow()

    private val _hud = MutableStateFlow(
        GameHudState(
            screen = GameScreenState.TITLE,
            selectedHero = HeroClass.VALERIA,
            perf = governor.stats,
            isWorldLoading = true,
        ),
    )
    val hud: StateFlow<GameHudState> = _hud.asStateFlow()

    private var engineController: FilamentEngineController? = null

    private val vibrator: Vibrator? by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = app.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            app.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    init {
        soundEngine.initialize()
        viewModelScope.launch {
            val rec = repo.recordsFlow.first()
            bestScore = rec.bestScore
            bestWave = rec.bestWave
            _settings.value = rec.settings
            soundEngine.setMasterVolume(rec.settings.masterVolume)
            governor.applySettings(rec.settings)
            simulation.startNewRun(rec.preferredHero)
            engineController?.updateSettings(rec.settings)
            publishHudSnapshot(force = true)
        }
    }

    fun attachSurfaceView(sv: SurfaceView) {
        if (engineController == null) {
            engineController = FilamentEngineController(
                context = getApplication(),
                simulation = simulation,
                governor = governor,
                onStepFrame = { dt -> onFrameStep(dt) },
                onWorldReady = {
                    _hud.value = _hud.value.copy(isWorldLoading = false)
                },
            ).also { ctrl ->
                ctrl.updateSettings(_settings.value)
            }
        }
        engineController?.attachToSurfaceView(sv)
    }

    private fun onFrameStep(dt: Float) {
        val currentScreen = _hud.value.screen
        if (currentScreen == GameScreenState.TITLE) {
            // Gentle showcase orbit camera on Title screen
            simulation.cameraYawRad += dt * 0.22f
            hudSyncTimer += dt
            if (hudSyncTimer >= 0.25f) {
                hudSyncTimer = 0f
                publishHudSnapshot(force = true)
            }
            return
        }
        if (currentScreen != GameScreenState.PLAYING) return

        val feedback = simulation.step(dt)
        processFeedback(feedback)

        hudSyncTimer += dt
        if (hudSyncTimer >= 0.05f) {
            hudSyncTimer = 0f
            publishHudSnapshot(force = false)
        }
    }

    private fun processFeedback(fb: SimFeedback) {
        fb.sfx.forEach { soundEngine.play(it) }
        if (fb.screenShakeImpulse > 0f) {
            engineController?.addScreenShake(fb.screenShakeImpulse)
        }
        if (fb.hitHaptic) {
            triggerHaptic(22L)
        }
        fb.waveStarted?.let { wave ->
            soundEngine.startAmbient(night = wave >= 4)
        }
        if (fb.victoryReached) {
            recordResult()
            soundEngine.play(SfxType.PICKUP, rate = 1.15f)
            _hud.value = buildSnapshot(GameScreenState.VICTORY)
        } else if (fb.defeatReached) {
            recordResult()
            _hud.value = buildSnapshot(GameScreenState.DEFEAT)
        }
    }

    private fun recordResult() {
        val score = simulation.score
        val wave = simulation.wave
        if (score > bestScore) bestScore = score
        if (wave > bestWave) bestWave = wave
        viewModelScope.launch {
            repo.recordRunResult(score, wave)
        }
    }

    fun selectHero(hero: HeroClass) {
        soundEngine.play(SfxType.UI_CLICK)
        simulation.startNewRun(hero)
        viewModelScope.launch { repo.savePreferredHero(hero) }
        publishHudSnapshot(force = true)
    }

    fun startNewGame() {
        soundEngine.play(SfxType.UI_CLICK)
        soundEngine.startAmbient(night = false)
        simulation.startNewRun(_hud.value.selectedHero)
        _hud.value = buildSnapshot(GameScreenState.PLAYING)
    }

    fun pauseGame() {
        if (_hud.value.screen == GameScreenState.PLAYING) {
            soundEngine.play(SfxType.UI_CLICK)
            simulation.setJoystickInput(0f, 0f)
            _hud.value = buildSnapshot(GameScreenState.PAUSED)
        }
    }

    fun resumeGame() {
        soundEngine.play(SfxType.UI_CLICK)
        _hud.value = buildSnapshot(GameScreenState.PLAYING)
    }

    fun openForge() {
        soundEngine.play(SfxType.UI_CLICK)
        simulation.setJoystickInput(0f, 0f)
        screenBeforeOverlay = _hud.value.screen
        _hud.value = buildSnapshot(GameScreenState.FORGE)
    }

    fun openSettings() {
        soundEngine.play(SfxType.UI_CLICK)
        simulation.setJoystickInput(0f, 0f)
        screenBeforeOverlay = _hud.value.screen
        _hud.value = buildSnapshot(GameScreenState.SETTINGS)
    }

    fun openCredits() {
        soundEngine.play(SfxType.UI_CLICK)
        screenBeforeOverlay = _hud.value.screen
        _hud.value = buildSnapshot(GameScreenState.CREDITS)
    }

    fun returnFromOverlay() {
        soundEngine.play(SfxType.UI_CLICK)
        val dest = when (screenBeforeOverlay) {
            GameScreenState.PLAYING -> GameScreenState.PLAYING
            GameScreenState.PAUSED -> GameScreenState.PAUSED
            else -> GameScreenState.TITLE
        }
        _hud.value = buildSnapshot(dest)
    }

    fun returnToTitle() {
        soundEngine.play(SfxType.UI_CLICK)
        soundEngine.startAmbient(night = false)
        simulation.setJoystickInput(0f, 0f)
        _hud.value = buildSnapshot(GameScreenState.TITLE)
    }

    fun onJoystickMove(x: Float, y: Float) {
        simulation.setJoystickInput(x, y)
    }

    fun onCameraDrag(deltaX: Float, deltaY: Float) {
        val sens = 0.0045f * _settings.value.cameraSensitivity
        simulation.cameraYawRad -= deltaX * sens
        simulation.cameraPitchRad = (simulation.cameraPitchRad + deltaY * sens).coerceIn(0.20f, 1.02f)
    }

    fun onAttackPressed() {
        processFeedback(simulation.triggerAttack())
        publishHudSnapshot(force = true)
    }

    fun onRollPressed() {
        processFeedback(simulation.triggerRoll())
        publishHudSnapshot(force = true)
    }

    fun onSkillPressed() {
        processFeedback(simulation.triggerSkill())
        publishHudSnapshot(force = true)
    }

    fun purchaseUpgrade(slot: String) {
        if (simulation.purchaseUpgrade(slot)) {
            soundEngine.play(SfxType.BUILD)
            triggerHaptic(18L)
            publishHudSnapshot(force = true)
        }
    }

    fun updateSettings(newSettings: GameSettings) {
        _settings.value = newSettings
        soundEngine.setMasterVolume(newSettings.masterVolume)
        governor.applySettings(newSettings)
        engineController?.updateSettings(newSettings)
        viewModelScope.launch {
            repo.saveSettings(newSettings)
        }
        publishHudSnapshot(force = true)
    }

    fun handleBackPress(): Boolean {
        return when (_hud.value.screen) {
            GameScreenState.PLAYING -> {
                pauseGame()
                true
            }
            GameScreenState.PAUSED -> {
                resumeGame()
                true
            }
            GameScreenState.FORGE, GameScreenState.SETTINGS, GameScreenState.CREDITS -> {
                returnFromOverlay()
                true
            }
            GameScreenState.VICTORY, GameScreenState.DEFEAT -> {
                returnToTitle()
                true
            }
            GameScreenState.TITLE -> false
        }
    }

    fun onAppPaused() {
        if (_hud.value.screen == GameScreenState.PLAYING) {
            _hud.value = buildSnapshot(GameScreenState.PAUSED)
        }
        simulation.setJoystickInput(0f, 0f)
        soundEngine.onPause()
        engineController?.pauseRendering()
    }

    fun onAppResumed() {
        soundEngine.onResume()
        engineController?.resumeRendering()
    }

    private fun triggerHaptic(durationMs: Long) {
        if (!_settings.value.hapticsEnabled) return
        val vib = vibrator ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vib.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vib.vibrate(durationMs)
        }
    }

    private fun publishHudSnapshot(force: Boolean) {
        val current = _hud.value.screen
        if (!force && current != GameScreenState.PLAYING) return
        _hud.value = buildSnapshot(current)
    }

    private fun buildSnapshot(screen: GameScreenState): GameHudState {
        val boss = simulation.activeBoss()
        return GameHudState(
            screen = screen,
            selectedHero = simulation.heroClass,
            hp = simulation.hp,
            maxHp = simulation.maxHp,
            stamina = simulation.stamina,
            maxStamina = simulation.maxStamina,
            skillCooldownRemaining = simulation.skillCooldownRemaining,
            skillCooldownTotal = simulation.heroClass.skillCooldownSec * simulation.upgrades.cooldownMultiplier(),
            wave = simulation.wave,
            maxWaves = simulation.maxWaves,
            enemiesRemaining = simulation.aliveMonsterCount(),
            totalKills = simulation.totalKills,
            gold = simulation.gold,
            shardsCollected = simulation.shardsCollected,
            score = simulation.score,
            bestScore = bestScore,
            bestWave = bestWave,
            nearCampfire = simulation.nearCampfire,
            nearShrine = simulation.nearShrine,
            shrineBuffSeconds = simulation.shrineBuffSeconds,
            bossName = boss?.kind?.displayName,
            bossHpFraction = if (boss != null) (boss.hp / boss.maxHp).coerceIn(0f, 1f) else 0f,
            bannerMessage = simulation.bannerMessage,
            upgrades = simulation.upgrades,
            popups = simulation.popups.toList(),
            perf = governor.stats,
            isWorldLoading = _hud.value.isWorldLoading,
        )
    }

    override fun onCleared() {
        soundEngine.release()
        engineController?.destroy()
        engineController = null
        super.onCleared()
    }
}
