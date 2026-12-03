package com.example

import com.example.data.BlockType
import com.example.data.EnderPokemonPokedex
import com.example.data.GameCatalog
import com.example.data.ProfileCodec
import com.example.engine.DayNightAtmosphere
import com.example.engine.GameSimulation
import com.example.engine.MobKind
import com.example.engine.MobTextureAtlas
import com.example.engine.PlanetWorld
import com.example.engine.VoxelTextureAtlas
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class SharedCoreTest {
    @Test
    fun testPokedexCompleteness() {
        assertEquals(1025, EnderPokemonPokedex.allPokemon.size)
        val charizard = EnderPokemonPokedex.getByDex(6)
        assertEquals("Charizard", charizard.name)
        val pecharunt = EnderPokemonPokedex.getByDex(1025)
        assertEquals("Pecharunt", pecharunt.name)
    }

    @Test
    fun testAtmosphereCompute() {
        for (planet in GameCatalog.planets) {
            val atmos = DayNightAtmosphere.compute(planet, 0.25f)
            assertTrue(atmos.ambientR >= 0f && atmos.ambientR <= 1.2f, "Bad ambient for ${planet.id}")
            assertTrue(atmos.skyTopB >= 0f, "Bad skyTopB for ${planet.id}")
        }
    }

    @Test
    fun testProfileCodecRoundtrip() {
        val slots = ProfileCodec.decodeSlots("OAK_PLANKS:16;;TORCH:8", 36)
        assertEquals("OAK_PLANKS", slots[0].itemId)
        assertEquals(16, slots[0].count)
        assertEquals("TORCH", slots[2].itemId)
        assertEquals(8, slots[2].count)

        val encoded = ProfileCodec.encodeSlots(slots)
        assertTrue(encoded.contains("OAK_PLANKS:16"))
    }

    @Test
    fun testAllNineSolarSystemWorldsPlusDimensionsPresentAndDistinct() {
        val expectedIds = listOf(
            "mercury", "venus", "earth", "moon", "mars",
            "jupiter", "saturn", "uranus", "neptune",
            "nether", "end", "sun"
        )
        assertEquals(12, GameCatalog.planets.size)
        for (id in expectedIds) {
            assertEquals(id, GameCatalog.getPlanet(id).id)
        }

        val earthWorld = PlanetWorld(GameCatalog.getPlanet("earth"), 1001L)
        val marsWorld = PlanetWorld(GameCatalog.getPlanet("mars"), 2002L)
        val jupiterWorld = PlanetWorld(GameCatalog.getPlanet("jupiter"), 3003L)
        // Outer terrain at (24, 24) outside starter pad must reflect each world's native blocks
        val earthBlock = earthWorld.getBlock(24, earthWorld.findSurfaceHeight(24, 24), 24)
        val marsBlock = marsWorld.getBlock(24, marsWorld.findSurfaceHeight(24, 24), 24)
        val jupiterBlock = jupiterWorld.getBlock(24, jupiterWorld.findSurfaceHeight(24, 24), 24)
        assertNotEquals(earthBlock, marsBlock)
        assertEquals(BlockType.RED_SAND, marsBlock)
        assertEquals(BlockType.JUPITER_STORMSTONE, jupiterBlock)

        // Independent deltas must never leak between planets
        marsWorld.setBlockAndRecord(18, 42, 18, BlockType.SOLAR_CORE)
        assertEquals(BlockType.AIR, earthWorld.getBlock(18, 42, 18))
    }

    @Test
    fun testNonEarthPlanetsHaveUniqueVillainsNoOverworldZombies() {
        for (planet in GameCatalog.planets) {
            val roster = GameSimulation.enemiesForPlanet(planet.id)
            assertTrue(roster.isNotEmpty(), "Roster empty for ${planet.id}")
            if (planet.id != "earth") {
                assertTrue(MobKind.ZOMBIE !in roster, "Zombie leaked into ${planet.id}")
                assertTrue(MobKind.SKELETON !in roster, "Skeleton leaked into ${planet.id}")
                assertTrue(MobKind.CREEPER !in roster, "Creeper leaked into ${planet.id}")
            }
            for (mob in roster) {
                assertTrue(mob.bodyTileId in 0..MobTextureAtlas.MAX_TILE_ID, "Mob ${mob.name} tile out of bounds")
            }
        }
        // Check texture atlas bounds for every BlockType
        for (b in BlockType.entries) {
            if (b == BlockType.AIR) continue
            for (face in VoxelTextureAtlas.BlockFace.entries) {
                val rect = VoxelTextureAtlas.getUVBounds(VoxelTextureAtlas.getTileId(b, face))
                assertTrue(rect.u1 <= 1f && rect.v1 <= 1f, "Tile OOB for $b")
            }
        }
    }
}
