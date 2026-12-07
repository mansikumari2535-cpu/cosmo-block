package com.example.engine

import com.example.PlatformSyncLock
import com.example.createPlatformConcurrentMap
import com.example.data.BlockType
import com.example.data.PlanetDef
import com.example.floorDivInt
import com.example.floorModInt
import com.example.withPlatformLock
import kotlin.math.abs

class PlanetWorld(
    val planet: PlanetDef,
    val seed: Long = 133742L,
    initialDeltas: Map<String, Long> = emptyMap()
) : ChunkMesher.WorldBlockAccess {
    companion object {
        const val CHUNK_SIZE = 16
        const val CHUNK_HEIGHT = 128
        const val ACTIVE_CHUNK_RADIUS = 5
        const val ANCIENT_CITY_FLOOR_Y = 10
        const val ANCIENT_CITY_ROOF_Y = 23
        const val ANCIENT_CITY_RADIUS = 18
        fun chunkKey(cx: Int, cz: Int): Long = (cx.toLong() shl 32) or (cz.toLong() and 0xFFFFFFFFL)
        fun deltaKey(wx: Int, wy: Int, wz: Int): String = "${wx}_${wy}_${wz}"
    }

    val ancientCityCenterX: Int = 40 + ((abs(seed) % 3L).toInt() * 8)
    val ancientCityCenterZ: Int = 36 + (((abs(seed) / 3L) % 3L).toInt() * 8)

    fun isAncientCityColumn(wx: Int, wz: Int): Boolean {
        if (planet.id != "earth") return false
        return abs(wx - ancientCityCenterX) <= ANCIENT_CITY_RADIUS &&
            abs(wz - ancientCityCenterZ) <= ANCIENT_CITY_RADIUS
    }

    fun isInsideAncientCity(wx: Int, wy: Int, wz: Int): Boolean {
        return isAncientCityColumn(wx, wz) && wy in (ANCIENT_CITY_FLOOR_Y - 1)..(ANCIENT_CITY_ROOF_Y + 1)
    }

    fun getBiomeAt(wx: Int, wy: Int, wz: Int): BiomeType {
        if (isInsideAncientCity(wx, wy, wz)) return BiomeType.DEEP_DARK
        return getBiomeAt(wx, wz)
    }

    val deltas: MutableMap<String, Long> = createPlatformConcurrentMap<String, Long>().apply {
        putAll(initialDeltas)
    }
    private val chunkMap = createPlatformConcurrentMap<Long, ChunkData>()
    private val chunkMapLock = PlatformSyncLock()
    private val dirtyChunks = createPlatformConcurrentMap<Long, Boolean>()

    init {
        ensureChunksAround(0f, 0f, 1)
    }

    fun isChunkDirty(cx: Int, cz: Int): Boolean = dirtyChunks[chunkKey(cx, cz)] ?: true
    fun clearChunkDirty(cx: Int, cz: Int) { dirtyChunks[chunkKey(cx, cz)] = false }
    fun markChunkDirty(cx: Int, cz: Int) { dirtyChunks[chunkKey(cx, cz)] = true }
    fun buildChunkMesh(cx: Int, cz: Int): ChunkMeshArrays = ChunkMesher.buildChunkArrays(this, cx, cz)

    class ChunkData(
        val cx: Int,
        val cz: Int,
        val blocks: ByteArray = ByteArray(16 * 128 * 16),
        val light: ByteArray = ByteArray(16 * 128 * 16) { 15 }
    ) {
        fun getBlock(x: Int, y: Int, z: Int): Int {
            if (y !in 0 until 128) return 0
            val idx = (y * 16 + z) * 16 + x
            return blocks[idx].toInt() and 0xFF
        }

        fun setBlock(x: Int, y: Int, z: Int, id: Int) {
            if (y !in 0 until 128) return
            val idx = (y * 16 + z) * 16 + x
            blocks[idx] = id.toByte()
        }

        fun getLight(x: Int, y: Int, z: Int): Int {
            if (y !in 0 until 128) return 15
            val idx = (y * 16 + z) * 16 + x
            return light[idx].toInt() and 0xF
        }

        fun setLight(x: Int, y: Int, z: Int, l: Int) {
            if (y !in 0 until 128) return
            val idx = (y * 16 + z) * 16 + x
            light[idx] = l.coerceIn(0, 15).toByte()
        }
    }

    fun chunkKey(cx: Int, cz: Int): Long = Companion.chunkKey(cx, cz)

    fun ensureChunksAround(px: Float, pz: Float, radius: Int = ACTIVE_CHUNK_RADIUS) {
        val pcx = floorDivInt(kotlin.math.floor(px).toInt(), CHUNK_SIZE)
        val pcz = floorDivInt(kotlin.math.floor(pz).toInt(), CHUNK_SIZE)
        for (cz in (pcz - radius)..(pcz + radius)) {
            for (cx in (pcx - radius)..(pcx + radius)) {
                getChunk(cx, cz, generateIfMissing = true)
            }
        }
    }

    fun getChunk(cx: Int, cz: Int, generateIfMissing: Boolean = true): ChunkData? {
        val key = chunkKey(cx, cz)
        withPlatformLock(chunkMapLock) {
            chunkMap[key]?.let { return it }
        }
        if (!generateIfMissing) return null
        val newChunk = generateChunk(cx, cz)
        withPlatformLock(chunkMapLock) {
            chunkMap[key]?.let { return it }
            chunkMap[key] = newChunk
        }
        return newChunk
    }

    fun getBiomeAt(wx: Int, wz: Int): BiomeType {
        return when (planet.id) {
            "earth" -> {
                val moisture = VoxelNoise.value2D(wx * 0.007f, wz * 0.007f, seed + 404L)
                val temp = VoxelNoise.value2D(wx * 0.006f, wz * 0.006f, seed + 808L)
                when {
                    temp < 0.25f -> BiomeType.SNOWY_TUNDRA
                    temp > 0.76f && moisture < 0.45f -> BiomeType.DESERT
                    moisture > 0.56f -> BiomeType.FOREST
                    else -> BiomeType.PLAINS
                }
            }
            "nether" -> BiomeType.NETHER_WASTES
            "end" -> {
                val zone = VoxelNoise.value2D(wx * 0.014f, wz * 0.014f, seed + 2027L)
                when {
                    zone < 0.30f -> BiomeType.VOID_CRYSTAL_SANCTUARY
                    zone < 0.58f -> BiomeType.LUMINOUS_FLORA_GROVE
                    zone < 0.80f -> BiomeType.ABYSSAL_OBSIDIAN_SPIRES
                    else -> BiomeType.END_BARRENS
                }
            }
            "moon" -> BiomeType.LUNAR_CRATERS
            "mercury" -> BiomeType.MERCURY_BASALT_PLAINS
            "venus" -> BiomeType.VENUS_SULFUR_SEAS
            "mars" -> BiomeType.MARTIAN_CANYONS
            "jupiter" -> BiomeType.JUPITER_RED_STORMS
            "saturn" -> BiomeType.SATURN_RING_PLATEAUS
            "uranus" -> BiomeType.URANUS_METHANE_GLACIERS
            "neptune" -> BiomeType.NEPTUNE_AZURE_ABYSS
            "sun" -> BiomeType.SOLAR_CORONA
            else -> BiomeType.COSMIC
        }
    }

    private fun generateChunk(cx: Int, cz: Int): ChunkData {
        val chunk = ChunkData(cx, cz)
        val startX = cx * CHUNK_SIZE
        val startZ = cz * CHUNK_SIZE

        for (x in 0 until CHUNK_SIZE) {
            val wx = startX + x
            for (z in 0 until CHUNK_SIZE) {
                val wz = startZ + z
                val biome = getBiomeAt(wx, wz)
                val height = computeColumnHeight(wx, wz, biome)

                for (y in 0 until CHUNK_HEIGHT) {
                    val id = when {
                        y == 0 -> BlockType.BEDROCK.id
                        y <= height -> {
                            val block = pickStrataBlock(wx, y, wz, height, biome)
                            block.id
                        }
                        planet.id == "earth" && y <= 33 -> BlockType.WATER.id
                        planet.id == "neptune" && y <= 28 -> BlockType.WATER.id
                        planet.id == "venus" && y <= 24 -> BlockType.LAVA.id
                        planet.id == "mercury" && y <= 20 -> BlockType.LAVA.id
                        planet.id == "nether" && y <= 24 -> BlockType.LAVA.id
                        planet.id == "sun" && y <= 22 -> BlockType.LAVA.id
                        else -> BlockType.AIR.id
                    }
                    chunk.setBlock(x, y, z, id)
                    val lightVal = if (y >= height) 15 else (4 + (y / 8)).coerceIn(4, 14)
                    chunk.setLight(x, y, z, lightVal)
                }

                // Earth trees & cactus
                if (planet.id == "earth" && height > 34 && (abs(wx) > 7 || abs(wz) > 7)) {
                    val treeRoll = hashCoord(wx, wz, seed + 515L)
                    if (biome == BiomeType.FOREST && treeRoll % 37 == 0) {
                        placeTree(chunk, x, height + 1, z, BlockType.OAK_LOG.id, BlockType.OAK_LEAVES.id)
                    } else if (biome == BiomeType.PLAINS && treeRoll % 97 == 0) {
                        placeTree(chunk, x, height + 1, z, BlockType.BIRCH_LOG.id, BlockType.BIRCH_LEAVES.id)
                    } else if (biome == BiomeType.SNOWY_TUNDRA && treeRoll % 67 == 0) {
                        placeTree(chunk, x, height + 1, z, BlockType.SPRUCE_LOG.id, BlockType.SPRUCE_LEAVES.id)
                    } else if (biome == BiomeType.DESERT && treeRoll % 71 == 0) {
                        for (cy in 1..3) chunk.setBlock(x, height + cy, z, BlockType.CACTUS.id)
                    }
                } else if ((abs(wx) > 8 || abs(wz) > 8) && height in 24..72) {
                    // Extraterrestrial crystalline spires & monolith formations per planet
                    val featureRoll = hashCoord(wx, wz, seed + planet.orderIndex * 613L)
                    when (planet.id) {
                        "saturn" -> if (featureRoll % 89 == 0) {
                            for (cy in 1..4) chunk.setBlock(x, height + cy, z, BlockType.RING_ICE.id)
                        }
                        "uranus" -> if (featureRoll % 79 == 0) {
                            for (cy in 1..3) chunk.setBlock(x, height + cy, z, BlockType.METHANE_CRYSTAL.id)
                        }
                        "neptune" -> if (height > 29 && featureRoll % 97 == 0) {
                            chunk.setBlock(x, height + 1, z, BlockType.ICE.id)
                            chunk.setBlock(x, height + 2, z, BlockType.TRIDENTITE_ORE.id)
                        }
                        "venus" -> if (height > 25 && featureRoll % 83 == 0) {
                            chunk.setBlock(x, height + 1, z, BlockType.ACID_CLOUDSTONE.id)
                            chunk.setBlock(x, height + 2, z, BlockType.GLOWSTONE.id)
                        }
                        "jupiter" -> if (featureRoll % 101 == 0) {
                            for (cy in 1..3) chunk.setBlock(x, height + cy, z, BlockType.JUPITER_STORMSTONE.id)
                            chunk.setBlock(x, height + 4, z, BlockType.METALLIC_HYDROGEN.id)
                        }
                        "mercury" -> if (height > 21 && featureRoll % 93 == 0) {
                            chunk.setBlock(x, height + 1, z, BlockType.MERCURY_BASALT.id)
                            chunk.setBlock(x, height + 2, z, BlockType.SUNFIRE_QUARTZ.id)
                        }
                        "end" -> when {
                            biome == BiomeType.VOID_CRYSTAL_SANCTUARY && featureRoll % 53 == 0 -> {
                                val h = 2 + (featureRoll % 3)
                                for (cy in 1..h) chunk.setBlock(x, height + cy, z, BlockType.VOID_CRYSTAL.id)
                            }
                            biome == BiomeType.LUMINOUS_FLORA_GROVE && featureRoll % 37 == 0 -> {
                                chunk.setBlock(x, height + 1, z, BlockType.LUMINOUS_FLORA.id)
                                if (featureRoll % 2 == 0) chunk.setBlock(x, height + 2, z, BlockType.LUMINOUS_FLORA.id)
                            }
                            biome == BiomeType.ABYSSAL_OBSIDIAN_SPIRES && featureRoll % 73 == 0 -> {
                                val h = 4 + (featureRoll % 5)
                                for (cy in 1..h) chunk.setBlock(x, height + cy, z, BlockType.OBSIDIAN.id)
                                chunk.setBlock(x, height + h + 1, z, BlockType.GLOWSTONE.id)
                            }
                            featureRoll % 109 == 0 -> {
                                for (cy in 1..3) chunk.setBlock(x, height + cy, z, BlockType.ABYSSAL_SPIRES.id)
                            }
                        }
                    }
                }
            }
        }

        generateStructuresAndStarterPads(chunk, cx, cz)
        generateAncientCityStructure(chunk, cx, cz)
        applySavedDeltasForChunk(chunk, cx, cz)
        dirtyChunks[chunkKey(cx, cz)] = true
        return chunk
    }

    private fun pickStrataBlock(wx: Int, y: Int, wz: Int, surfaceY: Int, biome: BiomeType): BlockType {
        if (y == surfaceY) {
            return when (planet.id) {
                "earth" -> when {
                    surfaceY <= 33 -> BlockType.SAND
                    biome == BiomeType.SNOWY_TUNDRA -> BlockType.SNOW_GRASS
                    biome == BiomeType.DESERT -> BlockType.SAND
                    else -> BlockType.GRASS
                }
                "nether" -> {
                    val soulVal = VoxelNoise.fbm2D(wx * 0.032f, wz * 0.032f, seed + 1701L, octaves = 2)
                    when {
                        soulVal > 0.65f -> BlockType.SOUL_SAND
                        soulVal > 0.56f -> BlockType.SOUL_SOIL
                        else -> planet.surfaceBlock
                    }
                }
                "venus" -> if (surfaceY <= 25) BlockType.VENUS_BASALT else BlockType.ACID_CLOUDSTONE
                "saturn" -> if (surfaceY >= 46) BlockType.RING_ICE else BlockType.SATURN_GOLDSTONE
                "uranus" -> if (surfaceY >= 45) BlockType.METHANE_CRYSTAL else BlockType.URANUS_ICE
                "neptune" -> if (surfaceY <= 28) BlockType.ICE else BlockType.NEPTUNE_SLATE
                "end" -> when (biome) {
                    BiomeType.VOID_CRYSTAL_SANCTUARY -> if (surfaceY >= 40) BlockType.VOID_CRYSTAL else BlockType.ABYSSAL_SPIRES
                    BiomeType.LUMINOUS_FLORA_GROVE -> if (surfaceY % 3 == 0) BlockType.LUMINOUS_FLORA else BlockType.END_STONE
                    BiomeType.ABYSSAL_OBSIDIAN_SPIRES -> BlockType.ABYSSAL_SPIRES
                    else -> BlockType.END_STONE
                }
                else -> planet.surfaceBlock
            }
        }
        if (y > surfaceY - 3) {
            return when (planet.id) {
                "earth" -> if (biome == BiomeType.DESERT || surfaceY <= 34) BlockType.SAND else BlockType.DIRT
                "nether" -> {
                    val soulVal = VoxelNoise.fbm2D(wx * 0.032f, wz * 0.032f, seed + 1701L, octaves = 2)
                    when {
                        soulVal > 0.65f -> BlockType.SOUL_SAND
                        soulVal > 0.56f -> BlockType.SOUL_SOIL
                        else -> planet.fillBlock
                    }
                }
                else -> planet.fillBlock
            }
        }

        // Cave carving (keep Ancient City shell intact so surface & cavern ceiling don't collapse)
        val cave = VoxelNoise.fbm2D((wx + y * 2) * 0.06f, (wz - y * 2) * 0.06f, seed + 901L, octaves = 2)
        val protectedAncientShell = isAncientCityColumn(wx, wz) && y in (ANCIENT_CITY_FLOOR_Y - 2)..(ANCIENT_CITY_ROOF_Y + 3)
        if (!protectedAncientShell && y in 4..(surfaceY - 5) && cave > 0.77f) {
            return BlockType.AIR
        }

        val oreHash = hashCoord(wx * 31 + y, wz * 17 - y, seed + y * 13L)
        return when (planet.id) {
            "earth" -> when {
                y < 18 && oreHash % 64 == 0 -> BlockType.DIAMOND_ORE
                y < 24 && oreHash % 83 == 0 -> BlockType.EMERALD_ORE
                y < 26 && oreHash % 43 == 0 -> BlockType.REDSTONE_ORE
                y < 30 && oreHash % 53 == 0 -> BlockType.LAPIS_ORE
                y < 34 && oreHash % 41 == 0 -> BlockType.GOLD_ORE
                y < 42 && oreHash % 23 == 0 -> BlockType.IRON_ORE
                oreHash % 29 == 0 -> BlockType.COPPER_ORE
                oreHash % 17 == 0 -> BlockType.COAL_ORE
                y < 16 -> BlockType.DEEPSLATE
                else -> BlockType.STONE
            }
            "nether" -> {
                val soulVal = VoxelNoise.fbm2D(wx * 0.032f, wz * 0.032f, seed + 1701L, octaves = 2)
                when {
                    y >= surfaceY - 5 && soulVal > 0.65f -> BlockType.SOUL_SAND
                    y >= surfaceY - 5 && soulVal > 0.56f -> BlockType.SOUL_SOIL
                    oreHash % 29 == 0 -> BlockType.GLOWSTONE
                    oreHash % 41 == 0 -> BlockType.GOLD_ORE
                    oreHash % 47 == 0 -> BlockType.SOUL_SAND
                    else -> BlockType.NETHERRACK
                }
            }
            "end" -> when {
                oreHash % 31 == 0 -> BlockType.VOID_CRYSTAL
                oreHash % 41 == 0 -> BlockType.ABYSSAL_SPIRES
                oreHash % 53 == 0 -> BlockType.OBSIDIAN
                else -> BlockType.END_STONE
            }
            "moon" -> when {
                y < 26 && oreHash % 23 == 0 -> BlockType.TITANIUM_ORE
                y < 22 && oreHash % 31 == 0 -> BlockType.HELIUM_CRYSTAL
                else -> BlockType.LUNAR_REGOLITH
            }
            "mercury" -> when {
                y < 26 && oreHash % 21 == 0 -> BlockType.SUNFIRE_QUARTZ
                y < 22 && oreHash % 29 == 0 -> BlockType.GOLD_ORE
                oreHash % 27 == 0 -> BlockType.IRON_ORE
                else -> BlockType.MERCURY_BASALT
            }
            "venus" -> when {
                y < 28 && oreHash % 19 == 0 -> BlockType.SULFUR_ORE
                y < 20 && oreHash % 37 == 0 -> BlockType.DIAMOND_ORE
                oreHash % 23 == 0 -> BlockType.COPPER_ORE
                else -> BlockType.VENUS_BASALT
            }
            "mars" -> when {
                y < 24 && oreHash % 29 == 0 -> BlockType.TITANIUM_ORE
                y < 18 && oreHash % 47 == 0 -> BlockType.SOLAR_CORE
                oreHash % 23 == 0 -> BlockType.IRON_ORE
                else -> BlockType.MARTIAN_ROCK
            }
            "jupiter" -> when {
                y < 26 && oreHash % 23 == 0 -> BlockType.METALLIC_HYDROGEN
                y < 22 && oreHash % 31 == 0 -> BlockType.REDSTONE_ORE
                oreHash % 29 == 0 -> BlockType.GOLD_ORE
                else -> BlockType.JUPITER_STORMSTONE
            }
            "saturn" -> when {
                y < 26 && oreHash % 23 == 0 -> BlockType.RING_ICE
                y < 22 && oreHash % 31 == 0 -> BlockType.HELIUM_CRYSTAL
                y < 18 && oreHash % 41 == 0 -> BlockType.DIAMOND_ORE
                else -> BlockType.SATURN_GOLDSTONE
            }
            "uranus" -> when {
                y < 26 && oreHash % 21 == 0 -> BlockType.METHANE_CRYSTAL
                y < 20 && oreHash % 37 == 0 -> BlockType.DIAMOND_ORE
                oreHash % 29 == 0 -> BlockType.ICE
                else -> BlockType.URANUS_ICE
            }
            "neptune" -> when {
                y < 26 && oreHash % 23 == 0 -> BlockType.TRIDENTITE_ORE
                y < 22 && oreHash % 29 == 0 -> BlockType.LAPIS_ORE
                y < 18 && oreHash % 43 == 0 -> BlockType.EMERALD_ORE
                else -> BlockType.NEPTUNE_SLATE
            }
            "sun" -> when {
                y < 28 && oreHash % 19 == 0 -> BlockType.SOLAR_CORE
                else -> BlockType.SOLAR_STONE
            }
            else -> planet.baseBlock
        }
    }

    private fun placeTree(chunk: ChunkData, lx: Int, baseY: Int, lz: Int, logId: Int, leavesId: Int) {
        if (baseY + 6 >= CHUNK_HEIGHT) return
        for (dy in 0..3) {
            chunk.setBlock(lx, baseY + dy, lz, logId)
        }
        for (dy in 2..4) {
            val r = if (dy == 4) 1 else 2
            for (dx in -r..r) {
                for (dz in -r..r) {
                    val tx = lx + dx
                    val tz = lz + dz
                    if (tx in 0 until CHUNK_SIZE && tz in 0 until CHUNK_SIZE) {
                        if (!(dx == 0 && dz == 0 && dy < 4) && chunk.getBlock(tx, baseY + dy, tz) == BlockType.AIR.id) {
                            chunk.setBlock(tx, baseY + dy, tz, leavesId)
                        }
                    }
                }
            }
        }
    }

    private fun computeColumnHeight(wx: Int, wz: Int, biome: BiomeType): Int {
        // Flatten near world spawn (0, 0) for starter camp & boss arena
        val distSq = wx * wx + wz * wz
        if (distSq <= 49) {
            return when (planet.id) {
                "end", "sun" -> 36
                else -> 37
            }
        }
        val n = VoxelNoise.fbm2D(wx * 0.014f, wz * 0.014f, seed + planet.orderIndex * 997L, octaves = 4)
        val raw = when (planet.id) {
            "earth" -> 33f + n * 18f + (if (biome == BiomeType.FOREST) 3f else 0f)
            "nether" -> 35f + n * 16f
            "end" -> 34f + n * 12f
            "moon" -> 35f + n * 14f
            "mercury" -> 32f + n * 19f
            "venus" -> 31f + n * 18f
            "mars" -> 34f + n * 17f
            "jupiter" -> 36f + n * 21f
            "saturn" -> 37f + n * 15f
            "uranus" -> 35f + n * 16f
            "neptune" -> 29f + n * 20f
            "sun" -> 34f + n * 13f
            else -> 36f + n * 10f
        }
        return raw.toInt().coerceIn(12, 100)
    }

    private fun generateStructuresAndStarterPads(chunk: ChunkData, cx: Int, cz: Int) {
        // Structures live around (0,0) which touches chunks (-1..0, -1..0)
        if (cx !in -1..0 || cz !in -1..0) return
        val startX = cx * CHUNK_SIZE
        val startZ = cz * CHUNK_SIZE

        fun putWorld(wx: Int, wy: Int, wz: Int, block: BlockType) {
            val lx = wx - startX
            val lz = wz - startZ
            if (lx in 0 until CHUNK_SIZE && lz in 0 until CHUNK_SIZE && wy in 1 until CHUNK_HEIGHT) {
                chunk.setBlock(lx, wy, lz, block.id)
            }
        }

        val baseY = if (planet.id == "end" || planet.id == "sun") 36 else 37
        val padBlock = when (planet.id) {
            "earth" -> BlockType.OAK_PLANKS
            "nether" -> BlockType.NETHERRACK
            "end" -> BlockType.END_STONE
            "moon" -> BlockType.STEEL_PLATING
            "mercury" -> BlockType.MERCURY_BASALT
            "venus" -> BlockType.VENUS_BASALT
            "mars" -> BlockType.MARTIAN_ROCK
            "jupiter" -> BlockType.JUPITER_STORMSTONE
            "saturn" -> BlockType.SATURN_GOLDSTONE
            "uranus" -> BlockType.URANUS_ICE
            "neptune" -> BlockType.NEPTUNE_SLATE
            "sun" -> BlockType.SOLAR_STONE
            else -> planet.surfaceBlock
        }

        // Starter platform centered at (0, baseY, 0) & clear airspace above
        for (wx in -4..4) {
            for (wz in -4..4) {
                putWorld(wx, baseY, wz, padBlock)
                for (wy in (baseY + 1)..(baseY + 8)) {
                    putWorld(wx, wy, wz, BlockType.AIR)
                }
            }
        }
        putWorld(0, baseY, -3, BlockType.LAUNCHPAD)

        if (planet.id == "earth") {
            // Earth Starter Camp: Upgrade Forge, Crafting Table, Furnace, Chest, Torch & Redstone Lever->Wire->Lamp demo
            putWorld(1, baseY + 1, -2, BlockType.UPGRADE_FORGE)
            putWorld(-1, baseY + 1, -2, BlockType.CRAFTING_TABLE)
            putWorld(-2, baseY + 1, -2, BlockType.FURNACE)
            putWorld(-3, baseY + 1, -2, BlockType.STORAGE_CHEST)
            putWorld(0, baseY + 1, -4, BlockType.TORCH)

            putWorld(3, baseY + 1, 0, BlockType.LEVER_OFF)
            putWorld(3, baseY + 1, 1, BlockType.REDSTONE_WIRE)
            putWorld(3, baseY + 1, 2, BlockType.REDSTONE_LAMP)
        } else {
            // Planet-specific outpost crafting/forge station + corner crystal/ore beacons
            putWorld(-2, baseY + 1, -2, BlockType.CRAFTING_TABLE)
            putWorld(2, baseY + 1, -2, BlockType.UPGRADE_FORGE)
            val beaconBlock = when (planet.id) {
                "mercury" -> BlockType.SUNFIRE_QUARTZ
                "venus" -> BlockType.SULFUR_ORE
                "moon" -> BlockType.HELIUM_CRYSTAL
                "mars" -> BlockType.RED_SAND
                "jupiter" -> BlockType.METALLIC_HYDROGEN
                "saturn" -> BlockType.RING_ICE
                "uranus" -> BlockType.METHANE_CRYSTAL
                "neptune" -> BlockType.TRIDENTITE_ORE
                "nether" -> BlockType.GLOWSTONE
                "end" -> BlockType.VOID_CRYSTAL
                "sun" -> BlockType.SOLAR_CORE
                else -> BlockType.GLOWSTONE
            }
            for ((bx, bz) in listOf(-4 to -4, 4 to -4, -4 to 4, 4 to 4)) {
                putWorld(bx, baseY + 1, bz, beaconBlock)
                putWorld(bx, baseY + 2, bz, beaconBlock)
            }
            if (planet.id == "end") {
                putWorld(4, baseY + 1, 0, BlockType.LUMINOUS_FLORA)
                putWorld(-4, baseY + 1, 0, BlockType.ABYSSAL_SPIRES)
            }
        }
    }

    private fun generateAncientCityStructure(chunk: ChunkData, cx: Int, cz: Int) {
        if (planet.id != "earth") return
        val startX = cx * CHUNK_SIZE
        val endX = startX + CHUNK_SIZE - 1
        val startZ = cz * CHUNK_SIZE
        val endZ = startZ + CHUNK_SIZE - 1

        val cityMinX = ancientCityCenterX - ANCIENT_CITY_RADIUS
        val cityMaxX = ancientCityCenterX + ANCIENT_CITY_RADIUS
        val cityMinZ = ancientCityCenterZ - ANCIENT_CITY_RADIUS
        val cityMaxZ = ancientCityCenterZ + ANCIENT_CITY_RADIUS
        if (endX < cityMinX || startX > cityMaxX || endZ < cityMinZ || startZ > cityMaxZ) return

        val floorY = ANCIENT_CITY_FLOOR_Y
        val roofY = ANCIENT_CITY_ROOF_Y

        fun setCityBlock(wx: Int, wy: Int, wz: Int, block: BlockType, light: Int = 8) {
            val lx = wx - startX
            val lz = wz - startZ
            if (lx in 0 until CHUNK_SIZE && lz in 0 until CHUNK_SIZE && wy in 1 until CHUNK_HEIGHT - 1) {
                chunk.setBlock(lx, wy, lz, block.id)
                chunk.setLight(lx, wy, lz, light)
            }
        }

        val overlapMinX = maxOf(startX, cityMinX)
        val overlapMaxX = minOf(endX, cityMaxX)
        val overlapMinZ = maxOf(startZ, cityMinZ)
        val overlapMaxZ = minOf(endZ, cityMaxZ)

        for (wx in overlapMinX..overlapMaxX) {
            val dx = wx - ancientCityCenterX
            for (wz in overlapMinZ..overlapMaxZ) {
                val dz = wz - ancientCityCenterZ
                val adx = abs(dx)
                val adz = abs(dz)
                val onWall = adx == ANCIENT_CITY_RADIUS || adz == ANCIENT_CITY_RADIUS
                val isTunnelMouth = onWall && ((adx <= 1) || (adz <= 1))
                val isMainPath = adx <= 2 || adz <= 2
                val sculkNoise = VoxelNoise.fbm2D(wx * 0.14f, wz * 0.14f, seed + 4409L, octaves = 2)

                // Reinforced Deepslate / Deepslate Brick subfloor
                setCityBlock(wx, floorY - 1, wz, BlockType.DEEPSLATE, 6)

                // Floor & Sculk infestation carpet
                val floorBlock = when {
                    onWall -> BlockType.DEEPSLATE_BRICKS
                    isMainPath && (adx == 2 || adz == 2) -> BlockType.REINFORCED_DEEPSLATE
                    isMainPath -> BlockType.DEEPSLATE_BRICKS
                    sculkNoise > 0.58f -> BlockType.SCULK
                    sculkNoise > 0.49f -> BlockType.SCULK_VEIN
                    else -> BlockType.DEEPSLATE_BRICKS
                }
                setCityBlock(wx, floorY, wz, floorBlock, 9)

                // Carve interior cavern + walls + vaulted roof
                for (wy in (floorY + 1) until roofY) {
                    val block = when {
                        isTunnelMouth && wy in (floorY + 1)..(floorY + 3) -> BlockType.AIR
                        onWall -> if ((wy + wx + wz) % 7 == 0) BlockType.SCULK_VEIN else BlockType.DEEPSLATE_BRICKS
                        else -> BlockType.AIR
                    }
                    setCityBlock(wx, wy, wz, block, 8)
                }
                setCityBlock(wx, roofY, wz, if (sculkNoise > 0.62f) BlockType.SCULK else BlockType.DEEPSLATE_BRICKS, 6)
                setCityBlock(wx, roofY + 1, wz, BlockType.DEEPSLATE, 5)

                // Structural vaulted pillars in quadrants with Soul Lanterns
                val isPillar = (adx in setOf(7, 13) && adz in setOf(7, 13))
                if (isPillar) {
                    for (wy in (floorY + 1) until roofY) {
                        setCityBlock(wx, wy, wz, BlockType.DEEPSLATE_BRICKS, 9)
                    }
                    setCityBlock(wx, floorY + 3, wz, BlockType.SOUL_LANTERN, 14)
                    setCityBlock(wx, floorY + 7, wz, BlockType.SOUL_LANTERN, 14)
                }

                // Scattered Sculk Catalysts, Sensors & Shriekers across outer plazas
                if (!onWall && !isMainPath && !isPillar && (adx > 4 || adz > 4)) {
                    val h = hashCoord(wx, wz, seed + 8811L)
                    when {
                        h % 47 == 0 && adx % 2 == 0 -> {
                            setCityBlock(wx, floorY, wz, BlockType.SCULK, 9)
                            setCityBlock(wx, floorY + 1, wz, BlockType.SCULK_SHRIEKER, 12)
                        }
                        h % 31 == 0 -> {
                            setCityBlock(wx, floorY, wz, BlockType.SCULK, 9)
                            setCityBlock(wx, floorY + 1, wz, BlockType.SCULK_SENSOR, 11)
                        }
                        h % 23 == 0 -> {
                            setCityBlock(wx, floorY, wz, BlockType.SCULK, 9)
                            setCityBlock(wx, floorY + 1, wz, BlockType.SCULK_CATALYST, 11)
                        }
                    }
                }
            }
        }

        // Central Reinforced Deepslate Warden Statue Archway + Soul Lanterns + Guaranteed Shriekers/Sensors
        for (dx in -4..4) {
            for (dz in -4..4) {
                val wx = ancientCityCenterX + dx
                val wz = ancientCityCenterZ + dz
                if (abs(dx) == 4 && abs(dz) == 4) {
                    setCityBlock(wx, floorY + 1, wz, BlockType.DEEPSLATE_BRICKS, 11)
                    setCityBlock(wx, floorY + 2, wz, BlockType.SOUL_LANTERN, 15)
                }
            }
        }
        // Monument frame at dz = -3, width dx in -3..3, height floorY+1 .. floorY+7
        for (dx in -3..3) {
            val wx = ancientCityCenterX + dx
            val wz = ancientCityCenterZ - 3
            setCityBlock(wx, floorY + 1, wz, BlockType.REINFORCED_DEEPSLATE, 12)
            setCityBlock(wx, floorY + 7, wz, BlockType.REINFORCED_DEEPSLATE, 12)
            if (abs(dx) == 3) {
                for (wy in (floorY + 2)..(floorY + 6)) {
                    setCityBlock(wx, wy, wz, BlockType.REINFORCED_DEEPSLATE, 12)
                }
            }
        }
        setCityBlock(ancientCityCenterX, floorY + 8, ancientCityCenterZ - 3, BlockType.SOUL_LANTERN, 15)

        // Guaranteed Sculk Shriekers, Sensors, Catalysts & Ancient Loot Chests
        val guarantees = listOf(
            Triple(-2, 1, 2) to BlockType.SCULK_SHRIEKER,
            Triple(2, 1, 2) to BlockType.SCULK_SHRIEKER,
            Triple(0, 1, -2) to BlockType.SCULK_SHRIEKER,
            Triple(-3, 1, -1) to BlockType.SCULK_SENSOR,
            Triple(3, 1, -1) to BlockType.SCULK_SENSOR,
            Triple(0, 1, 4) to BlockType.SCULK_SENSOR,
            Triple(-2, 1, -1) to BlockType.SCULK_CATALYST,
            Triple(2, 1, -1) to BlockType.SCULK_CATALYST,
            Triple(-10, 1, 10) to BlockType.STORAGE_CHEST,
            Triple(10, 1, -10) to BlockType.STORAGE_CHEST,
            Triple(10, 1, 10) to BlockType.SCULK_SHRIEKER,
            Triple(-10, 1, -10) to BlockType.SCULK_SENSOR
        )
        for ((offset, block) in guarantees) {
            val wx = ancientCityCenterX + offset.first
            val wy = floorY + offset.second
            val wz = ancientCityCenterZ + offset.third
            setCityBlock(wx, floorY, wz, BlockType.SCULK, 10)
            setCityBlock(wx, wy, wz, block, 13)
        }
    }

    private fun applySavedDeltasForChunk(chunk: ChunkData, cx: Int, cz: Int) {
        if (deltas.isEmpty()) return
        val minX = cx * CHUNK_SIZE
        val maxX = minX + CHUNK_SIZE - 1
        val minZ = cz * CHUNK_SIZE
        val maxZ = minZ + CHUNK_SIZE - 1
        for ((key, blockIdLong) in deltas) {
            val parts = key.split("_")
            if (parts.size != 3) continue
            val wx = parts[0].toIntOrNull() ?: continue
            val wy = parts[1].toIntOrNull() ?: continue
            val wz = parts[2].toIntOrNull() ?: continue
            if (wx in minX..maxX && wz in minZ..maxZ && wy in 0 until CHUNK_HEIGHT) {
                chunk.setBlock(wx - minX, wy, wz - minZ, blockIdLong.toInt())
            }
        }
    }

    private fun hashCoord(x: Int, z: Int, seedVal: Long): Int {
        var h = (x * 73856093) xor (z * 19349663) xor seedVal.toInt()
        h = (h xor (h ushr 13)) * 1274126177
        return abs(h)
    }

    override fun getBlockId(wx: Int, wy: Int, wz: Int): Int {
        if (wy !in 0 until CHUNK_HEIGHT) return 0
        val cx = floorDivInt(wx, CHUNK_SIZE)
        val cz = floorDivInt(wz, CHUNK_SIZE)
        val lx = floorModInt(wx, CHUNK_SIZE)
        val lz = floorModInt(wz, CHUNK_SIZE)
        val chunk = getChunk(cx, cz, generateIfMissing = true) ?: return 0
        return chunk.getBlock(lx, wy, lz)
    }

    fun getBlock(wx: Int, wy: Int, wz: Int): BlockType = BlockType.fromId(getBlockId(wx, wy, wz))

    fun setBlockId(wx: Int, wy: Int, wz: Int, id: Int) {
        if (wy !in 0 until CHUNK_HEIGHT) return
        val cx = floorDivInt(wx, CHUNK_SIZE)
        val cz = floorDivInt(wz, CHUNK_SIZE)
        val lx = floorModInt(wx, CHUNK_SIZE)
        val lz = floorModInt(wz, CHUNK_SIZE)
        val chunk = getChunk(cx, cz, generateIfMissing = true) ?: return
        chunk.setBlock(lx, wy, lz, id)
        markChunkDirty(cx, cz)
        if (lx == 0) markChunkDirty(cx - 1, cz)
        if (lx == CHUNK_SIZE - 1) markChunkDirty(cx + 1, cz)
        if (lz == 0) markChunkDirty(cx, cz - 1)
        if (lz == CHUNK_SIZE - 1) markChunkDirty(cx, cz + 1)
    }

    fun setBlockAndRecord(wx: Int, wy: Int, wz: Int, block: BlockType) {
        if (wy !in 0 until CHUNK_HEIGHT) return
        setBlockId(wx, wy, wz, block.id)
        deltas[deltaKey(wx, wy, wz)] = block.id.toLong()
    }

    override fun getBlockLight(wx: Int, wy: Int, wz: Int): Int {
        if (wy !in 0 until CHUNK_HEIGHT) return 15
        val cx = floorDivInt(wx, CHUNK_SIZE)
        val cz = floorDivInt(wz, CHUNK_SIZE)
        val lx = floorModInt(wx, CHUNK_SIZE)
        val lz = floorModInt(wz, CHUNK_SIZE)
        val chunk = getChunk(cx, cz, generateIfMissing = true) ?: return 15
        return chunk.getLight(lx, wy, lz)
    }

    fun findSurfaceHeight(wx: Int, wz: Int): Int {
        for (y in (CHUNK_HEIGHT - 2) downTo 1) {
            val b = getBlock(wx, y, wz)
            if (b.solid) return y
        }
        return 37
    }

    fun findGroundHeightBelow(wx: Int, startY: Int, wz: Int): Int {
        val cappedStart = startY.coerceIn(1, CHUNK_HEIGHT - 2)
        for (y in cappedStart downTo 1) {
            val b = getBlock(wx, y, wz)
            if (b.solid) return y
        }
        return findSurfaceHeight(wx, wz)
    }
}
