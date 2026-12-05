/*
 * Derived from BakaSU (wear_manager branch), Copyright (C) 2026 Hanhan_awa, GPL-3.0.
 * The panel/reveal and refresh gesture machinery was removed; app navigation uses pages.
 * See THIRD_PARTY_NOTICES.md.
 */

package yangfentuozi.dsusideloaderplus.ui.wear.component

import androidx.compose.foundation.gestures.ScrollableDefaults
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalScrollCaptureInProgress
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.TransformingLazyColumnScope
import androidx.wear.compose.foundation.lazy.TransformingLazyColumnState
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.foundation.rotary.RotaryScrollableDefaults
import androidx.wear.compose.material3.EdgeButton
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.lazy.ResponsiveTransformationSpec
import androidx.wear.compose.material3.lazy.TransformationSpec
import androidx.wear.compose.material3.lazy.TransformationVariableSpec
import androidx.wear.compose.material3.lazy.rememberTransformationSpec
import yangfentuozi.dsusideloaderplus.R

/** Item spacing used by every Wear list in the app. */
val WearItemSpacing = 4.dp

/**
 * A Wear screen whose crown and vertical touch gestures scroll only its own list.
 * Items receive the [TransformationSpec] so cards scale and fade like Wear Material 3 items.
 */
@Composable
fun WearList(
    isLoading: Boolean = false,
    onBack: (() -> Unit)? = null,
    onConfirm: (() -> Unit)? = null,
    confirmLabel: String? = null,
    confirmEnabled: Boolean = true,
    timeText: (@Composable () -> Unit)? = null,
    listState: TransformingLazyColumnState = rememberTransformingLazyColumnState(),
    contentPaddingTop: androidx.compose.ui.unit.Dp = 0.dp,
    content: TransformingLazyColumnScope.(TransformationSpec) -> Unit,
) {
    val configuration = LocalConfiguration.current
    val density = LocalDensity.current
    val flingBehavior = ScrollableDefaults.flingBehavior()
    // Wear Compose 1.7.1 creates a fresh accumulator per call; keep it across recompositions so a
    // stream of crown events can finish its scroll animation.
    val behavior = RotaryScrollableDefaults.behavior(listState, flingBehavior)
    val rotaryBehavior = remember(listState, flingBehavior, density, configuration) { behavior }
    val transformationSpec = rememberWearTransformationSpec()
    val loadingDescription = stringResource(R.string.wear_loading)
    val listContent: @Composable (PaddingValues) -> Unit = { scaffoldPadding ->
        val layoutDirection = LocalLayoutDirection.current
        val timeSpace = with(LocalDensity.current) { MaterialTheme.typography.labelMedium.lineHeight.toDp() } +
            if (configuration.isScreenRound) 20.dp else 12.dp
        val padding = PaddingValues(
            start = scaffoldPadding.calculateStartPadding(layoutDirection),
            end = scaffoldPadding.calculateEndPadding(layoutDirection),
            top = maxOf(scaffoldPadding.calculateTopPadding(), timeSpace) + contentPaddingTop,
            bottom = scaffoldPadding.calculateBottomPadding(),
        )
        if (isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                WearLoadingIndicator(
                    Modifier.semanticsDescription(loadingDescription),
                )
            }
        } else {
            TransformingLazyColumn(
                modifier = Modifier.fillMaxSize(),
                state = listState,
                contentPadding = padding,
                verticalArrangement = Arrangement.spacedBy(WearItemSpacing, Alignment.Top),
                flingBehavior = ScrollableDefaults.flingBehavior(),
                // Crown / rotary encoder scrolling for every list page.
                rotaryScrollableBehavior = rotaryBehavior,
            ) {
                content(transformationSpec)
            }
        }
    }
    ScreenScaffold(
        scrollState = listState,
        timeText = timeText,
        scrollIndicator = { if (!LocalScrollCaptureInProgress.current) WearScrollIndicator(listState) },
        edgeButton = {
            when {
                onConfirm != null -> EdgeButton(
                    onClick = onConfirm,
                    enabled = confirmEnabled,
                ) {
                    if (confirmLabel != null) {
                        WearAutoMarqueeText(confirmLabel)
                    } else {
                        Icon(
                            Icons.Rounded.Check,
                            contentDescription = stringResource(R.string.proceed),
                            modifier = Modifier.padding(2.dp),
                        )
                    }
                }

                onBack != null -> EdgeButton(onClick = onBack) {
                    Icon(
                        Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.wear_back),
                        modifier = Modifier.padding(2.dp),
                    )
                }
            }
        },
    ) { listContent(it) }
}

@Composable
internal fun rememberWearTransformationSpec(): TransformationSpec =
    if (LocalConfiguration.current.isScreenRound) {
        rememberTransformationSpec()
    } else {
        rememberTransformationSpec(SquareSmallScreenSpec, SquareLargeScreenSpec)
    }

private val SquareItemSpec = TransformationVariableSpec(1f)
private val SquareSmallScreenSpec = ResponsiveTransformationSpec.smallScreen(
    containerAlpha = SquareItemSpec,
    contentAlpha = SquareItemSpec,
    scale = SquareItemSpec,
)
private val SquareLargeScreenSpec = ResponsiveTransformationSpec.largeScreen(
    containerAlpha = SquareItemSpec,
    contentAlpha = SquareItemSpec,
    scale = SquareItemSpec,
)
