package com.example

import com.example.data.EnderPokemonPokedex
import com.example.data.GameCatalog
import com.example.data.ProfileCodec
import com.example.engine.DayNightAtmosphere
import kotlin.test.Test
import kotlin.test.assertEquals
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
        val earth = GameCatalog.getPlanet("earth")
        val atmos = DayNightAtmosphere.compute(earth, 0.25f)
        assertTrue(atmos.ambientR > 0f)
        assertTrue(atmos.skyTopR > 0f)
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
}
