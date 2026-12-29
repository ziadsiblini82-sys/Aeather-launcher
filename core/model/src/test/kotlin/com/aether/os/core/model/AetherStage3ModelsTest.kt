package com.aether.os.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AetherStage3ModelsTest {

    @Test
    fun engineConfigClampsRefreshAndCacheBudgets() {
        val clamped = AetherEngineConfig(
            widgetRefreshIntervalMinutes = 1,
            maxCacheSizeMb = 500
        ).clamped()
        assertEquals(5, clamped.widgetRefreshIntervalMinutes)
        assertEquals(128, clamped.maxCacheSizeMb)
    }

    @Test
    fun controlConfigClampsColumnsAndDeduplicatesTiles() {
        val clamped = AetherControlConfig(
            columns = 9,
            enabledTiles = listOf(ControlTileType.WIFI, ControlTileType.WIFI, ControlTileType.FLASHLIGHT)
        ).clamped()
        assertEquals(4, clamped.columns)
        assertEquals(2, clamped.enabledTiles.size)
    }

    @Test
    fun notificationConfigClampsHistoryRetention() {
        val clamped = AetherNotificationConfig(maxHistoryItems = 999).clamped()
        assertEquals(200, clamped.maxHistoryItems)
    }

    @Test
    fun aboutInfoContainsChangelogAndLicenses() {
        assertTrue(AetherAboutInfo.changelog.size >= 3)
        assertTrue(AetherAboutInfo.licenses.isNotEmpty())
        assertEquals("2.1.0", AetherAboutInfo.VERSION_NAME)
    }
}
