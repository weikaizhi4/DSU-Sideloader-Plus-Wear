/*
 * Derived from BakaSU (wear_manager branch), Copyright (C) 2026 Hanhan_awa, GPL-3.0.
 * See THIRD_PARTY_NOTICES.md.
 */

package yangfentuozi.dsusideloaderplus.ui.wear.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.wear.compose.foundation.lazy.TransformingLazyColumnItemScope
import androidx.wear.compose.material3.ButtonColors
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.FilledTonalButton
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.SwitchButton
import androidx.wear.compose.material3.SwitchButtonDefaults
import androidx.wear.compose.material3.lazy.TransformationSpec
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material3.lazy.transformedHeight

/** A Wear switch row with a label, optional secondary line and icon. */
@Composable
fun TransformingLazyColumnItemScope.WearSettingsSwitchWidget(
    transformationSpec: TransformationSpec,
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    secondaryLabel: String? = null,
    compact: Boolean = false,
    largeIcon: Boolean = false,
    iconContent: (@Composable BoxScope.() -> Unit)? = null,
) {
    SwitchButton(
        modifier = Modifier.transformedHeight(this, transformationSpec).fillMaxWidth()
            .minimumVerticalContentPadding(ButtonDefaults.minimumVerticalListContentPadding)
            .wearCompactRow(compact),
        contentPadding = if (compact) ButtonDefaults.ContentPadding else SwitchButtonDefaults.ContentPadding,
        transformation = SurfaceTransformation(transformationSpec),
        checked = checked,
        onCheckedChange = onCheckedChange,
        enabled = enabled,
        icon = iconContent ?: icon?.let {
            {
                Icon(
                    it,
                    contentDescription = null,
                    modifier = Modifier.size(if (largeIcon) ButtonDefaults.LargeIconSize else ButtonDefaults.IconSize),
                )
            }
        },
        secondaryLabel = secondaryLabel?.let { text -> { WearAutoMarqueeText(text, maxLines = 2) } },
        label = { WearAutoMarqueeText(label) },
    )
}

/** A tonal button that navigates to another Wear page, with an optional secondary line. */
@Composable
fun TransformingLazyColumnItemScope.WearSettingsJumpPageWidget(
    spec: TransformationSpec,
    title: String,
    onClick: () -> Unit,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    description: String? = null,
    largeIcon: Boolean = false,
    titleBadge: String? = null,
    iconContent: (@Composable BoxScope.() -> Unit)? = null,
    colors: ButtonColors = ButtonDefaults.filledTonalButtonColors(),
    contentPadding: PaddingValues = if (largeIcon) ButtonDefaults.ButtonWithLargeIconContentPadding else ButtonDefaults.ContentPadding,
) {
    Box(
        Modifier.minimumVerticalContentPadding(ButtonDefaults.minimumVerticalListContentPadding)
            .transformedHeight(this, spec),
        propagateMinConstraints = true,
    ) {
        FilledTonalButton(
            onClick = onClick,
            enabled = enabled,
            colors = colors,
            modifier = Modifier.fillMaxWidth(),
            transformation = SurfaceTransformation(spec),
            contentPadding = contentPadding,
            icon = iconContent ?: icon?.let {
                {
                    Icon(
                        it,
                        contentDescription = null,
                        modifier = Modifier.size(if (largeIcon) ButtonDefaults.LargeIconSize else ButtonDefaults.IconSize),
                    )
                }
            },
            secondaryLabel = description?.let { text -> { WearAutoMarqueeText(text, maxLines = 2) } },
        ) {
            if (titleBadge == null) {
                WearAutoMarqueeText(title)
            } else {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    WearAutoMarqueeText(title, Modifier.weight(1f, fill = false))
                    WearBadge(titleBadge)
                }
            }
        }
    }
}
