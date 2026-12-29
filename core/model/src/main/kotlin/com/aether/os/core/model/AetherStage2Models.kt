package com.aether.os.core.model

import kotlinx.serialization.Serializable

// -------------------- AETHER HOME --------------------

@Serializable
enum class DrawerSortMode {
    A_Z,
    Z_A,
    CATEGORY,
    RECENT
}

@Serializable
enum class GestureAction {
    OPEN_APP_DRAWER,
    OPEN_SEARCH,
    OPEN_STUDIO,
    OPEN_LOCK_PREVIEW,
    NONE
}

@Serializable
enum class WallpaperSource {
    AMBIENT_THEME,
    GRADIENT_PRESET,
    CUSTOM_URI
}

@Serializable
data class HomeFolder(
    val id: String,
    val name: String,
    val packageNames: List<String> = emptyList(),
    val pageIndex: Int = 0
)

@Serializable
data class HomeShortcutItem(
    val packageName: String,
    val label: String,
    val pageIndex: Int = 0,
    val inDock: Boolean = false
)

@Serializable
data class PinnedWidgetItem(
    val appWidgetId: Int,
    val label: String,
    val pageIndex: Int = 0
)

@Serializable
data class AetherHomeConfig(
    val gridColumns: Int = 4,
    val gridRows: Int = 5,
    val horizontalMarginDp: Float = 18f,
    val itemSpacingDp: Float = 12f,
    val pageCount: Int = 2,
    val showDock: Boolean = true,
    val showDockLabels: Boolean = false,
    val showHomeLabels: Boolean = true,
    val dockMaxItems: Int = 4,
    val drawerSortMode: DrawerSortMode = DrawerSortMode.A_Z,
    val swipeUpAction: GestureAction = GestureAction.OPEN_APP_DRAWER,
    val swipeDownAction: GestureAction = GestureAction.OPEN_SEARCH,
    val doubleTapAction: GestureAction = GestureAction.OPEN_LOCK_PREVIEW,
    val wallpaperSource: WallpaperSource = WallpaperSource.AMBIENT_THEME,
    val wallpaperPresetId: String = "aurora_drift",
    val customWallpaperUri: String? = null,
    val pinnedItems: List<HomeShortcutItem> = emptyList(),
    val folders: List<HomeFolder> = emptyList(),
    val widgets: List<PinnedWidgetItem> = emptyList(),
    val recentLaunches: Map<String, Long> = emptyMap(),
    val folderGlassStyle: AetherCardStyle = AetherCardStyle.LIQUID_GLASS
) {
    fun clamped(): AetherHomeConfig = copy(
        gridColumns = gridColumns.coerceIn(3, 6),
        gridRows = gridRows.coerceIn(4, 7),
        horizontalMarginDp = horizontalMarginDp.coerceIn(8f, 36f),
        itemSpacingDp = itemSpacingDp.coerceIn(6f, 24f),
        pageCount = pageCount.coerceIn(1, 5),
        dockMaxItems = dockMaxItems.coerceIn(3, 6)
    )
}

// -------------------- AETHER ICONS --------------------

@Serializable
enum class AetherIconShape {
    ROUNDED_SQUARE,
    SQUIRCLE,
    CIRCLE,
    TEARDROP,
    HEXAGON,
    PILL
}

@Serializable
enum class AetherIconStyle {
    ORIGINAL,
    FLAT,
    GLOSSY,
    MONOCHROME,
    TRANSLUCENT,
    LIQUID_GLASS,
    GRADIENT
}

@Serializable
data class IconStyleSpec(
    val shape: AetherIconShape = AetherIconShape.SQUIRCLE,
    val style: AetherIconStyle = AetherIconStyle.LIQUID_GLASS,
    val scale: Float = 1.0f,
    val shadowIntensity: Float = 0.45f,
    val showLabel: Boolean = true,
    val primaryColorHex: String = "#60A5FA",
    val secondaryColorHex: String = "#818CF8",
    val customGlyph: String? = null,
    val customMonogram: String? = null,
    val customImageUri: String? = null,
    val iconPackPackage: String? = null
) {
    fun clamped(): IconStyleSpec = copy(
        scale = scale.coerceIn(0.75f, 1.25f),
        shadowIntensity = shadowIntensity.coerceIn(0f, 1f)
    )
}

