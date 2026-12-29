package com.aether.os.app

import android.app.Application
import android.content.ComponentCallbacks2
import androidx.lifecycle.ProcessLifecycleOwner
import com.aether.os.core.data.AetherAppRegistry
import com.aether.os.core.data.AetherSettingsRepository
import com.aether.os.core.data.DataStoreAetherSettingsRepository
import com.aether.os.core.system.AetherErrorHandler
import com.aether.os.core.system.AetherLifecycleObserver
import com.aether.os.core.system.AetherPerformanceMonitor
import com.aether.os.core.system.AetherPermissionManager
import com.aether.os.core.system.AetherPlatformCapabilities

class AetherApplication : Application() {
    lateinit var settingsRepository: AetherSettingsRepository
        private set
    lateinit var appRegistry: AetherAppRegistry
        private set
    lateinit var platformCapabilities: AetherPlatformCapabilities
        private set
    lateinit var permissionManager: AetherPermissionManager
        private set
    lateinit var errorHandler: AetherErrorHandler
        private set
    lateinit var performanceMonitor: AetherPerformanceMonitor
        private set
    lateinit var lifecycleObserver: AetherLifecycleObserver
        private set

    override fun onCreate() {
        super.onCreate()
        errorHandler = AetherErrorHandler()
        settingsRepository = DataStoreAetherSettingsRepository(this)
        appRegistry = AetherAppRegistry(this)
        platformCapabilities = AetherPlatformCapabilities(this)
        permissionManager = AetherPermissionManager(this)
        performanceMonitor = AetherPerformanceMonitor()

        lifecycleObserver = AetherLifecycleObserver(
            onForegroundChanged = { inForeground ->
                if (inForeground) performanceMonitor.start() else performanceMonitor.stop()
            },
            onMemoryPressure = { level ->
                if (level >= ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW) {
                    performanceMonitor.stop()
                }
            }
        )
        ProcessLifecycleOwner.get().lifecycle.addObserver(lifecycleObserver)
        registerComponentCallbacks(lifecycleObserver)
    }
}
