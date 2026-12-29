package com.aether.os.core.bridge

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build

data class InstalledAetherApp(
    val descriptor: AetherAppDescriptor,
    val installed: Boolean,
    val installedVersionName: String? = null
)

object AetherEcosystemBridge {
    const val STUDIO_THEME_URI = "content://com.aether.studio.theme/active"
    const val LEGACY_OS_THEME_URI = "content://com.aether.os.theme/active"

    fun queryInstalledApps(context: Context): List<InstalledAetherApp> {
        val pm = context.packageManager
        return AetherEcosystemCatalog.allApps.map { app ->
            val info = try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    pm.getPackageInfo(app.packageName, PackageManager.PackageInfoFlags.of(0))
                } else {
                    @Suppress("DEPRECATION")
                    pm.getPackageInfo(app.packageName, 0)
                }
            } catch (_: Exception) {
                null
            }
            InstalledAetherApp(
                descriptor = app,
                installed = info != null,
                installedVersionName = info?.versionName
            )
        }
    }

    fun isInstalled(context: Context, packageName: String): Boolean {
        return try {
            val pm = context.packageManager
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(packageName, 0)
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Safely opens a sibling Aether APK if installed; returns false instead of crashing when missing.
     */
    fun launchAetherApp(context: Context, packageName: String): Boolean {
        return try {
            val intent = context.packageManager.getLaunchIntentForPackage(packageName) ?: return false
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Reads the active theme id published by Aether Studio (or legacy Aether OS monolith) without failing if missing.
     */
    fun readActiveThemeId(context: Context): String? {
        for (raw in listOf(STUDIO_THEME_URI, LEGACY_OS_THEME_URI)) {
            try {
                context.contentResolver.query(Uri.parse(raw), null, null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val idx = cursor.getColumnIndex("theme_id")
                        if (idx >= 0) return cursor.getString(idx)
                    }
                }
            } catch (_: Exception) {
                // Provider absent or inaccessible — fall back gracefully to local theme.
            }
        }
        return null
    }
}
