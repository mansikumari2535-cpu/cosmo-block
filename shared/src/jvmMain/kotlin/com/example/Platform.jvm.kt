package com.example

import java.util.concurrent.ConcurrentHashMap

actual fun currentTimeMillis(): Long = System.currentTimeMillis()

actual fun currentNanoTime(): Long = System.nanoTime()

actual class PlatformSyncLock actual constructor()

actual inline fun <T> withPlatformLock(lock: PlatformSyncLock, block: () -> T): T = synchronized(lock) {
    block()
}

actual fun <K, V> createPlatformConcurrentMap(): MutableMap<K, V> = ConcurrentHashMap()
