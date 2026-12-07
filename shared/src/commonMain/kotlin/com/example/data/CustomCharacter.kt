package com.example.data

const val CUSTOM_CHARACTER_ID = "custom_player"

enum class CustomHairStyle(val id: String, val label: String) {
    SHORT("SHORT", "Short Crop"),
    SPIKY("SPIKY", "Spiky Crest"),
    LONG_FLOWING("LONG_FLOWING", "Long Flowing"),
    BOB_CUT("BOB_CUT", "Classic Bob"),
    MOHAWK("MOHAWK", "Mohawk"),
    AFRO("AFRO", "Curly Volume"),
    HOODED("HOODED", "Space Hood"),
    BALD("BALD", "Clean Shaven");

    companion object {
        fun fromId(raw: String?): CustomHairStyle =
            entries.firstOrNull { it.id.equals(raw, ignoreCase = true) } ?: SPIKY
    }
}

enum class CustomFaceStyle(val id: String, val label: String) {
    HEROIC("HEROIC", "Heroic"),
    CHEERFUL("CHEERFUL", "Cheerful"),
    FIERCE("FIERCE", "Fierce"),
    CYBER_VISOR("CYBER_VISOR", "Cyber Visor"),
    MYSTIC("MYSTIC", "Mystic Glow");

    companion object {
        fun fromId(raw: String?): CustomFaceStyle =
            entries.firstOrNull { it.id.equals(raw, ignoreCase = true) } ?: HEROIC
    }
}

