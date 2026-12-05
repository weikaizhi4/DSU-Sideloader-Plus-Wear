/*
 * Derived from BakaSU (wear_manager branch), Copyright (C) 2026 Hanhan_awa, GPL-3.0.
 * The reveal-gesture wrapper was replaced with a plain measured Box.
 * See THIRD_PARTY_NOTICES.md.
 */

package yangfentuozi.dsusideloaderplus.ui.wear.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.TransformingLazyColumnItemScope
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.ButtonColors
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.ListHeader
import androidx.wear.compose.material3.ListHeaderDefaults
import androidx.wear.compose.material3.ListSubHeader
import androidx.wear.compose.material3.LocalContentColor
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.lazy.TransformationSpec
import androidx.wear.compose.material3.lazy.transformedHeight

/** A non-interactive card; a null [containerColor] inherits the theme's card surface. */
@Composable
fun TransformingLazyColumnItemScope.WearInfoCard(
    transformationSpec: TransformationSpec,
    modifier: Modifier = Modifier,
    containerColor: Color? = null,
    shape: Shape = MaterialTheme.shapes.large,
    contentPadding: PaddingValues = PaddingValues(10.dp),
    verticalArrangement: Arrangement.Vertical = Arrangement.spacedBy(4.dp),
    transformed: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    val transformation = if (transformed) SurfaceTransformation(transformationSpec) else null
    val color = containerColor ?: MaterialTheme.colorScheme.surfaceContainer
    val background = remember(color) { ColorPainter(color) }
    val painter = remember(transformation, shape, background) {
        transformation?.createContainerPainter(background, shape, null) ?: background
    }
    Column(
        modifier = Modifier
            .graphicsLayer { transformation?.let { with(it) { applyContainerTransformation() } } }
            .then(if (transformed) modifier.transformedHeight(this, transformationSpec) else modifier)
            .fillMaxWidth()
            .then(if (!transformed) Modifier.clip(shape) else Modifier)
            .drawBehind { with(painter) { draw(size) } }
            .graphicsLayer {
                this.shape = shape
                clip = true
                transformation?.let { with(it) { applyContentTransformation() } }
            }
            .padding(contentPadding),
        verticalArrangement = verticalArrangement,
        content = content,
    )
}

enum class WearStatusTone { NEUTRAL, WARNING, ERROR }

private val WarningContainer = Color(0xFFFFD54F)
private val OnWarningContainer = Color(0xFF231B00)

@Composable
fun wearStatusColors(tone: WearStatusTone): Pair<Color?, Color> = when (tone) {
    WearStatusTone.NEUTRAL -> null to MaterialTheme.colorScheme.onSurfaceVariant
    WearStatusTone.WARNING -> WarningContainer to OnWarningContainer
    WearStatusTone.ERROR -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.onErrorContainer
}

/** A compact status card used for warnings and results. */
@Composable
fun TransformingLazyColumnItemScope.WearStatusItem(
    transformationSpec: TransformationSpec,
    icon: ImageVector,
    message: String,
    modifier: Modifier = Modifier,
    tone: WearStatusTone = WearStatusTone.NEUTRAL,
    centered: Boolean = false,
) {
    val (container, contentColor) = wearStatusColors(tone)
    val neutral = tone == WearStatusTone.NEUTRAL
    WearInfoCard(
        transformationSpec,
        modifier.fillMaxWidth(),
        containerColor = container,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
    ) {
        if (centered) {
            Icon(
                icon,
                contentDescription = null,
                tint = if (neutral) MaterialTheme.colorScheme.onSurfaceVariant else contentColor,
                modifier = Modifier.size(24.dp).align(Alignment.CenterHorizontally),
            )
            Text(
                message,
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.bodySmall,
                color = if (neutral) MaterialTheme.colorScheme.onSurface else contentColor,
                textAlign = TextAlign.Center,
            )
        } else {
            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    icon,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = if (neutral) LocalContentColor.current else contentColor,
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    message,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodySmall,
                    color = if (neutral) MaterialTheme.colorScheme.onSurface else contentColor,
                )
            }
        }
    }
}

