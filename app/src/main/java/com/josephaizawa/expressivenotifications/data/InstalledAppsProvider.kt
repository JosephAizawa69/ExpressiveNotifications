package com.josephaizawa.expressivenotifications.data

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap

class InstalledAppsProvider(context: Context) {

    private val appContext = context.applicationContext
    private val pm: PackageManager = appContext.packageManager
    private val ownPackage = appContext.packageName

    private val iconCache = LruCache<String, ImageBitmap>(200)

    @Volatile
    private var cachedApps: List<AppInfo>? = null

    fun getCachedApps(): List<AppInfo>? = cachedApps

    fun loadInstalledApps(forceRefresh: Boolean = false): List<AppInfo> {
        if (!forceRefresh) {
            cachedApps?.let { return it }
        }
        val packages = pm.getInstalledApplications(PackageManager.GET_META_DATA)
        val loaded = packages
            .asSequence()
            .filter { it.packageName != ownPackage }
            .map { info ->
                val label = runCatching { pm.getApplicationLabel(info).toString() }
                    .getOrDefault(info.packageName)
                    .ifBlank { info.packageName }
                val isSystem = (info.flags and ApplicationInfo.FLAG_SYSTEM) != 0 &&
                    (info.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) == 0
                AppInfo(
                    packageName = info.packageName,
                    appName = label,
                    isSystemApp = isSystem,
                )
            }
            .sortedBy { it.appName.lowercase() }
            .toList()
        cachedApps = loaded
        return loaded
    }

    fun getAppName(packageName: String): String {
        return runCatching {
            val info = pm.getApplicationInfo(packageName, 0)
            pm.getApplicationLabel(info).toString().ifBlank { packageName }
        }.getOrDefault(packageName)
    }

    fun getCachedAppIconBitmap(packageName: String): ImageBitmap? = iconCache.get(packageName)

    fun getAppIconBitmap(packageName: String): ImageBitmap? {
        iconCache.get(packageName)?.let { return it }
        val loaded = runCatching { pm.getApplicationIcon(packageName).toImageBitmap() }.getOrNull()
        if (loaded != null) {
            iconCache.put(packageName, loaded)
        }
        return loaded
    }

    private fun Drawable.toImageBitmap(): ImageBitmap {
        if (this is BitmapDrawable && bitmap != null) {
            return bitmap.asImageBitmap()
        }
        val w = intrinsicWidth.takeIf { it > 0 } ?: 96
        val h = intrinsicHeight.takeIf { it > 0 } ?: 96
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        setBounds(0, 0, canvas.width, canvas.height)
        draw(canvas)
        return bmp.asImageBitmap()
    }
}
