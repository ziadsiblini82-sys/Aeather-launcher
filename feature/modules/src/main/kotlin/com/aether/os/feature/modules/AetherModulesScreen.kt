package com.aether.os.feature.modules

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.unit.dp
import com.aether.os.core.designsystem.AetherButton
import com.aether.os.core.designsystem.AetherButtonVariant
import com.aether.os.core.designsystem.AetherCard
import com.aether.os.core.designsystem.AetherChip
import com.aether.os.core.designsystem.AetherIconButton
import com.aether.os.core.designsystem.AetherSectionHeader
import com.aether.os.core.designsystem.AetherSliderRow
import com.aether.os.core.designsystem.AetherStatusBadge
import com.aether.os.core.designsystem.AetherSwitchRow
import com.aether.os.core.designsystem.AetherTextField
import com.aether.os.core.model.AetherModuleCatalog
import com.aether.os.core.model.AetherModuleCategory
import com.aether.os.core.model.AetherModuleDefinition
import com.aether.os.core.model.AetherModuleId
import com.aether.os.core.model.AetherModulesConfig
import com.aether.os.core.model.ModuleLifecycleMode
import com.aether.os.core.model.ModuleResourceImpact
import com.aether.os.core.theme.AetherRadii
import com.aether.os.core.theme.AetherSpacing
import com.aether.os.core.theme.AetherThemeDefaults

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AetherModulesScreen(
    config: AetherModulesConfig,
    onUpdateConfig: (AetherModulesConfig) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val palette = AetherThemeDefaults.palette
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<AetherModuleCategory?>(null) }
    var detailModuleId by remember { mutableStateOf<AetherModuleId?>(null) }
    var dependencyWarningTarget by remember { mutableStateOf<Pair<AetherModuleDefinition, List<AetherModuleDefinition>>?>(null) }

    BackHandler(enabled = detailModuleId != null) {
        detailModuleId = null
    }

    val warningPair = dependencyWarningTarget
    if (warningPair != null) {
        val (targetDef, dependents) = warningPair
        val names = dependents.joinToString(", ") { it.name }
        AlertDialog(
            onDismissRequest = { dependencyWarningTarget = null },
            containerColor = palette.surfaceElevated,
            title = { Text("Active Dependencies", color = palette.textPrimary) },
            text = {
                Text(
                    text = "${targetDef.name} is currently referenced by: $names. Disabling it will safely pause dependent features without deleting your data or crashing Aether OS.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )
            },
            confirmButton = {
                AetherButton("Disable Anyway", onClick = {
                    onUpdateConfig(config.withEnabled(targetDef.id, false))
                    onShowMessage("${targetDef.name} disabled. Settings preserved.")
                    dependencyWarningTarget = null
                })
            },
            dismissButton = {
                TextButton(onClick = { dependencyWarningTarget = null }) {
                    Text("Keep Enabled", color = palette.textSecondary)
                }
            }
        )
    }

    fun requestToggle(def: AetherModuleDefinition, nextEnabled: Boolean) {
        if (!nextEnabled) {
            val dependents = config.dependentsOf(def.id)
            if (dependents.isNotEmpty()) {
                dependencyWarningTarget = def to dependents
                return
            }
        }
        onUpdateConfig(config.withEnabled(def.id, nextEnabled))
        onShowMessage(
            if (nextEnabled) "${def.name} enabled."
            else "${def.name} stopped. Settings preserved."
        )
    }

    // Dedicated per-module settings page
    val openId = detailModuleId
    if (openId != null) {
        val def = AetherModuleCatalog.find(openId)
        val state = config.stateOf(openId)
        ModuleDetailPage(
            definition = def,
            enabled = state.enabled,
            lifecycleMode = config.lifecycleOf(openId),
            intensity = state.intensity,
            autoStart = state.autoStart,
            styleVariant = state.styleVariant,
            syncIntervalMinutes = state.syncIntervalMinutes,
            privacyLocked = state.privacyLocked,
            dependents = config.dependentsOf(openId),
            onBack = { detailModuleId = null },
            onToggle = { requestToggle(def, it) },
            onSetLifecycle = { mode ->
                onUpdateConfig(config.withLifecycle(openId, mode))
                onShowMessage("${def.name} set to ${mode.name.lowercase().replaceFirstChar { it.uppercase() }}. Settings preserved.")
            },
            onUpdateIntensity = { v -> onUpdateConfig(config.updateState(openId) { it.copy(intensity = v) }) },
            onUpdateAutoStart = { v -> onUpdateConfig(config.updateState(openId) { it.copy(autoStart = v) }) },
            onUpdateStyle = { v -> onUpdateConfig(config.updateState(openId) { it.copy(styleVariant = v) }) },
            onUpdateInterval = { v -> onUpdateConfig(config.updateState(openId) { it.copy(syncIntervalMinutes = v) }) },
            onUpdatePrivacyLock = { v -> onUpdateConfig(config.updateState(openId) { it.copy(privacyLocked = v) }) }
        )
        return
    }

    val filteredModules = remember(searchQuery, selectedCategory) {
        val q = searchQuery.trim().lowercase()
        AetherModuleCatalog.all.filter { def ->
            val catOk = selectedCategory == null || def.category == selectedCategory
            val qOk = q.isEmpty() ||
                def.name.lowercase().contains(q) ||
                def.summary.lowercase().contains(q) ||
                def.keywords.lowercase().contains(q) ||
                def.category.label.lowercase().contains(q)
            catOk && qOk
        }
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
                title = "Aether Modules",
                subtitle = "Everything built-in, nothing forced. Disabling stops real runtime work.",
                trailing = {
                    AetherStatusBadge("${config.activeCount()}/${AetherModuleCatalog.all.size} Active")
                }
            )
        }

        // Resource Summary & Bulk Controls
        item {
            AetherCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Memory, null, tint = palette.accent, modifier = Modifier.size(18.dp))
                        Text("Estimated Active Budget", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                    }
                    AetherStatusBadge("~${config.estimatedRamMb()} MB RAM", palette.accentSecondary)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    AetherButton(
                        text = "Enable All",
                        onClick = {
                            onUpdateConfig(config.enableAll())
                            onShowMessage("All ${AetherModuleCatalog.all.size} Aether modules enabled.")
                        },
                        modifier = Modifier.weight(1f)
                    )
                    AetherButton(
                        text = "Disable Optional",
                        onClick = {
                            onUpdateConfig(config.disableAllOptional())
                            onShowMessage("All optional modules stopped. Aether Home stays intact.")
                        },
                        variant = AetherButtonVariant.SECONDARY,
                        modifier = Modifier.weight(1f)
                    )
                }
                AetherButton(
                    text = "Restore Default Config (Keep Data)",
                    onClick = {
                        onUpdateConfig(config.restoreDefaultsPreservingData())
                        onShowMessage("Restored default module toggles. Personal data preserved.")
                    },
                    variant = AetherButtonVariant.GLASS,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        item {
            AetherTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = "Search all ${AetherModuleCatalog.all.size} modules (e.g. vault, capsule, focus)...",
                leadingIcon = Icons.Rounded.Search
            )
        }

        item {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AetherChip("All", selectedCategory == null, { selectedCategory = null })
                AetherModuleCategory.entries.forEach { cat ->
                    AetherChip(cat.label, selectedCategory == cat, { selectedCategory = cat })
                }
            }
        }

        items(filteredModules.size) { index ->
            val def = filteredModules[index]
            val enabled = config.isEnabled(def.id)
            val lifecycle = config.lifecycleOf(def.id)
            val impactColor = when (def.resourceImpact) {
                ModuleResourceImpact.MINIMAL, ModuleResourceImpact.LOW -> palette.success
                ModuleResourceImpact.MODERATE -> palette.warning
                ModuleResourceImpact.HIGH -> palette.error
            }
            AetherCard(
                modifier = Modifier.clickable { detailModuleId = def.id }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(AetherRadii.sm))
                            .background(if (enabled) palette.accent.copy(alpha = 0.2f) else palette.surfaceElevated),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Extension,
                            contentDescription = def.name,
                            tint = if (enabled) palette.accent else palette.textSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(Modifier.width(AetherSpacing.sm))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(def.name, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                        Text(def.summary, style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
                        Spacer(Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            AetherStatusBadge(def.category.label)
                            AetherStatusBadge("${def.resourceImpact.label} · ~${def.resourceImpact.estimatedRamMb}MB", impactColor)
                            if (lifecycle == ModuleLifecycleMode.SUSPENDED) {
                                AetherStatusBadge("Suspended", palette.warning)
                            }
                        }
                    }
                    Switch(
                        checked = enabled,
                        onCheckedChange = { requestToggle(def, it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = palette.onAccent,
                            checkedTrackColor = palette.accent,
                            uncheckedThumbColor = palette.textSecondary,
                            uncheckedTrackColor = palette.surfaceElevated,
                            uncheckedBorderColor = palette.border
                        )
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ModuleDetailPage(
    definition: AetherModuleDefinition,
    enabled: Boolean,
    lifecycleMode: ModuleLifecycleMode,
    intensity: Float,
    autoStart: Boolean,
    styleVariant: String,
    syncIntervalMinutes: Int,
    privacyLocked: Boolean,
    dependents: List<AetherModuleDefinition>,
    onBack: () -> Unit,
    onToggle: (Boolean) -> Unit,
    onSetLifecycle: (ModuleLifecycleMode) -> Unit,
    onUpdateIntensity: (Float) -> Unit,
    onUpdateAutoStart: (Boolean) -> Unit,
    onUpdateStyle: (String) -> Unit,
    onUpdateInterval: (Int) -> Unit,
    onUpdatePrivacyLock: (Boolean) -> Unit
) {
    val palette = AetherThemeDefaults.palette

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
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                AetherIconButton(Icons.Rounded.ArrowBack, "Back", onClick = onBack)
                Column(modifier = Modifier.weight(1f)) {
                    Text(definition.name, style = MaterialTheme.typography.headlineMedium, color = palette.textPrimary)
                    Text(definition.category.label, style = MaterialTheme.typography.labelMedium, color = palette.accent)
                }
                AetherStatusBadge(
                    text = when (lifecycleMode) {
                        ModuleLifecycleMode.ACTIVE -> "Running"
                        ModuleLifecycleMode.SUSPENDED -> "Suspended"
                        ModuleLifecycleMode.DISABLED -> "Stopped"
                    },
                    color = when (lifecycleMode) {
                        ModuleLifecycleMode.ACTIVE -> palette.success
                        ModuleLifecycleMode.SUSPENDED -> palette.warning
                        ModuleLifecycleMode.DISABLED -> palette.textSecondary
                    }
                )
            }
        }

        item {
            AetherCard {
                AetherSwitchRow(
                    title = "Enable ${definition.name}",
                    subtitle = when (lifecycleMode) {
                        ModuleLifecycleMode.ACTIVE -> "Active — turn off to halt runtime work immediately"
                        ModuleLifecycleMode.SUSPENDED -> "Suspended — listeners paused, UI & data preserved"
                        ModuleLifecycleMode.DISABLED -> "Stopped — settings & data preserved"
                    },
                    checked = enabled,
                    onCheckedChange = onToggle
                )
                Text("Lifecycle State", style = MaterialTheme.typography.labelLarge, color = palette.textPrimary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AetherChip("Active", lifecycleMode == ModuleLifecycleMode.ACTIVE, { onSetLifecycle(ModuleLifecycleMode.ACTIVE) })
                    AetherChip("Suspended", lifecycleMode == ModuleLifecycleMode.SUSPENDED, { onSetLifecycle(ModuleLifecycleMode.SUSPENDED) })
                    AetherChip("Disabled", lifecycleMode == ModuleLifecycleMode.DISABLED, { onSetLifecycle(ModuleLifecycleMode.DISABLED) })
                }
                Text(definition.summary, style = MaterialTheme.typography.bodyLarge, color = palette.textSecondary)
                AetherStatusBadge("Estimated impact: ${definition.resourceImpact.label} (~${definition.resourceImpact.estimatedRamMb} MB RAM)")
            }
        }

        item {
            AetherCard {
                Text("Module Configuration", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                Text(
                    text = if (enabled) "Changes apply immediately." else "Saved safely while disabled — applies on re-enable.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )
                AetherSliderRow(
                    label = "Visual / Effect Intensity",
                    valueLabel = "${(intensity * 100).toInt()}%",
                    value = intensity,
                    onValueChange = onUpdateIntensity
                )
                AetherSliderRow(
                    label = "Background Interval",
                    valueLabel = "$syncIntervalMinutes min",
                    value = syncIntervalMinutes.toFloat(),
                    valueRange = 5f..180f,
                    onValueChange = { onUpdateInterval(it.toInt()) }
                )
                Text("Style Variant", style = MaterialTheme.typography.labelLarge, color = palette.textPrimary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Default", "Minimal", "Glass", "Compact").forEach { variant ->
                        AetherChip(variant, styleVariant == variant, { onUpdateStyle(variant) })
                    }
                }
                AetherSwitchRow("Auto-Start with Aether OS", checked = autoStart, onCheckedChange = onUpdateAutoStart)
                AetherSwitchRow("Privacy Lock", subtitle = "Hide sensitive details when locked", checked = privacyLocked, onCheckedChange = onUpdatePrivacyLock)
            }
        }

        item {
            AetherCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Security, null, tint = palette.accent, modifier = Modifier.size(18.dp))
                    Text("Permissions & Boundaries", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                }
                Text("Permissions: ${definition.permissionsInfo}", style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
                Text("Platform Note: ${definition.limitationNote}", style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
            }
        }

        if (definition.dependencies.isNotEmpty() || dependents.isNotEmpty()) {
            item {
                AetherCard {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Warning, null, tint = palette.warning, modifier = Modifier.size(18.dp))
                        Text("Dependencies", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                    }
                    if (definition.dependencies.isNotEmpty()) {
                        val depNames = definition.dependencies.joinToString(", ") { AetherModuleCatalog.find(it).name }
                        Text("Optional link to: $depNames", style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
                    }
                    if (dependents.isNotEmpty()) {
                        val usedBy = dependents.joinToString(", ") { it.name }
                        Text("Currently used by: $usedBy", style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
                    }
                }
            }
        }
    }
}
