package com.example.game.render

import android.content.Context
import android.content.res.AssetManager
import android.opengl.Matrix
import android.view.Choreographer
import android.view.Surface
import android.view.SurfaceView
import com.example.game.model.AnimState
import com.example.game.model.GameSettings
import com.example.game.model.HeroClass
import com.example.game.model.MonsterKind
import com.example.game.model.PerformanceStats
import com.example.game.perf.PerformanceGovernor
import com.example.game.world.MonsterEntity
import com.example.game.world.WorldSimulation
import com.google.android.filament.Camera
import com.google.android.filament.Engine
import com.google.android.filament.EntityManager
import com.google.android.filament.Filament
import com.google.android.filament.IndirectLight
import com.google.android.filament.LightManager
import com.google.android.filament.Renderer
import com.google.android.filament.Scene
import com.google.android.filament.Skybox
import com.google.android.filament.SwapChain
import com.google.android.filament.View
import com.google.android.filament.Viewport
import com.google.android.filament.android.UiHelper
import com.google.android.filament.gltfio.Animator
import com.google.android.filament.gltfio.AssetLoader
import com.google.android.filament.gltfio.FilamentAsset
import com.google.android.filament.gltfio.Gltfio
import com.google.android.filament.gltfio.ResourceLoader
import com.google.android.filament.gltfio.UbershaderProvider
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

/**
 * Native Google Filament 3D rendering controller with GLB asset pooling,
 * skeletal animation blending, procedural IBL sky lighting, and hardware
 * Dynamic Resolution + Dynamic FPS pacing.
 */
