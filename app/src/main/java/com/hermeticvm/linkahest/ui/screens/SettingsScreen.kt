package com.hermeticvm.linkahest.ui.screens

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.outlined.BrightnessAuto
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Contrast
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hermeticvm.linkahest.R
import com.hermeticvm.linkahest.data.models.Frontend
import com.hermeticvm.linkahest.data.models.ThemeModes
import com.hermeticvm.linkahest.ui.components.SectionHeader
import com.hermeticvm.linkahest.ui.components.SegmentedGroup
import com.hermeticvm.linkahest.ui.components.segmentedItemColors
import com.hermeticvm.linkahest.ui.components.ShapedIcon
import com.hermeticvm.linkahest.ui.components.icon
import com.hermeticvm.linkahest.ui.components.shape
import com.hermeticvm.linkahest.ui.theme.supportsDynamicColor
import kotlinx.coroutines.launch

private const val SOURCE_URL = "https://github.com/circumspace/linkahest"
private const val NOSTR_URL =
    "https://njump.me/npub1rfw075gc6pc693w5v568xw4mnu7umlzpkfxmqye0cgxm7qw8tauqfck3t8"
private const val LIGHTNING_ADDRESS = "hermeticvm@minibits.cash"
private const val MONERO_ADDRESS =
    "8AuPVyudY9hRedjkRzCisrDq5rnzbUvCTckcQr5dUaGWa1yzo77uMUP8LPpSQvPBbGEktHpPqkHFPdXuCYBEL6iz9kXAhFW"

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onNavigateBack: () -> Unit,
    onOpenFrontend: (Frontend) -> Unit
) {
    val settings by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    var showSupport by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            LargeFlexibleTopAppBar(
                title = { Text("Settings") },
                navigationIcon = { BackButton(onNavigateBack) },
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = padding.calculateTopPadding(),
                bottom = padding.calculateBottomPadding() + 32.dp
            )
        ) {
            item { SectionHeader("Appearance") }
            item {
                val appearanceCount = if (supportsDynamicColor) 3 else 2
                SegmentedGroup(count = appearanceCount) {
                    SegmentedListItem(
                        shapes = shapes(0),
                        colors = segmentedItemColors(),
                        leadingContent = { SettingIcon(Icons.Outlined.Palette) },
                        supportingContent = {
                            ThemeModeSelector(
                                selected = settings.themeMode,
                                onSelect = viewModel::updateThemeMode,
                                modifier = Modifier.padding(top = 12.dp)
                            )
                        }
                    ) {
                        Text("Theme")
                    }
                    SwitchSetting(
                        shapes = shapes(1),
                        icon = Icons.Outlined.Contrast,
                        title = "Pure black",
                        summary = "Use true black in dark theme. Saves power on OLED screens.",
                        checked = settings.pureBlackDark,
                        onCheckedChange = viewModel::updatePureBlackDark
                    )
                    if (supportsDynamicColor) {
                        SwitchSetting(
                            shapes = shapes(2),
                            icon = Icons.Outlined.BrightnessAuto,
                            title = "Wallpaper colors",
                            summary = "Match the app's colors to your wallpaper.",
                            checked = settings.dynamicColor,
                            onCheckedChange = viewModel::updateDynamicColor
                        )
                    }
                }
            }

            item { SectionHeader("Privacy") }
            item {
                SegmentedGroup(count = 1) {
                    SwitchSetting(
                        shapes = shapes(0),
                        icon = Icons.Outlined.History,
                        title = "Save history",
                        summary = "Keep transformed links on this device. Turning this off deletes saved history.",
                        checked = settings.historyEnabled,
                        onCheckedChange = viewModel::updateHistoryEnabled
                    )
                }
            }

            item { SectionHeader("Link frontends") }
            item {
                SegmentedGroup(count = Frontend.entries.size) {
                    Frontend.entries.forEachIndexed { index, frontend ->
                        SegmentedListItem(
                            onClick = { onOpenFrontend(frontend) },
                            shapes = shapes(index),
                            colors = segmentedItemColors(),
                            leadingContent = { ShapedIcon(frontend.icon, shape = frontend.shape) },
                            trailingContent = {
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                            },
                            supportingContent = {
                                Text(
                                    "${frontend.frontendName} · ${frontend.effectiveInstance(settings)}",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        ) {
                            Text(frontend.service)
                        }
                    }
                }
            }

            item { SectionHeader("About") }
            item {
                SegmentedGroup(count = 4) {
                    SegmentedListItem(
                        shapes = shapes(0),
                        colors = segmentedItemColors(),
                        leadingContent = { SettingIcon(Icons.Outlined.Info) },
                        supportingContent = { Text("Version ${appVersion(context)}") }
                    ) {
                        Text("Linkahest")
                    }
                    LinkSetting(
                        shapes = shapes(1),
                        icon = Icons.Outlined.Code,
                        title = "Source code",
                        summary = "github.com/circumspace/linkahest",
                        onClick = { context.openUrl(SOURCE_URL) }
                    )
                    LinkSetting(
                        shapes = shapes(2),
                        icon = Icons.Outlined.Person,
                        title = "Follow hermeticvm",
                        summary = "On Nostr",
                        onClick = { context.openUrl(NOSTR_URL) }
                    )
                    SegmentedListItem(
                        onClick = { showSupport = true },
                        shapes = shapes(3),
                        colors = segmentedItemColors(),
                        leadingContent = { SettingIcon(Icons.Outlined.Favorite) },
                        trailingContent = {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                        },
                        supportingContent = { Text("Lightning or Monero") }
                    ) {
                        Text("Support development")
                    }
                }
            }
        }
    }

    if (showSupport) {
        SupportSheet(onDismiss = { showSupport = false })
    }
}

