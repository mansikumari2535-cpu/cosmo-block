package com.example.web

import com.example.audio.CosmoAudioSink
import com.example.data.CommanderProfile
import com.example.data.CraftingMatcher
import com.example.data.EnderPokemonPokedex
import com.example.data.GameCatalog
import com.example.engine.ChunkMesher
import com.example.engine.DayNightAtmosphere
import com.example.engine.MobTextureAtlas
import com.example.engine.PlanetWorld
import com.example.engine.VoxelTextureAtlas
import com.example.engine.pipeline.Camera3D
import com.example.ui.ItemIconPixels
import kotlin.js.JsExport

@JsExport
object CosmoWebBridge {
    fun getCatalogJson(): String {
        return "{\"items\":${GameCatalog.items.size},\"planets\":${GameCatalog.planets.size}}"
    }

    fun searchPokemon(query: String, limit: Int): Array<String> {
        val list = EnderPokemonPokedex.search(query).take(limit)
        return list.map { "${it.dexNumber}|${it.name}|${it.typeBadge}" }.toTypedArray()
    }

    fun getBlockAtlasRgba(): ByteArray = VoxelTextureAtlas.buildAtlasRgbaBytes()

    fun getMobAtlasRgba(): ByteArray = MobTextureAtlas.buildMobAtlasRgbaBytes()

    fun getItemIconRgba(itemId: String): ByteArray = ItemIconPixels.paintItemIconRgbaBytes(itemId)
}

@JsExport
class WebGameSession(
    initialUsername: String = "Commander"
) {
    var profile = CommanderProfile(commanderName = initialUsername)
    val planet = PlanetWorld(GameCatalog.getPlanet(profile.activePlanetId))
    val camera = Camera3D()

    fun step(dt: Float): String {
        camera.updateMatrices(1.33f)
        return "{\"x\":${camera.x},\"y\":${camera.y},\"z\":${camera.z},\"hp\":${profile.health}}"
    }

    fun mineBlock(wx: Int, wy: Int, wz: Int) {
        planet.setBlockId(wx, wy, wz, 0)
    }

    fun placeBlock(wx: Int, wy: Int, wz: Int, blockId: Int) {
        planet.setBlockId(wx, wy, wz, blockId)
    }
}
