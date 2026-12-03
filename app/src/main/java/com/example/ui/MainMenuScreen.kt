package com.example.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CommanderProfile
import com.example.data.GameCatalog
import com.example.data.GameMode
import com.example.data.themeAccent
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

@Composable
fun MainMenuScreen(
    profile: CommanderProfile,
    onPlay: (GameMode, String?) -> Unit,
    onToggleMusic: () -> Unit,
    onToggleSfx: () -> Unit,
    onLogout: () -> Unit
) {
    var selectedMode by remember(profile.gameMode) {
        mutableStateOf(
            if (profile.gameMode == GameMode.CREATIVE.name) GameMode.CREATIVE else GameMode.SURVIVAL
        )
    }
    var showSolarSystemPreview by remember { mutableStateOf(false) }

    val activePlanet = GameCatalog.getPlanet(profile.activePlanetId)
    val equippedSuit = GameCatalog.getItem(profile.equippedSuitId)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SpaceVoid)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_space_hero),
            contentDescription = "Space exploration backdrop",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
            alpha = 0.38f
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            SpaceVoid.copy(alpha = 0.55f),
                            SpaceAbyss.copy(alpha = 0.88f),
                            SpaceVoid.copy(alpha = 0.96f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Utility Row
            Row(
                modifier = Modifier
                    .widthIn(max = 620.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .background(SpacePanel.copy(alpha = 0.85f), RoundedCornerShape(14.dp))
                        .border(1.dp, SpaceBorder, RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "CMDR ${profile.commanderName.uppercase()}",
                        style = MaterialTheme.typography.labelMedium,
                        color = CosmoCyan
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "LVL ${profile.level}",
                        style = MaterialTheme.typography.labelMedium,
                        color = SolarAmber
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IconButton(
                        onClick = onToggleMusic,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .background(SpacePanel.copy(alpha = 0.85f), RoundedCornerShape(12.dp))
                            .testTag("menu_music_toggle")
                    ) {
                        Icon(
                            imageVector = if (profile.musicEnabled) Icons.Default.MusicNote else Icons.Default.MusicOff,
                            contentDescription = "Toggle Music",
                            tint = if (profile.musicEnabled) CosmoCyan else TextSecondary
                        )
                    }
                    IconButton(
                        onClick = onToggleSfx,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .background(SpacePanel.copy(alpha = 0.85f), RoundedCornerShape(12.dp))
                            .testTag("menu_sfx_toggle")
                    ) {
                        Icon(
                            imageVector = if (profile.sfxEnabled) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                            contentDescription = "Toggle Sound Effects",
                            tint = if (profile.sfxEnabled) CosmoCyan else TextSecondary
                        )
                    }
                    IconButton(
                        onClick = onLogout,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .background(SpacePanel.copy(alpha = 0.85f), RoundedCornerShape(12.dp))
                            .testTag("menu_logout_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = "Logout",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // Hero Title Card
            Column(
                modifier = Modifier
                    .widthIn(max = 620.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_cosmo_icon),
                    contentDescription = "Cosmo Block Logo",
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .border(2.dp, Brush.linearGradient(listOf(CosmoCyan, CosmoViolet)), RoundedCornerShape(18.dp))
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "COSMO BLOCK",
                    style = MaterialTheme.typography.displayLarge,
                    color = TextPrimary
                )
                Text(
                    text = "EXPLORE • MINE • CRAFT • CONQUER THE SUN",
                    style = MaterialTheme.typography.labelMedium,
                    color = CosmoCyan
                )
            }

            Spacer(Modifier.height(22.dp))

            // Status Overview Card
            Surface(
                modifier = Modifier
                    .widthIn(max = 620.dp)
                    .fillMaxWidth()
                    .border(1.dp, SpaceBorder, RoundedCornerShape(18.dp)),
                shape = RoundedCornerShape(18.dp),
                color = SpacePanel.copy(alpha = 0.88f)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("CURRENT LOCATION", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        Text(activePlanet.name.uppercase(), style = MaterialTheme.typography.headlineSmall, color = activePlanet.themeAccent)
                        Text(equippedSuit?.name ?: "Basic Suit", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("WORLD PROGRESS", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        Text("${profile.unlockedPlanets.size} / ${GameCatalog.planets.size} Worlds", style = MaterialTheme.typography.titleMedium, color = CosmoCyan)
                        Text("${profile.defeatedBosses.size} / ${GameCatalog.planets.size} Bosses", style = MaterialTheme.typography.bodyMedium, color = CosmoViolet)
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Game Mode Selection
            Row(
                modifier = Modifier
                    .widthIn(max = 620.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ModeSelectorCard(
                    title = "SURVIVAL",
                    subtitle = "Mine ores, manage health & hunger, craft gear & defeat bosses.",
                    icon = Icons.Default.Shield,
                    selected = selectedMode == GameMode.SURVIVAL,
                    accent = CosmoCyan,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("mode_survival_card"),
                    onClick = { selectedMode = GameMode.SURVIVAL }
                )
                ModeSelectorCard(
                    title = "CREATIVE",
                    subtitle = "Unlimited blocks, flight & all ${GameCatalog.planets.size} infinite worlds unlocked.",
                    icon = Icons.Default.Build,
                    selected = selectedMode == GameMode.CREATIVE,
                    accent = CosmoViolet,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("mode_creative_card"),
                    onClick = { selectedMode = GameMode.CREATIVE }
                )
            }

            Spacer(Modifier.height(20.dp))

            // Primary Play CTA
            Button(
                onClick = { onPlay(selectedMode, null) },
                modifier = Modifier
                    .widthIn(max = 620.dp)
                    .fillMaxWidth()
                    .height(58.dp)
                    .minimumInteractiveComponentSize()
                    .testTag("play_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selectedMode == GameMode.SURVIVAL) CosmoCyan else CosmoViolet,
                    contentColor = if (selectedMode == GameMode.SURVIVAL) SpaceVoid else TextPrimary
                )
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(26.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "LAUNCH 3D WORLD (${selectedMode.name})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(12.dp))

            OutlinedButton(
                onClick = { showSolarSystemPreview = true },
                modifier = Modifier
                    .widthIn(max = 620.dp)
                    .fillMaxWidth()
                    .height(50.dp)
                    .minimumInteractiveComponentSize()
                    .testTag("solar_map_preview_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.Public, contentDescription = null, tint = CosmoCyan)
                Spacer(Modifier.width(8.dp))
                Text("VIEW INFINITE WORLDS & DIMENSIONS (${GameCatalog.planets.size})", color = TextPrimary)
            }
        }
    }

    if (showSolarSystemPreview) {
        PlanetMapModal(
            profile = profile,
            isCreativeOverride = (selectedMode == GameMode.CREATIVE),
            onSelectPlanet = { planetId ->
                showSolarSystemPreview = false
                if (selectedMode == GameMode.CREATIVE || planetId in profile.unlockedPlanets) {
                    onPlay(selectedMode, planetId)
                }
            },
            onDismiss = { showSolarSystemPreview = false }
        )
    }
}

@Composable
private fun ModeSelectorCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(16.dp))
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) accent else SpaceBorder,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick),
        color = if (selected) SpacePanel else SpaceAbyss.copy(alpha = 0.85f)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(6.dp))
                Text(title, style = MaterialTheme.typography.titleMedium, color = accent)
            }
            Spacer(Modifier.height(6.dp))
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            if (selected) {
                Spacer(Modifier.height(6.dp))
                Text("SELECTED", style = MaterialTheme.typography.labelSmall, color = EmeraldBio)
            }
        }
    }
}