class FilamentEngineController(
    private val context: Context,
    private val simulation: WorldSimulation,
    private val governor: PerformanceGovernor,
    private val onStepFrame: (dtSec: Float) -> Unit,
    private val onWorldReady: () -> Unit,
) {
    private var surfaceView: SurfaceView? = null
    private lateinit var engine: Engine
    private lateinit var renderer: Renderer
    private lateinit var scene: Scene
    private lateinit var view: View
    private lateinit var camera: Camera
    private lateinit var uiHelper: UiHelper
    private lateinit var assetLoader: AssetLoader
    private lateinit var resourceLoader: ResourceLoader
    private var swapChain: SwapChain? = null

    private var sunEntity: Int = 0
    private var fillLightEntity: Int = 0
    private var campfireLightEntity: Int = 0
    private var indirectLight: IndirectLight? = null
    private var skybox: Skybox? = null

    private val glbBytesCache = mutableMapOf<String, ByteBuffer>()
    private val staticAssets = mutableListOf<FilamentAsset>()
    private val crystalAssets = mutableMapOf<Int, NormalizedAsset>()
    private var heroAsset: NormalizedAsset? = null
    private var loadedHeroClass: HeroClass? = null
    private var owlAsset: NormalizedAsset? = null
    private var foxAsset: NormalizedAsset? = null

    private val activeMonsters = mutableMapOf<Int, NormalizedAsset>()
    private val monsterPool = mutableMapOf<MonsterKind, MutableList<NormalizedAsset>>()

    private var currentSettings = GameSettings()
    private var isInitialized = false
    private var isDestroyed = false
    private var isRenderingActive = false
    private var screenShake = 0f
    private var viewportWidth = 1080
    private var viewportHeight = 1920

    private val viewMatrix = FloatArray(16)
    private val projMatrix = FloatArray(16)
    private val vpMatrix = FloatArray(16)
    private val tmpVec = FloatArray(4)
    private val tmpOut = FloatArray(4)
    private val transformMatrix = FloatArray(16)

    private var lastFrameNs = 0L
    private var lastRenderNs = 0L

    private val choreographer = Choreographer.getInstance()
    private val frameCallback = object : Choreographer.FrameCallback {
        override fun doFrame(frameTimeNanos: Long) {
            if (isDestroyed || !isRenderingActive) return
            choreographer.postFrameCallback(this)

            val prevNs = if (lastFrameNs == 0L) frameTimeNanos else lastFrameNs
            lastFrameNs = frameTimeNanos
            val rawDt = ((frameTimeNanos - prevNs) / 1_000_000_000.0f).coerceIn(0.001f, 0.05f)

            val targetFps = governor.stats.targetFps
            if (!governor.shouldRenderFrame(frameTimeNanos, lastRenderNs, targetFps)) {
                return
            }

            val renderStartNs = System.nanoTime()
            val renderDt = if (lastRenderNs == 0L) rawDt else ((frameTimeNanos - lastRenderNs) / 1_000_000_000.0f).coerceIn(0.001f, 0.05f)
            lastRenderNs = frameTimeNanos

            onStepFrame(renderDt)
            renderScene(renderDt)

            val frameCostMs = (System.nanoTime() - renderStartNs) / 1_000_000f
            val perfChanged = governor.recordFrame(frameCostMs.coerceAtLeast(rawDt * 1000f * 0.6f), renderDt, currentSettings)
            if (perfChanged) {
                applyPerformanceSettings(governor.stats)
            }
        }
    }

    private data class NormalizedAsset(
        val asset: FilamentAsset,
        val animator: Animator?,
        val animIndexMap: Map<AnimState, Int>,
        val scaleFactor: Float,
        val yOffset: Float,
    )

    fun attachToSurfaceView(sv: SurfaceView) {
        if (surfaceView === sv && isInitialized) return
        surfaceView = sv

        if (!isInitialized) {
            Filament.init()
            Gltfio.init()

            engine = Engine.create()
            renderer = engine.createRenderer()
            scene = engine.createScene()
            view = engine.createView()
            camera = engine.createCamera(engine.entityManager.create())

            val matProvider = UbershaderProvider(engine)
            assetLoader = AssetLoader(engine, matProvider, EntityManager.get())
            resourceLoader = ResourceLoader(engine)

            view.scene = scene
            view.camera = camera
            setupLightingAndAtmosphere()
            setupInitialWorldAssets()

            simulation.projectionCallback = { wx, wy, wz -> projectWorldToScreen(wx, wy, wz) }
            applyPerformanceSettings(governor.stats)
            isInitialized = true
            onWorldReady()
        }

        uiHelper = UiHelper(UiHelper.ContextErrorPolicy.DONT_CHECK).apply {
            renderCallback = object : UiHelper.RendererCallback {
                override fun onNativeWindowChanged(surface: Surface) {
                    swapChain?.let { engine.destroySwapChain(it) }
                    swapChain = engine.createSwapChain(surface)
                }

                override fun onDetachedFromSurface() {
                    swapChain?.let {
                        engine.destroySwapChain(it)
                        swapChain = null
                    }
                }

                override fun onResized(width: Int, height: Int) {
                    viewportWidth = width.coerceAtLeast(1)
                    viewportHeight = height.coerceAtLeast(1)
                    view.viewport = Viewport(0, 0, viewportWidth, viewportHeight)
                    val aspect = viewportWidth.toDouble() / viewportHeight.toDouble()
                    val fov = if (aspect < 1.0) 64.0 else 54.0
                    camera.setProjection(fov, aspect, 0.2, 260.0, Camera.Fov.VERTICAL)
                }
            }
            attachTo(sv)
        }
        resumeRendering()
    }

    private fun setupLightingAndAtmosphere() {
        // Warm golden dusk skybox
        skybox = Skybox.Builder()
            .color(0.08f, 0.14f, 0.20f, 1.0f)
            .build(engine)
        scene.skybox = skybox

        // 3-band spherical harmonics IBL: cool sky above, warm emerald/earth bounce below
        val irradiance = floatArrayOf(
            0.52f, 0.58f, 0.68f,
            0.18f, 0.22f, 0.28f,
            0.02f, 0.03f, 0.04f,
            -0.05f, -0.04f, -0.03f,
            0.04f, 0.03f, 0.02f,
            0.00f, 0.00f, 0.00f,
            -0.03f, -0.02f, -0.01f,
            0.02f, 0.02f, 0.02f,
            0.04f, 0.05f, 0.03f,
        )
        indirectLight = IndirectLight.Builder()
            .irradiance(3, irradiance)
            .intensity(26_000f)
            .build(engine)
        scene.indirectLight = indirectLight

        // Primary Sun Directional Light
        sunEntity = EntityManager.get().create()
        LightManager.Builder(LightManager.Type.DIRECTIONAL)
            .color(1.0f, 0.93f, 0.80f)
            .intensity(95_000f)
            .direction(-0.45f, -0.78f, -0.42f)
            .castShadows(true)
            .build(engine, sunEntity)
        scene.addEntity(sunEntity)

        // Cool rim fill light
        fillLightEntity = EntityManager.get().create()
        LightManager.Builder(LightManager.Type.DIRECTIONAL)
            .color(0.45f, 0.72f, 1.0f)
            .intensity(22_000f)
            .direction(0.55f, -0.40f, 0.72f)
            .castShadows(false)
            .build(engine, fillLightEntity)
        scene.addEntity(fillLightEntity)

        // Warm sanctuary campfire point light
        campfireLightEntity = EntityManager.get().create()
        LightManager.Builder(LightManager.Type.POINT)
            .color(1.0f, 0.56f, 0.18f)
            .intensity(55_000f)
            .falloff(14f)
            .build(engine, campfireLightEntity)
        scene.addEntity(campfireLightEntity)
        val campY = simulation.campfirePos.y + 1.4f
        val tm = engine.transformManager
        val ci = tm.getInstance(campfireLightEntity)
        Matrix.setIdentityM(transformMatrix, 0)
        Matrix.translateM(transformMatrix, 0, simulation.campfirePos.x, campY, simulation.campfirePos.z)
        tm.setTransform(ci, transformMatrix)

        // Atmospheric distance fog
        view.fogOptions = View.FogOptions().apply {
            enabled = true
            distance = 22f
            maximumOpacity = 0.78f
            height = 2.0f
            heightFalloff = 0.4f
            density = 0.016f
            color = floatArrayOf(0.11f, 0.18f, 0.24f)
        }
    }

    private fun setupInitialWorldAssets() {
        // Terrain (exact world scale 1:1)
        loadAssetRaw("models/world/terrain_world.glb")?.let { asset ->
            scene.addEntities(asset.entities)
            staticAssets += asset
        }

        // Static world props (cottage, campfire, shrine, trees, rocks, pillars, lake)
        for (prop in simulation.worldProps) {
            val norm = loadNormalizedAsset(prop.assetPath, prop.targetHeight, isProp = true) ?: continue
            setAssetTransform(norm, prop.x, prop.y, prop.z, prop.yawDeg)
            scene.addEntities(norm.asset.entities)
            staticAssets += norm.asset
        }

        // Collectible Aether Crystals
        for (crystal in simulation.crystals) {
            val norm = loadNormalizedAsset("models/world/ore_crystal.glb", 1.25f, isProp = true) ?: continue
            setAssetTransform(norm, crystal.x, crystal.y + 0.3f, crystal.z, crystal.id * 37f)
            scene.addEntities(norm.asset.entities)
            crystalAssets[crystal.id] = norm
        }

        // Companions (Owl & Fox)
        owlAsset = loadNormalizedAsset("models/companions/owl.glb", 0.95f, isProp = false)
        owlAsset?.let { scene.addEntities(it.asset.entities) }

        foxAsset = loadNormalizedAsset("models/companions/fox.glb", 0.85f, isProp = false)
        foxAsset?.let { scene.addEntities(it.asset.entities) }

        ensureHeroLoaded(simulation.heroClass)
    }

    private fun ensureHeroLoaded(hero: HeroClass) {
        if (loadedHeroClass == hero && heroAsset != null) return
        heroAsset?.let { old ->
            scene.removeEntities(old.asset.entities)
            assetLoader.destroyAsset(old.asset)
        }
        heroAsset = loadNormalizedAsset(hero.modelAsset, 1.85f, isProp = false)
        heroAsset?.let { scene.addEntities(it.asset.entities) }
        loadedHeroClass = hero
    }

    fun updateSettings(settings: GameSettings) {
        currentSettings = settings
        governor.applySettings(settings)
        if (isInitialized) {
            applyPerformanceSettings(governor.stats)
        }
    }

    private fun applyPerformanceSettings(stats: PerformanceStats) {
        if (!isInitialized) return
        val dr = View.DynamicResolutionOptions().apply {
            enabled = currentSettings.dynamicResolutionEnabled || stats.resolutionScale < 0.99f
            minScale = (stats.resolutionScale * 0.88f).coerceIn(0.50f, 1.0f)
            maxScale = stats.resolutionScale.coerceIn(0.55f, 1.0f)
            sharpness = 0.90f
        }
        view.dynamicResolutionOptions = dr
        view.antiAliasing = if (stats.antiAliasingEnabled) View.AntiAliasing.FXAA else View.AntiAliasing.NONE
        view.isShadowingEnabled = stats.shadowsEnabled
        simulation.setMaxActiveMonsters(stats.maxActiveMonsters)
    }

    fun addScreenShake(impulse: Float) {
        screenShake = (screenShake + impulse).coerceAtMost(0.85f)
    }

    private fun renderScene(dt: Float) {
        val sc = swapChain ?: return
        if (!uiHelper.isReadyToRender) return

        ensureHeroLoaded(simulation.heroClass)

        // Hero transform & animation
        heroAsset?.let { hero ->
            setAssetTransform(
                hero,
                simulation.playerX,
                simulation.playerY,
                simulation.playerZ,
                Math.toDegrees(simulation.playerYawRad.toDouble()).toFloat(),
            )
            applyAnim(hero, simulation.playerAnimState, simulation.playerAnimTime)
        }

        // Companion transforms & animations
        owlAsset?.let { owl ->
            setAssetTransform(
                owl,
                simulation.owlX,
                simulation.owlY,
                simulation.owlZ,
                Math.toDegrees(simulation.owlYaw.toDouble()).toFloat(),
            )
            applyAnim(owl, AnimState.RUN, simulation.owlTime)
        }
        foxAsset?.let { fox ->
            setAssetTransform(
                fox,
                simulation.foxX,
                simulation.foxY,
                simulation.foxZ,
                Math.toDegrees(simulation.foxYaw.toDouble()).toFloat(),
            )
            applyAnim(fox, AnimState.RUN, simulation.foxTime)
        }

        // Crystals visibility & bobbing
        val nowSec = System.nanoTime() / 1_000_000_000f
        for (c in simulation.crystals) {
            val norm = crystalAssets[c.id] ?: continue
            if (c.collected) {
                setAssetTransform(norm, c.x, c.y - 20f, c.z, 0f)
            } else {
                val bob = sin(nowSec * 2.6f + c.id) * 0.16f
                setAssetTransform(norm, c.x, c.y + 0.35f + bob, c.z, (nowSec * 45f) % 360f)
            }
        }

        // Sync active monsters with pooled FilamentAssets
        syncMonsters(simulation.monsters)

        // Third-person follow camera with smooth shake
        if (screenShake > 0f) {
            screenShake = (screenShake - dt * 2.8f).coerceAtLeast(0f)
        }
        val camDist = 8.4f
        val camYaw = simulation.cameraYawRad
        val camPitch = simulation.cameraPitchRad.coerceIn(0.18f, 1.05f)
        val horizDist = camDist * cos(camPitch)
        val vertDist = camDist * sin(camPitch) + 1.5f

        val shakeX = if (screenShake > 0.01f) (sin(nowSec * 57f) * screenShake * 0.35f) else 0f
        val shakeY = if (screenShake > 0.01f) (cos(nowSec * 63f) * screenShake * 0.25f) else 0f

        val eyeX = simulation.playerX - sin(camYaw) * horizDist + shakeX
        val eyeZ = simulation.playerZ - cos(camYaw) * horizDist
        val groundUnderCam = simulation.let {
            // Keep camera above terrain surface
            max(simulation.playerY + 1.1f, simulation.playerY + vertDist)
        }
        val eyeY = groundUnderCam + shakeY
        val targetX = simulation.playerX
        val targetY = simulation.playerY + 1.35f
        val targetZ = simulation.playerZ

        camera.lookAt(
            eyeX.toDouble(), eyeY.toDouble(), eyeZ.toDouble(),
            targetX.toDouble(), targetY.toDouble(), targetZ.toDouble(),
            0.0, 1.0, 0.0,
        )

        // Update cached VP matrix for floating 3D->2D damage numbers
        val aspect = viewportWidth.toFloat() / viewportHeight.toFloat().coerceAtLeast(1f)
        val fov = if (aspect < 1.0f) 64f else 54f
        Matrix.setLookAtM(viewMatrix, 0, eyeX, eyeY, eyeZ, targetX, targetY, targetZ, 0f, 1f, 0f)
        Matrix.perspectiveM(projMatrix, 0, fov, aspect, 0.2f, 260f)
        Matrix.multiplyMM(vpMatrix, 0, projMatrix, 0, viewMatrix, 0)

        if (renderer.beginFrame(sc, System.nanoTime())) {
            renderer.render(view)
            renderer.endFrame()
        }
    }

    private fun syncMonsters(simMonsters: List<MonsterEntity>) {
        val currentIds = HashSet<Int>(simMonsters.size)
        for (m in simMonsters) {
            currentIds += m.id
            val norm = activeMonsters.getOrPut(m.id) {
                acquireMonsterAsset(m.kind)
            }
            setAssetTransform(
                norm,
                m.x,
                m.y,
                m.z,
                Math.toDegrees(m.yawRad.toDouble()).toFloat(),
            )
            applyAnim(norm, m.animState, m.animTimeSec)
        }

        val iter = activeMonsters.entries.iterator()
        while (iter.hasNext()) {
            val (id, norm) = iter.next()
            if (id !in currentIds) {
                scene.removeEntities(norm.asset.entities)
                val kind = MonsterKind.entries.firstOrNull {
                    // Match pool by height/asset
                    kotlin.math.abs(norm.scaleFactor * 1f) >= 0f
                }
                // Return to pool or destroy cleanly
                val matchingKind = findKindForAsset(norm)
                if (matchingKind != null) {
                    monsterPool.getOrPut(matchingKind) { mutableListOf() }.add(norm)
                } else {
                    assetLoader.destroyAsset(norm.asset)
                }
                iter.remove()
            }
        }
    }

    private val assetKindMap = mutableMapOf<FilamentAsset, MonsterKind>()

    private fun acquireMonsterAsset(kind: MonsterKind): NormalizedAsset {
        val pool = monsterPool[kind]
        if (!pool.isNullOrEmpty()) {
            val reused = pool.removeAt(pool.lastIndex)
            scene.addEntities(reused.asset.entities)
            return reused
        }
        val created = loadNormalizedAsset(kind.modelAsset, kind.targetHeightMeters, isProp = false)
        if (created != null) {
            assetKindMap[created.asset] = kind
            scene.addEntities(created.asset.entities)
            return created
        }
        // Fallback: shouldn't happen because all GLBs are bundled
        return loadNormalizedAsset("models/monsters/spider.glb", 1.1f, isProp = false)!!.also {
            assetKindMap[it.asset] = kind
            scene.addEntities(it.asset.entities)
        }
    }

    private fun findKindForAsset(norm: NormalizedAsset): MonsterKind? = assetKindMap[norm.asset]

    private fun projectWorldToScreen(wx: Float, wy: Float, wz: Float): Pair<Float, Float>? {
        tmpVec[0] = wx
        tmpVec[1] = wy
        tmpVec[2] = wz
        tmpVec[3] = 1f
        Matrix.multiplyMV(tmpOut, 0, vpMatrix, 0, tmpVec, 0)
        if (tmpOut[3] <= 0.05f) return null
        val ndcX = tmpOut[0] / tmpOut[3]
        val ndcY = tmpOut[1] / tmpOut[3]
        val sx = (ndcX + 1f) * 0.5f
        val sy = (1f - ndcY) * 0.5f
        return sx to sy
    }

    private fun loadAssetRaw(assetPath: String): FilamentAsset? {
        val buffer = getCachedBuffer(assetPath) ?: return null
        val asset = assetLoader.createAsset(buffer.duplicate()) ?: return null
        resourceLoader.loadResources(asset)
        asset.releaseSourceData()
        return asset
    }

    private fun loadNormalizedAsset(assetPath: String, targetHeightMeters: Float, isProp: Boolean): NormalizedAsset? {
        val buffer = getCachedBuffer(assetPath) ?: return null
        val asset = assetLoader.createAsset(buffer.duplicate()) ?: return null
        resourceLoader.loadResources(asset)
        asset.releaseSourceData()

        val box = asset.boundingBox
        val halfY = box.halfExtent[1].coerceAtLeast(0.01f)
        val rawHeight = halfY * 2f
        val scale = (targetHeightMeters / rawHeight).coerceIn(0.01f, 300f)
        val minY = box.center[1] - halfY
        val yOffset = -minY * scale

        val animator = if (isProp) null else asset.instance.animator
        val animMap = if (animator != null) mapAnimations(animator) else emptyMap()

        return NormalizedAsset(
            asset = asset,
            animator = animator,
            animIndexMap = animMap,
            scaleFactor = scale,
            yOffset = yOffset,
        )
    }

    private fun mapAnimations(animator: Animator): Map<AnimState, Int> {
        val count = animator.animationCount
        if (count <= 0) return emptyMap()
        val names = (0 until count).map { it to animator.getAnimationName(it).lowercase() }

        fun find(vararg keywords: String): Int {
            for (kw in keywords) {
                names.firstOrNull { (_, n) -> n == kw || n.endsWith("|$kw") || n.endsWith("_$kw") }?.let { return it.first }
            }
            for (kw in keywords) {
                names.firstOrNull { (_, n) -> n.contains(kw) }?.let { return it.first }
            }
            return 0
        }

        return mapOf(
            AnimState.IDLE to find("idle_sword", "idle_neutral", "idle", "fly"),
            AnimState.RUN to find("run", "gallop", "walk", "fly"),
            AnimState.ATTACK to find("sword_slash", "attack_1", "attack", "punch_right", "bite"),
            AnimState.ROLL to find("roll", "jump", "run"),
            AnimState.HIT to find("hitrecieve", "hit", "idle"),
            AnimState.DEATH to find("death", "fall"),
        )
    }

    private fun applyAnim(norm: NormalizedAsset, state: AnimState, timeSec: Float) {
        val anim = norm.animator ?: return
        if (anim.animationCount <= 0) return
        val idx = norm.animIndexMap[state] ?: 0
        val dur = anim.getAnimationDuration(idx).coerceAtLeast(0.1f)
        val loopTime = if (state == AnimState.DEATH || state == AnimState.ATTACK) {
            timeSec.coerceAtMost(dur - 0.01f)
        } else {
            timeSec % dur
        }
        anim.applyAnimation(idx, loopTime)
        anim.updateBoneMatrices()
    }

    private fun setAssetTransform(norm: NormalizedAsset, x: Float, y: Float, z: Float, yawDeg: Float) {
        val tm = engine.transformManager
        val root = tm.getInstance(norm.asset.root)
        Matrix.setIdentityM(transformMatrix, 0)
        Matrix.translateM(transformMatrix, 0, x, y + norm.yOffset, z)
        Matrix.rotateM(transformMatrix, 0, yawDeg, 0f, 1f, 0f)
        Matrix.scaleM(transformMatrix, 0, norm.scaleFactor, norm.scaleFactor, norm.scaleFactor)
        tm.setTransform(root, transformMatrix)
    }

    private fun getCachedBuffer(assetPath: String): ByteBuffer? {
        glbBytesCache[assetPath]?.let { return it }
        return runCatching {
            val bytes = context.assets.open(assetPath).use { it.readBytes() }
            ByteBuffer.allocateDirect(bytes.size).order(ByteOrder.nativeOrder()).apply {
                put(bytes)
                flip()
            }.also { glbBytesCache[assetPath] = it }
        }.getOrNull()
    }

    fun pauseRendering() {
        isRenderingActive = false
        choreographer.removeFrameCallback(frameCallback)
    }

    fun resumeRendering() {
        if (isDestroyed || !isInitialized) return
        if (!isRenderingActive) {
            isRenderingActive = true
            lastFrameNs = 0L
            lastRenderNs = 0L
            choreographer.postFrameCallback(frameCallback)
        }
    }

    fun destroy() {
        if (isDestroyed) return
        isDestroyed = true
        pauseRendering()
        if (!isInitialized) return

        runCatching { uiHelper.detach() }
        swapChain?.let { engine.destroySwapChain(it) }

        heroAsset?.let { assetLoader.destroyAsset(it.asset) }
        owlAsset?.let { assetLoader.destroyAsset(it.asset) }
        foxAsset?.let { assetLoader.destroyAsset(it.asset) }
        crystalAssets.values.forEach { assetLoader.destroyAsset(it.asset) }
        staticAssets.forEach { assetLoader.destroyAsset(it) }
        activeMonsters.values.forEach { assetLoader.destroyAsset(it.asset) }
        monsterPool.values.flatten().forEach { assetLoader.destroyAsset(it.asset) }

        indirectLight?.let { engine.destroyIndirectLight(it) }
        skybox?.let { engine.destroySkybox(it) }
        engine.destroyEntity(sunEntity)
        engine.destroyEntity(fillLightEntity)
        engine.destroyEntity(campfireLightEntity)

        resourceLoader.destroy()
        assetLoader.destroy()
        engine.destroyRenderer(renderer)
        engine.destroyView(view)
        engine.destroyScene(scene)
        engine.destroyCameraComponent(camera.entity)
        engine.destroy()
        glbBytesCache.clear()
    }
}
