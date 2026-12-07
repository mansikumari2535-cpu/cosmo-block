package com.example.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CharacterCatalog
import com.example.data.CommanderProfile
import com.example.data.CustomCharacterConfig
import com.example.data.GameCatalog
import com.example.data.GameMode
import com.example.data.SavedWorldSummary
import kotlin.math.roundToInt

private enum class MainMenuTab(val label: String, val tag: String) {
    START_GAME("Start Game", "tab_start_game"),
    SETTINGS("Settings", "tab_settings"),
    ABOUT("About", "tab_about")
}

// Minetest-inspired cool slate/charcoal palette
private val MtPanelBg = Color(0xD6374352)
private val MtTabInactiveBg = Color(0xD427313D)
private val MtPanelBorderDark = Color(0xFF1A212A)
private val MtPanelBorderHighlight = Color(0x5575879E)
private val MtListBg = Color(0xFF141517)
private val MtListBorder = Color(0xFF0A0B0D)
private val MtListSelectedBg = Color(0xFF3A5774)
private val MtButtonBg = Color(0xFF3E4249)
private val MtButtonPrimaryBg = Color(0xFF345675)
private val MtButtonDangerBg = Color(0xFF6B2D33)
private val MtButtonBorder = Color(0xFF1B1E23)
private val MtButtonHighlight = Color(0x668A95A5)
private val MtText = Color(0xFFF3F5F8)
private val MtTextMuted = Color(0xFFC2CBD6)

