package com.example.engine.pipeline

fun interface MobCubeDrawer {
    fun drawCube(
        x: Float,
        y: Float,
        z: Float,
        sx: Float,
        sy: Float,
        sz: Float,
        yawRad: Float,
        bodyTileId: Int,
        frontTileId: Int,
        r: Float,
        g: Float,
        b: Float,
        unlit: Boolean
    )
}
