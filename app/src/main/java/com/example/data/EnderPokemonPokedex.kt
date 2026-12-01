package com.example.data

enum class PokemonType(
    val code: String,
    val displayName: String,
    val primaryColor: Int,
    val secondaryColor: Int,
    val moveName: String
) {
    NORMAL("NM", "Normal", 0xFFA8A77A.toInt(), 0xFFDAD7B8.toInt(), "Ender Hyper Beam"),
    FIRE("FR", "Fire", 0xFFEE8130.toInt(), 0xFFFFD166.toInt(), "Void Flamethrower"),
    WATER("WT", "Water", 0xFF6390F0.toInt(), 0xFF9BF6FF.toInt(), "Abyssal Hydro Pump"),
    GRASS("GR", "Grass", 0xFF7AC74C.toInt(), 0xFFC5F59E.toInt(), "Ender Solar Beam"),
    ELECTRIC("EL", "Electric", 0xFFF7D02C.toInt(), 0xFFFFFF99.toInt(), "Void Thunderbolt"),
    ICE("IC", "Ice", 0xFF96D9D6.toInt(), 0xFFE0FBFC.toInt(), "Absolute Ice Beam"),
    FIGHTING("FG", "Fighting", 0xFFC22E28.toInt(), 0xFFFF756B.toInt(), "Ender Aura Sphere"),
    POISON("PS", "Poison", 0xFFA33EA1.toInt(), 0xFFE08EE0.toInt(), "Void Sludge Bomb"),
    GROUND("GD", "Ground", 0xFFE2BF65.toInt(), 0xFFF5DF9E.toInt(), "Abyssal Earth Power"),
    FLYING("FL", "Flying", 0xFFA98FF3.toInt(), 0xFFDECFFF.toInt(), "Ender Hurricane"),
    PSYCHIC("PY", "Psychic", 0xFFF95587.toInt(), 0xFFFFAECC.toInt(), "Ender Psystrike"),
    BUG("BG", "Bug", 0xFFA6B91A.toInt(), 0xFFD9ED6B.toInt(), "Void Signal Beam"),
    ROCK("RK", "Rock", 0xFFB6A136.toInt(), 0xFFE0D07B.toInt(), "Obsidian Stone Edge"),
    GHOST("GH", "Ghost", 0xFF735797.toInt(), 0xFFC77DFF.toInt(), "Void Shadow Ball"),
    DRAGON("DG", "Dragon", 0xFF6F35FC.toInt(), 0xFFE879F9.toInt(), "Ender Draco Meteor"),
    DARK("DK", "Dark", 0xFF705746.toInt(), 0xFFB892FF.toInt(), "Abyssal Dark Pulse"),
    STEEL("ST", "Steel", 0xFFB7B7CE.toInt(), 0xFFE2E8F0.toInt(), "Ender Flash Cannon"),
    FAIRY("FY", "Fairy", 0xFFD685AD.toInt(), 0xFFFFC8DD.toInt(), "Starlight Moonblast");

    companion object {
        private val byCode = entries.associateBy { it.code }
        fun fromCode(code: String): PokemonType = byCode[code] ?: NORMAL
    }
}

enum class PokemonShape(val code: String) {
    QUADRUPED("Q"),
    BIPED("B"),
    WINGED("W"),
    SERPENT("S"),
    AVIAN("A"),
    SPHERE("O"),
    TITAN("T"),
    SPIRIT("P");

    companion object {
        private val byCode = entries.associateBy { it.code }
        fun fromCode(code: String): PokemonShape = byCode[code] ?: BIPED
    }
}

data class PokemonSpecies(
    val dexNumber: Int,
    val name: String,
    val primaryType: PokemonType,
    val secondaryType: PokemonType?,
    val shape: PokemonShape
) {
    val enderTitle: String get() = "Ender $name"
    val formattedDex: String get() = "#${dexNumber.toString().padStart(4, '0')}"
    val typeBadge: String
        get() = if (secondaryType != null) "${primaryType.displayName}/${secondaryType.displayName}" else primaryType.displayName
    val primaryColor: Int get() = primaryType.primaryColor
    val accentColor: Int get() = secondaryType?.primaryColor ?: primaryType.secondaryColor
    val signatureMove: String get() = primaryType.moveName
}

/**
 * Complete National Pokedex (#0001 Bulbasaur to #1025 Pecharunt) powering The End's
 * Ender Pokemon Team, Boss tag-team rotations, and Battle Summoner.
 */
object EnderPokemonPokedex {

