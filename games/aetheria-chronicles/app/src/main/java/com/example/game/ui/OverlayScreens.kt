package com.example.game.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.game.model.FpsTarget
import com.example.game.model.GameHudState
import com.example.game.model.GameSettings
import com.example.game.model.QualityPreset
import com.example.ui.theme.AetherCyan
import com.example.ui.theme.CrimsonDanger
import com.example.ui.theme.CrownGold
import com.example.ui.theme.EmeraldVitality
import com.example.ui.theme.MistMuted
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SlateBorder

@Composable
private fun ModalCardWrapper(
    title: String,
    onClose: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid.copy(alpha = 0.78f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(18.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = ObsidianSurface,
            border = BorderStroke(1.5.dp, SlateBorder),
            tonalElevation = 6.dp,
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = CrownGold,
                    )
                    if (onClose != null) {
                        IconButton(
                            onClick = onClose,
                            modifier = Modifier.testTag("modal_close_button"),
                        ) {
                            Icon(Icons.Filled.Close, contentDescription = "Close")
                        }
                    }
                }
                content()
            }
        }
    }
}

@Composable
fun PauseModal(
    hud: GameHudState,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onOpenSettings: () -> Unit,
    onQuitToTitle: () -> Unit,
) {
    ModalCardWrapper(title = "PAUSED", onClose = onResume) {
        Text(
            text = "Wave ${hud.wave}/${hud.maxWaves} · Score ${hud.score} · Gold ${hud.gold}g",
            style = MaterialTheme.typography.bodyLarge,
            color = MistMuted,
        )
        Button(
            onClick = onResume,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("pause_resume_button"),
            colors = ButtonDefaults.buttonColors(containerColor = CrownGold, contentColor = ObsidianVoid),
        ) {
            Text("Resume Battle", fontWeight = FontWeight.Bold)
        }
        OutlinedButton(
            onClick = onOpenSettings,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
        ) {
            Text("Engine & Performance Settings")
        }
        OutlinedButton(
            onClick = onRestart,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
        ) {
            Text("Restart Run")
        }
        OutlinedButton(
            onClick = onQuitToTitle,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
        ) {
            Text("Return to Title")
        }
    }
}

@Composable
fun ForgeModal(
    hud: GameHudState,
    onUpgrade: (String) -> Unit,
    onClose: () -> Unit,
) {
    ModalCardWrapper(title = "SANCTUARY FORGE", onClose = onClose) {
        Text(
            text = "Available Gold: ${hud.gold}g",
            style = MaterialTheme.typography.titleMedium,
            color = CrownGold,
        )

        UpgradeRow(
            name = "Tempered Blade",
            level = hud.upgrades.bladeLevel,
            effect = "+22% Strike & Skill Damage",
            cost = hud.upgrades.nextBladeCost(),
            canAfford = hud.gold >= hud.upgrades.nextBladeCost(),
            onBuy = { onUpgrade("blade") },
            testTag = "upgrade_blade_button",
        )
        UpgradeRow(
            name = "Aether Vitality",
            level = hud.upgrades.vitalityLevel,
            effect = "+25 Max HP & Instant Heal",
            cost = hud.upgrades.nextVitalityCost(),
            canAfford = hud.gold >= hud.upgrades.nextVitalityCost(),
            onBuy = { onUpgrade("vitality") },
            testTag = "upgrade_vitality_button",
        )
        UpgradeRow(
            name = "Windrunner Boots",
            level = hud.upgrades.swiftnessLevel,
            effect = "+8% Move & Dodge Speed",
            cost = hud.upgrades.nextSwiftnessCost(),
            canAfford = hud.gold >= hud.upgrades.nextSwiftnessCost(),
            onBuy = { onUpgrade("swiftness") },
            testTag = "upgrade_swiftness_button",
        )
        UpgradeRow(
            name = "Chrono Shard",
            level = hud.upgrades.arcaneLevel,
            effect = "-10% Skill Cooldown",
            cost = hud.upgrades.nextArcaneCost(),
            canAfford = hud.gold >= hud.upgrades.nextArcaneCost(),
            onBuy = { onUpgrade("arcane") },
            testTag = "upgrade_arcane_button",
        )
    }
}

