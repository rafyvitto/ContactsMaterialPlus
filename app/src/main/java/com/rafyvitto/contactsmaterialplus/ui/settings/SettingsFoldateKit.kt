package com.rafyvitto.contactsmaterialplus.ui.settings

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rafyvitto.contactsmaterialplus.ui.theme.ExpressiveSwitch
import com.rafyvitto.contactsmaterialplus.ui.theme.LocalGlass
import com.rafyvitto.contactsmaterialplus.ui.theme.M3ExpressivePolygons
import com.rafyvitto.contactsmaterialplus.ui.theme.glassBorder
import com.rafyvitto.contactsmaterialplus.ui.theme.glassSheen

/**
 * Foldate-inspired adaptive Settings UI kit (ported from LauncherMaterialPlus):
 * combines uppercase section kickers, 24dp grouped cards, 32dp tinted IconTiles, inset hairline
 * dividers, right-aligned live values, raised segmented tracks, wrap choice pills, and luminous
 * hero banners — adapting dynamically to Expressive, Aurora Expressive, Frosted, and Liquid Glass.
 */

@Composable
internal fun SettingsSectionGroup(
    title: String? = null,
    footer: String? = null,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val glass = LocalGlass.current
    val cardShape = RoundedCornerShape(24.dp)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        if (!title.isNullOrBlank()) {
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.75.sp,
                color = if (glass.isAurora || glass.isRedCrimson) cs.primary else cs.onSurfaceVariant,
                modifier = Modifier.padding(start = 16.dp),
            )
        }
        Surface(
            shape = cardShape,
            color = cs.surfaceContainerLow,
            contentColor = cs.onSurface,
            border = glassBorder(glass),
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
                .glassSheen(glass),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                content = content,
            )
        }
        if (!footer.isNullOrBlank()) {
            Text(
                text = footer,
                style = MaterialTheme.typography.bodySmall,
                color = cs.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }
    }
}

@Composable
internal fun SettingsRowDivider(inset: Dp = 60.dp) {
    HorizontalDivider(
        modifier = Modifier.padding(start = inset),
        thickness = 1.dp,
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.42f),
    )
}

/** Crisp centered tinted 32dp icon tile (uses scalloped Cookie seat when Aurora scalloped badges are enabled). */
@Composable
internal fun SettingsIconTile(
    icon: ImageVector,
    tint: Color = MaterialTheme.colorScheme.primary,
    size: Dp = 32.dp,
    modifier: Modifier = Modifier,
    iconModifier: Modifier = Modifier,
) {
    val glass = LocalGlass.current
    val tileShape = if (glass.isAurora && glass.scallopedBadges) {
        M3ExpressivePolygons.Cookie9Sided
    } else {
        RoundedCornerShape(size * 0.30f)
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(tileShape)
            .background(tint.copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = iconModifier.size(size * 0.56f),
        )
    }
}

/**
 * Compact Foldate-style settings menu row: tinted [SettingsIconTile], crisp title, right-aligned
 * live value label, and trailing chevron.
 */
@Composable
internal fun SettingsMenuRow(
    title: String,
    icon: ImageVector?,
    value: String? = null,
    subtitle: String? = null,
    iconTint: Color = MaterialTheme.colorScheme.primary,
    selected: Boolean = false,
    iconModifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val rowBg by animateColorAsState(
        targetValue = if (selected) cs.primary.copy(alpha = 0.13f) else Color.Transparent,
        animationSpec = tween(180),
        label = "SettingsMenuRowBg",
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(rowBg)
            .semantics { this.selected = selected }
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 54.dp)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (icon != null) {
            SettingsIconTile(
                icon = icon,
                tint = if (selected) cs.primary else iconTint,
                size = 32.dp,
                iconModifier = iconModifier,
            )
        }
        if (subtitle.isNullOrBlank()) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = if (selected) cs.primary else cs.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!value.isNullOrBlank()) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (selected) cs.primary.copy(alpha = 0.88f) else cs.onSurfaceVariant,
                    textAlign = TextAlign.End,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
            } else {
                Spacer(modifier = Modifier.weight(1f))
            }
        } else {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    color = if (selected) cs.primary else cs.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (!value.isNullOrBlank()) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.labelLarge,
                    color = cs.primary,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = if (selected) cs.primary else cs.onSurfaceVariant.copy(alpha = 0.72f),
            modifier = Modifier.size(18.dp),
        )
    }
}

