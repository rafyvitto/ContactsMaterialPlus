package com.rafyvitto.contactsmaterialplus.ui.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Label
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.SortByAlpha
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material.icons.filled.WaterDrop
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rafyvitto.contactsmaterialplus.R
import com.rafyvitto.contactsmaterialplus.data.AccountInfo
import com.rafyvitto.contactsmaterialplus.ui.ContactsViewModel
import com.rafyvitto.contactsmaterialplus.ui.Route
import com.rafyvitto.contactsmaterialplus.ui.components.AccountPickerDialog
import com.rafyvitto.contactsmaterialplus.ui.components.PageScaffold
import com.rafyvitto.contactsmaterialplus.ui.theme.AccentColorOption
import com.rafyvitto.contactsmaterialplus.ui.theme.AuroraGlowSlider
import com.rafyvitto.contactsmaterialplus.ui.theme.ColorStyleOption
import com.rafyvitto.contactsmaterialplus.ui.theme.DarkThemeOption
import com.rafyvitto.contactsmaterialplus.ui.theme.DesignSystem
import com.rafyvitto.contactsmaterialplus.ui.theme.ExpressiveSwitch
import com.rafyvitto.contactsmaterialplus.ui.theme.LocalGlass
import com.rafyvitto.contactsmaterialplus.ui.theme.M3ExpressiveMotion
import com.rafyvitto.contactsmaterialplus.ui.theme.M3ExpressivePolygons
import com.rafyvitto.contactsmaterialplus.ui.theme.RedCrimsonAccentPreset
import com.rafyvitto.contactsmaterialplus.ui.theme.RedCrimsonPalette
import com.rafyvitto.contactsmaterialplus.ui.theme.RedCrimsonSurfaceMode
import com.rafyvitto.contactsmaterialplus.ui.theme.redCrimsonBorder
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(vm: ContactsViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    val settings by vm.settings.collectAsStateWithLifecycle()
    val accounts by vm.accounts.collectAsStateWithLifecycle()
    val theme = settings.theme
    val cs = MaterialTheme.colorScheme
    val appName = stringResource(R.string.app_name)
    val versionName = remember(context) {
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }
            .getOrNull()
            .orEmpty()
            .ifBlank { "1.0" }
    }
    var pickDisplay by remember { mutableStateOf(false) }
    var pickDefault by remember { mutableStateOf(false) }

    PageScaffold(title = "Settings", onBack = onBack) { padding ->
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(padding),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(top = 6.dp, bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                // ---- Active Design System Hero Banner -------------------------------------------
                val glass = LocalGlass.current
                val heroBrush = remember(theme.designSystem, theme.redCrimsonAccent, cs.primary, cs.tertiary) {
                    designSystemHeroBrush(
                        system = theme.designSystem,
                        primary = cs.primary,
                        tertiary = cs.tertiary,
                        redCrimsonAccent = theme.redCrimsonAccent,
                    )
                }
                SettingsHeroBanner(
                    title = theme.designSystem.label,
                    subtitle = theme.designSystem.description,
                    icon = designSystemIcon(theme.designSystem),
                    brush = heroBrush,
                    badgeText = if (theme.designSystem == DesignSystem.RED_CRIMSON) {
                        theme.redCrimsonSurfaceMode.label
                    } else {
                        theme.darkTheme.label
                    },
                    iconShape = if (theme.designSystem == DesignSystem.AURORA && theme.scallopedBadges) {
                        M3ExpressivePolygons.Cookie9Sided
                    } else {
                        RoundedCornerShape(15.dp)
                    },
                    border = if (theme.designSystem == DesignSystem.RED_CRIMSON) {
                        redCrimsonBorder(glass, emphasized = true, width = 1.25.dp)
                    } else {
                        null
                    },
                )

                // ---- Appearance -----------------------------------------------------------------
                SettingsSectionGroup(title = "Appearance") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Design system",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium,
                            )
                            Text(
                                text = theme.designSystem.shortLabel(),
                                style = MaterialTheme.typography.labelLarge,
                                color = cs.primary,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                        SettingsChoicePills(
                            options = DesignSystem.entries,
                            selected = theme.designSystem,
                            label = { it.label },
                            onPick = vm::setDesignSystem,
                        )
                    }

                    AnimatedVisibility(
                        visible = theme.designSystem != DesignSystem.RED_CRIMSON ||
                            theme.redCrimsonSurfaceMode == RedCrimsonSurfaceMode.SYSTEM,
                    ) {
                        Column(Modifier.fillMaxWidth()) {
                            SettingsRowDivider(inset = 16.dp)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(
                                    text = "Color mode",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium,
                                )
                                SettingsSegmentedTrack(
                                    options = listOf(DarkThemeOption.SYSTEM, DarkThemeOption.DARK, DarkThemeOption.LIGHT),
                                    selected = theme.darkTheme,
                                    label = {
                                        when (it) {
                                            DarkThemeOption.SYSTEM -> "System"
                                            DarkThemeOption.DARK -> "Dark"
                                            DarkThemeOption.LIGHT -> "Light"
                                        }
                                    },
                                    onPick = vm::setDarkTheme,
                                )
                            }
                        }
                    }

                    AnimatedVisibility(visible = theme.designSystem == DesignSystem.AURORA) {
                        Column(Modifier.fillMaxWidth()) {
                            SettingsRowDivider(inset = 16.dp)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "Aurora rim glow",
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Medium,
                                    )
                                    Text(
                                        text = "${(theme.auroraRimGlow * 100f).roundToInt()}%",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = cs.tertiary,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                                AuroraGlowSlider(
                                    value = theme.auroraRimGlow,
                                    onValueChange = vm::setAuroraRimGlow,
                                )
                            }
                            SettingsRowDivider(inset = 16.dp)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { vm.setScallopedBadges(!theme.scallopedBadges) }
                                    .padding(start = 16.dp, end = 10.dp, top = 10.dp, bottom = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(Modifier.weight(1f).padding(end = 12.dp)) {
                                    Text(
                                        text = "Scalloped M3E badges",
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Medium,
                                    )
                                    Text(
                                        text = "Use scalloped Cookie seats in Settings & lists",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = cs.onSurfaceVariant,
                                    )
                                }
                                ExpressiveSwitch(
                                    checked = theme.scallopedBadges,
                                    onCheckedChange = vm::setScallopedBadges,
                                )
                            }
                        }
                    }

                    AnimatedVisibility(visible = theme.designSystem == DesignSystem.RED_CRIMSON) {
                        Column(Modifier.fillMaxWidth()) {
                            SettingsRowDivider(inset = 16.dp)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "Surface contrast",
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Medium,
                                    )
                                    Text(
                                        text = theme.redCrimsonSurfaceMode.label,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = cs.primary,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                                SettingsSegmentedTrack(
                                    options = RedCrimsonSurfaceMode.entries,
                                    selected = theme.redCrimsonSurfaceMode,
                                    label = { it.label },
                                    onPick = vm::setRedCrimsonSurfaceMode,
                                )
                            }

                            SettingsRowDivider(inset = 16.dp)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "Crimson pulse accent",
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Medium,
                                    )
                                    Text(
                                        text = theme.redCrimsonAccent.label,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = cs.primary,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState())
                                        .padding(vertical = 2.dp),
                                ) {
                                    RedCrimsonAccentPreset.entries.forEach { preset ->
                                        RedCrimsonAccentSwatch(
                                            preset = preset,
                                            selected = theme.redCrimsonAccent == preset,
                                            onClick = { vm.setRedCrimsonAccent(preset) },
                                        )
                                    }
                                }
                            }

                            SettingsRowDivider(inset = 16.dp)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "Pulse rim glow",
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Medium,
                                    )
                                    Text(
                                        text = "${(theme.redCrimsonPulseGlow * 100f).roundToInt()}%",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = cs.primary,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                                AuroraGlowSlider(
                                    value = theme.redCrimsonPulseGlow,
                                    onValueChange = vm::setRedCrimsonPulseGlow,
                                )
                            }
                        }
                    }

                    SettingsRowDivider(inset = 16.dp)

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "Navigation bar style",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium,
                        )
                        SettingsSegmentedTrack(
                            options = listOf(false, true),
                            selected = settings.oneUiNavBar,
                            label = { if (it) "One UI" else "Default" },
                            onPick = vm::setOneUiNavBar,
                        )
                        Text(
                            text = if (settings.oneUiNavBar) {
                                "Floating One UI pill with a feathered bottom blur that fades on scroll"
                            } else {
                                "Uses the active design system's default navigation bar"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant,
                        )
                    }

                    SettingsRowDivider(inset = 16.dp)

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "Search & bar shape",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium,
                        )
                        SettingsSegmentedTrack(
                            options = listOf(false, true),
                            selected = settings.squareBars,
                            label = { if (it) "Squared" else "Rounded" },
                            onPick = vm::setSquareBars,
                        )
                        Text(
                            text = when {
                                settings.oneUiNavBar -> "Applies to the search bar (One UI navigation uses a floating pill)"
                                theme.designSystem.usesFloatingBar -> "Applies to the search bar and the floating navigation bar"
                                else -> "Applies to the search bar"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant,
                        )
                    }

                    AnimatedVisibility(
                        visible = theme.designSystem != DesignSystem.AURORA &&
                            theme.designSystem != DesignSystem.RED_CRIMSON,
                    ) {
                        Column(Modifier.fillMaxWidth()) {
                            SettingsRowDivider(inset = 16.dp)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "Accent color",
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Medium,
                                    )
                                    Text(
                                        text = theme.accent.label,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = cs.primary,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState())
                                        .padding(vertical = 2.dp),
                                ) {
                                    AccentColorOption.entries.forEach { option ->
                                        AccentSwatch(option, selected = theme.accent == option) { vm.setAccent(option) }
                                    }
                                }
                            }
                            SettingsRowDivider(inset = 16.dp)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "Color style",
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Medium,
                                    )
                                    Text(
                                        text = theme.colorStyle.label,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = cs.primary,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                                SettingsChoicePills(
                                    options = ColorStyleOption.entries,
                                    selected = theme.colorStyle,
                                    label = { it.label },
                                    onPick = vm::setColorStyle,
                                )
                            }
                        }
                    }
                }

                // ---- Display options ------------------------------------------------------------
                SettingsSectionGroup(title = "Display options") {
                    SettingsToggleRow(
                        title = "Sort by last name",
                        subtitle = "Order contacts by surname",
                        icon = Icons.Filled.SortByAlpha,
                        iconTint = cs.primary,
                        checked = settings.sortByLastName,
                        onCheckedChange = vm::setSortByLastName,
                    )
                    SettingsRowDivider()
                    SettingsToggleRow(
                        title = "Last name first",
                        subtitle = "Show names as \"Last, First\"",
                        icon = Icons.Filled.TextFields,
                        iconTint = cs.secondary,
                        checked = settings.lastNameFirst,
                        onCheckedChange = vm::setLastNameFirst,
                    )
                    SettingsRowDivider()
                    SettingsToggleRow(
                        title = "Show labels",
                        subtitle = "Label filter chips above the Contacts list",
                        icon = Icons.AutoMirrored.Filled.Label,
                        iconTint = cs.tertiary,
                        checked = settings.showLabelChips,
                        onCheckedChange = vm::setShowLabelChips,
                    )
                    SettingsRowDivider()
                    SettingsToggleRow(
                        title = "Phonetic name",
                        subtitle = "Show phonetic name fields in the editor",
                        icon = Icons.Filled.RecordVoiceOver,
                        iconTint = cs.primary,
                        checked = settings.phoneticNames,
                        onCheckedChange = vm::setPhoneticNames,
                    )
                }

                // ---- Accounts -------------------------------------------------------------------
                SettingsSectionGroup(title = "Accounts") {
                    val displayAccount = AccountInfo.fromKey(settings.accountFilter)?.displayName ?: "All accounts"
                    val defaultAccountName = vm.defaultAccount().displayName
                    SettingsMenuRow(
                        title = "Contacts to display",
                        icon = Icons.Filled.AccountCircle,
                        value = displayAccount,
                        iconTint = cs.primary,
                        onClick = { pickDisplay = true },
                    )
                    SettingsRowDivider()
                    SettingsMenuRow(
                        title = "Default save account",
                        icon = Icons.Filled.PersonAdd,
                        value = defaultAccountName,
                        iconTint = cs.tertiary,
                        onClick = { pickDefault = true },
                    )
                }

                // ---- System ---------------------------------------------------------------------
                SettingsSectionGroup(title = "System") {
                    SettingsMenuRow(
                        title = "Welcome tour",
                        subtitle = "Replay the studio feature showcase & setup",
                        icon = Icons.Filled.AutoAwesome,
                        iconTint = cs.tertiary,
                        onClick = { vm.navigate(Route.Welcome) },
                    )
                    SettingsRowDivider()
                    SettingsMenuRow(
                        title = "About $appName",
                        subtitle = "Updates, Ko-fi support & credits",
                        icon = Icons.Filled.Info,
                        value = "v$versionName",
                        iconTint = cs.primary,
                        onClick = { vm.navigate(Route.About) },
                    )
                }
            }
        }
    }

    if (pickDisplay) {
        val options = listOf(AccountInfo("*", "All accounts")) + accounts.map { it.account }
        AccountPickerDialog(
            title = "Contacts to display",
            accounts = options,
            selected = AccountInfo.fromKey(settings.accountFilter) ?: options.first(),
            onPick = { vm.setAccountFilter(if (it.type == "*") null else it.key) },
            onDismiss = { pickDisplay = false },
        )
    }
    if (pickDefault) {
        AccountPickerDialog(
            title = "Save new contacts to",
            accounts = vm.writableAccounts(),
            selected = vm.defaultAccount(),
            onPick = { vm.setDefaultAccount(it.key) },
            onDismiss = { pickDefault = false },
        )
    }
}

