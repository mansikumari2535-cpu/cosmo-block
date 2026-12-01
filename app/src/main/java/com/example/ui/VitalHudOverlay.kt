package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.HudSnapshot
import com.example.ui.theme.CosmoCyan
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.EmeraldBio
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.SpaceAbyss
import com.example.ui.theme.SpaceBorder
import com.example.ui.theme.SpaceVoid
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

data class VitalWarningState(
    val healthCritical: Boolean,
    val hungerCritical: Boolean,
    val oxygenCritical: Boolean,
    val anyCritical: Boolean,
    val primaryAlertText: String?
)

fun computeVitalWarningState(hud: HudSnapshot, isCreative: Boolean): VitalWarningState {
    if (isCreative) {
        return VitalWarningState(
            healthCritical = false,
            hungerCritical = false,
            oxygenCritical = false,
            anyCritical = false,
            primaryAlertText = null
        )
    }
    val hpThreshold = (hud.maxHealth * 0.3f).toInt().coerceAtLeast(6)
    val o2Threshold = (hud.maxOxygen * 0.3f).toInt().coerceAtLeast(6)
    val hpCrit = hud.health <= hpThreshold
    val hungerCrit = hud.hunger <= 6
    val o2Crit = hud.oxygen <= o2Threshold
    val alerts = buildList {
        if (hpCrit) add("LOW HEALTH")
        if (o2Crit) add("LOW OXYGEN")
        if (hungerCrit) add("LOW HUNGER")
    }
    return VitalWarningState(
        healthCritical = hpCrit,
        hungerCritical = hungerCrit,
        oxygenCritical = o2Crit,
        anyCritical = alerts.isNotEmpty(),
        primaryAlertText = if (alerts.isEmpty()) null else alerts.joinToString(" • ")
    )
}

@Composable
fun rememberVitalWarningPulse(active: Boolean): Float {
    if (!active) return 0f
    val transition = rememberInfiniteTransition(label = "vital_warning_pulse")
    val pulse by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 480, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "vital_pulse_alpha"
    )
    return pulse
}

@Composable
fun VitalScreenWarningVignette(
    hud: HudSnapshot,
    warnings: VitalWarningState,
    pulse: Float,
    modifier: Modifier = Modifier
) {
    if (!hud.isSubmerged && !warnings.anyCritical) return

    Canvas(modifier = modifier.fillMaxSize()) {
        if (hud.isSubmerged) {
            drawRect(color = Color(0x2A0B4F8C))
        }

        val edgeDepthX = size.width * 0.14f
        val edgeDepthY = size.height * 0.18f

        val edgeColor = when {
            warnings.healthCritical -> CrimsonAlert.copy(alpha = 0.42f * pulse)
            warnings.oxygenCritical -> Color(0xFF00D4FF).copy(alpha = 0.34f * pulse)
            warnings.hungerCritical -> SolarAmber.copy(alpha = 0.24f * pulse)
            else -> Color.Transparent
        }

        if (edgeColor.alpha > 0f) {
            // Top edge glow
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(edgeColor, Color.Transparent),
                    startY = 0f,
                    endY = edgeDepthY
                ),
                topLeft = Offset.Zero,
                size = Size(size.width, edgeDepthY)
            )
            // Bottom edge glow
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.Transparent, edgeColor),
                    startY = size.height - edgeDepthY,
                    endY = size.height
                ),
                topLeft = Offset(0f, size.height - edgeDepthY),
                size = Size(size.width, edgeDepthY)
            )
            // Left edge glow
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(edgeColor, Color.Transparent),
                    startX = 0f,
                    endX = edgeDepthX
                ),
                topLeft = Offset.Zero,
                size = Size(edgeDepthX, size.height)
            )
            // Right edge glow
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color.Transparent, edgeColor),
                    startX = size.width - edgeDepthX,
                    endX = size.width
                ),
                topLeft = Offset(size.width - edgeDepthX, 0f),
                size = Size(edgeDepthX, size.height)
            )
        }
    }
}

@Composable
fun VitalCriticalAlertBanner(
    warnings: VitalWarningState,
    hud: HudSnapshot,
    pulse: Float,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = warnings.anyCritical,
        enter = fadeIn(tween(180)),
        exit = fadeOut(tween(180)),
        modifier = modifier
    ) {
        val accent = when {
            warnings.healthCritical -> CrimsonAlert
            warnings.oxygenCritical -> CosmoCyan
            else -> SolarAmber
        }
        val o2Pct = (hud.oxygen * 100) / hud.maxOxygen.coerceAtLeast(1)
        val detail = buildList {
            if (warnings.healthCritical) add("HP ${hud.health}/${hud.maxHealth}")
            if (warnings.oxygenCritical) add("O₂ $o2Pct%")
            if (warnings.hungerCritical) add("FOOD ${hud.hunger}/20")
        }.joinToString("  •  ")

        Surface(
            color = SpaceVoid.copy(alpha = 0.88f),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .border(1.5.dp, accent.copy(alpha = (0.45f + 0.55f * pulse).coerceIn(0f, 1f)), RoundedCornerShape(10.dp))
                .testTag("hud_critical_warning_banner")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = "Critical Vital Warning",
                    tint = accent.copy(alpha = (0.55f + 0.45f * pulse).coerceIn(0f, 1f)),
                    modifier = Modifier.size(15.dp)
                )
                Column {
                    Text(
                        text = "CRITICAL: ${warnings.primaryAlertText ?: ""}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = accent
                    )
                    Text(
                        text = if (warnings.oxygenCritical) "$detail  •  Surface or equip Suit!" else detail,
                        fontSize = 9.sp,
                        color = TextPrimary
                    )
                }
            }
        }
    }
}