@Composable
fun MainMenuScreen(
    profile: CommanderProfile,
    savedWorlds: List<SavedWorldSummary>,
    selectedWorldId: String,
    onSelectWorld: (String) -> Unit,
    onPlayWorld: (worldId: String, mode: GameMode, overridePlanetId: String?) -> Unit,
    onCreateWorld: (name: String, mode: GameMode, optionalSeed: String?, planetId: String, launchImmediately: Boolean) -> Unit,
    onDeleteWorld: (String) -> Unit,
    onSelectCharacter: (String) -> Unit,
    onSaveCustomCharacter: (CustomCharacterConfig, Boolean) -> Unit,
    onSaveSettings: (String, Float, Float, Float, Boolean, Boolean) -> Unit,
    onLogout: () -> Unit
) {
    var activeTab by remember { mutableStateOf(MainMenuTab.START_GAME) }
    var selectedMode by remember(profile.gameMode) {
        mutableStateOf(if (profile.gameMode == GameMode.CREATIVE.name) GameMode.CREATIVE else GameMode.SURVIVAL)
    }

    var showNewWorldDialog by remember { mutableStateOf(false) }
    var newWorldName by remember { mutableStateOf("") }
    var newWorldSeed by remember { mutableStateOf("") }
    var newWorldMode by remember { mutableStateOf(selectedMode) }
    var newWorldPlanetId by remember { mutableStateOf("earth") }
    var confirmDeleteWorld by remember { mutableStateOf<SavedWorldSummary?>(null) }

    var showSolarMapModal by remember { mutableStateOf(false) }
    var showCharacterModal by remember { mutableStateOf(false) }

    val effectiveWorlds = remember(savedWorlds, profile.activePlanetId, profile.gameMode) {
        if (savedWorlds.isNotEmpty()) savedWorlds
        else listOf(
            SavedWorldSummary(
                worldId = "default",
                name = "Cosmo Earth",
                seed = 133742L,
                gameMode = profile.gameMode,
                activePlanetId = profile.activePlanetId.ifBlank { "earth" }
            )
        )
    }
    val selectedWorld = remember(effectiveWorlds, selectedWorldId) {
        effectiveWorlds.firstOrNull { it.worldId == selectedWorldId } ?: effectiveWorlds.first()
    }
    val activePlanet = GameCatalog.getPlanet(selectedWorld.activePlanetId.ifBlank { profile.activePlanetId })
    val activeCharacter = profile.activeCharacter()

    Box(modifier = Modifier.fillMaxSize()) {
        // Blurred sky & desert/earth voxel landscape horizon backdrop matching the reference mood
        MinetestHorizonBackdrop(modifier = Modifier.fillMaxSize())

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            val isWide = maxWidth >= 560.dp

            // Subtle top-left game title label (matching the small top-left label in reference)
            Text(
                text = "Cosmo Block",
                style = TextStyle(
                    color = Color.White.copy(alpha = 0.94f),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    shadow = Shadow(color = Color.Black.copy(alpha = 0.7f), offset = Offset(1f, 1f), blurRadius = 3f)
                ),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 4.dp, top = 2.dp)
            )

            // Centered logo + tabbed rectangular Minetest menu panel
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = if (isWide) 6.dp else 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                CosmoBlockPixelLogo(
                    modifier = Modifier
                        .width(if (isWide) 320.dp else 250.dp)
                        .height(if (isWide) 46.dp else 38.dp)
                )

                Spacer(Modifier.height(6.dp))

                Column(
                    modifier = Modifier
                        .widthIn(max = 820.dp)
                        .fillMaxWidth(if (isWide) 0.92f else 0.98f)
                        .weight(1f, fill = false)
                ) {
                    // ONLY the 3 requested tabs in exact order: 1. Start Game, 2. Settings, 3. About
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        MainMenuTab.entries.forEach { tab ->
                            val isSelected = activeTab == tab
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .background(if (isSelected) MtPanelBg else MtTabInactiveBg)
                                    .border(1.dp, MtPanelBorderDark)
                                    .clickable { activeTab = tab }
                                    .testTag(tab.tag)
                                    .padding(
                                        horizontal = if (isWide) 18.dp else 13.dp,
                                        vertical = 10.dp
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = tab.label,
                                    color = if (isSelected) Color.White else MtTextMuted,
                                    fontSize = if (isWide) 14.sp else 13.sp,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    // Main dark slate rectangular container matching reference screenshot
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = if (isWide) 320.dp else 360.dp, max = if (isWide) 440.dp else 540.dp)
                            .background(MtPanelBg)
                            .border(1.dp, MtPanelBorderDark)
                            .padding(1.dp)
                            .border(1.dp, MtPanelBorderHighlight)
                            .padding(if (isWide) 16.dp else 12.dp)
                    ) {
                        when (activeTab) {
                            MainMenuTab.START_GAME -> {
                                StartGameTabBody(
                                    isWide = isWide,
                                    worlds = effectiveWorlds,
                                    selectedWorld = selectedWorld,
                                    selectedMode = selectedMode,
                                    activePlanetName = activePlanet.name,
                                    activeCharacterName = activeCharacter.name,
                                    onSelectWorld = { w ->
                                        onSelectWorld(w.worldId)
                                        selectedMode = if (w.gameMode == GameMode.CREATIVE.name) {
                                            GameMode.CREATIVE
                                        } else {
                                            GameMode.SURVIVAL
                                        }
                                    },
                                    onChangeMode = { mode -> selectedMode = mode },
                                    onOpenNewWorld = {
                                        newWorldName = "Cosmo World ${effectiveWorlds.size + 1}"
                                        newWorldSeed = ""
                                        newWorldMode = selectedMode
                                        newWorldPlanetId = "earth"
                                        showNewWorldDialog = true
                                    },
                                    onPlaySelected = {
                                        onPlayWorld(selectedWorld.worldId, selectedMode, selectedWorld.activePlanetId)
                                    },
                                    onRequestDelete = { confirmDeleteWorld = selectedWorld },
                                    onOpenPlanets = { showSolarMapModal = true },
                                    onOpenCharacters = { showCharacterModal = true }
                                )
                            }
                            MainMenuTab.SETTINGS -> {
                                SettingsTabBody(
                                    profile = profile,
                                    onSaveSettings = onSaveSettings,
                                    onLogout = onLogout
                                )
                            }
                            MainMenuTab.ABOUT -> {
                                AboutTabBody(profile = profile)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showNewWorldDialog) {
        AlertDialog(
            onDismissRequest = { showNewWorldDialog = false },
            containerColor = Color(0xFF2B3440),
            titleContentColor = MtText,
            textContentColor = MtText,
            title = {
                Text("Create New World", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = newWorldName,
                        onValueChange = { newWorldName = it.take(40) },
                        label = { Text("World Name", color = MtTextMuted) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("new_world_name_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = MtText,
                            unfocusedTextColor = MtText,
                            focusedContainerColor = MtListBg,
                            unfocusedContainerColor = MtListBg,
                            focusedBorderColor = Color(0xFF6DA4D9),
                            unfocusedBorderColor = MtPanelBorderDark
                        )
                    )

                    OutlinedTextField(
                        value = newWorldSeed,
                        onValueChange = { newWorldSeed = it.take(32) },
                        label = { Text("Seed (Optional)", color = MtTextMuted) },
                        placeholder = { Text("Leave blank for random world", color = Color(0xFF7B8796)) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("new_world_seed_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = MtText,
                            unfocusedTextColor = MtText,
                            focusedContainerColor = MtListBg,
                            unfocusedContainerColor = MtListBg,
                            focusedBorderColor = Color(0xFF6DA4D9),
                            unfocusedBorderColor = MtPanelBorderDark
                        )
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Game Mode", color = MtTextMuted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(GameMode.SURVIVAL, GameMode.CREATIVE).forEach { mode ->
                                val active = newWorldMode == mode
                                MtBevelButton(
                                    label = if (mode == GameMode.SURVIVAL) "Survival" else "Creative",
                                    primary = active,
                                    onClick = { newWorldMode = mode },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("new_world_mode_${mode.name.lowercase()}")
                                )
                            }
                        }
                    }

                    val selectablePlanets = remember(newWorldMode, profile.unlockedPlanets) {
                        if (newWorldMode == GameMode.CREATIVE) GameCatalog.planets
                        else GameCatalog.planets.filter { it.id in profile.unlockedPlanets || it.id == "earth" }
                    }
                    if (selectablePlanets.size > 1) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Starting World", color = MtTextMuted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                selectablePlanets.take(3).forEach { p ->
                                    MtBevelButton(
                                        label = p.name,
                                        primary = newWorldPlanetId == p.id,
                                        onClick = { newWorldPlanetId = p.id },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MtBevelButton(
                        label = "Save",
                        onClick = {
                            onCreateWorld(
                                newWorldName,
                                newWorldMode,
                                newWorldSeed.ifBlank { null },
                                newWorldPlanetId,
                                false
                            )
                            showNewWorldDialog = false
                        },
                        modifier = Modifier.testTag("new_world_save_button")
                    )
                    MtBevelButton(
                        label = "Create & Play",
                        primary = true,
                        onClick = {
                            onCreateWorld(
                                newWorldName,
                                newWorldMode,
                                newWorldSeed.ifBlank { null },
                                newWorldPlanetId,
                                true
                            )
                            showNewWorldDialog = false
                        },
                        modifier = Modifier.testTag("new_world_create_play_button")
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showNewWorldDialog = false }) {
                    Text("Cancel", color = MtTextMuted)
                }
            }
        )
    }

    confirmDeleteWorld?.let { target ->
        AlertDialog(
            onDismissRequest = { confirmDeleteWorld = null },
            containerColor = Color(0xFF2B3440),
            titleContentColor = MtText,
            textContentColor = MtText,
            title = { Text("Delete World?") },
            text = {
                Text("Delete '${target.name}' and its saved terrain blocks? This cannot be undone.")
            },
            confirmButton = {
                MtBevelButton(
                    label = "Delete",
                    danger = true,
                    onClick = {
                        onDeleteWorld(target.worldId)
                        confirmDeleteWorld = null
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { confirmDeleteWorld = null }) {
                    Text("Cancel", color = MtTextMuted)
                }
            }
        )
    }

    if (showSolarMapModal) {
        PlanetMapModal(
            profile = profile,
            isCreativeOverride = (selectedMode == GameMode.CREATIVE),
            onSelectPlanet = { planetId ->
                showSolarMapModal = false
                val endAllowed = planetId != "end" || profile.activePlanetId in setOf("sun", "end")
                if (endAllowed && (selectedMode == GameMode.CREATIVE || planetId in profile.unlockedPlanets)) {
                    onPlayWorld(selectedWorld.worldId, selectedMode, planetId)
                }
            },
            onDismiss = { showSolarMapModal = false }
        )
    }

    if (showCharacterModal) {
        CharacterSelectModal(
            profile = profile,
            isCreativeOverride = (selectedMode == GameMode.CREATIVE),
            onSelectCharacter = onSelectCharacter,
            onSaveCustomCharacter = onSaveCustomCharacter,
            onDismiss = { showCharacterModal = false }
        )
    }
}

@Composable
private fun StartGameTabBody(
    isWide: Boolean,
    worlds: List<SavedWorldSummary>,
    selectedWorld: SavedWorldSummary,
    selectedMode: GameMode,
    activePlanetName: String,
    activeCharacterName: String,
    onSelectWorld: (SavedWorldSummary) -> Unit,
    onChangeMode: (GameMode) -> Unit,
    onOpenNewWorld: () -> Unit,
    onPlaySelected: () -> Unit,
    onRequestDelete: () -> Unit,
    onOpenPlanets: () -> Unit,
    onOpenCharacters: () -> Unit
) {
    if (isWide) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Left column: compact Minetest world mode & character options (keeps left panel clean like reference)
            Column(
                modifier = Modifier
                    .weight(0.38f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "World Options:",
                        color = MtText,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Normal
                    )

                    MtCheckboxRow(
                        label = "Creative Mode",
                        checked = selectedMode == GameMode.CREATIVE,
                        onToggle = {
                            onChangeMode(if (selectedMode == GameMode.CREATIVE) GameMode.SURVIVAL else GameMode.CREATIVE)
                        },
                        tag = "mode_creative_card"
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0x6614181F))
                            .border(1.dp, MtPanelBorderDark)
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(selectedWorld.name, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("Planet: $activePlanetName", color = MtTextMuted, fontSize = 12.sp)
                        Text("Hero: $activeCharacterName", color = MtTextMuted, fontSize = 12.sp)
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MtBevelButton(
                            label = "Character",
                            onClick = onOpenCharacters,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("menu_characters_button")
                        )
                        MtBevelButton(
                            label = "Planets",
                            onClick = onOpenPlanets,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("solar_map_preview_button")
                        )
                    }
                    MtBevelButton(
                        label = "Play Game",
                        primary = true,
                        onClick = onPlaySelected,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("play_button")
                    )
                }
            }

            // Right column: Select World + dark list box + New World button directly below (exact reference alignment)
            Column(
                modifier = Modifier
                    .weight(0.62f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Select World:",
                    color = MtText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Normal
                )

                SavedWorldsListBox(
                    worlds = worlds,
                    selectedWorldId = selectedWorld.worldId,
                    onSelectWorld = onSelectWorld,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (worlds.size > 1) {
                        MtBevelButton(
                            label = "Delete",
                            onClick = onRequestDelete,
                            modifier = Modifier.testTag("delete_world_button")
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                    MtBevelButton(
                        label = "New World",
                        onClick = onOpenNewWorld,
                        modifier = Modifier
                            .widthIn(min = 138.dp)
                            .testTag("new_world_button")
                    )
                }
            }
        }
    } else {
        // Portrait mobile layout preserving exact Minetest order: Select World box + New World + Play Game
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Select World:", color = MtText, fontSize = 14.sp)

            SavedWorldsListBox(
                worlds = worlds,
                selectedWorldId = selectedWorld.worldId,
                onSelectWorld = onSelectWorld,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (worlds.size > 1) {
                    MtBevelButton(
                        label = "Delete",
                        onClick = onRequestDelete,
                        modifier = Modifier.testTag("delete_world_button")
                    )
                }
                MtBevelButton(
                    label = "New World",
                    onClick = onOpenNewWorld,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("new_world_button")
                )
                MtBevelButton(
                    label = "Play Game",
                    primary = true,
                    onClick = onPlaySelected,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("play_button")
                )
            }

            MtCheckboxRow(
                label = "Creative Mode (${activePlanetName})",
                checked = selectedMode == GameMode.CREATIVE,
                onToggle = {
                    onChangeMode(if (selectedMode == GameMode.CREATIVE) GameMode.SURVIVAL else GameMode.CREATIVE)
                },
                tag = "mode_creative_card"
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MtBevelButton(
                    label = "Hero: $activeCharacterName",
                    onClick = onOpenCharacters,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("menu_characters_button")
                )
                MtBevelButton(
                    label = "Planets (${GameCatalog.planets.size})",
                    onClick = onOpenPlanets,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("solar_map_preview_button")
                )
            }
        }
    }
}

@Composable
private fun SavedWorldsListBox(
    worlds: List<SavedWorldSummary>,
    selectedWorldId: String,
    onSelectWorld: (SavedWorldSummary) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .background(MtListBg)
            .border(1.dp, MtListBorder)
            .padding(2.dp)
            .testTag("world_list_box")
    ) {
        items(worlds, key = { it.worldId }) { world ->
            val selected = world.worldId == selectedWorldId
            val planetName = GameCatalog.getPlanet(world.activePlanetId).name
            val modeLabel = if (world.gameMode == GameMode.CREATIVE.name) "Creative" else "Survival"
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .background(if (selected) MtListSelectedBg else Color.Transparent)
                    .clickable { onSelectWorld(world) }
                    .padding(horizontal = 10.dp, vertical = 9.dp)
                    .testTag("world_item_${world.worldId}"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = world.name,
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "$planetName • $modeLabel",
                        color = if (selected) Color(0xFFD6E8FA) else MtTextMuted,
                        fontSize = 11.sp
                    )
                }
                Text(
                    text = "[#${world.seed % 100000}]",
                    color = if (selected) Color(0xFFD6E8FA) else Color(0xFF7D8794),
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
private fun SettingsTabBody(
    profile: CommanderProfile,
    onSaveSettings: (String, Float, Float, Float, Boolean, Boolean) -> Unit,
    onLogout: () -> Unit
) {
    var quality by remember(profile.graphicsQuality) { mutableStateOf(profile.graphicsQuality) }
    var musicVol by remember(profile.musicVolume, profile.musicEnabled) {
        mutableFloatStateOf(if (profile.musicEnabled) profile.musicVolume else 0f)
    }
    var sfxVol by remember(profile.sfxVolume, profile.sfxEnabled) {
        mutableFloatStateOf(if (profile.sfxEnabled) profile.sfxVolume else 0f)
    }
    var sensitivity by remember(profile.lookSensitivity) { mutableFloatStateOf(profile.lookSensitivity) }
    var touchControls by remember(profile.touchControlsEnabled) { mutableStateOf(profile.touchControlsEnabled) }
    var thirdPerson by remember(profile.thirdPersonCamera) { mutableStateOf(profile.thirdPersonCamera) }
    var savedBanner by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Settings", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            if (savedBanner) {
                Text("Saved", color = Color(0xFF7CE8A2), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Graphics Quality", color = MtTextMuted, fontSize = 12.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("LOW", "MEDIUM", "HIGH").forEach { tier ->
                    MtBevelButton(
                        label = tier,
                        primary = quality == tier,
                        onClick = { quality = tier; savedBanner = false },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("settings_quality_${tier.lowercase()}")
                    )
                }
            }
        }

        Column {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Music Volume", color = MtText, fontSize = 13.sp)
                Text("${(musicVol * 100).roundToInt()}%", color = MtTextMuted, fontSize = 12.sp)
            }
            Slider(
                value = musicVol,
                onValueChange = { musicVol = it; savedBanner = false },
                valueRange = 0f..1f,
                colors = SliderDefaults.colors(thumbColor = Color(0xFF8DB6DF), activeTrackColor = Color(0xFF5D89B8))
            )
        }

        Column {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Sound Volume", color = MtText, fontSize = 13.sp)
                Text("${(sfxVol * 100).roundToInt()}%", color = MtTextMuted, fontSize = 12.sp)
            }
            Slider(
                value = sfxVol,
                onValueChange = { sfxVol = it; savedBanner = false },
                valueRange = 0f..1f,
                colors = SliderDefaults.colors(thumbColor = Color(0xFF8DB6DF), activeTrackColor = Color(0xFF5D89B8))
            )
        }

        Column {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Look Sensitivity", color = MtText, fontSize = 13.sp)
                Text("${(sensitivity * 100).roundToInt()}%", color = MtTextMuted, fontSize = 12.sp)
            }
            Slider(
                value = sensitivity,
                onValueChange = { sensitivity = it; savedBanner = false },
                valueRange = 0.25f..3.0f,
                colors = SliderDefaults.colors(thumbColor = Color(0xFF8DB6DF), activeTrackColor = Color(0xFF5D89B8))
            )
        }

        MtCheckboxRow(
            label = "Third-Person Camera",
            checked = thirdPerson,
            onToggle = { thirdPerson = !thirdPerson; savedBanner = false },
            tag = "settings_third_person_switch"
        )
        MtCheckboxRow(
            label = "Touch Controls Overlay",
            checked = touchControls,
            onToggle = { touchControls = !touchControls; savedBanner = false },
            tag = "settings_touch_controls_switch"
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MtBevelButton(
                label = "Reset",
                onClick = {
                    quality = "MEDIUM"
                    musicVol = 0.70f
                    sfxVol = 0.85f
                    sensitivity = 1.0f
                    touchControls = true
                    thirdPerson = false
                    savedBanner = false
                },
                modifier = Modifier.testTag("settings_reset_button")
            )
            MtBevelButton(
                label = "Save Settings",
                primary = true,
                onClick = {
                    onSaveSettings(quality, musicVol, sfxVol, sensitivity, touchControls, thirdPerson)
                    savedBanner = true
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("settings_save_button")
            )
            MtBevelButton(
                label = "Sign Out",
                danger = true,
                onClick = onLogout,
                modifier = Modifier.testTag("menu_logout_button")
            )
        }
    }
}

