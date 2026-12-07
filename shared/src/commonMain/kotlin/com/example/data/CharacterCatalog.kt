package com.example.data

enum class CharacterCategory(val label: String) {
    EXPLORER("Explorer"),
    GUARDIAN("Guardian"),
    TECH("Tech"),
    COSMIC("Cosmic")
}

enum class CharacterRarity(val label: String, val badgeHex: Long) {
    STARTER("Starter", 0xFF38BDF8),
    RARE("Rare", 0xFF22C55E),
    EPIC("Epic", 0xFFA855F7),
    LEGENDARY("Legendary", 0xFFF59E0B)
}

enum class CharacterAbilityType {
    EXPLORATION_SPEED,
    SUPER_JUMP,
    OXYGEN_EFFICIENCY,
    FIRE_RESISTANCE,
    ENERGY_VISION,
    ALIEN_MOBILITY,
    CRAFTING_SAVINGS,
    ENGINEERING_MINING,
    DEFENSE_ARMOR,
    STEALTH_AGGRO,
    COLD_RESISTANCE,
    HEAT_RESISTANCE,
    FLIGHT_MASTERY,
    NATURE_HARVEST,
    COSMIC_ENERGY,
    HEAVY_CARRY,
    TARGET_SCANNER,
    TECH_MASTERY,
    PHANTOM_CLOAK,
    ZENITH_SUPREME
}

enum class CharacterAccessoryKind {
    NONE,
    EXPLORER_PACK,
    ADVENTURER_CAPE,
    ASTRONAUT_HELMET,
    WARRIOR_CREST,
    CYBER_VISOR,
    ALIEN_ANTENNAE,
    SCIENTIST_GOGGLES,
    ENGINEER_RIG,
    SOLDIER_PAULDRONS,
    NINJA_SCARF,
    FROST_CROWN,
    INFERNO_HORNS,
    PILOT_WINGS,
    NATURE_ANTLERS,
    MAGE_HALO,
    TITAN_CORE,
    MINI_BOT_ANTENNA,
    HACKER_HOOD,
    PHANTOM_SHROUD,
    ZENITH_WINGS
}

data class CharacterModelSpec(
    val mobTileId: Int,
    val bodyTileId: Int,
    val primaryArgb: Int,
    val secondaryArgb: Int,
    val accentArgb: Int,
    val skinArgb: Int,
    val gloveArgb: Int,
    val sleeveArgb: Int,
    val scale: Float = 1.0f,
    val headScale: Float = 1.0f,
    val torsoWidth: Float = 0.50f,
    val torsoHeight: Float = 0.72f,
    val torsoDepth: Float = 0.28f,
    val armWidth: Float = 0.20f,
    val armHeight: Float = 0.68f,
    val legWidth: Float = 0.22f,
    val legHeight: Float = 0.70f,
    val accessory: CharacterAccessoryKind
)

data class CharacterProgress(
    val current: Int,
    val target: Int,
    val requirementLabel: String
) {
    val fraction: Float get() = if (target <= 0) 1f else (current.toFloat() / target.toFloat()).coerceIn(0f, 1f)
}

data class CharacterDef(
    val id: String,
    val order: Int,
    val name: String,
    val title: String,
    val bio: String,
    val category: CharacterCategory,
    val rarity: CharacterRarity,
    val abilityName: String,
    val abilityDescription: String,
    val abilityType: CharacterAbilityType,
    val starterUnlocked: Boolean = false,
    val hasActiveAbility: Boolean = false,
    val model: CharacterModelSpec,
    val unlockCheck: (CommanderProfile) -> Boolean,
    val progressProvider: (CommanderProfile) -> CharacterProgress
)

object CharacterCatalog {
    const val DEFAULT_CHARACTER_ID = "alex_nova"
    val STARTER_IDS = listOf("alex_nova", "luna_star")

    private fun upgradeSum(p: CommanderProfile): Int =
        p.pickaxeUpgradeLevel + p.weaponUpgradeLevel + p.armorUpgradeLevel + p.suitUpgradeLevel + p.furnaceUpgradeLevel

