package com.hermeticvm.linkahest

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import kotlinx.coroutines.launch
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.hermeticvm.linkahest.data.models.Frontend
import com.hermeticvm.linkahest.data.models.UserSettings
import com.hermeticvm.linkahest.ui.components.RisingBubbles
import com.hermeticvm.linkahest.ui.components.SectionHeader
import com.hermeticvm.linkahest.ui.components.SegmentedGroup
import com.hermeticvm.linkahest.ui.components.segmentedItemColors
import com.hermeticvm.linkahest.ui.components.ShapedIcon
import com.hermeticvm.linkahest.ui.components.icon
import com.hermeticvm.linkahest.ui.components.shape

private val BrandPurple = Color(0xFF7C3AED)
private const val FLASK_SCALE = 1.3f
private const val FLASK_BASE_OFFSET = 0.253f

@Composable
fun MainScreen(
    settings: UserSettings,
    onNavigateToSettings: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToFrontend: (Frontend) -> Unit
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            TopAppBar(
                title = {},
                actions = {
                    IconButton(onClick = onNavigateToHistory) {
                        Icon(Icons.Outlined.History, contentDescription = "History")
                    }
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(Icons.Outlined.Settings, contentDescription = "Settings")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    scrolledContainerColor = Color.Transparent
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(padding)
                .padding(horizontal = 16.dp)
                .padding(bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Hero()
            Spacer(Modifier.height(32.dp))
            HowItWorks()
            SectionHeader("Where links go", Modifier.fillMaxWidth())
            FrontendList(settings = settings, onOpen = onNavigateToFrontend)
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun Hero() {
    val rotation by rememberInfiniteTransition(label = "hero").animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(40_000, easing = LinearEasing), RepeatMode.Restart),
        label = "heroRotation"
    )
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val squash = remember { Animatable(0f) }
    val hop = remember { Animatable(0f) }
    fun bounce() {
        haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
        scope.launch {
            squash.animateTo(1f, tween(70))
            launch { squash.animateTo(-0.4f, tween(120)); squash.animateTo(0f, spring(0.35f, Spring.StiffnessMedium)) }
            hop.animateTo(1f, tween(150, easing = FastOutSlowInEasing))
            hop.animateTo(0f, spring(0.4f, Spring.StiffnessMediumLow))
        }
    }
    Box(
        modifier = Modifier
            .size(168.dp)
            .pointerInput(Unit) { detectTapGestures { bounce() } },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { rotationZ = rotation }
                .clip(MaterialShapes.Cookie12Sided.toShape())
                .background(BrandPurple)
        )
        Image(
            painter = painterResource(R.drawable.ic_linkahest_foreground),
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val baseToCenter = size.height * FLASK_BASE_OFFSET * FLASK_SCALE
                    scaleX = FLASK_SCALE * (1f + 0.08f * squash.value)
                    scaleY = FLASK_SCALE * (1f - 0.1f * squash.value)
                    translationY = baseToCenter * 0.1f * squash.value - 14.dp.toPx() * hop.value
                }
        )
        val density = LocalDensity.current
        RisingBubbles(
            origin = with(density) { Offset(84.dp.toPx(), 40.dp.toPx()) },
            rise = 80.dp,
            modifier = Modifier.matchParentSize()
        )
    }
    Spacer(Modifier.height(24.dp))
    Text(
        text = "Linkahest",
        style = MaterialTheme.typography.displayMedium,
        color = MaterialTheme.colorScheme.onSurface
    )
    Spacer(Modifier.height(8.dp))
    Text(
        text = "Base links, distilled and purified.",
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center
    )
}

@Composable
private fun HowItWorks() {
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("How it works", style = MaterialTheme.typography.titleLarge)
            Step(1, "Tap Share on any link in any app.")
            Step(2, "Pick Linkahest from the share sheet.")
            Step(3, "Choose a cleanup, then copy, open or share the result.")
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun Step(number: Int, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(MaterialShapes.Cookie4Sided.toShape())
                .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = number.toString(),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }
        Text(text, style = MaterialTheme.typography.bodyLarge)
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun FrontendList(settings: UserSettings, onOpen: (Frontend) -> Unit) {
    val frontends = Frontend.entries
    SegmentedGroup(count = frontends.size + 1, modifier = Modifier.fillMaxWidth()) {
        SegmentedListItem(
            shapes = shapes(0),
            colors = segmentedItemColors(),
            leadingContent = {
                ShapedIcon(
                    icon = Icons.Filled.AutoFixHigh,
                    shape = MaterialShapes.Sunny,
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                )
            },
            supportingContent = { Text("Tracking parameters removed from any link") }
        ) {
            Text("Every link")
        }
        frontends.forEachIndexed { index, frontend ->
            SegmentedListItem(
                onClick = { onOpen(frontend) },
                shapes = shapes(index + 1),
                colors = segmentedItemColors(),
                leadingContent = { ShapedIcon(icon = frontend.icon, shape = frontend.shape) },
                trailingContent = {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                },
                supportingContent = {
                    Text("${frontend.frontendName} · ${frontend.effectiveInstance(settings)}")
                }
            ) {
                Text(frontend.service)
            }
        }
    }
}