data class CustomCharacterConfig(
    val name: String = "My Hero",
    val skinColor: Int = 0xFFE2B592.toInt(),
    val hairStyle: CustomHairStyle = CustomHairStyle.SPIKY,
    val hairColor: Int = 0xFF3E2723.toInt(),
    val faceStyle: CustomFaceStyle = CustomFaceStyle.HEROIC,
    val eyeColor: Int = 0xFF38BDF8.toInt(),
    val shirtColor: Int = 0xFF2563EB.toInt(),
    val pantsColor: Int = 0xFF1E293B.toInt(),
    val bootColor: Int = 0xFF0F172A.toInt(),
    val accentColor: Int = 0xFF00F5D4.toInt(),
    val accessory: CharacterAccessoryKind = CharacterAccessoryKind.NONE
) {
    fun encode(): String {
        val cleanName = sanitizeName(name)
        return buildString {
            append("n=").append(cleanName)
            append("|sk=").append(formatHex(skinColor))
            append("|hs=").append(hairStyle.id)
            append("|hc=").append(formatHex(hairColor))
            append("|fs=").append(faceStyle.id)
            append("|ec=").append(formatHex(eyeColor))
            append("|sh=").append(formatHex(shirtColor))
            append("|pa=").append(formatHex(pantsColor))
            append("|bo=").append(formatHex(bootColor))
            append("|ac=").append(formatHex(accentColor))
            append("|ax=").append(accessory.name)
        }
    }

    companion object {
        val skinPresets: List<Pair<String, Int>> = listOf(
            "Porcelain" to 0xFFF7D7C4.toInt(),
            "Peach" to 0xFFE2B592.toInt(),
            "Honey" to 0xFFD19A6B.toInt(),
            "Bronze" to 0xFFA56942.toInt(),
            "Espresso" to 0xFF6B3E26.toInt(),
            "Cosmic Teal" to 0xFF67E8F9.toInt(),
            "Nebula Violet" to 0xFFC4B5FD.toInt()
        )

        val hairPresets: List<Pair<String, Int>> = listOf(
            "Espresso" to 0xFF3E2723.toInt(),
            "Midnight" to 0xFF111827.toInt(),
            "Golden" to 0xFFFACC15.toInt(),
            "Crimson" to 0xFFDC2626.toInt(),
            "Cyber Cyan" to 0xFF06B6D4.toInt(),
            "Astral Violet" to 0xFF7C3AED.toInt(),
            "Silver" to 0xFFE2E8F0.toInt(),
            "Emerald" to 0xFF16A34A.toInt()
        )

        val eyePresets: List<Pair<String, Int>> = listOf(
            "Sky Cyan" to 0xFF38BDF8.toInt(),
            "Emerald" to 0xFF22C55E.toInt(),
            "Amber Gold" to 0xFFF59E0B.toInt(),
            "Ruby Red" to 0xFFEF4444.toInt(),
            "Violet" to 0xFFA855F7.toInt(),
            "Obsidian" to 0xFF1E293B.toInt()
        )

        val outfitPresets: List<Pair<String, Int>> = listOf(
            "Cobalt" to 0xFF2563EB.toInt(),
            "Crimson" to 0xFFDC2626.toInt(),
            "Emerald" to 0xFF15803D.toInt(),
            "Royal Violet" to 0xFF6D28D9.toInt(),
            "Solar Gold" to 0xFFD97706.toInt(),
            "Slate" to 0xFF334155.toInt(),
            "Obsidian" to 0xFF0F172A.toInt(),
            "Neon Aqua" to 0xFF0891B2.toInt()
        )

        val selectableAccessories: List<Pair<CharacterAccessoryKind, String>> = listOf(
            CharacterAccessoryKind.NONE to "None",
            CharacterAccessoryKind.EXPLORER_PACK to "Explorer Pack",
            CharacterAccessoryKind.ADVENTURER_CAPE to "Star Cape",
            CharacterAccessoryKind.NINJA_SCARF to "Action Scarf",
            CharacterAccessoryKind.FROST_CROWN to "Crystal Crown",
            CharacterAccessoryKind.INFERNO_HORNS to "Blaze Horns",
            CharacterAccessoryKind.PILOT_WINGS to "Aero Wings",
            CharacterAccessoryKind.MAGE_HALO to "Astral Halo",
            CharacterAccessoryKind.CYBER_VISOR to "Tech Fins",
            CharacterAccessoryKind.MINI_BOT_ANTENNA to "Telemetry Antenna"
        )

        fun sanitizeName(raw: String): String {
            val cleaned = raw.trim()
                .replace("|", "")
                .replace("=", "")
                .replace("\n", " ")
                .replace("\r", " ")
                .take(24)
            return cleaned.ifBlank { "My Hero" }
        }

        fun formatHex(argb: Int): String =
            ((argb.toLong() and 0xFFFFFFFFL) or 0xFF000000L).toString(16).uppercase().padStart(8, '0')

        fun parseHex(raw: String?, fallback: Int): Int {
            val cleaned = raw?.trim()?.removePrefix("#")?.removePrefix("0x") ?: return fallback
            val parsed = cleaned.toLongOrNull(16) ?: return fallback
            return ((parsed and 0xFFFFFFL) or 0xFF000000L).toInt()
        }

        fun decode(raw: String?): CustomCharacterConfig {
            if (raw.isNullOrBlank()) return CustomCharacterConfig()
            val defaults = CustomCharacterConfig()
            val map = HashMap<String, String>()
            for (part in raw.split("|")) {
                val eq = part.indexOf('=')
                if (eq > 0 && eq < part.length - 1) {
                    map[part.substring(0, eq)] = part.substring(eq + 1)
                }
            }
            val accRaw = map["ax"]
            val acc = CharacterAccessoryKind.entries.firstOrNull { it.name == accRaw } ?: defaults.accessory
            return CustomCharacterConfig(
                name = sanitizeName(map["n"] ?: defaults.name),
                skinColor = parseHex(map["sk"], defaults.skinColor),
                hairStyle = CustomHairStyle.fromId(map["hs"]),
                hairColor = parseHex(map["hc"], defaults.hairColor),
                faceStyle = CustomFaceStyle.fromId(map["fs"]),
                eyeColor = parseHex(map["ec"], defaults.eyeColor),
                shirtColor = parseHex(map["sh"], defaults.shirtColor),
                pantsColor = parseHex(map["pa"], defaults.pantsColor),
                bootColor = parseHex(map["bo"], defaults.bootColor),
                accentColor = parseHex(map["ac"], defaults.accentColor),
                accessory = acc
            )
        }
    }
}