    val characters: List<CharacterDef> = listOf(
        CharacterDef(
            id = "alex_nova",
            order = 1,
            name = "Alex Nova",
            title = "The Explorer",
            bio = "Lead vanguard scout equipped with an expedition pack and compass optics.",
            category = CharacterCategory.EXPLORER,
            rarity = CharacterRarity.STARTER,
            abilityName = "Trailblazer Stride",
            abilityDescription = "+15% movement speed and +10% exploration XP gain.",
            abilityType = CharacterAbilityType.EXPLORATION_SPEED,
            starterUnlocked = true,
            model = CharacterModelSpec(
                mobTileId = 40, bodyTileId = 40,
                primaryArgb = 0xFF0284C7.toInt(), secondaryArgb = 0xFF1E3A5F.toInt(), accentArgb = 0xFFF59E0B.toInt(),
                skinArgb = 0xFFE2B592.toInt(), gloveArgb = 0xFF8B5E34.toInt(), sleeveArgb = 0xFF0284C7.toInt(),
                scale = 1.0f, headScale = 1.0f, torsoWidth = 0.50f, torsoHeight = 0.72f, torsoDepth = 0.28f,
                armWidth = 0.20f, armHeight = 0.68f, legWidth = 0.22f, legHeight = 0.70f,
                accessory = CharacterAccessoryKind.EXPLORER_PACK
            ),
            unlockCheck = { true },
            progressProvider = { CharacterProgress(1, 1, "Unlocked from start") }
        ),
        CharacterDef(
            id = "luna_star",
            order = 2,
            name = "Luna Star",
            title = "The Adventurer",
            bio = "Nimble star-mapper wearing a flowing crimson cape and starlight boots.",
            category = CharacterCategory.EXPLORER,
            rarity = CharacterRarity.STARTER,
            abilityName = "Starlight Vault",
            abilityDescription = "+24% jump boost and soft orbital landing.",
            abilityType = CharacterAbilityType.SUPER_JUMP,
            starterUnlocked = true,
            model = CharacterModelSpec(
                mobTileId = 41, bodyTileId = 41,
                primaryArgb = 0xFF7C3AED.toInt(), secondaryArgb = 0xFFBE185D.toInt(), accentArgb = 0xFFFDE047.toInt(),
                skinArgb = 0xFFEBC3A2.toInt(), gloveArgb = 0xFF6D28D9.toInt(), sleeveArgb = 0xFF7C3AED.toInt(),
                scale = 0.96f, headScale = 0.98f, torsoWidth = 0.46f, torsoHeight = 0.68f, torsoDepth = 0.26f,
                armWidth = 0.18f, armHeight = 0.66f, legWidth = 0.20f, legHeight = 0.72f,
                accessory = CharacterAccessoryKind.ADVENTURER_CAPE
            ),
            unlockCheck = { true },
            progressProvider = { CharacterProgress(1, 1, "Unlocked from start") }
        ),
        CharacterDef(
            id = "orion",
            order = 3,
            name = "Orion",
            title = "The Astronaut",
            bio = "Deep-orbit specialist clad in a pressurized gold-visor EVA helmet and life-support pack.",
            category = CharacterCategory.EXPLORER,
            rarity = CharacterRarity.RARE,
            abilityName = "Closed-Loop O2",
            abilityDescription = "60% slower oxygen drain in space/water and +12 max oxygen.",
            abilityType = CharacterAbilityType.OXYGEN_EFFICIENCY,
            model = CharacterModelSpec(
                mobTileId = 42, bodyTileId = 42,
                primaryArgb = 0xFFE2E8F0.toInt(), secondaryArgb = 0xFF475569.toInt(), accentArgb = 0xFF38BDF8.toInt(),
                skinArgb = 0xFFD9A882.toInt(), gloveArgb = 0xFFCBD5E1.toInt(), sleeveArgb = 0xFFE2E8F0.toInt(),
                scale = 1.03f, headScale = 1.12f, torsoWidth = 0.56f, torsoHeight = 0.74f, torsoDepth = 0.34f,
                armWidth = 0.22f, armHeight = 0.68f, legWidth = 0.24f, legHeight = 0.70f,
                accessory = CharacterAccessoryKind.ASTRONAUT_HELMET
            ),
            unlockCheck = { "moon" in it.unlockedPlanets || "mars" in it.unlockedPlanets },
            progressProvider = { p ->
                val done = if ("moon" in p.unlockedPlanets || "mars" in p.unlockedPlanets) 1 else 0
                CharacterProgress(done, 1, "Unlock Moon in Solar Progression")
            }
        ),
        CharacterDef(
            id = "blaze",
            order = 4,
            name = "Blaze",
            title = "The Warrior",
            bio = "Frontline brawler crowned with a solar crest and ember-plated gauntlets.",
            category = CharacterCategory.GUARDIAN,
            rarity = CharacterRarity.RARE,
            abilityName = "Ember Guard",
            abilityDescription = "50% fire & boss burn resistance plus +2 melee strike power.",
            abilityType = CharacterAbilityType.FIRE_RESISTANCE,
            model = CharacterModelSpec(
                mobTileId = 43, bodyTileId = 43,
                primaryArgb = 0xFFDC2626.toInt(), secondaryArgb = 0xFF451A03.toInt(), accentArgb = 0xFFF97316.toInt(),
                skinArgb = 0xFFC68B64.toInt(), gloveArgb = 0xFF9A3412.toInt(), sleeveArgb = 0xFFDC2626.toInt(),
                scale = 1.04f, headScale = 1.0f, torsoWidth = 0.56f, torsoHeight = 0.74f, torsoDepth = 0.32f,
                armWidth = 0.23f, armHeight = 0.70f, legWidth = 0.24f, legHeight = 0.70f,
                accessory = CharacterAccessoryKind.WARRIOR_CREST
            ),
            unlockCheck = { it.defeatedBosses.isNotEmpty() },
            progressProvider = { p ->
                CharacterProgress(p.defeatedBosses.size.coerceAtMost(1), 1, "Defeat 1 Planetary Boss")
            }
        ),
        CharacterDef(
            id = "byte",
            order = 5,
            name = "Byte",
            title = "The Robot",
            bio = "Autonomous alloy sentinel with an LED optic visor and luminous reactor core.",
            category = CharacterCategory.TECH,
            rarity = CharacterRarity.RARE,
            abilityName = "Energy Vision",
            abilityDescription = "Enhanced low-light vision at night/caves + ore scan glow.",
            abilityType = CharacterAbilityType.ENERGY_VISION,
            model = CharacterModelSpec(
                mobTileId = 44, bodyTileId = 44,
                primaryArgb = 0xFF64748B.toInt(), secondaryArgb = 0xFF1E293B.toInt(), accentArgb = 0xFF00F5D4.toInt(),
                skinArgb = 0xFF94A3B8.toInt(), gloveArgb = 0xFF334155.toInt(), sleeveArgb = 0xFF64748B.toInt(),
                scale = 1.0f, headScale = 1.02f, torsoWidth = 0.52f, torsoHeight = 0.70f, torsoDepth = 0.30f,
                armWidth = 0.19f, armHeight = 0.68f, legWidth = 0.21f, legHeight = 0.68f,
                accessory = CharacterAccessoryKind.CYBER_VISOR
            ),
            unlockCheck = { it.level >= 3L },
            progressProvider = { p ->
                CharacterProgress(p.level.toInt().coerceAtMost(3), 3, "Reach Commander Level 3")
            }
        ),
        CharacterDef(
            id = "zorak",
            order = 6,
            name = "Zorak",
            title = "The Alien",
            bio = "Emerald xenonaut from the outer rim with twin bio-antennae and anti-grav boots.",
            category = CharacterCategory.COSMIC,
            rarity = CharacterRarity.RARE,
            abilityName = "Xenon Glide",
            abilityDescription = "22% reduced gravity pull and +12% agile movement speed.",
            abilityType = CharacterAbilityType.ALIEN_MOBILITY,
            model = CharacterModelSpec(
                mobTileId = 45, bodyTileId = 45,
                primaryArgb = 0xFF10B981.toInt(), secondaryArgb = 0xFF312E81.toInt(), accentArgb = 0xFFA3E635.toInt(),
                skinArgb = 0xFF4ADE80.toInt(), gloveArgb = 0xFF15803D.toInt(), sleeveArgb = 0xFF312E81.toInt(),
                scale = 0.99f, headScale = 1.14f, torsoWidth = 0.44f, torsoHeight = 0.72f, torsoDepth = 0.24f,
                armWidth = 0.17f, armHeight = 0.74f, legWidth = 0.19f, legHeight = 0.74f,
                accessory = CharacterAccessoryKind.ALIEN_ANTENNAE
            ),
            unlockCheck = { "mars" in it.unlockedPlanets || "mercury" in it.unlockedPlanets },
            progressProvider = { p ->
                val done = if ("mars" in p.unlockedPlanets || "mercury" in p.unlockedPlanets) 1 else 0
                CharacterProgress(done, 1, "Unlock Mars or Mercury")
            }
        ),
        CharacterDef(
            id = "dr_atom",
            order = 7,
            name = "Dr. Atom",
            title = "The Scientist",
            bio = "Quantum researcher sporting brass goggles and an armored white lab coat.",
            category = CharacterCategory.TECH,
            rarity = CharacterRarity.RARE,
            abilityName = "Atomic Efficiency",
            abilityDescription = "30% chance to preserve materials when crafting & +35% craft XP.",
            abilityType = CharacterAbilityType.CRAFTING_SAVINGS,
            model = CharacterModelSpec(
                mobTileId = 46, bodyTileId = 46,
                primaryArgb = 0xFFF8FAFC.toInt(), secondaryArgb = 0xFF0F766E.toInt(), accentArgb = 0xFF38BDF8.toInt(),
                skinArgb = 0xFFE5B897.toInt(), gloveArgb = 0xFF14B8A6.toInt(), sleeveArgb = 0xFFF8FAFC.toInt(),
                scale = 1.0f, headScale = 1.04f, torsoWidth = 0.50f, torsoHeight = 0.78f, torsoDepth = 0.29f,
                armWidth = 0.19f, armHeight = 0.68f, legWidth = 0.21f, legHeight = 0.66f,
                accessory = CharacterAccessoryKind.SCIENTIST_GOGGLES
            ),
            unlockCheck = { it.completedMissions.size >= 2 },
            progressProvider = { p ->
                CharacterProgress(p.completedMissions.size.coerceAtMost(2), 2, "Complete 2 Advancements")
            }
        ),
        CharacterDef(
            id = "nova",
            order = 8,
            name = "Nova",
            title = "The Engineer",
            bio = "Heavy-rig machinist armed with an articulated servo harness and arc-welder visor.",
            category = CharacterCategory.TECH,
            rarity = CharacterRarity.RARE,
            abilityName = "Overclocked Rig",
            abilityDescription = "+35% faster mining speed and +1.5m interact/build reach.",
            abilityType = CharacterAbilityType.ENGINEERING_MINING,
            model = CharacterModelSpec(
                mobTileId = 47, bodyTileId = 47,
                primaryArgb = 0xFFD97706.toInt(), secondaryArgb = 0xFF334155.toInt(), accentArgb = 0xFF22D3EE.toInt(),
                skinArgb = 0xFFD9A37C.toInt(), gloveArgb = 0xFFF59E0B.toInt(), sleeveArgb = 0xFF334155.toInt(),
                scale = 1.01f, headScale = 1.0f, torsoWidth = 0.54f, torsoHeight = 0.72f, torsoDepth = 0.30f,
                armWidth = 0.22f, armHeight = 0.68f, legWidth = 0.23f, legHeight = 0.68f,
                accessory = CharacterAccessoryKind.ENGINEER_RIG
            ),
            unlockCheck = { upgradeSum(it) >= 1 },
            progressProvider = { p ->
                CharacterProgress(upgradeSum(p).coerceAtMost(1), 1, "Upgrade any track in Upgrade Forge")
            }
        ),
        CharacterDef(
            id = "rex",
            order = 9,
            name = "Rex",
            title = "The Soldier",
            bio = "Armored orbital marine featuring reinforced tactical pauldrons and combat visor.",
            category = CharacterCategory.GUARDIAN,
            rarity = CharacterRarity.EPIC,
            abilityName = "Bastion Plating",
            abilityDescription = "+4 bonus armor points and +4 max health.",
            abilityType = CharacterAbilityType.DEFENSE_ARMOR,
            model = CharacterModelSpec(
                mobTileId = 48, bodyTileId = 48,
                primaryArgb = 0xFF3F6212.toInt(), secondaryArgb = 0xFF1E293B.toInt(), accentArgb = 0xFF84CC16.toInt(),
                skinArgb = 0xFFD49D76.toInt(), gloveArgb = 0xFF365314.toInt(), sleeveArgb = 0xFF3F6212.toInt(),
                scale = 1.06f, headScale = 1.0f, torsoWidth = 0.60f, torsoHeight = 0.76f, torsoDepth = 0.34f,
                armWidth = 0.24f, armHeight = 0.70f, legWidth = 0.25f, legHeight = 0.70f,
                accessory = CharacterAccessoryKind.SOLDIER_PAULDRONS
            ),
            unlockCheck = { it.defeatedBosses.size >= 2 },
            progressProvider = { p ->
                CharacterProgress(p.defeatedBosses.size.coerceAtMost(2), 2, "Defeat 2 Planetary Bosses")
            }
        ),
        CharacterDef(
            id = "shadow",
            order = 10,
            name = "Shadow",
            title = "The Ninja",
            bio = "Silent void-blade operative draped in an obsidian mask and fluttering crimson scarf.",
            category = CharacterCategory.GUARDIAN,
            rarity = CharacterRarity.EPIC,
            abilityName = "Silent Step",
            abilityDescription = "Halves enemy detection radius and boosts sprint speed by +10%.",
            abilityType = CharacterAbilityType.STEALTH_AGGRO,
            model = CharacterModelSpec(
                mobTileId = 49, bodyTileId = 49,
                primaryArgb = 0xFF0F172A.toInt(), secondaryArgb = 0xFF312E81.toInt(), accentArgb = 0xFFEF4444.toInt(),
                skinArgb = 0xFFD5A98A.toInt(), gloveArgb = 0xFF1E293B.toInt(), sleeveArgb = 0xFF0F172A.toInt(),
                scale = 0.97f, headScale = 0.98f, torsoWidth = 0.45f, torsoHeight = 0.70f, torsoDepth = 0.25f,
                armWidth = 0.18f, armHeight = 0.68f, legWidth = 0.20f, legHeight = 0.72f,
                accessory = CharacterAccessoryKind.NINJA_SCARF
            ),
            unlockCheck = { "Verity Silenced" in it.unlockedAchievements || it.level >= 5L },
            progressProvider = { p ->
                if ("Verity Silenced" in p.unlockedAchievements) {
                    CharacterProgress(1, 1, "Verity Warden defeated")
                } else {
                    CharacterProgress(p.level.toInt().coerceAtMost(5), 5, "Silence Verity Warden or reach Level 5")
                }
            }
        ),
        CharacterDef(
            id = "frost",
            order = 11,
            name = "Frost",
            title = "The Ice Guardian",
            bio = "Cryo-crystalline sentinel bearing a jagged ice crown and glacial shoulder shards.",
            category = CharacterCategory.GUARDIAN,
            rarity = CharacterRarity.EPIC,
            abilityName = "Permafrost Aegis",
            abilityDescription = "60% cold hazard & ice-mob resistance across outer gas giants.",
            abilityType = CharacterAbilityType.COLD_RESISTANCE,
            model = CharacterModelSpec(
                mobTileId = 50, bodyTileId = 50,
                primaryArgb = 0xFF0284C7.toInt(), secondaryArgb = 0xFF0F172A.toInt(), accentArgb = 0xFF67E8F9.toInt(),
                skinArgb = 0xFFBAE6FD.toInt(), gloveArgb = 0xFF0EA5E9.toInt(), sleeveArgb = 0xFF0284C7.toInt(),
                scale = 1.05f, headScale = 1.02f, torsoWidth = 0.56f, torsoHeight = 0.74f, torsoDepth = 0.32f,
                armWidth = 0.22f, armHeight = 0.70f, legWidth = 0.24f, legHeight = 0.70f,
                accessory = CharacterAccessoryKind.FROST_CROWN
            ),
            unlockCheck = { "saturn" in it.unlockedPlanets || "uranus" in it.unlockedPlanets },
            progressProvider = { p ->
                val done = if ("saturn" in p.unlockedPlanets || "uranus" in p.unlockedPlanets) 1 else 0
                CharacterProgress(done, 1, "Unlock Saturn or Uranus")
            }
        ),
        CharacterDef(
            id = "inferno",
            order = 12,
            name = "Inferno",
            title = "The Fire Guardian",
            bio = "Volcanic titan forged from basalt plates with blazing horns and plasma veins.",
            category = CharacterCategory.GUARDIAN,
            rarity = CharacterRarity.EPIC,
            abilityName = "Solar Forge",
            abilityDescription = "65% heat/Nether/Sun hazard immunity and +2 fiery weapon bonus.",
            abilityType = CharacterAbilityType.HEAT_RESISTANCE,
            model = CharacterModelSpec(
                mobTileId = 51, bodyTileId = 51,
                primaryArgb = 0xFF991B1B.toInt(), secondaryArgb = 0xFF1C1917.toInt(), accentArgb = 0xFFFACC15.toInt(),
                skinArgb = 0xFFFB923C.toInt(), gloveArgb = 0xFFEA580C.toInt(), sleeveArgb = 0xFF991B1B.toInt(),
                scale = 1.06f, headScale = 1.02f, torsoWidth = 0.58f, torsoHeight = 0.76f, torsoDepth = 0.32f,
                armWidth = 0.23f, armHeight = 0.70f, legWidth = 0.24f, legHeight = 0.70f,
                accessory = CharacterAccessoryKind.INFERNO_HORNS
            ),
            unlockCheck = { "nether" in it.unlockedPlanets },
            progressProvider = { p ->
                CharacterProgress(if ("nether" in p.unlockedPlanets) 1 else 0, 1, "Unlock The Nether Portal")
            }
        ),
        CharacterDef(
            id = "skyler",
            order = 13,
            name = "Skyler",
            title = "The Pilot",
            bio = "Starfighter ace outfitted with swept aero-wings, flight jacket, and HUD goggles.",
            category = CharacterCategory.EXPLORER,
            rarity = CharacterRarity.EPIC,
            abilityName = "Aero Thrusters",
            abilityDescription = "+35% flight speed and extended aerial glide descent.",
            abilityType = CharacterAbilityType.FLIGHT_MASTERY,
            model = CharacterModelSpec(
                mobTileId = 52, bodyTileId = 52,
                primaryArgb = 0xFF0369A1.toInt(), secondaryArgb = 0xFF78350F.toInt(), accentArgb = 0xFF38BDF8.toInt(),
                skinArgb = 0xFFE6BC98.toInt(), gloveArgb = 0xFF78350F.toInt(), sleeveArgb = 0xFF0369A1.toInt(),
                scale = 1.0f, headScale = 1.0f, torsoWidth = 0.50f, torsoHeight = 0.72f, torsoDepth = 0.28f,
                armWidth = 0.20f, armHeight = 0.68f, legWidth = 0.22f, legHeight = 0.70f,
                accessory = CharacterAccessoryKind.PILOT_WINGS
            ),
            unlockCheck = { it.unlockedPlanets.size >= 6 },
            progressProvider = { p ->
                CharacterProgress(p.unlockedPlanets.size.coerceAtMost(6), 6, "Unlock 6 Planets / Dimensions")
            }
        ),
        CharacterDef(
            id = "terra",
            order = 14,
            name = "Terra",
            title = "The Nature Guardian",
            bio = "Biosphere warden crowned with living emerald antlers and woven bark armor.",
            category = CharacterCategory.GUARDIAN,
            rarity = CharacterRarity.RARE,
            abilityName = "Verdant Harvest",
            abilityDescription = "35% chance for bonus organic drops & +2 nutrition from food.",
            abilityType = CharacterAbilityType.NATURE_HARVEST,
            model = CharacterModelSpec(
                mobTileId = 53, bodyTileId = 53,
                primaryArgb = 0xFF15803D.toInt(), secondaryArgb = 0xFF78350F.toInt(), accentArgb = 0xFF4ADE80.toInt(),
                skinArgb = 0xFFD9B28C.toInt(), gloveArgb = 0xFF166534.toInt(), sleeveArgb = 0xFF15803D.toInt(),
                scale = 1.02f, headScale = 1.0f, torsoWidth = 0.52f, torsoHeight = 0.74f, torsoDepth = 0.29f,
                armWidth = 0.21f, armHeight = 0.70f, legWidth = 0.22f, legHeight = 0.70f,
                accessory = CharacterAccessoryKind.NATURE_ANTLERS
            ),
            unlockCheck = { it.level >= 4L && it.completedMissions.isNotEmpty() },
            progressProvider = { p ->
                CharacterProgress(p.level.toInt().coerceAtMost(4), 4, "Reach Level 4 & complete 1 Mission")
            }
        ),
        CharacterDef(
            id = "eclipse",
            order = 15,
            name = "Eclipse",
            title = "The Cosmic Mage",
            bio = "Arcane void-caster orbiting a luminescent astral halo over violet star-robes.",
            category = CharacterCategory.COSMIC,
            rarity = CharacterRarity.EPIC,
            abilityName = "Astral Surge",
            abilityDescription = "+3 energy blaster damage and 25% faster weapon fire cadence.",
            abilityType = CharacterAbilityType.COSMIC_ENERGY,
            model = CharacterModelSpec(
                mobTileId = 54, bodyTileId = 54,
                primaryArgb = 0xFF5B21B6.toInt(), secondaryArgb = 0xFF1E1B4B.toInt(), accentArgb = 0xFFE879F9.toInt(),
                skinArgb = 0xFFD6C7F7.toInt(), gloveArgb = 0xFF7E22CE.toInt(), sleeveArgb = 0xFF5B21B6.toInt(),
                scale = 1.02f, headScale = 1.02f, torsoWidth = 0.52f, torsoHeight = 0.80f, torsoDepth = 0.30f,
                armWidth = 0.19f, armHeight = 0.70f, legWidth = 0.22f, legHeight = 0.66f,
                accessory = CharacterAccessoryKind.MAGE_HALO
            ),
            unlockCheck = { "end" in it.unlockedPlanets },
            progressProvider = { p ->
                CharacterProgress(if ("end" in p.unlockedPlanets) 1 else 0, 1, "Unlock The End Dimension")
            }
        ),
        CharacterDef(
            id = "titan",
            order = 16,
            name = "Titan",
            title = "The Heavy Guardian",
            bio = "Colossal juggernaut with towering steel shoulders and a pulsing chest reactor.",
            category = CharacterCategory.GUARDIAN,
            rarity = CharacterRarity.EPIC,
            abilityName = "Juggernaut Load",
            abilityDescription = "+6 max health, +2 armor, +45% knockback & extra ore yield.",
            abilityType = CharacterAbilityType.HEAVY_CARRY,
            model = CharacterModelSpec(
                mobTileId = 55, bodyTileId = 55,
                primaryArgb = 0xFF475569.toInt(), secondaryArgb = 0xFF1E293B.toInt(), accentArgb = 0xFFFB923C.toInt(),
                skinArgb = 0xFFB88462.toInt(), gloveArgb = 0xFF334155.toInt(), sleeveArgb = 0xFF475569.toInt(),
                scale = 1.18f, headScale = 0.96f, torsoWidth = 0.72f, torsoHeight = 0.84f, torsoDepth = 0.42f,
                armWidth = 0.28f, armHeight = 0.78f, legWidth = 0.29f, legHeight = 0.72f,
                accessory = CharacterAccessoryKind.TITAN_CORE
            ),
            unlockCheck = { it.defeatedBosses.size >= 4 },
            progressProvider = { p ->
                CharacterProgress(p.defeatedBosses.size.coerceAtMost(4), 4, "Defeat 4 Planetary Bosses")
            }
        ),
        CharacterDef(
            id = "pixel",
            order = 17,
            name = "Pixel",
            title = "The Mini Robot",
            bio = "Compact scout automaton equipped with an oversized sensor dome and telemetry antenna.",
            category = CharacterCategory.TECH,
            rarity = CharacterRarity.RARE,
            abilityName = "Holo Scanner",
            abilityDescription = "Scans targeted blocks & NPCs live on HUD (hardness, HP, state).",
            abilityType = CharacterAbilityType.TARGET_SCANNER,
            model = CharacterModelSpec(
                mobTileId = 56, bodyTileId = 56,
                primaryArgb = 0xFF06B6D4.toInt(), secondaryArgb = 0xFF164E63.toInt(), accentArgb = 0xFFFDE047.toInt(),
                skinArgb = 0xFFE0F2FE.toInt(), gloveArgb = 0xFF0891B2.toInt(), sleeveArgb = 0xFF06B6D4.toInt(),
                scale = 0.74f, headScale = 1.24f, torsoWidth = 0.46f, torsoHeight = 0.56f, torsoDepth = 0.30f,
                armWidth = 0.16f, armHeight = 0.50f, legWidth = 0.18f, legHeight = 0.48f,
                accessory = CharacterAccessoryKind.MINI_BOT_ANTENNA
            ),
            unlockCheck = { upgradeSum(it) >= 3 || "Cosmic Beast Conqueror" in it.unlockedAchievements },
            progressProvider = { p ->
                CharacterProgress(upgradeSum(p).coerceAtMost(3), 3, "Reach 3 total Upgrade Forge levels")
            }
        ),
        CharacterDef(
            id = "cipher",
            order = 18,
            name = "Cipher",
            title = "The Hacker",
            bio = "Neon netrunner inside a matrix-green cyber hood with holographic wrist deck.",
            category = CharacterCategory.TECH,
            rarity = CharacterRarity.EPIC,
            abilityName = "System Override",
            abilityDescription = "40% faster blaster reload, +1.5m interact reach & +2 tech damage.",
            abilityType = CharacterAbilityType.TECH_MASTERY,
            model = CharacterModelSpec(
                mobTileId = 57, bodyTileId = 57,
                primaryArgb = 0xFF064E3B.toInt(), secondaryArgb = 0xFF022C22.toInt(), accentArgb = 0xFF22C55E.toInt(),
                skinArgb = 0xFFD8B08C.toInt(), gloveArgb = 0xFF15803D.toInt(), sleeveArgb = 0xFF064E3B.toInt(),
                scale = 0.99f, headScale = 1.02f, torsoWidth = 0.48f, torsoHeight = 0.72f, torsoDepth = 0.28f,
                armWidth = 0.19f, armHeight = 0.68f, legWidth = 0.21f, legHeight = 0.70f,
                accessory = CharacterAccessoryKind.HACKER_HOOD
            ),
            unlockCheck = { it.completedMissions.size >= 4 },
            progressProvider = { p ->
                CharacterProgress(p.completedMissions.size.coerceAtMost(4), 4, "Complete 4 Advancements")
            }
        ),
        CharacterDef(
            id = "phantom",
            order = 19,
            name = "Phantom",
            title = "The Mysterious One",
            bio = "Spectral dimensional wanderer cloaked in shifting violet shroud & abyssal wisps.",
            category = CharacterCategory.COSMIC,
            rarity = CharacterRarity.EPIC,
            abilityName = "Phase Cloak",
            abilityDescription = "Activate temporary invisibility (7s stealth cloak; evades enemy lock).",
            abilityType = CharacterAbilityType.PHANTOM_CLOAK,
            hasActiveAbility = true,
            model = CharacterModelSpec(
                mobTileId = 58, bodyTileId = 58,
                primaryArgb = 0xFF3B0764.toInt(), secondaryArgb = 0xFF09090B.toInt(), accentArgb = 0xFFC084FC.toInt(),
                skinArgb = 0xFF1E1B4B.toInt(), gloveArgb = 0xFF6B21A8.toInt(), sleeveArgb = 0xFF3B0764.toInt(),
                scale = 1.03f, headScale = 1.02f, torsoWidth = 0.48f, torsoHeight = 0.76f, torsoDepth = 0.28f,
                armWidth = 0.18f, armHeight = 0.72f, legWidth = 0.20f, legHeight = 0.72f,
                accessory = CharacterAccessoryKind.PHANTOM_SHROUD
            ),
            unlockCheck = { "boss_end" in it.defeatedBosses },
            progressProvider = { p ->
                CharacterProgress(if ("boss_end" in p.defeatedBosses) 1 else 0, 1, "Defeat Void Titan in The End")
            }
        ),
        CharacterDef(
            id = "zenith",
            order = 20,
            name = "Zenith",
            title = "The Ultimate Character",
            bio = "Celestial apex sovereign wielding twin astral star-wings and a solar crown.",
            category = CharacterCategory.COSMIC,
            rarity = CharacterRarity.LEGENDARY,
            abilityName = "Celestial Apex",
            abilityDescription = "+20% speed/jump, +50% hazard/O2 shield, +8 max HP & Nova Surge pulse.",
            abilityType = CharacterAbilityType.ZENITH_SUPREME,
            hasActiveAbility = true,
            model = CharacterModelSpec(
                mobTileId = 59, bodyTileId = 59,
                primaryArgb = 0xFFF59E0B.toInt(), secondaryArgb = 0xFF312E81.toInt(), accentArgb = 0xFF00F5D4.toInt(),
                skinArgb = 0xFFFDE68A.toInt(), gloveArgb = 0xFFFBBF24.toInt(), sleeveArgb = 0xFF4338CA.toInt(),
                scale = 1.08f, headScale = 1.04f, torsoWidth = 0.56f, torsoHeight = 0.78f, torsoDepth = 0.32f,
                armWidth = 0.22f, armHeight = 0.72f, legWidth = 0.24f, legHeight = 0.74f,
                accessory = CharacterAccessoryKind.ZENITH_WINGS
            ),
            unlockCheck = { "boss_sun" in it.defeatedBosses && it.defeatedBosses.size >= 6 },
            progressProvider = { p ->
                val bosses = p.defeatedBosses.size.coerceAtMost(6)
                val sunDone = if ("boss_sun" in p.defeatedBosses) " (Sun Cleared)" else " + Conquer The Sun"
                CharacterProgress(bosses, 6, "Defeat 6 Bosses$sunDone")
            }
        )
    )

