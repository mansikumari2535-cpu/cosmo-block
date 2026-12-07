package com.example

import com.example.audio.CosmoAudioEngine
import com.example.data.BlockType
import com.example.data.CUSTOM_CHARACTER_ID
import com.example.data.CharacterAccessoryKind
import com.example.data.CommanderProfile
import com.example.data.CustomCharacterConfig
import com.example.data.CustomFaceStyle
import com.example.data.CustomHairStyle
import com.example.data.GameCatalog
import com.example.data.InventorySlot
import com.example.data.UpgradeTrack
import com.example.engine.BiomeType
import com.example.engine.DayNightAtmosphere
import com.example.engine.DayPhase
import com.example.engine.GameSimulation
import com.example.engine.HudSnapshot
import com.example.engine.MobKind
import com.example.engine.MobTextureAtlas
import com.example.engine.PlanetWorld
import com.example.engine.SimulationCallbacks
import com.example.ui.computeVitalWarningState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MinecraftMechanicsUnitTest {

    @Test
    fun `infinite world streams negative and distant chunks and preserves deltas`() {
        val world = PlanetWorld(GameCatalog.getPlanet("earth"), 424242L)
        world.ensureChunksAround(0f, 0f, 2)

        // Far negative and positive chunks stream dynamically on demand
        world.setBlockAndRecord(-120, 45, -240, BlockType.DIAMOND_ORE)
        world.setBlockAndRecord(320, 48, 180, BlockType.CRAFTING_TABLE)

        assertEquals(BlockType.DIAMOND_ORE, world.getBlock(-120, 45, -240))
        assertEquals(BlockType.CRAFTING_TABLE, world.getBlock(320, 48, 180))
        assertTrue(world.deltas.containsKey("-120_45_-240"))
        assertTrue(world.deltas.containsKey("320_48_180"))

        // Reloading with saved deltas restores negative and distant coordinate edits when streamed
        val reloaded = PlanetWorld(GameCatalog.getPlanet("earth"), 424242L, world.deltas)
        reloaded.ensureChunksAround(-120f, -240f, 1)
        assertEquals(BlockType.DIAMOND_ORE, reloaded.getBlock(-120, 45, -240))
        reloaded.ensureChunksAround(320f, 180f, 1)
        assertEquals(BlockType.CRAFTING_TABLE, reloaded.getBlock(320, 48, 180))
    }

    @Test
    fun `inventory stacking 36 slots and armor points behave accurately`() {
        var profile = CommanderProfile(accountId = 1L, commanderName = "Steve")
        profile = profile.addItem("COBBLESTONE", 70)
        assertEquals(70L, profile.countItem("COBBLESTONE"))

        // Should stack 64 in first free slot (index 14 since 0..13 have starter items) and 6 in index 15
        assertEquals(InventorySlot("COBBLESTONE", 64), profile.slots[14])
        assertEquals(InventorySlot("COBBLESTONE", 6), profile.slots[15])

        profile = profile.consumeItem("COBBLESTONE", 10)
        assertEquals(60L, profile.countItem("COBBLESTONE"))

        profile = profile.copy(
            helmetId = "armor_iron_helmet",
            chestplateId = "armor_iron_chest",
            leggingsId = "armor_diamond_legs",
            bootsId = "armor_diamond_boots"
        )
        assertEquals(2 + 6 + 6 + 3, profile.totalArmorPoints())
    }

    @Test
    fun `smelting and shaped recipes exist and resolve outputs`() {
        val ironSmelt = GameCatalog.findSmeltingOutput("RAW_IRON")
        assertNotNull(ironSmelt)
        assertEquals("IRON_INGOT", ironSmelt!!.outputId)

        val diamondPick = GameCatalog.recipes.firstOrNull { it.id == "recipe_diamond_pick" }
        assertNotNull(diamondPick)
        assertEquals(3, diamondPick!!.gridSize)
        assertEquals(3, diamondPick.ingredients["DIAMOND"])
        assertEquals(2, diamondPick.ingredients["STICK"])
    }

    @Test
    fun `crafting recipes cover full tool tiers leather survival armor and fit grid size`() {
        val expectedRecipes = listOf(
            "recipe_wood_shovel" to "tool_wood_shovel",
            "recipe_stone_axe" to "tool_stone_axe",
            "recipe_iron_shovel" to "tool_iron_shovel",
            "recipe_diamond_axe" to "tool_diamond_axe",
            "recipe_leather_helmet" to "armor_leather_helmet",
            "recipe_leather_chest" to "armor_leather_chest",
            "recipe_leather_legs" to "armor_leather_legs",
            "recipe_leather_boots" to "armor_leather_boots",
            "recipe_iron_block" to "STEEL_PLATING"
        )
        for ((recipeId, resultId) in expectedRecipes) {
            val recipe = GameCatalog.recipes.firstOrNull { it.id == recipeId }
            assertNotNull("Missing recipe $recipeId", recipe)
            assertEquals(resultId, recipe!!.resultItemId)
            assertNotNull("Missing result item $resultId", GameCatalog.getItem(resultId))
        }

        // Every recipe's total ingredient count must fit in its gridSize * gridSize
        for (recipe in GameCatalog.recipes) {
            val totalCellsNeeded = recipe.ingredients.values.sum()
            val maxCells = recipe.gridSize * recipe.gridSize
            assertTrue(
                "Recipe ${recipe.id} requires $totalCellsNeeded cells but gridSize=${recipe.gridSize}",
                totalCellsNeeded <= maxCells
            )
        }
    }

    @Test
    fun `vital HUD warnings trigger at critically low health hunger and oxygen`() {
        val nominal = HudSnapshot(
            health = 20, maxHealth = 20, hunger = 20, oxygen = 20, maxOxygen = 20,
            armorPoints = 0, activeBossName = null, activeBossTitle = null, activeBossHp = 0,
            activeBossMaxHp = 1, bossAbilityBanner = null, targetBlockName = null, miningProgress = 0f,
            nearLaunchpad = false, nearChest = false, hazardActive = false,
            dayTimeNormalized = 0.25f, biomeName = "Plains", playerX = 0, playerY = 40, playerZ = 0
        )
        val okWarn = computeVitalWarningState(nominal, isCreative = false)
        assertFalse(okWarn.anyCritical)
        assertNull(okWarn.primaryAlertText)

        val criticalAll = nominal.copy(health = 5, hunger = 4, oxygen = 6)
        val critWarn = computeVitalWarningState(criticalAll, isCreative = false)
        assertTrue(critWarn.healthCritical)
        assertTrue(critWarn.hungerCritical)
        assertTrue(critWarn.oxygenCritical)
        assertTrue(critWarn.anyCritical)
        val alertText = critWarn.primaryAlertText ?: ""
        assertTrue(alertText.contains("LOW HEALTH"))
        assertTrue(alertText.contains("LOW OXYGEN"))
        assertTrue(alertText.contains("LOW HUNGER"))

        // Creative mode suppresses critical warnings
        val creativeWarn = computeVitalWarningState(criticalAll, isCreative = true)
        assertFalse(creativeWarn.anyCritical)
    }

    @Test
    fun `oxygen drains underwater and recovers on air surface`() {
        val world = PlanetWorld(GameCatalog.getPlanet("earth"), 9999L)
        world.ensureChunksAround(0f, 0f, 1)
        val audio = CosmoAudioEngine().apply { setSettings(music = false, sfx = false) }
        val callbacks = object : SimulationCallbacks {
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
        val sim = GameSimulation(world, audio, callbacks)
        sim.flyMode = true // Keep player stationary at test block coordinate

        val px = kotlin.math.floor(sim.playerX).toInt()
        val py = kotlin.math.floor(sim.playerY).toInt()
        val pz = kotlin.math.floor(sim.playerZ).toInt()
        world.setBlockAndRecord(px, py + 1, pz, BlockType.WATER)
        world.setBlockAndRecord(px, py + 2, pz, BlockType.WATER)

        // Step 5 seconds submerged -> oxygen drops noticeably
        repeat(100) { sim.step(0.05f) }
        val submergedSnap = sim.step(0.05f)
        assertTrue(submergedSnap.isSubmerged)
        assertTrue(submergedSnap.oxygenDraining)
        assertTrue("Expected oxygen < 20 underwater, got ${submergedSnap.oxygen}", submergedSnap.oxygen < 20)

        // Clear water -> oxygen recovers toward 20
        world.setBlockAndRecord(px, py + 1, pz, BlockType.AIR)
        world.setBlockAndRecord(px, py + 2, pz, BlockType.AIR)
        repeat(80) { sim.step(0.05f) }
        val airSnap = sim.step(0.05f)
        assertFalse(airSnap.isSubmerged)
        assertFalse(airSnap.oxygenDraining)
        assertEquals(20, airSnap.oxygen)
    }

    @Test
    fun `day night cycle shifts skybox colors ambient lighting and star visibility across phases`() {
        val earth = GameCatalog.getPlanet("earth")
        val dawn = DayNightAtmosphere.compute(earth, 0.0f)
        val noon = DayNightAtmosphere.compute(earth, 0.25f)
        val dusk = DayNightAtmosphere.compute(earth, 0.50f)
        val midnight = DayNightAtmosphere.compute(earth, 0.75f)

        assertEquals(DayPhase.DAWN, dawn.phase)
        assertEquals(DayPhase.DAY, noon.phase)
        assertEquals(DayPhase.DUSK, dusk.phase)
        assertEquals(DayPhase.NIGHT, midnight.phase)

        // Bright sunlit day vs dim moonlit night
        assertTrue(noon.ambientR > 0.95f && noon.ambientG > 0.95f)
        assertTrue(midnight.ambientR < 0.35f && midnight.ambientB > midnight.ambientR)

        // Dawn & Dusk warm golden-orange horizon vs Midnight dark skybox
        assertTrue(dusk.skyHorizonR > dusk.skyHorizonB)
        assertTrue(dawn.skyHorizonR > midnight.skyHorizonR)
        assertTrue(noon.skyTopB > midnight.skyTopB)

        // Stars hidden at Noon and fully bright at Midnight
        assertEquals(0.0f, noon.starAlpha, 0.01f)
        assertEquals(1.0f, midnight.starAlpha, 0.01f)

        // Static planets keep orbital lighting steady
        val moonAtNightSlot = DayNightAtmosphere.compute(GameCatalog.getPlanet("moon"), 0.75f)
        assertEquals(DayPhase.DAY, moonAtNightSlot.phase)
        assertTrue(moonAtNightSlot.starAlpha > 0.9f)
    }

    @Test
    fun `simulation advances day night cycle over time`() {
        val world = PlanetWorld(GameCatalog.getPlanet("earth"), 4242L)
        world.ensureChunksAround(0f, 0f, 1)
        val audio = CosmoAudioEngine().apply { setSettings(music = false, sfx = false) }
        val callbacks = object : SimulationCallbacks {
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
        val sim = GameSimulation(world, audio, callbacks)
        sim.flyMode = true
        sim.dayTime = 0.25f

        val daySnap = sim.step(0.05f)
        assertEquals("Day", daySnap.dayPhaseLabel)
        assertFalse(daySnap.isNight)

        // Advance simulation into midnight
        sim.dayTime = 0.74f
        val nightSnap = sim.step(0.05f)
        assertEquals("Night", nightSnap.dayPhaseLabel)
        assertTrue(nightSnap.isNight)
    }

    @Test
    fun `inventory consolidation merges stacks sorts backpack and preserves hotbar`() {
        var profile = CommanderProfile(accountId = 2L, commanderName = "Alex")
        // Clear starter backpack items 9..13 so test checks isolated backpack consolidation cleanly
        for (idx in 9..13) {
            profile = profile.setSlot(idx, InventorySlot())
        }
        // Scatter identical resources across distant backpack slots + partial stack in hotbar
        profile = profile.setSlot(10, InventorySlot("COBBLESTONE", 20))
        profile = profile.setSlot(22, InventorySlot("COBBLESTONE", 30))
        profile = profile.setSlot(28, InventorySlot("IRON_INGOT", 12))
        profile = profile.setSlot(35, InventorySlot("OAK_PLANKS", 10)) // Tops up hotbar slot 2 (16 -> 26)

        val consolidated = profile.consolidateInventory()
        assertEquals(InventorySlot("OAK_PLANKS", 26), consolidated.slots[2])
        assertEquals(InventorySlot("tool_wood_pick", 1), consolidated.slots[0])
        assertEquals(50L, consolidated.countItem("COBBLESTONE"))
        assertEquals(12L, consolidated.countItem("IRON_INGOT"))

        // Backpack merges cobblestone into one 50-stack and places Iron Ingot before Cobblestone by category
        val backpackNonEmpty = consolidated.slots.subList(9, 36).filter { !it.isEmpty }
        assertEquals(2, backpackNonEmpty.size)
        assertEquals(InventorySlot("IRON_INGOT", 12), backpackNonEmpty[0])
        assertEquals(InventorySlot("COBBLESTONE", 50), backpackNonEmpty[1])

        // Split stack & move to hotbar
        val split = consolidated.splitStackHalf(10)
        assertEquals(25, split.slots[10].count)
        assertEquals(25, split.slots[11].count)

        val moved = split.moveSlotToHotbar(10)
        assertEquals(InventorySlot("COBBLESTONE", 25), moved.slots[0])
        assertEquals(InventorySlot("tool_wood_pick", 1), moved.slots[10])
    }

    @Test
    fun `mob texture atlas generates valid non overlapping normalized UV rectangles`() {
        val rects = (0..MobTextureAtlas.MAX_TILE_ID).map { MobTextureAtlas.tileRect(it) }
        for (rect in rects) {
            assertTrue(rect.u0 >= 0f && rect.v0 >= 0f)
            assertTrue(rect.uSize > 0f && rect.vSize > 0f)
            assertTrue(rect.u0 + rect.uSize <= 1f)
            assertTrue(rect.v0 + rect.vSize <= 1f)
        }
        // Distinct tiles have distinct origins
        assertEquals(rects.size, rects.map { "${it.u0}_${it.v0}" }.toSet().size)
    }

    @Test
    fun `non earth worlds spawn distinct planetary villains and never classic zombies`() {
        val forbiddenOverworldMobs = setOf(
            MobKind.ZOMBIE, MobKind.SKELETON, MobKind.CREEPER, MobKind.SPIDER,
            MobKind.PIG, MobKind.COW, MobKind.SHEEP, MobKind.CHICKEN
        )
        val nonEarthPlanets = listOf(
            "mercury", "venus", "moon", "mars", "jupiter",
            "saturn", "uranus", "neptune", "nether", "end", "sun"
        )
        val seenAcrossPlanets = mutableSetOf<MobKind>()
        val audio = CosmoAudioEngine().apply { setSettings(music = false, sfx = false) }
        val callbacks = object : SimulationCallbacks {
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

        for (pid in nonEarthPlanets) {
            val roster = GameSimulation.enemiesForPlanet(pid)
            assertTrue("Expected at least 2 unique villains for $pid", roster.size >= 2)
            assertTrue("Overworld mob leaked into $pid roster", roster.none { it in forbiddenOverworldMobs })
            assertTrue("Villains repeated across planets", roster.none { it in seenAcrossPlanets })
            seenAcrossPlanets.addAll(roster)

            val world = PlanetWorld(GameCatalog.getPlanet(pid), 7777L)
            val sim = GameSimulation(world, audio, callbacks)
            assertTrue("Expected initial enemies spawned on $pid", sim.enemies.isNotEmpty())
            assertTrue(
                "No classic Overworld mobs should spawn on $pid",
                sim.enemies.none { it.kind in forbiddenOverworldMobs }
            )
            assertTrue(
                "All spawned enemies on $pid must belong to its planetary villain roster",
                sim.enemies.all { it.kind in roster }
            )
        }
    }

    @Test
    fun `non earth worlds have distinct biomes native starter pads and planetary recipes`() {
        val expectedPads = mapOf(
            "mercury" to (37 to BlockType.MERCURY_BASALT),
            "venus" to (37 to BlockType.VENUS_BASALT),
            "moon" to (37 to BlockType.STEEL_PLATING),
            "mars" to (37 to BlockType.MARTIAN_ROCK),
            "jupiter" to (37 to BlockType.JUPITER_STORMSTONE),
            "saturn" to (37 to BlockType.SATURN_GOLDSTONE),
            "uranus" to (37 to BlockType.URANUS_ICE),
            "neptune" to (37 to BlockType.NEPTUNE_SLATE),
            "nether" to (37 to BlockType.NETHERRACK),
            "end" to (36 to BlockType.END_STONE),
            "sun" to (36 to BlockType.SOLAR_STONE)
        )
        for ((pid, padSpec) in expectedPads) {
            val world = PlanetWorld(GameCatalog.getPlanet(pid), 5150L)
            val (baseY, expectedMat) = padSpec
            assertEquals(expectedMat, world.getBlock(0, baseY, 0))
            assertEquals(BlockType.LAUNCHPAD, world.getBlock(0, baseY, -3))

            val biome = world.getBiomeAt(64, -64)
            assertTrue("Unexpected COSMIC fallback biome on $pid: $biome", biome != BiomeType.COSMIC)
        }

        assertEquals("IRON_INGOT", GameCatalog.findSmeltingOutput("TITANIUM_ORE")?.outputId)
        assertEquals(2, GameCatalog.findSmeltingOutput("TITANIUM_ORE")?.outputCount)
        assertEquals("GOLD_INGOT", GameCatalog.findSmeltingOutput("SOLAR_CORE")?.outputId)
        assertNotNull(GameCatalog.recipes.firstOrNull { it.id == "recipe_helium_glow" })
        assertNotNull(GameCatalog.recipes.firstOrNull { it.id == "recipe_solar_apple" })
    }

    @Test
    fun `redstone circuits propagate signal toggle lamps extend pistons ignite tnt and power dispensers`() {
        val world = PlanetWorld(GameCatalog.getPlanet("earth"), 9191L)
        val audio = CosmoAudioEngine().apply { setSettings(music = false, sfx = false) }
        val callbacks = object : SimulationCallbacks {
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
        val sim = GameSimulation(world, audio, callbacks)
        sim.flyMode = true

        // Starter camp includes Upgrade Forge and Lever -> Redstone Wire -> Lamp demo
        val baseY = 37
        assertEquals(BlockType.UPGRADE_FORGE, world.getBlock(1, baseY + 1, -2))
        assertEquals(BlockType.LEVER_OFF, world.getBlock(3, baseY + 1, 0))
        assertEquals(BlockType.REDSTONE_WIRE, world.getBlock(3, baseY + 1, 1))
        assertEquals(BlockType.REDSTONE_LAMP, world.getBlock(3, baseY + 1, 2))

        // Flip starter lever ON -> wire glows and lamp lights up
        world.setBlockAndRecord(3, baseY + 1, 0, BlockType.LEVER_ON)
        sim.evaluateRedstoneNow()
        assertEquals(BlockType.REDSTONE_WIRE_ON, world.getBlock(3, baseY + 1, 1))
        assertEquals(BlockType.REDSTONE_LAMP_ON, world.getBlock(3, baseY + 1, 2))

        // Flip starter lever OFF -> wire and lamp turn back off
        world.setBlockAndRecord(3, baseY + 1, 0, BlockType.LEVER_OFF)
        sim.evaluateRedstoneNow()
        assertEquals(BlockType.REDSTONE_WIRE, world.getBlock(3, baseY + 1, 1))
        assertEquals(BlockType.REDSTONE_LAMP, world.getBlock(3, baseY + 1, 2))

        // Redstone Torch powers Piston (lifts Stone), Dispenser turret, and ignites TNT
        val cx = 6
        val cy = baseY + 2
        val cz = 4
        world.setBlockAndRecord(cx, cy, cz, BlockType.REDSTONE_TORCH)
        world.setBlockAndRecord(cx + 1, cy, cz, BlockType.REDSTONE_WIRE)
        world.setBlockAndRecord(cx + 2, cy, cz, BlockType.PISTON)
        world.setBlockAndRecord(cx + 2, cy + 1, cz, BlockType.STONE)
        world.setBlockAndRecord(cx + 2, cy + 2, cz, BlockType.AIR)
        world.setBlockAndRecord(cx + 1, cy, cz + 1, BlockType.DISPENSER)
        world.setBlockAndRecord(cx + 1, cy, cz - 1, BlockType.TNT)

        val res = sim.evaluateRedstoneNow()
        assertEquals(BlockType.PISTON_EXTENDED, world.getBlock(cx + 2, cy, cz))
        assertEquals(BlockType.PISTON_HEAD, world.getBlock(cx + 2, cy + 1, cz))
        assertEquals(BlockType.STONE, world.getBlock(cx + 2, cy + 2, cz))
        assertEquals(BlockType.AIR, world.getBlock(cx + 1, cy, cz - 1))
        assertTrue(sim.primedTnts.any { it.x == cx + 1 && it.y == cy && it.z == cz - 1 })
        assertTrue(res.activeDispensers.any { it.x == cx + 1 && it.y == cy && it.z == cz + 1 })
    }

    @Test
    fun `upgrade tracks and titanium solar overlord tiers scale stats and craft cleanly`() {
        val upgradeResultIds = listOf(
            "REDSTONE_TORCH", "LEVER_OFF", "REDSTONE_LAMP", "PISTON", "DISPENSER", "UPGRADE_FORGE",
            "tool_titanium_pick", "weapon_titanium_sword", "armor_titanium_chest",
            "tool_solar_pick", "weapon_solar_sword", "armor_solar_chest",
            "suit_overlord"
        )
        for (itemId in upgradeResultIds) {
            assertNotNull("Missing upgraded item $itemId", GameCatalog.getItem(itemId))
            assertTrue(
                "Missing crafting recipe for $itemId",
                GameCatalog.recipes.any { it.resultItemId == itemId }
            )
        }

        var profile = CommanderProfile(accountId = 9L, commanderName = "Upgrader")
            .copy(equippedSuitId = "suit_overlord", armorUpgradeLevel = 5, suitUpgradeLevel = 5)
            .withUpgradeLevel(UpgradeTrack.MINING, 4)
            .withUpgradeLevel(UpgradeTrack.COMBAT, 3)
            .withUpgradeLevel(UpgradeTrack.FURNACE, 2)

        assertEquals(4, profile.upgradeLevelOf(UpgradeTrack.MINING))
        assertEquals(3, profile.upgradeLevelOf(UpgradeTrack.COMBAT))
        assertEquals(5, profile.upgradeLevelOf(UpgradeTrack.ARMOR))
        assertEquals(5, profile.upgradeLevelOf(UpgradeTrack.SUIT))
        assertEquals(2, profile.upgradeLevelOf(UpgradeTrack.FURNACE))
        assertEquals(19, profile.totalUpgradeCount())
        assertEquals(40L, profile.effectiveMaxHealth())
        assertEquals(48, profile.effectiveMaxOxygen())
        assertEquals(22, profile.totalArmorPoints())

        // Equipping full Titanium armor on top pushes armor to the 30 cap
        profile = profile.copy(
            helmetId = "armor_titanium_helmet",
            chestplateId = "armor_titanium_chest",
            leggingsId = "armor_titanium_legs",
            bootsId = "armor_titanium_boots"
        )
        assertEquals(30, profile.totalArmorPoints())
        assertTrue(GameCatalog.missions.any { it.id == "m_upgrade_master" && it.checkCompleted(profile) })
    }

    @Test
    fun `six cosmic beasts replace ender dragon and end portal only activates on the sun`() {
        val endPlanet = GameCatalog.getPlanet("end")
        assertEquals("Void Titan", endPlanet.boss.name)
        assertTrue(GameCatalog.planets.none { it.boss.name.contains("Ender Dragon", ignoreCase = true) })

        val naturalEndBeasts = setOf(
            MobKind.LUMIFOX,
            MobKind.VOIDLING,
            MobKind.MAGMOX,
            MobKind.CRYSTHORN,
            MobKind.FLORABEAST
        )
        assertEquals(naturalEndBeasts, GameSimulation.enemiesForPlanet("end").toSet())
        val cosmicKinds = naturalEndBeasts.toList() + MobKind.VOID_TITAN

        val endWorld = PlanetWorld(endPlanet, 8080L)
        val audio = CosmoAudioEngine().apply { setSettings(music = false, sfx = false) }
        val endCallbacks = object : SimulationCallbacks {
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
        val endSim = GameSimulation(endWorld, audio, endCallbacks)
        endSim.flyMode = true
        endSim.enemies.clear()

        // Summon all 6 Cosmic Beasts and verify unique models + atlas rows + Void Titan boss
        cosmicKinds.forEach { kind -> endSim.summonCosmicBeast(kind) }
        assertTrue(endSim.enemies.any { it.kind == MobKind.VOID_TITAN && it.isBoss })
        cosmicKinds.forEach { kind ->
            assertTrue("Expected $kind spawned in End", endSim.enemies.any { it.kind == kind })
        }

        // End Portal activation must fail on Earth and succeed only on The Sun
        var earthPortalTriggered = 0
        val earthSim = GameSimulation(
            PlanetWorld(GameCatalog.getPlanet("earth"), 1111L),
            audio,
            object : SimulationCallbacks by endCallbacks {
                override fun onActivateEndPortal() {
                    earthPortalTriggered++
                }
            }
        )
        earthSim.flyMode = true
        earthSim.playerX = 3.5f; earthSim.playerY = 39.0f; earthSim.playerZ = 4.5f
        earthSim.yaw = 0f; earthSim.pitch = 0f
        earthSim.world.setBlockAndRecord(3, 40, 3, BlockType.AIR)
        earthSim.world.setBlockAndRecord(3, 40, 2, BlockType.END_PORTAL)
        earthSim.triggerPlaceOrInteract()
        assertEquals(0, earthPortalTriggered)

        var sunPortalTriggered = 0
        val sunSim = GameSimulation(
            PlanetWorld(GameCatalog.getPlanet("sun"), 2222L),
            audio,
            object : SimulationCallbacks by endCallbacks {
                override fun onActivateEndPortal() {
                    sunPortalTriggered++
                }
            }
        )
        sunSim.flyMode = true
        sunSim.playerX = 3.5f; sunSim.playerY = 39.0f; sunSim.playerZ = 4.5f
        sunSim.yaw = 0f; sunSim.pitch = 0f
        sunSim.world.setBlockAndRecord(3, 40, 3, BlockType.AIR)
        sunSim.world.setBlockAndRecord(3, 40, 2, BlockType.END_PORTAL)
        sunSim.triggerPlaceOrInteract()
        assertEquals(1, sunPortalTriggered)

        // Custom character configuration encodes/decodes and saves into profile
        val cfg = CustomCharacterConfig(
            name = "Solaris",
            hairStyle = CustomHairStyle.MOHAWK,
            faceStyle = CustomFaceStyle.CYBER_VISOR,
            accessory = CharacterAccessoryKind.EXPLORER_PACK
        )
        val profile = CommanderProfile(
            accountId = 99L,
            commanderName = "Solaris",
            selectedCharacterId = CUSTOM_CHARACTER_ID,
            customCharacterEncoded = cfg.encode()
        )
        assertEquals("Solaris", profile.customCharacterConfig().name)
        assertEquals(CustomHairStyle.MOHAWK, profile.customCharacterConfig().hairStyle)
        assertEquals(CharacterAccessoryKind.EXPLORER_PACK, profile.customCharacterConfig().accessory)
    }

    @Test
    fun `verity warden only spawns naturally inside ancient city and manual summon still works`() {
        assertFalse(MobKind.VERITY_WARDEN in GameSimulation.enemiesForPlanet("earth"))
        assertFalse(MobKind.WITHER_BOSS in GameSimulation.enemiesForPlanet("nether"))
        assertFalse(MobKind.WITHER_BOSS in GameSimulation.enemiesForPlanet("earth"))

        val earthWorld = PlanetWorld(GameCatalog.getPlanet("earth"), 6161L)
        val audio = CosmoAudioEngine().apply { setSettings(music = false, sfx = false) }
        var wardenDefeated = false
        val callbacks = object : SimulationCallbacks {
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
            override fun onVerityWardenDefeated() {
                wardenDefeated = true
            }
        }
        val sim = GameSimulation(earthWorld, audio, callbacks)
        sim.flyMode = true
        sim.enemies.clear()

        sim.summonVerityWarden()
        val warden = sim.enemies.firstOrNull { it.kind == MobKind.VERITY_WARDEN }
        assertNotNull(warden)
        warden!!.x = sim.playerX
        warden.z = sim.playerZ - 6f
        warden.abilityTimer = 0.01f

        sim.step(0.05f)
        assertTrue(
            "Expected Verity Warden to fire cyan Sonic Boom projectile",
            sim.projectiles.any { it.color == 0xFF00F5D4.toInt() }
        )

        // Defeating Verity Warden invokes callback and unlocks Deep Dark Verity mission
        warden.x = sim.playerX + kotlin.math.sin(sim.yaw) * 2.0f
        warden.z = sim.playerZ - kotlin.math.cos(sim.yaw) * 2.0f
        warden.y = sim.playerY
        warden.hp = 1
        sim.attackDamage = 20
        sim.triggerPrimaryAction()
        assertTrue("Expected onVerityWardenDefeated callback", wardenDefeated)

        val awardedProfile = CommanderProfile(
            accountId = 7L,
            commanderName = "DeepExplorer",
            unlockedAchievements = listOf("Verity Silenced")
        )
        assertTrue(GameCatalog.missions.any { it.id == "m_verity_warden" && it.checkCompleted(awardedProfile) })
    }

    @Test
    fun `switching from earth to mars opens independent martian world without reusing earth`() {
        val earthWorld = PlanetWorld(GameCatalog.getPlanet("earth"), 1001L)
        earthWorld.setBlockAndRecord(4, 38, 4, BlockType.TROPHY_BLOCK)

        val marsWorld = PlanetWorld(GameCatalog.getPlanet("mars"), 2002L)
        assertEquals(BlockType.MARTIAN_ROCK, marsWorld.getBlock(0, 37, 0))
        assertTrue(marsWorld.getBlock(4, 38, 4) != BlockType.TROPHY_BLOCK)

        val audio = CosmoAudioEngine().apply { setSettings(music = false, sfx = false) }
        val callbacks = object : SimulationCallbacks {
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

        val sim = GameSimulation(earthWorld, audio, callbacks)
        assertEquals("earth", sim.world.planet.id)

        sim.switchWorld(marsWorld)
        assertEquals("mars", sim.world.planet.id)
        assertEquals(2002L, sim.world.seed)
        assertEquals(BlockType.MARTIAN_ROCK, sim.world.getBlock(0, 37, 0))
        assertTrue(
            "Mars enemies must not include Overworld zombies",
            sim.enemies.none { it.kind == MobKind.ZOMBIE || it.kind == MobKind.SKELETON || it.kind == MobKind.CREEPER }
        )
        assertTrue(
            "Mars enemies must belong to Martian roster",
            sim.enemies.all { it.kind in GameSimulation.enemiesForPlanet("mars") }
        )
    }

    @Test
    fun `minetest fast noclip range toggles and minimap radar work accurately`() {
        val world = PlanetWorld(GameCatalog.getPlanet("earth"), 12345L)
        val audio = CosmoAudioEngine().apply { setSettings(music = false, sfx = false) }
        val callbacks = object : SimulationCallbacks {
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
        val sim = GameSimulation(world, audio, callbacks)
        assertFalse(sim.fastMode)
        assertFalse(sim.noclipMode)
        assertEquals(5.5f, sim.interactRange, 0.01f)

        assertTrue(sim.toggleFastMode())
        assertTrue(sim.toggleNoclipMode())
        assertEquals(10.0f, sim.cycleInteractRange(), 0.01f)
        val snap = sim.step(0.05f)
        assertTrue(snap.fastMode)
        assertTrue(snap.noclipMode)
        assertEquals(10.0f, snap.interactRange, 0.01f)
        assertEquals(12345L, snap.worldSeed)
        assertEquals(33 * 33, sim.sampleMinimapColors(33).size)
    }

    @Test
    fun `gta combat blasters throwable bottles stones and npc reactions function end to end`() {
        val world = PlanetWorld(GameCatalog.getPlanet("earth"), 9090L)
        val audio = CosmoAudioEngine().apply { setSettings(music = false, sfx = false) }
        var profile = CommanderProfile(accountId = 15L, commanderName = "Blaze")
        var selectedConsumed = 0
        val callbacks = object : SimulationCallbacks {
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
                return true
            }
            override fun onConsumeSelectedSlot(qty: Int) {
                selectedConsumed += qty
            }
        }
        val sim = GameSimulation(world, audio, callbacks)
        sim.flyMode = true
        sim.profile = profile
        sim.enemies.clear()

        val enemy = com.example.engine.EnemyEntity(
            x = sim.playerX,
            y = sim.playerY,
            z = sim.playerZ - 2.0f,
            kind = MobKind.ZOMBIE,
            hp = 45,
            maxHp = 45
        )
        sim.enemies.add(enemy)
        sim.yaw = 0f
        sim.pitch = 0f

        // Fire plasma blaster then reload
        val blaster = GameCatalog.getItem("weapon_plasma_blaster")!!
        sim.heldItemId = blaster.id
        sim.heldItemCategory = blaster.category
        sim.equippedToolType = blaster.toolType
        sim.attackDamage = blaster.attackDamage
        sim.triggerPrimaryAction()
        assertEquals(7, sim.getClipAmmo("weapon_plasma_blaster"))
        assertTrue(sim.reloadWeapon())
        repeat(30) { sim.step(0.05f) }
        assertEquals(8, sim.getClipAmmo("weapon_plasma_blaster"))
        assertEquals(23L, profile.countItem("PLASMA_CELL"))

        // Throw bottle -> rotates in air -> consumes inventory -> breaks/settles & triggers NPC reaction
        val bottleItem = GameCatalog.getItem("throw_fizz_bottle")!!
        sim.heldItemId = bottleItem.id
        sim.heldItemCategory = bottleItem.category
        sim.equippedToolType = bottleItem.toolType
        sim.attackDamage = bottleItem.attackDamage
        assertTrue(sim.triggerThrowHeldItem())
        assertEquals(1, selectedConsumed)
        val bottle = sim.throwables.firstOrNull { it.itemId == "throw_fizz_bottle" }
        assertNotNull(bottle)
        assertTrue(bottle!!.spinX > 0f && bottle.breaksOnSettle)

        // Advance simulation to allow bottle arc, impact, particles & NPC recovery
        repeat(80) { sim.step(0.05f) }
        assertTrue(sim.throwables.none { it.itemId == "throw_fizz_bottle" })
        assertEquals(com.example.engine.NpcReactionState.NORMAL, enemy.reactionState)
    }

    @Test
    fun `twenty original characters have unique 3d models first person sleeves and active abilities`() {
        val roster = com.example.data.CharacterCatalog.characters
        assertEquals(20, roster.size)
        assertEquals("Alex Nova", roster.first().name)
        assertEquals("Zenith", roster.last().name)

        // All 20 character face tiles fall within MobTextureAtlas bounds and do not collide
        assertEquals(20, roster.map { it.model.mobTileId }.toSet().size)
        assertTrue(roster.all { it.model.mobTileId in 40..MobTextureAtlas.MAX_TILE_ID })

        // Unique 3D preview parts & distinct animation frames
        val walkFrames = roster.map { ch ->
            com.example.engine.pipeline.MobModelRenderer.buildCharacterPreviewParts(ch.id, 0.5f, "WALK", 0.25f)
        }
        assertTrue(walkFrames.all { it.size >= 13 })

        val world = PlanetWorld(GameCatalog.getPlanet("earth"), 31337L)
        val audio = CosmoAudioEngine().apply { setSettings(music = false, sfx = false) }
        val callbacks = object : SimulationCallbacks {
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
        val zenithProfile = CommanderProfile(
            accountId = 20L,
            commanderName = "Tester",
            selectedCharacterId = "zenith",
            unlockedCharacters = com.example.data.CharacterCatalog.STARTER_IDS + "zenith",
            defeatedBosses = listOf("boss_sun")
        ).withEvaluatedCharacterUnlocks()
        val sim = GameSimulation(world, audio, callbacks, zenithProfile)
        assertTrue(sim.triggerCharacterAbility())
        val snap = sim.step(0.05f)
        assertEquals("Zenith", snap.characterName)
        assertTrue(snap.hasActiveAbility)
        assertTrue(snap.abilityCooldownRemaining > 0f)
    }
}
