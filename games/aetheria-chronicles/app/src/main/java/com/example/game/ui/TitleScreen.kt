package com.example.game.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.game.model.GameHudState
import com.example.game.model.HeroClass
import com.example.ui.theme.AetherCyan
import com.example.ui.theme.CrownGold
import com.example.ui.theme.EmeraldVitality
import com.example.ui.theme.MistMuted
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SlateBorder

@Composable
fun TitleScreen(
    hud: GameHudState,
    onSelectHero: (HeroClass) -> Unit,
    onStartGame: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenCredits: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        ObsidianVoid.copy(alpha = 0.72f),
                        ObsidianVoid.copy(alpha = 0.45f),
                        ObsidianVoid.copy(alpha = 0.90f),
                    ),
                ),
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 20.dp, vertical = 16.dp),
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize()
                .align(Alignment.Center)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Top bar: Engine badge & Settings
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = ObsidianSurface.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, SlateBorder),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Speed,
                            contentDescription = "Performance Tier",
                            tint = EmeraldVitality,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "${hud.perf.tierLabel} · ${hud.perf.targetFps} FPS",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onOpenCredits,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("title_credits_button"),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        border = BorderStroke(1.dp, SlateBorder),
                    ) {
                        Icon(Icons.Filled.Info, contentDescription = "Credits", modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Credits")
                    }
                    OutlinedButton(
                        onClick = onOpenSettings,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("title_settings_button"),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        border = BorderStroke(1.dp, SlateBorder),
                    ) {
                        Icon(Icons.Filled.Settings, contentDescription = "Settings", modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Engine")
                    }
                }
            }

            // Hero Title Block
            Column(
                modifier = Modifier.padding(vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "SHATTERED CROWN",
                    style = MaterialTheme.typography.labelLarge,
                    color = AetherCyan,
                )
                Text(
                    text = "AETHERIA 3D",
                    style = MaterialTheme.typography.displayLarge,
                    color = CrownGold,
                )
                Text(
                    text = "Defend the medieval sanctuary across 5 escalating waves. Gather crystals, heal at the campfire, and vanquish the Apex Rex.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.88f),
                )
                if (hud.bestScore > 0) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ObsidianCard.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, CrownGold.copy(alpha = 0.45f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Filled.Star, contentDescription = null, tint = CrownGold, modifier = Modifier.size(18.dp))
                            Text(
                                text = "Best Run: ${hud.bestScore} pts · Wave ${hud.bestWave}",
                                style = MaterialTheme.typography.labelLarge,
                                color = CrownGold,
                            )
                        }
                    }
                }
            }

            // Hero Selector Cards
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "CHOOSE YOUR CHAMPION",
                    style = MaterialTheme.typography.labelLarge,
                    color = MistMuted,
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(HeroClass.entries) { hero ->
                        val selected = hero == hud.selectedHero
                        Card(
                            onClick = { onSelectHero(hero) },
                            modifier = Modifier
                                .width(220.dp)
                                .testTag("hero_card_${hero.name.lowercase()}"),
                            colors = CardDefaults.cardColors(
                                containerColor = if (selected) ObsidianCard else ObsidianSurface.copy(alpha = 0.85f),
                            ),
                            border = BorderStroke(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) CrownGold else SlateBorder,
                            ),
                            shape = RoundedCornerShape(16.dp),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = hero.displayName,
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = if (selected) CrownGold else MaterialTheme.colorScheme.onSurface,
                                    )
                                    Icon(
                                        imageVector = if (hero == HeroClass.LYRA) Icons.Filled.AutoAwesome else Icons.Filled.Shield,
                                        contentDescription = null,
                                        tint = if (selected) CrownGold else AetherCyan,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                                Text(
                                    text = hero.title,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = AetherCyan,
                                )
                                Text(
                                    text = hero.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MistMuted,
                                    minLines = 2,
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = "HP ${hero.baseHp.toInt()}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EmeraldVitality,
                                    )
                                    Text(
                                        text = "DMG ${hero.baseDamage.toInt()}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CrownGold,
                                    )
                                    Text(
                                        text = "SPD ${hero.moveSpeed}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AetherCyan,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Primary Play CTA
            Button(
                onClick = onStartGame,
                enabled = !hud.isWorldLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .testTag("play_game_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CrownGold,
                    contentColor = ObsidianVoid,
                ),
            ) {
                if (hud.isWorldLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = ObsidianVoid,
                        strokeWidth = 2.5.dp,
                    )
                    Spacer(Modifier.width(10.dp))
                    Text("Loading 3D Valley…", fontWeight = FontWeight.Bold)
                } else {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(26.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "ENTER VALLEY AS ${hud.selectedHero.displayName.uppercase()}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}