/** Grouped Foldate-style toggle row with a 32dp tinted [SettingsIconTile] and [ExpressiveSwitch]. */
@Composable
internal fun SettingsToggleRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    iconTint: Color = MaterialTheme.colorScheme.primary,
) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .heightIn(min = 58.dp)
            .padding(start = 16.dp, end = 10.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SettingsIconTile(icon = icon, tint = iconTint, size = 32.dp)
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = cs.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = cs.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        ExpressiveSwitch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

/** Raised Foldate-style segmented pill track for 2–3 concise choices. */
@Composable
internal fun <T> SettingsSegmentedTrack(
    options: List<T>,
    selected: T,
    label: (T) -> String,
    modifier: Modifier = Modifier,
    onPick: (T) -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val glass = LocalGlass.current
    val dark = (glass.opaqueScheme ?: cs).surface.luminance() < 0.5f

    val hasCustomRim = glass.isAurora || glass.isRedCrimson
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .background(if (hasCustomRim) cs.surfaceContainer else cs.surfaceContainerHigh)
            .padding(3.dp),
    ) {
        options.forEach { option ->
            val on = option == selected
            val bg by animateColorAsState(
                targetValue = when {
                    !on -> Color.Transparent
                    hasCustomRim -> cs.primaryContainer
                    dark -> cs.surfaceContainerHighest
                    else -> Color.White
                },
                animationSpec = tween(180),
                label = "SettingsSegBg",
            )
            val rim = if (on && hasCustomRim) glassBorder(glass, emphasized = true) else null
            Box(
                modifier = Modifier
                    .weight(1f)
                    .then(if (on && !dark && !hasCustomRim) Modifier.shadow(2.dp, CircleShape, clip = false) else Modifier)
                    .clip(CircleShape)
                    .background(bg)
                    .then(rim?.let { Modifier.border(it, CircleShape) } ?: Modifier)
                    .selectable(selected = on, role = Role.RadioButton) { onPick(option) }
                    .padding(vertical = 9.dp, horizontal = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label(option),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (on) FontWeight.Bold else FontWeight.Medium,
                    color = if (on) cs.onSurface else cs.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

/** Foldate-style wrapping pill chips for 4+ options (filled with primary accent or Aurora rim when selected). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun <T> SettingsChoicePills(
    options: List<T>,
    selected: T,
    label: (T) -> String,
    modifier: Modifier = Modifier,
    onPick: (T) -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val glass = LocalGlass.current
    val hasCustomRim = glass.isAurora || glass.isRedCrimson
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        options.forEach { option ->
            val on = option == selected
            val bg by animateColorAsState(
                targetValue = when {
                    on && hasCustomRim -> cs.primaryContainer
                    on -> cs.primary
                    hasCustomRim -> cs.surfaceContainer
                    else -> cs.surfaceContainerHigh
                },
                animationSpec = tween(180),
                label = "SettingsPillBg",
            )
            val fg by animateColorAsState(
                targetValue = when {
                    on && hasCustomRim -> cs.onPrimaryContainer
                    on -> cs.onPrimary
                    else -> cs.onSurface
                },
                animationSpec = tween(180),
                label = "SettingsPillFg",
            )
            val rim = if (hasCustomRim) glassBorder(glass, emphasized = on) else null
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(bg)
                    .then(rim?.let { Modifier.border(it, CircleShape) } ?: Modifier)
                    .selectable(selected = on, role = Role.RadioButton) { onPick(option) }
                    .heightIn(min = 36.dp)
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = label(option),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (on) FontWeight.Bold else FontWeight.SemiBold,
                    color = fg,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/** One signature luminous gradient Hero Banner per detail page (Foldate `brandBrush` pattern). */
@Composable
internal fun SettingsHeroBanner(
    title: String,
    subtitle: String,
    icon: ImageVector,
    brush: Brush,
    badgeText: String? = null,
    iconShape: Shape = RoundedCornerShape(15.dp),
    border: BorderStroke? = null,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(24.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(brush)
            .then(border?.let { Modifier.border(it, shape) } ?: Modifier)
            .padding(horizontal = 18.dp, vertical = 16.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(iconShape)
                    .background(Color.White.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(23.dp),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.86f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (!badgeText.isNullOrBlank()) {
                Surface(
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.28f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.26f)),
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
                    )
                }
            }
        }
    }
}
