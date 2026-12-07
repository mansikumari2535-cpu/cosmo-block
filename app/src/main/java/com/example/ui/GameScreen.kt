package com.example.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.graphics.Bitmap
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Favorite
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
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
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
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

private enum class ActiveModal {
    NONE,
    INVENTORY,
    CRAFTING_TABLE,
    FURNACE,
    UPGRADE_FORGE,
    PLANETS,
    COSMIC_BEASTS,
    CHEST,
    MISSIONS,
    CHARACTERS,
    SETTINGS,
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
    val debugEnabled by viewModel.debugEnabled.collectAsStateWithLifecycle()
    val minimapEnabled by viewModel.minimapEnabled.collectAsStateWithLifecycle()
    val chatLogEnabled by viewModel.chatLogEnabled.collectAsStateWithLifecycle()
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()

    var activeModal by remember { mutableStateOf(ActiveModal.NONE) }
    var chatOpen by remember { mutableStateOf(false) }
    var chatInput by remember { mutableStateOf("") }
    var minimapBitmap by remember { mutableStateOf<ImageBitmap?>(null) }
    var sprintActive by remember { mutableStateOf(viewModel.simulation.sprintMode) }
    var sneakActive by remember { mutableStateOf(viewModel.simulation.sneakMode) }
    var lastJumpTapMs by remember { mutableLongStateOf(0L) }

