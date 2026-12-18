package com.example.game.ui

import android.view.SurfaceView
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.game.model.GameScreenState

@Composable
fun AetheriaGameRoot(viewModel: GameViewModel) {
    val hud by viewModel.hud.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> viewModel.onAppPaused()
                Lifecycle.Event.ON_RESUME -> viewModel.onAppResumed()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    BackHandler(enabled = hud.screen != GameScreenState.TITLE) {
        viewModel.handleBackPress()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Native Filament 3D SurfaceView
        AndroidView(
            factory = { ctx ->
                SurfaceView(ctx).also { sv ->
                    viewModel.attachSurfaceView(sv)
                }
            },
            modifier = Modifier.fillMaxSize(),
        )

        when (hud.screen) {
            GameScreenState.TITLE -> TitleScreen(
                hud = hud,
                onSelectHero = viewModel::selectHero,
                onStartGame = viewModel::startNewGame,
                onOpenSettings = viewModel::openSettings,
                onOpenCredits = viewModel::openCredits,
            )

            GameScreenState.PLAYING -> GameHudOverlay(
                hud = hud,
                settings = settings,
                onJoystickMove = viewModel::onJoystickMove,
                onCameraDrag = viewModel::onCameraDrag,
                onAttack = viewModel::onAttackPressed,
                onRoll = viewModel::onRollPressed,
                onSkill = viewModel::onSkillPressed,
                onPause = viewModel::pauseGame,
                onOpenForge = viewModel::openForge,
            )

            GameScreenState.PAUSED -> {
                GameHudOverlay(
                    hud = hud,
                    settings = settings,
                    onJoystickMove = { _, _ -> },
                    onCameraDrag = { _, _ -> },
                    onAttack = {},
                    onRoll = {},
                    onSkill = {},
                    onPause = {},
                    onOpenForge = {},
                )
                PauseModal(
                    hud = hud,
                    onResume = viewModel::resumeGame,
                    onRestart = viewModel::startNewGame,
                    onOpenSettings = viewModel::openSettings,
                    onQuitToTitle = viewModel::returnToTitle,
                )
            }

            GameScreenState.FORGE -> ForgeModal(
                hud = hud,
                onUpgrade = viewModel::purchaseUpgrade,
                onClose = viewModel::returnFromOverlay,
            )

            GameScreenState.SETTINGS -> SettingsModal(
                settings = settings,
                hud = hud,
                onUpdate = viewModel::updateSettings,
                onClose = viewModel::returnFromOverlay,
            )

            GameScreenState.CREDITS -> CreditsModal(
                onClose = viewModel::returnFromOverlay,
            )

            GameScreenState.VICTORY -> RunResultModal(
                isVictory = true,
                hud = hud,
                onPlayAgain = viewModel::startNewGame,
                onReturnTitle = viewModel::returnToTitle,
            )

            GameScreenState.DEFEAT -> RunResultModal(
                isVictory = false,
                hud = hud,
                onPlayAgain = viewModel::startNewGame,
                onReturnTitle = viewModel::returnToTitle,
            )
        }
    }
}