@Composable
private fun AboutTabBody(profile: CommanderProfile) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("COSMO BLOCK", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Text(
            text = "COSMO BLOCK is an original 3D voxel survival and planetary sandbox adventure spanning ${GameCatalog.planets.size} independent worlds — from Earth, Moon, and Mars to the Nether, End, and Sun.",
            color = MtText,
            fontSize = 13.sp,
            lineHeight = 18.sp
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MtListBg)
                .border(1.dp, MtListBorder)
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text("Features", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text("• ${CharacterCatalog.characters.size} playable 3D heroes plus Create Your Own Character editor with live 3D preview", color = MtTextMuted, fontSize = 12.sp)
            Text("• Independent planetary terrain generation, ores, biomes & boss encounters", color = MtTextMuted, fontSize = 12.sp)
            Text("• Crafting tables, blast furnaces, chests, Upgrade Forge & Redstone automation", color = MtTextMuted, fontSize = 12.sp)
            Text("• Energy blasters, throwable bottles & stones, Verity Warden, The Wither & 6 Cosmic Beasts (Void Titan)", color = MtTextMuted, fontSize = 12.sp)
        }
        Text(
            text = "Signed in: ${profile.commanderName} • Level ${profile.level}",
            color = MtTextMuted,
            fontSize = 12.sp
        )
    }
}

