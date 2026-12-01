package com.example

import kotlin.js.Date

actual fun currentTimeMillis(): Long = Date.now().toLong()

actual fun currentNanoTime(): Long = (Date.now() * 1_000_000.0).toLong()

actual class PlatformSyncLock actual constructor()

actual inline fun <T> withPlatformLock(lock: PlatformSyncLock, block: () -> T): T = block()

actual fun <K, V> createPlatformConcurrentMap(): MutableMap<K, V> = LinkedHashMap()
