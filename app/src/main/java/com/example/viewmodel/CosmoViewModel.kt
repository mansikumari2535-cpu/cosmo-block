package com.example.viewmodel

import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.CosmoAudioEngine
import com.example.data.ArmorSlot
import com.example.data.BlockType
import com.example.data.CUSTOM_CHARACTER_ID
import com.example.data.CharacterAbilityType
import com.example.data.CharacterCatalog
import com.example.data.CommanderProfile
import com.example.data.CosmoRepository
import com.example.data.CraftingRecipe
import com.example.data.CustomCharacterConfig
import com.example.data.GameCatalog
import com.example.data.GameMode
import com.example.data.InventorySlot
import com.example.data.ItemCategory
import com.example.data.SavedWorldSummary
import com.example.data.ToolType
import com.example.data.UpgradeTrack
import com.example.engine.GameSimulation
import com.example.engine.HudSnapshot
import com.example.engine.MobKind
import com.example.engine.PlanetWorld
import com.example.engine.SimulationCallbacks
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

enum class AppScreen {
    MAIN_MENU,
    GAMEPLAY
}

class CosmoViewModel(
    private val repository: CosmoRepository,
    private val accountId: Long,
    private val username: String
) : ViewModel() {

    val audio = CosmoAudioEngine()

    private val _screen = MutableStateFlow(AppScreen.MAIN_MENU)
    val screen: StateFlow<AppScreen> = _screen.asStateFlow()

    private val _profile = MutableStateFlow(
        CommanderProfile(accountId = accountId, commanderName = username)
    )
    val profile: StateFlow<CommanderProfile> = _profile.asStateFlow()

    private val _selectedHotbarIndex = MutableStateFlow(0)
    val selectedHotbarIndex: StateFlow<Int> = _selectedHotbarIndex.asStateFlow()

    private val _hud = MutableStateFlow(
        HudSnapshot(
            health = 20,
            maxHealth = 20,
            hunger = 20,
            oxygen = 20,
            maxOxygen = 20,
            armorPoints = 0,
            isSubmerged = false,
            oxygenDraining = false,
            activeBossName = null,
            activeBossTitle = null,
            activeBossHp = 0,
            activeBossMaxHp = 1,
            bossAbilityBanner = null,
            targetBlockName = null,
            miningProgress = 0f,
            nearLaunchpad = false,
            nearChest = false,
            hazardActive = false,
            dayTimeNormalized = 0.25f,
            biomeName = "Plains",
            playerX = 0,
            playerY = 40,
            playerZ = 0
        )
    )
    val hud: StateFlow<HudSnapshot> = _hud.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _openChestTrigger = MutableStateFlow(false)
    val openChestTrigger: StateFlow<Boolean> = _openChestTrigger.asStateFlow()

    private val _openCraftingTableTrigger = MutableStateFlow(false)
    val openCraftingTableTrigger: StateFlow<Boolean> = _openCraftingTableTrigger.asStateFlow()

    private val _openFurnaceTrigger = MutableStateFlow(false)
    val openFurnaceTrigger: StateFlow<Boolean> = _openFurnaceTrigger.asStateFlow()

    private val _openSpaceMapTrigger = MutableStateFlow(false)
    val openSpaceMapTrigger: StateFlow<Boolean> = _openSpaceMapTrigger.asStateFlow()

    private val _openUpgradeForgeTrigger = MutableStateFlow(false)
    val openUpgradeForgeTrigger: StateFlow<Boolean> = _openUpgradeForgeTrigger.asStateFlow()

    private val _isLoadingWorld = MutableStateFlow(true)
    val isLoadingWorld: StateFlow<Boolean> = _isLoadingWorld.asStateFlow()

    private val _debugEnabled = MutableStateFlow(false)
    val debugEnabled: StateFlow<Boolean> = _debugEnabled.asStateFlow()

    private val _minimapEnabled = MutableStateFlow(true)
    val minimapEnabled: StateFlow<Boolean> = _minimapEnabled.asStateFlow()

    private val _chatLogEnabled = MutableStateFlow(true)
    val chatLogEnabled: StateFlow<Boolean> = _chatLogEnabled.asStateFlow()

    private val _chatMessages = MutableStateFlow(listOf("[Cosmo] Ready! Type /help for commands."))
    val chatMessages: StateFlow<List<String>> = _chatMessages.asStateFlow()

    private val _savedWorlds = MutableStateFlow<List<SavedWorldSummary>>(emptyList())
    val savedWorlds: StateFlow<List<SavedWorldSummary>> = _savedWorlds.asStateFlow()

    private val _selectedWorldId = MutableStateFlow("default")
    val selectedWorldId: StateFlow<String> = _selectedWorldId.asStateFlow()

    @Volatile
    private var launchTargetPlanetId: String? = null

    @Volatile
    private var launchModeOverride: GameMode? = null

    @Volatile
    private var activeLoadedWorldId: String = "default"

    private val worldLoadMutex = Mutex()
    private var initialWorld = PlanetWorld(GameCatalog.getPlanet("earth"), 133742L)
    private var worldDirty = false
    private var profileDirty = false
    private var syncJob: Job? = null

    val simulation: GameSimulation = GameSimulation(
        world = initialWorld,
        audio = audio,
        callbacks = object : SimulationCallbacks {
            override fun onBlockMined(block: BlockType, dropItemId: String?) {
                viewModelScope.launch {
                    handleBlockMined(block, dropItemId)
                }
            }

            override fun onBlockPlaced(block: BlockType) {
                viewModelScope.launch {
                    handleBlockPlaced(block)
                }
            }

            override fun onEnemyDefeated(isBoss: Boolean, xpReward: Long, loot: Map<String, Int>) {
                viewModelScope.launch {
                    handleEnemyDefeated(isBoss, xpReward, loot)
                }
            }

            override fun onPlayerDamaged(newHealth: Int, died: Boolean) {
                viewModelScope.launch {
                    val current = _profile.value
                    val updated = current.copy(
                        health = newHealth.toLong(),
                        hunger = if (died) 20L else current.hunger
                    )
                    _profile.value = updated
                    profileDirty = true
                    if (died) {
                        showToast("You died! Respawned at Spawn.")
                    }
                }
            }

            override fun onHungerChanged(newHunger: Int, newHealth: Int) {
                viewModelScope.launch {
                    val p = _profile.value
                    val maxHp = p.effectiveMaxHealth()
                    _profile.value = p.copy(
                        hunger = newHunger.toLong().coerceIn(0L, 20L),
                        maxHealth = maxHp,
                        health = newHealth.toLong().coerceIn(0L, maxHp)
                    )
                    profileDirty = true
                }
            }

            override fun onEatHeldItem() {
                viewModelScope.launch {
                    eatHeldItem()
                }
            }

            override fun onOpenCraftingTable() {
                _openCraftingTableTrigger.value = true
            }

            override fun onOpenFurnace() {
                _openFurnaceTrigger.value = true
            }

            override fun onOpenChest() {
                _openChestTrigger.value = true
            }

            override fun onOpenSpaceMap() {
                _openSpaceMapTrigger.value = true
            }

            override fun onOpenUpgradeForge() {
                _openUpgradeForgeTrigger.value = true
            }

            override fun onVerityWardenDefeated() {
                viewModelScope.launch {
                    val current = _profile.value
                    val updatedAchievements = (current.unlockedAchievements + "Verity Silenced").distinct()
                    val next = awardXpAndCheckMissions(
                        current.copy(unlockedAchievements = updatedAchievements),
                        0L
                    )
                    _profile.value = next
                    profileDirty = true
                    showToast("Verity Warden defeated! Unlocked Deep Dark Verity!")
                    saveProfileNow()
                }
            }

            override fun onWitherBossDefeated() {
                viewModelScope.launch {
                    val current = _profile.value
                    val updatedAchievements = (current.unlockedAchievements + "Withering Heights").distinct()
                    val next = awardXpAndCheckMissions(
                        current.copy(unlockedAchievements = updatedAchievements),
                        0L
                    )
                    _profile.value = next
                    profileDirty = true
                    showToast("The Wither defeated! Claimed the Nether Star!")
                    saveProfileNow()
                }
            }

            override fun onActivateEndPortal() {
                viewModelScope.launch {
                    val curPlanet = simulation.world.planet.id
                    if (!GameSimulation.isEndPortalPlanetAllowed(curPlanet)) {
                        showToast("End Portal only activates on The Sun!")
                        return@launch
                    }
                    val current = _profile.value
                    val nextUnlocked = (current.unlockedPlanets + "end").distinct()
                    _profile.value = current.copy(unlockedPlanets = nextUnlocked)
                    profileDirty = true
                    showToast("Sun End Portal ignited! Entering The End...")
                    travelToPlanet("end")
                }
            }

            override fun onConsumeItem(itemId: String, qty: Int): Boolean {
                val cur = _profile.value
                if (cur.gameMode == GameMode.CREATIVE.name) return true
                if (cur.countItem(itemId) < qty.toLong()) return false
                val next = cur.consumeItem(itemId, qty)
                _profile.value = next
                simulation.profile = next
                profileDirty = true
                viewModelScope.launch {
                    syncHeldItemToSimulation(next, _selectedHotbarIndex.value)
                }
                return true
            }

            override fun onConsumeSelectedSlot(qty: Int) {
                val cur = _profile.value
                if (cur.gameMode == GameMode.CREATIVE.name) return
                val idx = _selectedHotbarIndex.value
                val next = cur.consumeFromSlot(idx, qty)
                _profile.value = next
                simulation.profile = next
                profileDirty = true
                viewModelScope.launch {
                    syncHeldItemToSimulation(next, idx)
                }
            }

            override fun onWeaponToast(message: String) {
                viewModelScope.launch {
                    showToast(message)
                }
            }

            override fun onUseSpecialHeldItem() {
                viewModelScope.launch {
                    useSpecialHeldItem()
                }
            }
        }
    )

    init {
        viewModelScope.launch {
            _isLoadingWorld.value = true
            try {
                val ensured = repository.ensureProfileExists(accountId, username)
                ensured.onSuccess { loaded ->
                    val worlds = repository.listSavedWorlds(accountId).getOrDefault(emptyList())
                    _savedWorlds.value = worlds
                    val initialSelectedWorld = worlds.firstOrNull()
                    val resolvedWorldId = initialSelectedWorld?.worldId ?: "default"
                    _selectedWorldId.value = resolvedWorldId

                    val modeOverride = launchModeOverride
                    val resolvedPlanetId = launchTargetPlanetId
                        ?: initialSelectedWorld?.activePlanetId?.ifBlank { "earth" }
                        ?: loaded.activePlanetId.ifBlank { "earth" }
                    val resolvedMode = modeOverride?.name
                        ?: initialSelectedWorld?.gameMode
                        ?: loaded.gameMode
                    val resolvedUnlocked = if (modeOverride == GameMode.CREATIVE || resolvedMode == GameMode.CREATIVE.name) {
                        GameCatalog.planets.map { it.id }
                    } else {
                        loaded.unlockedPlanets.ifEmpty { listOf("earth") }
                    }
                    val effective = loaded.copy(
                        gameMode = resolvedMode,
                        activePlanetId = resolvedPlanetId,
                        unlockedPlanets = resolvedUnlocked
                    )
                    if (effective != loaded) {
                        profileDirty = true
                    }
                    _profile.value = effective
                    applyProfileToSimulation(effective)
                    audio.setVolumes(effective.musicVolume, effective.sfxVolume, effective.musicEnabled, effective.sfxEnabled)
                    loadPlanetWorld(resolvedPlanetId, resolvedWorldId)
                }
            } finally {
                _isLoadingWorld.value = false
            }
        }

        syncJob = viewModelScope.launch {
            while (true) {
                delay(4000L)
                flushPendingSaves()
            }
        }
    }

    fun consumeChestTrigger() {
        _openChestTrigger.value = false
    }

    fun consumeCraftingTableTrigger() {
        _openCraftingTableTrigger.value = false
    }

    fun consumeFurnaceTrigger() {
        _openFurnaceTrigger.value = false
    }

    fun consumeSpaceMapTrigger() {
        _openSpaceMapTrigger.value = false
    }

    fun consumeUpgradeForgeTrigger() {
        _openUpgradeForgeTrigger.value = false
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    private fun appendChatLog(line: String) {
        _chatMessages.value = (_chatMessages.value + line).takeLast(18)
    }

    private fun showToast(msg: String) {
        _toastMessage.value = msg
        appendChatLog(msg)
    }

    fun updateHud(snapshot: HudSnapshot) {
        _hud.value = snapshot
    }

    fun selectWorld(worldId: String) {
        _selectedWorldId.value = worldId
        val target = _savedWorlds.value.firstOrNull { it.worldId == worldId } ?: return
        val current = _profile.value
        val mode = if (target.gameMode == GameMode.CREATIVE.name) GameMode.CREATIVE else GameMode.SURVIVAL
        val unlocked = if (mode == GameMode.CREATIVE) {
            GameCatalog.planets.map { it.id }
        } else {
            current.unlockedPlanets.ifEmpty { listOf("earth") }
        }
        val next = current.copy(
            gameMode = mode.name,
            activePlanetId = target.activePlanetId.ifBlank { "earth" },
            unlockedPlanets = unlocked
        )
        _profile.value = next
        applyProfileToSimulation(next)
    }

    fun playSavedWorld(worldId: String, mode: GameMode, overridePlanetId: String? = null) {
        _selectedWorldId.value = worldId
        val targetWorld = _savedWorlds.value.firstOrNull { it.worldId == worldId }
        val resolvedPlanet = overridePlanetId?.takeIf { id -> GameCatalog.planets.any { it.id == id } }
            ?: targetWorld?.activePlanetId?.takeIf { id -> GameCatalog.planets.any { it.id == id } }
            ?: "earth"
        startPlay(mode, resolvedPlanet, worldId)
    }

    fun createAndSaveWorld(
        worldName: String,
        mode: GameMode,
        optionalSeed: String?,
        planetId: String = "earth",
        launchImmediately: Boolean = false
    ) {
        viewModelScope.launch {
            val result = repository.createSavedWorld(
                accountId = accountId,
                name = worldName,
                gameMode = mode.name,
                optionalSeedText = optionalSeed,
                planetId = planetId
            )
            result.onSuccess { created ->
                val list = repository.listSavedWorlds(accountId).getOrDefault(emptyList())
                _savedWorlds.value = list
                _selectedWorldId.value = created.worldId
                showToast("Saved world '${created.name}'!")
                if (launchImmediately) {
                    startPlay(mode, created.activePlanetId, created.worldId)
                }
            }.onFailure {
                showToast("Failed to create world.")
            }
        }
    }

    fun deleteSavedWorld(worldId: String) {
        viewModelScope.launch {
            if (_savedWorlds.value.size <= 1) {
                showToast("Keep at least one world in your list.")
                return@launch
            }
            repository.deleteSavedWorld(accountId, worldId)
            val remaining = repository.listSavedWorlds(accountId).getOrDefault(emptyList())
            _savedWorlds.value = remaining
            if (_selectedWorldId.value == worldId) {
                remaining.firstOrNull()?.let { selectWorld(it.worldId) }
            }
            showToast("World removed.")
        }
    }

    fun startPlay(mode: GameMode, targetPlanetId: String? = null, worldIdOverride: String? = null) {
        val current = _profile.value
        val targetWorldId = (worldIdOverride ?: _selectedWorldId.value).ifBlank { "default" }
        _selectedWorldId.value = targetWorldId
        val resolvedPlanetId = targetPlanetId?.takeIf { id -> GameCatalog.planets.any { it.id == id } }
            ?: current.activePlanetId.ifBlank { "earth" }
        launchTargetPlanetId = resolvedPlanetId
        launchModeOverride = mode

        val updatedUnlocked = if (mode == GameMode.CREATIVE) {
            GameCatalog.planets.map { it.id }
        } else {
            current.unlockedPlanets.ifEmpty { listOf("earth") }
        }
        val next = current.copy(
            gameMode = mode.name,
            activePlanetId = resolvedPlanetId,
            unlockedPlanets = updatedUnlocked
        )
        val needWorldSwitch = resolvedPlanetId != simulation.world.planet.id ||
            targetWorldId != activeLoadedWorldId ||
            _isLoadingWorld.value
        _profile.value = next
        applyProfileToSimulation(next)
        simulation.flyMode = (mode == GameMode.CREATIVE)
        _screen.value = AppScreen.GAMEPLAY
        audio.setVolumes(next.musicVolume, next.sfxVolume, next.musicEnabled, next.sfxEnabled)
        audio.startAmbientMusic()
        profileDirty = true

        viewModelScope.launch {
            repository.updateSavedWorldState(accountId, targetWorldId, resolvedPlanetId, mode.name)
            _savedWorlds.value = repository.listSavedWorlds(accountId).getOrDefault(_savedWorlds.value)
            if (needWorldSwitch) {
                _isLoadingWorld.value = true
                try {
                    flushPendingSaves()
                    loadPlanetWorld(resolvedPlanetId, targetWorldId)
                    flushPendingSaves()
                } finally {
                    _isLoadingWorld.value = false
                }
            } else {
                flushPendingSaves()
            }
        }
    }

    fun startNewGame(mode: GameMode) {
        val prev = _profile.value
        val freshSeed = (System.currentTimeMillis() xor (accountId * 7919L)) and 0x7FFFFFFFL
        val unlockedWorlds = if (mode == GameMode.CREATIVE) {
            GameCatalog.planets.map { it.id }
        } else {
            listOf("earth")
        }
        val baseFresh = CommanderProfile(
            accountId = accountId,
            commanderName = prev.commanderName,
            gameMode = mode.name,
            activePlanetId = "earth",
            unlockedPlanets = unlockedWorlds,
            musicEnabled = prev.musicEnabled,
            sfxEnabled = prev.sfxEnabled,
            thirdPersonCamera = prev.thirdPersonCamera,
            selectedCharacterId = prev.selectedCharacterId,
            unlockedCharacters = (CharacterCatalog.STARTER_IDS + prev.unlockedCharacters).distinct(),
            customCharacterEncoded = prev.customCharacterEncoded,
            graphicsQuality = prev.graphicsQuality,
            musicVolume = prev.musicVolume,
            sfxVolume = prev.sfxVolume,
            lookSensitivity = prev.lookSensitivity,
            touchControlsEnabled = prev.touchControlsEnabled
        )
        val maxHp = baseFresh.effectiveMaxHealth()
        val fresh = baseFresh.copy(maxHealth = maxHp, health = maxHp)

        val targetWorldId = _selectedWorldId.value.ifBlank { "default" }
        launchTargetPlanetId = "earth"
        launchModeOverride = mode
        _profile.value = fresh
        _selectedHotbarIndex.value = 0
        applyProfileToSimulation(fresh)
        simulation.flyMode = (mode == GameMode.CREATIVE)
        _screen.value = AppScreen.GAMEPLAY
        audio.setVolumes(fresh.musicVolume, fresh.sfxVolume, fresh.musicEnabled, fresh.sfxEnabled)
        audio.startAmbientMusic()
        profileDirty = true
        worldDirty = false

        viewModelScope.launch {
            _isLoadingWorld.value = true
            try {
                repository.updateProfile(accountId, fresh)
                repository.savePlanetDelta(accountId, "earth", freshSeed, emptyMap(), targetWorldId)
                repository.updateSavedWorldState(accountId, targetWorldId, "earth", mode.name)
                _savedWorlds.value = repository.listSavedWorlds(accountId).getOrDefault(_savedWorlds.value)
                activeLoadedWorldId = targetWorldId
                val earth = GameCatalog.getPlanet("earth")
                val freshWorld = withContext(Dispatchers.Default) {
                    PlanetWorld(earth, freshSeed, emptyMap())
                }
                simulation.switchWorld(freshWorld)
                showToast("New ${mode.name.lowercase().replaceFirstChar { it.uppercase() }} world created!")
            } finally {
                _isLoadingWorld.value = false
            }
        }
    }

    fun selectCharacter(characterId: String) {
        val current = _profile.value
        val customCfg = current.customCharacterConfig()
        val ch = CharacterCatalog.getById(characterId, customCfg)
        val isCreative = current.gameMode == GameMode.CREATIVE.name
        val unlockedSet = (current.unlockedCharacters + CharacterCatalog.STARTER_IDS).toSet()
        if (!isCreative && ch.id != CUSTOM_CHARACTER_ID && !ch.starterUnlocked && ch.id !in unlockedSet) {
            val prog = ch.progressProvider(current)
            showToast("Locked: ${prog.requirementLabel} (${prog.current}/${prog.target})")
            return
        }
        val nextUnlocked = if (ch.id in current.unlockedCharacters) {
            current.unlockedCharacters
        } else {
            (current.unlockedCharacters + ch.id).distinct()
        }
        val withChar = current.copy(
            selectedCharacterId = ch.id,
            unlockedCharacters = nextUnlocked
        )
        val newMaxHp = withChar.effectiveMaxHealth()
        val updated = withChar.copy(
            maxHealth = newMaxHp,
            health = withChar.health.coerceIn(1L, newMaxHp)
        )
        _profile.value = updated
        applyProfileToSimulation(updated)
        audio.playCraft()
        showToast("Selected ${ch.name} — ${ch.title}!")
        profileDirty = true
        saveProfileNow()
    }

    fun saveCustomCharacter(config: CustomCharacterConfig, selectNow: Boolean) {
        val canonical = config.encode()
        val current = _profile.value
        val nextUnlocked = (current.unlockedCharacters + CUSTOM_CHARACTER_ID).distinct()
        val nextSel = if (selectNow) CUSTOM_CHARACTER_ID else current.selectedCharacterId
        val draft = current.copy(
            selectedCharacterId = nextSel,
            unlockedCharacters = nextUnlocked,
            customCharacterEncoded = canonical
        )
        val newMaxHp = draft.effectiveMaxHealth()
        val updated = draft.copy(
            maxHealth = newMaxHp,
            health = draft.health.coerceIn(1L, newMaxHp)
        )
        _profile.value = updated
        applyProfileToSimulation(updated)
        audio.playCraft()
        val cleanName = CustomCharacterConfig.decode(canonical).name
        showToast(if (selectNow) "Saved & Equipped $cleanName!" else "Saved Custom Character: $cleanName")
        profileDirty = true
        saveProfileNow()
    }

    fun triggerCharacterAbility() {
        simulation.triggerCharacterAbility()
    }

    fun updateSettings(
        graphicsQuality: String,
        musicVolume: Float,
        sfxVolume: Float,
        lookSensitivity: Float,
        touchControlsEnabled: Boolean,
        thirdPersonCamera: Boolean
    ) {
        val cleanQuality = when (graphicsQuality.uppercase()) {
            "LOW", "MEDIUM", "HIGH" -> graphicsQuality.uppercase()
            else -> "MEDIUM"
        }
        val cleanMusic = musicVolume.coerceIn(0f, 1f)
        val cleanSfx = sfxVolume.coerceIn(0f, 1f)
        val cleanSens = lookSensitivity.coerceIn(0.25f, 3.0f)
        val updated = _profile.value.copy(
            graphicsQuality = cleanQuality,
            musicVolume = cleanMusic,
            sfxVolume = cleanSfx,
            musicEnabled = cleanMusic > 0.01f,
            sfxEnabled = cleanSfx > 0.01f,
            lookSensitivity = cleanSens,
            touchControlsEnabled = touchControlsEnabled,
            thirdPersonCamera = thirdPersonCamera
        )
        _profile.value = updated
        applyProfileToSimulation(updated)
        audio.setVolumes(cleanMusic, cleanSfx, updated.musicEnabled, updated.sfxEnabled)
        profileDirty = true
        saveProfileNow()
        showToast("Settings saved!")
    }

    fun returnToMainMenu() {
        launchTargetPlanetId = null
        launchModeOverride = null
        flushPendingSavesAsync()
        audio.stopAmbientMusic()
        _screen.value = AppScreen.MAIN_MENU
    }

    suspend fun flushBeforeLogout() {
        audio.stopAmbientMusic()
        flushPendingSaves()
    }

    fun selectHotbarSlot(index: Int) {
        val safeIdx = index.coerceIn(0, 8)
        _selectedHotbarIndex.value = safeIdx
        syncHeldItemToSimulation(_profile.value, safeIdx)
    }

    private fun syncHeldItemToSimulation(p: CommanderProfile, slotIdx: Int) {
        simulation.profile = p
        val slot = p.hotbarSlot(slotIdx)
        val item = if (slot.isEmpty) null else GameCatalog.getItem(slot.itemId)
        val pickSpeedMult = 1f + p.pickaxeUpgradeLevel.coerceIn(0, CommanderProfile.MAX_UPGRADE_LEVEL) * 0.25f
        val weaponDmgBonus = p.weaponUpgradeLevel.coerceIn(0, CommanderProfile.MAX_UPGRADE_LEVEL) * 3
        simulation.fortuneBonusChance = p.pickaxeUpgradeLevel.coerceIn(0, CommanderProfile.MAX_UPGRADE_LEVEL) * 0.12f
        simulation.attackCooldownMultiplier = (1f - p.weaponUpgradeLevel.coerceIn(0, CommanderProfile.MAX_UPGRADE_LEVEL) * 0.10f).coerceAtLeast(0.45f)

        if (item == null) {
            simulation.heldItemId = ""
            simulation.heldItemCategory = ItemCategory.MATERIAL
            simulation.heldItemColor = 0xFFD8A878.toInt()
            simulation.selectedBlock = null
            simulation.equippedToolType = ToolType.NONE
            simulation.equippedToolTier = 0
            simulation.miningPower = 1.15f * pickSpeedMult
            simulation.attackDamage = 2 + (weaponDmgBonus / 2)
            return
        }

        simulation.heldItemId = item.id
        simulation.heldItemCategory = item.category
        simulation.heldItemColor = item.colorArgb
        simulation.selectedBlock = item.blockType

        if (item.category == ItemCategory.TOOL || item.category == ItemCategory.WEAPON || item.category == ItemCategory.THROWABLE) {
            simulation.equippedToolType = item.toolType
            simulation.equippedToolTier = item.toolTier
            simulation.miningPower = item.miningPower * pickSpeedMult
            simulation.attackDamage = item.attackDamage + weaponDmgBonus
            if (item.category != ItemCategory.THROWABLE && p.equippedToolId != item.id) {
                _profile.value = p.copy(equippedToolId = item.id)
                profileDirty = true
            }
        } else {
            simulation.equippedToolType = ToolType.NONE
            simulation.equippedToolTier = 0
            simulation.miningPower = 1.15f * pickSpeedMult
            simulation.attackDamage = 2 + (weaponDmgBonus / 2)
        }
    }

    fun swapInventorySlots(fromIdx: Int, toIdx: Int) {
        val next = _profile.value.swapOrMergeSlots(fromIdx, toIdx)
        _profile.value = next
        syncHeldItemToSimulation(next, _selectedHotbarIndex.value)
        profileDirty = true
        saveProfileNow()
    }

    fun consolidateInventory() {
        val next = _profile.value.consolidateInventory()
        _profile.value = next
        syncHeldItemToSimulation(next, _selectedHotbarIndex.value)
        audio.playCraft()
        showToast("Sorted & stacked backpack!")
        profileDirty = true
        saveProfileNow()
    }

    fun moveSlotToHotbar(fromIdx: Int) {
        val next = _profile.value.moveSlotToHotbar(fromIdx)
        _profile.value = next
        syncHeldItemToSimulation(next, _selectedHotbarIndex.value)
        profileDirty = true
        saveProfileNow()
    }

    fun splitInventorySlot(slotIdx: Int) {
        val before = _profile.value
        val next = before.splitStackHalf(slotIdx)
        if (next == before) {
            showToast("Need stack >= 2 and an empty slot to split!")
            return
        }
        _profile.value = next
        syncHeldItemToSimulation(next, _selectedHotbarIndex.value)
        profileDirty = true
        saveProfileNow()
    }

    fun discardFromSlot(slotIdx: Int, wholeStack: Boolean = false) {
        val p = _profile.value
        val src = p.slots.getOrNull(slotIdx) ?: return
        if (src.isEmpty) return
        val dropAmt = if (wholeStack) src.count else 1
        val next = p.consumeFromSlot(slotIdx, dropAmt)
        _profile.value = next
        syncHeldItemToSimulation(next, _selectedHotbarIndex.value)
        val itemName = GameCatalog.getItem(src.itemId)?.name ?: src.itemId
        showToast(if (wholeStack) "Dropped $itemName ×$dropAmt" else "Dropped $itemName")
        profileDirty = true
        saveProfileNow()
    }

    fun dropSelectedHotbarItem(wholeStack: Boolean = false) {
        val slotIdx = _selectedHotbarIndex.value
        val src = _profile.value.slots.getOrNull(slotIdx)
        if (src == null || src.isEmpty) {
            showToast("Nothing selected to drop!")
            return
        }
        discardFromSlot(slotIdx, wholeStack)
    }

    fun giveCreativeItem(itemId: String, amount: Int = 64) {
        val item = GameCatalog.getItem(itemId) ?: return
        val qty = if (item.maxStack == 1) 1 else amount
        val targetSlot = _selectedHotbarIndex.value
        val current = _profile.value
        val next = if (current.hotbarSlot(targetSlot).isEmpty) {
            current.setSlot(targetSlot, InventorySlot(itemId, qty))
        } else {
            current.addItem(itemId, qty)
        }
        _profile.value = next
        syncHeldItemToSimulation(next, _selectedHotbarIndex.value)
        profileDirty = true
        saveProfileNow()
    }

    fun equipArmorFromSlot(slotIndex: Int) {
        val p = _profile.value
        val slot = p.slots.getOrNull(slotIndex) ?: return
        if (slot.isEmpty) return
        val item = GameCatalog.getItem(slot.itemId) ?: return
        val armorSlot = item.armorSlot ?: return

        val previousId = when (armorSlot) {
            ArmorSlot.HELMET -> p.helmetId
            ArmorSlot.CHESTPLATE -> p.chestplateId
            ArmorSlot.LEGGINGS -> p.leggingsId
            ArmorSlot.BOOTS -> p.bootsId
        }

        var next = p.consumeFromSlot(slotIndex, 1)
        if (previousId.isNotBlank()) {
            next = next.addItem(previousId, 1)
        }
        next = when (armorSlot) {
            ArmorSlot.HELMET -> next.copy(helmetId = item.id)
            ArmorSlot.CHESTPLATE -> next.copy(chestplateId = item.id)
            ArmorSlot.LEGGINGS -> next.copy(leggingsId = item.id)
            ArmorSlot.BOOTS -> next.copy(bootsId = item.id)
        }
        _profile.value = next
        simulation.armorPoints = next.totalArmorPoints()
        syncHeldItemToSimulation(next, _selectedHotbarIndex.value)
        audio.playCraft()
        showToast("Equipped ${item.name}!")
        profileDirty = true
        saveProfileNow()
    }

    fun unequipArmor(armorSlot: ArmorSlot) {
        val p = _profile.value
        val equippedId = when (armorSlot) {
            ArmorSlot.HELMET -> p.helmetId
            ArmorSlot.CHESTPLATE -> p.chestplateId
            ArmorSlot.LEGGINGS -> p.leggingsId
            ArmorSlot.BOOTS -> p.bootsId
        }
        if (equippedId.isBlank()) return
        var next = p.addItem(equippedId, 1)
        next = when (armorSlot) {
            ArmorSlot.HELMET -> next.copy(helmetId = "")
            ArmorSlot.CHESTPLATE -> next.copy(chestplateId = "")
            ArmorSlot.LEGGINGS -> next.copy(leggingsId = "")
            ArmorSlot.BOOTS -> next.copy(bootsId = "")
        }
        _profile.value = next
        simulation.armorPoints = next.totalArmorPoints()
        profileDirty = true
        saveProfileNow()
    }

    fun equipSuit(suitId: String) {
        val suit = GameCatalog.getItem(suitId) ?: return
        val updated = _profile.value.copy(equippedSuitId = suitId)
        _profile.value = updated
        applyProfileToSimulation(updated)
        profileDirty = true
        audio.playCraft()
        showToast("Equipped ${suit.name}!")
        saveProfileNow()
    }

    fun matchGridRecipe(grid: List<String>, gridSize: Int): CraftingRecipe? {
        val nonEmpty = grid.count { it.isNotBlank() }
        if (nonEmpty == 0) return null

        // 1. Check shaped pattern recipes first (bounding-box trimmed)
        val trimmedGrid = trimGrid(grid, gridSize)
        for (recipe in GameCatalog.recipes) {
            if (recipe.gridSize > gridSize) continue
            if (recipe.pattern.isNotEmpty()) {
                val trimmedPattern = trimPattern(recipe.pattern, recipe.patternKey)
                if (trimmedGrid == trimmedPattern) {
                    return recipe
                }
            }
        }

        // 2. Fallback: exact ingredient count match for shapeless recipes
        val counts = LinkedHashMap<String, Int>()
        for (id in grid) {
            if (id.isNotBlank()) counts[id] = (counts[id] ?: 0) + 1
        }
        return GameCatalog.recipes.firstOrNull { recipe ->
            recipe.gridSize <= gridSize && recipe.pattern.isEmpty() && recipe.ingredients == counts
        }
    }

    private fun trimGrid(grid: List<String>, size: Int): List<List<String>> {
        var minR = size
        var maxR = -1
        var minC = size
        var maxC = -1
        for (r in 0 until size) {
            for (c in 0 until size) {
                val v = grid.getOrElse(r * size + c) { "" }
                if (v.isNotBlank()) {
                    if (r < minR) minR = r
                    if (r > maxR) maxR = r
                    if (c < minC) minC = c
                    if (c > maxC) maxC = c
                }
            }
        }
        if (maxR < minR) return emptyList()
        return (minR..maxR).map { r ->
            (minC..maxC).map { c -> grid.getOrElse(r * size + c) { "" } }
        }
    }

    private fun trimPattern(pattern: List<String>, key: Map<Char, String>): List<List<String>> {
        val h = pattern.size
        val w = pattern.maxOfOrNull { it.length } ?: 0
        var minR = h
        var maxR = -1
        var minC = w
        var maxC = -1
        for (r in 0 until h) {
            for (c in 0 until w) {
                val ch = pattern[r].getOrElse(c) { ' ' }
                if (ch != ' ' && key.containsKey(ch)) {
                    if (r < minR) minR = r
                    if (r > maxR) maxR = r
                    if (c < minC) minC = c
                    if (c > maxC) maxC = c
                }
            }
        }
        if (maxR < minR) return emptyList()
        return (minR..maxR).map { r ->
            (minC..maxC).map { c ->
                val ch = pattern[r].getOrElse(c) { ' ' }
                if (ch == ' ') "" else (key[ch] ?: "")
            }
        }
    }

    fun craftFromGrid(grid: List<String>, gridSize: Int): Boolean {
        val matched = matchGridRecipe(grid, gridSize) ?: return false
        craftRecipe(matched)
        return true
    }

    fun craftRecipe(recipe: CraftingRecipe) {
        var p = _profile.value
        val isCreative = p.gameMode == GameMode.CREATIVE.name

        if (!isCreative) {
            for ((ingId, reqQty) in recipe.ingredients) {
                if (p.countItem(ingId) < reqQty) {
                    showToast("Missing resources for crafting!")
                    return
                }
            }
            for ((ingId, reqQty) in recipe.ingredients) {
                p = p.consumeItem(ingId, reqQty)
            }
        }

        val resultItem = GameCatalog.getItem(recipe.resultItemId)
        val unlocked = p.unlockedPlanets.toMutableSet()
        when (recipe.unlockPlanetUnlockId) {
            "nether_moon" -> unlocked.addAll(listOf("nether", "moon", "mercury", "venus", "mars"))
            "end_outer" -> unlocked.addAll(listOf("jupiter", "saturn", "uranus", "neptune"))
            "sun" -> unlocked.add("sun")
        }

        p = p.copy(unlockedPlanets = unlocked.toList())
        if (resultItem?.category == ItemCategory.SUIT) {
            p = p.copy(equippedSuitId = resultItem.id)
        } else {
            p = p.addItem(recipe.resultItemId, recipe.resultCount)
        }

        val isAtomScientist = p.activeCharacter().abilityType == CharacterAbilityType.CRAFTING_SAVINGS
        var refundedItems = 0
        if (!isCreative && isAtomScientist && recipe.ingredients.isNotEmpty()) {
            val firstIng = recipe.ingredients.entries.firstOrNull()
            if (firstIng != null && firstIng.value >= 2 && kotlin.random.Random.nextFloat() < 0.30f) {
                p = p.addItem(firstIng.key, 1)
                refundedItems = 1
            }
        }

        val bonusXp = if (isAtomScientist) 30L else 20L
        p = awardXpAndCheckMissions(p, bonusXp)
        _profile.value = p
        applyProfileToSimulation(p)
        audio.playCraft()
        val perkNote = if (refundedItems > 0) " (+Lab Refund!)" else ""
        showToast("Crafted ${resultItem?.name ?: recipe.resultItemId} x${recipe.resultCount}!$perkNote")
        profileDirty = true
        saveProfileNow()
    }

    fun loadSlotToFurnaceInput(slotIndex: Int) {
        val p = _profile.value
        val s = p.slots.getOrNull(slotIndex) ?: return
        if (s.isEmpty) return
        if (GameCatalog.findSmeltingOutput(s.itemId) == null) {
            showToast("Item cannot be smelted!")
            return
        }
        val curIn = p.furnaceInput
        if (!curIn.isEmpty && curIn.itemId != s.itemId) {
            showToast("Clear Furnace input first!")
            return
        }
        val maxAdd = (64 - curIn.count).coerceAtLeast(0)
        val move = minOf(s.count, maxAdd)
        if (move <= 0) return

        val next = p.consumeFromSlot(slotIndex, move).copy(
            furnaceInput = InventorySlot(s.itemId, curIn.count + move)
        )
        _profile.value = next
        syncHeldItemToSimulation(next, _selectedHotbarIndex.value)
        profileDirty = true
    }

    fun loadSlotToFurnaceFuel(slotIndex: Int) {
        val p = _profile.value
        val s = p.slots.getOrNull(slotIndex) ?: return
        if (s.isEmpty) return
        val item = GameCatalog.getItem(s.itemId)
        if (item == null || item.fuelTicks <= 0) {
            showToast("Use Coal, Logs, Planks, or Sticks as fuel!")
            return
        }
        val curFuel = p.furnaceFuel
        if (!curFuel.isEmpty && curFuel.itemId != s.itemId) {
            showToast("Clear Furnace fuel slot first!")
            return
        }
        val maxAdd = (64 - curFuel.count).coerceAtLeast(0)
        val move = minOf(s.count, maxAdd)
        if (move <= 0) return

        val next = p.consumeFromSlot(slotIndex, move).copy(
            furnaceFuel = InventorySlot(s.itemId, curFuel.count + move)
        )
        _profile.value = next
        syncHeldItemToSimulation(next, _selectedHotbarIndex.value)
        profileDirty = true
    }

    fun clearFurnaceInput() {
        val p = _profile.value
        if (p.furnaceInput.isEmpty) return
        val next = p.addItem(p.furnaceInput.itemId, p.furnaceInput.count)
            .copy(furnaceInput = InventorySlot())
        _profile.value = next
        syncHeldItemToSimulation(next, _selectedHotbarIndex.value)
        profileDirty = true
    }

    fun clearFurnaceFuel() {
        val p = _profile.value
        if (p.furnaceFuel.isEmpty) return
        val next = p.addItem(p.furnaceFuel.itemId, p.furnaceFuel.count)
            .copy(furnaceFuel = InventorySlot())
        _profile.value = next
        syncHeldItemToSimulation(next, _selectedHotbarIndex.value)
        profileDirty = true
    }

    fun collectFurnaceOutput() {
        val p = _profile.value
        if (p.furnaceOutput.isEmpty) return
        val next = p.addItem(p.furnaceOutput.itemId, p.furnaceOutput.count)
            .copy(furnaceOutput = InventorySlot())
        _profile.value = next
        syncHeldItemToSimulation(next, _selectedHotbarIndex.value)
        audio.playCraft()
        profileDirty = true
    }

    fun smeltFurnace(smeltAll: Boolean = false) {
        var p = _profile.value
        val input = p.furnaceInput
        val fuel = p.furnaceFuel
        if (input.isEmpty) {
            showToast("Add Raw Iron, Raw Gold, Sand, Cobble, or Raw Meat first!")
            return
        }
        val recipe = GameCatalog.findSmeltingOutput(input.itemId)
        if (recipe == null) {
            showToast("Cannot smelt ${GameCatalog.getItem(input.itemId)?.name ?: input.itemId}!")
            return
        }
        if (fuel.isEmpty) {
            showToast("Add Coal or Wood Fuel!")
            return
        }
        val curOut = p.furnaceOutput
        if (!curOut.isEmpty && curOut.itemId != recipe.outputId) {
            showToast("Collect existing Furnace output first!")
            return
        }

        val fuelPower = (GameCatalog.getItem(fuel.itemId)?.fuelTicks ?: 1).coerceAtLeast(1)
        val maxByOutSpace = (64 - curOut.count) / recipe.outputCount
        val maxByFuel = fuel.count * fuelPower
        val targetCount = if (smeltAll) minOf(input.count, maxByOutSpace, maxByFuel) else minOf(1, input.count, maxByOutSpace, maxByFuel)
        if (targetCount <= 0) {
            showToast("Output slot full or out of fuel!")
            return
        }

        val fuelNeeded = (targetCount + fuelPower - 1) / fuelPower
        val remIn = input.count - targetCount
        val remFuel = fuel.count - fuelNeeded
        val baseOutput = targetCount * recipe.outputCount
        val overclockBonus = if (p.furnaceUpgradeLevel > 0) {
            ((targetCount * p.furnaceUpgradeLevel) + 2) / 4
        } else 0
        val producedCount = (baseOutput + overclockBonus).coerceAtMost((64 - curOut.count).coerceAtLeast(baseOutput))
        val nextOutCount = (curOut.count + producedCount).coerceAtMost(64)

        p = p.copy(
            furnaceInput = if (remIn <= 0) InventorySlot() else input.copy(count = remIn),
            furnaceFuel = if (remFuel <= 0) InventorySlot() else fuel.copy(count = remFuel),
            furnaceOutput = InventorySlot(recipe.outputId, nextOutCount)
        )
        val xpBonusMult = 1f + p.furnaceUpgradeLevel * 0.25f
        val gainedXp = kotlin.math.round(recipe.xpReward * targetCount * xpBonusMult).toLong()
        p = awardXpAndCheckMissions(p, gainedXp)
        _profile.value = p
        audio.playCraft()
        val bonusMsg = if (overclockBonus > 0 && producedCount > baseOutput) " (+${producedCount - baseOutput} Overclock)" else ""
        showToast("Smelted ${GameCatalog.getItem(recipe.outputId)?.name ?: recipe.outputId} x$producedCount$bonusMsg!")
        profileDirty = true
        saveProfileNow()
    }

    fun upgradeTrack(track: UpgradeTrack) {
        var p = _profile.value
        val cur = p.upgradeLevelOf(track)
        if (cur >= CommanderProfile.MAX_UPGRADE_LEVEL) {
            showToast("${track.title} is already MAX Level!")
            return
        }
        val isCreative = p.gameMode == GameMode.CREATIVE.name
        val xpCost = track.xpCostForNextLevel(cur)
        val matCosts = track.materialCostsForNextLevel(cur)

        if (!isCreative) {
            if (p.xp < xpCost) {
                showToast("Need $xpCost XP (you have ${p.xp} XP)!")
                return
            }
            for ((itemId, req) in matCosts) {
                if (p.countItem(itemId) < req) {
                    val name = GameCatalog.getItem(itemId)?.name ?: itemId
                    showToast("Need $name x$req to upgrade ${track.title}!")
                    return
                }
            }
            for ((itemId, req) in matCosts) {
                p = p.consumeItem(itemId, req)
            }
            p = p.copy(xp = (p.xp - xpCost).coerceAtLeast(0L))
        }

        p = p.withUpgradeLevel(track, cur + 1)
        val newMaxHp = p.effectiveMaxHealth()
        val boostedHp = if (track == UpgradeTrack.ARMOR) {
            (p.health + 2L).coerceIn(1L, newMaxHp)
        } else {
            p.health.coerceIn(1L, newMaxHp)
        }
        p = p.copy(
            maxHealth = newMaxHp,
            health = boostedHp
        )
        p = awardXpAndCheckMissions(p, 0L)
        _profile.value = p
        applyProfileToSimulation(p)
        audio.playLevelUp()
        showToast("Upgraded ${track.title} to Lv.${cur + 1}!")
        profileDirty = true
        saveProfileNow()
    }

    fun eatHeldItem() {
        val p = _profile.value
        val slotIdx = _selectedHotbarIndex.value
        val slot = p.hotbarSlot(slotIdx)
        if (slot.isEmpty) return
        val item = GameCatalog.getItem(slot.itemId) ?: return
        if (item.category != ItemCategory.FOOD) return
        val maxHp = p.effectiveMaxHealth()
        if (p.gameMode == GameMode.SURVIVAL.name && p.hunger >= 20L && p.health >= maxHp) {
            showToast("Hunger & Health are already full!")
            return
        }
        val isTerra = p.activeCharacter().abilityType == CharacterAbilityType.NATURE_HARVEST
        val extraFood = if (isTerra) 2 else 0
        val extraHeal = if (isTerra) 2 else 0
        val newHunger = (p.hunger + item.foodRestore + extraFood).coerceIn(0L, 20L)
        val newHealth = (p.health + item.healRestore + extraHeal).coerceIn(1L, maxHp)
        var next = if (p.gameMode == GameMode.CREATIVE.name) p else p.consumeFromSlot(slotIdx, 1)
        next = next.copy(hunger = newHunger, maxHealth = maxHp, health = newHealth)
        _profile.value = next
        simulation.hunger = newHunger.toInt()
        simulation.maxHealth = maxHp.toInt().coerceIn(20, 48)
        simulation.health = newHealth.toInt()
        syncHeldItemToSimulation(next, slotIdx)
        audio.playCraft()
        showToast("Ate ${item.name} (+${item.foodRestore + extraFood} Hunger)")
        profileDirty = true
    }

    fun reloadWeapon() {
        simulation.reloadWeapon()
    }

    fun triggerThrow() {
        simulation.triggerThrowHeldItem()
    }

    fun useSpecialHeldItem() {
        val p = _profile.value
        val slotIdx = _selectedHotbarIndex.value
        val slot = p.hotbarSlot(slotIdx)
        if (slot.isEmpty || slot.itemId != "MED_SPRAY") return
        val maxHp = p.effectiveMaxHealth()
        val newHealth = (p.health + 10L).coerceIn(1L, maxHp)
        val newHunger = (p.hunger + 4L).coerceIn(0L, 20L)
        var next = if (p.gameMode == GameMode.CREATIVE.name) p else p.consumeFromSlot(slotIdx, 1)
        next = next.copy(health = newHealth, maxHealth = maxHp, hunger = newHunger)
        _profile.value = next
        simulation.profile = next
        simulation.hunger = newHunger.toInt()
        simulation.maxHealth = maxHp.toInt().coerceIn(20, 48)
        simulation.health = newHealth.toInt()
        syncHeldItemToSimulation(next, slotIdx)
        audio.playCraft()
        showToast("Insta-Heal Spray: +10 HP & +4 Hunger!")
        profileDirty = true
    }

    fun depositSlotToChest(invSlotIdx: Int) {
        val p = _profile.value
        val src = p.slots.getOrNull(invSlotIdx) ?: return
        if (src.isEmpty) return
        val maxStack = (GameCatalog.getItem(src.itemId)?.maxStack ?: 64).coerceIn(1, 64)
        val chest = CommanderProfile.normalizeSlots(p.chestSlots, CommanderProfile.CHEST_SLOTS).toMutableList()
        var rem = src.count

        if (maxStack > 1) {
            for (i in chest.indices) {
                if (rem <= 0) break
                val c = chest[i]
                if (!c.isEmpty && c.itemId == src.itemId && c.count < maxStack) {
                    val add = minOf(rem, maxStack - c.count)
                    chest[i] = c.copy(count = c.count + add)
                    rem -= add
                }
            }
        }
        for (i in chest.indices) {
            if (rem <= 0) break
            if (chest[i].isEmpty) {
                val add = minOf(rem, maxStack)
                chest[i] = InventorySlot(src.itemId, add)
                rem -= add
            }
        }
        val moved = src.count - rem
        if (moved <= 0) {
            showToast("Chest is full!")
            return
        }
        val next = p.consumeFromSlot(invSlotIdx, moved).copy(chestSlots = chest)
        _profile.value = next
        syncHeldItemToSimulation(next, _selectedHotbarIndex.value)
        profileDirty = true
        saveProfileNow()
    }

    fun depositAllBackpackToChest() {
        var p = _profile.value
        var movedAny = false
        for (idx in CommanderProfile.HOTBAR_SLOTS until CommanderProfile.TOTAL_SLOTS) {
            val src = p.slots.getOrNull(idx) ?: continue
            if (src.isEmpty) continue
            val maxStack = (GameCatalog.getItem(src.itemId)?.maxStack ?: 64).coerceIn(1, 64)
            val chest = CommanderProfile.normalizeSlots(p.chestSlots, CommanderProfile.CHEST_SLOTS).toMutableList()
            var rem = src.count

            if (maxStack > 1) {
                for (i in chest.indices) {
                    if (rem <= 0) break
                    val c = chest[i]
                    if (!c.isEmpty && c.itemId == src.itemId && c.count < maxStack) {
                        val add = minOf(rem, maxStack - c.count)
                        chest[i] = c.copy(count = c.count + add)
                        rem -= add
                    }
                }
            }
            for (i in chest.indices) {
                if (rem <= 0) break
                if (chest[i].isEmpty) {
                    val add = minOf(rem, maxStack)
                    chest[i] = InventorySlot(src.itemId, add)
                    rem -= add
                }
            }
            val moved = src.count - rem
            if (moved > 0) {
                movedAny = true
                p = p.consumeFromSlot(idx, moved).copy(chestSlots = chest)
            }
        }
        if (!movedAny) {
            showToast("Backpack empty or chest is full!")
            return
        }
        _profile.value = p
        syncHeldItemToSimulation(p, _selectedHotbarIndex.value)
        audio.playCraft()
        showToast("Stored backpack resources in Chest!")
        profileDirty = true
        saveProfileNow()
    }

    fun withdrawChestSlot(chestSlotIdx: Int) {
        val p = _profile.value
        val chest = CommanderProfile.normalizeSlots(p.chestSlots, CommanderProfile.CHEST_SLOTS).toMutableList()
        val src = chest.getOrNull(chestSlotIdx) ?: return
        if (src.isEmpty) return
        chest[chestSlotIdx] = InventorySlot()
        val next = p.addItem(src.itemId, src.count).copy(chestSlots = chest)
        _profile.value = next
        syncHeldItemToSimulation(next, _selectedHotbarIndex.value)
        profileDirty = true
        saveProfileNow()
    }

    fun travelToPlanet(planetId: String) {
        val p = _profile.value
        val target = GameCatalog.getPlanet(planetId)
        val isCreative = p.gameMode == GameMode.CREATIVE.name
        val curPlanetId = simulation.world.planet.id
        if (planetId == "end" && curPlanetId != "sun" && curPlanetId != "end") {
            showToast("End Portal only activates on The Sun! Warp to The Sun first.")
            return
        }
        if (!isCreative && planetId !in p.unlockedPlanets) {
            showToast("Locked! Craft ${GameCatalog.getItem(target.unlockKeyItemId ?: "")?.name ?: "Portal Key"} first.")
            return
        }
        val suitTier = GameCatalog.getItem(p.equippedSuitId)?.suitTier ?: 0
        if (!isCreative && planetId == "sun" && suitTier < 3) {
            showToast("Netherite or Starforged Suit (Tier 3+) is required to land on The Sun!")
            return
        }

        launchTargetPlanetId = planetId
        viewModelScope.launch {
            _isLoadingWorld.value = true
            try {
                flushPendingSaves()
                audio.playRocketLaunch()
                val updated = _profile.value.copy(activePlanetId = planetId)
                _profile.value = updated
                profileDirty = true
                loadPlanetWorld(planetId)
                flushPendingSaves()
                showToast("Entered ${target.name}!")
            } finally {
                _isLoadingWorld.value = false
            }
        }
    }

    fun summonBoss() {
        simulation.summonPlanetaryBoss()
    }

    fun summonVerityWarden() {
        simulation.summonVerityWarden()
    }

    fun summonCosmicBeast(kind: MobKind) {
        simulation.summonCosmicBeast(kind)
    }

    fun toggleCameraMode() {
        val next = !simulation.thirdPersonCamera
        simulation.thirdPersonCamera = next
        _profile.value = _profile.value.copy(thirdPersonCamera = next)
        showToast(if (next) "Camera: 3rd Person" else "Camera: 1st Person")
        profileDirty = true
    }

    fun toggleFlyMode() {
        simulation.flyMode = !simulation.flyMode
        showToast("Flight: ${if (simulation.flyMode) "ON" else "OFF"}")
    }

    fun toggleFastMode() {
        val next = simulation.toggleFastMode()
        showToast("Fast move: ${if (next) "ON" else "OFF"}")
    }

    fun toggleNoclipMode() {
        val next = simulation.toggleNoclipMode()
        showToast("Noclip: ${if (next) "ON" else "OFF"}")
    }

    fun cycleInteractRange() {
        val range = simulation.cycleInteractRange()
        showToast("Interact range: ${range.toInt()}m")
    }

    fun toggleDebugHud() {
        val next = !_debugEnabled.value
        _debugEnabled.value = next
        showToast("Debug HUD: ${if (next) "ON" else "OFF"}")
    }

    fun toggleMinimap() {
        val next = !_minimapEnabled.value
        _minimapEnabled.value = next
        showToast("Minimap: ${if (next) "ON" else "OFF"}")
    }

    fun toggleChatLog() {
        _chatLogEnabled.value = !_chatLogEnabled.value
    }

    fun setGameModeToggle() {
        val nextMode = if (_profile.value.gameMode == GameMode.CREATIVE.name) GameMode.SURVIVAL else GameMode.CREATIVE
        val updated = _profile.value.copy(gameMode = nextMode.name)
        _profile.value = updated
        applyProfileToSimulation(updated)
        showToast("Mode: ${nextMode.name}")
        profileDirty = true
        saveProfileNow()
    }

    fun sendChatMessageOrCommand(rawInput: String) {
        val raw = rawInput.trim()
        if (raw.isEmpty()) return
        if (raw.startsWith("/")) {
            val parts = raw.drop(1).trim().split(Regex("\\s+"))
            when (parts.firstOrNull()?.lowercase()) {
                "help" -> appendChatLog("Commands: /fly, /fast, /noclip, /range, /time <day|night>, /clear")
                "fly" -> toggleFlyMode()
                "fast" -> toggleFastMode()
                "noclip" -> toggleNoclipMode()
                "range" -> cycleInteractRange()
                "time" -> {
                    when (parts.getOrNull(1)?.lowercase()) {
                        "day" -> {
                            simulation.dayTime = 0.25f
                            showToast("Time set to Day")
                        }
                        "night" -> {
                            simulation.dayTime = 0.75f
                            showToast("Time set to Night")
                        }
                        else -> appendChatLog("Usage: /time day OR /time night")
                    }
                }
                "clear" -> _chatMessages.value = emptyList()
                else -> appendChatLog("Unknown command '${raw}'. Try /help.")
            }
        } else {
            appendChatLog("<${_profile.value.commanderName}> $raw")
        }
    }

    fun toggleSprint() {
        val next = !simulation.sprintMode
        simulation.sprintMode = next
        if (next) simulation.sneakMode = false
    }

    fun toggleSneak() {
        val next = !simulation.sneakMode
        simulation.sneakMode = next
        if (next) simulation.sprintMode = false
    }

    fun toggleMusic() {
        val p = _profile.value
        val next = !p.musicEnabled
        val nextVol = if (next && p.musicVolume <= 0.01f) 0.70f else p.musicVolume
        val updated = p.copy(musicEnabled = next, musicVolume = nextVol)
        _profile.value = updated
        audio.setVolumes(updated.musicVolume, updated.sfxVolume, updated.musicEnabled, updated.sfxEnabled)
        profileDirty = true
    }

    fun toggleSfx() {
        val p = _profile.value
        val next = !p.sfxEnabled
        val nextVol = if (next && p.sfxVolume <= 0.01f) 0.85f else p.sfxVolume
        val updated = p.copy(sfxEnabled = next, sfxVolume = nextVol)
        _profile.value = updated
        audio.setVolumes(updated.musicVolume, updated.sfxVolume, updated.musicEnabled, updated.sfxEnabled)
        profileDirty = true
    }

    private fun handleBlockMined(block: BlockType, dropItemId: String?) {
        worldDirty = true
        var p = _profile.value
        if (!dropItemId.isNullOrBlank()) {
            p = p.addItem(dropItemId, 1)
        }
        p = awardXpAndCheckMissions(p, 4L)
        _profile.value = p
        syncHeldItemToSimulation(p, _selectedHotbarIndex.value)
        profileDirty = true
    }

    private fun handleBlockPlaced(block: BlockType) {
        worldDirty = true
        val p = _profile.value
        if (p.gameMode == GameMode.CREATIVE.name) return
        val slotIdx = _selectedHotbarIndex.value
        val next = p.consumeFromSlot(slotIdx, 1)
        _profile.value = next
        syncHeldItemToSimulation(next, slotIdx)
        profileDirty = true
    }

    private fun handleEnemyDefeated(isBoss: Boolean, xpReward: Long, loot: Map<String, Int>) {
        var p = _profile.value
        for ((k, v) in loot) {
            if (v > 0) p = p.addItem(k, v)
        }
        val bosses = p.defeatedBosses.toMutableSet()
        if (isBoss) {
            if ("NETHER_STAR" in loot) {
                bosses.add("boss_wither")
            } else {
                bosses.add(simulation.world.planet.boss.id)
            }
        }
        p = awardXpAndCheckMissions(p.copy(defeatedBosses = bosses.toList()), xpReward)
        _profile.value = p
        syncHeldItemToSimulation(p, _selectedHotbarIndex.value)
        profileDirty = true
        if (isBoss) {
            showToast("Boss Defeated! +$xpReward XP & Rare Loot!")
            saveProfileNow()
        }
    }

    private fun awardXpAndCheckMissions(base: CommanderProfile, gainedXp: Long): CommanderProfile {
        val totalXp = base.xp + gainedXp
        val newLevel = (1L + totalXp / 100L).coerceIn(1L, 999L)
        if (newLevel > base.level) {
            audio.playLevelUp()
            showToast("Level Up! Level $newLevel")
        }

        val completed = base.completedMissions.toMutableSet()
        var bonusXp = 0L
        for (m in GameCatalog.missions) {
            if (m.id !in completed && m.checkCompleted(base)) {
                completed.add(m.id)
                bonusXp += m.rewardXp
                showToast("Advancement: ${m.title} (+${m.rewardXp} XP)")
            }
        }
        val finalXp = totalXp + bonusXp
        val finalLevel = (1L + finalXp / 100L).coerceIn(1L, 999L)

        val achievements = base.unlockedAchievements.toMutableSet()
        if (base.defeatedBosses.isNotEmpty()) achievements.add("Monster Hunter")
        if ("nether" in base.unlockedPlanets) achievements.add("Into Fire")
        if ("boss_end" in base.defeatedBosses) achievements.add("Free the End")
        if ("boss_sun" in base.defeatedBosses) achievements.add("Solar Sovereign")

        val updatedProfile = base.copy(
            xp = finalXp,
            level = finalLevel,
            completedMissions = completed.toList(),
            unlockedAchievements = achievements.toList()
        )
        val beforeUnlocks = updatedProfile.unlockedCharacters.toSet()
        val evaluated = updatedProfile.withEvaluatedCharacterUnlocks()
        val newlyUnlocked = evaluated.unlockedCharacters.filter { it !in beforeUnlocks }
        for (newCharId in newlyUnlocked) {
            val ch = CharacterCatalog.getById(newCharId)
            showToast("Character Unlocked: ${ch.name} - ${ch.title}!")
        }
        return evaluated
    }

    private fun applyProfileToSimulation(p: CommanderProfile) {
        simulation.profile = p
        simulation.selectedCharacterId = p.selectedCharacterId
        val suit = GameCatalog.getItem(p.equippedSuitId)
        val maxHp = p.effectiveMaxHealth().toInt().coerceIn(20, 48)
        simulation.gameMode = if (p.gameMode == GameMode.CREATIVE.name) GameMode.CREATIVE else GameMode.SURVIVAL
        simulation.maxHealth = maxHp
        simulation.health = p.health.toInt().coerceIn(1, maxHp)
        simulation.hunger = p.hunger.toInt().coerceIn(0, 20)
        simulation.maxOxygen = p.effectiveMaxOxygen()
        simulation.armorPoints = p.totalArmorPoints()
        simulation.suitTier = suit?.suitTier ?: 0
        simulation.suitColor = suit?.colorArgb ?: 0xFF38BDF8.toInt()
        simulation.moveSpeedBonusMultiplier = 1f + p.suitUpgradeLevel.coerceIn(0, CommanderProfile.MAX_UPGRADE_LEVEL) * 0.08f
        simulation.thirdPersonCamera = p.thirdPersonCamera
        syncHeldItemToSimulation(p, _selectedHotbarIndex.value)
    }

    private suspend fun loadPlanetWorld(
        planetId: String,
        worldId: String = _selectedWorldId.value.ifBlank { "default" }
    ) = worldLoadMutex.withLock {
        val planet = GameCatalog.getPlanet(planetId)
        val deltaResult = repository.loadPlanetDelta(accountId, planetId, worldId)
        val delta = deltaResult.getOrNull()
        val seed = delta?.seed ?: ((planetId.hashCode().toLong() and 0x7FFFFFFFL) + 1337L)
        val deltas = delta?.deltas ?: emptyMap()
        val world = withContext(Dispatchers.Default) {
            PlanetWorld(planet, seed, deltas)
        }
        activeLoadedWorldId = worldId
        simulation.switchWorld(world)
    }

    fun saveProfileNow() {
        viewModelScope.launch {
            flushPendingSaves()
        }
    }

    private fun flushPendingSavesAsync() {
        viewModelScope.launch {
            flushPendingSaves()
        }
    }

    private suspend fun flushPendingSaves() {
        if (profileDirty) {
            profileDirty = false
            repository.updateProfile(accountId, _profile.value)
        }
        if (worldDirty) {
            worldDirty = false
            val w = simulation.world
            val targetWorldId = activeLoadedWorldId.ifBlank { "default" }
            repository.savePlanetDelta(accountId, w.planet.id, w.seed, w.deltas, targetWorldId)
            repository.updateSavedWorldState(accountId, targetWorldId, w.planet.id, _profile.value.gameMode)
        }
    }

    override fun onCleared() {
        super.onCleared()
        syncJob?.cancel()
        audio.stopAmbientMusic()
    }
}
