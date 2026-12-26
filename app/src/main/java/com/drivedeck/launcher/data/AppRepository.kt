package com.drivedeck.launcher.data

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class AppInfo(
    val packageName: String,
    val label: String,
    val icon: ImageBitmap?,
    val launchIntent: Intent
)

class AppRepository(private val context: Context) {
    private val pm: PackageManager = context.packageManager
    private var cachedApps: List<AppInfo>? = null

    suspend fun loadInstalledApps(forceRefresh: Boolean = false): List<AppInfo> =
        withContext(Dispatchers.IO) {
            if (!forceRefresh && cachedApps != null) return@withContext cachedApps!!

            val mainIntent = Intent(Intent.ACTION_MAIN, null).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
            }
            val resolveInfos = pm.queryIntentActivities(mainIntent, 0)
            val ownPackage = context.packageName

            val apps = resolveInfos
                .filter { it.activityInfo.packageName != ownPackage }
                .distinctBy { it.activityInfo.packageName }
                .mapNotNull { info ->
                    val pkg = info.activityInfo.packageName
                    val launch = pm.getLaunchIntentForPackage(pkg) ?: return@mapNotNull null
                    val label = runCatching { info.loadLabel(pm).toString() }.getOrDefault(pkg)
                    val icon = runCatching {
                        drawableToBitmap(info.loadIcon(pm), 128)?.asImageBitmap()
                    }.getOrNull()
                    AppInfo(
                        packageName = pkg,
                        label = label,
                        icon = icon,
                        launchIntent = launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    )
                }
                .sortedBy { it.label.lowercase() }

            cachedApps = apps
            apps
        }

    fun pickDefaultDockPackages(apps: List<AppInfo>): List<String> {
        val preferred = listOf(
            "com.google.android.apps.maps",
            "com.waze",
            "com.spotify.music",
            "com.google.android.apps.youtube.music",
            "com.google.android.youtube",
            "com.android.dialer",
            "com.google.android.dialer",
            "com.android.chrome",
            "com.android.settings"
        )
        val installedSet = apps.map { it.packageName }.toSet()
        val picked = preferred.filter { it in installedSet }.toMutableList()
        if (picked.size < 6) {
            apps.map { it.packageName }
                .filterNot { it in picked }
                .take(6 - picked.size)
                .forEach { picked.add(it) }
        }
        return picked.take(6)
    }

    fun launchApp(app: AppInfo): Boolean {
        return runCatching {
            context.startActivity(app.launchIntent)
            true
        }.getOrDefault(false)
    }

    fun launchByPackage(packageName: String): Boolean {
        val intent = pm.getLaunchIntentForPackage(packageName) ?: return false
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun launchNavigationApp(): Boolean {
        val navPackages = listOf(
            "com.google.android.apps.maps",
            "com.waze",
            "net.osmand",
            "com.here.app.maps"
        )
        return navPackages.any { launchByPackage(it) }
    }

    private fun drawableToBitmap(drawable: Drawable?, sizePx: Int): Bitmap? {
        if (drawable == null) return null
        if (drawable is BitmapDrawable && drawable.bitmap != null) {
            return Bitmap.createScaledBitmap(drawable.bitmap, sizePx, sizePx, true)
        }
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap
    }
}
