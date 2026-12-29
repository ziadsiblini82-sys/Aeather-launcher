package com.aether.os.core.designsystem

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.aether.os.core.model.AetherCardStyle
import com.aether.os.core.model.GlassRenderMode
import com.aether.os.core.theme.AetherMotion
import com.aether.os.core.theme.AetherRadii
import com.aether.os.core.theme.AetherSpacing
import com.aether.os.core.theme.AetherThemeDefaults

enum class AetherButtonVariant {
    PRIMARY,
    SECONDARY,
    GLASS,
    GHOST
}

@Composable
fun AetherButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: AetherButtonVariant = AetherButtonVariant.PRIMARY,
    leadingIcon: ImageVector? = null,
    enabled: Boolean = true
) {
    val palette = AetherThemeDefaults.palette
    val visual = AetherThemeDefaults.visual
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (pressed && !visual.reducedMotion) 0.96f else 1f,
        animationSpec = AetherMotion.snappySpring(),
        label = "aether_btn_scale"
    )

    val shape = RoundedCornerShape(AetherRadii.pill)
    val contentColor = when (variant) {
        AetherButtonVariant.PRIMARY -> palette.onAccent
        AetherButtonVariant.SECONDARY -> palette.textPrimary
        AetherButtonVariant.GLASS -> palette.textPrimary
        AetherButtonVariant.GHOST -> palette.accent
    }

    val containerModifier = when (variant) {
        AetherButtonVariant.PRIMARY -> Modifier
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(palette.accent, palette.accentSecondary)
                )
            )
        AetherButtonVariant.SECONDARY -> Modifier
            .clip(shape)
            .background(palette.surfaceElevated)
            .border(1.dp, palette.border, shape)
        AetherButtonVariant.GLASS -> Modifier
            .clip(shape)
            .background(palette.surface.copy(alpha = if (palette.isDark) 0.55f else 0.72f))
            .border(
                1.dp,
                Color.White.copy(alpha = if (palette.isDark) 0.24f else 0.70f),
                shape
            )
        AetherButtonVariant.GHOST -> Modifier.clip(shape)
    }

    Box(
        modifier = modifier
            .scale(scale)
            .then(containerModifier)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null
            ) {
                if (visual.hapticsEnabled) {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
                onClick()
            }
            .padding(horizontal = AetherSpacing.lg, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = if (enabled) contentColor else contentColor.copy(alpha = 0.45f),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(AetherSpacing.xs))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = if (enabled) contentColor else contentColor.copy(alpha = 0.45f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun AetherIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp
) {
    val palette = AetherThemeDefaults.palette
    val visual = AetherThemeDefaults.visual
    val haptics = LocalHapticFeedback.current
    val shape = CircleShape

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(palette.surfaceElevated.copy(alpha = if (palette.isDark) 0.65f else 0.85f))
            .border(1.dp, palette.border.copy(alpha = 0.7f), shape)
            .clickable {
                if (visual.hapticsEnabled) {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
                onClick()
            },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = palette.textPrimary,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
fun AetherCard(
    modifier: Modifier = Modifier,
    style: AetherCardStyle = AetherCardStyle.LIQUID_GLASS,
    cornerRadius: Dp? = null,
    contentPadding: Dp = AetherSpacing.md,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = AetherThemeDefaults.palette
    val visual = AetherThemeDefaults.visual
    val resolvedRadius = cornerRadius ?: visual.glass.cornerRadiusDp.dp
    val shape = RoundedCornerShape(resolvedRadius)

    when (style) {
        AetherCardStyle.LIQUID_GLASS -> {
            AetherGlassSurface(
                modifier = modifier.fillMaxWidth(),
                cornerRadius = resolvedRadius,
                contentPadding = contentPadding
            ) {
                Column(modifier = Modifier.fillMaxWidth(), content = content)
            }
        }
        AetherCardStyle.FROSTED -> {
            AetherGlassSurface(
                modifier = modifier.fillMaxWidth(),
                cornerRadius = resolvedRadius,
                overrideMode = GlassRenderMode.FROSTED_FALLBACK,
                contentPadding = contentPadding
            ) {
                Column(modifier = Modifier.fillMaxWidth(), content = content)
            }
        }
        AetherCardStyle.SOLID -> {
            Column(
                modifier = modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(palette.surface)
                    .padding(contentPadding),
                content = content
            )
        }
        AetherCardStyle.OUTLINED -> {
            Column(
                modifier = modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(palette.surface.copy(alpha = 0.75f))
                    .border(BorderStroke(1.dp, palette.border), shape)
                    .padding(contentPadding),
                content = content
            )
        }
        AetherCardStyle.ELEVATED -> {
            AetherGlassSurface(
                modifier = modifier.fillMaxWidth(),
                cornerRadius = resolvedRadius,
                overrideMode = GlassRenderMode.SOLID_ACCESSIBLE,
                tintOverride = palette.surfaceElevated,
                contentPadding = contentPadding
            ) {
                Column(modifier = Modifier.fillMaxWidth(), content = content)
            }
        }
    }
}

@Composable
fun AetherChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null
) {
    val palette = AetherThemeDefaults.palette
    val shape = RoundedCornerShape(AetherRadii.pill)
    val bg by animateColorAsState(
        targetValue = if (selected) palette.accent else palette.surfaceElevated.copy(alpha = 0.65f),
        animationSpec = AetherMotion.gentleTween(AetherMotion.FAST_MS),
        label = "chip_bg"
    )
    val fg by animateColorAsState(
        targetValue = if (selected) palette.onAccent else palette.textSecondary,
        animationSpec = AetherMotion.gentleTween(AetherMotion.FAST_MS),
        label = "chip_fg"
    )

    Row(
        modifier = modifier
            .clip(shape)
            .background(bg)
            .border(
                width = 1.dp,
                color = if (selected) palette.accent else palette.border.copy(alpha = 0.6f),
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(15.dp)
            )
            Spacer(Modifier.width(6.dp))
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun AetherStatusBadge(
    text: String,
    color: Color? = null,
    modifier: Modifier = Modifier
) {
    val palette = AetherThemeDefaults.palette
    val resolvedColor = color ?: palette.accent
    val shape = RoundedCornerShape(AetherRadii.pill)

    Row(
        modifier = modifier
            .clip(shape)
            .background(resolvedColor.copy(alpha = if (palette.isDark) 0.18f else 0.12f))
            .border(1.dp, resolvedColor.copy(alpha = 0.45f), shape)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(resolvedColor)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = resolvedColor,
            maxLines = 1
        )
    }
}

@Composable
fun AetherSectionHeader(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null
) {
    val palette = AetherThemeDefaults.palette
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = palette.textPrimary
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(AetherSpacing.sm))
            trailing()
        }
    }
}

