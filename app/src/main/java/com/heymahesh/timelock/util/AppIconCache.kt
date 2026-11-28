package com.heymahesh.timelock.util

import android.content.Context
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.util.LruCache

object AppIconCache {
    private val maxMemory = (Runtime.getRuntime().maxMemory() / 1024).toInt()
    private val cacheSize = (maxMemory / 8).coerceAtLeast(1024)

    private val memoryCache = LruCache<String, Drawable>(cacheSize)

    fun getIcon(context: Context, packageName: String): Drawable? {
        val cached = memoryCache.get(packageName)
        if (cached != null) return cached

        return try {
            val icon = context.packageManager.getApplicationIcon(packageName)
            memoryCache.put(packageName, icon)
            icon
        } catch (_: PackageManager.NameNotFoundException) {
            null
        }
    }
}