@Composable
private fun MtCheckboxRow(
    label: String,
    checked: Boolean,
    onToggle: () -> Unit,
    tag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clickable(onClick = onToggle)
            .testTag(tag)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .background(MtListBg)
                .border(1.dp, MtPanelBorderDark),
            contentAlignment = Alignment.Center
        ) {
            if (checked) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = label,
                    tint = Color(0xFF9CD0FF),
                    modifier = Modifier.size(15.dp)
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        Text(text = label, color = MtText, fontSize = 13.sp)
    }
}

@Composable
private fun MtBevelButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    primary: Boolean = false,
    danger: Boolean = false
) {
    val bg = when {
        danger -> MtButtonDangerBg
        primary -> MtButtonPrimaryBg
        else -> MtButtonBg
    }
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .height(42.dp)
            .background(bg)
            .border(1.dp, MtButtonBorder)
            .padding(1.dp)
            .border(1.dp, MtButtonHighlight)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = if (primary) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun MinetestHorizonBackdrop(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val horizonY = h * 0.48f

        // Serene daylight blue sky gradient matching reference background
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF5695DC), Color(0xFF8FC1EF), Color(0xFFD6E7F8)),
                startY = 0f,
                endY = horizonY
            ),
            size = Size(w, horizonY + 12f)
        )

        // Soft diffused cloud bands
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x88FFFFFF), Color(0x00FFFFFF)),
                center = Offset(w * 0.22f, h * 0.25f),
                radius = w * 0.28f
            ),
            center = Offset(w * 0.22f, h * 0.25f),
            radius = w * 0.28f
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x88FFFFFF), Color(0x00FFFFFF)),
                center = Offset(w * 0.78f, h * 0.22f),
                radius = w * 0.30f
            ),
            center = Offset(w * 0.78f, h * 0.22f),
            radius = w * 0.30f
        )

        // Warm earthy voxel horizon / sandy frontier
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF9C815F), Color(0xFF7D6344), Color(0xFF493B2A)),
                startY = horizonY - 4f,
                endY = h
            ),
            topLeft = Offset(0f, horizonY - 4f),
            size = Size(w, h - horizonY + 8f)
        )

        // Soft out-of-focus terrain silhouettes & sage voxel clusters
        val blobs = listOf(
            Triple(0.18f, 0.56f, Color(0x886A543B)),
            Triple(0.45f, 0.50f, Color(0x9970573E)),
            Triple(0.68f, 0.53f, Color(0x88604B34)),
            Triple(0.14f, 0.72f, Color(0x663B5932)),
            Triple(0.32f, 0.80f, Color(0x66456537)),
            Triple(0.76f, 0.75f, Color(0x663D5D33)),
            Triple(0.88f, 0.68f, Color(0x5536522C))
        )
        for ((fx, fy, col) in blobs) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(col, Color.Transparent),
                    center = Offset(w * fx, h * fy),
                    radius = w * 0.16f
                ),
                center = Offset(w * fx, h * fy),
                radius = w * 0.16f
            )
        }

        // Atmospheric horizon haze band
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0x00DCE9F7), Color(0x66C7D8E8), Color(0x008A7459)),
                startY = horizonY - h * 0.10f,
                endY = horizonY + h * 0.10f
            ),
            topLeft = Offset(0f, horizonY - h * 0.10f),
            size = Size(w, h * 0.20f)
        )
    }
}

