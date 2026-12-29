package com.aether.os.feature.settings

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Gesture
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.aether.os.core.designsystem.AetherButton
import com.aether.os.core.designsystem.AetherButtonVariant
import com.aether.os.core.designsystem.AetherCard
import com.aether.os.core.designsystem.AetherChip
import com.aether.os.core.designsystem.AetherSectionHeader
import com.aether.os.core.designsystem.AetherSliderRow
import com.aether.os.core.designsystem.AetherStatusBadge
import com.aether.os.core.designsystem.AetherSwitchRow
import com.aether.os.core.designsystem.AetherTextField
import com.aether.os.core.model.AetherAboutInfo
import com.aether.os.core.model.AetherEngineRuntimeBudget
import com.aether.os.core.model.AetherSettings
import com.aether.os.core.model.AppearanceMode
import com.aether.os.core.model.GestureAction
import com.aether.os.core.model.PerformanceProfile
import com.aether.os.core.theme.AetherRadii
import com.aether.os.core.theme.AetherSpacing
import com.aether.os.core.theme.AetherThemeDefaults
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

enum class SettingsCategory(
    val title: String,
    val subtitle: String,
    val keywords: String,
    val icon: ImageVector
) {
    MODULES("Aether Modules", "Enable, suspend, or stop all 25 built-in modules", "modules toggle enable disable ambient capsule vault focus", Icons.Rounded.Extension),
    PERSONALIZATION("Personalization", "Themes, mode & visual atmosphere", "theme dark light amoled color", Icons.Rounded.Palette),
    HOME_SCREEN("Home Screen", "Grid, pages, dock & labels", "launcher pages columns dock margin spacing", Icons.Rounded.Home),
    LOCK_SCREEN("Lock Screen", "Clock style, weather strip & security", "lock clock date shortcut keyguard", Icons.Rounded.Lock),
    ICONS("Icons", "Shapes, glass, monochrome & creator", "icon pack monogram shadow scale", Icons.Rounded.Widgets),
    WIDGETS("Widgets", "Refresh cadence & glance cards", "widget refresh interval cache", Icons.Rounded.Widgets),
    GLASS_EFFECTS("Glass and Effects", "Blur, transparency, refraction & depth", "liquid frosted blur sheen transparency", Icons.Rounded.AutoAwesome),
    ANIMATIONS("Animations", "Fluid springs, ambient drift & motion", "animation speed spring reduced motion", Icons.Rounded.Animation),
    GESTURES("Gestures", "Swipe up, swipe down & double tap", "gesture swipe double tap drawer", Icons.Rounded.Gesture),
    CONTROL("Control", "Quick tiles, sliders & media card", "control center brightness volume wifi", Icons.Rounded.Tune),
    NOTIFICATIONS("Notifications", "Grouping, privacy & local history", "notification listener history privacy", Icons.Rounded.Notifications),
    PERFORMANCE("Performance", "Aether Engine: Lite, Balanced & Ultra", "engine lite balanced ultra cache memory battery", Icons.Rounded.Speed),
    ACCESSIBILITY("Accessibility", "Large text, high contrast & haptics", "contrast large text reduced motion talkback", Icons.Rounded.AccessibilityNew),
    BACKUP_RESTORE("Backup and Restore", "Export or restore all Aether settings", "backup restore json export import reset", Icons.Rounded.Backup),
    ABOUT("About Aether", "Version, changelog, licenses & GitHub", "about version build license github credits", Icons.Rounded.Info)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AetherSettingsScreen(
    settings: AetherSettings,
    engineBudget: AetherEngineRuntimeBudget,
    onUpdateSettings: ((AetherSettings) -> AetherSettings) -> Unit,
    onResetAll: () -> Unit,
    onClearCaches: () -> Unit,
    onNavigate: (String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val palette = AetherThemeDefaults.palette
    val json = remember { Json { prettyPrint = true; ignoreUnknownKeys = true; encodeDefaults = true } }

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<SettingsCategory?>(null) }
    var showRestoreDialog by remember { mutableStateOf(false) }
    var restoreJson by remember { mutableStateOf("") }

    val visibleCategories = remember(searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) SettingsCategory.entries
        else SettingsCategory.entries.filter {
            it.title.lowercase().contains(q) ||
                it.subtitle.lowercase().contains(q) ||
                it.keywords.lowercase().contains(q)
        }
    }

    if (showRestoreDialog) {
        AlertDialog(
            onDismissRequest = { showRestoreDialog = false },
            containerColor = palette.surfaceElevated,
            title = { Text("Restore Settings Backup", color = palette.textPrimary) },
            text = {
                AetherTextField(
                    value = restoreJson,
                    onValueChange = { restoreJson = it },
                    placeholder = "Paste exported AetherSettings JSON..."
                )
            },
            confirmButton = {
                AetherButton("Restore", onClick = {
                    try {
                        val decoded = json.decodeFromString<AetherSettings>(restoreJson.trim()).clamped()
                        onUpdateSettings { decoded }
                        onShowMessage("Aether settings restored from backup.")
                        restoreJson = ""
                        showRestoreDialog = false
                    } catch (_: Exception) {
                        onShowMessage("Invalid settings backup JSON.")
                    }
                })
            },
            dismissButton = {
                TextButton(onClick = { showRestoreDialog = false }) {
                    Text("Cancel", color = palette.textSecondary)
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(
            start = AetherSpacing.screenHorizontal,
            end = AetherSpacing.screenHorizontal,
            top = AetherSpacing.lg,
            bottom = 112.dp
        ),
        verticalArrangement = Arrangement.spacedBy(AetherSpacing.md)
    ) {
        item {
            AetherSectionHeader(
                title = "Aether Settings",
                subtitle = "Single hub for every theme, surface, engine & ecosystem option",
                trailing = {
                    AetherStatusBadge(engineBudget.profile.name)
                }
            )
        }

        item {
            AetherTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = "Search all 14 categories (e.g. blur, lite, dock)...",
                leadingIcon = Icons.Rounded.Search
            )
        }

        // Quick inline editor for selected category
        val active = selectedCategory
        if (active != null) {
            item {
                CategoryDetailCard(
                    category = active,
                    settings = settings,
                    engineBudget = engineBudget,
                    onUpdateSettings = onUpdateSettings,
                    onOpenRestore = { showRestoreDialog = true },
                    onExportBackup = {
                        val exported = json.encodeToString(settings)
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "Aether OS Settings Backup")
                            putExtra(Intent.EXTRA_TEXT, exported)
                        }
                        context.startActivity(Intent.createChooser(intent, "Export Aether Settings"))
                    },
                    onResetAll = onResetAll,
                    onClearCaches = onClearCaches,
                    onNavigate = onNavigate,
                    onOpenUrl = { url ->
                        try {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                        } catch (_: Exception) {
                            onShowMessage("Could not open link.")
                        }
                    },
                    onClose = { selectedCategory = null }
                )
            }
        }

        items(visibleCategories.size) { index ->
            val cat = visibleCategories[index]
            val isSelected = selectedCategory == cat
            AetherCard(
                modifier = Modifier.clickable {
                    selectedCategory = if (isSelected) null else cat
                }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(AetherRadii.sm))
                            .background(if (isSelected) palette.accent else palette.accent.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = cat.icon,
                            contentDescription = cat.title,
                            tint = if (isSelected) palette.onAccent else palette.accent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(Modifier.width(AetherSpacing.md))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(cat.title, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                        Text(cat.subtitle, style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
                    }
                    if (isSelected) {
                        AetherStatusBadge("Open")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CategoryDetailCard(
    category: SettingsCategory,
    settings: AetherSettings,
    engineBudget: AetherEngineRuntimeBudget,
    onUpdateSettings: ((AetherSettings) -> AetherSettings) -> Unit,
    onOpenRestore: () -> Unit,
    onExportBackup: () -> Unit,
    onResetAll: () -> Unit,
    onClearCaches: () -> Unit,
    onNavigate: (String) -> Unit,
    onOpenUrl: (String) -> Unit,
    onClose: () -> Unit
) {
    val palette = AetherThemeDefaults.palette

    AetherCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(category.title, style = MaterialTheme.typography.titleLarge, color = palette.accent)
            TextButton(onClick = onClose) { Text("Hide", color = palette.textSecondary) }
        }

        when (category) {
            SettingsCategory.MODULES -> {
                Text(
                    text = "${settings.modules.activeCount()}/25 active · ~${settings.modules.estimatedRamMb()} MB est. RAM",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )
                AetherButton("Manage All 25 Modules", onClick = { onNavigate("modules") }, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    AetherButton("Open Inbox", onClick = { onNavigate("inbox") }, variant = AetherButtonVariant.GLASS, modifier = Modifier.weight(1f))
                    AetherButton("Device Center", onClick = { onNavigate("device_center") }, variant = AetherButtonVariant.GLASS, modifier = Modifier.weight(1f))
                }
            }
            SettingsCategory.PERSONALIZATION -> {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppearanceMode.entries.forEach { mode ->
                        AetherChip(
                            label = mode.name.replace('_', ' '),
                            selected = settings.theme.appearanceMode == mode,
                            onClick = { onUpdateSettings { it.copy(theme = it.theme.copy(appearanceMode = mode)) } }
                        )
                    }
                }
                AetherButton("Open Aether Studio", onClick = { onNavigate("studio") }, modifier = Modifier.fillMaxWidth())
            }
            SettingsCategory.HOME_SCREEN -> {
                AetherSliderRow(
                    label = "Grid Columns",
                    valueLabel = "${settings.home.gridColumns}",
                    value = settings.home.gridColumns.toFloat(),
                    valueRange = 3f..6f,
                    onValueChange = { v -> onUpdateSettings { it.copy(home = it.home.copy(gridColumns = v.toInt())) } }
                )
                AetherSwitchRow("Show Dock", checked = settings.home.showDock, onCheckedChange = { v ->
                    onUpdateSettings { it.copy(home = it.home.copy(showDock = v)) }
                })
                AetherButton("Open Aether Home", onClick = { onNavigate("home") }, variant = AetherButtonVariant.GLASS)
            }
            SettingsCategory.LOCK_SCREEN -> {
                AetherSwitchRow("Weather Strip", checked = settings.lock.showWeatherStrip, onCheckedChange = { v ->
                    onUpdateSettings { it.copy(lock = it.lock.copy(showWeatherStrip = v)) }
                })
                AetherSwitchRow("Depth Aura Effect", checked = settings.lock.depthEffectEnabled, onCheckedChange = { v ->
                    onUpdateSettings { it.copy(lock = it.lock.copy(depthEffectEnabled = v)) }
                })
                AetherButton("Customize Lock Screen", onClick = { onNavigate("lock") }, variant = AetherButtonVariant.GLASS)
            }
            SettingsCategory.ICONS -> {
                AetherSliderRow(
                    label = "Icon Scale",
                    valueLabel = "${(settings.icons.globalStyle.scale * 100).toInt()}%",
                    value = settings.icons.globalStyle.scale,
                    valueRange = 0.75f..1.25f,
                    onValueChange = { v ->
                        onUpdateSettings { it.copy(icons = it.icons.copy(globalStyle = it.icons.globalStyle.copy(scale = v))) }
                    }
                )
                AetherButton("Open Icon Creator", onClick = { onNavigate("icons") }, variant = AetherButtonVariant.GLASS)
            }
            SettingsCategory.WIDGETS -> {
                AetherSliderRow(
                    label = "Widget Refresh Interval",
                    valueLabel = "${settings.engine.widgetRefreshIntervalMinutes} min",
                    value = settings.engine.widgetRefreshIntervalMinutes.toFloat(),
                    valueRange = 5f..180f,
                    onValueChange = { v ->
                        onUpdateSettings { it.copy(engine = it.engine.copy(widgetRefreshIntervalMinutes = v.toInt())) }
                    }
                )
                Text(
                    text = "Effective cadence under ${engineBudget.profile.name}: every ${engineBudget.widgetRefreshMinutes} min.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )
            }
            SettingsCategory.GLASS_EFFECTS -> {
                AetherSwitchRow("Master Glass Effects", checked = settings.glass.effectsEnabled, onCheckedChange = { v ->
                    onUpdateSettings { it.copy(glass = it.glass.copy(effectsEnabled = v)) }
                })
                AetherSliderRow(
                    label = "Transparency",
                    valueLabel = "${(settings.glass.transparency * 100).toInt()}%",
                    value = settings.glass.transparency,
                    valueRange = 0.05f..0.85f,
                    onValueChange = { v -> onUpdateSettings { it.copy(glass = it.glass.copy(transparency = v)) } }
                )
                AetherSliderRow(
                    label = "Blur Radius",
                    valueLabel = "${settings.glass.blurRadiusDp.toInt()} dp",
                    value = settings.glass.blurRadiusDp,
                    valueRange = 0f..48f,
                    onValueChange = { v -> onUpdateSettings { it.copy(glass = it.glass.copy(blurRadiusDp = v)) } }
                )
            }
            SettingsCategory.ANIMATIONS -> {
                AetherSwitchRow("Rich Spring Animations", checked = settings.engine.allowRichAnimations, onCheckedChange = { v ->
                    onUpdateSettings { it.copy(engine = it.engine.copy(allowRichAnimations = v)) }
                })
                AetherSwitchRow("Ambient Backdrop Motion", checked = settings.engine.allowAmbientBackdrop, onCheckedChange = { v ->
                    onUpdateSettings { it.copy(engine = it.engine.copy(allowAmbientBackdrop = v)) }
                })
                Text(
                    text = "Current animation scale: ${"%.2f".format(engineBudget.animationScale)}×",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )
            }
            SettingsCategory.GESTURES -> {
                Text("Swipe Up Action", style = MaterialTheme.typography.labelLarge, color = palette.textPrimary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    GestureAction.entries.forEach { act ->
                        AetherChip(
                            label = act.name.replace('_', ' '),
                            selected = settings.home.swipeUpAction == act,
                            onClick = { onUpdateSettings { it.copy(home = it.home.copy(swipeUpAction = act)) } }
                        )
                    }
                }
                Text("Double Tap Action", style = MaterialTheme.typography.labelLarge, color = palette.textPrimary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    GestureAction.entries.forEach { act ->
                        AetherChip(
                            label = act.name.replace('_', ' '),
                            selected = settings.home.doubleTapAction == act,
                            onClick = { onUpdateSettings { it.copy(home = it.home.copy(doubleTapAction = act)) } }
                        )
                    }
                }
            }
            SettingsCategory.CONTROL -> {
                AetherSwitchRow("Show Media Card", checked = settings.control.showMediaCard, onCheckedChange = { v ->
                    onUpdateSettings { it.copy(control = it.control.copy(showMediaCard = v)) }
                })
                AetherButton("Open Aether Control", onClick = { onNavigate("control") }, variant = AetherButtonVariant.GLASS)
            }
            SettingsCategory.NOTIFICATIONS -> {
                AetherSwitchRow("Hide Sensitive Previews", checked = settings.notifications.hideSensitivePreviews, onCheckedChange = { v ->
                    onUpdateSettings { it.copy(notifications = it.notifications.copy(hideSensitivePreviews = v)) }
                })
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    AetherButton("Open Aether Inbox", onClick = { onNavigate("inbox") }, modifier = Modifier.weight(1f))
                    AetherButton("Notifications", onClick = { onNavigate("notifications") }, variant = AetherButtonVariant.GLASS, modifier = Modifier.weight(1f))
                }
            }
            SettingsCategory.PERFORMANCE -> {
                Text("Aether Engine Profile", style = MaterialTheme.typography.labelLarge, color = palette.textPrimary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PerformanceProfile.entries.forEach { profile ->
                        AetherChip(
                            label = profile.name,
                            selected = settings.engine.profile == profile,
                            onClick = { onUpdateSettings { it.copy(engine = it.engine.copy(profile = profile)) } }
                        )
                    }
                }
                Text(
                    text = "Effective: blur ${engineBudget.effectiveBlurRadiusDp.toInt()}dp · reflections ${(engineBudget.effectiveReflectionStrength * 100).toInt()}% · cache ${engineBudget.cacheBudgetMb}MB · widget ${engineBudget.widgetRefreshMinutes}m",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )
                AetherSwitchRow("Allow Live Blur", checked = settings.engine.allowLiveBlur, onCheckedChange = { v ->
                    onUpdateSettings { it.copy(engine = it.engine.copy(allowLiveBlur = v)) }
                })
                AetherSwitchRow("Allow Reflections", checked = settings.engine.allowReflections, onCheckedChange = { v ->
                    onUpdateSettings { it.copy(engine = it.engine.copy(allowReflections = v)) }
                })
                AetherSwitchRow("Allow Refraction", checked = settings.engine.allowRefraction, onCheckedChange = { v ->
                    onUpdateSettings { it.copy(engine = it.engine.copy(allowRefraction = v)) }
                })
                AetherSwitchRow("Throttle Background Work", checked = settings.engine.throttleInBackground, onCheckedChange = { v ->
                    onUpdateSettings { it.copy(engine = it.engine.copy(throttleInBackground = v)) }
                })
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    AetherButton("Device Center", onClick = { onNavigate("device_center") }, variant = AetherButtonVariant.GLASS, modifier = Modifier.weight(1f))
                    AetherButton("Clear Caches", onClick = onClearCaches, variant = AetherButtonVariant.SECONDARY, modifier = Modifier.weight(1f))
                }
            }
            SettingsCategory.ACCESSIBILITY -> {
                AetherSwitchRow("Large Text (1.15×)", checked = settings.theme.largeText, onCheckedChange = { v ->
                    onUpdateSettings { it.copy(theme = it.theme.copy(largeText = v)) }
                })
                AetherSwitchRow("High Contrast", checked = settings.theme.highContrast, onCheckedChange = { v ->
                    onUpdateSettings { it.copy(theme = it.theme.copy(highContrast = v)) }
                })
                AetherSwitchRow("Reduced Motion", checked = settings.theme.reducedMotion, onCheckedChange = { v ->
                    onUpdateSettings { it.copy(theme = it.theme.copy(reducedMotion = v)) }
                })
                AetherSwitchRow("Haptic Feedback", checked = settings.hapticsEnabled, onCheckedChange = { v ->
                    onUpdateSettings { it.copy(hapticsEnabled = v) }
                })
            }
            SettingsCategory.BACKUP_RESTORE -> {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    AetherButton("Export JSON", onClick = onExportBackup, modifier = Modifier.weight(1f))
                    AetherButton("Restore JSON", onClick = onOpenRestore, variant = AetherButtonVariant.GLASS, modifier = Modifier.weight(1f))
                }
                AetherButton("Reset All Defaults", onClick = onResetAll, variant = AetherButtonVariant.SECONDARY, modifier = Modifier.fillMaxWidth())
            }
            SettingsCategory.ABOUT -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    AetherLogoMark()
                    Column {
                        Text(AetherAboutInfo.APP_NAME, style = MaterialTheme.typography.headlineMedium, color = palette.textPrimary)
                        Text(
                            text = "v${AetherAboutInfo.VERSION_NAME} (Build ${AetherAboutInfo.BUILD_NUMBER})",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.accent
                        )
                        Text(AetherAboutInfo.RELEASE_CHANNEL, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text("Changelog", style = MaterialTheme.typography.labelLarge, color = palette.textPrimary)
                AetherAboutInfo.changelog.forEach { (ver, desc) ->
                    Text("• $ver: $desc", style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
                }
                Text("Credits & Acknowledgements", style = MaterialTheme.typography.labelLarge, color = palette.textPrimary)
                AetherAboutInfo.credits.forEach { c ->
                    Text("• $c", style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
                }
                Text("Open-Source Licenses", style = MaterialTheme.typography.labelLarge, color = palette.textPrimary)
                AetherAboutInfo.licenses.forEach { (lib, lic) ->
                    Text("• $lib — $lic", style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AetherButton("GitHub Repo", onClick = { onOpenUrl(AetherAboutInfo.REPO_URL) }, variant = AetherButtonVariant.GLASS, modifier = Modifier.weight(1f))
                    AetherButton("Report Issue", onClick = { onOpenUrl(AetherAboutInfo.ISSUES_URL) }, variant = AetherButtonVariant.SECONDARY, modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun AetherLogoMark() {
    val palette = AetherThemeDefaults.palette
    Box(
        modifier = Modifier
            .size(56.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.linearGradient(listOf(palette.gradientStart, palette.gradientEnd))),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(30.dp)) {
            val w = size.width
            val h = size.height
            val path = Path().apply {
                moveTo(w * 0.5f, 0f)
                lineTo(w, h)
                lineTo(w * 0.78f, h)
                lineTo(w * 0.5f, h * 0.42f)
                lineTo(w * 0.22f, h)
                lineTo(0f, h)
                close()
            }
            drawPath(path, Color.White)
            drawRect(
                color = palette.accent,
                topLeft = androidx.compose.ui.geometry.Offset(w * 0.30f, h * 0.68f),
                size = androidx.compose.ui.geometry.Size(w * 0.40f, h * 0.14f)
            )
        }
    }
}