    LaunchedEffect(minimapEnabled, activeModal, profile.activePlanetId) {
        if (!minimapEnabled || activeModal != ActiveModal.NONE) return@LaunchedEffect
        val size = 33
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        while (minimapEnabled && activeModal == ActiveModal.NONE) {
            val colors = viewModel.simulation.sampleMinimapColors(size)
            bmp.setPixels(colors, 0, size, 0, 0, size, size)
            minimapBitmap = bmp.asImageBitmap()
            delay(260L)
        }
    }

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
        when {
            chatOpen -> chatOpen = false
            activeModal != ActiveModal.NONE -> activeModal = ActiveModal.NONE
            else -> activeModal = ActiveModal.PAUSE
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
            // TOP-LEFT: Debug Telemetry / Planet Info + Minetest Chat Log
            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .widthIn(max = 260.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (debugEnabled) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.72f),
                        shape = RoundedCornerShape(3.dp),
                        modifier = Modifier.border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(3.dp))
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)) {
                            Text(
                                text = "Cosmo Block • ${activePlanet.name} ($dayPhaseLabel)",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "XYZ: ${hud.playerX}, ${hud.playerY}, ${hud.playerZ} | Yaw ${hud.yawDeg.roundToInt()}°",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 9.5.sp,
                                color = Color(0xFFE2E8F0)
                            )
                            Text(
                                text = "Node: ${hud.targetBlockName ?: "Air"} (L:${hud.targetBlockLight}) • Ent:${hud.entityCount}",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 9.5.sp,
                                color = Color(0xFFE2E8F0)
                            )
                            Text(
                                text = "Biome: ${hud.biomeName} | Seed: ${hud.worldSeed}",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 9.5.sp,
                                color = Color(0xFFCBD5E1)
                            )
                            Text(
                                text = "Fly:${if (hud.flyMode) "ON" else "OFF"} Fast:${if (hud.fastMode) "ON" else "OFF"} Noclip:${if (hud.noclipMode) "ON" else "OFF"} R:${hud.interactRange.toInt()}m",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 9.5.sp,
                                color = EmeraldBio
                            )
                        }
                    }
                } else {
                    Surface(
                        color = Color.Black.copy(alpha = 0.56f),
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier.border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(4.dp))
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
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
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = "${activePlanet.name} • ${hud.biomeName} • $dayPhaseLabel",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = activePlanet.themeAccent
                                )
                            }
                            Text(
                                text = "Pos: ${hud.playerX}, ${hud.playerY}, ${hud.playerZ} • ${hud.characterName} • ${if (isCreative) "Creative" else "Survival"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                            if (hud.scannedTargetInfo != null) {
                                Text(
                                    text = "SCAN: ${hud.scannedTargetInfo}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CosmoCyan
                                )
                            }
                            if (hud.hazardActive) {
                                Text(
                                    "HAZARD: Equip Nether/Starforged Suit!",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CrimsonAlert
                                )
                            }
                        }
                    }
                }

                if (chatLogEnabled && chatMessages.isNotEmpty()) {
                    Column(
                        modifier = Modifier
                            .background(Color.Black.copy(alpha = 0.45f), RoundedCornerShape(3.dp))
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(1.dp)
                    ) {
                        chatMessages.takeLast(5).forEach { msg ->
                            Text(
                                text = msg,
                                fontSize = 10.sp,
                                lineHeight = 13.sp,
                                color = Color.White
                            )
                        }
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

            // TOP-RIGHT: Quick Utility Icons + Live Minimap Radar
            Column(
                modifier = Modifier.align(Alignment.TopEnd),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    HudIconButton(Icons.Default.Face, "Characters", EmeraldBio, "hud_characters_button") {
                        activeModal = ActiveModal.CHARACTERS
                    }
                    HudIconButton(Icons.Default.Settings, "Settings", TextPrimary, "hud_settings_button") {
                        activeModal = ActiveModal.SETTINGS
                    }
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
                        tint = if (hud.flyMode) CosmoCyan else TextPrimary,
                        testTag = "hud_fly_button",
                        onClick = { viewModel.toggleFlyMode() }
                    )
                    HudIconButton(
                        icon = Icons.Default.Pets,
                        contentDesc = "Cosmic Beasts (The End)",
                        tint = CosmoViolet,
                        testTag = "hud_beasts_button",
                        onClick = { activeModal = ActiveModal.COSMIC_BEASTS }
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
                        tint = Color.White,
                        testTag = "hud_pause_button",
                        onClick = { activeModal = ActiveModal.PAUSE }
                    )
                }

                if (minimapEnabled && minimapBitmap != null) {
                    Box(
                        modifier = Modifier
                            .size(84.dp)
                            .background(Color(0xE6161920), RoundedCornerShape(2.dp))
                            .border(2.dp, Color(0xFF555A66), RoundedCornerShape(2.dp))
                            .padding(2.dp)
                            .testTag("hud_minimap"),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            bitmap = minimapBitmap!!,
                            contentDescription = "Terrain Minimap",
                            filterQuality = FilterQuality.None,
                            modifier = Modifier.fillMaxSize()
                        )
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            val scaleX = size.width / 33f
                            val scaleZ = size.height / 33f
                            val px = viewModel.simulation.playerX
                            val pz = viewModel.simulation.playerZ
                            for (e in viewModel.simulation.enemies) {
                                val dx = e.x - px
                                val dz = e.z - pz
                                if (kotlin.math.abs(dx) <= 15f && kotlin.math.abs(dz) <= 15f) {
                                    drawRect(
                                        color = if (e.isBoss) Color(0xFFFF00FF) else Color(0xFFFF4B5C),
                                        topLeft = Offset(cx + dx * scaleX - 2f, cy + dz * scaleZ - 2f),
                                        size = Size(4f, 4f)
                                    )
                                }
                            }
                            rotate(degrees = hud.yawDeg, pivot = Offset(cx, cy)) {
                                val arrow = Path().apply {
                                    moveTo(cx, cy - 6f)
                                    lineTo(cx + 4.5f, cy + 5f)
                                    lineTo(cx - 4.5f, cy + 5f)
                                    close()
                                }
                                drawPath(arrow, color = Color.White)
                            }
                        }
                        Text(
                            text = "N",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(2.dp)
                        )
                    }
                }
            }

            // TOP-CENTER CHAT BAR OVERLAY (When opened via Pause -> Chat)
            if (chatOpen) {
                Row(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 48.dp)
                        .widthIn(max = 420.dp)
                        .fillMaxWidth()
                        .background(Color.Black.copy(alpha = 0.85f), RoundedCornerShape(4.dp))
                        .border(1.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(4.dp))
                        .padding(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedTextField(
                        value = chatInput,
                        onValueChange = { chatInput = it },
                        singleLine = true,
                        placeholder = {
                            Text(
                                "Chat or /help, /fly, /fast, /noclip, /range, /time",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        },
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color.White,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.35f)
                        )
                    )
                    IconButton(
                        onClick = {
                            viewModel.sendChatMessageOrCommand(chatInput)
                            chatInput = ""
                            chatOpen = false
                        },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = Color.White)
                    }
                    IconButton(
                        onClick = { chatOpen = false },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close Chat", tint = Color.White)
                    }
                }
            }

            // BOTTOM-LEFT: Analog Touch Joystick + Sprint Toggle (when touch controls are enabled)
            if (profile.touchControlsEnabled) {
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(bottom = 52.dp),
                    horizontalAlignment = Alignment.Start,
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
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
                    }

                    TouchJoystick(
                        onMove = { ix, iy ->
                            viewModel.simulation.moveInputX = ix
                            viewModel.simulation.moveInputY = iy
                        }
                    )
                }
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

                // Minetest-style 9-Slot Hotbar + [...] Inventory Button
                Surface(
                    color = Color(0xE8161920),
                    shape = RoundedCornerShape(2.dp),
                    modifier = Modifier.border(1.dp, Color(0xFF0C0D10), RoundedCornerShape(2.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 4.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (i in 0 until 9) {
                            val slot = profile.hotbarSlot(i)
                            val selected = i == selectedHotbar

                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(if (selected) Color(0xFF444C5C) else Color(0xFF242831))
                                    .border(
                                        width = if (selected) 2.dp else 1.5.dp,
                                        color = if (selected) Color.White else Color(0xFF4B515E),
                                        shape = RoundedCornerShape(2.dp)
                                    )
                                    .clickable { viewModel.selectHotbarSlot(i) }
                                    .testTag("hotbar_slot_$i"),
                                contentAlignment = Alignment.Center
                            ) {
                                if (!slot.isEmpty) {
                                    MinecraftItemIcon(
                                        itemId = slot.itemId,
                                        contentDescription = GameCatalog.getItem(slot.itemId)?.name ?: slot.itemId,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    val countLabel = if (isCreative && slot.count > 1) "∞"
                                    else if (slot.count > 1) "${slot.count}"
                                    else ""
                                    if (countLabel.isNotEmpty()) {
                                        Text(
                                            text = countLabel,
                                            fontSize = 8.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            modifier = Modifier
                                                .align(Alignment.BottomEnd)
                                                .background(Color.Black.copy(alpha = 0.65f), RoundedCornerShape(1.dp))
                                                .padding(horizontal = 2.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.width(2.dp))
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(Color(0xFF2D323E))
                                .border(1.5.dp, Color(0xFF666D7A), RoundedCornerShape(2.dp))
                                .clickable { activeModal = ActiveModal.INVENTORY }
                                .testTag("hud_inventory_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "...",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }

            // BOTTOM-RIGHT: Action Buttons positioned above Hotbar
            if (profile.touchControlsEnabled) {
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(bottom = 52.dp),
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

                if (hud.isHeldBlaster) {
                    Surface(
                        color = SpaceVoid.copy(alpha = 0.84f),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier
                            .border(
                                1.dp,
                                if (hud.isReloading) SolarAmber else CosmoCyan.copy(alpha = 0.8f),
                                RoundedCornerShape(6.dp)
                            )
                            .testTag("hud_ammo_panel")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            horizontalAlignment = Alignment.End
                        ) {
                            val reserveLabel = if (isCreative) "∞" else "${hud.reserveAmmoCount}"
                            Text(
                                text = if (hud.isReloading) {
                                    "RELOADING ${(hud.reloadProgress * 100).roundToInt()}%"
                                } else {
                                    "AMMO ${hud.heldClipAmmo}/${hud.heldClipMax} • $reserveLabel RES"
                                },
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (hud.isReloading) SolarAmber else if (hud.heldClipAmmo <= 1) CrimsonAlert else CosmoCyan
                            )
                            if (hud.isReloading) {
                                Spacer(Modifier.height(2.dp))
                                LinearProgressIndicator(
                                    progress = { hud.reloadProgress.coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .width(96.dp)
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(2.dp)),
                                    color = SolarAmber,
                                    trackColor = SpacePanel
                                )
                            }
                        }
                    }
                }

                // Contextual Combat / Throwable / Character Active Ability Row
                if (hud.isHeldBlaster || hud.isHeldThrowable || hud.isHeldSpecialUsable || hud.hasActiveAbility) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (hud.hasActiveAbility) {
                            val abilityLabel = when {
                                hud.cloakActive -> "CLOAK"
                                hud.abilityCooldownRemaining > 0.1f -> "${hud.abilityCooldownRemaining.roundToInt()}s"
                                else -> "ABILITY"
                            }
                            MinecraftActionButton(
                                icon = Icons.Default.AutoAwesome,
                                label = abilityLabel,
                                contentDesc = "Activate ${hud.abilityName}",
                                containerColor = if (hud.cloakActive) Color(0xCC2E1065) else Color(0xCC1E293B),
                                borderColor = if (hud.cloakActive) CosmoViolet else if (hud.abilityCooldownRemaining <= 0.1f) EmeraldBio else TextSecondary,
                                iconTint = if (hud.cloakActive) CosmoViolet else EmeraldBio,
                                testTag = "action_character_ability",
                                modifier = Modifier
                                    .size(50.dp)
                                    .clickable { viewModel.triggerCharacterAbility() }
                            )
                        }
                        if (hud.isHeldThrowable) {
                            MinecraftActionButton(
                                icon = Icons.AutoMirrored.Filled.Send,
                                label = "THROW",
                                contentDesc = "Throw Item",
                                containerColor = Color(0xCC1E3A5F),
                                borderColor = SolarAmber,
                                iconTint = SolarAmber,
                                testTag = "action_throw",
                                modifier = Modifier
                                    .size(50.dp)
                                    .clickable { viewModel.triggerThrow() }
                            )
                        }
                        if (hud.isHeldBlaster) {
                            MinecraftActionButton(
                                icon = Icons.Default.Refresh,
                                label = "RELOAD",
                                contentDesc = "Reload Weapon",
                                containerColor = Color(0xCC243044),
                                borderColor = if (hud.isReloading) SolarAmber else CosmoCyan,
                                iconTint = if (hud.isReloading) SolarAmber else CosmoCyan,
                                testTag = "action_reload",
                                modifier = Modifier
                                    .size(50.dp)
                                    .clickable { viewModel.reloadWeapon() }
                            )
                        }
                        if (hud.isHeldSpecialUsable) {
                            MinecraftActionButton(
                                icon = Icons.Default.Favorite,
                                label = "HEAL",
                                contentDesc = "Use Insta-Heal Spray",
                                containerColor = Color(0xCC133B2E),
                                borderColor = EmeraldBio,
                                iconTint = EmeraldBio,
                                testTag = "action_use_special",
                                modifier = Modifier
                                    .size(50.dp)
                                    .clickable { viewModel.useSpecialHeldItem() }
                            )
                        }
                    }
                }

                // Action Row: Fire/Attack/Mine + Place/Throw/Use/Eat
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    val isWeapon = heldItem?.category == ItemCategory.WEAPON
                    val primaryIcon = if (hud.isHeldBlaster) Icons.Default.AutoAwesome else Icons.Default.Gavel
                    val primaryLabel = when {
                        hud.isHeldBlaster -> "FIRE"
                        isWeapon -> "HIT"
                        else -> "MINE"
                    }
                    // Hold-to-Mine / Tap-to-Attack / Fire Blaster
                    MinecraftActionButton(
                        icon = primaryIcon,
                        label = primaryLabel,
                        contentDesc = "Fire, Attack, or Mine",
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

                    // Place Block / Interact / Throw / Eat Food / Heal
                    val isFood = heldItem?.category == ItemCategory.FOOD
                    val secondaryIcon = when {
                        hud.isHeldThrowable -> Icons.AutoMirrored.Filled.Send
                        isFood -> Icons.Default.Restaurant
                        hud.isHeldSpecialUsable -> Icons.Default.Favorite
                        else -> Icons.Default.Build
                    }
                    val secondaryLabel = when {
                        hud.isHeldThrowable -> "THROW"
                        isFood -> "EAT"
                        hud.isHeldSpecialUsable -> "HEAL"
                        else -> "USE"
                    }
                    MinecraftActionButton(
                        icon = secondaryIcon,
                        label = secondaryLabel,
                        contentDesc = "Place, Throw, or Use",
                        containerColor = Color(0xB8323846),
                        borderColor = if (isFood || hud.isHeldThrowable) SolarAmber else CosmoCyan,
                        iconTint = if (isFood || hud.isHeldThrowable) SolarAmber else CosmoCyan,
                        testTag = "action_place_use",
                        modifier = Modifier
                            .size(50.dp)
                            .clickable { viewModel.simulation.triggerPlaceOrInteract() }
                    )
                }

                // Jump (+ Double-Tap to Toggle Fly) and Flight Down
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (hud.flyMode || hud.noclipMode) {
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
        ActiveModal.COSMIC_BEASTS -> CosmicBeastsModal(
            onSummonBeast = { kind ->
                viewModel.summonCosmicBeast(kind)
                activeModal = ActiveModal.NONE
            },
            onSummonVoidTitan = {
                viewModel.summonCosmicBeast(com.example.engine.MobKind.VOID_TITAN)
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
        ActiveModal.CHARACTERS -> CharacterSelectModal(
            profile = profile,
            onSelectCharacter = { id ->
                viewModel.selectCharacter(id)
                activeModal = ActiveModal.NONE
            },
            onSaveCustomCharacter = { cfg, selectNow ->
                viewModel.saveCustomCharacter(cfg, selectNow)
                if (selectNow) activeModal = ActiveModal.NONE
            },
            onDismiss = { activeModal = ActiveModal.NONE }
        )
        ActiveModal.SETTINGS -> SettingsModal(
            profile = profile,
            onSaveSettings = viewModel::updateSettings,
            onDismiss = { activeModal = ActiveModal.NONE }
        )
        ActiveModal.PAUSE -> PauseModal(
            profile = profile,
            flyMode = hud.flyMode,
            fastMode = hud.fastMode,
            noclipMode = hud.noclipMode,
            debugEnabled = debugEnabled,
            interactRange = hud.interactRange,
            minimapEnabled = minimapEnabled,
            chatLogEnabled = chatLogEnabled,
            onOpenChat = {
                activeModal = ActiveModal.NONE
                chatOpen = true
            },
            onOpenInventory = {
                activeModal = ActiveModal.INVENTORY
            },
            onOpenCharacters = {
                activeModal = ActiveModal.CHARACTERS
            },
            onOpenSettings = {
                activeModal = ActiveModal.SETTINGS
            },
            onDropHeldItem = {
                viewModel.dropSelectedHotbarItem(wholeStack = false)
                activeModal = ActiveModal.NONE
            },
            onSaveAndExit = {
                activeModal = ActiveModal.NONE
                viewModel.returnToMainMenu()
            },
            onToggleFly = viewModel::toggleFlyMode,
            onToggleFast = viewModel::toggleFastMode,
            onToggleNoclip = viewModel::toggleNoclipMode,
            onToggleDebug = viewModel::toggleDebugHud,
            onToggleCamera = viewModel::toggleCameraMode,
            onCycleRange = viewModel::cycleInteractRange,
            onToggleMinimap = viewModel::toggleMinimap,
            onToggleChatLog = viewModel::toggleChatLog,
            onToggleGameMode = viewModel::setGameModeToggle,
            onToggleMusic = viewModel::toggleMusic,
            onToggleSfx = viewModel::toggleSfx,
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
    modifier: Modifier = Modifier,
    label: String = ""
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
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                icon,
                contentDescription = contentDesc,
                tint = iconTint,
                modifier = Modifier.size(if (label.isNotEmpty()) 19.dp else 24.dp)
            )
            if (label.isNotEmpty()) {
                Text(
                    text = label,
                    fontSize = 8.sp,
                    lineHeight = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun TouchJoystick(
    onMove: (Float, Float) -> Unit
) {
    var knobX by remember { mutableFloatStateOf(0f) }
    var knobY by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = Modifier
            .size(104.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.42f))
            .border(2.dp, Color.White.copy(alpha = 0.36f), CircleShape)
            .testTag("minecraft_dpad")
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val maxR = size.width * 0.36f

                    fun update(px: Float, py: Float) {
                        val dx = px - cx
                        val dy = py - cy
                        val dist = hypot(dx, dy)
                        val scale = if (dist > maxR && dist > 0.001f) maxR / dist else 1f
                        knobX = dx * scale
                        knobY = dy * scale
                        onMove(
                            (knobX / maxR).coerceIn(-1f, 1f),
                            (-knobY / maxR).coerceIn(-1f, 1f)
                        )
                    }

                    update(down.position.x, down.position.y)
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id }
                        if (change == null || !change.pressed) {
                            knobX = 0f
                            knobY = 0f
                            onMove(0f, 0f)
                            break
                        }
                        change.consume()
                        update(change.position.x, change.position.y)
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .border(1.dp, Color.White.copy(alpha = 0.16f), CircleShape)
        )
        Box(
            modifier = Modifier
                .offset { IntOffset(knobX.roundToInt(), knobY.roundToInt()) }
                .size(40.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.32f))
                .border(2.dp, Color.White.copy(alpha = 0.85f), CircleShape)
        )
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