/**
 * Original chunky beveled pixel-voxel wordmark for COSMO BLOCK.
 * No Minetest/Mineclonia glyphs or copyrighted artwork.
 */
@Composable
private fun CosmoBlockPixelLogo(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val glyphs = mapOf(
            'C' to listOf("0111", "1000", "1000", "1000", "0111"),
            'O' to listOf("0110", "1001", "1001", "1001", "0110"),
            'S' to listOf("0111", "1000", "0110", "0001", "1110"),
            'M' to listOf("10001", "11011", "10101", "10001", "10001"),
            'B' to listOf("1110", "1001", "1110", "1001", "1110"),
            'L' to listOf("1000", "1000", "1000", "1000", "1111"),
            'K' to listOf("1001", "1010", "1100", "1010", "1001"),
            ' ' to listOf("00", "00", "00", "00", "00")
        )
        val text = "COSMO BLOCK"
        val cols = text.sumOf { (glyphs[it]?.firstOrNull()?.length ?: 2) + 1 } - 1
        val cell = minOf(size.width / (cols.coerceAtLeast(1) + 4f), size.height / 7f)
        val totalW = cols * cell
        val startX = (size.width - totalW) * 0.5f + cell * 1.4f
        val startY = (size.height - 5 * cell) * 0.5f

        // Small original cyan-gold voxel planet emblem on left of wordmark
        val badgeSize = cell * 3.8f
        val badgeX = startX - badgeSize - cell * 1.6f
        val badgeY = startY + cell * 0.6f
        drawRect(Color(0xFF141820), Offset(badgeX - 2f, badgeY - 2f), Size(badgeSize + 4f, badgeSize + 4f))
        drawRect(Color(0xFF38BDF8), Offset(badgeX, badgeY), Size(badgeSize, badgeSize * 0.55f))
        drawRect(Color(0xFFF59E0B), Offset(badgeX, badgeY + badgeSize * 0.55f), Size(badgeSize, badgeSize * 0.45f))

        var cursorX = startX
        for (ch in text) {
            val grid = glyphs[ch] ?: continue
            val wCols = grid[0].length
            for (r in grid.indices) {
                for (c in 0 until wCols) {
                    if (grid[r][c] == '1') {
                        val px = cursorX + c * cell
                        val py = startY + r * cell
                        // Dark extruded shadow outline
                        drawRect(
                            color = Color(0xFF171A21),
                            topLeft = Offset(px + cell * 0.16f, py + cell * 0.22f),
                            size = Size(cell * 1.08f, cell * 1.08f)
                        )
                        // Stone/metallic voxel block face
                        drawRect(
                            color = if (r == 0) Color(0xFFDDE3EB) else Color(0xFFB3BCC8),
                            topLeft = Offset(px, py),
                            size = Size(cell * 0.96f, cell * 0.96f)
                        )
                        // Top pixel highlight
                        drawRect(
                            color = Color(0x55FFFFFF),
                            topLeft = Offset(px, py),
                            size = Size(cell * 0.96f, cell * 0.22f)
                        )
                    }
                }
            }
            cursorX += (wCols + 1) * cell
        }
    }
}