private fun DesignSystem.shortLabel(): String = when (this) {
    DesignSystem.EXPRESSIVE -> "Expressive"
    DesignSystem.AURORA -> "Aurora"
    DesignSystem.RED_CRIMSON -> "Red Crimson"
    DesignSystem.FROSTED -> "Frosted"
    DesignSystem.LIQUID -> "Liquid"
}

internal fun designSystemIcon(system: DesignSystem) = when (system) {
    DesignSystem.EXPRESSIVE -> Icons.Filled.Palette
    DesignSystem.AURORA -> Icons.Filled.AutoAwesome
    DesignSystem.RED_CRIMSON -> Icons.Filled.Bolt
    DesignSystem.FROSTED -> Icons.Filled.AcUnit
    DesignSystem.LIQUID -> Icons.Filled.WaterDrop
}

internal fun designSystemHeroBrush(
    system: DesignSystem,
    primary: Color,
    tertiary: Color,
    redCrimsonAccent: RedCrimsonAccentPreset = RedCrimsonAccentPreset.CRIMSON,
): Brush = when (system) {
    DesignSystem.AURORA -> Brush.linearGradient(
        colors = listOf(
            Color(0xFF4B2882),
            Color(0xFF3A357A),
            Color(0xFF1A5A88),
        ),
    )
    DesignSystem.RED_CRIMSON -> Brush.linearGradient(
        colors = listOf(
            RedCrimsonPalette.CardDark,
            androidx.compose.ui.graphics.lerp(RedCrimsonPalette.CardHigh, redCrimsonAccent.primaryColor, 0.42f),
            androidx.compose.ui.graphics.lerp(RedCrimsonPalette.ObsidianBg, redCrimsonAccent.highlightColor, 0.28f),
        ),
    )
    DesignSystem.FROSTED -> Brush.linearGradient(
        colors = listOf(
            Color(0xFF284B7A),
            Color(0xFF356B8A),
            Color(0xFF2A7A76),
        ),
    )
    DesignSystem.LIQUID -> Brush.linearGradient(
        colors = listOf(
            Color(0xFF1B3664),
            Color(0xFF2B4E8A),
            Color(0xFF156E8A),
        ),
    )
    DesignSystem.EXPRESSIVE -> Brush.linearGradient(
        colors = listOf(
            primary.copy(alpha = 0.92f),
            tertiary.copy(alpha = 0.88f),
        ),
    )
}