    private val rawGenerations: List<String> = listOf(
        // Generation I: Kanto (#0001 - #0151)
        "Bulbasaur|GR|PS|Q;Ivysaur|GR|PS|Q;Venusaur|GR|PS|Q;Charmander|FR|-|B;Charmeleon|FR|-|B;Charizard|FR|FL|W;Squirtle|WT|-|B;Wartortle|WT|-|B;Blastoise|WT|-|T;Caterpie|BG|-|S;Metapod|BG|-|O;Butterfree|BG|FL|W;Weedle|BG|PS|S;Kakuna|BG|PS|O;Beedrill|BG|PS|W;Pidgey|NM|FL|A;Pidgeotto|NM|FL|A;Pidgeot|NM|FL|A;Rattata|NM|-|Q;Raticate|NM|-|Q;Spearow|NM|FL|A;Fearow|NM|FL|A;Ekans|PS|-|S;Arbok|PS|-|S;Pikachu|EL|-|B;Raichu|EL|-|B;Sandshrew|GD|-|B;Sandslash|GD|-|B;Nidoran♀|PS|-|Q;Nidorina|PS|-|Q;Nidoqueen|PS|GD|T;Nidoran♂|PS|-|Q;Nidorino|PS|-|Q;Nidoking|PS|GD|T;Clefairy|FY|-|B;Clefable|FY|-|B;Vulpix|FR|-|Q;Ninetales|FR|-|Q;Jigglypuff|NM|FY|O;Wigglytuff|NM|FY|O;Zubat|PS|FL|W;Golbat|PS|FL|W;Oddish|GR|PS|O;Gloom|GR|PS|B;Vileplume|GR|PS|B;Paras|BG|GR|Q;Parasect|BG|GR|Q;Venonat|BG|PS|O;Venomoth|BG|PS|W;Diglett|GD|-|O;Dugtrio|GD|-|O;Meowth|NM|-|B;Persian|NM|-|Q;Psyduck|WT|-|B;Golduck|WT|-|B;Mankey|FG|-|B;Primeape|FG|-|B;Growlithe|FR|-|Q;Arcanine|FR|-|Q;Poliwag|WT|-|O;Poliwhirl|WT|-|B;Poliwrath|WT|FG|B;Abra|PY|-|B;Kadabra|PY|-|B;Alakazam|PY|-|B;Machop|FG|-|B;Machoke|FG|-|B;Machamp|FG|-|T;Bellsprout|GR|PS|B;Weepinbell|GR|PS|O;Victreebel|GR|PS|O;Tentacool|WT|PS|P;Tentacruel|WT|PS|P;Geodude|RK|GD|O;Graveler|RK|GD|T;Golem|RK|GD|T;Ponyta|FR|-|Q;Rapidash|FR|-|Q;Slowpoke|WT|PY|Q;Slowbro|WT|PY|B;Magnemite|EL|ST|O;Magneton|EL|ST|O;Farfetch'd|NM|FL|A;Doduo|NM|FL|A;Dodrio|NM|FL|A;Seel|WT|-|S;Dewgong|WT|IC|S;Grimer|PS|-|O;Muk|PS|-|O;Shellder|WT|-|O;Cloyster|WT|IC|O;Gastly|GH|PS|P;Haunter|GH|PS|P;Gengar|GH|PS|B;Onix|RK|GD|S;Drowzee|PY|-|B;Hypno|PY|-|B;Krabby|WT|-|Q;Kingler|WT|-|Q;Voltorb|EL|-|O;Electrode|EL|-|O;Exeggcute|GR|PY|O;Exeggutor|GR|PY|T;Cubone|GD|-|B;Marowak|GD|-|B;Hitmonlee|FG|-|B;Hitmonchan|FG|-|B;Lickitung|NM|-|B;Koffing|PS|-|O;Weezing|PS|-|O;Rhyhorn|GD|RK|Q;Rhydon|GD|RK|T;Chansey|NM|-|O;Tangela|GR|-|O;Kangaskhan|NM|-|T;Horsea|WT|-|S;Seadra|WT|-|S;Goldeen|WT|-|S;Seaking|WT|-|S;Staryu|WT|-|P;Starmie|WT|PY|P;Mr. Mime|PY|FY|B;Scyther|BG|FL|W;Jynx|IC|PY|B;Electabuzz|EL|-|B;Magmar|FR|-|B;Pinsir|BG|-|B;Tauros|NM|-|Q;Magikarp|WT|-|S;Gyarados|WT|FL|S;Lapras|WT|IC|Q;Ditto|NM|-|O;Eevee|NM|-|Q;Vaporeon|WT|-|Q;Jolteon|EL|-|Q;Flareon|FR|-|Q;Porygon|NM|-|P;Omanyte|RK|WT|O;Omastar|RK|WT|O;Kabuto|RK|WT|O;Kabutops|RK|WT|B;Aerodactyl|RK|FL|W;Snorlax|NM|-|T;Articuno|IC|FL|A;Zapdos|EL|FL|A;Moltres|FR|FL|A;Dratini|DG|-|S;Dragonair|DG|-|S;Dragonite|DG|FL|W;Mewtwo|PY|-|B;Mew|PY|-|P",
        // Generation II: Johto (#0152 - #0251)
        "Chikorita|GR|-|Q;Bayleef|GR|-|Q;Meganium|GR|-|Q;Cyndaquil|FR|-|B;Quilava|FR|-|Q;Typhlosion|FR|-|B;Totodile|WT|-|B;Croconaw|WT|-|B;Feraligatr|WT|-|T;Sentret|NM|-|Q;Furret|NM|-|S;Hoothoot|NM|FL|A;Noctowl|NM|FL|A;Ledyba|BG|FL|W;Ledian|BG|FL|W;Spinarak|BG|PS|Q;Ariados|BG|PS|Q;Crobat|PS|FL|W;Chinchou|WT|EL|S;Lanturn|WT|EL|S;Pichu|EL|-|B;Cleffa|FY|-|O;Igglybuff|NM|FY|O;Togepi|FY|-|O;Togetic|FY|FL|W;Natu|PY|FL|A;Xatu|PY|FL|A;Mareep|EL|-|Q;Flaaffy|EL|-|B;Ampharos|EL|-|B;Bellossom|GR|-|B;Marill|WT|FY|O;Azumarill|WT|FY|O;Sudowoodo|RK|-|B;Politoed|WT|-|B;Hoppip|GR|FL|O;Skiploom|GR|FL|O;Jumpluff|GR|FL|O;Aipom|NM|-|B;Sunkern|GR|-|O;Sunflora|GR|-|B;Yanma|BG|FL|W;Wooper|WT|GD|B;Quagsire|WT|GD|B;Espeon|PY|-|Q;Umbreon|DK|-|Q;Murkrow|DK|FL|A;Slowking|WT|PY|B;Misdreavus|GH|-|P;Unown|PY|-|P;Wobbuffet|PY|-|B;Girafarig|NM|PY|Q;Pineco|BG|-|O;Forretress|BG|ST|O;Dunsparce|NM|-|S;Gligar|GD|FL|W;Steelix|ST|GD|S;Snubbull|FY|-|B;Granbull|FY|-|B;Qwilfish|WT|PS|O;Scizor|BG|ST|B;Shuckle|BG|RK|Q;Heracross|BG|FG|B;Sneasel|DK|IC|B;Teddiursa|NM|-|B;Ursaring|NM|-|T;Slugma|FR|-|S;Magcargo|FR|RK|S;Swinub|IC|GD|Q;Piloswine|IC|GD|Q;Corsola|WT|RK|O;Remoraid|WT|-|S;Octillery|WT|-|Q;Delibird|IC|FL|A;Mantine|WT|FL|W;Skarmory|ST|FL|A;Houndour|DK|FR|Q;Houndoom|DK|FR|Q;Kingdra|WT|DG|S;Phanpy|GD|-|Q;Donphan|GD|-|Q;Porygon2|NM|-|P;Stantler|NM|-|Q;Smeargle|NM|-|B;Tyrogue|FG|-|B;Hitmontop|FG|-|B;Smoochum|IC|PY|B;Elekid|EL|-|B;Magby|FR|-|B;Miltank|NM|-|Q;Blissey|NM|-|O;Raikou|EL|-|Q;Entei|FR|-|Q;Suicune|WT|-|Q;Larvitar|RK|GD|B;Pupitar|RK|GD|O;Tyranitar|RK|DK|T;Lugia|PY|FL|W;Ho-Oh|FR|FL|A;Celebi|PY|GR|P",
        // Generation III: Hoenn (#0252 - #0386)
        "Treecko|GR|-|B;Grovyle|GR|-|B;Sceptile|GR|-|B;Torchic|FR|-|A;Combusken|FR|FG|B;Blaziken|FR|FG|B;Mudkip|WT|-|Q;Marshtomp|WT|GD|B;Swampert|WT|GD|T;Poochyena|DK|-|Q;Mightyena|DK|-|Q;Zigzagoon|NM|-|Q;Linoone|NM|-|Q;Wurmple|BG|-|S;Silcoon|BG|-|O;Beautifly|BG|FL|W;Cascoon|BG|-|O;Dustox|BG|PS|W;Lotad|WT|GR|Q;Lombre|WT|GR|B;Ludicolo|WT|GR|B;Seedot|GR|-|O;Nuzleaf|GR|DK|B;Shiftry|GR|DK|B;Taillow|NM|FL|A;Swellow|NM|FL|A;Wingull|WT|FL|A;Pelipper|WT|FL|A;Ralts|PY|FY|B;Kirlia|PY|FY|B;Gardevoir|PY|FY|B;Surskit|BG|WT|Q;Masquerain|BG|FL|W;Shroomish|GR|-|O;Breloom|GR|FG|B;Slakoth|NM|-|Q;Vigoroth|NM|-|B;Slaking|NM|-|T;Nincada|BG|GD|Q;Ninjask|BG|FL|W;Shedinja|BG|GH|P;Whismur|NM|-|B;Loudred|NM|-|B;Exploud|NM|-|T;Makuhita|FG|-|B;Hariyama|FG|-|T;Azurill|NM|FY|O;Nosepass|RK|-|T;Skitty|NM|-|Q;Delcatty|NM|-|Q;Sableye|DK|GH|B;Mawile|ST|FY|B;Aron|ST|RK|Q;Lairon|ST|RK|Q;Aggron|ST|RK|T;Meditite|FG|PY|B;Medicham|FG|PY|B;Electrike|EL|-|Q;Manectric|EL|-|Q;Plusle|EL|-|B;Minun|EL|-|B;Volbeat|BG|-|B;Illumise|BG|-|B;Roselia|GR|PS|B;Gulpin|PS|-|O;Swalot|PS|-|O;Carvanha|WT|DK|S;Sharpedo|WT|DK|S;Wailmer|WT|-|O;Wailord|WT|-|S;Numel|FR|GD|Q;Camerupt|FR|GD|Q;Torkoal|FR|-|Q;Spoink|PY|-|O;Grumpig|PY|-|B;Spinda|NM|-|B;Trapinch|GD|-|Q;Vibrava|GD|DG|W;Flygon|GD|DG|W;Cacnea|GR|-|O;Cacturne|GR|DK|B;Swablu|NM|FL|A;Altaria|DG|FL|A;Zangoose|NM|-|B;Seviper|PS|-|S;Lunatone|RK|PY|P;Solrock|RK|PY|P;Barboach|WT|GD|S;Whiscash|WT|GD|S;Corphish|WT|-|Q;Crawdaunt|WT|DK|Q;Baltoy|GD|PY|P;Claydol|GD|PY|P;Lileep|RK|GR|S;Cradily|RK|GR|S;Anorith|RK|BG|Q;Armaldo|RK|BG|B;Feebas|WT|-|S;Milotic|WT|-|S;Castform|NM|-|P;Kecleon|NM|-|B;Shuppet|GH|-|P;Banette|GH|-|B;Duskull|GH|-|P;Dusclops|GH|-|T;Tropius|GR|FL|W;Chimecho|PY|-|P;Absol|DK|-|Q;Wynaut|PY|-|O;Snorunt|IC|-|O;Glalie|IC|-|O;Spheal|IC|WT|O;Sealeo|IC|WT|Q;Walrein|IC|WT|T;Clamperl|WT|-|O;Huntail|WT|-|S;Gorebyss|WT|-|S;Relicanth|WT|RK|S;Luvdisc|WT|-|O;Bagon|DG|-|B;Shelgon|DG|-|O;Salamence|DG|FL|W;Beldum|ST|PY|P;Metang|ST|PY|T;Metagross|ST|PY|T;Regirock|RK|-|T;Regice|IC|-|T;Registeel|ST|-|T;Latias|DG|PY|W;Latios|DG|PY|W;Kyogre|WT|-|S;Groudon|GD|-|T;Rayquaza|DG|FL|S;Jirachi|ST|PY|P;Deoxys|PY|-|B",
        // Generation IV: Sinnoh (#0387 - #0493)
        "Turtwig|GR|-|Q;Grotle|GR|-|Q;Torterra|GR|GD|T;Chimchar|FR|-|B;Monferno|FR|FG|B;Infernape|FR|FG|B;Piplup|WT|-|A;Prinplup|WT|-|B;Empoleon|WT|ST|B;Starly|NM|FL|A;Staravia|NM|FL|A;Staraptor|NM|FL|A;Bidoof|NM|-|Q;Bibarel|NM|WT|Q;Kricketot|BG|-|B;Kricketune|BG|-|B;Shinx|EL|-|Q;Luxio|EL|-|Q;Luxray|EL|-|Q;Budew|GR|PS|O;Roserade|GR|PS|B;Cranidos|RK|-|B;Rampardos|RK|-|T;Shieldon|RK|ST|Q;Bastiodon|RK|ST|T;Burmy|BG|-|O;Wormadam|BG|GR|O;Mothim|BG|FL|W;Combee|BG|FL|W;Vespiquen|BG|FL|W;Pachirisu|EL|-|B;Buizel|WT|-|Q;Floatzel|WT|-|Q;Cherubi|GR|-|O;Cherrim|GR|-|O;Shellos|WT|-|S;Gastrodon|WT|GD|S;Ambipom|NM|-|B;Drifloon|GH|FL|P;Drifblim|GH|FL|P;Buneary|NM|-|B;Lopunny|NM|-|B;Mismagius|GH|-|P;Honchkrow|DK|FL|A;Glameow|NM|-|Q;Purugly|NM|-|Q;Chingling|PY|-|O;Stunky|PS|DK|Q;Skuntank|PS|DK|Q;Bronzor|ST|PY|P;Bronzong|ST|PY|T;Bonsly|RK|-|O;Mime Jr.|PY|FY|B;Happiny|NM|-|O;Chatot|NM|FL|A;Spiritomb|GH|DK|P;Gible|DG|GD|B;Gabite|DG|GD|B;Garchomp|DG|GD|W;Munchlax|NM|-|B;Riolu|FG|-|B;Lucario|FG|ST|B;Hippopotas|GD|-|Q;Hippowdon|GD|-|T;Skorupi|PS|BG|Q;Drapion|PS|DK|T;Croagunk|PS|FG|B;Toxicroak|PS|FG|B;Carnivine|GR|-|P;Finneon|WT|-|S;Lumineon|WT|-|S;Mantyke|WT|FL|W;Snover|GR|IC|B;Abomasnow|GR|IC|T;Weavile|DK|IC|B;Magnezone|EL|ST|P;Lickilicky|NM|-|T;Rhyperior|GD|RK|T;Tangrowth|GR|-|T;Electivire|EL|-|T;Magmortar|FR|-|T;Togekiss|FY|FL|W;Yanmega|BG|FL|W;Leafeon|GR|-|Q;Glaceon|IC|-|Q;Gliscor|GD|FL|W;Mamoswine|IC|GD|T;Porygon-Z|NM|-|P;Gallade|PY|FG|B;Probopass|RK|ST|T;Dusknoir|GH|-|P;Froslass|IC|GH|P;Rotom|EL|GH|P;Uxie|PY|-|P;Mesprit|PY|-|P;Azelf|PY|-|P;Dialga|ST|DG|T;Palkia|WT|DG|T;Heatran|FR|ST|T;Regigigas|NM|-|T;Giratina|GH|DG|W;Cresselia|PY|-|P;Phione|WT|-|P;Manaphy|WT|-|P;Darkrai|DK|-|P;Shaymin|GR|-|Q;Arceus|NM|-|Q",
        // Generation V: Unova (#0494 - #0649)
        "Victini|PY|FR|B;Snivy|GR|-|B;Servine|GR|-|B;Serperior|GR|-|S;Tepig|FR|-|Q;Pignite|FR|FG|B;Emboar|FR|FG|T;Oshawott|WT|-|B;Dewott|WT|-|B;Samurott|WT|-|Q;Patrat|NM|-|Q;Watchog|NM|-|B;Lillipup|NM|-|Q;Herdier|NM|-|Q;Stoutland|NM|-|Q;Purrloin|DK|-|Q;Liepard|DK|-|Q;Pansage|GR|-|B;Simisage|GR|-|B;Pansear|FR|-|B;Simisear|FR|-|B;Panpour|WT|-|B;Simipour|WT|-|B;Munna|PY|-|O;Musharna|PY|-|O;Pidove|NM|FL|A;Tranquill|NM|FL|A;Unfezant|NM|FL|A;Blitzle|EL|-|Q;Zebstrika|EL|-|Q;Roggenrola|RK|-|O;Boldore|RK|-|Q;Gigalith|RK|-|T;Woobat|PY|FL|W;Swoobat|PY|FL|W;Drilbur|GD|-|B;Excadrill|GD|ST|B;Audino|NM|-|B;Timburr|FG|-|B;Gurdurr|FG|-|B;Conkeldurr|FG|-|T;Tympole|WT|-|O;Palpitoad|WT|GD|B;Seismitoad|WT|GD|T;Throh|FG|-|B;Sawk|FG|-|B;Sewaddle|BG|GR|S;Swadloon|BG|GR|O;Leavanny|BG|GR|B;Venipede|BG|PS|S;Whirlipede|BG|PS|O;Scolipede|BG|PS|Q;Cottonee|GR|FY|O;Whimsicott|GR|FY|B;Petilil|GR|-|O;Lilligant|GR|-|B;Basculin|WT|-|S;Sandile|GD|DK|Q;Krokorok|GD|DK|B;Krookodile|GD|DK|T;Darumaka|FR|-|O;Darmanitan|FR|-|T;Maractus|GR|-|B;Dwebble|BG|RK|Q;Crustle|BG|RK|Q;Scraggy|DK|FG|B;Scrafty|DK|FG|B;Sigilyph|PY|FL|W;Yamask|GH|-|P;Cofagrigus|GH|-|T;Tirtouga|WT|RK|Q;Carracosta|WT|RK|T;Archen|RK|FL|A;Archeops|RK|FL|W;Trubbish|PS|-|O;Garbodor|PS|-|T;Zorua|DK|-|Q;Zoroark|DK|-|B;Minccino|NM|-|Q;Cinccino|NM|-|Q;Gothita|PY|-|B;Gothorita|PY|-|B;Gothitelle|PY|-|B;Solosis|PY|-|O;Duosion|PY|-|O;Reuniclus|PY|-|P;Ducklett|WT|FL|A;Swanna|WT|FL|A;Vanillite|IC|-|O;Vanillish|IC|-|O;Vanilluxe|IC|-|O;Deerling|NM|GR|Q;Sawsbuck|NM|GR|Q;Emolga|EL|FL|W;Karrablast|BG|-|B;Escavalier|BG|ST|B;Foongus|GR|PS|O;Amoonguss|GR|PS|O;Frillish|WT|GH|P;Jellicent|WT|GH|P;Alomomola|WT|-|S;Joltik|BG|EL|Q;Galvantula|BG|EL|Q;Ferroseed|GR|ST|O;Ferrothorn|GR|ST|Q;Klink|ST|-|P;Klang|ST|-|P;Klinklang|ST|-|P;Tynamo|EL|-|S;Eelektrik|EL|-|S;Eelektross|EL|-|S;Elgyem|PY|-|B;Beheeyem|PY|-|B;Litwick|GH|FR|O;Lampent|GH|FR|P;Chandelure|GH|FR|P;Axew|DG|-|B;Fraxure|DG|-|B;Haxorus|DG|-|T;Cubchoo|IC|-|B;Beartic|IC|-|T;Cryogonal|IC|-|P;Shelmet|BG|-|O;Accelgor|BG|-|B;Stunfisk|GD|EL|O;Mienfoo|FG|-|B;Mienshao|FG|-|B;Druddigon|DG|-|W;Golett|GD|GH|B;Golurk|GD|GH|T;Pawniard|DK|ST|B;Bisharp|DK|ST|B;Bouffalant|NM|-|Q;Rufflet|NM|FL|A;Braviary|NM|FL|A;Vullaby|DK|FL|A;Mandibuzz|DK|FL|A;Heatmor|FR|-|B;Durant|BG|ST|Q;Deino|DK|DG|Q;Zweilous|DK|DG|Q;Hydreigon|DK|DG|W;Larvesta|BG|FR|Q;Volcarona|BG|FR|W;Cobalion|ST|FG|Q;Terrakion|RK|FG|Q;Virizion|GR|FG|Q;Tornadus|FL|-|P;Thundurus|EL|FL|P;Reshiram|DG|FR|W;Zekrom|DG|EL|W;Landorus|GD|FL|P;Kyurem|DG|IC|W;Keldeo|WT|FG|Q;Meloetta|NM|PY|B;Genesect|BG|ST|B",
        // Generation VI: Kalos (#0650 - #0721)
        "Chespin|GR|-|B;Quilladin|GR|-|O;Chesnaught|GR|FG|T;Fennekin|FR|-|Q;Braixen|FR|-|B;Delphox|FR|PY|B;Froakie|WT|-|Q;Frogadier|WT|-|B;Greninja|WT|DK|B;Bunnelby|NM|-|B;Diggersby|NM|GD|T;Fletchling|NM|FL|A;Fletchinder|FR|FL|A;Talonflame|FR|FL|A;Scatterbug|BG|-|S;Spewpa|BG|-|O;Vivillon|BG|FL|W;Litleo|FR|NM|Q;Pyroar|FR|NM|Q;Flabébé|FY|-|P;Floette|FY|-|P;Florges|FY|-|P;Skiddo|GR|-|Q;Gogoat|GR|-|Q;Pancham|FG|-|B;Pangoro|FG|DK|T;Furfrou|NM|-|Q;Espurr|PY|-|B;Meowstic|PY|-|B;Honedge|ST|GH|P;Doublade|ST|GH|P;Aegislash|ST|GH|P;Spritzee|FY|-|A;Aromatisse|FY|-|B;Swirlix|FY|-|O;Slurpuff|FY|-|B;Inkay|DK|PY|P;Malamar|DK|PY|B;Binacle|RK|WT|O;Barbaracle|RK|WT|T;Skrelp|PS|WT|S;Dragalge|PS|DG|S;Clauncher|WT|-|Q;Clawitzer|WT|-|Q;Helioptile|EL|NM|B;Heliolisk|EL|NM|B;Tyrunt|RK|DG|B;Tyrantrum|RK|DG|T;Amaura|RK|IC|Q;Aurorus|RK|IC|Q;Sylveon|FY|-|Q;Hawlucha|FG|FL|B;Dedenne|EL|FY|B;Carbink|RK|FY|O;Goomy|DG|-|O;Sliggoo|DG|-|S;Goodra|DG|-|T;Klefki|ST|FY|P;Phantump|GH|GR|P;Trevenant|GH|GR|T;Pumpkaboo|GH|GR|O;Gourgeist|GH|GR|B;Bergmite|IC|-|Q;Avalugg|IC|-|T;Noibat|FL|DG|W;Noivern|FL|DG|W;Xerneas|FY|-|Q;Yveltal|DK|FL|W;Zygarde|DG|GD|S;Diancie|RK|FY|P;Hoopa|PY|GH|P;Volcanion|FR|WT|T",
        // Generation VII: Alola (#0722 - #0809)
        "Rowlet|GR|FL|O;Dartrix|GR|FL|A;Decidueye|GR|GH|A;Litten|FR|-|Q;Torracat|FR|-|Q;Incineroar|FR|DK|T;Popplio|WT|-|S;Brionne|WT|-|S;Primarina|WT|FY|S;Pikipek|NM|FL|A;Trumbeak|NM|FL|A;Toucannon|NM|FL|A;Yungoos|NM|-|Q;Gumshoos|NM|-|B;Grubbin|BG|-|S;Charjabug|BG|EL|O;Vikavolt|BG|EL|W;Crabrawler|FG|-|Q;Crabominable|FG|IC|T;Oricorio|FR|FL|A;Cutiefly|BG|FY|W;Ribombee|BG|FY|W;Rockruff|RK|-|Q;Lycanroc|RK|-|Q;Wishiwashi|WT|-|S;Mareanie|PS|WT|O;Toxapex|PS|WT|Q;Mudbray|GD|-|Q;Mudsdale|GD|-|Q;Dewpider|WT|BG|Q;Araquanid|WT|BG|Q;Fomantis|GR|-|B;Lurantis|GR|-|B;Morelull|GR|FY|O;Shiinotic|GR|FY|B;Salandit|PS|FR|Q;Salazzle|PS|FR|B;Stufful|NM|FG|Q;Bewear|NM|FG|T;Bounsweet|GR|-|O;Steenee|GR|-|B;Tsareena|GR|-|B;Comfey|FY|-|P;Oranguru|NM|PY|T;Passimian|FG|-|B;Wimpod|BG|WT|Q;Golisopod|BG|WT|T;Sandygast|GH|GD|O;Palossand|GH|GD|T;Pyukumuku|WT|-|O;Type: Null|NM|-|Q;Silvally|NM|-|Q;Minior|RK|FL|O;Komala|NM|-|B;Turtonator|FR|DG|T;Togedemaru|EL|ST|O;Mimikyu|GH|FY|B;Bruxish|WT|PY|S;Drampa|NM|DG|S;Dhelmise|GH|GR|P;Jangmo-o|DG|-|Q;Hakamo-o|DG|FG|B;Kommo-o|DG|FG|T;Tapu Koko|EL|FY|P;Tapu Lele|PY|FY|P;Tapu Bulu|GR|FY|P;Tapu Fini|WT|FY|P;Cosmog|PY|-|P;Cosmoem|PY|-|O;Solgaleo|PY|ST|Q;Lunala|PY|GH|W;Nihilego|RK|PS|P;Buzzwole|BG|FG|T;Pheromosa|BG|FG|B;Xurkitree|EL|-|B;Celesteela|ST|FL|T;Kartana|GR|ST|B;Guzzlord|DK|DG|T;Necrozma|PY|-|P;Magearna|ST|FY|B;Marshadow|FG|GH|B;Poipole|PS|-|P;Naganadel|PS|DG|W;Stakataka|RK|ST|T;Blacephalon|FR|GH|B;Zeraora|EL|-|B;Meltan|ST|-|O;Melmetal|ST|-|T",
        // Generation VIII: Galar & Hisui (#0810 - #0905)
        "Grookey|GR|-|B;Thwackey|GR|-|B;Rillaboom|GR|-|T;Scorbunny|FR|-|B;Raboot|FR|-|B;Cinderace|FR|-|B;Sobble|WT|-|Q;Drizzile|WT|-|B;Inteleon|WT|-|B;Skwovet|NM|-|Q;Greedent|NM|-|B;Rookidee|FL|-|A;Corvisquire|FL|-|A;Corviknight|FL|ST|A;Blipbug|BG|-|B;Dottler|BG|PY|O;Orbeetle|BG|PY|W;Nickit|DK|-|Q;Thievul|DK|-|Q;Gossifleur|GR|-|O;Eldegoss|GR|-|O;Wooloo|NM|-|Q;Dubwool|NM|-|Q;Chewtle|WT|-|Q;Drednaw|WT|RK|Q;Yamper|EL|-|Q;Boltund|EL|-|Q;Rolycoly|RK|-|O;Carkol|RK|FR|Q;Coalossal|RK|FR|T;Applin|GR|DG|O;Flapple|GR|DG|W;Appletun|GR|DG|Q;Silicobra|GD|-|S;Sandaconda|GD|-|S;Cramorant|FL|WT|A;Arrokuda|WT|-|S;Barraskewda|WT|-|S;Toxel|EL|PS|B;Toxtricity|EL|PS|B;Sizzlipede|FR|BG|S;Centiskorch|FR|BG|S;Clobbopus|FG|-|Q;Grapploct|FG|-|B;Sinistea|GH|-|P;Polteageist|GH|-|P;Hatenna|PY|-|B;Hattrem|PY|-|B;Hatterene|PY|FY|B;Impidimp|DK|FY|B;Morgrem|DK|FY|B;Grimmsnarl|DK|FY|T;Obstagoon|DK|NM|B;Perrserker|ST|-|B;Cursola|GH|-|P;Sirfetch'd|FG|-|A;Mr. Rime|IC|PY|B;Runerigus|GD|GH|P;Milcery|FY|-|O;Alcremie|FY|-|B;Falinks|FG|-|S;Pincurchin|EL|-|O;Snom|IC|BG|S;Frosmoth|IC|BG|W;Stonjourner|RK|-|T;Eiscue|IC|-|A;Indeedee|PY|NM|B;Morpeko|EL|DK|B;Cufant|ST|-|Q;Copperajah|ST|-|T;Dracozolt|EL|DG|B;Arctozolt|EL|IC|B;Dracovish|WT|DG|B;Arctovish|WT|IC|S;Duraludon|ST|DG|T;Dreepy|DG|GH|S;Drakloak|DG|GH|W;Dragapult|DG|GH|W;Zacian|FY|ST|Q;Zamazenta|FG|ST|Q;Eternatus|PS|DG|S;Kubfu|FG|-|B;Urshifu|FG|DK|T;Zarude|DK|GR|B;Regieleki|EL|-|P;Regidrago|DG|-|T;Glastrier|IC|-|Q;Spectrier|GH|-|Q;Calyrex|PY|GR|B;Wyrdeer|NM|PY|Q;Kleavor|BG|RK|B;Ursaluna|GD|NM|T;Basculegion|WT|GH|S;Sneasler|FG|PS|B;Overqwil|DK|PS|O;Enamorus|FY|FL|P",
        // Generation IX: Paldea (#0906 - #1025)
        "Sprigatito|GR|-|Q;Floragato|GR|-|B;Meowscarada|GR|DK|B;Fuecoco|FR|-|B;Crocalor|FR|-|B;Skeledirge|FR|GH|Q;Quaxly|WT|-|A;Quaxwell|WT|-|A;Quaquaval|WT|FG|B;Lechonk|NM|-|Q;Oinkologne|NM|-|Q;Tarountula|BG|-|O;Spidops|BG|-|Q;Nymble|BG|-|Q;Lokix|BG|DK|B;Pawmi|EL|-|Q;Pawmo|EL|FG|B;Pawmot|EL|FG|B;Tandemaus|NM|-|B;Maushold|NM|-|B;Fidough|FY|-|Q;Dachsbun|FY|-|Q;Smoliv|GR|NM|O;Dolliv|GR|NM|B;Arboliva|GR|NM|T;Squawkabilly|NM|FL|A;Nacli|RK|-|O;Naclstack|RK|-|Q;Garganacl|RK|-|T;Charcadet|FR|-|B;Armarouge|FR|PY|B;Ceruledge|FR|GH|B;Tadbulb|EL|-|O;Bellibolt|EL|-|B;Wattrel|EL|FL|A;Kilowattrel|EL|FL|A;Maschiff|DK|-|Q;Mabosstiff|DK|-|Q;Shroodle|PS|NM|Q;Grafaiai|PS|NM|B;Bramblin|GR|GH|O;Brambleghast|GR|GH|O;Toedscool|GD|GR|B;Toedscruel|GD|GR|B;Klawf|RK|-|Q;Capsakid|GR|-|B;Scovillain|GR|FR|B;Rellor|BG|-|O;Rabsca|BG|PY|P;Flittle|PY|-|P;Espathra|PY|-|A;Tinkatink|FY|ST|B;Tinkatuff|FY|ST|B;Tinkaton|FY|ST|B;Wiglett|WT|-|S;Wugtrio|WT|-|S;Bombirdier|FL|DK|A;Finizen|WT|-|S;Palafin|WT|-|B;Varoom|ST|PS|O;Revavroom|ST|PS|Q;Cyclizar|DG|NM|Q;Orthworm|ST|-|S;Glimmet|RK|PS|P;Glimmora|RK|PS|P;Greavard|GH|-|Q;Houndstone|GH|-|Q;Flamigo|FL|FG|A;Cetoddle|IC|-|Q;Cetitan|IC|-|T;Veluza|WT|PY|S;Dondozo|WT|-|S;Tatsugiri|DG|WT|S;Annihilape|FG|GH|B;Clodsire|PS|GD|Q;Farigiraf|NM|PY|Q;Dudunsparce|NM|-|S;Kingambit|DK|ST|T;Great Tusk|GD|FG|T;Scream Tail|FY|PY|O;Brute Bonnet|GR|DK|O;Flutter Mane|GH|FY|P;Slither Wing|BG|FG|Q;Sandy Shocks|EL|GD|Q;Iron Treads|GD|ST|Q;Iron Bundle|IC|WT|A;Iron Hands|FG|EL|T;Iron Jugulis|DK|FL|W;Iron Moth|FR|PS|W;Iron Thorns|RK|EL|T;Frigibax|DG|IC|B;Arctibax|DG|IC|B;Baxcalibur|DG|IC|T;Gimmighoul|GH|-|P;Gholdengo|ST|GH|B;Wo-Chien|DK|GR|S;Chien-Pao|DK|IC|Q;Ting-Lu|DK|GD|T;Chi-Yu|DK|FR|S;Roaring Moon|DG|DK|W;Iron Valiant|FY|FG|B;Koraidon|FG|DG|W;Miraidon|EL|DG|S;Walking Wake|WT|DG|B;Iron Leaves|GR|PY|Q;Dipplin|GR|DG|O;Poltchageist|GR|GH|P;Sinistcha|GR|GH|P;Okidogi|PS|FG|T;Munkidori|PS|PY|B;Fezandipiti|PS|FY|A;Ogerpon|GR|-|B;Archaludon|ST|DG|T;Hydrapple|GR|DG|S;Gouging Fire|FR|DG|Q;Raging Bolt|EL|DG|Q;Iron Boulder|RK|PY|Q;Iron Crown|ST|PY|Q;Terapagos|NM|-|Q;Pecharunt|PS|GH|P"
    )

