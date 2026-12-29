package com.aether.os.feature.studio

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Share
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.aether.os.core.designsystem.AetherButton
import com.aether.os.core.designsystem.AetherButtonVariant
import com.aether.os.core.designsystem.AetherCard
import com.aether.os.core.designsystem.AetherChip
import com.aether.os.core.designsystem.AetherGlassSurface
import com.aether.os.core.designsystem.AetherSectionHeader
import com.aether.os.core.designsystem.AetherSliderRow
import com.aether.os.core.designsystem.AetherStatusBadge
import com.aether.os.core.designsystem.AetherSwitchRow
import com.aether.os.core.designsystem.AetherTextField
import com.aether.os.core.model.AetherCardStyle
import com.aether.os.core.model.AetherIconShape
import com.aether.os.core.model.AetherIconStyle
import com.aether.os.core.model.AetherResult
import com.aether.os.core.model.AetherSettings
import com.aether.os.core.model.AetherThemeBundle
import com.aether.os.core.model.AetherWallpaperPresets
import com.aether.os.core.model.AppearanceMode
import com.aether.os.core.model.LockClockStyle
import com.aether.os.core.theme.AetherColorMath
import com.aether.os.core.theme.AetherRadii
import com.aether.os.core.theme.AetherSpacing
import com.aether.os.core.theme.AetherThemeCatalog
import com.aether.os.core.theme.AetherThemeDefaults
import java.util.UUID

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AetherStudioScreen(
    settings: AetherSettings,
    onUpdateSettings: ((AetherSettings) -> AetherSettings) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val palette = AetherThemeDefaults.palette

    var draftName by remember { mutableStateOf("My Aether Theme") }
    var draftThemeId by remember(settings.theme.activeThemeId) { mutableStateOf(settings.theme.activeThemeId) }
    var draftWallpaperId by remember(settings.home.wallpaperPresetId) { mutableStateOf(settings.home.wallpaperPresetId) }
    var draftCardStyle by remember(settings.theme.cardStyle) { mutableStateOf(settings.theme.cardStyle) }
    var draftFolderStyle by remember(settings.home.folderGlassStyle) { mutableStateOf(settings.home.folderGlassStyle) }
    var draftIconStyle by remember(settings.icons.globalStyle.style) { mutableStateOf(settings.icons.globalStyle.style) }
    var draftIconShape by remember(settings.icons.globalStyle.shape) { mutableStateOf(settings.icons.globalStyle.shape) }
    var draftClockStyle by remember(settings.lock.clockStyle) { mutableStateOf(settings.lock.clockStyle) }
    var draftTransparency by remember(settings.glass.transparency) { mutableStateOf(settings.glass.transparency) }
    var draftBlur by remember(settings.glass.blurRadiusDp) { mutableStateOf(settings.glass.blurRadiusDp) }
    var draftLargeText by remember(settings.theme.largeText) { mutableStateOf(settings.theme.largeText) }
    var draftReducedMotion by remember(settings.theme.reducedMotion) { mutableStateOf(settings.theme.reducedMotion) }

    var showImportDialog by remember { mutableStateOf(false) }
    var importJsonText by remember { mutableStateOf("") }
    var renamingBundle by remember { mutableStateOf<AetherThemeBundle?>(null) }
    var renameText by remember { mutableStateOf("") }

    fun applyBundle(bundle: AetherThemeBundle) {
        onUpdateSettings { current ->
            current.copy(
                theme = current.theme.copy(
                    activeThemeId = bundle.themeId,
                    appearanceMode = AppearanceMode.MANUAL,
                    cardStyle = bundle.cardStyle,
                    largeText = bundle.largeText,
                    reducedMotion = bundle.reducedMotion
                ),
                glass = bundle.glass.clamped(),
                home = current.home.copy(
                    wallpaperPresetId = bundle.wallpaperPresetId,
                    folderGlassStyle = bundle.folderGlassStyle
                ),
                icons = current.icons.copy(globalStyle = bundle.defaultIconStyle.clamped()),
                lock = current.lock.copy(
                    clockStyle = bundle.lockClockStyle,
                    wallpaperPresetId = bundle.wallpaperPresetId
                ),
                studio = current.studio.copy(activeBundleId = bundle.id)
            )
        }
        onShowMessage("Applied theme bundle: ${bundle.name}")
    }

    fun buildDraftBundle(): AetherThemeBundle = AetherThemeBundle(
        id = UUID.randomUUID().toString(),
        name = draftName.trim().ifBlank { "Untitled Theme" },
        createdAtMs = System.currentTimeMillis(),
        themeId = draftThemeId,
        wallpaperPresetId = draftWallpaperId,
        glass = settings.glass.copy(
            transparency = draftTransparency,
            blurRadiusDp = draftBlur
        ).clamped(),
        cardStyle = draftCardStyle,
        folderGlassStyle = draftFolderStyle,
        defaultIconStyle = settings.icons.globalStyle.copy(
            style = draftIconStyle,
            shape = draftIconShape
        ).clamped(),
        lockClockStyle = draftClockStyle,
        largeText = draftLargeText,
        reducedMotion = draftReducedMotion
    )

    if (showImportDialog) {
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            containerColor = palette.surfaceElevated,
            title = { Text("Import Theme Bundle JSON", color = palette.textPrimary) },
            text = {
                AetherTextField(
                    value = importJsonText,
                    onValueChange = { importJsonText = it },
                    placeholder = "Paste exported Aether theme JSON..."
                )
            },
            confirmButton = {
                AetherButton(
                    text = "Import",
                    onClick = {
                        when (val result = AetherThemeBundleCodec.importJson(importJsonText)) {
                            is AetherResult.Success -> {
                                val imported = result.data.copy(id = UUID.randomUUID().toString())
                                onUpdateSettings {
                                    it.copy(studio = it.studio.copy(savedBundles = listOf(imported) + it.studio.savedBundles))
                                }
                                applyBundle(imported)
                                importJsonText = ""
                                showImportDialog = false
                            }
                            is AetherResult.Failure -> {
                                onShowMessage(result.error.userMessage)
                            }
                        }
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { showImportDialog = false }) {
                    Text("Cancel", color = palette.textSecondary)
                }
            }
        )
    }

    val targetRename = renamingBundle
    if (targetRename != null) {
        AlertDialog(
            onDismissRequest = { renamingBundle = null },
            containerColor = palette.surfaceElevated,
            title = { Text("Rename Theme Bundle", color = palette.textPrimary) },
            text = {
                AetherTextField(
                    value = renameText,
                    onValueChange = { renameText = it },
                    placeholder = "New name"
                )
            },
            confirmButton = {
                AetherButton(
                    text = "Save",
                    onClick = {
                        val cleaned = renameText.trim()
                        if (cleaned.isNotEmpty()) {
                            onUpdateSettings { current ->
                                current.copy(
                                    studio = current.studio.copy(
                                        savedBundles = current.studio.savedBundles.map { b ->
                                            if (b.id == targetRename.id) b.copy(name = cleaned) else b
                                        }
                                    )
                                )
                            }
                        }
                        renamingBundle = null
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { renamingBundle = null }) {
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
        verticalArrangement = Arrangement.spacedBy(AetherSpacing.lg)
    ) {
        item {
            AetherSectionHeader(
                title = "Aether Studio",
                subtitle = "Create, preview, save, import, export & share complete themes",
                trailing = {
                    AetherButton(
                        text = "Import",
                        onClick = { showImportDialog = true },
                        variant = AetherButtonVariant.GLASS
                    )
                }
            )
        }

        // Live preview card
        item {
            val preset = AetherWallpaperPresets.findById(draftWallpaperId)
            val themeDef = AetherThemeCatalog.findById(draftThemeId)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(AetherRadii.xl))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                AetherColorMath.parseHex(preset.startHex),
                                AetherColorMath.parseHex(preset.midHex),
                                AetherColorMath.parseHex(preset.endHex)
                            )
                        )
                    )
                    .padding(AetherSpacing.md)
            ) {
                AetherGlassSurface(
                    modifier = Modifier.fillMaxWidth(),
                    overrideConfig = settings.glass.copy(
                        transparency = draftTransparency,
                        blurRadiusDp = draftBlur
                    ),
                    contentPadding = AetherSpacing.md
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        AetherStatusBadge(text = "LIVE BUNDLE PREVIEW")
                        Text(
                            text = draftName.ifBlank { "Untitled Theme" },
                            style = MaterialTheme.typography.headlineMedium,
                            color = palette.textPrimary
                        )
                        Text(
                            text = "${themeDef.name} · ${preset.name} · ${draftIconStyle.name.replace('_', ' ')} Icons · ${draftClockStyle.name.replace('_', ' ')} Clock",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textSecondary
                        )
                    }
                }
            }
        }

        // Editor Controls
        item {
            AetherCard {
                AetherTextField(
                    value = draftName,
                    onValueChange = { draftName = it },
                    placeholder = "Theme bundle name"
                )
                Spacer(Modifier.height(4.dp))
                Text("Base Color Palette", style = MaterialTheme.typography.labelLarge, color = palette.textPrimary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AetherThemeCatalog.allThemes.forEach { theme ->
                        val active = draftThemeId == theme.id
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(AetherRadii.pill))
                                .background(if (active) palette.accent.copy(alpha = 0.22f) else palette.surfaceElevated.copy(alpha = 0.6f))
                                .border(
                                    width = if (active) 1.5.dp else 1.dp,
                                    color = if (active) palette.accent else palette.border.copy(alpha = 0.6f),
                                    shape = RoundedCornerShape(AetherRadii.pill)
                                )
                                .clickable { draftThemeId = theme.id }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .background(AetherColorMath.parseHex(theme.backgroundHex))
                                    .border(2.dp, AetherColorMath.parseHex(theme.accentHex), CircleShape)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(theme.name, style = MaterialTheme.typography.labelSmall, color = palette.textPrimary)
                        }
                    }
                }

                Spacer(Modifier.height(4.dp))
                Text("Wallpaper Preset", style = MaterialTheme.typography.labelLarge, color = palette.textPrimary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AetherWallpaperPresets.all.forEach { preset ->
                        AetherChip(
                            label = preset.name,
                            selected = draftWallpaperId == preset.id,
                            onClick = { draftWallpaperId = preset.id }
                        )
                    }
                }

                Text("Card & Folder Style", style = MaterialTheme.typography.labelLarge, color = palette.textPrimary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AetherCardStyle.entries.forEach { style ->
                        AetherChip(
                            label = style.name.replace('_', ' '),
                            selected = draftCardStyle == style,
                            onClick = {
                                draftCardStyle = style
                                draftFolderStyle = style
                            }
                        )
                    }
                }

                Text("Default Icons & Lock Clock", style = MaterialTheme.typography.labelLarge, color = palette.textPrimary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AetherIconStyle.entries.forEach { s ->
                        AetherChip(
                            label = s.name.replace('_', ' '),
                            selected = draftIconStyle == s,
                            onClick = { draftIconStyle = s }
                        )
                    }
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AetherIconShape.entries.forEach { sh ->
                        AetherChip(
                            label = sh.name.replace('_', ' '),
                            selected = draftIconShape == sh,
                            onClick = { draftIconShape = sh }
                        )
                    }
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LockClockStyle.entries.forEach { ck ->
                        AetherChip(
                            label = ck.name.replace('_', ' '),
                            selected = draftClockStyle == ck,
                            onClick = { draftClockStyle = ck }
                        )
                    }
                }

                AetherSliderRow(
                    label = "Glass Transparency",
                    valueLabel = "${(draftTransparency * 100).toInt()}%",
                    value = draftTransparency,
                    valueRange = 0.05f..0.85f,
                    onValueChange = { draftTransparency = it }
                )
                AetherSliderRow(
                    label = "Glass Blur Radius",
                    valueLabel = "${draftBlur.toInt()} dp",
                    value = draftBlur,
                    valueRange = 0f..48f,
                    onValueChange = { draftBlur = it }
                )
                AetherSwitchRow(
                    title = "Large Text (1.15×)",
                    checked = draftLargeText,
                    onCheckedChange = { draftLargeText = it }
                )
                AetherSwitchRow(
                    title = "Reduced Motion",
                    checked = draftReducedMotion,
                    onCheckedChange = { draftReducedMotion = it }
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    AetherButton(
                        text = "Save & Apply",
                        onClick = {
                            val bundle = buildDraftBundle()
                            onUpdateSettings {
                                it.copy(studio = it.studio.copy(savedBundles = listOf(bundle) + it.studio.savedBundles))
                            }
                            applyBundle(bundle)
                        },
                        leadingIcon = Icons.Rounded.Add,
                        modifier = Modifier.weight(1f)
                    )
                    AetherButton(
                        text = "Share JSON",
                        onClick = {
                            val json = AetherThemeBundleCodec.exportJson(buildDraftBundle())
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "Aether Theme Bundle")
                                putExtra(Intent.EXTRA_TEXT, json)
                            }
                            context.startActivity(Intent.createChooser(intent, "Share Aether Theme"))
                        },
                        variant = AetherButtonVariant.GLASS,
                        leadingIcon = Icons.Rounded.Share
                    )
                }
            }
        }

        // Saved Theme Bundles
        item {
            AetherSectionHeader(
                title = "Saved Themes (${settings.studio.savedBundles.size})",
                subtitle = "Published to content://com.aether.os.theme/active for ecosystem apps"
            )
        }

        if (settings.studio.savedBundles.isEmpty()) {
            item {
                AetherCard {
                    Text(
                        text = "No custom bundles saved yet. Configure the studio above and tap Save & Apply.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary
                    )
                }
            }
        } else {
            items(settings.studio.savedBundles.size) { index ->
                val bundle = settings.studio.savedBundles[index]
                val isActive = settings.studio.activeBundleId == bundle.id
                AetherCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(bundle.name, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                            Text(
                                text = "${bundle.themeId} · ${bundle.defaultIconStyle.style.name.replace('_', ' ')}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textSecondary
                            )
                        }
                        if (isActive) {
                            AetherStatusBadge("Active", palette.success)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AetherButton(
                            text = "Apply",
                            onClick = { applyBundle(bundle) },
                            modifier = Modifier.weight(1f)
                        )
                        AetherButton(
                            text = "Rename",
                            onClick = {
                                renameText = bundle.name
                                renamingBundle = bundle
                            },
                            variant = AetherButtonVariant.SECONDARY
                        )
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(palette.surfaceElevated)
                                .clickable {
                                    val dup = bundle.copy(
                                        id = UUID.randomUUID().toString(),
                                        name = "${bundle.name} Copy"
                                    )
                                    onUpdateSettings {
                                        it.copy(studio = it.studio.copy(savedBundles = listOf(dup) + it.studio.savedBundles))
                                    }
                                    onShowMessage("Duplicated ${bundle.name}")
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.ContentCopy, "Duplicate", tint = palette.textPrimary, modifier = Modifier.size(18.dp))
                        }
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(palette.error.copy(alpha = 0.16f))
                                .clickable {
                                    onUpdateSettings {
                                        it.copy(
                                            studio = it.studio.copy(
                                                savedBundles = it.studio.savedBundles.filterNot { b -> b.id == bundle.id },
                                                activeBundleId = if (it.studio.activeBundleId == bundle.id) null else it.studio.activeBundleId
                                            )
                                        )
                                    }
                                    onShowMessage("Deleted ${bundle.name}")
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Delete, "Delete", tint = palette.error, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}
