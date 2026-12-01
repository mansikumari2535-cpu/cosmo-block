package com.example.engine

import android.graphics.Bitmap
import android.opengl.GLES20

object MobTextureAtlasAndroid {
    fun createAndUploadTexture(): Int {
        val textureIds = IntArray(1)
        GLES20.glGenTextures(1, textureIds, 0)
        val texId = textureIds[0]
        if (texId != 0) {
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texId)
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_NEAREST)
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_NEAREST)
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE)
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE)

            val pixels = MobTextureAtlas.buildMobAtlasArgbPixels()
            val bmp = Bitmap.createBitmap(pixels, MobTextureAtlas.ATLAS_SIZE, MobTextureAtlas.ATLAS_SIZE, Bitmap.Config.ARGB_8888)
            android.opengl.GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, bmp, 0)
            bmp.recycle()
        }
        return texId
    }
}
