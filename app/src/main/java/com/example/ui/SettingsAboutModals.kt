package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.CharacterCatalog
import com.example.data.CommanderProfile
import com.example.data.GameCatalog
import com.example.ui.theme.CosmoCyan
import com.example.ui.theme.CosmoViolet
import com.example.ui.theme.EmeraldBio
import com.example.ui.theme.SpaceAbyss
import com.example.ui.theme.SpaceBorder
import com.example.ui.theme.SpacePanel
import com.example.ui.theme.SpaceVoid
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.roundToInt

@Composable
fun SettingsModal(
    profile: CommanderProfile,
    onSaveSettings: (
        graphicsQuality: String,
        musicVolume: Float,
        sfxVolume: Float,
        lookSensitivity: Float,
        touchControlsEnabled: Boolean,
        thirdPersonCamera: Boolean
    ) -> Unit,
    onDismiss: () -> Unit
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

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(SpaceVoid.copy(alpha = 0.80f))
                .padding(12.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .heightIn(max = 640.dp)
                    .border(1.5.dp, CosmoCyan.copy(alpha = 0.75f), RoundedCornerShape(18.dp)),
                shape = RoundedCornerShape(18.dp),
                color = SpaceAbyss
            ) {
                Column(
                    modifier = Modifier
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Settings, contentDescription = null, tint = CosmoCyan)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "GAME SETTINGS",
                                style = MaterialTheme.typography.titleLarge,
                                color = CosmoCyan,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("settings_close_button")
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Close Settings", tint = TextPrimary)
                        }
                    }

                    // Graphics Quality
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SpacePanel,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, SpaceBorder, RoundedCornerShape(12.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("GRAPHICS QUALITY", style = MaterialTheme.typography.labelMedium, color = CosmoCyan)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("LOW", "MEDIUM", "HIGH").forEach { tier ->
                                    FilterChip(
                                        selected = quality == tier,
                                        onClick = { quality = tier },
                                        label = { Text(tier) },
                                        modifier = Modifier.testTag("settings_quality_${tier.lowercase()}")
                                    )
                                }
                            }
                            Text(
                                text = "Adjusts fog distance and terrain shading density.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }

                    // Audio Sliders
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SpacePanel,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, SpaceBorder, RoundedCornerShape(12.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("AUDIO", style = MaterialTheme.typography.labelMedium, color = CosmoCyan)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Music Volume", color = TextPrimary, style = MaterialTheme.typography.bodyMedium)
                                Text("${(musicVol * 100).roundToInt()}%", color = CosmoCyan, fontWeight = FontWeight.Bold)
                            }
                            Slider(
                                value = musicVol,
                                onValueChange = { musicVol = it },
                                valueRange = 0f..1f,
                                colors = SliderDefaults.colors(thumbColor = CosmoCyan, activeTrackColor = CosmoCyan)
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Sound Effects Volume", color = TextPrimary, style = MaterialTheme.typography.bodyMedium)
                                Text("${(sfxVol * 100).roundToInt()}%", color = CosmoCyan, fontWeight = FontWeight.Bold)
                            }
                            Slider(
                                value = sfxVol,
                                onValueChange = { sfxVol = it },
                                valueRange = 0f..1f,
                                colors = SliderDefaults.colors(thumbColor = CosmoCyan, activeTrackColor = CosmoCyan)
                            )
                        }
                    }

                    // Controls & Camera
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SpacePanel,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, SpaceBorder, RoundedCornerShape(12.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("CONTROLS & CAMERA", style = MaterialTheme.typography.labelMedium, color = CosmoCyan)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Camera Look Sensitivity", color = TextPrimary, style = MaterialTheme.typography.bodyMedium)
                                Text("${(sensitivity * 100).roundToInt()}%", color = EmeraldBio, fontWeight = FontWeight.Bold)
                            }
                            Slider(
                                value = sensitivity,
                                onValueChange = { sensitivity = it },
                                valueRange = 0.25f..3.0f,
                                colors = SliderDefaults.colors(thumbColor = EmeraldBio, activeTrackColor = EmeraldBio)
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Third-Person View", color = TextPrimary, style = MaterialTheme.typography.bodyMedium)
                                    Text("Show your full 3D character model while playing", color = TextSecondary, style = MaterialTheme.typography.bodySmall)
                                }
                                Switch(
                                    checked = thirdPerson,
                                    onCheckedChange = { thirdPerson = it },
                                    modifier = Modifier.testTag("settings_third_person_switch")
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("On-Screen Touch Controls", color = TextPrimary, style = MaterialTheme.typography.bodyMedium)
                                    Text("Display virtual joystick and action buttons", color = TextSecondary, style = MaterialTheme.typography.bodySmall)
                                }
                                Switch(
                                    checked = touchControls,
                                    onCheckedChange = { touchControls = it },
                                    modifier = Modifier.testTag("settings_touch_controls_switch")
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                quality = "MEDIUM"
                                musicVol = 0.70f
                                sfxVol = 0.85f
                                sensitivity = 1.0f
                                touchControls = true
                                thirdPerson = false
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .minimumInteractiveComponentSize()
                                .testTag("settings_reset_button")
                        ) {
                            Text("RESET DEFAULTS", color = TextPrimary)
                        }
                        Button(
                            onClick = {
                                onSaveSettings(quality, musicVol, sfxVol, sensitivity, touchControls, thirdPerson)
                                onDismiss()
                            },
                            modifier = Modifier
                                .weight(1.2f)
                                .height(48.dp)
                                .minimumInteractiveComponentSize()
                                .testTag("settings_save_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = CosmoCyan, contentColor = SpaceVoid)
                        ) {
                            Text("SAVE SETTINGS", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AboutModal(
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(SpaceVoid.copy(alpha = 0.80f))
                .padding(12.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .heightIn(max = 620.dp)
                    .border(1.5.dp, CosmoViolet.copy(alpha = 0.75f), RoundedCornerShape(18.dp)),
                shape = RoundedCornerShape(18.dp),
                color = SpaceAbyss
            ) {
                Column(
                    modifier = Modifier
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Info, contentDescription = null, tint = CosmoViolet)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "ABOUT COSMO BLOCK",
                                style = MaterialTheme.typography.titleLarge,
                                color = CosmoViolet,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("about_close_button")
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Close About", tint = TextPrimary)
                        }
                    }

                    Text(
                        text = "COSMO BLOCK is a 3D voxel sandbox survival and exploration universe spanning ${GameCatalog.planets.size} planetary worlds and dimensions — from Earth's continents to Mercury, Mars, The Nether, The End, and The Sun.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary
                    )

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SpacePanel,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, SpaceBorder, RoundedCornerShape(12.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text("KEY FEATURES", style = MaterialTheme.typography.labelMedium, color = CosmoCyan)
                            Text("• ${CharacterCatalog.characters.size} playable 3D heroes plus Create Your Own Character editor with live 3D preview", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            Text("• Infinite procedural terrain with unique biomes, ores, atmospheres & bosses per world", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            Text("• Minetest-inspired hotbar, 36-slot inventory, 3x3 crafting, smelting furnace & Redstone circuits", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            Text("• Arcade energy blasters, reload mechanics, curved-arc throwable bottles & stones", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            Text("• Upgrade Forge tracks, Verity Warden, The Wither & 6 Cosmic Beasts (Void Titan) in The End", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SpacePanel,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, SpaceBorder, RoundedCornerShape(12.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text("CONTROLS", style = MaterialTheme.typography.labelMedium, color = EmeraldBio)
                            Text("• Drag anywhere on the 3D viewport to look around; tap blocks or mobs to interact", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            Text("• Left joystick moves; double-tap Jump to toggle flight; hold MINE/FIRE to break or shoot", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            Text("• Use the ABILITY button (or Key K on desktop) for Phantom & Zenith active powers", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }

                    Text(
                        text = "Cosmo Block v2.0 • Cross-Platform Kotlin Multiplatform Engine",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )

                    Button(
                        onClick = onDismiss,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .minimumInteractiveComponentSize()
                            .testTag("about_done_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = CosmoViolet, contentColor = TextPrimary)
                    ) {
                        Text("BACK TO MENU", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
