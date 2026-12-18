package com.example.game.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool

enum class SfxType(val assetPath: String) {
    SWORD("audio/sfx_sword.ogg"),
    HIT("audio/sfx_hit.ogg"),
    PICKUP("audio/sfx_pickup.ogg"),
    FOOTSTEP("audio/sfx_footstep.ogg"),
    CAMPFIRE("audio/sfx_campfire.ogg"),
    UI_CLICK("audio/sfx_ui_click.ogg"),
    BUILD("audio/sfx_build.ogg"),
    SPLASH("audio/sfx_splash.ogg"),
    MINE("audio/sfx_mine.ogg"),
}

class SoundEngine(private val context: Context) {

    private var soundPool: SoundPool? = null
    private val loadedIds = mutableMapOf<SfxType, Int>()
    private var ambientPlayer: MediaPlayer? = null
    private var currentAmbientNight = false
    private var masterVolume: Float = 0.8f
    private var isPaused = false

    fun initialize() {
        if (soundPool != null) return
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        val pool = SoundPool.Builder()
            .setMaxStreams(8)
            .setAudioAttributes(attrs)
            .build()

        SfxType.entries.forEach { sfx ->
            runCatching {
                context.assets.openFd(sfx.assetPath).use { fd ->
                    val id = pool.load(fd, 1)
                    loadedIds[sfx] = id
                }
            }
        }
        soundPool = pool
        startAmbient(night = false)
    }

    fun setMasterVolume(volume: Float) {
        masterVolume = volume.coerceIn(0f, 1f)
        val ambVol = masterVolume * 0.35f
        runCatching { ambientPlayer?.setVolume(ambVol, ambVol) }
    }

    fun play(sfx: SfxType, rate: Float = 1f, volumeScale: Float = 1f) {
        if (isPaused || masterVolume <= 0.01f) return
        val id = loadedIds[sfx] ?: return
        val vol = (masterVolume * volumeScale).coerceIn(0f, 1f)
        soundPool?.play(id, vol, vol, 1, 0, rate.coerceIn(0.75f, 1.35f))
    }

    fun startAmbient(night: Boolean) {
        if (ambientPlayer != null && currentAmbientNight == night) return
        currentAmbientNight = night
        runCatching {
            ambientPlayer?.stop()
            ambientPlayer?.release()
            ambientPlayer = null

            val assetPath = if (night) "audio/ambient_night.ogg" else "audio/ambient_forest.ogg"
            val mp = MediaPlayer()
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build()
            mp.setAudioAttributes(attrs)
            context.assets.openFd(assetPath).use { fd ->
                mp.setDataSource(fd.fileDescriptor, fd.startOffset, fd.length)
            }
            mp.isLooping = true
            val ambVol = masterVolume * 0.35f
            mp.setVolume(ambVol, ambVol)
            mp.prepare()
            if (!isPaused) mp.start()
            ambientPlayer = mp
        }
    }

    fun onPause() {
        isPaused = true
        runCatching {
            if (ambientPlayer?.isPlaying == true) ambientPlayer?.pause()
        }
        soundPool?.autoPause()
    }

    fun onResume() {
        isPaused = false
        runCatching {
            ambientPlayer?.start()
        }
        soundPool?.autoResume()
    }

    fun release() {
        runCatching {
            ambientPlayer?.stop()
            ambientPlayer?.release()
            ambientPlayer = null
        }
        soundPool?.release()
        soundPool = null
        loadedIds.clear()
    }
}
