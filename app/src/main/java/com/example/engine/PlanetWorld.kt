package com.example.engine

import com.example.data.BlockType
import com.example.data.PlanetDef
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.sqrt

enum class BiomeType(val displayName: String) {
    PLAINS("Plains"),
    OAK_FOREST("Oak Forest"),
    BIRCH_FOREST("Birch Forest"),
    DESERT("Desert"),
    SNOWY_TAIGA("Snowy Taiga"),
    MOUNTAINS("Mountains"),
    OCEAN("Ocean"),
    NETHER_WASTES("Nether Wastes"),
    MAGMA_BASIN("Magma Citadel"),
    THE_END("End Outer Islands"),
    OBSIDIAN_SPIRES("Void Spires"),
    LUNAR_CRATERS("Lunar Craters"),
    HELIUM_MARIA("Helium Maria"),
    MARTIAN_DUNES("Martian Dunes"),
    RUST_CANYONS("Rust Canyons"),
    SOLAR_CORONA("Solar Corona"),
    INFERNO_CITADEL("Inferno Citadel"),
    COSMIC("Cosmic Frontier")
}

data class RaycastHit(
    val x: Int,
    val y: Int,
    val z: Int,
    val nx: Int,
    val ny: Int,
    val nz: Int,
    val block: BlockType,
    val distance: Float
)

class ChunkData(
    val cx: Int,
    val cz: Int
) {
    val blocks = ByteArray(PlanetWorld.CHUNK_SIZE * PlanetWorld.WORLD_HEIGHT * PlanetWorld.CHUNK_SIZE)
    @Volatile var dirty: Boolean = true

    fun get(lx: Int, y: Int, lz: Int): BlockType {
        val idx = (y * PlanetWorld.CHUNK_SIZE + lz) * PlanetWorld.CHUNK_SIZE + lx
        return BlockType.fromId(blocks[idx].toInt() and 0xFF)
    }

    fun set(lx: Int, y: Int, lz: Int, type: BlockType) {
        val idx = (y * PlanetWorld.CHUNK_SIZE + lz) * PlanetWorld.CHUNK_SIZE + lx
        blocks[idx] = type.id.toByte()
    }
}

