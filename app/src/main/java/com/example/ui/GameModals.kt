package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Backpack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.LayersClear
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.filled.Speed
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
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.ArmorSlot
import com.example.data.CommanderProfile
import com.example.data.CraftingRecipe
import com.example.data.GameCatalog
import com.example.data.GameMode
import com.example.data.InventorySlot
import com.example.data.ItemCategory
import com.example.data.UpgradeTrack
import com.example.data.themeAccent
import com.example.engine.GameSimulation
import com.example.engine.MobKind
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

@Composable
private fun SpaceModalShell(
    title: String,
    accent: Color = CosmoCyan,
    maxWidth: Dp = 660.dp,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(SpaceVoid.copy(alpha = 0.78f))
                .padding(10.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .widthIn(max = maxWidth)
                    .fillMaxWidth()
                    .heightIn(max = 680.dp)
                    .border(1.5.dp, accent.copy(alpha = 0.75f), RoundedCornerShape(18.dp)),
                shape = RoundedCornerShape(18.dp),
                color = SpaceAbyss
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(title, style = MaterialTheme.typography.titleLarge, color = accent, fontWeight = FontWeight.Bold)
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("modal_close_button")
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = TextPrimary)
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    content()
                }
            }
        }
    }
}

@Composable
private fun InventorySlotBox(
    slot: InventorySlot,
    selected: Boolean = false,
    placeholder: String = "",
    highlightColor: Color = Color.White,
    testTag: String = "",
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(if (selected) Color(0xFF444C5C) else Color(0xFF2A2E37))
            .border(
                width = if (selected) 2.dp else 1.5.dp,
                color = if (selected) Color.White else Color(0xFF4F5563),
                shape = RoundedCornerShape(2.dp)
            )
            .clickable(onClick = onClick)
            .let { if (testTag.isNotEmpty()) it.testTag(testTag) else it },
        contentAlignment = Alignment.Center
    ) {
        if (!slot.isEmpty) {
            MinecraftItemIcon(
                itemId = slot.itemId,
                contentDescription = GameCatalog.getItem(slot.itemId)?.name ?: slot.itemId,
                modifier = Modifier.size(28.dp)
            )
            if (slot.count > 1) {
                Text(
                    text = "${slot.count}",
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .background(Color.Black.copy(alpha = 0.65f), RoundedCornerShape(2.dp))
                        .padding(horizontal = 2.dp)
                )
            }
        } else if (placeholder.isNotEmpty()) {
            Text(
                text = placeholder,
                color = TextSecondary.copy(alpha = 0.6f),
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

private enum class InventoryFilter(val label: String) {
    ALL("All"),
    WEAPONS("Weapons"),
    THROWABLE("Throwable Items"),
    TOOLS("Tools"),
    BLOCKS("Blocks"),
    SPECIAL("Special Items"),
    GEAR_FOOD("Armor & Food")
}

private fun matchesInventoryFilter(itemId: String, filter: InventoryFilter): Boolean {
    if (filter == InventoryFilter.ALL) return true
    if (itemId.isBlank()) return false
    val item = GameCatalog.getItem(itemId) ?: return false
    val cat = item.category
    return when (filter) {
        InventoryFilter.ALL -> true
        InventoryFilter.WEAPONS -> cat == ItemCategory.WEAPON
        InventoryFilter.THROWABLE -> cat == ItemCategory.THROWABLE || item.isThrowable
        InventoryFilter.TOOLS -> cat == ItemCategory.TOOL
        InventoryFilter.BLOCKS -> cat == ItemCategory.BLOCK
        InventoryFilter.SPECIAL -> cat == ItemCategory.SPECIAL || cat == ItemCategory.TECH || cat == ItemCategory.SUIT
        InventoryFilter.GEAR_FOOD -> cat == ItemCategory.ARMOR || cat == ItemCategory.FOOD || cat == ItemCategory.MATERIAL
    }
}

@Composable
private fun ScrollableGridSlotCard(
    slot: InventorySlot,
    slotLabel: String,
    selected: Boolean,
    accent: Color = Color.White,
    testTag: String,
    onClick: () -> Unit
) {
    val item = if (slot.isEmpty) null else GameCatalog.getItem(slot.itemId)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(2.dp))
            .background(if (selected) Color(0xFF444C5C) else Color(0xFF2A2E37))
            .border(
                width = if (selected) 2.dp else 1.5.dp,
                color = if (selected) Color.White else Color(0xFF4F5563),
                shape = RoundedCornerShape(2.dp)
            )
            .clickable(onClick = onClick)
            .testTag(testTag)
            .padding(4.dp)
    ) {
        if (slot.isEmpty) {
            Text(
                text = slotLabel,
                fontSize = 9.sp,
                color = TextSecondary.copy(alpha = 0.4f),
                modifier = Modifier.align(Alignment.Center)
            )
        } else {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                MinecraftItemIcon(
                    itemId = slot.itemId,
                    contentDescription = item?.name ?: slot.itemId,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = item?.name ?: slot.itemId,
                    fontSize = 8.5.sp,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (slot.count > 1) {
                Text(
                    text = "${slot.count}",
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .background(Color.Black.copy(alpha = 0.7f), RoundedCornerShape(2.dp))
                        .padding(horizontal = 3.dp, vertical = 1.dp)
                )
            }
        }
    }
}

@Composable
private fun PlayerInventoryGrid36(
    slots: List<InventorySlot>,
    selectedIndex: Int?,
    onSlotTap: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("BACKPACK (SCROLLABLE) & HOTBAR", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 58.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .background(SpacePanel.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                .border(1.dp, SpaceBorder, RoundedCornerShape(10.dp))
                .padding(6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items((9 until CommanderProfile.TOTAL_SLOTS).toList(), key = { it }) { idx ->
                val s = slots.getOrElse(idx) { InventorySlot() }
                ScrollableGridSlotCard(
                    slot = s,
                    slotLabel = "#${idx - 8}",
                    selected = selectedIndex == idx,
                    testTag = "inv_slot_$idx",
                    onClick = { onSlotTap(idx) }
                )
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .background(SpacePanel.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                .padding(horizontal = 6.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally)
        ) {
            for (col in 0 until 9) {
                val s = slots.getOrElse(col) { InventorySlot() }
                InventorySlotBox(
                    slot = s,
                    selected = selectedIndex == col,
                    highlightColor = SolarAmber,
                    testTag = "inv_hotbar_$col",
                    onClick = { onSlotTap(col) }
                )
            }
        }
    }
}

@Composable
fun InventoryModal(
    profile: CommanderProfile,
    onSwapSlots: (Int, Int) -> Unit,
    onConsolidate: () -> Unit,
    onMoveToHotbar: (Int) -> Unit,
    onSplitSlot: (Int) -> Unit,
    onDiscardSlot: (Int, Boolean) -> Unit,
    onEquipArmorFromSlot: (Int) -> Unit,
    onUnequipArmor: (ArmorSlot) -> Unit,
    onEquipSuit: (String) -> Unit,
    onMatchGrid: (List<String>, Int) -> CraftingRecipe?,
    onCraftFromGrid: (List<String>, Int) -> Boolean,
    onGiveCreativeItem: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val isCreative = profile.gameMode == GameMode.CREATIVE.name
    var activeTab by remember { mutableIntStateOf(0) }
    var selectedSlot by remember { mutableStateOf<Int?>(null) }
    var activeFilter by remember { mutableStateOf(InventoryFilter.ALL) }
    val craftGrid = remember { mutableStateListOf("", "", "", "") }

    val matchedRecipe = onMatchGrid(craftGrid.toList(), 2)
    val selectedSlotData = selectedSlot?.let { profile.slots.getOrNull(it) }?.takeIf { !it.isEmpty }
    val selectedItem = selectedSlotData?.let { GameCatalog.getItem(it.itemId) }
    val filteredBackpackIndices = remember(profile.slots, activeFilter) {
        (9 until CommanderProfile.TOTAL_SLOTS).filter { idx ->
            val s = profile.slots.getOrElse(idx) { InventorySlot() }
            if (activeFilter == InventoryFilter.ALL) true else matchesInventoryFilter(s.itemId, activeFilter)
        }
    }

    SpaceModalShell(
        title = "PERSISTENT INVENTORY & GEAR",
        accent = CosmoCyan,
        maxWidth = 820.dp,
        onDismiss = onDismiss
    ) {
        if (isCreative) {
            TabRow(
                selectedTabIndex = activeTab,
                containerColor = SpacePanel,
                contentColor = CosmoCyan
            ) {
                Tab(selected = activeTab == 0, onClick = { activeTab = 0 }, text = { Text("Inventory & Craft") })
                Tab(selected = activeTab == 1, onClick = { activeTab = 1 }, text = { Text("Creative Catalog") })
            }
            Spacer(Modifier.height(8.dp))
        }

        if (activeTab == 1 && isCreative) {
            var creativeFilter by remember { mutableStateOf(InventoryFilter.ALL) }
            val filteredCatalogItems = remember(creativeFilter) {
                GameCatalog.items.filter { item -> matchesInventoryFilter(item.id, creativeFilter) }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                InventoryFilter.entries.forEach { filter ->
                    FilterChip(
                        selected = creativeFilter == filter,
                        onClick = { creativeFilter = filter },
                        label = { Text(filter.label, style = MaterialTheme.typography.labelSmall) },
                        modifier = Modifier.testTag("creative_filter_${filter.name.lowercase()}")
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 156.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 200.dp, max = 385.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredCatalogItems, key = { it.id }) { item ->
                    val subtitle = when {
                        item.usesAmmo -> "${item.category.name} • DMG ${item.attackDamage} • ${item.magazineSize} Clip"
                        item.isThrowable -> "THROWABLE • DMG ${item.attackDamage}"
                        item.category == ItemCategory.WEAPON -> "WEAPON • DMG ${item.attackDamage}"
                        else -> item.category.name
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(SpacePanel, RoundedCornerShape(10.dp))
                            .border(1.dp, SpaceBorder, RoundedCornerShape(10.dp))
                            .clickable { onGiveCreativeItem(item.id) }
                            .minimumInteractiveComponentSize()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            MinecraftItemIcon(item.id, item.name, Modifier.size(26.dp))
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(item.name, style = MaterialTheme.typography.titleSmall, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        Text("+ GET", style = MaterialTheme.typography.labelMedium, color = CosmoCyan)
                    }
                }
            }
        } else {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val isWide = maxWidth >= 560.dp

                val gearAndPocketCraftPane: @Composable (Modifier) -> Unit = { mod ->
                    Column(modifier = mod, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        // Armor Slots + 2x2 Pocket Crafting
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(SpacePanel, RoundedCornerShape(12.dp))
                                .border(1.dp, SpaceBorder, RoundedCornerShape(12.dp))
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("ARMOR (${profile.totalArmorPoints()}/30)", style = MaterialTheme.typography.labelSmall, color = CosmoCyan)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                val armorPairs = listOf(
                                    Triple(ArmorSlot.HELMET, profile.helmetId, "HLM"),
                                    Triple(ArmorSlot.CHESTPLATE, profile.chestplateId, "CHT"),
                                    Triple(ArmorSlot.LEGGINGS, profile.leggingsId, "LEG"),
                                    Triple(ArmorSlot.BOOTS, profile.bootsId, "BOT")
                                )
                                armorPairs.forEach { (slotType, id, label) ->
                                    InventorySlotBox(
                                        slot = if (id.isBlank()) InventorySlot() else InventorySlot(id, 1),
                                        placeholder = label,
                                        highlightColor = EmeraldBio,
                                        onClick = {
                                            val sel = selectedSlot
                                            if (sel != null && selectedItem?.armorSlot == slotType) {
                                                onEquipArmorFromSlot(sel)
                                                selectedSlot = null
                                            } else if (id.isNotBlank()) {
                                                onUnequipArmor(slotType)
                                            }
                                        }
                                    )
                                }
                            }

                            Text("POCKET CRAFTING (2x2)", style = MaterialTheme.typography.labelSmall, color = CosmoViolet)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    for (r in 0 until 2) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            for (c in 0 until 2) {
                                                val cellIdx = r * 2 + c
                                                val cellId = craftGrid[cellIdx]
                                                InventorySlotBox(
                                                    slot = if (cellId.isBlank()) InventorySlot() else InventorySlot(cellId, 1),
                                                    onClick = {
                                                        if (cellId.isNotBlank()) {
                                                            craftGrid[cellIdx] = ""
                                                        } else if (selectedItem != null) {
                                                            val used = craftGrid.count { it == selectedItem.id }
                                                            if (isCreative || profile.countItem(selectedItem.id) > used) {
                                                                craftGrid[cellIdx] = selectedItem.id
                                                            }
                                                        }
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(18.dp))
                                InventorySlotBox(
                                    slot = if (matchedRecipe != null) InventorySlot(matchedRecipe.resultItemId, matchedRecipe.resultCount) else InventorySlot(),
                                    selected = matchedRecipe != null,
                                    highlightColor = EmeraldBio,
                                    onClick = {
                                        if (matchedRecipe != null && onCraftFromGrid(craftGrid.toList(), 2)) {
                                            trimCraftGridAfterCraft(craftGrid, matchedRecipe, profile, isCreative)
                                        }
                                    }
                                )
                            }
                        }

                        // 2x2 Quick-Craft Pills
                        val pocketCraftables = remember(profile.slots, isCreative) {
                            GameCatalog.recipes.filter { r ->
                                r.gridSize <= 2 && (isCreative || r.ingredients.all { (id, req) -> profile.countItem(id) >= req })
                            }
                        }
                        if (pocketCraftables.isNotEmpty()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("QUICK:", style = MaterialTheme.typography.labelSmall, color = EmeraldBio)
                                pocketCraftables.forEach { recipe ->
                                    val item = GameCatalog.getItem(recipe.resultItemId)
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = SpacePanel,
                                        modifier = Modifier
                                            .border(1.dp, EmeraldBio.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                                            .clickable { fillGridFromRecipe(recipe, craftGrid, 2) }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            MinecraftItemIcon(recipe.resultItemId, item?.name, Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(
                                                "${item?.name ?: recipe.resultItemId} x${recipe.resultCount}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextPrimary
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Space Suits bar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("SUIT:", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            GameCatalog.suits.forEach { suit ->
                                val unlocked = isCreative || suit.id == "suit_basic" || suit.id == profile.equippedSuitId || profile.countItem(suit.id) > 0
                                if (unlocked) {
                                    FilterChip(
                                        selected = profile.equippedSuitId == suit.id,
                                        onClick = { onEquipSuit(suit.id) },
                                        label = { Text(suit.name, style = MaterialTheme.typography.labelSmall) }
                                    )
                                }
                            }
                        }
                    }
                }

                val storageGridPane: @Composable (Modifier) -> Unit = { mod ->
                    Column(modifier = mod, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        // Storage Telemetry + Sort/Stack CTA
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Default.CloudDone, contentDescription = "Persistent Save", tint = EmeraldBio, modifier = Modifier.size(15.dp))
                                Text(
                                    text = "${profile.usedSlotCount()}/36 SLOTS • ${profile.totalStoredItemCount()} ITEMS",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldBio,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    onConsolidate()
                                    selectedSlot = null
                                },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                modifier = Modifier
                                    .height(32.dp)
                                    .testTag("inv_sort_button")
                            ) {
                                Icon(Icons.Default.Sort, contentDescription = null, tint = CosmoCyan, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("SORT & STACK", fontSize = 10.sp, color = CosmoCyan, fontWeight = FontWeight.Bold)
                            }
                        }

                        // Category Filter Chips (Weapons, Throwable Items, Tools, Blocks, Special Items, Armor & Food)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            InventoryFilter.entries.forEach { filter ->
                                FilterChip(
                                    selected = activeFilter == filter,
                                    onClick = { activeFilter = filter },
                                    label = { Text(filter.label, style = MaterialTheme.typography.labelSmall) },
                                    modifier = Modifier.testTag("inv_filter_${filter.name.lowercase()}")
                                )
                            }
                        }

                        // Scrollable Backpack Grid (27 persistent slots)
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 62.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 148.dp, max = 235.dp)
                                .background(SpacePanel.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                                .border(1.dp, SpaceBorder, RoundedCornerShape(12.dp))
                                .padding(8.dp)
                                .testTag("inventory_scrollable_grid"),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (filteredBackpackIndices.isEmpty()) {
                                item {
                                    Text(
                                        text = "No ${activeFilter.label.lowercase()} stored in backpack.",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary,
                                        modifier = Modifier.padding(8.dp)
                                    )
                                }
                            } else {
                                items(filteredBackpackIndices, key = { it }) { idx ->
                                    val s = profile.slots.getOrElse(idx) { InventorySlot() }
                                    ScrollableGridSlotCard(
                                        slot = s,
                                        slotLabel = "#${idx - 8}",
                                        selected = selectedSlot == idx,
                                        accent = CosmoCyan,
                                        testTag = "inv_slot_$idx",
                                        onClick = {
                                            val prev = selectedSlot
                                            if (prev == null) {
                                                if (!s.isEmpty) selectedSlot = idx
                                            } else if (prev == idx) {
                                                selectedSlot = null
                                            } else {
                                                onSwapSlots(prev, idx)
                                                selectedSlot = null
                                            }
                                        }
                                    )
                                }
                            }
                        }

                        // Selected Item Inspector & Quick Actions
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = SpacePanel.copy(alpha = 0.78f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, if (selectedItem != null) CosmoCyan.copy(alpha = 0.6f) else SpaceBorder, RoundedCornerShape(10.dp))
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                val inspectorText = when {
                                    selectedItem == null || selectedSlotData == null ->
                                        "Tap any item to inspect, split, equip, or tap another slot to move/stack."
                                    selectedItem.usesAmmo -> {
                                        val ammoName = GameCatalog.getItem(selectedItem.ammoItemId)?.name ?: selectedItem.ammoItemId
                                        "${selectedItem.name} • Blaster DMG ${selectedItem.attackDamage} • Clip ${selectedItem.magazineSize} ($ammoName)"
                                    }
                                    selectedItem.isThrowable ->
                                        "${selectedItem.name} ×${selectedSlotData.count} • Throwable DMG ${selectedItem.attackDamage} • ${if (selectedItem.throwBreaksOnSettle) "Bounce & Shatter Stun" else "Bounce & Knockback"}"
                                    selectedItem.category == ItemCategory.WEAPON ->
                                        "${selectedItem.name} • Melee DMG ${selectedItem.attackDamage} + Arcade Knockback"
                                    selectedItem.id == "MED_SPRAY" ->
                                        "${selectedItem.name} ×${selectedSlotData.count} • Special Heal (+10 HP, +4 Hunger)"
                                    else ->
                                        "${selectedItem.name} ×${selectedSlotData.count} • ${selectedItem.category.name}"
                                }
                                Text(
                                    text = inspectorText,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selectedItem != null) CosmoCyan else TextSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (selectedItem != null && selectedSlot != null && selectedSlotData != null) {
                                    val curIdx = selectedSlot!!
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        if (selectedItem.armorSlot != null) {
                                            Button(
                                                onClick = {
                                                    onEquipArmorFromSlot(curIdx)
                                                    selectedSlot = null
                                                },
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                                modifier = Modifier.height(30.dp),
                                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldBio, contentColor = SpaceVoid)
                                            ) {
                                                Text("EQUIP", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                        if (curIdx >= CommanderProfile.HOTBAR_SLOTS) {
                                            OutlinedButton(
                                                onClick = {
                                                    onMoveToHotbar(curIdx)
                                                    selectedSlot = null
                                                },
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                                modifier = Modifier
                                                    .height(30.dp)
                                                    .testTag("inv_to_hotbar_button")
                                            ) {
                                                Text("TO HOTBAR", fontSize = 10.sp, color = SolarAmber, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                        if (selectedSlotData.count >= 2) {
                                            OutlinedButton(
                                                onClick = {
                                                    onSplitSlot(curIdx)
                                                    selectedSlot = null
                                                },
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                                modifier = Modifier
                                                    .height(30.dp)
                                                    .testTag("inv_split_button")
                                            ) {
                                                Text("SPLIT ½", fontSize = 10.sp, color = CosmoCyan)
                                            }
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                onDiscardSlot(curIdx, false)
                                                if (selectedSlotData.count <= 1) selectedSlot = null
                                            },
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                            modifier = Modifier
                                                .height(30.dp)
                                                .testTag("inv_drop_one_button")
                                        ) {
                                            Text("DROP 1", fontSize = 10.sp, color = TextPrimary)
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                onDiscardSlot(curIdx, true)
                                                selectedSlot = null
                                            },
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                            modifier = Modifier
                                                .height(30.dp)
                                                .testTag("inv_clear_slot_button")
                                        ) {
                                            Icon(Icons.Default.DeleteOutline, contentDescription = null, tint = CrimsonAlert, modifier = Modifier.size(13.dp))
                                            Spacer(Modifier.width(3.dp))
                                            Text("CLEAR", fontSize = 10.sp, color = CrimsonAlert)
                                        }
                                    }
                                }
                            }
                        }

                        // Pinned 9-Slot Hotbar Strip
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .background(SpacePanel.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
                                .border(1.dp, SolarAmber.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                                .padding(horizontal = 8.dp, vertical = 5.dp),
                            horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("HOTBAR:", style = MaterialTheme.typography.labelSmall, color = SolarAmber, fontWeight = FontWeight.Bold)
                            for (col in 0 until 9) {
                                val s = profile.slots.getOrElse(col) { InventorySlot() }
                                InventorySlotBox(
                                    slot = s,
                                    selected = selectedSlot == col,
                                    highlightColor = SolarAmber,
                                    testTag = "inv_hotbar_$col",
                                    onClick = {
                                        val prev = selectedSlot
                                        if (prev == null) {
                                            if (!s.isEmpty) selectedSlot = col
                                        } else if (prev == col) {
                                            selectedSlot = null
                                        } else {
                                            onSwapSlots(prev, col)
                                            selectedSlot = null
                                        }
                                    }
                                )
                            }
                        }
                    }
                }

                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        gearAndPocketCraftPane(
                            Modifier
                                .weight(0.88f)
                                .verticalScroll(rememberScrollState())
                        )
                        storageGridPane(Modifier.weight(1.32f))
                    }
                } else {
                    Column(
                        modifier = Modifier.verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        gearAndPocketCraftPane(Modifier.fillMaxWidth())
                        storageGridPane(Modifier.fillMaxWidth())
                    }
                }
            }
        }
    }
}

@Composable
fun CraftingTableModal(
    profile: CommanderProfile,
    onMatchGrid: (List<String>, Int) -> CraftingRecipe?,
    onCraftFromGrid: (List<String>, Int) -> Boolean,
    onCraftRecipe: (CraftingRecipe) -> Unit,
    onDismiss: () -> Unit
) {
    val isCreative = profile.gameMode == GameMode.CREATIVE.name
    var activeTab by remember { mutableIntStateOf(0) }
    var filterCat by remember { mutableStateOf<ItemCategory?>(null) }
    var craftableOnly by remember { mutableStateOf(false) }
    var selectedGridCell by remember { mutableStateOf<Int?>(null) }
    val craftGrid3x3 = remember { mutableStateListOf("", "", "", "", "", "", "", "", "") }
    val matched = onMatchGrid(craftGrid3x3.toList(), 3)
    val matchedItem = matched?.let { GameCatalog.getItem(it.resultItemId) }

    val recipes = remember(filterCat, craftableOnly, profile.slots, isCreative) {
        GameCatalog.recipes.filter { r ->
            val catOk = filterCat == null || r.category == filterCat
            val canCraft = isCreative || r.ingredients.all { (id, req) -> profile.countItem(id) >= req }
            catOk && (!craftableOnly || canCraft)
        }
    }

    val resourceEntries = remember(profile.slots) {
        profile.allItemCounts().entries.mapNotNull { (id, qty) ->
            val item = GameCatalog.getItem(id) ?: return@mapNotNull null
            Triple(id, item, qty)
        }
    }

    SpaceModalShell(
        title = "WORKBENCH & CRAFTING",
        accent = CosmoViolet,
        maxWidth = 780.dp,
        onDismiss = onDismiss
    ) {
        TabRow(
            selectedTabIndex = activeTab,
            containerColor = SpacePanel,
            contentColor = CosmoViolet
        ) {
            Tab(selected = activeTab == 0, onClick = { activeTab = 0 }, text = { Text("3x3 Workbench") })
            Tab(selected = activeTab == 1, onClick = { activeTab = 1 }, text = { Text("Recipe Book (${recipes.size})") })
        }
        Spacer(Modifier.height(8.dp))

        if (activeTab == 0) {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val isWide = maxWidth >= 520.dp
                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        // Left Pane: 3x3 Crafting Grid + Output + Matched Action
                        WorkbenchGridPane(
                            profile = profile,
                            isCreative = isCreative,
                            craftGrid3x3 = craftGrid3x3,
                            selectedGridCell = selectedGridCell,
                            onSelectGridCell = { selectedGridCell = it },
                            matched = matched,
                            matchedItemName = matchedItem?.name,
                            matchedItemDesc = matchedItem?.description,
                            onCraftFromGrid = onCraftFromGrid,
                            modifier = Modifier
                                .weight(0.95f)
                                .verticalScroll(rememberScrollState())
                        )

                        // Right Pane: Collected Resources + Quick-Load Recipes
                        WorkbenchResourcesPane(
                            profile = profile,
                            isCreative = isCreative,
                            resourceEntries = resourceEntries,
                            craftGrid3x3 = craftGrid3x3,
                            selectedGridCell = selectedGridCell,
                            onPlaceResource = { itemId ->
                                val used = craftGrid3x3.count { it == itemId }
                                if (isCreative || profile.countItem(itemId) > used) {
                                    val target = selectedGridCell?.takeIf { craftGrid3x3[it].isBlank() }
                                        ?: craftGrid3x3.indexOfFirst { it.isBlank() }
                                    if (target in 0..8) {
                                        craftGrid3x3[target] = itemId
                                        selectedGridCell = null
                                    }
                                }
                            },
                            modifier = Modifier
                                .weight(1.05f)
                                .verticalScroll(rememberScrollState())
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier.verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        WorkbenchGridPane(
                            profile = profile,
                            isCreative = isCreative,
                            craftGrid3x3 = craftGrid3x3,
                            selectedGridCell = selectedGridCell,
                            onSelectGridCell = { selectedGridCell = it },
                            matched = matched,
                            matchedItemName = matchedItem?.name,
                            matchedItemDesc = matchedItem?.description,
                            onCraftFromGrid = onCraftFromGrid
                        )
                        WorkbenchResourcesPane(
                            profile = profile,
                            isCreative = isCreative,
                            resourceEntries = resourceEntries,
                            craftGrid3x3 = craftGrid3x3,
                            selectedGridCell = selectedGridCell,
                            onPlaceResource = { itemId ->
                                val used = craftGrid3x3.count { it == itemId }
                                if (isCreative || profile.countItem(itemId) > used) {
                                    val target = selectedGridCell?.takeIf { craftGrid3x3[it].isBlank() }
                                        ?: craftGrid3x3.indexOfFirst { it.isBlank() }
                                    if (target in 0..8) {
                                        craftGrid3x3[target] = itemId
                                        selectedGridCell = null
                                    }
                                }
                            }
                        )
                    }
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = craftableOnly,
                    onClick = { craftableOnly = !craftableOnly },
                    label = { Text("Craftable", style = MaterialTheme.typography.labelSmall) }
                )
                listOf(
                    null to "All",
                    ItemCategory.TOOL to "Tools",
                    ItemCategory.WEAPON to "Weapons",
                    ItemCategory.ARMOR to "Armor",
                    ItemCategory.SUIT to "Suits",
                    ItemCategory.FOOD to "Food",
                    ItemCategory.BLOCK to "Blocks",
                    ItemCategory.TECH to "Tech & Redstone"
                ).forEach { (cat, label) ->
                    FilterChip(
                        selected = filterCat == cat,
                        onClick = { filterCat = cat },
                        label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            if (recipes.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "No matching craftable recipes yet. Mine wood, stone, or ores to unlock gear!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(recipes, key = { it.id }) { recipe ->
                        val resultItem = GameCatalog.getItem(recipe.resultItemId)
                        val canCraft = isCreative || recipe.ingredients.all { (id, req) ->
                            profile.countItem(id) >= req
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SpacePanel,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, if (canCraft) CosmoCyan.copy(alpha = 0.75f) else SpaceBorder, RoundedCornerShape(12.dp))
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Mini 3x3 pattern blueprint preview
                                MiniPatternPreview(recipe = recipe)
                                Spacer(Modifier.width(10.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        MinecraftItemIcon(recipe.resultItemId, resultItem?.name, Modifier.size(24.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            "${resultItem?.name ?: recipe.resultItemId} x${recipe.resultCount}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = TextPrimary
                                        )
                                    }
                                    Text(
                                        resultItem?.description ?: "",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Row(
                                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        recipe.ingredients.forEach { (ingId, req) ->
                                            val have = if (isCreative) req.toLong() else profile.countItem(ingId)
                                            val ingName = GameCatalog.getItem(ingId)?.name ?: ingId
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                MinecraftItemIcon(ingId, ingName, Modifier.size(14.dp))
                                                Spacer(Modifier.width(3.dp))
                                                Text(
                                                    text = "$ingName $have/$req",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (have >= req) EmeraldBio else CrimsonAlert
                                                )
                                            }
                                        }
                                    }
                                }

                                Spacer(Modifier.width(8.dp))
                                Column(
                                    horizontalAlignment = Alignment.End,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Button(
                                        onClick = { onCraftRecipe(recipe) },
                                        enabled = canCraft,
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("craft_${recipe.id}"),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = CosmoViolet, contentColor = TextPrimary)
                                    ) {
                                        Text("CRAFT", fontWeight = FontWeight.Bold)
                                    }
                                    if (canCraft) {
                                        OutlinedButton(
                                            onClick = {
                                                fillGridFromRecipe(recipe, craftGrid3x3, 3)
                                                activeTab = 0
                                            },
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                            modifier = Modifier.height(30.dp)
                                        ) {
                                            Text("LOAD GRID", fontSize = 10.sp, color = CosmoCyan)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WorkbenchGridPane(
    profile: CommanderProfile,
    isCreative: Boolean,
    craftGrid3x3: MutableList<String>,
    selectedGridCell: Int?,
    onSelectGridCell: (Int?) -> Unit,
    matched: CraftingRecipe?,
    matchedItemName: String?,
    matchedItemDesc: String?,
    onCraftFromGrid: (List<String>, Int) -> Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(SpacePanel, RoundedCornerShape(12.dp))
            .border(1.dp, SpaceBorder, RoundedCornerShape(12.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("COMBINE RESOURCES (3x3)", style = MaterialTheme.typography.labelSmall, color = CosmoViolet)
            Text(
                text = "CLEAR",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                modifier = Modifier
                    .clickable {
                        for (i in 0 until 9) craftGrid3x3[i] = ""
                        onSelectGridCell(null)
                    }
                    .padding(4.dp)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                for (r in 0 until 3) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        for (c in 0 until 3) {
                            val idx = r * 3 + c
                            val cellId = craftGrid3x3[idx]
                            InventorySlotBox(
                                slot = if (cellId.isBlank()) InventorySlot() else InventorySlot(cellId, 1),
                                selected = selectedGridCell == idx,
                                highlightColor = CosmoViolet,
                                testTag = "workbench_cell_$idx",
                                onClick = {
                                    if (cellId.isNotBlank()) {
                                        craftGrid3x3[idx] = ""
                                    } else {
                                        onSelectGridCell(if (selectedGridCell == idx) null else idx)
                                    }
                                }
                            )
                        }
                    }
                }
            }

            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = TextPrimary)

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                InventorySlotBox(
                    slot = if (matched != null) InventorySlot(matched.resultItemId, matched.resultCount) else InventorySlot(),
                    selected = matched != null,
                    highlightColor = EmeraldBio,
                    testTag = "workbench_output_slot",
                    onClick = {
                        if (matched != null && onCraftFromGrid(craftGrid3x3.toList(), 3)) {
                            trimCraftGridAfterCraft(craftGrid3x3, matched, profile, isCreative)
                        }
                    }
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (matched != null) "OUTPUT" else "EMPTY",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (matched != null) EmeraldBio else TextSecondary
                )
            }
        }

        // Result Preview + Craft CTA
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = SpaceVoid.copy(alpha = 0.65f),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, if (matched != null) EmeraldBio.copy(alpha = 0.6f) else SpaceBorder, RoundedCornerShape(10.dp))
        ) {
            Row(
                modifier = Modifier.padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (matched != null) "${matchedItemName ?: matched.resultItemId} x${matched.resultCount}" else "Place resources in the 3x3 grid",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (matched != null) TextPrimary else TextSecondary
                    )
                    if (matchedItemDesc != null) {
                        Text(matchedItemDesc, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                }
                Button(
                    onClick = {
                        if (matched != null && onCraftFromGrid(craftGrid3x3.toList(), 3)) {
                            trimCraftGridAfterCraft(craftGrid3x3, matched, profile, isCreative)
                        }
                    },
                    enabled = matched != null,
                    modifier = Modifier.minimumInteractiveComponentSize().testTag("workbench_craft_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldBio, contentColor = SpaceVoid)
                ) {
                    Text("CRAFT", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun WorkbenchResourcesPane(
    profile: CommanderProfile,
    isCreative: Boolean,
    resourceEntries: List<Triple<String, com.example.data.GameItem, Long>>,
    craftGrid3x3: MutableList<String>,
    selectedGridCell: Int?,
    onPlaceResource: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val quickGear = remember(profile.slots, isCreative) {
        GameCatalog.recipes.filter { r ->
            (r.category == ItemCategory.TOOL || r.category == ItemCategory.WEAPON || r.category == ItemCategory.ARMOR || r.category == ItemCategory.BLOCK) &&
                (isCreative || r.ingredients.all { (id, req) -> profile.countItem(id) >= req })
        }.take(6)
    }

    Column(
        modifier = modifier
            .background(SpacePanel, RoundedCornerShape(12.dp))
            .border(1.dp, SpaceBorder, RoundedCornerShape(12.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (quickGear.isNotEmpty()) {
            Text("AUTO-FILL READY RECIPES", style = MaterialTheme.typography.labelSmall, color = EmeraldBio)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                quickGear.forEach { r ->
                    val item = GameCatalog.getItem(r.resultItemId)
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = SpaceVoid.copy(alpha = 0.7f),
                        modifier = Modifier
                            .border(1.dp, CosmoCyan.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                            .clickable { fillGridFromRecipe(r, craftGrid3x3, 3) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MinecraftItemIcon(r.resultItemId, item?.name, Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(item?.name ?: r.resultItemId, style = MaterialTheme.typography.labelSmall, color = TextPrimary)
                        }
                    }
                }
            }
        }

        Text(
            text = if (selectedGridCell != null) "TAP RESOURCE TO PLACE IN CELL ${selectedGridCell + 1}"
            else "COLLECTED RESOURCES (TAP TO PLACE IN GRID)",
            style = MaterialTheme.typography.labelSmall,
            color = CosmoCyan
        )

        if (resourceEntries.isEmpty() && !isCreative) {
            Text(
                "No collected resources yet. Chop trees or mine stone & ores in the world!",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        } else {
            val displayItems = if (isCreative) {
                listOf(
                    "OAK_LOG", "OAK_PLANKS", "STICK", "COBBLESTONE", "IRON_INGOT", "GOLD_INGOT",
                    "DIAMOND", "REDSTONE", "TITANIUM_ORE", "SOLAR_CORE", "HELIUM_CRYSTAL",
                    "LAPIS", "COAL", "LEATHER", "GUNPOWDER", "SAND", "STRING", "OBSIDIAN",
                    "GLOWSTONE", "TROPHY_BLOCK"
                ).mapNotNull { id -> GameCatalog.getItem(id)?.let { Triple(id, it, 64L) } }
            } else {
                resourceEntries
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                displayItems.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        pair.forEach { (id, item, qty) ->
                            val used = craftGrid3x3.count { it == id }
                            val avail = (qty - used).coerceAtLeast(0L)
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(SpaceVoid.copy(alpha = 0.65f))
                                    .border(1.dp, if (avail > 0) SpaceBorder else CrimsonAlert.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                    .clickable(enabled = avail > 0 || isCreative) { onPlaceResource(id) }
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    MinecraftItemIcon(id, item.name, Modifier.size(20.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = item.name,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = if (isCreative) "∞" else "$avail",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (avail > 0) SolarAmber else CrimsonAlert,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniPatternPreview(recipe: CraftingRecipe) {
    val cells = remember(recipe.id) {
        val list = MutableList(9) { "" }
        fillGridFromRecipe(recipe, list, 3)
        list
    }
    Column(
        modifier = Modifier
            .background(SpaceVoid.copy(alpha = 0.7f), RoundedCornerShape(6.dp))
            .border(1.dp, SpaceBorder, RoundedCornerShape(6.dp))
            .padding(3.dp),
        verticalArrangement = Arrangement.spacedBy(1.dp)
    ) {
        for (r in 0 until 3) {
            Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                for (c in 0 until 3) {
                    val id = cells[r * 3 + c]
                    Box(
                        modifier = Modifier
                            .size(13.dp)
                            .background(Color(0xFF1A202E), RoundedCornerShape(2.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (id.isNotBlank()) {
                            MinecraftItemIcon(id, null, Modifier.size(11.dp))
                        }
                    }
                }
            }
        }
    }
}

private fun fillGridFromRecipe(recipe: CraftingRecipe, grid: MutableList<String>, size: Int) {
    for (i in grid.indices) grid[i] = ""
    if (recipe.pattern.isNotEmpty()) {
        for (r in recipe.pattern.indices) {
            if (r >= size) break
            val rowStr = recipe.pattern[r]
            for (c in rowStr.indices) {
                if (c >= size) break
                val ch = rowStr[c]
                if (ch != ' ') {
                    grid[r * size + c] = recipe.patternKey[ch] ?: ""
                }
            }
        }
    } else {
        var idx = 0
        for ((ingId, req) in recipe.ingredients) {
            repeat(req) {
                if (idx < size * size) {
                    grid[idx++] = ingId
                }
            }
        }
    }
}

private fun trimCraftGridAfterCraft(
    grid: MutableList<String>,
    recipe: CraftingRecipe,
    profile: CommanderProfile,
    isCreative: Boolean
) {
    if (isCreative) return
    val remaining = HashMap<String, Long>()
    for (id in grid) {
        if (id.isNotBlank() && !remaining.containsKey(id)) {
            val usedInRecipe = recipe.ingredients[id] ?: 0
            remaining[id] = (profile.countItem(id) - usedInRecipe).coerceAtLeast(0L)
        }
    }
    for (i in grid.indices) {
        val id = grid[i]
        if (id.isBlank()) continue
        val avail = remaining[id] ?: 0L
        if (avail > 0L) {
            remaining[id] = avail - 1L
        } else {
            grid[i] = ""
        }
    }
}

@Composable
fun FurnaceModal(
    profile: CommanderProfile,
    onLoadInput: (Int) -> Unit,
    onLoadFuel: (Int) -> Unit,
    onClearInput: () -> Unit,
    onClearFuel: () -> Unit,
    onCollectOutput: () -> Unit,
    onSmelt: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    SpaceModalShell(title = "FURNACE SMELTING", accent = SolarAmber, onDismiss = onDismiss) {
        Column(
            modifier = Modifier.verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SpacePanel, RoundedCornerShape(12.dp))
                    .border(1.dp, SolarAmber.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("INPUT", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    InventorySlotBox(slot = profile.furnaceInput, placeholder = "ORE", onClick = onClearInput)
                    Icon(Icons.Default.LocalFireDepartment, contentDescription = null, tint = SolarAmber, modifier = Modifier.size(20.dp))
                    InventorySlotBox(slot = profile.furnaceFuel, placeholder = "FUEL", onClick = onClearFuel)
                    Text("FUEL", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Button(
                        onClick = { onSmelt(false) },
                        colors = ButtonDefaults.buttonColors(containerColor = SolarAmber, contentColor = SpaceVoid)
                    ) {
                        Text("SMELT x1", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(onClick = { onSmelt(true) }) {
                        Text("SMELT ALL", color = SolarAmber)
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("OUTPUT", style = MaterialTheme.typography.labelSmall, color = EmeraldBio)
                    InventorySlotBox(
                        slot = profile.furnaceOutput,
                        selected = !profile.furnaceOutput.isEmpty,
                        highlightColor = EmeraldBio,
                        placeholder = "OUT",
                        onClick = onCollectOutput
                    )
                    if (!profile.furnaceOutput.isEmpty) {
                        Text("TAP TO TAKE", style = MaterialTheme.typography.labelSmall, color = EmeraldBio)
                    }
                }
            }

            Text(
                "Tap Raw Iron/Gold, Sand, Cobblestone, or Raw Meat below to load Input. Tap Coal or Wood to load Fuel.",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )

            PlayerInventoryGrid36(
                slots = profile.slots,
                selectedIndex = null,
                onSlotTap = { idx ->
                    val s = profile.slots.getOrElse(idx) { InventorySlot() }
                    if (s.isEmpty) return@PlayerInventoryGrid36
                    if (GameCatalog.findSmeltingOutput(s.itemId) != null) {
                        onLoadInput(idx)
                    } else if ((GameCatalog.getItem(s.itemId)?.fuelTicks ?: 0) > 0) {
                        onLoadFuel(idx)
                    }
                }
            )
        }
    }
}

@Composable
fun ChestModal(
    profile: CommanderProfile,
    onDepositSlot: (Int) -> Unit,
    onDepositAllBackpack: () -> Unit,
    onWithdrawSlot: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    SpaceModalShell(title = "PERSISTENT CHEST VAULT (${profile.usedChestSlotCount()}/27)", accent = SolarAmber, maxWidth = 720.dp, onDismiss = onDismiss) {
        Column(
            modifier = Modifier.verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("CHEST VAULT (SCROLLABLE • TAP TO WITHDRAW)", style = MaterialTheme.typography.labelSmall, color = SolarAmber)
                OutlinedButton(
                    onClick = onDepositAllBackpack,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                    modifier = Modifier
                        .height(30.dp)
                        .testTag("chest_deposit_all_button")
                ) {
                    Text("STORE BACKPACK", fontSize = 10.sp, color = CosmoCyan, fontWeight = FontWeight.Bold)
                }
            }

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 60.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp)
                    .background(SpacePanel, RoundedCornerShape(10.dp))
                    .border(1.dp, SolarAmber.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                    .padding(6.dp)
                    .testTag("chest_scrollable_grid"),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items((0 until CommanderProfile.CHEST_SLOTS).toList(), key = { it }) { idx ->
                    val s = profile.chestSlots.getOrElse(idx) { InventorySlot() }
                    ScrollableGridSlotCard(
                        slot = s,
                        slotLabel = "V${idx + 1}",
                        selected = false,
                        accent = SolarAmber,
                        testTag = "chest_slot_$idx",
                        onClick = { if (!s.isEmpty) onWithdrawSlot(idx) }
                    )
                }
            }

            Text("TAP INVENTORY ITEM BELOW TO DEPOSIT INTO CHEST", style = MaterialTheme.typography.labelSmall, color = CosmoCyan)
            PlayerInventoryGrid36(
                slots = profile.slots,
                selectedIndex = null,
                onSlotTap = { idx ->
                    val s = profile.slots.getOrElse(idx) { InventorySlot() }
                    if (!s.isEmpty) onDepositSlot(idx)
                }
            )
        }
    }
}

@Composable
fun PlanetMapModal(
    profile: CommanderProfile,
    isCreativeOverride: Boolean? = null,
    onSelectPlanet: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val isCreative = isCreativeOverride ?: (profile.gameMode == GameMode.CREATIVE.name)
    val currentSuitTier = GameCatalog.getItem(profile.equippedSuitId)?.suitTier ?: 0
    val launchedFromMenu = isCreativeOverride != null

    SpaceModalShell(title = "INFINITE DIMENSIONS & WORLDS", accent = CosmoCyan, onDismiss = onDismiss) {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(GameCatalog.planets, key = { it.id }) { planet ->
                val sunBlockedEnd = planet.id == "end" &&
                    !GameSimulation.isEndPortalPlanetAllowed(profile.activePlanetId) &&
                    profile.activePlanetId != "end"
                val unlocked = !sunBlockedEnd && (isCreative || planet.id in profile.unlockedPlanets)
                val isCurrent = !launchedFromMenu && planet.id == profile.activePlanetId
                val bossDefeated = planet.boss.id in profile.defeatedBosses
                val suitWarn = !isCreative && currentSuitTier < planet.requiredSuitTier
                val unlockKeyName = planet.unlockKeyItemId?.let { GameCatalog.getItem(it)?.name }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SpacePanel,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = if (isCurrent) 2.dp else 1.dp,
                            color = if (isCurrent) CosmoCyan else SpaceBorder,
                            shape = RoundedCornerShape(14.dp)
                        )
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .background(planet.themeAccent, CircleShape)
                                    .border(1.5.dp, Color.White.copy(alpha = 0.4f), CircleShape)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    "${planet.order}. ${planet.name} ${if (bossDefeated) "★" else ""}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = planet.themeAccent
                                )
                                Text(
                                    "${planet.subtitle} • Boss: ${planet.boss.name}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextPrimary
                                )
                                Text(
                                    planet.hazardLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (suitWarn) SolarAmber else TextSecondary
                                )
                                if (sunBlockedEnd) {
                                    Text(
                                        "Sun Required — Activate an End Portal on The Sun",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SolarAmber,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                } else if (!unlocked && unlockKeyName != null) {
                                    Text(
                                        "Unlock: Craft $unlockKeyName",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CosmoCyan
                                    )
                                }
                            }
                        }
                        if (!unlocked) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Lock, contentDescription = "Locked", tint = if (sunBlockedEnd) SolarAmber else TextSecondary, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    if (sunBlockedEnd) "SUN ONLY" else "LOCKED",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (sunBlockedEnd) SolarAmber else TextSecondary
                                )
                            }
                        } else {
                            Button(
                                onClick = { onSelectPlanet(planet.id) },
                                enabled = !isCurrent,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("travel_${planet.id}"),
                                colors = ButtonDefaults.buttonColors(containerColor = CosmoCyan, contentColor = SpaceVoid)
                            ) {
                                Icon(Icons.Default.RocketLaunch, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(if (isCurrent) "HERE" else if (launchedFromMenu) "LAUNCH" else "WARP")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MissionsModal(
    profile: CommanderProfile,
    onDismiss: () -> Unit
) {
    SpaceModalShell(title = "ADVANCEMENTS & TROPHIES", accent = EmeraldBio, onDismiss = onDismiss) {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                Text(
                    "Player Level ${profile.level} • ${profile.xp} XP",
                    style = MaterialTheme.typography.titleMedium,
                    color = SolarAmber
                )
            }
            items(GameCatalog.missions, key = { it.id }) { m ->
                val done = m.id in profile.completedMissions
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SpacePanel, RoundedCornerShape(12.dp))
                        .border(1.dp, if (done) EmeraldBio else SpaceBorder, RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = if (done) EmeraldBio else TextSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(m.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text(m.description, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    }
                    Text("+${m.rewardXp} XP", style = MaterialTheme.typography.labelMedium, color = SolarAmber)
                }
            }
            item {
                Spacer(Modifier.height(6.dp))
                Text("ACHIEVEMENTS (${profile.unlockedAchievements.size})", style = MaterialTheme.typography.labelMedium, color = CosmoViolet)
                if (profile.unlockedAchievements.isEmpty()) {
                    Text("Craft tools, enter portals & defeat bosses to earn badges!", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                } else {
                    profile.unlockedAchievements.forEach { badge ->
                        Text("★ $badge", style = MaterialTheme.typography.bodyMedium, color = CosmoCyan, modifier = Modifier.padding(top = 4.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun PauseModal(
    profile: CommanderProfile,
    flyMode: Boolean,
    fastMode: Boolean,
    noclipMode: Boolean,
    debugEnabled: Boolean,
    interactRange: Float,
    minimapEnabled: Boolean,
    chatLogEnabled: Boolean,
    onOpenChat: () -> Unit,
    onOpenInventory: () -> Unit,
    onOpenCharacters: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    onDropHeldItem: () -> Unit,
    onSaveAndExit: () -> Unit,
    onToggleFly: () -> Unit,
    onToggleFast: () -> Unit,
    onToggleNoclip: () -> Unit,
    onToggleDebug: () -> Unit,
    onToggleCamera: () -> Unit,
    onCycleRange: () -> Unit,
    onToggleMinimap: () -> Unit,
    onToggleChatLog: () -> Unit,
    onToggleGameMode: () -> Unit,
    onToggleMusic: () -> Unit,
    onToggleSfx: () -> Unit,
    onDismiss: () -> Unit
) {
    val menuItems = listOf(
        PauseMenuEntry("Chat", Icons.Default.ChatBubbleOutline, null, false, "pause_chat_button", onOpenChat),
        PauseMenuEntry("Inventory", Icons.Default.Backpack, null, false, "pause_inventory_button", onOpenInventory),
        PauseMenuEntry("Characters", Icons.Default.Face, "${profile.unlockedCharacters.size}/20", false, "pause_characters_button", onOpenCharacters),
        PauseMenuEntry("Settings", Icons.Default.Settings, null, false, "pause_settings_button", onOpenSettings),
        PauseMenuEntry("Drop", Icons.Default.ArrowDownward, null, false, "pause_drop_button", onDropHeldItem),
        PauseMenuEntry("Exit", Icons.AutoMirrored.Filled.ExitToApp, null, false, "pause_exit_button", onSaveAndExit),
        PauseMenuEntry("Toggle fly", Icons.Default.Flight, if (flyMode) "ON" else "OFF", flyMode, "pause_fly_button", onToggleFly),
        PauseMenuEntry("Toggle fast", Icons.Default.Speed, if (fastMode) "ON" else "OFF", fastMode, "pause_fast_button", onToggleFast),
        PauseMenuEntry("Toggle noclip", Icons.Default.LayersClear, if (noclipMode) "ON" else "OFF", noclipMode, "pause_noclip_button", onToggleNoclip),
        PauseMenuEntry("Toggle debug", Icons.Default.BugReport, if (debugEnabled) "ON" else "OFF", debugEnabled, "pause_debug_button", onToggleDebug),
        PauseMenuEntry("Change camera", Icons.Default.Cameraswitch, if (profile.thirdPersonCamera) "3RD" else "1ST", profile.thirdPersonCamera, "pause_camera_button", onToggleCamera),
        PauseMenuEntry("Range select", Icons.Default.CenterFocusStrong, "${interactRange.toInt()}m", interactRange > 6f, "pause_range_button", onCycleRange),
        PauseMenuEntry("Toggle minimap", Icons.Default.Map, if (minimapEnabled) "ON" else "OFF", minimapEnabled, "pause_minimap_button", onToggleMinimap),
        PauseMenuEntry("Toggle chat log", Icons.Default.Forum, if (chatLogEnabled) "ON" else "OFF", chatLogEnabled, "pause_chatlog_button", onToggleChatLog)
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.72f))
                .padding(12.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .widthIn(max = 460.dp)
                    .fillMaxWidth()
                    .heightIn(max = 640.dp)
                    .border(1.5.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(4.dp)),
                shape = RoundedCornerShape(4.dp),
                color = Color(0xEB12141A)
            ) {
                Column(
                    modifier = Modifier
                        .padding(14.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Game Menu",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("modal_close_button")
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Resume Game", tint = Color.White)
                        }
                    }

                    // 12 Minetest Options in Clean 2-Column Grid with White Icons
                    for (rowIdx in menuItems.indices step 2) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PauseOptionButton(
                                entry = menuItems[rowIdx],
                                modifier = Modifier.weight(1f)
                            )
                            if (rowIdx + 1 < menuItems.size) {
                                PauseOptionButton(
                                    entry = menuItems[rowIdx + 1],
                                    modifier = Modifier.weight(1f)
                                )
                            } else {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }

                    Spacer(Modifier.height(2.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(Color.White.copy(alpha = 0.14f))
                    )

                    // Mode / Music / SFX compact row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onToggleGameMode,
                            modifier = Modifier.weight(1f).height(42.dp),
                            shape = RoundedCornerShape(3.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp)
                        ) {
                            Text(
                                text = "MODE: ${if (profile.gameMode == GameMode.CREATIVE.name) "CREATIVE" else "SURVIVAL"}",
                                fontSize = 10.sp,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        OutlinedButton(
                            onClick = onToggleMusic,
                            modifier = Modifier.weight(0.75f).height(42.dp),
                            shape = RoundedCornerShape(3.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp)
                        ) {
                            Text(
                                text = "MUSIC: ${if (profile.musicEnabled) "ON" else "OFF"}",
                                fontSize = 10.sp,
                                color = Color.White,
                                maxLines = 1
                            )
                        }
                        OutlinedButton(
                            onClick = onToggleSfx,
                            modifier = Modifier.weight(0.7f).height(42.dp),
                            shape = RoundedCornerShape(3.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp)
                        ) {
                            Text(
                                text = "SFX: ${if (profile.sfxEnabled) "ON" else "OFF"}",
                                fontSize = 10.sp,
                                color = Color.White,
                                maxLines = 1
                            )
                        }
                    }

                    Button(
                        onClick = onDismiss,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .minimumInteractiveComponentSize(),
                        shape = RoundedCornerShape(3.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White.copy(alpha = 0.18f),
                            contentColor = Color.White
                        )
                    ) {
                        Text("RESUME GAME", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

private data class PauseMenuEntry(
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val badge: String?,
    val active: Boolean,
    val testTag: String,
    val onClick: () -> Unit
)

@Composable
private fun PauseOptionButton(
    entry: PauseMenuEntry,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .height(44.dp)
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(3.dp))
            .background(if (entry.active) Color.White.copy(alpha = 0.16f) else Color.Black.copy(alpha = 0.45f))
            .border(
                width = 1.dp,
                color = if (entry.active) Color.White.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.18f),
                shape = RoundedCornerShape(3.dp)
            )
            .clickable(onClick = entry.onClick)
            .testTag(entry.testTag)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                imageVector = entry.icon,
                contentDescription = entry.label,
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = entry.label,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (entry.badge != null) {
            Text(
                text = entry.badge,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = if (entry.active) Color.Black else Color.White.copy(alpha = 0.85f),
                modifier = Modifier
                    .background(
                        color = if (entry.active) Color.White else Color.White.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(2.dp)
                    )
                    .padding(horizontal = 5.dp, vertical = 2.dp)
            )
        }
    }
}

@Composable
fun UpgradeForgeModal(
    profile: CommanderProfile,
    onUpgradeTrack: (UpgradeTrack) -> Unit,
    onDismiss: () -> Unit
) {
    val isCreative = profile.gameMode == GameMode.CREATIVE.name
    SpaceModalShell(
        title = "COSMIC UPGRADE FORGE & REDSTONE",
        accent = SolarAmber,
        maxWidth = 760.dp,
        onDismiss = onDismiss
    ) {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SpacePanel,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, SolarAmber.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = SolarAmber, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    "Level ${profile.level} • ${profile.xp} XP",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = SolarAmber,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                "Upgrades: ${profile.totalUpgradeCount()}/${UpgradeTrack.entries.size * CommanderProfile.MAX_UPGRADE_LEVEL}",
                                style = MaterialTheme.typography.labelMedium,
                                color = CosmoCyan,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            "Max HP ${profile.effectiveMaxHealth()} • Max O₂ ${profile.effectiveMaxOxygen()} • Armor ${profile.totalArmorPoints()}/30 • Suit: ${GameCatalog.getItem(profile.equippedSuitId)?.name ?: "Basic"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }
            }

            items(UpgradeTrack.entries, key = { it.id }) { track ->
                val curLvl = profile.upgradeLevelOf(track)
                val isMax = curLvl >= CommanderProfile.MAX_UPGRADE_LEVEL
                val xpCost = track.xpCostForNextLevel(curLvl)
                val matCosts = if (isMax) emptyMap() else track.materialCostsForNextLevel(curLvl)
                val hasXp = isCreative || profile.xp >= xpCost
                val hasMats = isCreative || matCosts.all { (id, req) -> profile.countItem(id) >= req }
                val canUpgrade = !isMax && hasXp && hasMats

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SpacePanel,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = 1.dp,
                            color = when {
                                isMax -> EmeraldBio.copy(alpha = 0.7f)
                                canUpgrade -> CosmoCyan.copy(alpha = 0.75f)
                                else -> SpaceBorder
                            },
                            shape = RoundedCornerShape(12.dp)
                        )
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    "${track.title} (Lv.$curLvl/${CommanderProfile.MAX_UPGRADE_LEVEL})",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (isMax) EmeraldBio else TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                track.bonusPerLevelLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = CosmoCyan
                            )
                            // Level Pips
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                for (step in 1..CommanderProfile.MAX_UPGRADE_LEVEL) {
                                    Box(
                                        modifier = Modifier
                                            .width(24.dp)
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(3.dp))
                                            .background(if (step <= curLvl) SolarAmber else SpaceVoid)
                                            .border(1.dp, if (step <= curLvl) SolarAmber else SpaceBorder, RoundedCornerShape(3.dp))
                                    )
                                }
                            }
                            if (!isMax) {
                                Row(
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (isCreative) "XP: Free" else "XP: ${profile.xp}/$xpCost",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (hasXp) EmeraldBio else CrimsonAlert,
                                        fontWeight = FontWeight.Bold
                                    )
                                    matCosts.forEach { (ingId, req) ->
                                        val have = if (isCreative) req.toLong() else profile.countItem(ingId)
                                        val ingName = GameCatalog.getItem(ingId)?.name ?: ingId
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            MinecraftItemIcon(ingId, ingName, Modifier.size(14.dp))
                                            Spacer(Modifier.width(3.dp))
                                            Text(
                                                text = "$ingName $have/$req",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (have >= req) EmeraldBio else CrimsonAlert
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.width(10.dp))
                        Button(
                            onClick = { onUpgradeTrack(track) },
                            enabled = canUpgrade,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("upgrade_${track.id}"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isMax) EmeraldBio else SolarAmber,
                                contentColor = SpaceVoid
                            )
                        ) {
                            Text(if (isMax) "MAX" else "UPGRADE", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SpacePanel.copy(alpha = 0.72f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, CosmoViolet.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Bolt, contentDescription = null, tint = CrimsonAlert, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("REDSTONE & TIER 4-6 GEAR GUIDE", style = MaterialTheme.typography.labelMedium, color = CosmoViolet, fontWeight = FontWeight.Bold)
                        }
                        Text(
                            "• Redstone Circuits: Place Redstone Dust as wire, flip Levers or place Redstone Torches to power Lamps, Pistons (lift blocks), TNT (detonate), and Dispensers (auto-fire plasma turrets!).",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                        Text(
                            "• Upgraded Gear Tiers: Craft Tier 4 Titanium & Tier 5 Starforged Solar tools/armor + Tier 6 Cosmic Overlord Suit at the 3x3 Workbench.",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        }
    }
}

private data class CosmicBeastEntry(
    val kind: MobKind,
    val roleLabel: String,
    val abilitySummary: String,
    val dropsSummary: String
)

private val cosmicBeastEntries = listOf(
    CosmicBeastEntry(
        kind = MobKind.LUMIFOX,
        roleLabel = "Agile Light Stalker",
        abilitySummary = "Starlight Dash & Radiance Bolts • Fast leaping strikes",
        dropsSummary = "Glowstone, Gold Ingot, Ender Pearl"
    ),
    CosmicBeastEntry(
        kind = MobKind.VOIDLING,
        roleLabel = "Shadow Phase Skirmisher",
        abilitySummary = "Phase Blink & Void Bolt • Teleports beside targets",
        dropsSummary = "Ender Pearl x2, Obsidian"
    ),
    CosmicBeastEntry(
        kind = MobKind.MAGMOX,
        roleLabel = "Molten Crust Bruiser",
        abilitySummary = "Molten Eruption & Fireball • Heavy fire-ring slam",
        dropsSummary = "Blaze Powder, Starheart Ore, Diamond"
    ),
    CosmicBeastEntry(
        kind = MobKind.CRYSTHORN,
        roleLabel = "Crystal Ram Vanguard",
        abilitySummary = "Prism Shard Barrage & Charge • Twin crystal horn strikes",
        dropsSummary = "Void Crystal x2, Diamond, Energy Core"
    ),
    CosmicBeastEntry(
        kind = MobKind.FLORABEAST,
        roleLabel = "Luminous Spore Guardian",
        abilitySummary = "Spore Nova Volley • Bursts cosmic blossoms",
        dropsSummary = "Luminous Flora x2, Golden Apple, Emerald"
    ),
    CosmicBeastEntry(
        kind = MobKind.VOID_TITAN,
        roleLabel = "FINAL BOSS",
        abilitySummary = "Abyssal Cataclysm • Triple shadow salvo & gravity shockwaves",
        dropsSummary = "Ender Trophy, Dragonic Blade, Starforged Helmet"
    )
)

@Composable
fun CosmicBeastsModal(
    onSummonBeast: (MobKind) -> Unit,
    onSummonVoidTitan: () -> Unit,
    onSummonVerityWarden: () -> Unit,
    onDismiss: () -> Unit
) {
    SpaceModalShell(
        title = "THE END • COSMIC BEASTS (6)",
        accent = CosmoViolet,
        maxWidth = 820.dp,
        onDismiss = onDismiss
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = SpacePanel,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, SolarAmber.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
            ) {
                Text(
                    text = "Travel Rule: End Portals activate ONLY when placed or triggered on The Sun. Defeat Void Titan in The End to conquer the Cosmic Void!",
                    style = MaterialTheme.typography.labelSmall,
                    color = SolarAmber,
                    modifier = Modifier.padding(10.dp)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onSummonVoidTitan,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("summon_void_titan_boss"),
                    colors = ButtonDefaults.buttonColors(containerColor = CosmoViolet, contentColor = Color.White)
                ) {
                    Icon(Icons.Default.Pets, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("SUMMON VOID TITAN (FINAL BOSS)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = onSummonVerityWarden,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("summon_verity_warden"),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00F5D4), contentColor = SpaceVoid)
                ) {
                    Icon(Icons.Default.GraphicEq, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("SUMMON VERITY WARDEN", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 180.dp, max = 360.dp)
                    .testTag("cosmic_beasts_list"),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(cosmicBeastEntries, key = { it.kind.name }) { beast ->
                    val isBoss = beast.kind == MobKind.VOID_TITAN
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = SpacePanel,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = if (isBoss) 1.5.dp else 1.dp,
                                color = Color(beast.kind.defaultAccentColor).copy(alpha = 0.7f),
                                shape = RoundedCornerShape(10.dp)
                            )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(beast.kind.defaultPrimaryColor))
                                        .border(2.dp, Color(beast.kind.defaultAccentColor), RoundedCornerShape(8.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = beast.kind.displayName.take(2).uppercase(),
                                        color = Color(beast.kind.defaultAccentColor),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                                Column {
                                    Text(
                                        text = "${beast.kind.displayName} • ${beast.roleLabel}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (isBoss) CosmoViolet else TextPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${beast.kind.defaultHp} HP • ${beast.abilitySummary}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(beast.kind.defaultAccentColor)
                                    )
                                    Text(
                                        text = "Drops: ${beast.dropsSummary}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                            Spacer(Modifier.width(8.dp))
                            Button(
                                onClick = { onSummonBeast(beast.kind) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("summon_beast_${beast.kind.name.lowercase()}"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(beast.kind.defaultAccentColor),
                                    contentColor = SpaceVoid
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                            ) {
                                Text("SUMMON", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                }
            }
        }
    }
}
