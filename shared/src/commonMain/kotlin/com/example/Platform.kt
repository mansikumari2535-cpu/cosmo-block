package com.example

expect fun currentTimeMillis(): Long

expect fun currentNanoTime(): Long

expect class PlatformSyncLock()

expect inline fun <T> withPlatformLock(lock: PlatformSyncLock, block: () -> T): T

expect fun <K, V> createPlatformConcurrentMap(): MutableMap<K, V>

fun floorDivInt(a: Int, b: Int): Int {
    var r = a / b
    if ((a xor b) < 0 && r * b != a) r--
    return r
}

fun floorModInt(a: Int, b: Int): Int {
    val r = a % b
    return if (r != 0 && (r xor b) < 0) r + b else r
}

fun argbColor(a: Int, r: Int, g: Int, b: Int): Int {
    return ((a and 0xFF) shl 24) or ((r and 0xFF) shl 16) or ((g and 0xFF) shl 8) or (b and 0xFF)
}

fun colorAlpha(argb: Int): Int = (argb ushr 24) and 0xFF
fun colorRed(argb: Int): Int = (argb ushr 16) and 0xFF
fun colorGreen(argb: Int): Int = (argb ushr 8) and 0xFF
fun colorBlue(argb: Int): Int = argb and 0xFF