@Serializable
data class AetherIconsConfig(
    val globalStyle: IconStyleSpec = IconStyleSpec(),
    val perAppOverrides: Map<String, IconStyleSpec> = emptyMap(),
    val selectedIconPackPackage: String? = null,
    val labelSizeSp: Float = 11.5f
) {
    fun effectiveStyleFor(packageName: String): IconStyleSpec =
        (perAppOverrides[packageName] ?: globalStyle).clamped()

    fun clamped(): AetherIconsConfig = copy(
        globalStyle = globalStyle.clamped(),
        perAppOverrides = perAppOverrides.mapValues { it.value.clamped() },
        labelSizeSp = labelSizeSp.coerceIn(9.5f, 14.5f)
    )
}

// -------------------- AETHER STUDIO --------------------

@Serializable
data class AetherThemeBundle(
    val id: String,
    val name: String,
    val author: String = "Aether User",
    val schemaVersion: Int = 2,
    val createdAtMs: Long = 0L,
    val description: String = "",
    val themeId: String = "midnight",
    val wallpaperPresetId: String = "aurora_drift",
    val customAccentHex: String? = null,
    val customSecondaryAccentHex: String? = null,
    val glass: AetherGlassConfig = AetherGlassConfig(),
    val cardStyle: AetherCardStyle = AetherCardStyle.LIQUID_GLASS,
    val folderGlassStyle: AetherCardStyle = AetherCardStyle.LIQUID_GLASS,
    val defaultIconStyle: IconStyleSpec = IconStyleSpec(),
    val lockClockStyle: LockClockStyle = LockClockStyle.LIQUID_GLASS,
    val largeText: Boolean = false,
    val reducedMotion: Boolean = false
)

@Serializable
data class AetherStudioConfig(
    val savedBundles: List<AetherThemeBundle> = emptyList(),
    val activeBundleId: String? = null
)

// -------------------- AETHER LOCK --------------------

@Serializable
enum class LockClockStyle {
    STACKED_MINIMAL,
    LIQUID_GLASS,
    EDITORIAL,
    COMPACT_LEFT
}

@Serializable
enum class LockClockPosition {
    TOP,
    CENTER,
    BOTTOM
}

@Serializable
enum class LockDateFormat {
    FULL_WEEKDAY,
    COMPACT,
    ISO
}

@Serializable
enum class LockShortcutType {
    CAMERA,
    FLASHLIGHT,
    AETHER_NOTES,
    AETHER_FLOW,
    UNLOCK
}

@Serializable
data class AetherLockConfig(
    val clockStyle: LockClockStyle = LockClockStyle.LIQUID_GLASS,
    val clockPosition: LockClockPosition = LockClockPosition.TOP,
    val clockScale: Float = 1.0f,
    val boldClock: Boolean = true,
    val dateFormat: LockDateFormat = LockDateFormat.FULL_WEEKDAY,
    val showWeatherStrip: Boolean = true,
    val showQuickWidgets: Boolean = true,
    val depthEffectEnabled: Boolean = true,
    val glassIntensity: Float = 0.72f,
    val wallpaperPresetId: String = "midnight_horizon",
    val leftShortcut: LockShortcutType = LockShortcutType.FLASHLIGHT,
    val rightShortcut: LockShortcutType = LockShortcutType.CAMERA
) {
    fun clamped(): AetherLockConfig = copy(
        clockScale = clockScale.coerceIn(0.75f, 1.35f),
        glassIntensity = glassIntensity.coerceIn(0.1f, 1.0f)
    )
}

object AetherWallpaperPresets {
    data class Preset(
        val id: String,
        val name: String,
        val startHex: String,
        val midHex: String,
        val endHex: String
    )

    val all: List<Preset> = listOf(
        Preset("aurora_drift", "Aurora Drift", "#071426", "#0E4A5C", "#3B1D6E"),
        Preset("midnight_horizon", "Midnight Horizon", "#040914", "#102448", "#1E3A8A"),
        Preset("violet_silk", "Violet Silk", "#120821", "#3B155E", "#831843"),
        Preset("arctic_glass", "Arctic Glass", "#E0F2FE", "#BAE6FD", "#C7D2FE"),
        Preset("sage_mist", "Sage Mist", "#E6F4EE", "#C6E7D9", "#BAE6FD"),
        Preset("obsidian_carbon", "Obsidian Carbon", "#000000", "#0F172A", "#1E1B4B")
    )

    fun findById(id: String): Preset = all.firstOrNull { it.id == id } ?: all.first()
}

object AetherThemeContract {
    const val AUTHORITY = "com.aether.os.theme"
    const val ACTIVE_URI = "content://$AUTHORITY/active"
    const val MIME_TYPE = "application/vnd.aether.theme+json"
    const val COLUMN_BUNDLE_JSON = "bundle_json"
    const val COLUMN_THEME_ID = "theme_id"
    const val COLUMN_UPDATED_AT = "updated_at"
}
