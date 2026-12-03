package com.example.ui

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.data.GameCatalog
import java.util.concurrent.ConcurrentHashMap

private object ItemIconCache {
    private val cache = ConcurrentHashMap<String, ImageBitmap>()

    fun get(itemId: String): ImageBitmap? {
        if (itemId.isBlank()) return null
        cache[itemId]?.let { return it }
        GameCatalog.getItem(itemId) ?: return null
        val pixels = ItemIconPixels.paintItemIconPixels(itemId)
        val bmp = Bitmap.createBitmap(
            pixels,
            ItemIconPixels.TILE_SIZE,
            ItemIconPixels.TILE_SIZE,
            Bitmap.Config.ARGB_8888
        )
        val img = bmp.asImageBitmap()
        cache[itemId] = img
        return img
    }
}

@Composable
fun MinecraftItemIcon(
    itemId: String,
    contentDescription: String?,
    modifier: Modifier = Modifier
) {
    val bmp = remember(itemId) { ItemIconCache.get(itemId) }
    if (bmp != null) {
        Image(
            bitmap = bmp,
            contentDescription = contentDescription,
            filterQuality = FilterQuality.None,
            modifier = modifier
        )
    }
}
