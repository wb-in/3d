package com.example.game.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.SportsKabaddi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.model.GameHudState
import com.example.game.model.GameSettings
import com.example.ui.theme.AetherCyan
import com.example.ui.theme.AmberStamina
import com.example.ui.theme.CrimsonDanger
import com.example.ui.theme.CrownGold
import com.example.ui.theme.EmeraldVitality
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.VioletArcane
import kotlin.math.roundToInt
import kotlin.math.sqrt

@Composable
fun GameHudOverlay(
    hud: GameHudState,
    settings: GameSettings,
    onJoystickMove: (Float, Float) -> Unit,
    onCameraDrag: (Float, Float) -> Unit,
    onAttack: () -> Unit,
    onRoll: () -> Unit,
    onSkill: () -> Unit,
    onPause: () -> Unit,
    onOpenForge: () -> Unit,
) {
    BoxWithConstraints(
        modifier = Modifier.fillMaxSize(),
    ) {
        val screenW = constraints.maxWidth.toFloat()
        val screenH = constraints.maxHeight.toFloat()

        // Full-screen right-side camera drag gesture layer behind buttons
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        onCameraDrag(dragAmount.x, dragAmount.y)
                    }
                },
        )

        // World-space floating damage / heal / gold popups
        for (popup in hud.popups) {
            val px = (popup.screenXFraction * screenW).roundToInt()
            val py = (popup.screenYFraction * screenH).roundToInt()
            val color = when {
                popup.isHeal -> EmeraldVitality
                popup.isGold -> CrownGold
                popup.isCrit -> AetherCyan
                else -> ParchmentLight
            }
            Text(
                text = popup.text,
                color = color,
                fontWeight = FontWeight.ExtraBold,
                fontSize = if (popup.isCrit) 19.sp else 15.sp,
                modifier = Modifier.offset { IntOffset(px - 24, py - 16) },
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // TOP HUD CLUSTER
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                ) {
                    // Left: Hero HP & Stamina + Sanctuary buffs
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ObsidianSurface.copy(alpha = 0.82f),
                        border = BorderStroke(1.dp, SlateBorder),
                        modifier = Modifier.width(200.dp),
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = hud.selectedHero.displayName,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = CrownGold,
                                )
                                Text(
                                    text = "${hud.hp.roundToInt()}/${hud.maxHp.roundToInt()}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldVitality,
                                )
                            }
                            LinearProgressIndicator(
                                progress = { (hud.hp / hud.maxHp).coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = EmeraldVitality,
                                trackColor = ObsidianVoid,
                            )
                            LinearProgressIndicator(
                                progress = { (hud.stamina / hud.maxStamina).coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = AmberStamina,
                                trackColor = ObsidianVoid,
                            )
                            if (hud.nearCampfire || hud.shrineBuffSeconds > 0f) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    if (hud.nearCampfire) {
                                        Icon(
                                            Icons.Filled.LocalFireDepartment,
                                            contentDescription = "Campfire Healing",
                                            tint = AmberStamina,
                                            modifier = Modifier.size(14.dp),
                                        )
                                        Text(
                                            text = "Campfire +HP",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = AmberStamina,
                                        )
                                    }
                                    if (hud.shrineBuffSeconds > 0f) {
                                        Text(
                                            text = "Shrine ${hud.shrineBuffSeconds.roundToInt()}s",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = AetherCyan,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Right: Wave + Gold + Pause
                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = ObsidianSurface.copy(alpha = 0.85f),
                                border = BorderStroke(1.dp, SlateBorder),
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    horizontalAlignment = Alignment.End,
                                ) {
                                    Text(
                                        text = "WAVE ${hud.wave}/${hud.maxWaves}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = AetherCyan,
                                    )
                                    Text(
                                        text = "${hud.enemiesRemaining} foes · ${hud.gold}g",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CrownGold,
                                    )
                                }
                            }

                            FilledIconButton(
                                onClick = onPause,
                                modifier = Modifier.testTag("hud_pause_button"),
                                colors = IconButtonDefaults.filledIconButtonColors(
                                    containerColor = ObsidianCard.copy(alpha = 0.90f),
                                    contentColor = ParchmentLight,
                                ),
                            ) {
                                Icon(Icons.Filled.Pause, contentDescription = "Pause Game")
                            }
                        }

                        if (settings.showPerfHud) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = ObsidianVoid.copy(alpha = 0.72f),
                                border = BorderStroke(1.dp, SlateBorder.copy(alpha = 0.6f)),
                            ) {
                                val resPct = (hud.perf.resolutionScale * 100f).roundToInt()
                                Text(
                                    text = "${hud.perf.currentFps} FPS · ${"%.1f".format(hud.perf.avgFrameTimeMs)}ms · ${resPct}% Res · ${hud.perf.ramUsedMb}MB",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (hud.perf.currentFps >= 40) EmeraldVitality else AmberStamina,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                )
                            }
                        }
                    }
                }

                // Boss Bar
                hud.bossName?.let { bossTitle ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ObsidianSurface.copy(alpha = 0.88f),
                        border = BorderStroke(1.dp, CrimsonDanger.copy(alpha = 0.7f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = bossTitle.uppercase(),
                                style = MaterialTheme.typography.labelLarge,
                                color = CrimsonDanger,
                            )
                            LinearProgressIndicator(
                                progress = { hud.bossHpFraction },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(9.dp)
                                    .clip(RoundedCornerShape(5.dp)),
                                color = CrimsonDanger,
                                trackColor = ObsidianVoid,
                            )
                        }
                    }
                }

                // Event Banner
                AnimatedVisibility(
                    visible = hud.bannerMessage != null,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = ObsidianCard.copy(alpha = 0.92f),
                        border = BorderStroke(1.dp, CrownGold),
                    ) {
                        Text(
                            text = hud.bannerMessage.orEmpty(),
                            style = MaterialTheme.typography.titleMedium,
                            color = CrownGold,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        )
                    }
                }
            }

            // BOTTOM CONTROLS CLUSTER
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                // Virtual Thumb Joystick
                VirtualJoystick(
                    onMove = onJoystickMove,
                    modifier = Modifier.testTag("virtual_joystick"),
                )

                // Right Action Cluster: Forge + Roll + Skill + Attack
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        // Forge Quick Button
                        ActionPadButton(
                            label = "Forge",
                            accent = CrownGold,
                            sizeDp = 54,
                            onClick = onOpenForge,
                            testTag = "hud_forge_button",
                        ) {
                            Icon(Icons.Filled.Build, contentDescription = "Sanctuary Forge", tint = CrownGold)
                        }

                        // Arcane Nova Skill Button with cooldown fraction
                        val cdFraction = if (hud.skillCooldownTotal > 0f) {
                            (hud.skillCooldownRemaining / hud.skillCooldownTotal).coerceIn(0f, 1f)
                        } else 0f
                        ActionPadButton(
                            label = if (hud.skillCooldownRemaining > 0.1f) "${hud.skillCooldownRemaining.roundToInt()}s" else "Nova",
                            accent = if (cdFraction <= 0f) VioletArcane else SlateBorder,
                            sizeDp = 62,
                            cooldownFraction = cdFraction,
                            onClick = onSkill,
                            testTag = "hud_skill_button",
                        ) {
                            Icon(
                                Icons.Filled.AutoAwesome,
                                contentDescription = hud.selectedHero.skillName,
                                tint = if (cdFraction <= 0f) VioletArcane else Color.Gray,
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        // Dodge Roll Button
                        ActionPadButton(
                            label = "Roll",
                            accent = AetherCyan,
                            sizeDp = 62,
                            onClick = onRoll,
                            testTag = "hud_roll_button",
                        ) {
                            Icon(Icons.Filled.DirectionsRun, contentDescription = "Dodge Roll", tint = AetherCyan)
                        }

                        // Primary Strike Button
                        ActionPadButton(
                            label = "Strike",
                            accent = CrownGold,
                            sizeDp = 76,
                            onClick = onAttack,
                            testTag = "hud_attack_button",
                        ) {
                            Icon(
                                Icons.Filled.SportsKabaddi,
                                contentDescription = "Sword Strike",
                                tint = CrownGold,
                                modifier = Modifier.size(32.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VirtualJoystick(
    onMove: (Float, Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val radiusDp = 58.dp
    var knobOffset by remember { mutableStateOf(Offset.Zero) }

    Box(
        modifier = modifier
            .size(radiusDp * 2)
            .pointerInput(Unit) {
                val maxRadiusPx = (size.width / 2f) * 0.72f
                detectDragGestures(
                    onDragEnd = {
                        knobOffset = Offset.Zero
                        onMove(0f, 0f)
                    },
                    onDragCancel = {
                        knobOffset = Offset.Zero
                        onMove(0f, 0f)
                    },
                ) { change, dragAmount ->
                    change.consume()
                    val candidate = knobOffset + dragAmount
                    val len = sqrt(candidate.x * candidate.x + candidate.y * candidate.y)
                    val clamped = if (len > maxRadiusPx && len > 0.001f) {
                        Offset(candidate.x / len * maxRadiusPx, candidate.y / len * maxRadiusPx)
                    } else {
                        candidate
                    }
                    knobOffset = clamped
                    onMove(clamped.x / maxRadiusPx, clamped.y / maxRadiusPx)
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val outerR = size.minDimension / 2f - 4f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(ObsidianCard.copy(alpha = 0.45f), ObsidianVoid.copy(alpha = 0.75f)),
                    center = center,
                    radius = outerR,
                ),
                radius = outerR,
                center = center,
            )
            drawCircle(
                color = SlateBorder.copy(alpha = 0.85f),
                radius = outerR,
                center = center,
                style = Stroke(width = 3f),
            )
            val knobCenter = center + knobOffset
            drawCircle(
                color = CrownGold.copy(alpha = 0.90f),
                radius = outerR * 0.36f,
                center = knobCenter,
            )
        }
    }
}

@Composable
private fun ActionPadButton(
    label: String,
    accent: Color,
    sizeDp: Int,
    cooldownFraction: Float = 0f,
    onClick: () -> Unit,
    testTag: String,
    icon: @Composable () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Surface(
            onClick = onClick,
            shape = CircleShape,
            color = ObsidianCard.copy(alpha = 0.90f),
            border = BorderStroke(2.dp, accent),
            modifier = Modifier
                .size(sizeDp.dp)
                .testTag(testTag),
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (cooldownFraction > 0f) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawArc(
                            color = ObsidianVoid.copy(alpha = 0.75f),
                            startAngle = -90f,
                            sweepAngle = 360f * cooldownFraction,
                            useCenter = true,
                        )
                    }
                }
                icon()
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = ParchmentLight,
        )
    }
}
