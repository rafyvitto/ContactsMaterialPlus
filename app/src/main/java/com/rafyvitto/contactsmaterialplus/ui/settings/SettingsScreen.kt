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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Label
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.SortByAlpha
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material.icons.outlined.CropSquare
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rafyvitto.contactsmaterialplus.data.AccountInfo
import com.rafyvitto.contactsmaterialplus.ui.ContactsViewModel
import com.rafyvitto.contactsmaterialplus.ui.Route
import com.rafyvitto.contactsmaterialplus.ui.components.AccountPickerDialog
import com.rafyvitto.contactsmaterialplus.ui.components.PageScaffold
import com.rafyvitto.contactsmaterialplus.ui.components.SectionHeader
import com.rafyvitto.contactsmaterialplus.ui.theme.AccentColorOption
import com.rafyvitto.contactsmaterialplus.ui.theme.AuroraGlowSlider
import com.rafyvitto.contactsmaterialplus.ui.theme.ColorStyleOption
import com.rafyvitto.contactsmaterialplus.ui.theme.DarkThemeOption
import com.rafyvitto.contactsmaterialplus.ui.theme.DesignSystem
import com.rafyvitto.contactsmaterialplus.ui.theme.ExpressiveButtonGroupItem
import com.rafyvitto.contactsmaterialplus.ui.theme.ExpressiveConnectedButtonGroup
import com.rafyvitto.contactsmaterialplus.ui.theme.ExpressiveSegmentedColumn
import com.rafyvitto.contactsmaterialplus.ui.theme.ExpressiveSegmentedRow
import com.rafyvitto.contactsmaterialplus.ui.theme.ExpressiveSwitch
import com.rafyvitto.contactsmaterialplus.ui.theme.LocalGlass
import com.rafyvitto.contactsmaterialplus.ui.theme.M3ExpressiveMotion
import com.rafyvitto.contactsmaterialplus.ui.theme.M3ExpressivePolygons
import com.rafyvitto.contactsmaterialplus.ui.theme.generateStyledColorScheme
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(vm: ContactsViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    val settings by vm.settings.collectAsStateWithLifecycle()
    val accounts by vm.accounts.collectAsStateWithLifecycle()
    val theme = settings.theme
    val appName = androidx.compose.ui.res.stringResource(com.rafyvitto.contactsmaterialplus.R.string.app_name)
    var pickDisplay by remember { mutableStateOf(false) }
    var pickDefault by remember { mutableStateOf(false) }

    PageScaffold(title = "Settings", onBack = onBack) { padding ->
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(padding)
                .padding(horizontal = 16.dp)
                .padding(bottom = 32.dp),
        ) {
            // ---- Appearance ------------------------------------------------------------------
            SectionHeader("Appearance")
            ExpressiveConnectedButtonGroup(
                items = listOf(
                    ExpressiveButtonGroupItem(DarkThemeOption.SYSTEM, "System", Icons.Filled.BrightnessAuto),
                    ExpressiveButtonGroupItem(DarkThemeOption.LIGHT, "Light", Icons.Filled.LightMode),
                    ExpressiveButtonGroupItem(DarkThemeOption.DARK, "Dark", Icons.Filled.DarkMode),
                ),
                selectedValue = theme.darkTheme,
                onSelect = vm::setDarkTheme,
                height = 48.dp,
            )
            Spacer(Modifier.height(12.dp))
            Text(
                "Design system",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 12.dp, bottom = 8.dp),
            )
            ExpressiveSegmentedColumn {
                DesignSystem.entries.forEachIndexed { i, system ->
                    ExpressiveSegmentedRow(
                        index = i,
                        count = DesignSystem.entries.size,
                        selected = theme.designSystem == system,
                        onClick = { vm.setDesignSystem(system) },
                    ) {
                        SettingIcon(
                            when (system) {
                                DesignSystem.EXPRESSIVE -> Icons.Filled.Palette
                                DesignSystem.AURORA -> Icons.Filled.AutoAwesome
                                DesignSystem.FROSTED -> Icons.Filled.AcUnit
                                DesignSystem.LIQUID -> Icons.Filled.WaterDrop
                            },
                            highlighted = theme.designSystem == system,
                        )
                        SettingText(system.label, system.description, Modifier.weight(1f))
                        if (theme.designSystem == system) Icon(Icons.Filled.Check, contentDescription = "Selected")
                    }
                }
            }
            AnimatedVisibility(visible = theme.designSystem == DesignSystem.AURORA) {
                Column {
                    Spacer(Modifier.height(12.dp))
                    ExpressiveSegmentedColumn {
                        ExpressiveSegmentedRow(index = 0, count = 2) {
                            Column(Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text("Aurora rim glow", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(
                                        "${(theme.auroraRimGlow * 100f).roundToInt()}%",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.tertiary,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                AuroraGlowSlider(
                                    value = theme.auroraRimGlow,
                                    onValueChange = vm::setAuroraRimGlow,
                                )
                            }
                        }
                        ExpressiveSegmentedRow(
                            index = 1,
                            count = 2,
                            onClick = { vm.setScallopedBadges(!theme.scallopedBadges) },
                            contentPadding = PaddingValues(start = 16.dp, end = 8.dp, top = 10.dp, bottom = 10.dp),
                        ) {
                            Column(Modifier.weight(1f).padding(end = 12.dp)) {
                                Text("Scalloped M3E badges", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    "Use scalloped Cookie seats in Settings & lists",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            ExpressiveSwitch(checked = theme.scallopedBadges, onCheckedChange = vm::setScallopedBadges)
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                "Navigation bar style",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 12.dp, bottom = 8.dp),
            )
            ExpressiveConnectedButtonGroup(
                items = listOf(
                    ExpressiveButtonGroupItem(false, "Default", Icons.Outlined.CropSquare),
                    ExpressiveButtonGroupItem(true, "One UI", Icons.Outlined.Circle),
                ),
                selectedValue = settings.oneUiNavBar,
                onSelect = vm::setOneUiNavBar,
                height = 48.dp,
            )
            Text(
                if (settings.oneUiNavBar) {
                    "Floating One UI pill with a blurred bottom edge that fades out when scrolling down and back in when scrolling up"
                } else {
                    "Uses the active design system's default navigation bar"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 12.dp, top = 4.dp),
            )
            Spacer(Modifier.height(12.dp))
            Text(
                "Search & navigation bar shape",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 12.dp, bottom = 8.dp),
            )
            ExpressiveConnectedButtonGroup(
                items = listOf(
                    ExpressiveButtonGroupItem(false, "Rounded", Icons.Outlined.Circle),
                    ExpressiveButtonGroupItem(true, "Squared", Icons.Outlined.CropSquare),
                ),
                selectedValue = settings.squareBars,
                onSelect = vm::setSquareBars,
                height = 48.dp,
            )
            Text(
                when {
                    settings.oneUiNavBar -> "Applies to the search bar (One UI navigation uses a floating pill)"
                    theme.designSystem.usesFloatingBar -> "Applies to the search bar and the floating navigation bar"
                    else -> "Applies to the search bar (the navigation bar is the standard Material one on this design)"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 12.dp, top = 4.dp),
            )
            Spacer(Modifier.height(12.dp))
            Text(
                "Accent color",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 12.dp, bottom = 8.dp),
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 4.dp, vertical = 4.dp),
            ) {
                AccentColorOption.entries.forEach { option ->
                    AccentSwatch(option, selected = theme.accent == option) { vm.setAccent(option) }
                }
            }
            Text(
                theme.accent.label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 12.dp, top = 4.dp),
            )
            Spacer(Modifier.height(12.dp))
            ExpressiveSegmentedColumn {
                ColorStyleOption.entries.forEachIndexed { i, style ->
                    ExpressiveSegmentedRow(
                        index = i,
                        count = ColorStyleOption.entries.size,
                        selected = theme.colorStyle == style,
                        onClick = { vm.setColorStyle(style) },
                    ) {
                        StylePreview(style)
                        SettingText(style.label, style.description, Modifier.weight(1f))
                        if (theme.colorStyle == style) Icon(Icons.Filled.Check, contentDescription = "Selected")
                    }
                }
            }

            // ---- Display options -------------------------------------------------------------
            SectionHeader("Display options")
            ExpressiveSegmentedColumn {
                ToggleRow(0, 4, Icons.Filled.SortByAlpha, "Sort by last name", "Contacts are ordered by surname", settings.sortByLastName, vm::setSortByLastName)
                ToggleRow(1, 4, Icons.Filled.TextFields, "Last name first", "Show names as \"Last, First\"", settings.lastNameFirst, vm::setLastNameFirst)
                ToggleRow(2, 4, Icons.AutoMirrored.Filled.Label, "Show labels", "Label filter chips above the Contacts list", settings.showLabelChips, vm::setShowLabelChips)
                ToggleRow(3, 4, Icons.Filled.RecordVoiceOver, "Phonetic name", "Show phonetic name fields in the editor", settings.phoneticNames, vm::setPhoneticNames)
            }

            // ---- Accounts ----------------------------------------------------------------------
            SectionHeader("Accounts")
            ExpressiveSegmentedColumn {
                NavRow(
                    0, 2, Icons.Filled.AccountCircle, "Contacts to display",
                    AccountInfo.fromKey(settings.accountFilter)?.let { "${it.displayName} (${it.typeLabel})" } ?: "All accounts",
                ) { pickDisplay = true }
                NavRow(
                    1, 2, Icons.Filled.PersonAdd, "Default account for new contacts",
                    vm.defaultAccount().let { "${it.displayName} (${it.typeLabel})" },
                ) { pickDefault = true }
            }

            // ---- About -------------------------------------------------------------------------
            SectionHeader("About")
            NavRow(
                0,
                1,
                Icons.Filled.Info,
                "About $appName",
                "Version ${runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull() ?: "1.0"} · App updates, support & credits",
            ) { vm.navigate(Route.About) }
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
@Composable
private fun SettingIcon(icon: ImageVector, highlighted: Boolean = false) {
    val glass = LocalGlass.current
    val shape = if (glass.isAurora && !glass.scallopedBadges) CircleShape else M3ExpressivePolygons.Cookie9Sided
    val container = when {
        glass.isAurora && highlighted -> MaterialTheme.colorScheme.surfaceContainerHighest
        glass.isAurora -> MaterialTheme.colorScheme.primaryContainer
        highlighted -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.primaryContainer
    }
    val tint = when {
        glass.isAurora && highlighted -> MaterialTheme.colorScheme.tertiary
        glass.isAurora -> MaterialTheme.colorScheme.primary
        highlighted -> MaterialTheme.colorScheme.onPrimary
        else -> MaterialTheme.colorScheme.onPrimaryContainer
    }
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(shape)
            .background(container),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun SettingText(title: String, summary: String?, modifier: Modifier = Modifier) {
    Column(modifier.padding(horizontal = 14.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        if (!summary.isNullOrBlank()) {
            Text(
                summary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ToggleRow(
    index: Int,
    count: Int,
    icon: ImageVector,
    title: String,
    summary: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
) {
    ExpressiveSegmentedRow(index = index, count = count, onClick = { onChange(!checked) }, contentPadding = PaddingValues(start = 16.dp, end = 8.dp, top = 10.dp, bottom = 10.dp)) {
        SettingIcon(icon)
        SettingText(title, summary, Modifier.weight(1f))
        ExpressiveSwitch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun NavRow(index: Int, count: Int, icon: ImageVector, title: String, summary: String?, onClick: () -> Unit) {
    ExpressiveSegmentedRow(index = index, count = count, onClick = onClick) {
        SettingIcon(icon)
        SettingText(title, summary, Modifier.weight(1f))
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Accent swatch: circle at rest, morphs into a 9-sided cookie when selected. */
@Composable
private fun AccentSwatch(option: AccentColorOption, selected: Boolean, onClick: () -> Unit) {
    val ring by animateDpAsState(if (selected) 3.dp else 0.dp, M3ExpressiveMotion.fastSpatial(), label = "ring")
    val shape = if (selected) M3ExpressivePolygons.Cookie9Sided else CircleShape
    Box(
        modifier = Modifier
            .size(52.dp)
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
            selected -> Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
            option == AccentColorOption.WALLPAPER -> Icon(
                Icons.Filled.Wallpaper,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

/** Three-dot primary / secondary / tertiary preview of a palette style. */
@Composable
private fun StylePreview(style: ColorStyleOption) {
    val seed = MaterialTheme.colorScheme.primary
    val dark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val scheme = remember(seed, style, dark) { generateStyledColorScheme(seed, style, dark) }
    Row(
        horizontalArrangement = Arrangement.spacedBy((-6).dp),
        modifier = Modifier
            .clip(CircleShape)
            .background(scheme.surfaceContainerHighest)
            .padding(6.dp),
    ) {
        listOf(scheme.primary, scheme.secondary, scheme.tertiary).forEach {
            Box(
                Modifier
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(it),
            )
        }
    }
}
