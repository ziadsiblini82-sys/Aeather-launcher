package com.aether.os.feature.home

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.net.Uri
import android.os.Build
import android.provider.Settings
import com.aether.os.core.model.DrawerSortMode

data class InstalledAppEntry(
    val packageName: String,
    val label: String,
    val category: String
)

object LauncherAppsRepository {

    fun loadInstalledApps(context: Context): List<InstalledAppEntry> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolved = try {
            pm.queryIntentActivities(intent, 0)
        } catch (_: Exception) {
            emptyList()
        }

        val seen = HashSet<String>()
        val list = mutableListOf<InstalledAppEntry>()
        for (ri in resolved) {
            val ai = ri.activityInfo ?: continue
            val pkg = ai.packageName ?: continue
            if (pkg == context.packageName || !seen.add(pkg)) continue
            val label = ri.loadLabel(pm)?.toString().orEmpty().ifBlank { pkg }
            val category = classifyCategory(pkg, ai.applicationInfo)
            list.add(InstalledAppEntry(pkg, label, category))
        }
        return list.sortedBy { it.label.lowercase() }
    }

    private fun classifyCategory(pkg: String, appInfo: ApplicationInfo?): String {
        if (pkg.startsWith("com.aether.")) return "Aether"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && appInfo != null) {
            return when (appInfo.category) {
                ApplicationInfo.CATEGORY_GAME -> "Games"
                ApplicationInfo.CATEGORY_AUDIO,
                ApplicationInfo.CATEGORY_VIDEO,
                ApplicationInfo.CATEGORY_IMAGE -> "Media"
                ApplicationInfo.CATEGORY_SOCIAL -> "Social"
                ApplicationInfo.CATEGORY_PRODUCTIVITY -> "Productivity"
                ApplicationInfo.CATEGORY_NEWS -> "News"
                ApplicationInfo.CATEGORY_MAPS -> "Navigation"
                else -> if (appInfo.flags and ApplicationInfo.FLAG_SYSTEM != 0) "System" else "Apps"
            }
        }
        return "Apps"
    }

    fun filterAndSort(
        apps: List<InstalledAppEntry>,
        query: String,
        category: String,
        sortMode: DrawerSortMode,
        recentLaunches: Map<String, Long>
    ): List<InstalledAppEntry> {
        val q = query.trim().lowercase()
        val filtered = apps.filter { entry ->
            val matchesCat = category == "All" || entry.category == category
            val matchesQuery = q.isEmpty() ||
                entry.label.lowercase().contains(q) ||
                entry.packageName.lowercase().contains(q) ||
                entry.category.lowercase().contains(q)
            matchesCat && matchesQuery
        }
        return when (sortMode) {
            DrawerSortMode.A_Z -> filtered.sortedBy { it.label.lowercase() }
            DrawerSortMode.Z_A -> filtered.sortedByDescending { it.label.lowercase() }
            DrawerSortMode.CATEGORY -> filtered.sortedWith(compareBy({ it.category }, { it.label.lowercase() }))
            DrawerSortMode.RECENT -> filtered.sortedByDescending { recentLaunches[it.packageName] ?: 0L }
        }
    }

    fun launchApp(context: Context, packageName: String): Boolean {
        val intent = context.packageManager.getLaunchIntentForPackage(packageName) ?: return false
        return try {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun openAppInfo(context: Context, packageName: String): Boolean {
        return try {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.parse("package:$packageName")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun requestUninstall(context: Context, packageName: String): Boolean {
        return try {
            val intent = Intent(Intent.ACTION_DELETE).apply {
                data = Uri.parse("package:$packageName")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun openDefaultHomeSettings(context: Context): Boolean {
        return try {
            val intent = Intent(Settings.ACTION_HOME_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            try {
                val fallback = Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(fallback)
                true
            } catch (_: Exception) {
                false
            }
        }
    }
}
