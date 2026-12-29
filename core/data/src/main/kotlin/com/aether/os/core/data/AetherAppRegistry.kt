package com.aether.os.core.data

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import com.aether.os.core.model.AetherAppRegistration
import com.aether.os.core.model.AetherAppRuntimeState
import com.aether.os.core.model.AetherEcosystemDefaults
import com.aether.os.core.model.AetherError
import com.aether.os.core.model.AetherResult

class AetherAppRegistry(
    private val context: Context,
    private val registrations: List<AetherAppRegistration> = AetherEcosystemDefaults.coreApps
) {
    fun inspectEcosystem(): List<AetherAppRuntimeState> {
        val pm = context.packageManager
        return registrations.map { app ->
            val info = try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    pm.getPackageInfo(
                        app.packageName,
                        PackageManager.PackageInfoFlags.of(0)
                    )
                } else {
                    @Suppress("DEPRECATION")
                    pm.getPackageInfo(app.packageName, 0)
                }
            } catch (_: PackageManager.NameNotFoundException) {
                null
            }
            AetherAppRuntimeState(
                registration = app,
                isInstalled = info != null,
                installedVersion = info?.versionName
            )
        }
    }

    fun launchApp(app: AetherAppRegistration): AetherResult<Unit> {
        val launchIntent = context.packageManager.getLaunchIntentForPackage(app.packageName)
            ?: return AetherResult.Failure(AetherError.AppNotInstalled(app.packageName))

        return try {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(launchIntent)
            AetherResult.Success(Unit)
        } catch (e: Exception) {
            AetherResult.Failure(
                AetherError.Unexpected(
                    userMessage = "Could not open ${app.displayName}.",
                    causeMessage = e.message
                )
            )
        }
    }
}