    private val byId = characters.associateBy { it.id }

    fun buildCustomCharacterDef(config: CustomCharacterConfig = CustomCharacterConfig()): CharacterDef {
        return CharacterDef(
            id = CUSTOM_CHARACTER_ID,
            order = 21,
            name = config.name.ifBlank { "My Hero" },
            title = "Custom Explorer",
            bio = "Your personalized 3D cosmic explorer crafted with custom appearance, colors, and gear.",
            category = CharacterCategory.EXPLORER,
            rarity = CharacterRarity.LEGENDARY,
            abilityName = "Versatile Spirit",
            abilityDescription = "+10% movement speed and balanced cosmic survival readiness.",
            abilityType = CharacterAbilityType.EXPLORATION_SPEED,
            starterUnlocked = true,
            hasActiveAbility = false,
            model = CharacterModelSpec(
                mobTileId = -1,
                bodyTileId = -1,
                primaryArgb = config.shirtColor,
                secondaryArgb = config.pantsColor,
                accentArgb = config.accentColor,
                skinArgb = config.skinColor,
                gloveArgb = config.bootColor,
                sleeveArgb = config.shirtColor,
                scale = 1.0f,
                headScale = 1.0f,
                torsoWidth = 0.50f,
                torsoHeight = 0.72f,
                torsoDepth = 0.28f,
                armWidth = 0.20f,
                armHeight = 0.68f,
                legWidth = 0.22f,
                legHeight = 0.70f,
                accessory = config.accessory
            ),
            unlockCheck = { true },
            progressProvider = { CharacterProgress(1, 1, "Created by You") }
        )
    }

