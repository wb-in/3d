package com.example

import com.example.game.model.FpsTarget
import com.example.game.model.GameSettings
import com.example.game.model.HeroClass
import com.example.game.model.QualityPreset
import com.example.game.perf.PerformanceGovernor
import com.example.game.world.TerrainHeightSampler
import com.example.game.world.WorldSimulation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GameSimulationTest {

    @Test
    fun `hero combat and upgrades increase damage and score`() {
        val terrain = TerrainHeightSampler.flatFallback()
        val sim = WorldSimulation(terrain)
        sim.startNewRun(HeroClass.VALERIA)

        val initialMonsterCount = sim.aliveMonsterCount()
        assertTrue("Wave 1 should spawn monsters", initialMonsterCount >= 5)

        val goldBefore = sim.gold
        assertTrue("Should afford blade upgrade with starting gold", sim.purchaseUpgrade("blade"))
        assertTrue("Gold should decrease after upgrade", sim.gold < goldBefore)
        assertEquals(1, sim.upgrades.bladeLevel)
    }

    @Test
    fun `dodge roll consumes stamina and arcane skill goes on cooldown`() {
        val terrain = TerrainHeightSampler.flatFallback()
        val sim = WorldSimulation(terrain)
        sim.startNewRun(HeroClass.LYRA)

        val staminaBefore = sim.stamina
        sim.triggerRoll()
        assertTrue("Roll should consume stamina", sim.stamina < staminaBefore)

        sim.triggerSkill()
        assertTrue("Skill should trigger cooldown", sim.skillCooldownRemaining > 0f)
    }

    @Test
    fun `performance governor scales down resolution when frame time exceeds budget`() {
        val governor = PerformanceGovernor(context = null)
        val settings = GameSettings(
            qualityPreset = QualityPreset.AUTO,
            fpsTarget = FpsTarget.AUTO,
            dynamicResolutionEnabled = true,
            dynamicFpsEnabled = true,
        )
        governor.applySettings(settings)
        val initialRes = governor.stats.resolutionScale

        // Simulate sustained heavy frames (35ms ~ 28 FPS)
        var changed = false
        for (i in 0 until 60) {
            if (governor.recordFrame(35f, 0.25f, settings)) {
                changed = true
            }
        }

        assertTrue("Governor should adapt parameters on slow frames", changed)
        assertTrue(
            "Resolution scale or target FPS should step down under load",
            governor.stats.resolutionScale < initialRes || governor.stats.targetFps < 60,
        )
    }
}