@Composable
fun VitalStatusBars(
    hud: HudSnapshot,
    isCreative: Boolean,
    warnings: VitalWarningState,
    pulse: Float,
    modifier: Modifier = Modifier
) {
    val trayBorderColor = when {
        warnings.healthCritical -> CrimsonAlert.copy(alpha = 0.45f + 0.55f * pulse)
        warnings.oxygenCritical -> CosmoCyan.copy(alpha = 0.45f + 0.55f * pulse)
        warnings.hungerCritical -> SolarAmber.copy(alpha = 0.45f + 0.55f * pulse)
        else -> SpaceBorder.copy(alpha = 0.85f)
    }

    val o2Percent = if (isCreative) 100 else ((hud.oxygen * 100) / hud.maxOxygen.coerceAtLeast(1)).coerceIn(0, 100)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(SpaceAbyss.copy(alpha = 0.78f), RoundedCornerShape(9.dp))
            .border(1.dp, trayBorderColor, RoundedCornerShape(9.dp))
            .padding(horizontal = 7.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        // Row 1: Armor Shields / Suit Air Status (left) + Oxygen Bubbles & Percentage (right)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!isCreative && hud.armorPoints > 0) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(1.dp),
                    modifier = Modifier.testTag("hud_armor_bar")
                ) {
                    val shieldCount = if (hud.armorPoints > 20) 15 else 10
                    for (i in 0 until shieldCount) {
                        val filled = hud.armorPoints >= (i + 1) * 2
                        val half = !filled && hud.armorPoints == i * 2 + 1
                        val overcharged = i >= 10 && (filled || half)
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = when {
                                overcharged && filled -> CosmoCyan
                                overcharged && half -> CosmoCyan.copy(alpha = 0.55f)
                                filled -> Color(0xFFD8DEE9)
                                half -> Color(0xFF7B88A1)
                                else -> Color(0xFF282E3A)
                            },
                            modifier = Modifier.size(if (shieldCount > 10) 8.5.dp else 10.dp)
                        )
                    }
                }
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    val statusColor = when {
                        isCreative -> CosmoCyan
                        warnings.oxygenCritical -> CrimsonAlert
                        hud.oxygenDraining -> SolarAmber
                        else -> EmeraldBio
                    }
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(statusColor, RoundedCornerShape(3.dp))
                    )
                    Text(
                        text = when {
                            isCreative -> "CREATIVE ∞"
                            warnings.oxygenCritical -> "O₂ CRITICAL"
                            hud.oxygenDraining -> "O₂ DRAINING"
                            else -> "O₂ NOMINAL"
                        },
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = statusColor
                    )
                }
            }

            // Oxygen Bubbles + Percentage
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                modifier = Modifier
                    .background(
                        if (warnings.oxygenCritical) CrimsonAlert.copy(alpha = 0.22f * pulse) else Color.Transparent,
                        RoundedCornerShape(5.dp)
                    )
                    .padding(horizontal = 3.dp, vertical = 1.dp)
                    .testTag("hud_oxygen_bar")
            ) {
                Text(
                    text = if (isCreative) "O₂ ∞" else "O₂ $o2Percent%",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (warnings.oxygenCritical) CrimsonAlert else CosmoCyan
                )
                Icon(
                    imageVector = Icons.Default.Air,
                    contentDescription = "Oxygen Level",
                    tint = if (warnings.oxygenCritical) CrimsonAlert else CosmoCyan,
                    modifier = Modifier.size(11.dp)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(1.5.dp)) {
                    val displayO2 = if (isCreative) 20 else kotlin.math.round((hud.oxygen.toFloat() / hud.maxOxygen.coerceAtLeast(1)) * 20f).toInt().coerceIn(0, 20)
                    for (i in 9 downTo 0) {
                        val threshold = (i + 1) * 2
                        val filled = displayO2 >= threshold
                        val half = !filled && displayO2 == threshold - 1
                        OxygenBubbleGlyph(
                            filled = filled,
                            half = half,
                            critical = warnings.oxygenCritical,
                            pulse = pulse
                        )
                    }
                }
            }
        }

        // Row 2: Health Hearts (left) + Hunger Drumsticks (right)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Health
            val displayHealth = if (isCreative) hud.maxHealth else hud.health
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                modifier = Modifier
                    .background(
                        if (warnings.healthCritical) CrimsonAlert.copy(alpha = 0.24f * pulse) else Color.Transparent,
                        RoundedCornerShape(5.dp)
                    )
                    .padding(horizontal = 3.dp, vertical = 1.dp)
                    .testTag("hud_health_bar")
            ) {
                val heartCount = (hud.maxHealth / 2).coerceIn(10, 20)
                val heartSpacing = if (heartCount > 14) 0.5.dp else 1.dp
                val heartSize = if (heartCount > 14) 8.5.dp else 11.dp
                Row(horizontalArrangement = Arrangement.spacedBy(heartSpacing)) {
                    for (i in 0 until heartCount) {
                        val threshold = (i + 1) * 2
                        val filled = displayHealth >= threshold
                        val half = !filled && displayHealth == threshold - 1
                        val overcharged = i >= 10 && (filled || half)
                        val heartAlpha = if (warnings.healthCritical && (filled || half)) {
                            (0.45f + 0.55f * pulse).coerceIn(0f, 1f)
                        } else 1f
                        Icon(
                            imageVector = if (filled || half) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = if (i == 0) "Health $displayHealth of ${hud.maxHealth}" else null,
                            tint = when {
                                overcharged && filled -> Color(0xFFFFB703).copy(alpha = heartAlpha)
                                overcharged && half -> Color(0xFFFFE082).copy(alpha = heartAlpha)
                                filled -> Color(0xFFE53935).copy(alpha = heartAlpha)
                                half -> Color(0xFFFF8A80).copy(alpha = heartAlpha)
                                else -> Color(0xFF424242)
                            },
                            modifier = Modifier.size(heartSize)
                        )
                    }
                }
                Text(
                    text = if (isCreative) "∞" else "${hud.health}/${hud.maxHealth}",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (warnings.healthCritical) CrimsonAlert else TextPrimary
                )
            }

            // Hunger
            val displayHunger = if (isCreative) 20 else hud.hunger
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                modifier = Modifier
                    .background(
                        if (warnings.hungerCritical) SolarAmber.copy(alpha = 0.22f * pulse) else Color.Transparent,
                        RoundedCornerShape(5.dp)
                    )
                    .padding(horizontal = 3.dp, vertical = 1.dp)
                    .testTag("hud_hunger_bar")
            ) {
                Text(
                    text = if (isCreative) "∞" else "${hud.hunger}/20",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (warnings.hungerCritical) SolarAmber else TextSecondary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                    for (i in 9 downTo 0) {
                        val threshold = (i + 1) * 2
                        val filled = displayHunger >= threshold
                        val half = !filled && displayHunger == threshold - 1
                        val hungerAlpha = if (warnings.hungerCritical && (filled || half)) {
                            (0.45f + 0.55f * pulse).coerceIn(0f, 1f)
                        } else 1f
                        Icon(
                            imageVector = Icons.Default.Restaurant,
                            contentDescription = if (i == 9) "Hunger $displayHunger of 20" else null,
                            tint = when {
                                filled -> (if (warnings.hungerCritical) SolarAmber else Color(0xFFC67C3B)).copy(alpha = hungerAlpha)
                                half -> Color(0xFFE0A96D).copy(alpha = hungerAlpha)
                                else -> Color(0xFF3E3E3E)
                            },
                            modifier = Modifier.size(11.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OxygenBubbleGlyph(
    filled: Boolean,
    half: Boolean,
    critical: Boolean,
    pulse: Float
) {
    Canvas(modifier = Modifier.size(10.dp)) {
        val radius = size.minDimension / 2f - 0.8f
        val center = Offset(size.width / 2f, size.height / 2f)
        val alphaFactor = if (critical) (0.45f + 0.55f * pulse).coerceIn(0f, 1f) else 1f
        val rimColor = when {
            critical && (filled || half) -> CrimsonAlert.copy(alpha = alphaFactor)
            filled || half -> Color(0xFF6CE5FF).copy(alpha = alphaFactor)
            else -> Color(0xFF324358)
        }

        if (filled) {
            drawCircle(
                color = (if (critical) Color(0xFF0096C7) else Color(0xFF00B4D8)).copy(alpha = 0.72f * alphaFactor),
                radius = radius,
                center = center
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.85f * alphaFactor),
                radius = radius * 0.28f,
                center = Offset(center.x - radius * 0.34f, center.y - radius * 0.34f)
            )
        } else if (half) {
            drawCircle(
                color = Color(0xFF00B4D8).copy(alpha = 0.35f * alphaFactor),
                radius = radius * 0.82f,
                center = center
            )
        }

        drawCircle(
            color = rimColor,
            radius = radius,
            center = center,
            style = Stroke(width = 1.2.dp.toPx())
        )
    }
}
