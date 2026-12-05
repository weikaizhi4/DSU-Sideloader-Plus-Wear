/*
 * Derived from BakaSU (wear_manager branch), Copyright (C) 2026 Hanhan_awa, GPL-3.0.
 * See THIRD_PARTY_NOTICES.md.
 */

package yangfentuozi.dsusideloaderplus.ui.wear.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.TransformingLazyColumnItemScope
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.LocalTextStyle
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.lazy.TransformationSpec
import androidx.wear.compose.material3.lazy.transformedHeight

enum class WearChipEmphasis { HIGH, MEDIUM, ERROR }

/**
 * The main list element: a tappable card with a headline, an optional secondary line and badges.
 * A null [onClick] renders a non-interactive information card.
 */
@Composable
fun TransformingLazyColumnItemScope.WearChip(
    transformationSpec: TransformationSpec,
    label: String,
    modifier: Modifier = Modifier,
    secondaryLabel: String? = null,
    icon: ImageVector? = null,
    emphasis: WearChipEmphasis = WearChipEmphasis.MEDIUM,
    headlineBadges: List<String> = emptyList(),
    secondaryLabelStyle: TextStyle? = null,
    onClick: (() -> Unit)? = null,
) {
    val labelLines = when {
        secondaryLabel != null -> 1
        onClick != null -> 3
        else -> 2
    }
    val centered = icon == null && secondaryLabel == null
    if (onClick != null) {
        BoxWithTransformedHeight(transformationSpec, ButtonDefaults.minimumVerticalListContentPadding) {
            Button(
                onClick = onClick,
                modifier = Modifier.fillMaxWidth(),
                transformation = SurfaceTransformation(transformationSpec),
                colors = when (emphasis) {
                    WearChipEmphasis.HIGH -> ButtonDefaults.buttonColors()

                    WearChipEmphasis.MEDIUM -> ButtonDefaults.filledTonalButtonColors()

                    WearChipEmphasis.ERROR -> ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer,
                        secondaryContentColor = MaterialTheme.colorScheme.onErrorContainer,
                        iconColor = MaterialTheme.colorScheme.onErrorContainer,
                    )
                },
                icon = icon?.let { { Icon(it, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize)) } },
                secondaryLabel = secondaryLabel?.let { text ->
                    { WearAutoMarqueeText(text, style = secondaryLabelStyle ?: LocalTextStyle.current, maxLines = 2) }
                },
            ) {
                WearChipHeadline(label, 1, centered, headlineBadges, marquee = true)
            }
        }
        return
    }

    val scheme = MaterialTheme.colorScheme
    val (container, content, secondaryContent) = when (emphasis) {
        WearChipEmphasis.HIGH -> Triple(scheme.primary, scheme.onPrimary, scheme.onPrimary)
        WearChipEmphasis.MEDIUM -> Triple(null, scheme.onSurface, scheme.onSurfaceVariant)
        WearChipEmphasis.ERROR -> Triple(scheme.errorContainer, scheme.onErrorContainer, scheme.onErrorContainer)
    }
    WearInfoCard(
        transformationSpec,
        modifier = modifier.heightIn(min = ButtonDefaults.Height),
        containerColor = container,
        shape = ButtonDefaults.shape,
        contentPadding = ButtonDefaults.ContentPadding,
        verticalArrangement = Arrangement.Center,
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = content, modifier = Modifier.size(ButtonDefaults.IconSize))
                Spacer(Modifier.width(ButtonDefaults.IconSpacing))
            }
            Column(Modifier.weight(1f)) {
                WearChipHeadline(label, labelLines, centered, headlineBadges, content, MaterialTheme.typography.labelMedium)
                if (secondaryLabel != null) {
                    Text(
                        secondaryLabel,
                        color = secondaryContent,
                        style = secondaryLabelStyle ?: MaterialTheme.typography.labelSmall,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

/* Applies the list's height measurement outside the button's own surface layer. */
@Composable
private fun TransformingLazyColumnItemScope.BoxWithTransformedHeight(
    transformationSpec: TransformationSpec,
    topPadding: androidx.compose.ui.unit.Dp,
    content: @Composable () -> Unit,
) {
    androidx.compose.foundation.layout.Box(
        Modifier.minimumVerticalContentPadding(topPadding).transformedHeight(this, transformationSpec),
        propagateMinConstraints = true,
    ) { content() }
}

@Composable
private fun WearChipHeadline(
    label: String,
    maxLines: Int,
    centered: Boolean,
    badges: List<String>,
    contentColor: Color = Color.Unspecified,
    style: TextStyle = LocalTextStyle.current,
    marquee: Boolean = false,
) {
    if (marquee && badges.isEmpty()) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            WearAutoMarqueeText(label, Modifier.weight(1f, fill = false), color = contentColor, style = style)
        }
        return
    }
    if (badges.isEmpty()) {
        Text(
            label,
            color = contentColor,
            style = style,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
            modifier = if (centered) Modifier.fillMaxWidth() else Modifier,
            textAlign = if (centered) TextAlign.Center else TextAlign.Start,
        )
        return
    }
    Text(
        label,
        color = contentColor,
        style = style,
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Ellipsis,
    )
}