@Composable
fun AetherTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null
) {
    val palette = AetherThemeDefaults.palette
    val shape = RoundedCornerShape(AetherRadii.md)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(palette.surfaceElevated.copy(alpha = if (palette.isDark) 0.55f else 0.85f))
            .border(1.dp, palette.border.copy(alpha = 0.75f), shape)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = palette.textSecondary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(10.dp))
        }
        Box(modifier = Modifier.weight(1f)) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyLarge,
                    color = palette.textSecondary.copy(alpha = 0.75f)
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = palette.textPrimary),
                cursorBrush = SolidColor(palette.accent),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun AetherSwitchRow(
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = AetherThemeDefaults.palette
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = AetherSpacing.sm)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = palette.textPrimary
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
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

@Composable
fun AetherSliderRow(
    label: String,
    valueLabel: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    modifier: Modifier = Modifier
) {
    val palette = AetherThemeDefaults.palette
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = palette.textPrimary
            )
            Text(
                text = valueLabel,
                style = MaterialTheme.typography.labelMedium,
                color = palette.accent,
                fontWeight = FontWeight.SemiBold
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = palette.accent,
                activeTrackColor = palette.accent,
                inactiveTrackColor = palette.border.copy(alpha = 0.5f)
            )
        )
    }
}

@Composable
fun AetherMetricTile(
    label: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    accentColor: Color? = null
) {
    val palette = AetherThemeDefaults.palette
    val resolvedAccent = accentColor ?: palette.accent
    AetherGlassSurface(
        modifier = modifier,
        cornerRadius = AetherRadii.md,
        contentPadding = AetherSpacing.sm
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(resolvedAccent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = resolvedAccent,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = palette.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = palette.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun AetherErrorBanner(
    title: String,
    message: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val palette = AetherThemeDefaults.palette
    val shape = RoundedCornerShape(AetherRadii.md)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(palette.error.copy(alpha = if (palette.isDark) 0.16f else 0.10f))
            .border(1.dp, palette.error.copy(alpha = 0.45f), shape)
            .padding(AetherSpacing.md),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = palette.error
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textPrimary
            )
        }
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.width(AetherSpacing.sm))
            TextButton(onClick = onAction, contentPadding = PaddingValues(horizontal = 10.dp)) {
                Text(text = actionLabel, color = palette.error)
            }
        }
    }
}

@Composable
fun AetherDialog(
    title: String,
    message: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    dismissLabel: String = "Cancel"
) {
    val palette = AetherThemeDefaults.palette
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surfaceElevated,
        titleContentColor = palette.textPrimary,
        textContentColor = palette.textSecondary,
        shape = RoundedCornerShape(AetherRadii.lg),
        title = {
            Text(text = title, style = MaterialTheme.typography.titleLarge)
        },
        text = {
            Text(text = message, style = MaterialTheme.typography.bodyLarge)
        },
        confirmButton = {
            AetherButton(
                text = confirmLabel,
                onClick = onConfirm
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = dismissLabel, color = palette.textSecondary)
            }
        }
    )
}
