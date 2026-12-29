package com.aether.os.feature.icons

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.aether.os.core.model.AetherIconShape
import com.aether.os.core.model.AetherIconStyle
import com.aether.os.core.model.AetherIconsConfig
import com.aether.os.core.theme.AetherColorMath
import com.aether.os.core.theme.AetherSpacing
import com.aether.os.core.theme.AetherThemeDefaults

private val iconColorSwatches = listOf(
    "#60A5FA", "#38BDF8", "#2DD4BF", "#34D399",
    "#A78BFA", "#C084FC", "#F472B6", "#FB7185",
    "#FBBF24", "#FB923C", "#E2E8F0", "#1F2937"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AetherIconsScreen(
    config: AetherIconsConfig,
    installedApps: List<Pair<String, String>>,
    onUpdateConfig: (AetherIconsConfig) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val palette = AetherThemeDefaults.palette
    val iconPacks = remember { IconPackScanner.discover(context) }

    var editingTargetPkg by remember { mutableStateOf<String?>(null) } // null = Global default
    var draft by remember(editingTargetPkg, config) {
        mutableStateOf(
            if (editingTargetPkg == null) config.globalStyle
            else config.effectiveStyleFor(editingTargetPkg ?: "")
        )
    }
    var monogramInput by remember(editingTargetPkg) {
        mutableStateOf(draft.customMonogram.orEmpty())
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
                title = "Aether Icons",
                subtitle = "Mix shapes, styles, glass, glossy, monochrome, or craft custom icons"
            )
        }

        // Target selector (Global vs individual app for mixed styles!)
        item {
            AetherCard {
                Text(
                    text = "Editing Target",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary
                )
                Text(
                    text = "Pick Global Default or any app below to mix unique icon styles on your home screen.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AetherChip(
                        label = "Global Default",
                        selected = editingTargetPkg == null,
                        onClick = { editingTargetPkg = null }
                    )
                    installedApps.take(12).forEach { (pkg, label) ->
                        val hasOverride = config.perAppOverrides.containsKey(pkg)
                        AetherChip(
                            label = if (hasOverride) "$label ★" else label,
                            selected = editingTargetPkg == pkg,
                            onClick = { editingTargetPkg = pkg }
                        )
                    }
                }
            }
        }

        // Live Creator Preview
        item {
            AetherCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AetherSpacing.md)
                ) {
                    AetherStyledIcon(
                        spec = draft.copy(customMonogram = monogramInput.ifBlank { null }),
                        label = installedApps.firstOrNull { it.first == editingTargetPkg }?.second ?: "Aether",
                        size = 76.dp
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = if (editingTargetPkg == null) "Global Icon Preview" else "Custom App Icon",
                            style = MaterialTheme.typography.titleLarge,
                            color = palette.textPrimary
                        )
                        Text(
                            text = "${draft.shape.name.replace('_', ' ')} · ${draft.style.name.replace('_', ' ')}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textSecondary
                        )
                        AetherStatusBadge(
                            text = if (editingTargetPkg == null) "Applies to uncustomized apps" else "Per-app override"
                        )
                    }
                }
            }
        }

        // Shape & Style
        item {
            AetherCard {
                Text("Shape", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AetherIconShape.entries.forEach { shape ->
                        AetherChip(
                            label = shape.name.replace('_', ' '),
                            selected = draft.shape == shape,
                            onClick = { draft = draft.copy(shape = shape) }
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text("Style", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AetherIconStyle.entries.forEach { style ->
                        AetherChip(
                            label = style.name.replace('_', ' '),
                            selected = draft.style == style,
                            onClick = { draft = draft.copy(style = style) }
                        )
                    }
                }
            }
        }

        // Icon Creator: Color, Gradient, Glyph, Monogram
        item {
            AetherCard {
                Text("Icon Creator", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                Text("Primary & Secondary Colors", style = MaterialTheme.typography.labelLarge, color = palette.textSecondary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    iconColorSwatches.forEach { hex ->
                        val color = AetherColorMath.parseHex(hex)
                        val selected = draft.primaryColorHex.equals(hex, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(color)
                                .then(
                                    if (selected) Modifier.border(2.5.dp, palette.textPrimary, CircleShape)
                                    else Modifier
                                )
                                .clickable { draft = draft.copy(primaryColorHex = hex) }
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    iconColorSwatches.forEach { hex ->
                        val color = AetherColorMath.parseHex(hex)
                        val selected = draft.secondaryColorHex.equals(hex, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(color)
                                .then(
                                    if (selected) Modifier.border(2.dp, palette.textPrimary, CircleShape)
                                    else Modifier
                                )
                                .clickable { draft = draft.copy(secondaryColorHex = hex) }
                        )
                    }
                }

                Spacer(Modifier.height(6.dp))
                Text("Glyph Symbol", style = MaterialTheme.typography.labelLarge, color = palette.textSecondary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AetherGlyphCatalog.entries.forEach { (key, vec) ->
                        val selected = draft.customGlyph == key
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(if (selected) palette.accent else palette.surfaceElevated)
                                .clickable {
                                    draft = draft.copy(customGlyph = if (selected) null else key)
                                    if (!selected) monogramInput = ""
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = vec,
                                contentDescription = key,
                                tint = if (selected) palette.onAccent else palette.textPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(4.dp))
                AetherTextField(
                    value = monogramInput,
                    onValueChange = { monogramInput = it.take(2) },
                    placeholder = "Custom monogram (1–2 letters, optional)"
                )

                AetherSliderRow(
                    label = "Icon Scale",
                    valueLabel = "${(draft.scale * 100).toInt()}%",
                    value = draft.scale,
                    valueRange = 0.75f..1.25f,
                    onValueChange = { draft = draft.copy(scale = it) }
                )
                AetherSliderRow(
                    label = "Drop Shadow",
                    valueLabel = "${(draft.shadowIntensity * 100).toInt()}%",
                    value = draft.shadowIntensity,
                    onValueChange = { draft = draft.copy(shadowIntensity = it) }
                )
                AetherSwitchRow(
                    title = "Show Label",
                    checked = draft.showLabel,
                    onCheckedChange = { draft = draft.copy(showLabel = it) }
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    AetherButton(
                        text = if (editingTargetPkg == null) "Save Global" else "Apply to App",
                        onClick = {
                            val finalized = draft.copy(
                                customMonogram = monogramInput.trim().ifBlank { null }
                            ).clamped()
                            val target = editingTargetPkg
                            val updated = if (target == null) {
                                config.copy(globalStyle = finalized)
                            } else {
                                config.copy(perAppOverrides = config.perAppOverrides + (target to finalized))
                            }
                            onUpdateConfig(updated)
                            onShowMessage(if (target == null) "Global icon style updated." else "Custom icon applied.")
                        },
                        modifier = Modifier.weight(1f)
                    )
                    if (editingTargetPkg != null) {
                        AetherButton(
                            text = "Reset App",
                            onClick = {
                                val target = editingTargetPkg ?: return@AetherButton
                                onUpdateConfig(config.copy(perAppOverrides = config.perAppOverrides - target))
                                draft = config.globalStyle
                                onShowMessage("App icon reset to global style.")
                            },
                            variant = AetherButtonVariant.SECONDARY
                        )
                    }
                }
            }
        }

        // Icon Packs discovered on device
        item {
            AetherCard {
                Text("Installed Icon Packs", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                if (iconPacks.isEmpty()) {
                    Text(
                        text = "No third-party ADW/Nova icon packs detected on this device. You can install compatible icon packs from Play Store or use Aether's built-in creator.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary
                    )
                } else {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        AetherChip(
                            label = "None (Built-in)",
                            selected = config.selectedIconPackPackage == null,
                            onClick = { onUpdateConfig(config.copy(selectedIconPackPackage = null)) }
                        )
                        iconPacks.forEach { pack ->
                            AetherChip(
                                label = pack.label,
                                selected = config.selectedIconPackPackage == pack.packageName,
                                onClick = {
                                    onUpdateConfig(config.copy(selectedIconPackPackage = pack.packageName))
                                    onShowMessage("Selected icon pack: ${pack.label}")
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
