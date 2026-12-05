/*
 * Derived from BakaSU (wear_manager branch), Copyright (C) 2026 Hanhan_awa, GPL-3.0.
 * Trimmed to the chrome used by this app. See THIRD_PARTY_NOTICES.md.
 */

package yangfentuozi.dsusideloaderplus.ui.wear.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.CurvedAlignment
import androidx.wear.compose.foundation.CurvedModifier
import androidx.wear.compose.foundation.curvedBox
import androidx.wear.compose.foundation.curvedComposable
import androidx.wear.compose.foundation.weight
import androidx.wear.compose.foundation.lazy.TransformingLazyColumnState
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScrollIndicator
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.TimeText
import androidx.wear.compose.material3.TimeTextDefaults
import androidx.wear.compose.material3.curvedText
import androidx.wear.compose.material3.timeTextCurvedText
import yangfentuozi.dsusideloaderplus.R

/**
 * The TOML-style time slot used by every Wear screen. [title], when not null, replaces the clock
 * with the page title (sub pages); the pager keeps the clock on its root pages.
 */
@Composable
fun WearTimeText(title: String? = null) {
    val label = title ?: stringResource(R.string.app_name)
    if (LocalConfiguration.current.isScreenRound) {
        val curvedStyle = TimeTextDefaults.timeTextStyle()
        TimeText { time ->
            if (title != null) {
                curvedBox(
                    modifier = CurvedModifier.weight(1f),
                    radialAlignment = CurvedAlignment.Radial.Inner,
                    angularAlignment = CurvedAlignment.Angular.End,
                ) {
                    curvedText(title, style = curvedStyle, overflow = TextOverflow.Ellipsis)
                    curvedComposable { Box(Modifier) }
                }
            } else {
                timeTextCurvedText(time)
            }
        }
    } else {
        val time = TimeTextDefaults.rememberTimeSource(TimeTextDefaults.timeFormat()).currentTime()
        val style = TimeTextDefaults.timeTextStyle()
        Box(
            Modifier.fillMaxWidth().padding(TimeTextDefaults.ContentPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            Text(
                title ?: time,
                style = MaterialTheme.typography.labelSmall,
                color = style.color,
                modifier = Modifier.background(TimeTextDefaults.backgroundColor(), CircleShape)
                    .padding(horizontal = with(LocalDensity.current) { style.lineHeight.toDp() / 2 })
                    .semantics { heading() },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** Scroll indicator for the Wear list (round arc and square track are handled by the library). */
@Composable
fun WearScrollIndicator(state: TransformingLazyColumnState) {
    ScrollIndicator(state)
}
