package com.hermeticvm.linkahest.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.SmartDisplay
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemColors
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.hermeticvm.linkahest.data.models.Frontend

@Composable
fun SectionHeader(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier
            .padding(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 8.dp)
            .semantics { heading() }
    )
}

class SegmentedGroupScope internal constructor(private val count: Int) {
    @Composable
    fun shapes(index: Int): ListItemShapes = ListItemDefaults.segmentedShapes(index, count)
}

@Composable
fun SegmentedGroup(
    count: Int,
    modifier: Modifier = Modifier,
    content: @Composable SegmentedGroupScope.() -> Unit
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
    ) {
        SegmentedGroupScope(count).content()
    }
}

@Composable
fun segmentedItemColors(): ListItemColors = ListItemDefaults.segmentedColors(
    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ShapedIcon(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.secondaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onSecondaryContainer,
    size: Dp = 40.dp,
    shape: androidx.graphics.shapes.RoundedPolygon = MaterialShapes.Cookie9Sided
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(shape.toShape())
            .background(containerColor),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(size * 0.5f)
        )
    }
}

val Frontend.icon: ImageVector
    get() = when (this) {
        Frontend.YOUTUBE -> Icons.Filled.SmartDisplay
        Frontend.TWITTER -> Icons.Filled.AlternateEmail
        Frontend.REDDIT -> Icons.Filled.Forum
        Frontend.MEDIUM -> Icons.AutoMirrored.Filled.Article
    }

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
val Frontend.shape: androidx.graphics.shapes.RoundedPolygon
    get() = when (this) {
        Frontend.YOUTUBE -> MaterialShapes.Cookie9Sided
        Frontend.TWITTER -> MaterialShapes.Clover4Leaf
        Frontend.REDDIT -> MaterialShapes.SoftBurst
        Frontend.MEDIUM -> MaterialShapes.Cookie6Sided
    }

fun transformationIcon(type: String): ImageVector =
    Frontend.forTransformationType(type)?.icon ?: Icons.Filled.AutoFixHigh

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
fun transformationShape(type: String): androidx.graphics.shapes.RoundedPolygon =
    Frontend.forTransformationType(type)?.shape ?: MaterialShapes.Sunny

fun transformationLabel(type: String): String =
    Frontend.forTransformationType(type)?.let { "${it.service} → ${it.frontendName}" }
        ?: "Tracking removed"
