package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.CUSTOM_CHARACTER_ID
import com.example.data.CustomCharacterConfig
import com.example.data.CustomFaceStyle
import com.example.data.CustomHairStyle
import com.example.engine.MobTextureAtlas
import com.example.ui.theme.CosmoCyan
import com.example.ui.theme.CosmoViolet
import com.example.ui.theme.EmeraldBio
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.SpaceAbyss
import com.example.ui.theme.SpaceBorder
import com.example.ui.theme.SpacePanel
import com.example.ui.theme.SpaceVoid
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.PI
import kotlin.random.Random
import kotlinx.coroutines.delay

@Composable
fun CustomCharacterEditorDialog(
    initialConfig: CustomCharacterConfig,
    onSave: (config: CustomCharacterConfig, selectNow: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var config by remember(initialConfig) { mutableStateOf(initialConfig) }
    var animMode by remember { mutableStateOf("IDLE") }
    var yawRad by remember { mutableFloatStateOf(PI.toFloat() * 0.88f) }
    var animTimeSec by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(animMode) {
        while (true) {
            delay(33L)
            animTimeSec += 0.033f
        }
    }

    val mobAtlasArgb = remember { MobTextureAtlas.buildMobAtlasArgbPixels() }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(SpaceVoid.copy(alpha = 0.88f))
                .padding(10.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .widthIn(max = 900.dp)
                    .fillMaxWidth()
                    .heightIn(max = 700.dp)
                    .border(1.5.dp, CosmoViolet.copy(alpha = 0.85f), RoundedCornerShape(18.dp)),
                shape = RoundedCornerShape(18.dp),
                color = SpaceAbyss
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "CREATE YOUR OWN CHARACTER",
                                style = MaterialTheme.typography.titleLarge,
                                color = CosmoCyan,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Customize skin, hair, eyes, outfit & accessories with live 3D preview",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            OutlinedButton(
                                onClick = {
                                    config = config.copy(
                                        skinColor = CustomCharacterConfig.skinPresets[Random.nextInt(CustomCharacterConfig.skinPresets.size)].second,
                                        hairStyle = CustomHairStyle.entries[Random.nextInt(CustomHairStyle.entries.size)],
                                        hairColor = CustomCharacterConfig.hairPresets[Random.nextInt(CustomCharacterConfig.hairPresets.size)].second,
                                        faceStyle = CustomFaceStyle.entries[Random.nextInt(CustomFaceStyle.entries.size)],
                                        eyeColor = CustomCharacterConfig.eyePresets[Random.nextInt(CustomCharacterConfig.eyePresets.size)].second,
                                        shirtColor = CustomCharacterConfig.outfitPresets[Random.nextInt(CustomCharacterConfig.outfitPresets.size)].second,
                                        pantsColor = CustomCharacterConfig.outfitPresets[Random.nextInt(CustomCharacterConfig.outfitPresets.size)].second,
                                        bootColor = CustomCharacterConfig.outfitPresets[Random.nextInt(CustomCharacterConfig.outfitPresets.size)].second,
                                        accentColor = CustomCharacterConfig.hairPresets[Random.nextInt(CustomCharacterConfig.hairPresets.size)].second,
                                        accessory = CustomCharacterConfig.selectableAccessories[Random.nextInt(CustomCharacterConfig.selectableAccessories.size)].first
                                    )
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("custom_char_randomize")
                            ) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = "Randomize", tint = SolarAmber, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Randomize", color = SolarAmber, fontSize = 11.sp)
                            }
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("custom_char_close")
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Close Custom Character Creator", tint = TextPrimary)
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                        val isWide = maxWidth >= 600.dp

                        val previewPane: @Composable (Modifier) -> Unit = { mod ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = SpacePanel,
                                modifier = mod.border(1.dp, Color(config.accentColor).copy(alpha = 0.7f), RoundedCornerShape(14.dp))
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = config.name.ifBlank { "My Hero" },
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(if (isWide) 230.dp else 175.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(SpaceVoid)
                                            .border(1.dp, SpaceBorder, RoundedCornerShape(12.dp))
                                            .pointerInput(Unit) {
                                                detectHorizontalDragGestures { change, dragAmount ->
                                                    change.consume()
                                                    yawRad += dragAmount * 0.015f
                                                }
                                            }
                                            .testTag("custom_char_3d_preview")
                                    ) {
                                        Character3DPreviewCanvas(
                                            characterId = CUSTOM_CHARACTER_ID,
                                            animTimeSec = animTimeSec,
                                            animMode = animMode,
                                            yawRad = yawRad,
                                            mobAtlasArgb = mobAtlasArgb,
                                            customConfig = config,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        Text(
                                            text = "Drag to rotate 3D preview",
                                            fontSize = 10.sp,
                                            color = TextSecondary,
                                            modifier = Modifier
                                                .align(Alignment.BottomCenter)
                                                .padding(bottom = 6.dp)
                                        )
                                    }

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
                                                modifier = Modifier.testTag("custom_anim_${mode.lowercase()}")
                                            )
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = { onSave(config.copy(name = CustomCharacterConfig.sanitizeName(config.name)), false) },
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                                .minimumInteractiveComponentSize()
                                                .testTag("custom_char_save")
                                        ) {
                                            Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(16.dp), tint = CosmoCyan)
                                            Spacer(Modifier.width(4.dp))
                                            Text("Save", color = CosmoCyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                        Button(
                                            onClick = { onSave(config.copy(name = CustomCharacterConfig.sanitizeName(config.name)), true) },
                                            modifier = Modifier
                                                .weight(1.35f)
                                                .height(48.dp)
                                                .minimumInteractiveComponentSize()
                                                .testTag("custom_char_save_select"),
                                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldBio, contentColor = SpaceVoid)
                                        ) {
                                            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Save & Select", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                                        }
                                    }
                                }
                            }
                        }

                        val controlsPane: @Composable (Modifier) -> Unit = { mod ->
                            Column(
                                modifier = mod.verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                OutlinedTextField(
                                    value = config.name,
                                    onValueChange = { raw -> config = config.copy(name = raw.take(24)) },
                                    singleLine = true,
                                    label = { Text("Character Name", fontSize = 12.sp) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("custom_char_name_input"),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = TextPrimary,
                                        unfocusedTextColor = TextPrimary,
                                        focusedBorderColor = CosmoCyan,
                                        unfocusedBorderColor = SpaceBorder,
                                        focusedContainerColor = SpacePanel,
                                        unfocusedContainerColor = SpacePanel
                                    )
                                )

                                ColorSwatchSection(
                                    title = "Skin Tone",
                                    presets = CustomCharacterConfig.skinPresets,
                                    selectedArgb = config.skinColor,
                                    onSelect = { c -> config = config.copy(skinColor = c) }
                                )

                                ChipOptionSection(
                                    title = "Hair Style",
                                    options = CustomHairStyle.entries.map { it to it.label },
                                    selected = config.hairStyle,
                                    onSelect = { hs -> config = config.copy(hairStyle = hs) }
                                )

                                if (config.hairStyle != CustomHairStyle.BALD) {
                                    ColorSwatchSection(
                                        title = "Hair Color",
                                        presets = CustomCharacterConfig.hairPresets,
                                        selectedArgb = config.hairColor,
                                        onSelect = { c -> config = config.copy(hairColor = c) }
                                    )
                                }

                                ChipOptionSection(
                                    title = "Face & Eyes",
                                    options = CustomFaceStyle.entries.map { it to it.label },
                                    selected = config.faceStyle,
                                    onSelect = { fs -> config = config.copy(faceStyle = fs) }
                                )

                                ColorSwatchSection(
                                    title = "Eye & Visor Glow",
                                    presets = CustomCharacterConfig.eyePresets,
                                    selectedArgb = config.eyeColor,
                                    onSelect = { c -> config = config.copy(eyeColor = c) }
                                )

                                ColorSwatchSection(
                                    title = "Shirt & Jacket Color",
                                    presets = CustomCharacterConfig.outfitPresets,
                                    selectedArgb = config.shirtColor,
                                    onSelect = { c -> config = config.copy(shirtColor = c) }
                                )

                                ColorSwatchSection(
                                    title = "Pants Color",
                                    presets = CustomCharacterConfig.outfitPresets,
                                    selectedArgb = config.pantsColor,
                                    onSelect = { c -> config = config.copy(pantsColor = c) }
                                )

                                ColorSwatchSection(
                                    title = "Boots Color",
                                    presets = CustomCharacterConfig.outfitPresets,
                                    selectedArgb = config.bootColor,
                                    onSelect = { c -> config = config.copy(bootColor = c) }
                                )

                                ColorSwatchSection(
                                    title = "Armor Trim & Accessory Accent",
                                    presets = CustomCharacterConfig.hairPresets,
                                    selectedArgb = config.accentColor,
                                    onSelect = { c -> config = config.copy(accentColor = c) }
                                )

                                ChipOptionSection(
                                    title = "Cosmetic Accessory",
                                    options = CustomCharacterConfig.selectableAccessories,
                                    selected = config.accessory,
                                    onSelect = { acc -> config = config.copy(accessory = acc) }
                                )
                                Spacer(Modifier.height(4.dp))
                            }
                        }

                        if (isWide) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                previewPane(Modifier.weight(0.95f))
                                controlsPane(Modifier.weight(1.25f).heightIn(max = 560.dp))
                            }
                        } else {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 580.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                previewPane(Modifier.fillMaxWidth())
                                controlsPane(Modifier.weight(1f).fillMaxWidth())
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ColorSwatchSection(
    title: String,
    presets: List<Pair<String, Int>>,
    selectedArgb: Int,
    onSelect: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = CosmoCyan,
            fontWeight = FontWeight.Bold
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            presets.forEach { (label, argb) ->
                val isSelected = argb == selectedArgb
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSelect(argb) }
                        .padding(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color(argb))
                            .border(
                                width = if (isSelected) 3.dp else 1.dp,
                                color = if (isSelected) CosmoCyan else Color.White.copy(alpha = 0.4f),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Icon(
                                Icons.Default.Check,
                                contentDescription = "$label selected",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = label,
                        fontSize = 10.sp,
                        color = if (isSelected) CosmoCyan else TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun <T> ChipOptionSection(
    title: String,
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = CosmoCyan,
            fontWeight = FontWeight.Bold
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            options.forEach { (value, label) ->
                FilterChip(
                    selected = value == selected,
                    onClick = { onSelect(value) },
                    label = { Text(label, fontSize = 11.sp) }
                )
            }
        }
    }
}
