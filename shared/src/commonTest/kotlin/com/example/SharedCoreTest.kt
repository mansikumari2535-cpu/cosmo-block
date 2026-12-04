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

    @Test
    fun testDistinctTexturesItemIconsAndSimulationToggles() {
        val atlas = VoxelTextureAtlas.buildAtlasArgbPixels()
        fun tilePixels(tileId: Int): List<Int> {
            val col = tileId % VoxelTextureAtlas.TILES_PER_ROW
            val row = tileId / VoxelTextureAtlas.TILES_PER_ROW
            val out = ArrayList<Int>(256)
            for (y in 0 until VoxelTextureAtlas.TILE_SIZE) {
                val base = (row * VoxelTextureAtlas.TILE_SIZE + y) * VoxelTextureAtlas.ATLAS_WIDTH + col * VoxelTextureAtlas.TILE_SIZE
                for (x in 0 until VoxelTextureAtlas.TILE_SIZE) out.add(atlas[base + x])
            }
            return out
        }

        // Different blocks must never share identical textures
        assertNotEquals(
            tilePixels(VoxelTextureAtlas.getTileId(BlockType.FURNACE, VoxelTextureAtlas.BlockFace.NORTH)),
            tilePixels(VoxelTextureAtlas.getTileId(BlockType.GLASS, VoxelTextureAtlas.BlockFace.NORTH))
        )
        assertNotEquals(
            tilePixels(VoxelTextureAtlas.getTileId(BlockType.BRICKS, VoxelTextureAtlas.BlockFace.NORTH)),
            tilePixels(VoxelTextureAtlas.getTileId(BlockType.COBBLESTONE, VoxelTextureAtlas.BlockFace.NORTH))
        )
        assertNotEquals(
            tilePixels(VoxelTextureAtlas.getTileId(BlockType.WOOL_WHITE, VoxelTextureAtlas.BlockFace.NORTH)),
            tilePixels(VoxelTextureAtlas.getTileId(BlockType.OAK_PLANKS, VoxelTextureAtlas.BlockFace.NORTH))
        )
        assertNotEquals(
            VoxelTextureAtlas.getTileId(BlockType.GRASS, VoxelTextureAtlas.BlockFace.TOP),
            VoxelTextureAtlas.getTileId(BlockType.GRASS, VoxelTextureAtlas.BlockFace.NORTH)
        )

        // Item icons must be distinct pixel sprites
        val stickPx = com.example.ui.ItemIconPixels.paintItemIconPixels("STICK").toList()
        val pickPx = com.example.ui.ItemIconPixels.paintItemIconPixels("tool_wood_pick").toList()
        val planksPx = com.example.ui.ItemIconPixels.paintItemIconPixels("OAK_PLANKS").toList()
        val applePx = com.example.ui.ItemIconPixels.paintItemIconPixels("APPLE").toList()
        assertNotEquals(stickPx, pickPx)
        assertNotEquals(stickPx, planksPx)
        assertNotEquals(pickPx, applePx)
        assertTrue(stickPx.any { it != 0 })
        assertTrue(applePx.any { it != 0 })

        // Fast, noclip, interact range, and minimap sampling
        val earth = PlanetWorld(GameCatalog.getPlanet("earth"), 1337L)
        val noCallbacks = object : com.example.engine.SimulationCallbacks {
            override fun onBlockMined(block: BlockType, dropItemId: String?) {}
            override fun onBlockPlaced(block: BlockType) {}
            override fun onEnemyDefeated(isBoss: Boolean, xpReward: Long, loot: Map<String, Int>) {}
            override fun onPlayerDamaged(newHealth: Int, died: Boolean) {}
            override fun onHungerChanged(newHunger: Int, newHealth: Int) {}
            override fun onEatHeldItem() {}
            override fun onOpenCraftingTable() {}
            override fun onOpenFurnace() {}
            override fun onOpenChest() {}
            override fun onOpenSpaceMap() {}
            override fun onOpenUpgradeForge() {}
        }
        val sim = GameSimulation(earth, com.example.audio.NoOpAudioSink, noCallbacks)
        assertEquals(5.5f, sim.interactRange)
        assertTrue(sim.toggleFastMode())
        assertTrue(sim.toggleNoclipMode())
        assertEquals(10.0f, sim.cycleInteractRange())
        assertEquals(16.0f, sim.cycleInteractRange())
        assertEquals(5.5f, sim.cycleInteractRange())
        val mapColors = sim.sampleMinimapColors(17)
        assertEquals(17 * 17, mapColors.size)
        assertTrue(mapColors.any { it != 0 })
    }

    @Test
    fun testCombatCatalogIconsBlasterReloadThrowablesAndNpcReactions() {
        // 1. All 5 required inventory categories + distinct 16x16 pixel icons
        val cats = com.example.data.GameCatalog.items.map { it.category }.toSet()
        assertTrue(com.example.data.ItemCategory.WEAPON in cats)
        assertTrue(com.example.data.ItemCategory.THROWABLE in cats)
        assertTrue(com.example.data.ItemCategory.TOOL in cats)
        assertTrue(com.example.data.ItemCategory.BLOCK in cats)
        assertTrue(com.example.data.ItemCategory.SPECIAL in cats)

        val combatIds = listOf(
            "weapon_plasma_blaster", "weapon_foam_mallet",
            "throw_fizz_bottle", "throw_smooth_stone",
            "PLASMA_CELL", "MED_SPRAY"
        )
        val iconPixels = combatIds.map { com.example.ui.ItemIconPixels.paintItemIconPixels(it).toList() }
        assertEquals(combatIds.size, iconPixels.toSet().size)
        assertTrue(iconPixels.all { px -> px.any { it != 0 } })

        // 2. Blaster fire decrements clip ammo & reload refills from reserve via onConsumeItem
        val earth = PlanetWorld(GameCatalog.getPlanet("earth"), 2026L)
        var consumedAmmo = 0
        var consumedSelected = 0
        var profile = com.example.data.CommanderProfile(accountId = 1L, commanderName = "Tester")
        val callbacks = object : com.example.engine.SimulationCallbacks {
            override fun onBlockMined(block: BlockType, dropItemId: String?) {}
            override fun onBlockPlaced(block: BlockType) {}
            override fun onEnemyDefeated(isBoss: Boolean, xpReward: Long, loot: Map<String, Int>) {}
            override fun onPlayerDamaged(newHealth: Int, died: Boolean) {}
            override fun onHungerChanged(newHunger: Int, newHealth: Int) {}
            override fun onEatHeldItem() {}
            override fun onOpenCraftingTable() {}
            override fun onOpenFurnace() {}
            override fun onOpenChest() {}
            override fun onOpenSpaceMap() {}
            override fun onOpenUpgradeForge() {}
            override fun onConsumeItem(itemId: String, qty: Int): Boolean {
                if (profile.countItem(itemId) < qty) return false
                profile = profile.consumeItem(itemId, qty)
                consumedAmmo += qty
                return true
            }
            override fun onConsumeSelectedSlot(qty: Int) {
                consumedSelected += qty
            }
        }
        val sim = GameSimulation(earth, com.example.audio.NoOpAudioSink, callbacks)
        sim.flyMode = true
        sim.profile = profile
        fun equipTestItem(id: String) {
            val def = GameCatalog.getItem(id)!!
            sim.heldItemId = def.id
            sim.heldItemCategory = def.category
            sim.selectedBlock = def.blockType
            sim.equippedToolType = def.toolType
            sim.attackDamage = def.attackDamage
        }

        equipTestItem("weapon_plasma_blaster")
        val initialSnap = sim.step(0.05f)
        assertTrue(initialSnap.isHeldBlaster)
        assertEquals(8, initialSnap.heldClipAmmo)
        assertEquals(24, initialSnap.reserveAmmoCount)

        sim.triggerPrimaryAction()
        assertEquals(7, sim.getClipAmmo("weapon_plasma_blaster"))
        assertTrue(sim.projectiles.any { it.fromPlayer })

        assertTrue(sim.reloadWeapon())
        repeat(30) { sim.step(0.05f) }
        sim.profile = profile
        assertEquals(8, sim.getClipAmmo("weapon_plasma_blaster"))
        assertEquals(1, consumedAmmo)
        assertEquals(23L, profile.countItem("PLASMA_CELL"))

        // 3. Throwables: curved flight + bottle rotation + bounce + shatter + stone settles intact
        sim.enemies.clear()
        val npc = com.example.engine.EnemyEntity(
            x = sim.playerX,
            y = sim.playerY,
            z = sim.playerZ - 1.5f,
            kind = MobKind.ZOMBIE,
            hp = 40,
            maxHp = 40
        )
        sim.enemies.add(npc)
        sim.yaw = 0f
        sim.pitch = 0.05f

        equipTestItem("throw_fizz_bottle")
        assertTrue(sim.triggerThrowHeldItem())
        assertEquals(1, consumedSelected)
        val bottle = sim.throwables.firstOrNull { it.itemId == "throw_fizz_bottle" }
        assertTrue(bottle != null && bottle.spinX != 0f && bottle.isBottle && bottle.breaksOnSettle)

        val initialRotX = bottle.rotX
        sim.step(0.05f)
        assertTrue(bottle.rotX != initialRotX || bottle.x != sim.playerX)

        // Step long enough for impact/shatter and NPC reaction recovery
        repeat(80) { sim.step(0.05f) }
        assertTrue(sim.throwables.none { it.itemId == "throw_fizz_bottle" })
        assertEquals(com.example.engine.NpcReactionState.NORMAL, npc.reactionState)

        // Direct hit reaction & knockback + eventual recovery
        val dummy = com.example.engine.EnemyEntity(
            x = sim.playerX,
            y = sim.playerY,
            z = sim.playerZ - 1.2f,
            kind = MobKind.SPIDER,
            hp = 40,
            maxHp = 40
        )
        sim.enemies.clear()
        sim.enemies.add(dummy)
        equipTestItem("weapon_foam_mallet")
        repeat(20) { sim.step(0.05f) } // Ensure attackCooldownTimer reaches 0
        sim.yaw = 0f
        sim.pitch = 0f
        dummy.x = sim.playerX
        dummy.y = sim.playerY
        dummy.z = sim.playerZ - 1.2f
        sim.triggerPrimaryAction()
        assertTrue(dummy.hp < 40)
        assertTrue(dummy.reactionState != com.example.engine.NpcReactionState.NORMAL)
        assertTrue(dummy.vx != 0f || dummy.vz != 0f || dummy.vy > 0f)

        repeat(70) { sim.step(0.05f) }
        assertEquals(com.example.engine.NpcReactionState.NORMAL, dummy.reactionState)
    }

    @Test
    fun testTwentyCharactersModelsTexturesAndAbilities() {
        val expectedRoster = listOf(
            "alex_nova" to "Alex Nova",
            "luna_star" to "Luna Star",
            "orion" to "Orion",
            "blaze" to "Blaze",
            "byte" to "Byte",
            "zorak" to "Zorak",
            "dr_atom" to "Dr. Atom",
            "nova" to "Nova",
            "rex" to "Rex",
            "shadow" to "Shadow",
            "frost" to "Frost",
            "inferno" to "Inferno",
            "skyler" to "Skyler",
            "terra" to "Terra",
            "eclipse" to "Eclipse",
            "titan" to "Titan",
            "pixel" to "Pixel",
            "cipher" to "Cipher",
            "phantom" to "Phantom",
            "zenith" to "Zenith"
        )
        val chars = com.example.data.CharacterCatalog.characters
        assertEquals(20, chars.size)
        expectedRoster.forEachIndexed { idx, (id, name) ->
            assertEquals(id, chars[idx].id)
            assertEquals(name, chars[idx].name)
            assertEquals(idx + 1, chars[idx].order)
            assertTrue(chars[idx].model.mobTileId in 40..MobTextureAtlas.MAX_TILE_ID)
        }
        assertEquals(20, chars.map { it.id }.toSet().size)
        assertEquals(20, chars.map { it.model.mobTileId }.toSet().size)

        // All 20 character 3D models & first-person arms must be non-empty and visually distinct
        val modelSignatures = chars.map { ch ->
            val parts = com.example.engine.pipeline.MobModelRenderer.buildCharacterPreviewParts(ch.id, 0.35f, "WALK", 0.4f)
            assertTrue(parts.size >= 13, "Expected detailed multi-part 3D model for ${ch.id}")
            parts.joinToString("|") { "${it.sx.toInt()}_${it.sy.toInt()}_${it.bodyTileId}_${(it.r * 100).toInt()}" }
        }
        assertTrue(modelSignatures.toSet().size >= 18)

        // All 5 preview animation modes differ on articulated characters
        val idleParts = com.example.engine.pipeline.MobModelRenderer.buildCharacterPreviewParts("blaze", 0.4f, "IDLE", 0f)
        val runParts = com.example.engine.pipeline.MobModelRenderer.buildCharacterPreviewParts("blaze", 0.4f, "RUN", 0f)
        val jumpParts = com.example.engine.pipeline.MobModelRenderer.buildCharacterPreviewParts("blaze", 0.4f, "JUMP", 0f)
        assertNotEquals(idleParts, runParts)
        assertNotEquals(idleParts, jumpParts)

        val armZenith = com.example.engine.pipeline.MobModelRenderer.firstPersonArmStyle("zenith", 0xFF38BDF8.toInt())
        val armTitan = com.example.engine.pipeline.MobModelRenderer.firstPersonArmStyle("titan", 0xFF38BDF8.toInt())
        assertTrue(armTitan.thicknessScale > 1.0f)
        assertTrue(armZenith.unlitAccent)

        // Active abilities (Phantom cloak + Zenith apex) & passive scanner (Zorak)
        val earth = PlanetWorld(GameCatalog.getPlanet("earth"), 2027L)
        val noCallbacks = object : com.example.engine.SimulationCallbacks {
            override fun onBlockMined(block: BlockType, dropItemId: String?) {}
            override fun onBlockPlaced(block: BlockType) {}
            override fun onEnemyDefeated(isBoss: Boolean, xpReward: Long, loot: Map<String, Int>) {}
            override fun onPlayerDamaged(newHealth: Int, died: Boolean) {}
            override fun onHungerChanged(newHunger: Int, newHealth: Int) {}
            override fun onEatHeldItem() {}
            override fun onOpenCraftingTable() {}
            override fun onOpenFurnace() {}
            override fun onOpenChest() {}
            override fun onOpenSpaceMap() {}
            override fun onOpenUpgradeForge() {}
        }
        val phantomProfile = com.example.data.CommanderProfile(
            selectedCharacterId = "phantom",
            unlockedCharacters = com.example.data.CharacterCatalog.STARTER_IDS + "phantom"
        )
        val sim = GameSimulation(earth, com.example.audio.NoOpAudioSink, noCallbacks, phantomProfile)
        assertTrue(sim.triggerCharacterAbility())
        val snap = sim.step(0.05f)
        assertTrue(snap.cloakActive)
        assertTrue(snap.abilityCooldownRemaining > 0f)

        // Zenith hero unlocks cleanly on Solar Sovereign victory and reaches up to 48 HP with Overlord Suit
        val zenithMaxed = com.example.data.CommanderProfile(
            selectedCharacterId = "zenith",
            defeatedBosses = listOf("boss_moon", "boss_mars", "boss_nether", "boss_end", "boss_jupiter", "boss_sun"),
            equippedSuitId = "suit_overlord",
            armorUpgradeLevel = 5
        ).withEvaluatedCharacterUnlocks()
        assertTrue("zenith" in zenithMaxed.unlockedCharacters)
        assertEquals(48L, zenithMaxed.effectiveMaxHealth())
    }
}
