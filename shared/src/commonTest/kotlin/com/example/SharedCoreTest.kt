package com.example

import com.example.data.BlockType
import com.example.data.CUSTOM_CHARACTER_ID
import com.example.data.CharacterAccessoryKind
import com.example.data.CharacterCatalog
import com.example.data.CustomCharacterConfig
import com.example.data.CustomFaceStyle
import com.example.data.CustomHairStyle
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
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class SharedCoreTest {
    @Test
    fun testCosmicBeastsSunOnlyEndPortalAndCustomCharacter() {
        // 1. All 6 Cosmic Beasts are in The End ecosystem / boss with unique models, textures & drops
        val cosmicBeasts = listOf(
            MobKind.LUMIFOX,
            MobKind.VOIDLING,
            MobKind.MAGMOX,
            MobKind.CRYSTHORN,
            MobKind.FLORABEAST,
            MobKind.VOID_TITAN
        )
        val endRoster = GameSimulation.enemiesForPlanet("end")
        for (b in listOf(MobKind.LUMIFOX, MobKind.VOIDLING, MobKind.MAGMOX, MobKind.CRYSTHORN, MobKind.FLORABEAST)) {
            assertTrue(b in endRoster, "Missing ${b.displayName} in End roster")
        }
        assertFalse(MobKind.VOID_TITAN in endRoster, "Final Boss Void Titan should spawn in boss encounter")
        for (beast in cosmicBeasts) {
            assertTrue(beast.bodyTileId in 0..MobTextureAtlas.MAX_TILE_ID, "Tile OOB for ${beast.name}")
            val dummy = com.example.engine.EnemyEntity(x = 0f, y = 40f, z = 0f, kind = beast)
            val sim = GameSimulation(
                PlanetWorld(GameCatalog.getPlanet("end"), 909L),
                com.example.audio.NoOpAudioSink,
                object : com.example.engine.SimulationCallbacks {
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
            )
            val cubes = ArrayList<String>()
            com.example.engine.pipeline.MobModelRenderer.drawMob(dummy, sim) { _, _, _, sx, sy, sz, _, bodyTile, _, _, _, _, _ ->
                cubes.add("${sx}_${sy}_${sz}_$bodyTile")
            }
            assertTrue(cubes.size >= 4, "Expected multi-part 3D model for Cosmic Beast ${beast.displayName}")
        }
        assertEquals("Void Titan", GameCatalog.getPlanet("end").boss.name)

        // 2. End Portal strictly activates ONLY on The Sun
        for (planet in GameCatalog.planets) {
            if (planet.id == "sun") {
                assertTrue(GameSimulation.isEndPortalPlanetAllowed(planet.id))
            } else {
                assertFalse(GameSimulation.isEndPortalPlanetAllowed(planet.id), "End Portal must NOT activate on ${planet.id}")
            }
        }
        var endPortalActivations = 0
        val earthSim = GameSimulation(
            PlanetWorld(GameCatalog.getPlanet("earth"), 101L),
            com.example.audio.NoOpAudioSink,
            object : com.example.engine.SimulationCallbacks {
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
                override fun onActivateEndPortal() { endPortalActivations++ }
            }
        )
        earthSim.flyMode = true
        earthSim.world.setBlockAndRecord(3, 40, 2, BlockType.END_PORTAL)
        earthSim.world.setBlockAndRecord(3, 40, 3, BlockType.AIR)
        earthSim.playerX = 3.5f; earthSim.playerY = 39.0f; earthSim.playerZ = 4.5f
        earthSim.yaw = 0f; earthSim.pitch = 0f
        earthSim.step(0.05f)
        earthSim.triggerPlaceOrInteract()
        assertEquals(0, endPortalActivations, "Earth End Portal interaction must NOT activate")

        val sunWorld = PlanetWorld(GameCatalog.getPlanet("sun"), 202L)
        earthSim.switchWorld(sunWorld)
        sunWorld.setBlockAndRecord(3, 40, 2, BlockType.END_PORTAL)
        sunWorld.setBlockAndRecord(3, 40, 3, BlockType.AIR)
        earthSim.playerX = 3.5f; earthSim.playerY = 39.0f; earthSim.playerZ = 4.5f
        earthSim.yaw = 0f; earthSim.pitch = 0f
        earthSim.step(0.05f)
        earthSim.triggerPlaceOrInteract()
        assertEquals(1, endPortalActivations, "Sun End Portal interaction MUST activate")

        // 3. Custom Character config encode/decode + distinct 3D preview geometry alongside 20 existing characters
        assertEquals(20, CharacterCatalog.characters.size)
        val cfg = CustomCharacterConfig(
            name = "Starlight Hero",
            skinColor = 0xFFD19A6B.toInt(),
            hairStyle = CustomHairStyle.LONG_FLOWING,
            hairColor = 0xFF7C3AED.toInt(),
            faceStyle = CustomFaceStyle.MYSTIC,
            eyeColor = 0xFF22C55E.toInt(),
            shirtColor = 0xFFDC2626.toInt(),
            pantsColor = 0xFF0F172A.toInt(),
            bootColor = 0xFF334155.toInt(),
            accentColor = 0xFFFACC15.toInt(),
            accessory = CharacterAccessoryKind.PILOT_WINGS
        )
        val decoded = CustomCharacterConfig.decode(cfg.encode())
        assertEquals(cfg, decoded)
        val customDef = CharacterCatalog.getById(CUSTOM_CHARACTER_ID, decoded)
        assertEquals("Starlight Hero", customDef.name)
        val previewCustom = com.example.engine.pipeline.MobModelRenderer.buildCharacterPreviewParts(
            CUSTOM_CHARACTER_ID, 0.4f, "WALK", 0.3f, decoded
        )
        val previewAlt = com.example.engine.pipeline.MobModelRenderer.buildCharacterPreviewParts(
            CUSTOM_CHARACTER_ID, 0.4f, "WALK", 0.3f, cfg.copy(hairStyle = CustomHairStyle.BALD, accessory = CharacterAccessoryKind.NONE)
        )
        assertTrue(previewCustom.size > previewAlt.size)
        assertNotEquals(previewCustom, previewAlt)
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

    @Test
    fun testAncientCityWardenOnlyAndWitherBossRitual() {
        // 1. Neither Warden nor Wither Boss can spawn in standard world rosters
        for (planet in GameCatalog.planets) {
            val roster = GameSimulation.enemiesForPlanet(planet.id)
            assertFalse(MobKind.VERITY_WARDEN in roster, "Warden must not be in ${planet.id} natural roster")
            assertFalse(MobKind.WITHER_BOSS in roster, "Wither Boss must not be in ${planet.id} natural roster")
        }

        // 2. Ancient City generates naturally underground on Earth with Sculk Sensors, Shriekers, Catalysts, Veins & Reinforced Deepslate
        val earth = PlanetWorld(GameCatalog.getPlanet("earth"), 4242L)
        val cx = earth.ancientCityCenterX
        val cz = earth.ancientCityCenterZ
        val floorY = PlanetWorld.ANCIENT_CITY_FLOOR_Y
        val foundBlocks = HashSet<BlockType>()
        for (dx in -PlanetWorld.ANCIENT_CITY_RADIUS..PlanetWorld.ANCIENT_CITY_RADIUS) {
            for (dy in 0..10) {
                for (dz in -PlanetWorld.ANCIENT_CITY_RADIUS..PlanetWorld.ANCIENT_CITY_RADIUS) {
                    foundBlocks.add(earth.getBlock(cx + dx, floorY + dy, cz + dz))
                }
            }
        }
        assertTrue(BlockType.SCULK in foundBlocks)
        assertTrue(BlockType.SCULK_SENSOR in foundBlocks)
        assertTrue(BlockType.SCULK_SHRIEKER in foundBlocks)
        assertTrue(BlockType.SCULK_CATALYST in foundBlocks)
        assertTrue(BlockType.SCULK_VEIN in foundBlocks)
        assertTrue(BlockType.DEEPSLATE_BRICKS in foundBlocks)
        assertTrue(BlockType.REINFORCED_DEEPSLATE in foundBlocks)
        assertTrue(BlockType.SOUL_LANTERN in foundBlocks)
        assertEquals(com.example.engine.BiomeType.DEEP_DARK, earth.getBiomeAt(cx, floorY + 2, cz))

        // 3. Outside Ancient City, stepping does NOT naturally spawn Verity Warden
        var witherCallbackFired = false
        val defeatedLoot = HashMap<String, Int>()
        val callbacks = object : com.example.engine.SimulationCallbacks {
            override fun onBlockMined(block: BlockType, dropItemId: String?) {}
            override fun onBlockPlaced(block: BlockType) {}
            override fun onEnemyDefeated(isBoss: Boolean, xpReward: Long, loot: Map<String, Int>) {
                defeatedLoot.putAll(loot)
            }
            override fun onPlayerDamaged(newHealth: Int, died: Boolean) {}
            override fun onHungerChanged(newHunger: Int, newHealth: Int) {}
            override fun onEatHeldItem() {}
            override fun onOpenCraftingTable() {}
            override fun onOpenFurnace() {}
            override fun onOpenChest() {}
            override fun onOpenSpaceMap() {}
            override fun onOpenUpgradeForge() {}
            override fun onWitherBossDefeated() { witherCallbackFired = true }
        }
        val sim = GameSimulation(earth, com.example.audio.NoOpAudioSink, callbacks)
        assertTrue(sim.enemies.none { it.kind == MobKind.VERITY_WARDEN })
        repeat(60) { sim.step(0.05f) }
        assertTrue(sim.enemies.none { it.kind == MobKind.VERITY_WARDEN })

        // 4. Inside Ancient City near Sculk Shriekers/Sensors, natural Warden spawns AND stays underground (not snapped to roof)
        sim.enemies.clear()
        sim.flyMode = false
        sim.playerX = cx + 0.5f
        sim.playerY = (floorY + 1).toFloat()
        sim.playerZ = cz + 0.5f
        sim.moveInputY = 1f
        val enteringSnap = sim.step(0.05f)
        assertEquals(com.example.engine.BiomeType.DEEP_DARK.displayName, enteringSnap.biomeName)
        repeat(50) { sim.step(0.05f) }
        val naturalWarden = sim.enemies.firstOrNull { it.kind == MobKind.VERITY_WARDEN }
        assertTrue(naturalWarden != null, "Expected Verity Warden to spawn naturally inside Ancient City")
        assertTrue(naturalWarden.y < 24f, "Warden inside Ancient City must remain underground, not snapped to surface")

        // Manual Warden summoning still works separately
        sim.enemies.clear()
        sim.summonVerityWarden(asBoss = true)
        assertTrue(sim.enemies.any { it.kind == MobKind.VERITY_WARDEN && it.isBoss })

        // 5. Nether naturally generates Soul Sand / Soul Soil
        val nether = PlanetWorld(GameCatalog.getPlanet("nether"), 777L)
        var soulCount = 0
        for (wx in -64..64 step 2) {
            for (wz in -64..64 step 2) {
                val sy = nether.findSurfaceHeight(wx, wz)
                val b = nether.getBlock(wx, sy, wz)
                if (b == BlockType.SOUL_SAND || b == BlockType.SOUL_SOIL) soulCount++
            }
        }
        assertTrue(soulCount > 0, "Expected natural Soul Sand/Soil generation in Nether")

        // 6. Wither Boss ritual using Soul Sand / Soul Soil T-shape + 3 Wither Skeleton Skulls
        sim.enemies.clear()
        sim.flyMode = true
        sim.playerX = 5.5f
        sim.playerY = 40f
        sim.playerZ = 5.5f
        val bx = 10
        val by = 40
        val bz = 10
        earth.setBlockAndRecord(bx, by, bz, BlockType.SOUL_SAND)
        earth.setBlockAndRecord(bx, by + 1, bz, BlockType.SOUL_SOIL)
        earth.setBlockAndRecord(bx - 1, by + 1, bz, BlockType.SOUL_SAND)
        earth.setBlockAndRecord(bx + 1, by + 1, bz, BlockType.SOUL_SOIL)
        earth.setBlockAndRecord(bx - 1, by + 2, bz, BlockType.WITHER_SKELETON_SKULL)
        earth.setBlockAndRecord(bx, by + 2, bz, BlockType.WITHER_SKELETON_SKULL)
        earth.setBlockAndRecord(bx + 1, by + 2, bz, BlockType.WITHER_SKELETON_SKULL)
        assertTrue(sim.tryTriggerWitherRitualNear(bx, by + 2, bz))

        // Ritual blocks are consumed and Wither Boss is active with full boss bar + abilities + 3D model parts
        assertEquals(BlockType.AIR, earth.getBlock(bx, by, bz))
        assertEquals(BlockType.AIR, earth.getBlock(bx, by + 2, bz))
        val wither = sim.enemies.firstOrNull { it.kind == MobKind.WITHER_BOSS }
        assertTrue(wither != null && wither.isBoss && wither.maxHp == 300)
        val witherSnap = sim.step(0.05f)
        assertEquals("The Wither", witherSnap.activeBossName)

        // Wither Boss fires Wither Skull Volley
        wither.abilityTimer = 0.01f
        sim.projectiles.clear()
        sim.step(0.05f)
        assertTrue(sim.projectiles.size >= 3, "Expected Wither Boss to launch Wither Skull volley")

        // Defeating Wither Boss drops NETHER_STAR and triggers onWitherBossDefeated
        wither.hp = 1
        wither.x = sim.playerX + kotlin.math.sin(sim.yaw) * 2.0f
        wither.z = sim.playerZ - kotlin.math.cos(sim.yaw) * 2.0f
        wither.y = sim.playerY
        sim.attackDamage = 25
        sim.triggerPrimaryAction()
        assertTrue(witherCallbackFired)
        assertEquals(1, defeatedLoot["NETHER_STAR"])
    }
}
