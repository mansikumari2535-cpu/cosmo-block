package com.example.engine.pipeline

import com.example.colorBlue
import com.example.colorGreen
import com.example.colorRed

object MobModelRenderer {
    class MobCubeDrawer {
        // Generates cube vertices for articulated mob rendering
        fun getCubeVertices(
            cx: Float, cy: Float, cz: Float,
            sx: Float, sy: Float, sz: Float,
            yawDeg: Float,
            r: Float, g: Float, b: Float
        ): FloatArray {
            // Simplified bounding box vertices
            return floatArrayOf(
                cx - sx/2f, cy, cz - sz/2f, r, g, b, 1f,
                cx + sx/2f, cy, cz - sz/2f, r, g, b, 1f,
                cx + sx/2f, cy + sy, cz - sz/2f, r, g, b, 1f,
                cx - sx/2f, cy + sy, cz - sz/2f, r, g, b, 1f
            )
        }
    }
}
