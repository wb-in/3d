package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.game.world.TerrainHeightSampler
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `app resources and bundled 3D and audio assets exist`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertTrue("Expected non-blank app_name", appName.isNotBlank())

        val assets = context.assets
        val worldFiles = assets.list("models/world")?.toList().orEmpty()
        val heroFiles = assets.list("models/heroes")?.toList().orEmpty()
        val monsterFiles = assets.list("models/monsters")?.toList().orEmpty()
        val audioFiles = assets.list("audio")?.toList().orEmpty()

        assertTrue("terrain_world.glb missing", "terrain_world.glb" in worldFiles)
        assertTrue("hero_valeria.glb missing", "hero_valeria.glb" in heroFiles)
        assertTrue("trex.glb missing", "trex.glb" in monsterFiles)
        assertTrue("ambient_forest.ogg missing", "ambient_forest.ogg" in audioFiles)
        assertTrue("sfx_sword.ogg missing", "sfx_sword.ogg" in audioFiles)
    }

    @Test
    fun `terrain height sampler parses real terrain_world glb`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val sampler = TerrainHeightSampler.fromGlbAsset(context.assets)
        val hCenter = sampler.sampleHeight(0f, 0f)
        val hEdge = sampler.sampleHeight(40f, -35f)
        assertFalse("Center height must not be NaN", hCenter.isNaN())
        assertFalse("Edge height must not be NaN", hEdge.isNaN())
        assertTrue("Terrain elevation within plausible range", hCenter in -10f..30f)
    }
}