    fun getById(id: String?): CharacterDef = getById(id, null)

    fun getById(id: String?, customConfig: CustomCharacterConfig?): CharacterDef {
        if (id == CUSTOM_CHARACTER_ID) {
            return buildCustomCharacterDef(customConfig ?: CustomCharacterConfig())
        }
        return if (id != null) byId[id] ?: byId.getValue(DEFAULT_CHARACTER_ID)
        else byId.getValue(DEFAULT_CHARACTER_ID)
    }

    fun evaluateUnlockedCharacters(profile: CommanderProfile): List<String> {
        val unlocked = profile.unlockedCharacters.toMutableSet()
        unlocked.addAll(STARTER_IDS)
        for (c in characters) {
            if (c.starterUnlocked || c.unlockCheck(profile)) {
                unlocked.add(c.id)
            }
        }
        // Keep canonical 20-character roster ordering
        return characters.mapNotNull { if (it.id in unlocked) it.id else null }
    }

    fun normalizeSelectedCharacter(selectedId: String?, unlockedIds: List<String>): String {
        if (selectedId == CUSTOM_CHARACTER_ID) return CUSTOM_CHARACTER_ID
        val cleanUnlocked = unlockedIds.ifEmpty { STARTER_IDS }
        return if (selectedId != null && selectedId in cleanUnlocked && byId.containsKey(selectedId)) {
            selectedId
        } else {
            DEFAULT_CHARACTER_ID
        }
    }
}