    val allPokemon: List<PokemonSpecies> by lazy {
        val list = ArrayList<PokemonSpecies>(1025)
        var dex = 1
        for (gen in rawGenerations) {
            for (token in gen.split(';')) {
                if (token.isBlank()) continue
                val parts = token.split('|')
                val name = parts[0]
                val t1 = PokemonType.fromCode(parts[1])
                val t2 = if (parts[2] == "-") null else PokemonType.fromCode(parts[2])
                val shape = PokemonShape.fromCode(parts[3])
                list.add(PokemonSpecies(dexNumber = dex++, name = name, primaryType = t1, secondaryType = t2, shape = shape))
            }
        }
        list
    }

    private val captainDexNumbers = intArrayOf(
        384, // Rayquaza
        150, // Mewtwo
        6,   // Charizard
        94,  // Gengar
        25,  // Pikachu
        149, // Dragonite
        248, // Tyranitar
        448, // Lucario
        445, // Garchomp
        487, // Giratina
        493, // Arceus
        658, // Greninja
        890, // Eternatus
        1007,// Koraidon
        1008,// Miraidon
        1025 // Pecharunt
    )

    val teamCaptains: List<PokemonSpecies> by lazy {
        captainDexNumbers.map { getByDex(it) }
    }

    fun getByDex(dex: Int): PokemonSpecies {
        val all = allPokemon
        val idx = (dex - 1).coerceIn(0, all.lastIndex)
        return all[idx]
    }

    fun randomEnderMember(seed: Int? = null): PokemonSpecies {
        val all = allPokemon
        return if (seed != null) {
            all[((seed and 0x7FFFFFFF) % all.size)]
        } else {
            all.random()
        }
    }

    fun captainForPhase(phaseIndex: Int): PokemonSpecies {
        val caps = teamCaptains
        return caps[((phaseIndex % caps.size) + caps.size) % caps.size]
    }

    fun search(query: String, typeFilter: PokemonType? = null): List<PokemonSpecies> {
        val q = query.trim().lowercase()
        return allPokemon.filter { sp ->
            val typeOk = typeFilter == null || sp.primaryType == typeFilter || sp.secondaryType == typeFilter
            val queryOk = q.isEmpty() ||
                sp.name.lowercase().contains(q) ||
                sp.dexNumber.toString() == q ||
                sp.formattedDex.lowercase().contains(q)
            typeOk && queryOk
        }
    }
}
