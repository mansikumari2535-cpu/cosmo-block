package com.example.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.CUSTOM_CHARACTER_ID
import com.example.data.CharacterCatalog
import com.example.data.CharacterCategory
import com.example.data.CharacterDef
import com.example.data.CommanderProfile
import com.example.data.CustomCharacterConfig
import com.example.data.GameMode
import com.example.engine.MobTextureAtlas
import com.example.engine.pipeline.MobModelRenderer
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
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.OutlinedButton
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.delay

@Composable
fun CharacterSelectModal(
    profile: CommanderProfile,
    isCreativeOverride: Boolean = profile.gameMode == GameMode.CREATIVE.name,
    onSelectCharacter: (String) -> Unit,
    onSaveCustomCharacter: (CustomCharacterConfig, Boolean) -> Unit = { _, _ -> },
    onDismiss: () -> Unit
) {
    val customCfg = remember(profile.customCharacterEncoded) { profile.customCharacterConfig() }
    val hasSavedCustom = profile.customCharacterEncoded.isNotBlank()
    var showCustomEditor by remember { mutableStateOf(false) }

    var inspectedId by remember(profile.selectedCharacterId) {
        mutableStateOf(profile.activeCharacter().id)
    }
    var selectedCategory by remember { mutableStateOf<CharacterCategory?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var animMode by remember { mutableStateOf("IDLE") }
    var yawRad by remember { mutableFloatStateOf(PI.toFloat() * 0.88f) }
    var animTimeSec by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(inspectedId, animMode) {
        while (true) {
            delay(33L)
            animTimeSec += 0.033f
        }
    }

    val mobAtlasArgb = remember { MobTextureAtlas.buildMobAtlasArgbPixels() }

    val filteredCharacters = remember(selectedCategory, searchQuery) {
        val q = searchQuery.trim().lowercase()
        CharacterCatalog.characters.filter { ch ->
            val catOk = selectedCategory == null || ch.category == selectedCategory
            val qOk = q.isEmpty() ||
                ch.name.lowercase().contains(q) ||
                ch.title.lowercase().contains(q) ||
                ch.abilityName.lowercase().contains(q)
            catOk && qOk
        }
    }

    val inspected = remember(inspectedId, customCfg) { CharacterCatalog.getById(inspectedId, customCfg) }
    val unlockedSet = remember(profile.unlockedCharacters) {
        profile.unlockedCharacters.toSet() + CharacterCatalog.STARTER_IDS
    }
    val inspectedUnlocked = isCreativeOverride || inspected.id == CUSTOM_CHARACTER_ID || inspected.starterUnlocked || inspected.id in unlockedSet
    val inspectedActive = profile.activeCharacter().id == inspected.id
    val inspectedProgress = remember(inspected, profile) { inspected.progressProvider(profile) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(SpaceVoid.copy(alpha = 0.82f))
                .padding(10.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .widthIn(max = 880.dp)
                    .fillMaxWidth()
                    .heightIn(max = 680.dp)
                    .border(1.5.dp, CosmoCyan.copy(alpha = 0.78f), RoundedCornerShape(18.dp)),
                shape = RoundedCornerShape(18.dp),
                color = SpaceAbyss
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "COSMO CHARACTERS (${CharacterCatalog.characters.size} + CUSTOM)",
                                style = MaterialTheme.typography.titleLarge,
                                color = CosmoCyan,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${unlockedSet.count { it != CUSTOM_CHARACTER_ID }} / ${CharacterCatalog.characters.size} Heroes Unlocked • Custom Creator Ready",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("character_modal_close")
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Close Characters", tint = TextPrimary)
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                        val isWide = maxWidth >= 600.dp

                        val previewPane: @Composable (Modifier) -> Unit = { mod ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = SpacePanel,
                                modifier = mod
                                    .border(1.dp, Color(inspected.rarity.badgeHex).copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .padding(12.dp)
                                        .verticalScroll(rememberScrollState()),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "#${inspected.order} ${inspected.name}",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = TextPrimary,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = inspected.title,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = Color(inspected.model.accentArgb)
                                            )
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = Color(inspected.rarity.badgeHex).copy(alpha = 0.2f),
                                            modifier = Modifier.border(
                                                1.dp,
                                                Color(inspected.rarity.badgeHex),
                                                RoundedCornerShape(8.dp)
                                            )
                                        ) {
                                            Text(
                                                text = inspected.rarity.label.uppercase(),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color(inspected.rarity.badgeHex),
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }

                                    // Interactive 3D Character Viewport
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(190.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(SpaceVoid)
                                            .border(1.dp, SpaceBorder, RoundedCornerShape(12.dp))
                                            .pointerInput(inspected.id) {
                                                detectHorizontalDragGestures { change, dragAmount ->
                                                    change.consume()
                                                    yawRad += dragAmount * 0.014f
                                                }
                                            }
                                            .testTag("character_3d_preview")
                                    ) {
                                        Character3DPreviewCanvas(
                                            characterId = inspected.id,
                                            animTimeSec = animTimeSec,
                                            animMode = animMode,
                                            yawRad = yawRad,
                                            mobAtlasArgb = mobAtlasArgb,
                                            customConfig = if (inspected.id == CUSTOM_CHARACTER_ID) customCfg else null,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        Text(
                                            text = "Drag to rotate 3D model",
                                            fontSize = 10.sp,
                                            color = TextSecondary,
                                            modifier = Modifier
                                                .align(Alignment.BottomCenter)
                                                .padding(bottom = 6.dp)
                                        )
                                    }

                                    // Animation Mode Selector
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        listOf("IDLE", "WALK", "RUN", "JUMP", "INTERACT").forEach { mode ->
                                            FilterChip(
                                                selected = animMode == mode,
                                                onClick = { animMode = mode },
                                                label = { Text(mode, fontSize = 10.sp) },
                                                modifier = Modifier.testTag("char_anim_${mode.lowercase()}")
                                            )
                                        }
                                    }

                                    Text(
                                        text = inspected.bio,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )

                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = SpaceAbyss,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .border(1.dp, CosmoCyan.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(9.dp),
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Text(
                                                text = if (inspected.hasActiveAbility) {
                                                    "ACTIVE + PASSIVE: ${inspected.abilityName}"
                                                } else {
                                                    "ABILITY: ${inspected.abilityName}"
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = CosmoCyan,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = inspected.abilityDescription,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextPrimary
                                            )
                                        }
                                    }

                                    if (!inspectedUnlocked) {
                                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text(
                                                text = "UNLOCK: ${inspectedProgress.requirementLabel} (${inspectedProgress.current}/${inspectedProgress.target})",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = SolarAmber
                                            )
                                            LinearProgressIndicator(
                                                progress = { inspectedProgress.fraction },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(6.dp)
                                                    .clip(RoundedCornerShape(3.dp)),
                                                color = SolarAmber,
                                                trackColor = SpaceVoid
                                            )
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        if (inspected.id == CUSTOM_CHARACTER_ID) {
                                            OutlinedButton(
                                                onClick = { showCustomEditor = true },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(48.dp)
                                                    .minimumInteractiveComponentSize()
                                                    .testTag("edit_custom_character_button")
                                            ) {
                                                Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp), tint = CosmoViolet)
                                                Spacer(Modifier.width(4.dp))
                                                Text("EDIT", color = CosmoViolet, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                        Button(
                                            onClick = { onSelectCharacter(inspected.id) },
                                            enabled = inspectedUnlocked && !inspectedActive,
                                            modifier = Modifier
                                                .weight(1.4f)
                                                .height(48.dp)
                                                .minimumInteractiveComponentSize()
                                                .testTag("select_character_button"),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (inspectedActive) EmeraldBio else CosmoCyan,
                                                contentColor = SpaceVoid
                                            )
                                        ) {
                                            Text(
                                                text = when {
                                                    inspectedActive -> "ACTIVE CHARACTER"
                                                    inspectedUnlocked -> "SELECT ${inspected.name.uppercase()}"
                                                    else -> "LOCKED"
                                                },
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        val rosterPane: @Composable (Modifier) -> Unit = { mod ->
                            Column(
                                modifier = mod,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    singleLine = true,
                                    leadingIcon = {
                                        Icon(Icons.Default.Search, contentDescription = "Search Characters", tint = CosmoCyan)
                                    },
                                    placeholder = {
                                        Text("Search 20 characters...", fontSize = 12.sp, color = TextSecondary)
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("character_search_input"),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = TextPrimary,
                                        unfocusedTextColor = TextPrimary,
                                        focusedBorderColor = CosmoCyan,
                                        unfocusedBorderColor = SpaceBorder,
                                        focusedContainerColor = SpacePanel,
                                        unfocusedContainerColor = SpacePanel
                                    )
                                )

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = SpacePanel,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.5.dp, CosmoViolet.copy(alpha = 0.78f), RoundedCornerShape(12.dp))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clickable { inspectedId = CUSTOM_CHARACTER_ID },
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(38.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(Color(customCfg.shirtColor))
                                                    .border(2.dp, Color(customCfg.accentColor), RoundedCornerShape(8.dp)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = if (hasSavedCustom) Icons.Default.Edit else Icons.Default.PersonAdd,
                                                    contentDescription = "Custom Character",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                            Column {
                                                Text(
                                                    text = if (hasSavedCustom) "${customCfg.name} (Custom Hero)" else "Create Your Own Character",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = CosmoCyan,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = if (hasSavedCustom) {
                                                        "Custom Hero • Tap to inspect, edit, or equip"
                                                    } else {
                                                        "Design skin, hair, eyes, clothes & 3D accessories"
                                                    },
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = TextSecondary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                        Spacer(Modifier.width(8.dp))
                                        Button(
                                            onClick = { showCustomEditor = true },
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .testTag("create_custom_character_button"),
                                            colors = ButtonDefaults.buttonColors(containerColor = CosmoViolet, contentColor = Color.White),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                        ) {
                                            Text(
                                                text = if (hasSavedCustom) "EDIT" else "CREATE",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    FilterChip(
                                        selected = selectedCategory == null,
                                        onClick = { selectedCategory = null },
                                        label = { Text("All (${CharacterCatalog.characters.size})", style = MaterialTheme.typography.labelSmall) }
                                    )
                                    CharacterCategory.entries.forEach { cat ->
                                        FilterChip(
                                            selected = selectedCategory == cat,
                                            onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                                            label = { Text(cat.label, style = MaterialTheme.typography.labelSmall) }
                                        )
                                    }
                                }

                                LazyVerticalGrid(
                                    columns = GridCells.Adaptive(minSize = 148.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 180.dp, max = 430.dp)
                                        .testTag("character_grid"),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    contentPadding = PaddingValues(bottom = 4.dp)
                                ) {
                                    items(filteredCharacters, key = { it.id }) { ch ->
                                        val isUnlocked = isCreativeOverride || ch.starterUnlocked || ch.id in unlockedSet
                                        val isSelected = profile.activeCharacter().id == ch.id
                                        val isInspected = inspected.id == ch.id
                                        CharacterGridCard(
                                            character = ch,
                                            mobAtlasArgb = mobAtlasArgb,
                                            unlocked = isUnlocked,
                                            active = isSelected,
                                            inspected = isInspected,
                                            onClick = { inspectedId = ch.id }
                                        )
                                    }
                                }
                            }
                        }

                        if (isWide) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                rosterPane(Modifier.weight(1.25f))
                                previewPane(Modifier.weight(1f).heightIn(max = 560.dp))
                            }
                        } else {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 580.dp)
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                previewPane(Modifier.fillMaxWidth())
                                rosterPane(Modifier.fillMaxWidth())
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCustomEditor) {
        CustomCharacterEditorDialog(
            initialConfig = customCfg,
            onSave = { updatedCfg, selectNow ->
                onSaveCustomCharacter(updatedCfg, selectNow)
                inspectedId = CUSTOM_CHARACTER_ID
                showCustomEditor = false
            },
            onDismiss = { showCustomEditor = false }
        )
    }
}

@Composable
private fun CharacterGridCard(
    character: CharacterDef,
    mobAtlasArgb: IntArray,
    unlocked: Boolean,
    active: Boolean,
    inspected: Boolean,
    onClick: () -> Unit
) {
    val headBitmap = remember(character.id) {
        buildMobTileBitmap(mobAtlasArgb, character.model.mobTileId)
    }
    val borderColor = when {
        active -> EmeraldBio
        inspected -> CosmoCyan
        unlocked -> Color(character.rarity.badgeHex).copy(alpha = 0.55f)
        else -> SpaceBorder
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (inspected) SpacePanel else SpaceAbyss.copy(alpha = 0.9f),
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .border(if (inspected || active) 2.dp else 1.dp, borderColor, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag("character_card_${character.id}")
    ) {
        Row(
            modifier = Modifier.padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(character.model.primaryArgb).copy(alpha = 0.35f))
                    .border(1.5.dp, Color(character.model.accentArgb), RoundedCornerShape(6.dp)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    bitmap = headBitmap,
                    contentDescription = "${character.name} portrait",
                    filterQuality = FilterQuality.None,
                    modifier = Modifier.size(32.dp)
                )
                if (!unlocked) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.45f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Lock,
                            contentDescription = "Locked",
                            tint = SolarAmber,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = character.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = if (unlocked) TextPrimary else TextSecondary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (active) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = "Active",
                            tint = EmeraldBio,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                Text(
                    text = character.title,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(character.rarity.badgeHex),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

private fun buildMobTileBitmap(atlasArgb: IntArray, tileId: Int): ImageBitmap {
    val clamped = tileId.coerceIn(0, MobTextureAtlas.MAX_TILE_ID)
    val col = clamped % 8
    val row = clamped / 8
    val startX = col * MobTextureAtlas.TILE_SIZE
    val startY = row * MobTextureAtlas.TILE_SIZE
    val tilePixels = IntArray(MobTextureAtlas.TILE_SIZE * MobTextureAtlas.TILE_SIZE)
    for (y in 0 until MobTextureAtlas.TILE_SIZE) {
        val srcRow = (startY + y) * MobTextureAtlas.ATLAS_SIZE + startX
        System.arraycopy(atlasArgb, srcRow, tilePixels, y * MobTextureAtlas.TILE_SIZE, MobTextureAtlas.TILE_SIZE)
    }
    return android.graphics.Bitmap.createBitmap(
        tilePixels,
        MobTextureAtlas.TILE_SIZE,
        MobTextureAtlas.TILE_SIZE,
        android.graphics.Bitmap.Config.ARGB_8888
    ).asImageBitmap()
}

private data class ProjectedFace(
    val depth: Float,
    val pts: Array<Offset>,
    val color: Color,
    val tileId: Int
)

@Composable
internal fun Character3DPreviewCanvas(
    characterId: String,
    animTimeSec: Float,
    animMode: String,
    yawRad: Float,
    mobAtlasArgb: IntArray,
    customConfig: CustomCharacterConfig? = null,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val parts = MobModelRenderer.buildCharacterPreviewParts(
            characterId = characterId,
            animTimeSec = animTimeSec,
            animMode = animMode,
            yawRad = yawRad,
            customConfig = customConfig
        )

        val cx = size.width * 0.5f
        val cy = size.height * 0.86f
        val focal = minOf(size.width, size.height) * 0.92f
        val camDist = 3.25f
        val camHeight = 1.04f
        val pitchRad = -0.14f
        val cosP = cos(pitchRad)
        val sinP = sin(pitchRad)

        fun projectPoint(wx: Float, wy: Float, wz: Float): Triple<Float, Float, Float> {
            val dy = wy - camHeight
            val ry = dy * cosP - wz * sinP
            val rz = dy * sinP + wz * cosP
            val zView = (camDist - rz).coerceAtLeast(0.45f)
            val sx = cx + (wx / zView) * focal
            val sy = cy - ((ry + 0.88f) / zView) * focal
            return Triple(sx, sy, zView)
        }

        val faces = ArrayList<ProjectedFace>(parts.size * 4)

        // Cube local face normals:
        // Front face in MobModelRenderer uses +fwd -> local Z = +sz/2 maps to (sinY, 0, -cosY)
        val unitNormals = arrayOf(
            floatArrayOf(0f, 0f, 1f),   // 0: local +Z (front face in MobModelRenderer)
            floatArrayOf(0f, 0f, -1f),  // 1: local -Z (back)
            floatArrayOf(1f, 0f, 0f),   // 2: local +X (right)
            floatArrayOf(-1f, 0f, 0f),  // 3: local -X (left)
            floatArrayOf(0f, 1f, 0f),   // 4: local +Y (top)
            floatArrayOf(0f, -1f, 0f)   // 5: local -Y (bottom)
        )

        val quadDefs = arrayOf(
            // corners ordered CCW when viewed from outside
            intArrayOf(0, 1, 2, 3), // front (+Z)
            intArrayOf(5, 4, 7, 6), // back (-Z)
            intArrayOf(1, 5, 6, 2), // right (+X)
            intArrayOf(4, 0, 3, 7), // left (-X)
            intArrayOf(3, 2, 6, 7), // top (+Y)
            intArrayOf(4, 5, 1, 0)  // bottom (-Y)
        )

        for (p in parts) {
            val hx = p.sx * 0.5f
            val hy = p.sy * 0.5f
            val hz = p.sz * 0.5f
            val cosY = cos(p.yawRad)
            val sinY = sin(p.yawRad)

            val localCorners = arrayOf(
                floatArrayOf(-hx, -hy, hz),
                floatArrayOf(hx, -hy, hz),
                floatArrayOf(hx, hy, hz),
                floatArrayOf(-hx, hy, hz),
                floatArrayOf(-hx, -hy, -hz),
                floatArrayOf(hx, -hy, -hz),
                floatArrayOf(hx, hy, -hz),
                floatArrayOf(-hx, hy, -hz)
            )

            val worldCorners = Array(8) { idx ->
                val lc = localCorners[idx]
                // Matches MobModelRenderer: wx = px + cosY * rightOff + sinY * fwdOff, wz = pz + sinY * rightOff - cosY * fwdOff
                val wx = p.x + cosY * lc[0] + sinY * lc[2]
                val wy = p.y + lc[1]
                val wz = p.z + sinY * lc[0] - cosY * lc[2]
                projectPoint(wx, wy, wz)
            }

            for (fIdx in 0 until 6) {
                val n = unitNormals[fIdx]
                val nwx = cosY * n[0] + sinY * n[2]
                val nwy = n[1]
                val nwz = sinY * n[0] - cosY * n[2]
                // Camera view ray approximates +Z in pitched coords
                val nvy = nwy * cosP - nwz * sinP
                val nvz = nwy * sinP + nwz * cosP
                if (nvz <= -0.05f && nvy <= 0.8f && (p.z + nwz * hz) < camDist) {
                    // Check screen-space winding as well to stay immune to near-edge faces
                }

                val q = quadDefs[fIdx]
                val p0 = worldCorners[q[0]]
                val p1 = worldCorners[q[1]]
                val p2 = worldCorners[q[2]]
                val p3 = worldCorners[q[3]]

                val cross2d = (p1.first - p0.first) * (p2.second - p0.second) -
                    (p1.second - p0.second) * (p2.first - p0.first)
                if (cross2d >= 0f) continue // backface culled (Y goes down on Canvas)

                val avgDepth = (p0.third + p1.third + p2.third + p3.third) * 0.25f
                val light = if (p.unlit) 1.0f else (0.58f + 0.42f * (nwx * 0.35f + nwy * 0.72f + nvz * 0.55f).coerceIn(0f, 1f))

                val baseTile = if (fIdx == 0 && p.frontTileId >= 0) p.frontTileId else p.bodyTileId
                val c = Color(
                    red = (p.r * light).coerceIn(0f, 1f),
                    green = (p.g * light).coerceIn(0f, 1f),
                    blue = (p.b * light).coerceIn(0f, 1f),
                    alpha = 1f
                )
                faces.add(
                    ProjectedFace(
                        depth = avgDepth,
                        pts = arrayOf(
                            Offset(p0.first, p0.second),
                            Offset(p1.first, p1.second),
                            Offset(p2.first, p2.second),
                            Offset(p3.first, p3.second)
                        ),
                        color = c,
                        tileId = if (fIdx == 0) baseTile else -1
                    )
                )
            }
        }

        faces.sortByDescending { it.depth }

        for (face in faces) {
            if (face.tileId >= 0) {
                val clamped = face.tileId.coerceIn(0, MobTextureAtlas.MAX_TILE_ID)
                val col = clamped % 8
                val row = clamped / 8
                val startX = col * MobTextureAtlas.TILE_SIZE
                val startY = row * MobTextureAtlas.TILE_SIZE
                // pts: 0 = bottom-left, 1 = bottom-right, 2 = top-right, 3 = top-left
                val bl = face.pts[0]
                val br = face.pts[1]
                val tr = face.pts[2]
                val tl = face.pts[3]
                val cellPath = Path()
                for (py in 0 until 8) {
                    val v0 = py / 8f
                    val v1 = (py + 1) / 8f
                    for (px in 0 until 8) {
                        val u0 = px / 8f
                        val u1 = (px + 1) / 8f
                        val argb = mobAtlasArgb[(startY + py * 4 + 1) * MobTextureAtlas.ATLAS_SIZE + (startX + px * 4 + 1)]
                        val cr = ((argb shr 16) and 0xFF) / 255f
                        val cg = ((argb shr 8) and 0xFF) / 255f
                        val cb = (argb and 0xFF) / 255f

                        fun lerpQuad(u: Float, v: Float): Offset {
                            val top = Offset(tl.x + (tr.x - tl.x) * u, tl.y + (tr.y - tl.y) * u)
                            val bot = Offset(bl.x + (br.x - bl.x) * u, bl.y + (br.y - bl.y) * u)
                            return Offset(top.x + (bot.x - top.x) * v, top.y + (bot.y - top.y) * v)
                        }

                        val c0 = lerpQuad(u0, v0)
                        val c1 = lerpQuad(u1, v0)
                        val c2 = lerpQuad(u1, v1)
                        val c3 = lerpQuad(u0, v1)
                        cellPath.reset()
                        cellPath.moveTo(c0.x, c0.y)
                        cellPath.lineTo(c1.x, c1.y)
                        cellPath.lineTo(c2.x, c2.y)
                        cellPath.lineTo(c3.x, c3.y)
                        cellPath.close()
                        drawPath(cellPath, Color(cr, cg, cb, 1f))
                    }
                }
            } else {
                val path = Path().apply {
                    moveTo(face.pts[0].x, face.pts[0].y)
                    lineTo(face.pts[1].x, face.pts[1].y)
                    lineTo(face.pts[2].x, face.pts[2].y)
                    lineTo(face.pts[3].x, face.pts[3].y)
                    close()
                }
                drawPath(path, face.color)
            }
        }
    }
}