/** Centered page title; Wear uses the curved time text on round screens. */
@Composable
fun TransformingLazyColumnItemScope.WearPageHeader(
    transformationSpec: TransformationSpec,
    title: String,
) {
    val headerModifier = Modifier.fillMaxWidth().transformedHeight(this, transformationSpec)
    Column(Modifier.fillMaxWidth()) {
        ListHeader(
            modifier = headerModifier,
            transformation = SurfaceTransformation(transformationSpec),
            contentPadding = ListHeaderDefaults.ContentPadding,
        ) {
            Text(title, textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
fun TransformingLazyColumnItemScope.WearSectionHeader(
    transformationSpec: TransformationSpec,
    title: String,
) {
    Box(Modifier.fillMaxWidth().transformedHeight(this, transformationSpec), propagateMinConstraints = true) {
        ListSubHeader(
            modifier = Modifier.fillMaxWidth(),
            transformation = SurfaceTransformation(transformationSpec),
        ) {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text(title, Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
            }
        }
    }
}

val WearCompactRowHeight = 48.dp

fun Modifier.wearCompactRow(compact: Boolean): Modifier = if (compact) heightIn(min = WearCompactRowHeight) else this

/** A full-width Wear button with an optional icon and secondary line. */
@Composable
fun TransformingLazyColumnItemScope.WearActionButton(
    transformationSpec: TransformationSpec,
    icon: ImageVector?,
    label: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    secondaryText: String? = null,
    colors: ButtonColors = ButtonDefaults.filledTonalButtonColors(),
    largeIcon: Boolean = false,
    isLoading: Boolean = false,
) {
    Box(
        Modifier.minimumVerticalContentPadding(ButtonDefaults.minimumVerticalListContentPadding)
            .transformedHeight(this, transformationSpec),
        propagateMinConstraints = true,
    ) {
        Button(
            onClick = onClick,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth(),
            transformation = SurfaceTransformation(transformationSpec),
            colors = colors,
            contentPadding = if (largeIcon) ButtonDefaults.ButtonWithLargeIconContentPadding else ButtonDefaults.ContentPadding,
            icon = icon?.let {
                {
                    if (isLoading) {
                        WearLoadingIndicator(Modifier.size(ButtonDefaults.IconSize))
                    } else {
                        Icon(it, contentDescription = null, modifier = Modifier.size(if (largeIcon) ButtonDefaults.LargeIconSize else ButtonDefaults.IconSize))
                    }
                }
            },
            secondaryLabel = secondaryText?.let { text -> { WearAutoMarqueeText(text, maxLines = 2) } },
        ) {
            WearAutoMarqueeText(label)
        }
    }
}

@Composable
fun WearBadge(
    text: String,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.tertiary,
    contentColor: Color = MaterialTheme.colorScheme.onTertiary,
) {
    Text(
        text,
        modifier = modifier
            .background(containerColor, MaterialTheme.shapes.extraSmall)
            .padding(horizontal = 4.dp),
        color = contentColor,
        style = MaterialTheme.typography.bodyExtraSmall,
        maxLines = 1,
    )
}

@Composable
fun TransformingLazyColumnItemScope.WearEmptyState(
    transformationSpec: TransformationSpec,
    icon: ImageVector,
    text: String,
) {
    WearScaledItem(transformationSpec) {
        Column(Modifier.fillMaxWidth().padding(vertical = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(ButtonDefaults.LargeIconSize))
            Text(
                text,
                modifier = Modifier.padding(top = 8.dp),
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/** Scales a custom item with the same height and visual spec as Wear Material items. */
@Composable
fun TransformingLazyColumnItemScope.WearScaledItem(
    transformationSpec: TransformationSpec,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = Modifier.fillMaxWidth().graphicsLayer {
            with(transformationSpec) { applyContainerTransformation(scrollProgress) }
        }.then(modifier.transformedHeight(this, transformationSpec)).graphicsLayer {
            with(transformationSpec) { applyContentTransformation(scrollProgress) }
        },
        content = content,
    )
}
