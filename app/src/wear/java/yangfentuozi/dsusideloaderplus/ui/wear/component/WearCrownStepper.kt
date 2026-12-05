/*
 * Crown (rotary) value editor for the watch build.
 *
 * The card is a BakaSU-style Wear surface. While a row is selected it takes focus and turns crown
 * rotation into steps; when it is not selected, rotary events fall through to the list scroll.
 * Wear manager UI derived from BakaSU, Copyright (C) 2026 Hanhan_awa, GPL-3.0.
 */

package yangfentuozi.dsusideloaderplus.ui.wear.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.foundation.focusable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.rotary.onRotaryScrollEvent
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.TransformingLazyColumnItemScope
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.FilledIconButton
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.IconButtonDefaults
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.lazy.TransformationSpec
import kotlin.math.abs

/**
 * A value row that can be selected by tapping; while selected, the rotating crown adjusts [value]
 * by [step] and the ± buttons offer the same adjustment for touch-only use.
 */
@Composable
fun TransformingLazyColumnItemScope.WearCrownStepper(
    transformationSpec: TransformationSpec,
    id: String,
    selectedStepper: String?,
    onSelect: (String) -> Unit,
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    step: Float,
    onValueChange: (Float) -> Unit,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    supportingText: String? = null,
) {
    val selected = selectedStepper == id
    val haptics = LocalHapticFeedback.current
    val focusRequester = remember { FocusRequester() }
    var pending by remember { mutableFloatStateOf(0f) }

    fun apply(direction: Int) {
        if (!enabled) return
        val next = (value + direction * step).coerceIn(valueRange.start, valueRange.endInclusive)
        if (next != value) {
            onValueChange(next)
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    // Selecting a row moves focus to it, which is what routes rotary events here on Wear.
    LaunchedEffect(selected, enabled) {
        if (selected && enabled) runCatching { focusRequester.requestFocus() }
    }

    val rotaryModifier = if (enabled && selected) {
        Modifier
            .onRotaryScrollEvent { event ->
                pending += event.verticalScrollPixels
                var consumed = false
                while (abs(pending) >= CrownStepThresholdPx) {
                    val direction = if (pending > 0) 1 else -1
                    apply(direction)
                    pending -= direction * CrownStepThresholdPx
                    consumed = true
                }
                consumed
            }
            .focusRequester(focusRequester)
            .focusable()
    } else {
        Modifier
    }

    WearInfoCard(
        transformationSpec,
        modifier = rotaryModifier,
        containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer else null,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Row(
            Modifier.fillMaxWidth().clickable(enabled = enabled) { onSelect(if (selected) "" else id) },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
                Spacer(Modifier.width(ButtonDefaults.IconSpacing))
            }
            Text(
                label,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleSmall,
                maxLines = 2,
                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
            )
            Text(
                valueText,
                style = MaterialTheme.typography.titleMedium,
                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.primary,
                maxLines = 1,
                textAlign = TextAlign.End,
            )
        }
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Spacer(Modifier.weight(1f))
            FilledIconButton(
                onClick = { apply(-1) },
                enabled = enabled && value > valueRange.start,
                modifier = Modifier.size(IconButtonDefaults.SmallButtonSize),
            ) {
                Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, modifier = Modifier.size(IconButtonDefaults.SmallIconSize))
            }
            FilledIconButton(
                onClick = { apply(1) },
                enabled = enabled && value < valueRange.endInclusive,
                modifier = Modifier.size(IconButtonDefaults.SmallButtonSize),
            ) {
                Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = null, modifier = Modifier.size(IconButtonDefaults.SmallIconSize))
            }
        }
        if (supportingText != null) {
            Text(
                supportingText,
                style = MaterialTheme.typography.bodyExtraSmall,
                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
            )
        }
    }
}

/** One crown detent is roughly 48 px of synthetic scroll on Wear OS. */
private const val CrownStepThresholdPx = 48f
