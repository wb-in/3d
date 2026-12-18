package com.example.game.world

import android.content.res.AssetManager
import org.json.JSONObject
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin

/**
 * Parses vertex positions from terrain_world.glb into a fast O(1) bilinear heightmap grid.
 * Avoids expensive per-frame mesh raycasting on 4-6 GB RAM Android devices.
 */
class TerrainHeightSampler private constructor(
    private val gridSize: Int,
    private val minCoord: Float,
    private val maxCoord: Float,
    private val heights: FloatArray,
) {
    private val span = maxCoord - minCoord

    fun sampleHeight(x: Float, z: Float): Float {
        val u = ((x - minCoord) / span).coerceIn(0f, 0.9999f) * (gridSize - 1)
        val v = ((z - minCoord) / span).coerceIn(0f, 0.9999f) * (gridSize - 1)

        val x0 = floor(u).toInt().coerceIn(0, gridSize - 2)
        val z0 = floor(v).toInt().coerceIn(0, gridSize - 2)
        val tx = u - x0
        val tz = v - z0

        val h00 = heights[z0 * gridSize + x0]
        val h10 = heights[z0 * gridSize + (x0 + 1)]
        val h01 = heights[(z0 + 1) * gridSize + x0]
        val h11 = heights[(z0 + 1) * gridSize + (x0 + 1)]

        val hx0 = h00 + (h10 - h00) * tx
        val hx1 = h01 + (h11 - h01) * tx
        return hx0 + (hx1 - hx0) * tz
    }

    companion object {
        fun flatFallback(): TerrainHeightSampler {
            val size = 64
            val arr = FloatArray(size * size)
            for (iz in 0 until size) {
                for (ix in 0 until size) {
                    val x = -100f + (ix.toFloat() / (size - 1)) * 200f
                    val z = -100f + (iz.toFloat() / (size - 1)) * 200f
                    val dist = kotlin.math.sqrt(x * x + z * z)
                    val clearing = ((dist - 16f) / 30f).coerceIn(0f, 1f)
                    arr[iz * size + ix] = (sin(x * 0.06f) * cos(z * 0.06f) * 2.4f) * clearing
                }
            }
            return TerrainHeightSampler(size, -100f, 100f, arr)
        }

        fun fromGlbAsset(assets: AssetManager, path: String = "models/world/terrain_world.glb"): TerrainHeightSampler {
            return runCatching {
                val bytes = assets.open(path).use { it.readBytes() }
                parseGlbTerrain(bytes)
            }.getOrElse { flatFallback() }
        }

        fun parseGlbTerrain(bytes: ByteArray): TerrainHeightSampler {
            val buf = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
            val magic = buf.int
            if (magic != 0x46546C67) return flatFallback() // "glTF"
            buf.int // version
            buf.int // total length

            val jsonLen = buf.int
            val jsonType = buf.int
            if (jsonType != 0x4E4F534A) return flatFallback()
            val jsonBytes = ByteArray(jsonLen)
            buf.get(jsonBytes)
            val gltf = JSONObject(String(jsonBytes, Charsets.UTF_8))

            val binLen = buf.int
            val binType = buf.int
            if (binType != 0x004E4942) return flatFallback()
            val binStart = buf.position()

            val meshes = gltf.getJSONArray("meshes")
            val posAccessorIdx = meshes.getJSONObject(0)
                .getJSONArray("primitives")
                .getJSONObject(0)
                .getJSONObject("attributes")
                .getInt("POSITION")

            val accessor = gltf.getJSONArray("accessors").getJSONObject(posAccessorIdx)
            val count = accessor.getInt("count")
            val accOffset = accessor.optInt("byteOffset", 0)
            val bvIdx = accessor.getInt("bufferView")
            val bufferView = gltf.getJSONArray("bufferViews").getJSONObject(bvIdx)
            val bvOffset = bufferView.optInt("byteOffset", 0)
            val stride = bufferView.optInt("byteStride", 12).coerceAtLeast(12)

            val gridSize = 96
            val minCoord = -100f
            val maxCoord = 100f
            val span = maxCoord - minCoord
            val sumGrid = FloatArray(gridSize * gridSize)
            val countGrid = IntArray(gridSize * gridSize)

            val basePos = binStart + bvOffset + accOffset
            if (basePos + count * stride > binStart + binLen + 4) return flatFallback()

            for (i in 0 until count) {
                val p = basePos + i * stride
                val x = buf.getFloat(p)
                val y = buf.getFloat(p + 4)
                val z = buf.getFloat(p + 8)
                val gx = (((x - minCoord) / span) * (gridSize - 1)).toInt().coerceIn(0, gridSize - 1)
                val gz = (((z - minCoord) / span) * (gridSize - 1)).toInt().coerceIn(0, gridSize - 1)
                val idx = gz * gridSize + gx
                sumGrid[idx] += y
                countGrid[idx]++
            }

            val heights = FloatArray(gridSize * gridSize)
            for (i in heights.indices) {
                heights[i] = if (countGrid[i] > 0) sumGrid[i] / countGrid[i] else 0f
            }

            // Fill any sparse cells via neighbor average pass
            repeat(2) {
                for (z in 0 until gridSize) {
                    for (x in 0 until gridSize) {
                        val idx = z * gridSize + x
                        if (countGrid[idx] == 0) {
                            var acc = 0f
                            var n = 0
                            for (dz in -1..1) {
                                for (dx in -1..1) {
                                    val nx = (x + dx).coerceIn(0, gridSize - 1)
                                    val nz = (z + dz).coerceIn(0, gridSize - 1)
                                    val ni = nz * gridSize + nx
                                    if (countGrid[ni] > 0 || heights[ni] != 0f) {
                                        acc += heights[ni]
                                        n++
                                    }
                                }
                            }
                            if (n > 0) heights[idx] = acc / n
                        }
                    }
                }
            }

            return TerrainHeightSampler(gridSize, minCoord, maxCoord, heights)
        }
    }
}