/** Red Crimson electric accent swatch with glowing ring on selection. */
@Composable
private fun RedCrimsonAccentSwatch(
    preset: RedCrimsonAccentPreset,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val ring by animateDpAsState(if (selected) 3.dp else 0.dp, M3ExpressiveMotion.fastSpatial(), label = "rcRing")
    val shape = if (selected) RoundedCornerShape(14.dp) else CircleShape
    Box(
        modifier = Modifier
            .size(48.dp)
            .border(BorderStroke(ring, preset.highlightColor), CircleShape)
            .padding(5.dp)
            .clip(shape)
            .background(
                Brush.linearGradient(listOf(preset.primaryColor, preset.highlightColor)),
            )
            .clickable(onClick = onClick)
            .semantics {
                contentDescription = preset.label
                this.selected = selected
            },
        contentAlignment = Alignment.Center,
    ) {
        if (selected) {
            Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
        }
    }
}

/** Accent swatch: circle at rest, morphs into a 9-sided cookie when selected. */
@Composable
private fun AccentSwatch(option: AccentColorOption, selected: Boolean, onClick: () -> Unit) {
    val ring by animateDpAsState(if (selected) 3.dp else 0.dp, M3ExpressiveMotion.fastSpatial(), label = "ring")
    val shape = if (selected) M3ExpressivePolygons.Cookie9Sided else CircleShape
    Box(
        modifier = Modifier
            .size(48.dp)
            .border(BorderStroke(ring, MaterialTheme.colorScheme.primary), CircleShape)
            .padding(5.dp)
            .clip(shape)
            .background(
                if (option == AccentColorOption.WALLPAPER) MaterialTheme.colorScheme.primary else Color(option.seedColorArgb),
            )
            .clickable(onClick = onClick)
            .semantics {
                contentDescription = option.label
                this.selected = selected
            },
        contentAlignment = Alignment.Center,
    ) {
        when {
            selected -> Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
            option == AccentColorOption.WALLPAPER -> Icon(
                Icons.Filled.Wallpaper,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(17.dp),
            )
        }
    }
}