class PlanetWorld(
    val planet: PlanetDef,
    val seed: Long,
    initialDeltas: Map<String, Long> = emptyMap()
) {
    companion object {
        const val CHUNK_SIZE = 16
        const val WORLD_HEIGHT = 96
        const val SEA_LEVEL = 32
        const val ACTIVE_CHUNK_RADIUS = 3 // 7x7 = 49 active chunks (112x112 blocks streaming)

        fun chunkKey(cx: Int, cz: Int): Long {
            return (cx.toLong() shl 32) or (cz.toLong() and 0xFFFFFFFFL)
        }
    }

    private val chunks = ConcurrentHashMap<Long, ChunkData>()
    private val chunkLocks = ConcurrentHashMap<Long, Any>()
    val deltas: MutableMap<String, Long> = ConcurrentHashMap<String, Long>().apply {
        putAll(initialDeltas)
    }

    val spawnX: Float = 0.5f
    var spawnY: Float = 44f
        private set
    val spawnZ: Float = 0.5f

    init {
        ensureChunksAround(spawnX, spawnZ, ACTIVE_CHUNK_RADIUS)
        findSafeSpawn()
    }

    fun inVerticalBounds(y: Int): Boolean = y in 0 until WORLD_HEIGHT

    fun getChunk(cx: Int, cz: Int): ChunkData? = chunks[chunkKey(cx, cz)]

    fun ensureChunksAround(centerX: Float, centerZ: Float, radius: Int = ACTIVE_CHUNK_RADIUS) {
        val pcx = Math.floorDiv(floor(centerX).toInt(), CHUNK_SIZE)
        val pcz = Math.floorDiv(floor(centerZ).toInt(), CHUNK_SIZE)

        // Generate missing chunks closest-first
        for (r in 0..radius) {
            for (dz in -r..r) {
                for (dx in -r..r) {
                    if (abs(dx) != r && abs(dz) != r) continue
                    val cx = pcx + dx
                    val cz = pcz + dz
                    val key = chunkKey(cx, cz)
                    if (!chunks.containsKey(key)) {
                        generateChunk(cx, cz)
                    }
                }
            }
        }

        // Unload chunks far beyond view radius to keep memory bounded in infinite worlds
        val unloadDist = radius + 3
        val iter = chunks.entries.iterator()
        while (iter.hasNext()) {
            val entry = iter.next()
            val c = entry.value
            if (abs(c.cx - pcx) > unloadDist || abs(c.cz - pcz) > unloadDist) {
                iter.remove()
            }
        }
    }

    fun getBlock(x: Int, y: Int, z: Int): BlockType {
        if (!inVerticalBounds(y)) return BlockType.AIR
        val cx = Math.floorDiv(x, CHUNK_SIZE)
        val cz = Math.floorDiv(z, CHUNK_SIZE)
        val chunk = chunks[chunkKey(cx, cz)] ?: return BlockType.AIR
        val lx = Math.floorMod(x, CHUNK_SIZE)
        val lz = Math.floorMod(z, CHUNK_SIZE)
        return chunk.get(lx, y, lz)
    }

    fun setBlockInternal(x: Int, y: Int, z: Int, type: BlockType) {
        if (!inVerticalBounds(y)) return
        val cx = Math.floorDiv(x, CHUNK_SIZE)
        val cz = Math.floorDiv(z, CHUNK_SIZE)
        val chunk = chunks[chunkKey(cx, cz)] ?: return
        val lx = Math.floorMod(x, CHUNK_SIZE)
        val lz = Math.floorMod(z, CHUNK_SIZE)
        chunk.set(lx, y, lz, type)
    }

    fun setBlockAndRecord(x: Int, y: Int, z: Int, type: BlockType) {
        if (!inVerticalBounds(y)) return
        val cx = Math.floorDiv(x, CHUNK_SIZE)
        val cz = Math.floorDiv(z, CHUNK_SIZE)
        val chunk = chunks[chunkKey(cx, cz)] ?: generateChunk(cx, cz)
        val lx = Math.floorMod(x, CHUNK_SIZE)
        val lz = Math.floorMod(z, CHUNK_SIZE)
        chunk.set(lx, y, lz, type)
        deltas["${x}_${y}_${z}"] = type.id.toLong()
        markDirtyAround(x, z)
    }

    fun explodeAt(cx: Int, cy: Int, cz: Int, radius: Int) {
        val rSq = radius * radius
        for (dx in -radius..radius) {
            for (dy in -radius..radius) {
                for (dz in -radius..radius) {
                    if (dx * dx + dy * dy + dz * dz <= rSq) {
                        val wx = cx + dx
                        val wy = cy + dy
                        val wz = cz + dz
                        if (wy <= 0 || wy >= WORLD_HEIGHT) continue
                        val existing = getBlock(wx, wy, wz)
                        if (existing != BlockType.BEDROCK && existing != BlockType.OBSIDIAN && existing != BlockType.LAUNCHPAD) {
                            setBlockAndRecord(wx, wy, wz, BlockType.AIR)
                        }
                    }
                }
            }
        }
    }

    fun markDirtyAround(x: Int, z: Int) {
        val cx = Math.floorDiv(x, CHUNK_SIZE)
        val cz = Math.floorDiv(z, CHUNK_SIZE)
        val lx = Math.floorMod(x, CHUNK_SIZE)
        val lz = Math.floorMod(z, CHUNK_SIZE)
        markChunkDirty(cx, cz)
        if (lx == 0) markChunkDirty(cx - 1, cz)
        if (lx == CHUNK_SIZE - 1) markChunkDirty(cx + 1, cz)
        if (lz == 0) markChunkDirty(cx, cz - 1)
        if (lz == CHUNK_SIZE - 1) markChunkDirty(cx, cz + 1)
    }

    private fun markChunkDirty(cx: Int, cz: Int) {
        chunks[chunkKey(cx, cz)]?.dirty = true
    }

    fun isChunkDirty(cx: Int, cz: Int): Boolean = chunks[chunkKey(cx, cz)]?.dirty == true

    fun clearChunkDirty(cx: Int, cz: Int) {
        chunks[chunkKey(cx, cz)]?.dirty = false
    }

    fun getBiomeAt(x: Int, z: Int): BiomeType {
        return when (planet.id) {
            "earth" -> {
                val temp = VoxelNoise.fbm2D(x * 0.0055f, z * 0.0055f, seed + 101L, 3)
                val moist = VoxelNoise.fbm2D(x * 0.0055f, z * 0.0055f, seed + 202L, 3)
                val elev = VoxelNoise.fbm2D(x * 0.007f, z * 0.007f, seed + 303L, 3)
                when {
                    elev < 0.31f && (abs(x) > 20 || abs(z) > 20) -> BiomeType.OCEAN
                    elev > 0.67f -> BiomeType.MOUNTAINS
                    temp > 0.63f && moist < 0.48f -> BiomeType.DESERT
                    temp < 0.36f -> BiomeType.SNOWY_TAIGA
                    moist > 0.60f -> BiomeType.BIRCH_FOREST
                    moist > 0.48f -> BiomeType.OAK_FOREST
                    else -> BiomeType.PLAINS
                }
            }
            "nether" -> {
                val n = VoxelNoise.fbm2D(x * 0.009f, z * 0.009f, seed + 404L, 2)
                if (n > 0.56f) BiomeType.MAGMA_BASIN else BiomeType.NETHER_WASTES
            }
            "end" -> {
                val n = VoxelNoise.fbm2D(x * 0.011f, z * 0.011f, seed + 505L, 2)
                if (n > 0.55f) BiomeType.OBSIDIAN_SPIRES else BiomeType.THE_END
            }
            "moon" -> {
                val n = VoxelNoise.fbm2D(x * 0.008f, z * 0.008f, seed + 606L, 2)
                if (n > 0.54f) BiomeType.HELIUM_MARIA else BiomeType.LUNAR_CRATERS
            }
            "mars" -> {
                val n = VoxelNoise.fbm2D(x * 0.008f, z * 0.008f, seed + 707L, 3)
                if (n > 0.53f) BiomeType.RUST_CANYONS else BiomeType.MARTIAN_DUNES
            }
            "sun" -> {
                val n = VoxelNoise.fbm2D(x * 0.010f, z * 0.010f, seed + 808L, 2)
                if (n > 0.54f) BiomeType.INFERNO_CITADEL else BiomeType.SOLAR_CORONA
            }
            else -> BiomeType.COSMIC
        }
    }

    private fun generateChunk(cx: Int, cz: Int): ChunkData {
        val key = chunkKey(cx, cz)
        val lock = chunkLocks.computeIfAbsent(key) { Any() }
        synchronized(lock) {
            chunks[key]?.let { return it }
            val chunk = ChunkData(cx, cz)
            val baseX = cx * CHUNK_SIZE
            val baseZ = cz * CHUNK_SIZE

            when {
                planet.id == "nether" -> generateNetherChunk(chunk, baseX, baseZ)
                planet.floatingIslands -> generateFloatingIslandChunk(chunk, baseX, baseZ)
                else -> generateSurfaceChunk(chunk, baseX, baseZ)
            }

            // Starter camp near origin (0, 0)
            if (cx in -1..0 && cz in -1..0) {
                placeStarterBaseInChunk(chunk, baseX, baseZ)
            }

            // Apply saved player deltas belonging to this chunk
            applyChunkDeltas(chunk, baseX, baseZ)

            chunk.dirty = true
            chunks[key] = chunk

            // Also mark adjacent loaded chunks dirty so shared chunk borders drop hidden faces
            chunks[chunkKey(cx - 1, cz)]?.dirty = true
            chunks[chunkKey(cx + 1, cz)]?.dirty = true
            chunks[chunkKey(cx, cz - 1)]?.dirty = true
            chunks[chunkKey(cx, cz + 1)]?.dirty = true
            return chunk
        }
    }

    private fun columnHeight(x: Int, z: Int, biome: BiomeType): Int {
        val n1 = VoxelNoise.fbm2D(x * 0.018f, z * 0.018f, seed, 4)
        val detail = VoxelNoise.fbm2D(x * 0.055f, z * 0.055f, seed + 55L, 2)
        val ridge = abs(VoxelNoise.value2D(x * 0.022f, z * 0.022f, seed + 555L) - 0.5f) * 2f

        var h = when (planet.id) {
            "earth" -> when (biome) {
                BiomeType.OCEAN -> (22 + n1 * 10f).toInt()
                BiomeType.PLAINS -> (34 + n1 * 7f + detail * 3f).toInt()
                BiomeType.OAK_FOREST, BiomeType.BIRCH_FOREST -> (35 + n1 * 11f + detail * 4f).toInt()
                BiomeType.DESERT -> (34 + n1 * 8f + detail * 3f).toInt()
                BiomeType.SNOWY_TAIGA -> (36 + n1 * 12f + ridge * 6f).toInt()
                BiomeType.MOUNTAINS -> (42 + n1 * 20f + ridge * 18f).toInt()
                else -> 36
            }
            "moon" -> {
                // Realistic Lunar impact craters with raised rims + flat Helium Maria plains
                val cellX = Math.floorDiv(x, 28)
                val cellZ = Math.floorDiv(z, 28)
                val cHash = VoxelNoise.value2D(cellX * 3.1f, cellZ * 3.1f, seed + 88L)
                val cxCenter = cellX * 28 + 14 + ((cHash - 0.5f) * 6f).toInt()
                val czCenter = cellZ * 28 + 14 + (((cHash * 7f) % 1f - 0.5f) * 6f).toInt()
                val cDist = sqrt(((x - cxCenter) * (x - cxCenter) + (z - czCenter) * (z - czCenter)).toFloat())
                val cRadius = 6.5f + (cHash * 4.5f)
                val craterDelta = when {
                    cDist < cRadius * 0.72f -> -5.5f * (1f - (cDist / (cRadius * 0.72f)))
                    cDist < cRadius -> 2.8f * (1f - abs(cDist - cRadius * 0.86f) / (cRadius * 0.16f))
                    else -> 0f
                }
                val baseH = if (biome == BiomeType.HELIUM_MARIA) 34f + n1 * 6f else 36f + n1 * 11f + detail * 2.5f
                (baseH + craterDelta).toInt()
            }
            "mars" -> {
                if (biome == BiomeType.RUST_CANYONS) {
                    // Stepped Terracotta Mesa & Deep Red Canyons
                    val mesaStep = ((n1 * 22f).toInt() / 3) * 3
                    (31 + mesaStep + ridge * 10f).toInt()
                } else {
                    // Sweeping Red Sand Dunes
                    (35 + n1 * 11f + detail * 4f + ridge * 5f).toInt()
                }
            }
            else -> (34 + n1 * 12f + ridge * 10f).toInt()
        }.coerceIn(10, WORLD_HEIGHT - 18)

        // Flatten starter spawn plateau around (0, 0)
        val distOrigin = sqrt((x * x + z * z).toFloat())
        if (distOrigin < 8f) {
            h = 37
        }
        return h
    }

    private fun generateSurfaceChunk(chunk: ChunkData, baseX: Int, baseZ: Int) {
        for (lz in 0 until CHUNK_SIZE) {
            val wz = baseZ + lz
            for (lx in 0 until CHUNK_SIZE) {
                val wx = baseX + lx
                val biome = getBiomeAt(wx, wz)
                val height = columnHeight(wx, wz, biome)

                val topBlock = when (planet.id) {
                    "earth" -> when {
                        biome == BiomeType.DESERT -> BlockType.SAND
                        biome == BiomeType.SNOWY_TAIGA && height >= SEA_LEVEL -> BlockType.SNOW_GRASS
                        biome == BiomeType.MOUNTAINS && height > 58 -> BlockType.SNOW_BLOCK
                        biome == BiomeType.MOUNTAINS && height > 51 -> BlockType.STONE
                        height <= SEA_LEVEL + 1 -> BlockType.SAND
                        else -> BlockType.GRASS
                    }
                    "moon" -> {
                        val vein = VoxelNoise.value2D(wx * 0.22f, wz * 0.22f, seed + 612L)
                        when {
                            biome == BiomeType.HELIUM_MARIA && vein > 0.87f -> BlockType.HELIUM_CRYSTAL
                            height <= 32 && vein > 0.83f -> BlockType.TITANIUM_ORE
                            else -> BlockType.LUNAR_REGOLITH
                        }
                    }
                    "mars" -> {
                        if (biome == BiomeType.RUST_CANYONS && height > 41) BlockType.MARTIAN_ROCK else BlockType.RED_SAND
                    }
                    else -> planet.primarySurfaceBlock
                }
                val subBlock = when (planet.id) {
                    "earth" -> if (biome == BiomeType.DESERT || height <= SEA_LEVEL + 1) BlockType.SANDSTONE else BlockType.DIRT
                    else -> planet.subSurfaceBlock
                }

                for (y in 0 until WORLD_HEIGHT) {
                    val b = when {
                        y == 0 -> BlockType.BEDROCK
                        y == 1 && VoxelNoise.value2D(wx * 1.7f, wz * 1.7f, seed + 12L) > 0.5f -> BlockType.BEDROCK
                        y > height -> {
                            if (planet.id == "earth" && y <= SEA_LEVEL) {
                                if (biome == BiomeType.SNOWY_TAIGA && y == SEA_LEVEL) BlockType.ICE else BlockType.WATER
                            } else {
                                BlockType.AIR
                            }
                        }
                        y == height -> topBlock
                        y >= height - 3 -> subBlock
                        else -> {
                            val cave = VoxelNoise.value3D(wx * 0.085f, y * 0.11f, wz * 0.085f, seed + 999L)
                            val distOrigin = abs(wx) + abs(wz)
                            if (y in 3..(height - 3) && cave > 0.72f && distOrigin > 8) {
                                if (y <= 7 && (planet.id == "earth" || planet.id == "mars")) BlockType.LAVA else BlockType.AIR
                            } else {
                                pickUndergroundBlock(wx, y, wz, biome)
                            }
                        }
                    }
                    chunk.set(lx, y, lz, b)
                }
            }
        }

        // Cross-chunk deterministic structures & decorations for Earth, Moon, and Mars
        when (planet.id) {
            "earth" -> placeDecorationsInChunk(chunk, baseX, baseZ)
            "moon" -> placeMoonDecorationsInChunk(chunk, baseX, baseZ)
            "mars" -> placeMarsDecorationsInChunk(chunk, baseX, baseZ)
        }
    }

    private fun generateNetherChunk(chunk: ChunkData, baseX: Int, baseZ: Int) {
        val lavaLevel = 22
        for (lz in 0 until CHUNK_SIZE) {
            val wz = baseZ + lz
            for (lx in 0 until CHUNK_SIZE) {
                val wx = baseX + lx
                val biome = getBiomeAt(wx, wz)
                val floorNoise = VoxelNoise.fbm2D(wx * 0.03f, wz * 0.03f, seed + 11L, 3)
                val ceilNoise = VoxelNoise.fbm2D(wx * 0.035f, wz * 0.035f, seed + 22L, 3)
                var floorH = (18 + floorNoise * 22f).toInt().coerceIn(14, 48)
                val ceilH = (68 + ceilNoise * 16f).toInt().coerceIn(60, WORLD_HEIGHT - 8)
                if (abs(wx) < 6 && abs(wz) < 6) floorH = 34

                for (y in 0 until WORLD_HEIGHT) {
                    val b = when {
                        y == 0 || y >= WORLD_HEIGHT - 2 -> BlockType.BEDROCK
                        y >= ceilH -> {
                            val glow = VoxelNoise.value3D(wx * 0.2f, y * 0.2f, wz * 0.2f, seed + 77L)
                            if (y == ceilH && glow > 0.74f) BlockType.GLOWSTONE else BlockType.NETHERRACK
                        }
                        y > floorH -> if (y <= lavaLevel) BlockType.LAVA else BlockType.AIR
                        else -> {
                            val ore = VoxelNoise.value3D(wx * 0.28f, y * 0.28f, wz * 0.28f, seed + 333L)
                            when {
                                ore > 0.86f -> BlockType.GLOWSTONE
                                ore > 0.80f -> BlockType.GOLD_ORE
                                biome == BiomeType.MAGMA_BASIN && y >= floorH - 1 && ore > 0.62f -> BlockType.SOLAR_STONE
                                else -> BlockType.NETHERRACK
                            }
                        }
                    }
                    chunk.set(lx, y, lz, b)
                }
            }
        }
        placeNetherStructuresInChunk(chunk, baseX, baseZ)
    }

    private fun generateFloatingIslandChunk(chunk: ChunkData, baseX: Int, baseZ: Int) {
        for (lz in 0 until CHUNK_SIZE) {
            val wz = baseZ + lz
            for (lx in 0 until CHUNK_SIZE) {
                val wx = baseX + lx
                val biome = getBiomeAt(wx, wz)
                val islandField = VoxelNoise.fbm2D(wx * 0.025f, wz * 0.025f, seed + 44L, 3)
                val distOrigin = sqrt((wx * wx + wz * wz).toFloat())
                val isIsland = distOrigin < 12f || islandField > 0.465f
                if (!isIsland) continue

                val centerY = 34 + ((islandField - 0.5f) * 16f).toInt()
                val thickness = if (distOrigin < 12f) 8 else ((islandField - 0.455f) * 32f).toInt().coerceIn(3, 12)
                val topY = (centerY + 2).coerceAtMost(WORLD_HEIGHT - 12)
                val botY = (centerY - thickness).coerceAtLeast(6)

                for (y in botY..topY) {
                    val b = when {
                        y == topY -> {
                            if (planet.id == "sun" && distOrigin > 10f && islandField > 0.65f &&
                                VoxelNoise.value2D(wx * 0.35f, wz * 0.35f, seed + 901L) > 0.58f
                            ) {
                                BlockType.LAVA
                            } else {
                                planet.primarySurfaceBlock
                            }
                        }
                        y >= topY - 2 -> planet.subSurfaceBlock
                        else -> pickUndergroundBlock(wx, y, wz, biome)
                    }
                    chunk.set(lx, y, lz, b)
                }

                // Obsidian End Towers capped with glowing End Crystals
                if (planet.id == "end" && distOrigin > 14f && abs(wx % 23) == 0 && abs(wz % 23) == 0) {
                    val pillarHeight = if (biome == BiomeType.OBSIDIAN_SPIRES) 13 else 9
                    for (py in 1..pillarHeight) {
                        if (topY + py < WORLD_HEIGHT - 3) {
                            chunk.set(lx, topY + py, lz, BlockType.OBSIDIAN)
                        }
                    }
                    if (topY + pillarHeight + 1 < WORLD_HEIGHT - 2) {
                        chunk.set(lx, topY + pillarHeight + 1, lz, BlockType.GLOWSTONE)
                    }
                }

                // Solar Corona Pillars & Starheart Spires on The Sun
                if (planet.id == "sun" && distOrigin > 12f && abs(wx % 19) == 0 && abs(wz % 19) == 0) {
                    val spireHeight = if (biome == BiomeType.INFERNO_CITADEL) 11 else 7
                    for (py in 1..spireHeight) {
                        if (topY + py < WORLD_HEIGHT - 3) {
                            val mat = when {
                                py == spireHeight -> BlockType.SOLAR_CORE
                                py % 2 == 0 -> BlockType.GLOWSTONE
                                else -> BlockType.OBSIDIAN
                            }
                            chunk.set(lx, topY + py, lz, mat)
                        }
                    }
                }
            }
        }

        if (planet.id == "sun") {
            placeSunStructuresInChunk(chunk, baseX, baseZ)
        } else if (planet.id == "end") {
            placeEndStructuresInChunk(chunk, baseX, baseZ)
        }
    }

    private fun pickUndergroundBlock(x: Int, y: Int, z: Int, biome: BiomeType): BlockType {
        val oreRoll = VoxelNoise.value3D(x * 0.34f, y * 0.34f, z * 0.34f, seed + 313L)
        if (planet.id == "earth") {
            if (y <= 16 && oreRoll > 0.875f) return BlockType.DIAMOND_ORE
            if (biome == BiomeType.MOUNTAINS && y in 12..50 && oreRoll > 0.86f) return BlockType.EMERALD_ORE
            if (y <= 22 && oreRoll in 0.835f..0.855f) return BlockType.REDSTONE_ORE
            if (y <= 28 && oreRoll in 0.815f..0.835f) return BlockType.GOLD_ORE
            if (y <= 32 && oreRoll in 0.80f..0.815f) return BlockType.LAPIS_ORE
            if (y <= 48 && oreRoll in 0.77f..0.80f) return BlockType.IRON_ORE
            if (y <= 52 && oreRoll in 0.755f..0.77f) return BlockType.COPPER_ORE
            if (oreRoll in 0.73f..0.755f) return BlockType.COAL_ORE
            if (oreRoll < 0.14f && y > 18) return BlockType.GRAVEL
            return if (y <= 14) BlockType.DEEPSLATE else BlockType.STONE
        }
        if (oreRoll > 0.80f && planet.rareOres.isNotEmpty()) {
            val pick = ((oreRoll - 0.80f) * 100f).toInt() % planet.rareOres.size
            return planet.rareOres[pick]
        }
        return planet.deepBlock
    }

    private fun placeDecorationsInChunk(chunk: ChunkData, baseX: Int, baseZ: Int) {
        // Scan a 2-block margin around the chunk so trees rooted in neighbors place leaves inside this chunk cleanly
        for (wz in (baseZ - 2) until (baseZ + CHUNK_SIZE + 2)) {
            for (wx in (baseX - 2) until (baseX + CHUNK_SIZE + 2)) {
                if (abs(wx) < 8 && abs(wz) < 8) continue
                val biome = getBiomeAt(wx, wz)
                val h = columnHeight(wx, wz, biome)
                if (h <= SEA_LEVEL + 1 || h >= WORLD_HEIGHT - 12) continue

                // Deterministic tree spacing hash
                val cellHash = VoxelNoise.value2D(wx * 0.91f, wz * 0.91f, seed + 777L)
                val treeThreshold = when (biome) {
                    BiomeType.OAK_FOREST, BiomeType.BIRCH_FOREST -> 0.84f
                    BiomeType.SNOWY_TAIGA -> 0.87f
                    BiomeType.PLAINS -> 0.965f
                    BiomeType.DESERT -> 0.955f
                    else -> 1.0f
                }

                if (cellHash > treeThreshold && ((wx * 7 + wz * 13) and 3) == 0) {
                    when (biome) {
                        BiomeType.DESERT -> {
                            for (cy in 1..3) {
                                setInChunkIfInside(chunk, baseX, baseZ, wx, h + cy, wz, BlockType.CACTUS)
                            }
                        }
                        BiomeType.BIRCH_FOREST -> placeTreeInChunk(chunk, baseX, baseZ, wx, h + 1, wz, BlockType.BIRCH_LOG, BlockType.BIRCH_LEAVES)
                        BiomeType.SNOWY_TAIGA -> placeTreeInChunk(chunk, baseX, baseZ, wx, h + 1, wz, BlockType.SPRUCE_LOG, BlockType.SPRUCE_LEAVES)
                        else -> placeTreeInChunk(chunk, baseX, baseZ, wx, h + 1, wz, BlockType.OAK_LOG, BlockType.OAK_LEAVES)
                    }
                } else if (biome == BiomeType.PLAINS && cellHash in 0.955f..0.962f) {
                    setInChunkIfInside(chunk, baseX, baseZ, wx, h + 1, wz, BlockType.PUMPKIN)
                }
            }
        }
    }

    private fun placeTreeInChunk(
        chunk: ChunkData,
        baseX: Int,
        baseZ: Int,
        tx: Int,
        ty: Int,
        tz: Int,
        log: BlockType,
        leaves: BlockType
    ) {
        for (y in 0..3) {
            setInChunkIfInside(chunk, baseX, baseZ, tx, ty + y, tz, log)
        }
        for (dx in -2..2) {
            for (dz in -2..2) {
                for (ly in 3..4) {
                    if (abs(dx) + abs(dz) <= 3 && !(dx == 0 && dz == 0 && ly == 3)) {
                        setInChunkIfInside(chunk, baseX, baseZ, tx + dx, ty + ly, tz + dz, leaves)
                    }
                }
            }
        }
        setInChunkIfInside(chunk, baseX, baseZ, tx, ty + 5, tz, leaves)
        setInChunkIfInside(chunk, baseX, baseZ, tx + 1, ty + 5, tz, leaves)
        setInChunkIfInside(chunk, baseX, baseZ, tx - 1, ty + 5, tz, leaves)
        setInChunkIfInside(chunk, baseX, baseZ, tx, ty + 5, tz + 1, leaves)
        setInChunkIfInside(chunk, baseX, baseZ, tx, ty + 5, tz - 1, leaves)
    }

    private fun placeMoonDecorationsInChunk(chunk: ChunkData, baseX: Int, baseZ: Int) {
        for (wz in (baseZ - 2) until (baseZ + CHUNK_SIZE + 2)) {
            for (wx in (baseX - 2) until (baseX + CHUNK_SIZE + 2)) {
                if (abs(wx) < 9 && abs(wz) < 9) continue
                val biome = getBiomeAt(wx, wz)
                val h = columnHeight(wx, wz, biome)
                val roll = VoxelNoise.value2D(wx * 0.87f, wz * 0.87f, seed + 623L)
                // Helium Crystal spires
                if (roll > 0.968f && ((wx * 5 + wz * 11) and 3) == 0) {
                    for (dy in 1..3) {
                        setInChunkIfInside(chunk, baseX, baseZ, wx, h + dy, wz, BlockType.HELIUM_CRYSTAL)
                    }
                    setInChunkIfInside(chunk, baseX, baseZ, wx, h + 4, wz, BlockType.GLOWSTONE)
                } else if (roll in 0.955f..0.962f && Math.floorMod(wx, 11) == 0 && Math.floorMod(wz, 11) == 0) {
                    // Abandoned Lunar Relay Beacon
                    for (bx in -1..1) for (bz in -1..1) {
                        setInChunkIfInside(chunk, baseX, baseZ, wx + bx, h + 1, wz + bz, BlockType.STEEL_PLATING)
                    }
                    setInChunkIfInside(chunk, baseX, baseZ, wx, h + 2, wz, BlockType.GLASS)
                    setInChunkIfInside(chunk, baseX, baseZ, wx, h + 3, wz, BlockType.GLASS)
                    setInChunkIfInside(chunk, baseX, baseZ, wx, h + 4, wz, BlockType.GLOWSTONE)
                }
            }
        }
    }

    private fun placeMarsDecorationsInChunk(chunk: ChunkData, baseX: Int, baseZ: Int) {
        for (wz in (baseZ - 2) until (baseZ + CHUNK_SIZE + 2)) {
            for (wx in (baseX - 2) until (baseX + CHUNK_SIZE + 2)) {
                if (abs(wx) < 9 && abs(wz) < 9) continue
                val biome = getBiomeAt(wx, wz)
                val h = columnHeight(wx, wz, biome)
                val roll = VoxelNoise.value2D(wx * 0.83f, wz * 0.83f, seed + 727L)
                if (roll > 0.968f && ((wx * 3 + wz * 9) and 3) == 0) {
                    // Martian Terracotta Spire with Redstone heart
                    for (dy in 1..4) {
                        val mat = if (dy == 3) BlockType.REDSTONE_ORE else BlockType.MARTIAN_ROCK
                        setInChunkIfInside(chunk, baseX, baseZ, wx, h + dy, wz, mat)
                    }
                } else if (roll in 0.954f..0.961f && Math.floorMod(wx, 13) == 0 && Math.floorMod(wz, 13) == 0) {
                    // Ancient Martian Red-Rock Ruin Arch
                    for (dy in 1..4) {
                        setInChunkIfInside(chunk, baseX, baseZ, wx - 1, h + dy, wz, BlockType.MARTIAN_ROCK)
                        setInChunkIfInside(chunk, baseX, baseZ, wx + 1, h + dy, wz, BlockType.MARTIAN_ROCK)
                    }
                    setInChunkIfInside(chunk, baseX, baseZ, wx - 1, h + 5, wz, BlockType.GOLD_ORE)
                    setInChunkIfInside(chunk, baseX, baseZ, wx, h + 5, wz, BlockType.MARTIAN_ROCK)
                    setInChunkIfInside(chunk, baseX, baseZ, wx + 1, h + 5, wz, BlockType.GOLD_ORE)
                }
            }
        }
    }

    private fun placeNetherStructuresInChunk(chunk: ChunkData, baseX: Int, baseZ: Int) {
        for (wz in (baseZ - 1) until (baseZ + CHUNK_SIZE + 1)) {
            for (wx in (baseX - 1) until (baseX + CHUNK_SIZE + 1)) {
                if (abs(wx) < 8 && abs(wz) < 8) continue
                val roll = VoxelNoise.value2D(wx * 0.79f, wz * 0.79f, seed + 444L)
                if (roll > 0.968f && Math.floorMod(wx, 7) == 0 && Math.floorMod(wz, 7) == 0) {
                    // Obsidian & Glowstone Magma Pillar rising from floor/lava
                    for (py in 20..42) {
                        val mat = if (py == 42) BlockType.GLOWSTONE else BlockType.OBSIDIAN
                        setInChunkIfInside(chunk, baseX, baseZ, wx, py, wz, mat)
                    }
                } else if (roll in 0.945f..0.955f && Math.floorMod(wx, 5) == 0 && Math.floorMod(wz, 5) == 0) {
                    // Hanging Glowstone Stalactite Cluster from Nether ceiling
                    for (py in 62..67) {
                        setInChunkIfInside(chunk, baseX, baseZ, wx, py, wz, BlockType.GLOWSTONE)
                    }
                }
            }
        }
    }

    private fun placeEndStructuresInChunk(chunk: ChunkData, baseX: Int, baseZ: Int) {
        for (wz in (baseZ - 2) until (baseZ + CHUNK_SIZE + 2)) {
            for (wx in (baseX - 2) until (baseX + CHUNK_SIZE + 2)) {
                if (abs(wx) < 12 && abs(wz) < 12) continue
                val roll = VoxelNoise.value2D(wx * 0.89f, wz * 0.89f, seed + 555L)
                if (roll > 0.970f && Math.floorMod(wx, 9) == 0 && Math.floorMod(wz, 9) == 0) {
                    // Floating Void Chorus-like Obsidian & Glowstone Monument
                    setInChunkIfInside(chunk, baseX, baseZ, wx, 40, wz, BlockType.END_STONE)
                    setInChunkIfInside(chunk, baseX, baseZ, wx, 41, wz, BlockType.OBSIDIAN)
                    setInChunkIfInside(chunk, baseX, baseZ, wx, 42, wz, BlockType.OBSIDIAN)
                    setInChunkIfInside(chunk, baseX, baseZ, wx - 1, 42, wz, BlockType.GLOWSTONE)
                    setInChunkIfInside(chunk, baseX, baseZ, wx + 1, 42, wz, BlockType.GLOWSTONE)
                    setInChunkIfInside(chunk, baseX, baseZ, wx, 43, wz, BlockType.HELIUM_CRYSTAL)
                }
            }
        }
    }

    private fun placeSunStructuresInChunk(chunk: ChunkData, baseX: Int, baseZ: Int) {
        for (wz in (baseZ - 2) until (baseZ + CHUNK_SIZE + 2)) {
            for (wx in (baseX - 2) until (baseX + CHUNK_SIZE + 2)) {
                if (abs(wx) < 12 && abs(wz) < 12) continue
                val roll = VoxelNoise.value2D(wx * 0.84f, wz * 0.84f, seed + 888L)
                if (roll > 0.966f && Math.floorMod(wx, 11) == 0 && Math.floorMod(wz, 11) == 0) {
                    // Solar Citadel Golden Archway
                    for (py in 37..42) {
                        setInChunkIfInside(chunk, baseX, baseZ, wx - 2, py, wz, BlockType.SOLAR_STONE)
                        setInChunkIfInside(chunk, baseX, baseZ, wx + 2, py, wz, BlockType.SOLAR_STONE)
                    }
                    for (ax in -2..2) {
                        val mat = if (ax == 0) BlockType.SOLAR_CORE else BlockType.GLOWSTONE
                        setInChunkIfInside(chunk, baseX, baseZ, wx + ax, 43, wz, mat)
                    }
                }
            }
        }
    }

    private fun setInChunkIfInside(
        chunk: ChunkData,
        baseX: Int,
        baseZ: Int,
        wx: Int,
        wy: Int,
        wz: Int,
        type: BlockType
    ) {
        if (!inVerticalBounds(wy)) return
        val lx = wx - baseX
        val lz = wz - baseZ
        if (lx in 0 until CHUNK_SIZE && lz in 0 until CHUNK_SIZE) {
            chunk.set(lx, wy, lz, type)
        }
    }

    private fun placeStarterBaseInChunk(chunk: ChunkData, baseX: Int, baseZ: Int) {
        val baseY = if (planet.floatingIslands) 36 else 37
        val floorBlock = when (planet.id) {
            "moon" -> BlockType.STEEL_PLATING
            "mars" -> BlockType.MARTIAN_ROCK
            "nether" -> BlockType.NETHERRACK
            "end" -> BlockType.END_STONE
            "sun" -> BlockType.SOLAR_STONE
            else -> BlockType.OAK_PLANKS
        }
        val cornerBlock = when (planet.id) {
            "moon" -> BlockType.HELIUM_CRYSTAL
            "mars" -> BlockType.RED_SAND
            "nether" -> BlockType.GLOWSTONE
            "end" -> BlockType.OBSIDIAN
            "sun" -> BlockType.GLOWSTONE
            else -> BlockType.TORCH
        }
        for (dx in -3..3) {
            for (dz in -3..3) {
                val isRim = abs(dx) == 3 || abs(dz) == 3
                val padMat = if (isRim && planet.id in listOf("nether", "end", "sun")) BlockType.OBSIDIAN else floorBlock
                setInChunkIfInside(chunk, baseX, baseZ, dx, baseY, dz, padMat)
                for (cy in 1..5) {
                    setInChunkIfInside(chunk, baseX, baseZ, dx, baseY + cy, dz, BlockType.AIR)
                }
            }
        }
        // Starter Portal Warp Pad & Minecraft utility stations right at spawn!
        setInChunkIfInside(chunk, baseX, baseZ, 0, baseY, -3, BlockType.LAUNCHPAD)
        setInChunkIfInside(chunk, baseX, baseZ, -2, baseY + 1, -2, BlockType.CRAFTING_TABLE)
        setInChunkIfInside(chunk, baseX, baseZ, -1, baseY + 1, -2, BlockType.FURNACE)
        setInChunkIfInside(chunk, baseX, baseZ, 1, baseY + 1, -2, BlockType.UPGRADE_FORGE)
        setInChunkIfInside(chunk, baseX, baseZ, 2, baseY + 1, -2, BlockType.STORAGE_CHEST)
        // Working Starter Redstone Demo (Lever -> Wire -> Redstone Lamp)
        setInChunkIfInside(chunk, baseX, baseZ, 3, baseY + 1, 0, BlockType.LEVER_OFF)
        setInChunkIfInside(chunk, baseX, baseZ, 3, baseY + 1, 1, BlockType.REDSTONE_WIRE)
        setInChunkIfInside(chunk, baseX, baseZ, 3, baseY + 1, 2, BlockType.REDSTONE_LAMP)
        setInChunkIfInside(chunk, baseX, baseZ, -3, baseY + 1, -3, cornerBlock)
        setInChunkIfInside(chunk, baseX, baseZ, 3, baseY + 1, -3, cornerBlock)
        setInChunkIfInside(chunk, baseX, baseZ, -3, baseY + 1, 3, cornerBlock)
        setInChunkIfInside(chunk, baseX, baseZ, 3, baseY + 1, 3, cornerBlock)
    }

    private fun applyChunkDeltas(chunk: ChunkData, baseX: Int, baseZ: Int) {
        for ((key, value) in deltas) {
            val parts = key.split('_')
            if (parts.size != 3) continue
            val x = parts[0].toIntOrNull() ?: continue
            val y = parts[1].toIntOrNull() ?: continue
            val z = parts[2].toIntOrNull() ?: continue
            if (!inVerticalBounds(y)) continue
            val lx = x - baseX
            val lz = z - baseZ
            if (lx in 0 until CHUNK_SIZE && lz in 0 until CHUNK_SIZE) {
                chunk.set(lx, y, lz, BlockType.fromId(value.toInt()))
            }
        }
    }

    fun findColumnTop(x: Int, z: Int): Int {
        val cx = Math.floorDiv(x, CHUNK_SIZE)
        val cz = Math.floorDiv(z, CHUNK_SIZE)
        if (!chunks.containsKey(chunkKey(cx, cz))) {
            generateChunk(cx, cz)
        }
        for (y in WORLD_HEIGHT - 1 downTo 0) {
            val b = getBlock(x, y, z)
            if (b.solid || b == BlockType.WATER || b == BlockType.LAVA) return y
        }
        return 38
    }

    private fun findSafeSpawn() {
        val top = findColumnTop(0, 0)
        spawnY = (top + 2).toFloat()
    }

    fun isSolidAt(x: Int, y: Int, z: Int): Boolean = getBlock(x, y, z).solid

    fun isFluidAt(x: Int, y: Int, z: Int): BlockType? {
        val b = getBlock(x, y, z)
        return if (b == BlockType.WATER || b == BlockType.LAVA) b else null
    }

    fun collidesPlayer(px: Float, py: Float, pz: Float): Boolean {
        val halfW = 0.30f
        val height = 1.75f
        val minX = floor(px - halfW).toInt()
        val maxX = floor(px + halfW).toInt()
        val minY = floor(py).toInt()
        val maxY = floor(py + height).toInt()
        val minZ = floor(pz - halfW).toInt()
        val maxZ = floor(pz + halfW).toInt()
        for (x in minX..maxX) {
            for (y in minY..maxY) {
                for (z in minZ..maxZ) {
                    if (isSolidAt(x, y, z)) return true
                }
            }
        }
        return false
    }

    fun raycast(
        ox: Float,
        oy: Float,
        oz: Float,
        dx: Float,
        dy: Float,
        dz: Float,
        maxDist: Float = 6.0f
    ): RaycastHit? {
        var vx = floor(ox).toInt()
        var vy = floor(oy).toInt()
        var vz = floor(oz).toInt()

        val stepX = if (dx >= 0) 1 else -1
        val stepY = if (dy >= 0) 1 else -1
        val stepZ = if (dz >= 0) 1 else -1

        val tDeltaX = if (dx == 0f) 1e6f else abs(1f / dx)
        val tDeltaY = if (dy == 0f) 1e6f else abs(1f / dy)
        val tDeltaZ = if (dz == 0f) 1e6f else abs(1f / dz)

        var tMaxX = if (dx == 0f) 1e6f else ((if (dx > 0) vx + 1f - ox else ox - vx) * tDeltaX)
        var tMaxY = if (dy == 0f) 1e6f else ((if (dy > 0) vy + 1f - oy else oy - vy) * tDeltaY)
        var tMaxZ = if (dz == 0f) 1e6f else ((if (dz > 0) vz + 1f - oz else oz - vz) * tDeltaZ)

        var nx = 0
        var ny = 0
        var nz = 0
        var dist = 0f

        while (dist <= maxDist) {
            if (inVerticalBounds(vy)) {
                val b = getBlock(vx, vy, vz)
                if (b.solid || b == BlockType.TORCH || b == BlockType.REDSTONE_WIRE ||
                    b == BlockType.REDSTONE_WIRE_ON || b == BlockType.REDSTONE_TORCH ||
                    b == BlockType.LEVER_OFF || b == BlockType.LEVER_ON
                ) {
                    return RaycastHit(vx, vy, vz, nx, ny, nz, b, dist)
                }
            }
            if (tMaxX < tMaxY && tMaxX < tMaxZ) {
                dist = tMaxX
                tMaxX += tDeltaX
                vx += stepX
                nx = -stepX; ny = 0; nz = 0
            } else if (tMaxY < tMaxZ) {
                dist = tMaxY
                tMaxY += tDeltaY
                vy += stepY
                nx = 0; ny = -stepY; nz = 0
            } else {
                dist = tMaxZ
                tMaxZ += tDeltaZ
                vz += stepZ
                nx = 0; ny = 0; nz = -stepZ
            }
        }
        return null
    }

    data class BlockCoord(val x: Int, val y: Int, val z: Int)

    data class RedstoneEvalResult(
        val ignitedTnts: List<BlockCoord>,
        val activeDispensers: List<BlockCoord>
    )

    fun evaluateRedstoneAround(centerX: Float, centerZ: Float, chunkRadius: Int = 2): RedstoneEvalResult {
        val pcx = Math.floorDiv(floor(centerX).toInt(), CHUNK_SIZE)
        val pcz = Math.floorDiv(floor(centerZ).toInt(), CHUNK_SIZE)

        val powerSources = ArrayList<BlockCoord>()
        val wires = ArrayList<BlockCoord>()
        val lamps = ArrayList<BlockCoord>()
        val pistons = ArrayList<BlockCoord>()
        val tnts = ArrayList<BlockCoord>()
        val dispensers = ArrayList<BlockCoord>()

        for (cz in (pcz - chunkRadius)..(pcz + chunkRadius)) {
            for (cx in (pcx - chunkRadius)..(pcx + chunkRadius)) {
                val chunk = chunks[chunkKey(cx, cz)] ?: continue
                val baseX = cx * CHUNK_SIZE
                val baseZ = cz * CHUNK_SIZE
                for (y in 1 until WORLD_HEIGHT - 1) {
                    for (lz in 0 until CHUNK_SIZE) {
                        for (lx in 0 until CHUNK_SIZE) {
                            when (chunk.get(lx, y, lz)) {
                                BlockType.REDSTONE_TORCH, BlockType.LEVER_ON ->
                                    powerSources.add(BlockCoord(baseX + lx, y, baseZ + lz))
                                BlockType.REDSTONE_WIRE, BlockType.REDSTONE_WIRE_ON ->
                                    wires.add(BlockCoord(baseX + lx, y, baseZ + lz))
                                BlockType.REDSTONE_LAMP, BlockType.REDSTONE_LAMP_ON ->
                                    lamps.add(BlockCoord(baseX + lx, y, baseZ + lz))
                                BlockType.PISTON, BlockType.PISTON_EXTENDED ->
                                    pistons.add(BlockCoord(baseX + lx, y, baseZ + lz))
                                BlockType.TNT ->
                                    tnts.add(BlockCoord(baseX + lx, y, baseZ + lz))
                                BlockType.DISPENSER ->
                                    dispensers.add(BlockCoord(baseX + lx, y, baseZ + lz))
                                else -> {}
                            }
                        }
                    }
                }
            }
        }

        // BFS from active Redstone Torches & ON Levers through wires up to 15 signal strength
        val poweredSignal = HashMap<BlockCoord, Int>()
        val queue = ArrayDeque<Pair<BlockCoord, Int>>()
        for (src in powerSources) {
            poweredSignal[src] = 15
            queue.addLast(src to 15)
        }

        fun isWireAt(x: Int, y: Int, z: Int): Boolean {
            val b = getBlock(x, y, z)
            return b == BlockType.REDSTONE_WIRE || b == BlockType.REDSTONE_WIRE_ON
        }

        val cardinals = arrayOf(
            intArrayOf(1, 0, 0), intArrayOf(-1, 0, 0),
            intArrayOf(0, 1, 0), intArrayOf(0, -1, 0),
            intArrayOf(0, 0, 1), intArrayOf(0, 0, -1)
        )
        val horizontals = arrayOf(
            intArrayOf(1, 0), intArrayOf(-1, 0),
            intArrayOf(0, 1), intArrayOf(0, -1)
        )

        while (queue.isNotEmpty()) {
            val (cur, strength) = queue.removeFirst()
            if (strength <= 1) continue
            val nextStr = strength - 1

            for (d in cardinals) {
                val nx = cur.x + d[0]
                val ny = cur.y + d[1]
                val nz = cur.z + d[2]
                if (!inVerticalBounds(ny)) continue
                if (isWireAt(nx, ny, nz)) {
                    val nc = BlockCoord(nx, ny, nz)
                    if ((poweredSignal[nc] ?: 0) < nextStr) {
                        poweredSignal[nc] = nextStr
                        queue.addLast(nc to nextStr)
                    }
                }
            }
            // Allow Redstone wire to climb or descend 1-block steps
            for (h in horizontals) {
                for (dy in intArrayOf(1, -1)) {
                    val nx = cur.x + h[0]
                    val ny = cur.y + dy
                    val nz = cur.z + h[1]
                    if (!inVerticalBounds(ny)) continue
                    if (isWireAt(nx, ny, nz)) {
                        val nc = BlockCoord(nx, ny, nz)
                        if ((poweredSignal[nc] ?: 0) < nextStr) {
                            poweredSignal[nc] = nextStr
                            queue.addLast(nc to nextStr)
                        }
                    }
                }
            }
        }

        fun isDevicePowered(c: BlockCoord): Boolean {
            for (d in cardinals) {
                val n = BlockCoord(c.x + d[0], c.y + d[1], c.z + d[2])
                if ((poweredSignal[n] ?: 0) > 0) return true
            }
            return false
        }

        // Update wire visual state
        for (w in wires) {
            val lit = (poweredSignal[w] ?: 0) > 0
            val expected = if (lit) BlockType.REDSTONE_WIRE_ON else BlockType.REDSTONE_WIRE
            if (getBlock(w.x, w.y, w.z) != expected) {
                setBlockAndRecord(w.x, w.y, w.z, expected)
            }
        }

        // Update Redstone Lamps
        for (lamp in lamps) {
            val lit = isDevicePowered(lamp)
            val expected = if (lit) BlockType.REDSTONE_LAMP_ON else BlockType.REDSTONE_LAMP
            if (getBlock(lamp.x, lamp.y, lamp.z) != expected) {
                setBlockAndRecord(lamp.x, lamp.y, lamp.z, expected)
            }
        }

        // Update Pistons (push 1 block upward or extend/retract Piston Arm)
        for (p in pistons) {
            val powered = isDevicePowered(p)
            val current = getBlock(p.x, p.y, p.z)
            if (powered && current == BlockType.PISTON && inVerticalBounds(p.y + 1)) {
                val above = getBlock(p.x, p.y + 1, p.z)
                if (above == BlockType.AIR) {
                    setBlockAndRecord(p.x, p.y + 1, p.z, BlockType.PISTON_HEAD)
                    setBlockAndRecord(p.x, p.y, p.z, BlockType.PISTON_EXTENDED)
                } else if (above != BlockType.BEDROCK && above != BlockType.LAUNCHPAD &&
                    above != BlockType.PISTON_HEAD && inVerticalBounds(p.y + 2) &&
                    getBlock(p.x, p.y + 2, p.z) == BlockType.AIR
                ) {
                    setBlockAndRecord(p.x, p.y + 2, p.z, above)
                    setBlockAndRecord(p.x, p.y + 1, p.z, BlockType.PISTON_HEAD)
                    setBlockAndRecord(p.x, p.y, p.z, BlockType.PISTON_EXTENDED)
                }
            } else if (!powered && current == BlockType.PISTON_EXTENDED) {
                if (inVerticalBounds(p.y + 1) && getBlock(p.x, p.y + 1, p.z) == BlockType.PISTON_HEAD) {
                    setBlockAndRecord(p.x, p.y + 1, p.z, BlockType.AIR)
                }
                setBlockAndRecord(p.x, p.y, p.z, BlockType.PISTON)
            }
        }

        // Collect newly energized TNT & powered Dispensers
        val ignitedTnts = tnts.filter { isDevicePowered(it) }
        val activeDispensers = dispensers.filter { isDevicePowered(it) }
        return RedstoneEvalResult(ignitedTnts = ignitedTnts, activeDispensers = activeDispensers)
    }
}