@Composable
internal fun BackButton(onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
    }
}

@Composable
private fun SettingIcon(icon: ImageVector) {
    Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun SwitchSetting(
    shapes: androidx.compose.material3.ListItemShapes,
    icon: ImageVector,
    title: String,
    summary: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    SegmentedListItem(
        onClick = { onCheckedChange(!checked) },
        shapes = shapes,
        colors = segmentedItemColors(),
        modifier = Modifier.semantics {
            role = Role.Switch
            toggleableState = ToggleableState(checked)
        },
        leadingContent = { SettingIcon(icon) },
        trailingContent = { Switch(checked = checked, onCheckedChange = null) },
        supportingContent = { Text(summary) }
    ) {
        Text(title)
    }
}

@Composable
private fun LinkSetting(
    shapes: androidx.compose.material3.ListItemShapes,
    icon: ImageVector,
    title: String,
    summary: String,
    onClick: () -> Unit
) {
    SegmentedListItem(
        onClick = onClick,
        shapes = shapes,
        colors = segmentedItemColors(),
        leadingContent = { SettingIcon(icon) },
        trailingContent = {
            Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null)
        },
        supportingContent = { Text(summary) }
    ) {
        Text(title)
    }
}

private data class ThemeOption(val mode: String, val label: String, val icon: ImageVector)

private val themeOptions = listOf(
    ThemeOption(ThemeModes.SYSTEM, "System", Icons.Outlined.BrightnessAuto),
    ThemeOption(ThemeModes.LIGHT, "Light", Icons.Outlined.LightMode),
    ThemeOption(ThemeModes.DARK, "Dark", Icons.Outlined.DarkMode)
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ThemeModeSelector(
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)
    ) {
        themeOptions.forEachIndexed { index, option ->
            val isSelected = selected == option.mode
            ToggleButton(
                checked = isSelected,
                onCheckedChange = { onSelect(option.mode) },
                modifier = Modifier
                    .weight(1f)
                    .semantics { role = Role.RadioButton },
                shapes = when (index) {
                    0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                    themeOptions.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                    else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                }
            ) {
                Icon(
                    option.icon,
                    contentDescription = null,
                    modifier = Modifier.size(ToggleButtonDefaults.IconSize)
                )
                Spacer(Modifier.size(ToggleButtonDefaults.IconSpacing))
                Text(option.label, maxLines = 1)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SupportSheet(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    fun copy(label: String, value: String) {
        scope.launch {
            clipboard.setClipEntry(ClipEntry(ClipData.newPlainText(label, value)))
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp)
        ) {
            Text(
                "Support Linkahest",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "Donations keep maintenance going. Thank you.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
            Spacer(Modifier.height(20.dp))
            SegmentedGroup(count = 2) {
                SegmentedListItem(
                    onClick = {
                        if (!context.openUrl("lightning:$LIGHTNING_ADDRESS")) {
                            copy("Lightning address", LIGHTNING_ADDRESS)
                            context.toast("No Lightning wallet found. Address copied.")
                        }
                    },
                    shapes = shapes(0),
                    colors = segmentedItemColors(),
                    leadingContent = {
                        ShapedIcon(
                            Icons.Filled.Bolt,
                            shape = MaterialShapes.Burst,
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    },
                    trailingContent = {
                        IconButton(onClick = { copy("Lightning address", LIGHTNING_ADDRESS) }) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = "Copy Lightning address")
                        }
                    },
                    supportingContent = { Text(LIGHTNING_ADDRESS) }
                ) {
                    Text("Lightning")
                }
                SegmentedListItem(
                    onClick = {
                        if (!context.openUrl("monero:$MONERO_ADDRESS")) {
                            copy("Monero address", MONERO_ADDRESS)
                            context.toast("No Monero wallet found. Address copied.")
                        }
                    },
                    shapes = shapes(1),
                    colors = segmentedItemColors(),
                    leadingContent = {
                        Image(
                            painter = painterResource(R.drawable.monero256),
                            contentDescription = null,
                            modifier = Modifier.size(40.dp)
                        )
                    },
                    trailingContent = {
                        IconButton(onClick = { copy("Monero address", MONERO_ADDRESS) }) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = "Copy Monero address")
                        }
                    },
                    supportingContent = {
                        Text(MONERO_ADDRESS, maxLines = 2, overflow = TextOverflow.MiddleEllipsis)
                    }
                ) {
                    Text("Monero")
                }
            }
        }
    }
}

internal fun Context.openUrl(url: String): Boolean = try {
    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    true
} catch (_: Exception) {
    false
}

internal fun Context.toast(message: String) {
    Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
}

private fun appVersion(context: Context): String = try {
    context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty()
} catch (_: Exception) {
    ""
}
