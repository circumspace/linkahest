package com.hermeticvm.linkahest.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.NetworkCheck
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hermeticvm.linkahest.data.models.CUSTOM_INSTANCE
import com.hermeticvm.linkahest.data.models.Frontend
import com.hermeticvm.linkahest.ui.components.SectionHeader
import com.hermeticvm.linkahest.ui.components.SegmentedGroup
import com.hermeticvm.linkahest.ui.components.segmentedItemColors

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun FrontendSettingsScreen(
    frontend: Frontend,
    viewModel: SettingsViewModel,
    onNavigateBack: () -> Unit
) {
    val settings by viewModel.uiState.collectAsStateWithLifecycle()
    val availability by viewModel.instanceAvailability.collectAsStateWithLifecycle()
    val isChecking by viewModel.isCheckingInstances.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    var networkDenied by remember { mutableStateOf(false) }
    var explainNetwork by remember { mutableStateOf(false) }

    fun hasNetwork() = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.INTERNET
    ) == PackageManager.PERMISSION_GRANTED

    val appSettingsLauncher = rememberLauncherForActivityResult(StartActivityForResult()) {
        networkDenied = !hasNetwork()
        if (!networkDenied) viewModel.checkInstances(frontend)
    }

    if (explainNetwork) {
        AlertDialog(
            onDismissRequest = { explainNetwork = false },
            title = { Text("Allow network access") },
            text = {
                Text(
                    "Checking instances needs the Network permission. Open App info, allow Network, then come back."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    explainNetwork = false
                    appSettingsLauncher.launch(
                        Intent(
                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.parse("package:${context.packageName}")
                        )
                    )
                }) { Text("Open App info") }
            },
            dismissButton = {
                TextButton(onClick = { explainNetwork = false }) { Text("Cancel") }
            }
        )
    }

    val selected = frontend.selectedInstance(settings)
    val custom = frontend.customInstance(settings)

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            LargeFlexibleTopAppBar(
                title = { Text(frontend.frontendName) },
                subtitle = { Text("Opens ${frontend.service} links") },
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
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = padding.calculateTopPadding(),
                bottom = padding.calculateBottomPadding() + 32.dp
            )
        ) {
            if (frontend == Frontend.YOUTUBE) {
                item { PlaybackWarning() }
            }
            item {
                AvailabilityCard(
                    isChecking = isChecking,
                    networkDenied = networkDenied,
                    onCheck = {
                        if (hasNetwork()) {
                            networkDenied = false
                            viewModel.checkInstances(frontend)
                        } else {
                            explainNetwork = true
                        }
                    }
                )
            }
            item { SectionHeader("Instance") }
            item {
                val count = frontend.instances.size + 1
                SegmentedGroup(count = count, modifier = Modifier.selectableGroup()) {
                    frontend.instances.forEachIndexed { index, instance ->
                        InstanceItem(
                            title = instance,
                            note = instanceNote(instance, index == 0),
                            availability = availability[normalizeInstance(instance)],
                            selected = selected == instance,
                            onClick = { viewModel.selectInstance(frontend, instance) },
                            shapes = shapes(index)
                        )
                    }
                    InstanceItem(
                        title = "Custom",
                        note = custom.ifBlank { "Use your own instance" },
                        availability = availability[normalizeInstance(custom)],
                        selected = selected == CUSTOM_INSTANCE,
                        onClick = { viewModel.selectInstance(frontend, CUSTOM_INSTANCE) },
                        shapes = shapes(count - 1)
                    )
                }
            }
            item {
                AnimatedVisibility(
                    visible = selected == CUSTOM_INSTANCE,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    OutlinedTextField(
                        value = custom,
                        onValueChange = { viewModel.updateCustomInstance(frontend, it) },
                        label = { Text("Instance address") },
                        placeholder = { Text(frontend.customPlaceholder) },
                        supportingText = {
                            Text("Without https://. Leave empty to use ${frontend.instances.first()}.")
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Uri,
                            imeAction = ImeAction.Done
                        ),
                        shape = MaterialTheme.shapes.large,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp)
                    )
                }
            }
            item {
                Text(
                    "Most public instances show a short browser check on the first visit. This is normal.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 24.dp)
                )
            }
        }
    }
}

private fun instanceNote(instance: String, isDefault: Boolean): String? {
    val parts = buildList {
        if (isDefault) add("Default")
        if (isRedirectingInstance(instance)) add("Redirects to a working instance")
    }
    return parts.takeIf { it.isNotEmpty() }?.joinToString(" · ")
}

@Composable
private fun PlaybackWarning() {
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.tertiaryContainer,
        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 12.dp)
    ) {
        Row(modifier = Modifier.padding(20.dp)) {
            Icon(Icons.Outlined.WarningAmber, contentDescription = null, modifier = Modifier.size(24.dp))
            Spacer(Modifier.size(16.dp))
            Column {
                Text("Videos may not play", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Text(
                    "YouTube actively blocks Invidious, so playback can fail even when an instance is online. " +
                        "If a video won't load, try again later or tap Next instance on the cleaned link.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AvailabilityCard(
    isChecking: Boolean,
    networkDenied: Boolean,
    onCheck: () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text("Check availability", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            Text(
                "Loads a sample page from each instance. Results are not saved.",
                style = MaterialTheme.typography.bodyMedium
            )
            if (networkDenied) {
                Spacer(Modifier.height(8.dp))
                Text(
                    "Network access is off for Linkahest.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }
            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Button(onClick = onCheck, enabled = !isChecking) {
                    Icon(Icons.Outlined.NetworkCheck, contentDescription = null)
                    Spacer(Modifier.size(8.dp))
                    Text(if (isChecking) "Checking…" else "Check now")
                }
                if (isChecking) {
                    Spacer(Modifier.size(12.dp))
                    LoadingIndicator(modifier = Modifier.size(40.dp))
                }
            }
        }
    }
}

@Composable
private fun InstanceItem(
    title: String,
    note: String?,
    availability: InstanceAvailability?,
    selected: Boolean,
    onClick: () -> Unit,
    shapes: androidx.compose.material3.ListItemShapes
) {
    SegmentedListItem(
        selected = selected,
        onClick = onClick,
        shapes = shapes,
        colors = segmentedItemColors(),
        leadingContent = { RadioButton(selected = selected, onClick = null) },
        trailingContent = availability?.let { { AvailabilityBadge(it) } },
        supportingContent = note?.let { { Text(it) } }
    ) {
        Text(title)
    }
}

@Composable
private fun AvailabilityBadge(availability: InstanceAvailability) {
    val (label, color) = when (availability) {
        InstanceAvailability.CHECKING -> "Checking" to MaterialTheme.colorScheme.outline
        InstanceAvailability.RESPONDING -> "Online" to Color(0xFF2E9D4F)
        InstanceAvailability.NOT_RESPONDING -> "Offline" to MaterialTheme.colorScheme.error
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(color, CircleShape)
        )
        Text(label, style = MaterialTheme.typography.labelMedium, color = color)
    }
}
