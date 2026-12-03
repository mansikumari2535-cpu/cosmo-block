package com.example.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Backpack
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.GameCatalog
import com.example.data.GameMode
import com.example.data.ItemCategory
import com.example.data.themeAccent
import com.example.engine.CosmoGLView
import com.example.ui.theme.CosmoCyan
import com.example.ui.theme.CosmoViolet
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.EmeraldBio
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.SpaceAbyss
import com.example.ui.theme.SpaceBorder
import com.example.ui.theme.SpacePanel
import com.example.ui.theme.SpaceVoid
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.CosmoViewModel
import kotlinx.coroutines.delay

private enum class ActiveModal {
    NONE,
    INVENTORY,
    CRAFTING_TABLE,
    FURNACE,
    UPGRADE_FORGE,
    PLANETS,
    ENDER_POKEDEX,
    CHEST,
    MISSIONS,
    PAUSE
}

@Composable
fun GameScreen(viewModel: CosmoViewModel) {
    val context = LocalContext.current
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val hud by viewModel.hud.collectAsStateWithLifecycle()
    val selectedHotbar by viewModel.selectedHotbarIndex.collectAsStateWithLifecycle()
    val toastMsg by viewModel.toastMessage.collectAsStateWithLifecycle()
    val chestTrigger by viewModel.openChestTrigger.collectAsStateWithLifecycle()
    val craftTrigger by viewModel.openCraftingTableTrigger.collectAsStateWithLifecycle()
    val furnaceTrigger by viewModel.openFurnaceTrigger.collectAsStateWithLifecycle()
    val spaceMapTrigger by viewModel.openSpaceMapTrigger.collectAsStateWithLifecycle()
    val upgradeForgeTrigger by viewModel.openUpgradeForgeTrigger.collectAsStateWithLifecycle()
    val isLoadingWorld by viewModel.isLoadingWorld.collectAsStateWithLifecycle()

    var activeModal by remember { mutableStateOf(ActiveModal.NONE) }
    var sprintActive by remember { mutableStateOf(viewModel.simulation.sprintMode) }
    var sneakActive by remember { mutableStateOf(viewModel.simulation.sneakMode) }
    var lastJumpTapMs by remember { mutableLongStateOf(0L) }

    DisposableEffect(context) {
        val window = context.findHostActivity()?.window
        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            viewModel.saveProfileNow()
        }
    }

    LaunchedEffect(chestTrigger) {
        if (chestTrigger) {
            activeModal = ActiveModal.CHEST
            viewModel.consumeChestTrigger()
        }
    }
    LaunchedEffect(craftTrigger) {
        if (craftTrigger) {
            activeModal = ActiveModal.CRAFTING_TABLE
            viewModel.consumeCraftingTableTrigger()
        }
    }
    LaunchedEffect(furnaceTrigger) {
        if (furnaceTrigger) {
            activeModal = ActiveModal.FURNACE
            viewModel.consumeFurnaceTrigger()
        }
    }
    LaunchedEffect(spaceMapTrigger) {
        if (spaceMapTrigger) {
            activeModal = ActiveModal.PLANETS
            viewModel.consumeSpaceMapTrigger()
        }
    }
    LaunchedEffect(upgradeForgeTrigger) {
        if (upgradeForgeTrigger) {
            activeModal = ActiveModal.UPGRADE_FORGE
            viewModel.consumeUpgradeForgeTrigger()
        }
    }
    LaunchedEffect(toastMsg) {
        if (toastMsg != null) {
            delay(2800L)
            viewModel.clearToast()
        }
    }

    BackHandler {
        if (activeModal != ActiveModal.NONE) {
            activeModal = ActiveModal.NONE
        } else {
            activeModal = ActiveModal.PAUSE
        }
    }

    val activePlanet = GameCatalog.getPlanet(profile.activePlanetId)
    val isCreative = profile.gameMode == GameMode.CREATIVE.name
    val dayPhaseLabel = if (activePlanet.hasDayNight) hud.dayPhaseLabel else "Orbital"
    val isNight = activePlanet.hasDayNight && hud.isNight
    val isTwilight = activePlanet.hasDayNight && (dayPhaseLabel == "Dawn" || dayPhaseLabel == "Dusk")
    val heldSlot = profile.hotbarSlot(selectedHotbar)
    val heldItem = if (heldSlot.isEmpty) null else GameCatalog.getItem(heldSlot.itemId)
    val vitalWarnings = computeVitalWarningState(hud, isCreative)
    val vitalPulse = rememberVitalWarningPulse(vitalWarnings.anyCritical)

    Box(modifier = Modifier.fillMaxSize()) {
        // 3D OpenGL ES Voxel World Viewport (Multi-touch drag to look, tap to interact/attack, hold to mine)
        CosmoGLView(
            simulation = viewModel.simulation,
            onHudUpdate = viewModel::updateHud,
            modifier = Modifier.fillMaxSize()
        )

        // Screen-edge warning vignette & underwater tint when vitals are critically low
        VitalScreenWarningVignette(
            hud = hud,
            warnings = vitalWarnings,
            pulse = vitalPulse
        )

        // Classic Plus Crosshair + Target Block Tooltip
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (hud.targetBlockName != null) {
                    Text(
                        text = hud.targetBlockName!!,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier
                            .background(SpaceVoid.copy(alpha = 0.65f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                    Spacer(Modifier.height(4.dp))
                }
                Canvas(modifier = Modifier.size(16.dp)) {
                    val t = 2.dp.toPx()
                    drawRect(Color.White.copy(alpha = 0.92f), Offset(size.width / 2f - t / 2f, 0f), Size(t, size.height))
                    drawRect(Color.White.copy(alpha = 0.92f), Offset(0f, size.height / 2f - t / 2f), Size(size.width, t))
                }
                if (hud.miningProgress > 0.02f) {
                    Spacer(Modifier.height(5.dp))
                    LinearProgressIndicator(
                        progress = { hud.miningProgress.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .width(64.dp)
                            .height(5.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = EmeraldBio,
                        trackColor = SpaceVoid.copy(alpha = 0.7f)
                    )
                }
            }
        }

        // Landscape-Optimized Minecraft HUD Overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            // TOP-LEFT: Dimension, Biome, Coordinates, Day/Night Phase
            Surface(
                color = SpaceAbyss.copy(alpha = 0.72f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .border(1.dp, SpaceBorder, RoundedCornerShape(10.dp))
            ) {
                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = when {
                                isNight -> Icons.Default.NightsStay
                                isTwilight -> Icons.Default.WbTwilight
                                else -> Icons.Default.WbSunny
                            },
                            contentDescription = "Time of day: $dayPhaseLabel",
                            tint = when {
                                isNight -> CosmoViolet
                                isTwilight -> Color(0xFFFF8A47)
                                else -> SolarAmber
                            },
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = "${activePlanet.name} • ${hud.biomeName} • $dayPhaseLabel",
                            style = MaterialTheme.typography.labelMedium,
                            color = activePlanet.themeAccent
                        )
                    }
                    Text(
                        text = "Pos: ${hud.playerX}, ${hud.playerY}, ${hud.playerZ} • ${if (isCreative) "Creative" else "Survival"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                    if (hud.hazardActive) {
                        Text(
                            "HAZARD: Equip Nether/Starforged Suit!",
                            style = MaterialTheme.typography.labelSmall,
                            color = CrimsonAlert
                        )
                    }
                }
            }

            // TOP-CENTER: Boss Bar & Toast Pill
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .widthIn(max = 360.dp)
                    .padding(top = 2.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (hud.activeBossName != null) {
                    Surface(
                        color = SpaceVoid.copy(alpha = 0.85f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.5.dp, CrimsonAlert, RoundedCornerShape(10.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "${hud.activeBossName!!.uppercase()} — ${hud.activeBossTitle ?: ""}",
                                style = MaterialTheme.typography.labelSmall,
                                color = CrimsonAlert
                            )
                            Spacer(Modifier.height(3.dp))
                            LinearProgressIndicator(
                                progress = { (hud.activeBossHp.toFloat() / hud.activeBossMaxHp.coerceAtLeast(1)).coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = CrimsonAlert,
                                trackColor = SpacePanel
                            )
                            if (hud.bossAbilityBanner != null) {
                                Text(hud.bossAbilityBanner!!, style = MaterialTheme.typography.labelSmall, color = SolarAmber)
                            }
                        }
                    }
                }
                VitalCriticalAlertBanner(
                    warnings = vitalWarnings,
                    hud = hud,
                    pulse = vitalPulse
                )
                if (toastMsg != null) {
                    Surface(
                        color = SpacePanel.copy(alpha = 0.92f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.border(1.dp, CosmoCyan, RoundedCornerShape(10.dp))
                    ) {
                        Text(
                            text = toastMsg!!,
                            style = MaterialTheme.typography.labelSmall,
                            color = CosmoCyan,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            // TOP-RIGHT: Quick Menu & Utility Icons (Minecraft top HUD bar style)
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                HudIconButton(Icons.Default.Construction, "Crafting", CosmoViolet, "hud_crafting_button") {
                    activeModal = ActiveModal.CRAFTING_TABLE
                }
                HudIconButton(Icons.Default.AutoAwesome, "Upgrade Forge", CosmoCyan, "hud_upgrade_button") {
                    activeModal = ActiveModal.UPGRADE_FORGE
                }
                HudIconButton(Icons.Default.Public, "Dimensions", SolarAmber, "hud_planets_button") {
                    activeModal = ActiveModal.PLANETS
                }
                HudIconButton(Icons.Default.Flag, "Advancements", EmeraldBio, "hud_missions_button") {
                    activeModal = ActiveModal.MISSIONS
                }
                HudIconButton(
                    icon = Icons.Default.Cameraswitch,
                    contentDesc = "Toggle Camera",
                    tint = if (profile.thirdPersonCamera) CosmoCyan else TextPrimary,
                    testTag = "hud_camera_button",
                    onClick = { viewModel.toggleCameraMode() }
                )
                HudIconButton(
                    icon = Icons.Default.Flight,
                    contentDesc = "Toggle Flight",
                    tint = if (viewModel.simulation.flyMode) CosmoCyan else TextPrimary,
                    testTag = "hud_fly_button",
                    onClick = { viewModel.toggleFlyMode() }
                )
                HudIconButton(
                    icon = Icons.Default.Pets,
                    contentDesc = "Ender Poké-Team (All 1,025)",
                    tint = CosmoViolet,
                    testTag = "hud_pokedex_button",
                    onClick = { activeModal = ActiveModal.ENDER_POKEDEX }
                )
                HudIconButton(
                    icon = Icons.Default.GraphicEq,
                    contentDesc = "Summon Verity Warden",
                    tint = Color(0xFF00F5D4),
                    testTag = "hud_warden_button",
                    onClick = { viewModel.summonVerityWarden() }
                )
                HudIconButton(
                    icon = Icons.Default.Warning,
                    contentDesc = "Summon Boss",
                    tint = CrimsonAlert,
                    testTag = "hud_boss_button",
                    onClick = { viewModel.summonBoss() }
                )
                HudIconButton(
                    icon = Icons.Default.Pause,
                    contentDesc = "Pause Game",
                    tint = TextPrimary,
                    testTag = "hud_pause_button",
                    onClick = { activeModal = ActiveModal.PAUSE }
                )
            }

            // BOTTOM-LEFT: Classic Minecraft Crosshair D-Pad + Sneak Center + Sprint Toggle above
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(bottom = 2.dp),
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                HudIconButton(
                    icon = Icons.Default.DirectionsRun,
                    contentDesc = "Sprint",
                    tint = if (sprintActive) EmeraldBio else TextPrimary,
                    testTag = "hud_sprint_button",
                    onClick = {
                        viewModel.toggleSprint()
                        sprintActive = viewModel.simulation.sprintMode
                        sneakActive = viewModel.simulation.sneakMode
                    }
                )

                MinecraftDPad(
                    sneakActive = sneakActive,
                    onMove = { ix, iy ->
                        viewModel.simulation.moveInputX = ix
                        viewModel.simulation.moveInputY = iy
                    },
                    onDoubleTapForward = {
                        if (!viewModel.simulation.sprintMode) {
                            viewModel.toggleSprint()
                            sprintActive = viewModel.simulation.sprintMode
                            sneakActive = viewModel.simulation.sneakMode
                        }
                    },
                    onToggleSneak = {
                        viewModel.toggleSneak()
                        sneakActive = viewModel.simulation.sneakMode
                        sprintActive = viewModel.simulation.sprintMode
                    }
                )
            }

            // BOTTOM-CENTER: Health, Armor, Oxygen, Hunger, Green XP Bar & 9-Slot Minecraft Hotbar + Backpack
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .widthIn(max = 368.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                VitalStatusBars(
                    hud = hud,
                    isCreative = isCreative,
                    warnings = vitalWarnings,
                    pulse = vitalPulse
                )

                // Green Minecraft XP Bar
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    val xpProgress = ((profile.xp % 100L).toFloat() / 100f).coerceIn(0f, 1f)
                    LinearProgressIndicator(
                        progress = { xpProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = Color(0xFF7CFC00),
                        trackColor = Color(0xFF1A2418)
                    )
                    Text(
                        text = "${profile.level}",
                        color = Color(0xFF9EFF33),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier
                            .background(SpaceVoid.copy(alpha = 0.68f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 4.dp)
                    )
                }

                // 9-Slot Hotbar + [...] Inventory Button
                Surface(
                    color = Color(0xE0181C24),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.border(1.5.dp, Color(0xFF5A6270), RoundedCornerShape(8.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 4.dp, vertical = 3.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (i in 0 until 9) {
                            val slot = profile.hotbarSlot(i)
                            val selected = i == selectedHotbar

                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(if (selected) Color(0xFF384152) else Color(0xFF1E2430))
                                    .border(
                                        width = if (selected) 2.dp else 1.dp,
                                        color = if (selected) Color.White else Color(0xFF474E5B),
                                        shape = RoundedCornerShape(4.dp)
                                    )
                                    .clickable { viewModel.selectHotbarSlot(i) }
                                    .testTag("hotbar_slot_$i"),
                                contentAlignment = Alignment.Center
                            ) {
                                if (!slot.isEmpty) {
                                    MinecraftItemIcon(
                                        itemId = slot.itemId,
                                        contentDescription = GameCatalog.getItem(slot.itemId)?.name ?: slot.itemId,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    val countLabel = if (isCreative && slot.count > 1) "∞"
                                    else if (slot.count > 1) "${slot.count}"
                                    else ""
                                    if (countLabel.isNotEmpty()) {
                                        Text(
                                            text = countLabel,
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            modifier = Modifier
                                                .align(Alignment.BottomEnd)
                                                .background(SpaceVoid.copy(alpha = 0.68f), RoundedCornerShape(2.dp))
                                                .padding(horizontal = 2.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.width(2.dp))
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(0xFF283040))
                                .border(1.dp, CosmoCyan.copy(alpha = 0.7f), RoundedCornerShape(4.dp))
                                .clickable { activeModal = ActiveModal.INVENTORY }
                                .testTag("hud_inventory_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Backpack, contentDescription = "Inventory", tint = CosmoCyan, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            // BOTTOM-RIGHT: Classic Minecraft Jump, Fly Down, Break/Attack & Place/Use/Eat Buttons
            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(bottom = 2.dp),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (hud.nearLaunchpad) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = CosmoCyan,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable { activeModal = ActiveModal.PLANETS }
                            .testTag("hud_launchpad_travel")
                    ) {
                        Text(
                            "PORTAL WARP",
                            style = MaterialTheme.typography.labelSmall,
                            color = SpaceVoid,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                        )
                    }
                }
                if (heldItem != null) {
                    Text(
                        text = heldItem.name,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier
                            .background(SpaceVoid.copy(alpha = 0.65f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                // Action Row: Mine/Attack + Place/Use/Eat
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    // Hold-to-Mine / Tap-to-Attack
                    MinecraftActionButton(
                        icon = Icons.Default.Gavel,
                        contentDesc = "Mine or Attack",
                        containerColor = Color(0xB8323846),
                        borderColor = CrimsonAlert.copy(alpha = 0.85f),
                        iconTint = Color.White,
                        testTag = "action_mine_attack",
                        modifier = Modifier
                            .size(50.dp)
                            .pointerInput(Unit) {
                                awaitEachGesture {
                                    awaitFirstDown(requireUnconsumed = false)
                                    viewModel.simulation.isMiningHeld = true
                                    viewModel.simulation.triggerPrimaryAction()
                                    waitForUpOrCancellation()
                                    viewModel.simulation.isMiningHeld = false
                                }
                            }
                    )

                    // Place Block / Interact / Eat Food
                    val isFood = heldItem?.category == ItemCategory.FOOD
                    MinecraftActionButton(
                        icon = if (isFood) Icons.Default.Restaurant else Icons.Default.Build,
                        contentDesc = if (isFood) "Eat Food" else "Place or Use",
                        containerColor = Color(0xB8323846),
                        borderColor = if (isFood) SolarAmber else CosmoCyan,
                        iconTint = if (isFood) SolarAmber else CosmoCyan,
                        testTag = "action_place_use",
                        modifier = Modifier
                            .size(50.dp)
                            .clickable { viewModel.simulation.triggerPlaceOrInteract() }
                    )
                }

                // Jump (+ Double-Tap to Toggle Fly) and Flight Down
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (viewModel.simulation.flyMode) {
                        MinecraftActionButton(
                            icon = Icons.Default.KeyboardArrowDown,
                            contentDesc = "Fly Down",
                            containerColor = Color(0xB82A3140),
                            borderColor = Color.White.copy(alpha = 0.7f),
                            iconTint = CosmoCyan,
                            testTag = "action_fly_down",
                            modifier = Modifier
                                .size(50.dp)
                                .pointerInput(Unit) {
                                    awaitEachGesture {
                                        awaitFirstDown(requireUnconsumed = false)
                                        viewModel.simulation.flyDownPressed = true
                                        waitForUpOrCancellation()
                                        viewModel.simulation.flyDownPressed = false
                                    }
                                }
                        )
                    }

                    MinecraftActionButton(
                        icon = Icons.Default.KeyboardArrowUp,
                        contentDesc = "Jump or Fly Up",
                        containerColor = Color(0xB82A3140),
                        borderColor = Color.White.copy(alpha = 0.85f),
                        iconTint = Color.White,
                        testTag = "action_jump",
                        modifier = Modifier
                            .size(54.dp)
                            .pointerInput(Unit) {
                                awaitEachGesture {
                                    awaitFirstDown(requireUnconsumed = false)
                                    val now = System.currentTimeMillis()
                                    if (now - lastJumpTapMs < 280L) {
                                        viewModel.toggleFlyMode()
                                        lastJumpTapMs = 0L
                                    } else {
                                        lastJumpTapMs = now
                                    }
                                    viewModel.simulation.jumpPressed = true
                                    waitForUpOrCancellation()
                                    viewModel.simulation.jumpPressed = false
                                }
                            }
                    )
                }
            }
        }

        if (isLoadingWorld) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(SpaceVoid.copy(alpha = 0.88f))
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            awaitFirstDown(requireUnconsumed = false).consume()
                        }
                    }
                    .testTag("world_loading_overlay"),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = activePlanet.themeAccent)
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = "WARPING TO ${activePlanet.name.uppercase()}...",
                        style = MaterialTheme.typography.titleMedium,
                        color = activePlanet.themeAccent,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Streaming terrain chunks & planetary entities",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        }
    }

    when (activeModal) {
        ActiveModal.INVENTORY -> InventoryModal(
            profile = profile,
            onSwapSlots = viewModel::swapInventorySlots,
            onConsolidate = viewModel::consolidateInventory,
            onMoveToHotbar = viewModel::moveSlotToHotbar,
            onSplitSlot = viewModel::splitInventorySlot,
            onDiscardSlot = viewModel::discardFromSlot,
            onEquipArmorFromSlot = viewModel::equipArmorFromSlot,
            onUnequipArmor = viewModel::unequipArmor,
            onEquipSuit = viewModel::equipSuit,
            onMatchGrid = viewModel::matchGridRecipe,
            onCraftFromGrid = viewModel::craftFromGrid,
            onGiveCreativeItem = { id -> viewModel.giveCreativeItem(id) },
            onDismiss = { activeModal = ActiveModal.NONE }
        )
        ActiveModal.CRAFTING_TABLE -> CraftingTableModal(
            profile = profile,
            onMatchGrid = viewModel::matchGridRecipe,
            onCraftFromGrid = viewModel::craftFromGrid,
            onCraftRecipe = viewModel::craftRecipe,
            onDismiss = { activeModal = ActiveModal.NONE }
        )
        ActiveModal.FURNACE -> FurnaceModal(
            profile = profile,
            onLoadInput = viewModel::loadSlotToFurnaceInput,
            onLoadFuel = viewModel::loadSlotToFurnaceFuel,
            onClearInput = viewModel::clearFurnaceInput,
            onClearFuel = viewModel::clearFurnaceFuel,
            onCollectOutput = viewModel::collectFurnaceOutput,
            onSmelt = viewModel::smeltFurnace,
            onDismiss = { activeModal = ActiveModal.NONE }
        )
        ActiveModal.UPGRADE_FORGE -> UpgradeForgeModal(
            profile = profile,
            onUpgradeTrack = viewModel::upgradeTrack,
            onDismiss = { activeModal = ActiveModal.NONE }
        )
        ActiveModal.PLANETS -> PlanetMapModal(
            profile = profile,
            onSelectPlanet = { id ->
                viewModel.travelToPlanet(id)
                activeModal = ActiveModal.NONE
            },
            onDismiss = { activeModal = ActiveModal.NONE }
        )
        ActiveModal.ENDER_POKEDEX -> EnderPokedexModal(
            onSummonPokemon = { dex ->
                viewModel.summonEnderPokemon(dex)
                activeModal = ActiveModal.NONE
            },
            onSummonFullTeam = {
                viewModel.summonBoss()
                activeModal = ActiveModal.NONE
            },
            onSummonVerityWarden = {
                viewModel.summonVerityWarden()
                activeModal = ActiveModal.NONE
            },
            onDismiss = { activeModal = ActiveModal.NONE }
        )
        ActiveModal.CHEST -> ChestModal(
            profile = profile,
            onDepositSlot = viewModel::depositSlotToChest,
            onDepositAllBackpack = viewModel::depositAllBackpackToChest,
            onWithdrawSlot = viewModel::withdrawChestSlot,
            onDismiss = { activeModal = ActiveModal.NONE }
        )
        ActiveModal.MISSIONS -> MissionsModal(
            profile = profile,
            onDismiss = { activeModal = ActiveModal.NONE }
        )
        ActiveModal.PAUSE -> PauseModal(
            profile = profile,
            onToggleMusic = viewModel::toggleMusic,
            onToggleSfx = viewModel::toggleSfx,
            onToggleCamera = viewModel::toggleCameraMode,
            onSaveAndExit = {
                activeModal = ActiveModal.NONE
                viewModel.returnToMainMenu()
            },
            onDismiss = { activeModal = ActiveModal.NONE }
        )
        ActiveModal.NONE -> {}
    }
}

@Composable
private fun MinecraftActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDesc: String,
    containerColor: Color,
    borderColor: Color,
    iconTint: Color,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(8.dp))
            .background(containerColor)
            .border(1.5.dp, borderColor, RoundedCornerShape(8.dp))
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = contentDesc, tint = iconTint, modifier = Modifier.size(24.dp))
    }
}

@Composable
private fun MinecraftDPad(
    sneakActive: Boolean,
    onMove: (Float, Float) -> Unit,
    onDoubleTapForward: () -> Unit,
    onToggleSneak: () -> Unit
) {
    var activeDirX by remember { mutableStateOf(0) }
    var activeDirY by remember { mutableStateOf(0) }
    var lastForwardTapMs by remember { mutableLongStateOf(0L) }

    val cellSize = 38.dp
    val padColor = Color(0x9E262B36)
    val activeColor = Color(0xD04F5D75)
    val borderColor = Color(0xCCA8B2C4)

    fun updateFromPoint(x: Float, y: Float, width: Float, height: Float) {
        val col = ((x / width) * 3f).toInt().coerceIn(0, 2) - 1   // -1 Left, 0 Center, +1 Right
        val row = ((y / height) * 3f).toInt().coerceIn(0, 2) - 1  // -1 Up, 0 Center, +1 Down

        if (col == 0 && row == 0) {
            activeDirX = 0
            activeDirY = 0
            onMove(0f, 0f)
        } else {
            // Classic Minecraft diagonal support only on top corners (Forward-Left / Forward-Right)
            val ix = if (row == 1 && col != 0) 0 else col
            val iy = -row
            activeDirX = ix
            activeDirY = iy
            onMove(ix.toFloat(), iy.toFloat())
        }
    }

    Box(
        modifier = Modifier
            .size(cellSize * 3)
            .testTag("minecraft_dpad")
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val w = size.width.toFloat().coerceAtLeast(1f)
                    val h = size.height.toFloat().coerceAtLeast(1f)
                    val col0 = ((down.position.x / w) * 3f).toInt().coerceIn(0, 2) - 1
                    val row0 = ((down.position.y / h) * 3f).toInt().coerceIn(0, 2) - 1

                    if (col0 == 0 && row0 == 0) {
                        onToggleSneak()
                        waitForUpOrCancellation()
                        return@awaitEachGesture
                    }

                    if (col0 == 0 && row0 == -1) {
                        val now = System.currentTimeMillis()
                        if (now - lastForwardTapMs < 290L) {
                            onDoubleTapForward()
                            lastForwardTapMs = 0L
                        } else {
                            lastForwardTapMs = now
                        }
                    }

                    updateFromPoint(down.position.x, down.position.y, w, h)
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id }
                        if (change == null || !change.pressed) {
                            activeDirX = 0
                            activeDirY = 0
                            onMove(0f, 0f)
                            break
                        }
                        change.consume()
                        updateFromPoint(change.position.x, change.position.y, w, h)
                    }
                }
            }
    ) {
        Column {
            // Row 0: [Forward-Left Diag], [Forward], [Forward-Right Diag]
            Row {
                val showTopCorners = activeDirY > 0
                Box(
                    modifier = Modifier
                        .size(cellSize)
                        .then(
                            if (showTopCorners) {
                                Modifier
                                    .background(if (activeDirX < 0) activeColor else padColor.copy(alpha = 0.45f), RoundedCornerShape(4.dp))
                                    .border(1.dp, borderColor.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                            } else Modifier
                        )
                )
                DPadCell(
                    icon = Icons.Default.KeyboardArrowUp,
                    contentDesc = "Move Forward",
                    active = activeDirY > 0 && activeDirX == 0,
                    padColor = padColor,
                    activeColor = activeColor,
                    borderColor = borderColor,
                    modifier = Modifier.size(cellSize)
                )
                Box(
                    modifier = Modifier
                        .size(cellSize)
                        .then(
                            if (showTopCorners) {
                                Modifier
                                    .background(if (activeDirX > 0) activeColor else padColor.copy(alpha = 0.45f), RoundedCornerShape(4.dp))
                                    .border(1.dp, borderColor.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                            } else Modifier
                        )
                )
            }
            // Row 1: [Left], [Center Sneak], [Right]
            Row {
                DPadCell(
                    icon = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDesc = "Strafe Left",
                    active = activeDirX < 0 && activeDirY == 0,
                    padColor = padColor,
                    activeColor = activeColor,
                    borderColor = borderColor,
                    modifier = Modifier.size(cellSize)
                )
                Box(
                    modifier = Modifier
                        .size(cellSize)
                        .background(if (sneakActive) SolarAmber.copy(alpha = 0.72f) else padColor, RoundedCornerShape(4.dp))
                        .border(1.5.dp, if (sneakActive) Color.White else borderColor, RoundedCornerShape(4.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .border(2.dp, if (sneakActive) SpaceVoid else Color.White.copy(alpha = 0.85f), RoundedCornerShape(2.dp))
                    )
                }
                DPadCell(
                    icon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDesc = "Strafe Right",
                    active = activeDirX > 0 && activeDirY == 0,
                    padColor = padColor,
                    activeColor = activeColor,
                    borderColor = borderColor,
                    modifier = Modifier.size(cellSize)
                )
            }
            // Row 2: [Empty], [Backward], [Empty]
            Row {
                Spacer(Modifier.size(cellSize))
                DPadCell(
                    icon = Icons.Default.KeyboardArrowDown,
                    contentDesc = "Move Backward",
                    active = activeDirY < 0,
                    padColor = padColor,
                    activeColor = activeColor,
                    borderColor = borderColor,
                    modifier = Modifier.size(cellSize)
                )
                Spacer(Modifier.size(cellSize))
            }
        }
    }
}

@Composable
private fun DPadCell(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDesc: String,
    active: Boolean,
    padColor: Color,
    activeColor: Color,
    borderColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(if (active) activeColor else padColor, RoundedCornerShape(4.dp))
            .border(1.5.dp, if (active) Color.White else borderColor, RoundedCornerShape(4.dp)),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = contentDesc, tint = Color.White, modifier = Modifier.size(24.dp))
    }
}

@Composable
private fun HudIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDesc: String,
    tint: Color,
    testTag: String,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(38.dp)
            .minimumInteractiveComponentSize()
            .background(SpacePanel.copy(alpha = 0.84f), RoundedCornerShape(8.dp))
            .border(1.dp, SpaceBorder, RoundedCornerShape(8.dp))
            .testTag(testTag)
    ) {
        Icon(icon, contentDescription = contentDesc, tint = tint, modifier = Modifier.size(18.dp))
    }
}

private tailrec fun Context.findHostActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findHostActivity()
    else -> null
}