@Composable
private fun UpgradeRow(
    name: String,
    level: Int,
    effect: String,
    cost: Int,
    canAfford: Boolean,
    onBuy: () -> Unit,
    testTag: String,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = ObsidianCard,
        border = BorderStroke(1.dp, SlateBorder),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("$name (Lv.$level)", style = MaterialTheme.typography.titleMedium, color = AetherCyan)
                Text(effect, style = MaterialTheme.typography.bodyMedium, color = MistMuted)
            }
            Button(
                onClick = onBuy,
                enabled = canAfford,
                modifier = Modifier
                    .height(48.dp)
                    .testTag(testTag),
                colors = ButtonDefaults.buttonColors(containerColor = CrownGold, contentColor = ObsidianVoid),
            ) {
                Text("${cost}g", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsModal(
    settings: GameSettings,
    hud: GameHudState,
    onUpdate: (GameSettings) -> Unit,
    onClose: () -> Unit,
) {
    ModalCardWrapper(title = "ENGINE & CONTROLS", onClose = onClose) {
        Text(
            text = "Device RAM: ${hud.perf.deviceTotalRamMb} MB · Active Res ${(hud.perf.resolutionScale * 100).toInt()}% · ${hud.perf.currentFps} FPS",
            style = MaterialTheme.typography.labelSmall,
            color = EmeraldVitality,
        )

        Text("Graphics Quality", style = MaterialTheme.typography.titleMedium)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            QualityPreset.entries.forEach { preset ->
                FilterChip(
                    selected = settings.qualityPreset == preset,
                    onClick = { onUpdate(settings.copy(qualityPreset = preset)) },
                    label = { Text(preset.label) },
                )
            }
        }

        Text("Target Frame Rate", style = MaterialTheme.typography.titleMedium)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FpsTarget.entries.forEach { target ->
                FilterChip(
                    selected = settings.fpsTarget == target,
                    onClick = { onUpdate(settings.copy(fpsTarget = target)) },
                    label = { Text(target.label) },
                )
            }
        }

        SettingSwitchRow(
            title = "Dynamic Resolution Scaling",
            subtitle = "Automatically scales GPU buffer to prevent frame drops",
            checked = settings.dynamicResolutionEnabled,
            onCheckedChange = { onUpdate(settings.copy(dynamicResolutionEnabled = it)) },
        )
        SettingSwitchRow(
            title = "Dynamic FPS Governor",
            subtitle = "Adapts frame pacing (30–60 FPS) to keep gameplay fluid",
            checked = settings.dynamicFpsEnabled,
            onCheckedChange = { onUpdate(settings.copy(dynamicFpsEnabled = it)) },
        )
        SettingSwitchRow(
            title = "Live Performance HUD",
            subtitle = "Show FPS, frame ms, resolution %, and RAM in battle",
            checked = settings.showPerfHud,
            onCheckedChange = { onUpdate(settings.copy(showPerfHud = it)) },
        )
        SettingSwitchRow(
            title = "Combat Haptics",
            subtitle = "Tactile vibration on strikes and heavy hits",
            checked = settings.hapticsEnabled,
            onCheckedChange = { onUpdate(settings.copy(hapticsEnabled = it)) },
        )

        Column {
            Text("Audio Volume (${(settings.masterVolume * 100).toInt()}%)", style = MaterialTheme.typography.titleMedium)
            Slider(
                value = settings.masterVolume,
                onValueChange = { onUpdate(settings.copy(masterVolume = it)) },
                valueRange = 0f..1f,
            )
        }

        Column {
            Text("Camera Sensitivity (${"%.1f".format(settings.cameraSensitivity)}x)", style = MaterialTheme.typography.titleMedium)
            Slider(
                value = settings.cameraSensitivity,
                onValueChange = { onUpdate(settings.copy(cameraSensitivity = it)) },
                valueRange = 0.5f..2.0f,
            )
        }

        Button(
            onClick = onClose,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            colors = ButtonDefaults.buttonColors(containerColor = CrownGold, contentColor = ObsidianVoid),
        ) {
            Text("Apply & Close", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MistMuted)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
fun CreditsModal(onClose: () -> Unit) {
    ModalCardWrapper(title = "CREDITS & LICENSES", onClose = onClose) {
        Text(
            text = "Aetheria 3D: Shattered Crown\nCreated by Tamal Mitra · MIT License",
            style = MaterialTheme.typography.titleMedium,
            color = AetherCyan,
        )
        HorizontalDivider(color = SlateBorder)
        Text(
            text = "• 3D Rendering Engine: Google Filament (Apache 2.0)\n" +
                "• World & Village Props: Aetheria LowPoly World Props GLB\n" +
                "• Heroes: Quaternius Modular Pack (CC0 via poly.pizza)\n" +
                "• Monsters & Bosses: Quaternius Bestiary & Animals (CC0)\n" +
                "• Skeleton, Ghost, Pumpkinhead & Owl: Vuena (CC0 1.0)\n" +
                "• Sound Effects & Ambient Loops: Freesound / Openverse (CC0 1.0)\n" +
                "• Typography: Cinzel, Plus Jakarta Sans, JetBrains Mono (OFL)",
            style = MaterialTheme.typography.bodyMedium,
            color = MistMuted,
        )
        Button(
            onClick = onClose,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            colors = ButtonDefaults.buttonColors(containerColor = CrownGold, contentColor = ObsidianVoid),
        ) {
            Text("Back", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun RunResultModal(
    isVictory: Boolean,
    hud: GameHudState,
    onPlayAgain: () -> Unit,
    onReturnTitle: () -> Unit,
) {
    ModalCardWrapper(title = if (isVictory) "CROWN RESTORED" else "FALLEN IN AETHERIA") {
        Text(
            text = if (isVictory) {
                "You vanquished the Apex Rex and secured the Sanctuary Valley!"
            } else {
                "The valley fell on Wave ${hud.wave}. Rise again, champion."
            },
            style = MaterialTheme.typography.bodyLarge,
            color = if (isVictory) EmeraldVitality else CrimsonDanger,
        )
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = ObsidianCard,
            border = BorderStroke(1.dp, SlateBorder),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text("Score: ${hud.score}", style = MaterialTheme.typography.titleMedium, color = CrownGold)
                Text("Best Score: ${hud.bestScore}", style = MaterialTheme.typography.bodyMedium, color = AetherCyan)
                Text("Monsters Defeated: ${hud.totalKills}", style = MaterialTheme.typography.bodyMedium)
                Text("Aether Shards Collected: ${hud.shardsCollected}", style = MaterialTheme.typography.bodyMedium)
            }
        }
        Spacer(Modifier.height(4.dp))
        Button(
            onClick = onPlayAgain,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("result_play_again_button"),
            colors = ButtonDefaults.buttonColors(containerColor = CrownGold, contentColor = ObsidianVoid),
        ) {
            Text("Play Again", fontWeight = FontWeight.Bold)
        }
        OutlinedButton(
            onClick = onReturnTitle,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
        ) {
            Text("Main Menu")
        }
    }
}
