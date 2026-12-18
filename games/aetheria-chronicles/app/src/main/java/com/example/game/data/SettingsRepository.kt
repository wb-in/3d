package com.example.game.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.game.model.FpsTarget
import com.example.game.model.GameSettings
import com.example.game.model.HeroClass
import com.example.game.model.QualityPreset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.aetheriaDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "aetheria_settings"
)

data class PersistentRecords(
    val settings: GameSettings = GameSettings(),
    val bestScore: Int = 0,
    val bestWave: Int = 0,
    val preferredHero: HeroClass = HeroClass.VALERIA,
)

class SettingsRepository(private val context: Context) {
    private object Keys {
        val QUALITY = stringPreferencesKey("quality_preset")
        val FPS_TARGET = stringPreferencesKey("fps_target")
        val DYNAMIC_RES = booleanPreferencesKey("dynamic_res")
        val DYNAMIC_FPS = booleanPreferencesKey("dynamic_fps")
        val SHOW_PERF = booleanPreferencesKey("show_perf")
        val VOLUME = floatPreferencesKey("master_volume")
        val HAPTICS = booleanPreferencesKey("haptics")
        val SENSITIVITY = floatPreferencesKey("camera_sensitivity")
        val BEST_SCORE = intPreferencesKey("best_score")
        val BEST_WAVE = intPreferencesKey("best_wave")
        val PREFERRED_HERO = stringPreferencesKey("preferred_hero")
    }

    val recordsFlow: Flow<PersistentRecords> = context.aetheriaDataStore.data.map { prefs ->
        val quality = prefs[Keys.QUALITY]?.let {
            runCatching { QualityPreset.valueOf(it) }.getOrNull()
        } ?: QualityPreset.AUTO

        val fpsTarget = prefs[Keys.FPS_TARGET]?.let {
            runCatching { FpsTarget.valueOf(it) }.getOrNull()
        } ?: FpsTarget.AUTO

        val hero = prefs[Keys.PREFERRED_HERO]?.let {
            runCatching { HeroClass.valueOf(it) }.getOrNull()
        } ?: HeroClass.VALERIA

        PersistentRecords(
            settings = GameSettings(
                qualityPreset = quality,
                fpsTarget = fpsTarget,
                dynamicResolutionEnabled = prefs[Keys.DYNAMIC_RES] ?: true,
                dynamicFpsEnabled = prefs[Keys.DYNAMIC_FPS] ?: true,
                showPerfHud = prefs[Keys.SHOW_PERF] ?: true,
                masterVolume = prefs[Keys.VOLUME] ?: 0.8f,
                hapticsEnabled = prefs[Keys.HAPTICS] ?: true,
                cameraSensitivity = prefs[Keys.SENSITIVITY] ?: 1.0f,
            ),
            bestScore = prefs[Keys.BEST_SCORE] ?: 0,
            bestWave = prefs[Keys.BEST_WAVE] ?: 0,
            preferredHero = hero,
        )
    }

    suspend fun saveSettings(settings: GameSettings) {
        context.aetheriaDataStore.edit { prefs ->
            prefs[Keys.QUALITY] = settings.qualityPreset.name
            prefs[Keys.FPS_TARGET] = settings.fpsTarget.name
            prefs[Keys.DYNAMIC_RES] = settings.dynamicResolutionEnabled
            prefs[Keys.DYNAMIC_FPS] = settings.dynamicFpsEnabled
            prefs[Keys.SHOW_PERF] = settings.showPerfHud
            prefs[Keys.VOLUME] = settings.masterVolume
            prefs[Keys.HAPTICS] = settings.hapticsEnabled
            prefs[Keys.SENSITIVITY] = settings.cameraSensitivity
        }
    }

    suspend fun savePreferredHero(hero: HeroClass) {
        context.aetheriaDataStore.edit { prefs ->
            prefs[Keys.PREFERRED_HERO] = hero.name
        }
    }

    suspend fun recordRunResult(score: Int, wave: Int) {
        context.aetheriaDataStore.edit { prefs ->
            val prevScore = prefs[Keys.BEST_SCORE] ?: 0
            val prevWave = prefs[Keys.BEST_WAVE] ?: 0
            if (score > prevScore) prefs[Keys.BEST_SCORE] = score
            if (wave > prevWave) prefs[Keys.BEST_WAVE] = wave
        }
    }
}
