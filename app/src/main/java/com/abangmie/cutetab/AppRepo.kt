package com.abangmie.cutetab

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.provider.Settings
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap

data class AppItem(
    val label: String,
    val pkg: String,
    val activity: String,
    val icon: ImageBitmap,
) {
    val key: String get() = "$pkg/$activity"
}

object AppRepo {

    private const val PREFS = "cutetab"
    private const val KEY_DOCK = "dock"

    fun loadApps(context: Context): List<AppItem> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val sizePx = (64 * context.resources.displayMetrics.density).toInt()
        return pm.queryIntentActivities(intent, 0)
            .filter { it.activityInfo.packageName != context.packageName }
            .mapNotNull { ri ->
                try {
                    val bmp: Bitmap = ri.loadIcon(pm).toBitmap(sizePx, sizePx)
                    AppItem(
                        label = ri.loadLabel(pm).toString(),
                        pkg = ri.activityInfo.packageName,
                        activity = ri.activityInfo.name,
                        icon = bmp.asImageBitmap(),
                    )
                } catch (e: Exception) {
                    null
                }
            }
            .distinctBy { it.key }
            .sortedBy { it.label.lowercase() }
    }

    fun loadDock(context: Context, apps: List<AppItem>): List<String> {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val saved = prefs.getString(KEY_DOCK, null)
        if (saved != null) {
            val keys = apps.map { it.key }.toSet()
            return saved.split("|").filter { it in keys }
        }
        // Kali pertama: cuba pilih app biasa
        val wanted = listOf(
            "com.android.chrome",
            "com.google.android.youtube",
            "com.android.vending",
            "com.hihonor.photos", "com.huawei.photos", "com.google.android.apps.photos",
            "com.hihonor.camera", "com.huawei.camera", "com.android.camera",
            "com.whatsapp",
            "com.android.settings",
        )
        val picked = wanted.mapNotNull { p -> apps.firstOrNull { it.pkg == p }?.key }.distinct()
        val result = if (picked.size >= 3) picked.take(7) else apps.take(6).map { it.key }
        saveDock(context, result)
        return result
    }

    fun saveDock(context: Context, keys: List<String>) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY_DOCK, keys.joinToString("|")).apply()
    }

    fun launch(context: Context, app: AppItem) {
        try {
            val i = Intent(Intent.ACTION_MAIN)
                .addCategory(Intent.CATEGORY_LAUNCHER)
                .setComponent(ComponentName(app.pkg, app.activity))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
            context.startActivity(i)
        } catch (_: Exception) {
        }
    }

    fun openAppInfo(context: Context, pkg: String) = safeStart(
        context,
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$pkg"))
    )

    fun uninstall(context: Context, pkg: String) = safeStart(
        context,
        Intent(Intent.ACTION_DELETE, Uri.parse("package:$pkg"))
    )

    fun safeStart(context: Context, intent: Intent) {
        try {
            context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: Exception) {
        }
    }
}
