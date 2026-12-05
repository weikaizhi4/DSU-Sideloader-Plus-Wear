package yangfentuozi.dsusideloaderplus.ui.wear.screen

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import yangfentuozi.dsusideloaderplus.util.collectAsStateWithLifecycle
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import yangfentuozi.dsusideloaderplus.BuildConfig
import yangfentuozi.dsusideloaderplus.R
import yangfentuozi.dsusideloaderplus.ui.screen.about.AboutViewModel
import yangfentuozi.dsusideloaderplus.ui.screen.about.UpdateStatus
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearChip
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearChipEmphasis
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearList
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearPageHeader
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearSectionHeader
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearTimeText

private const val FORK_URL = "https://github.com/weikaizhi4/DSU-Sideloader-Plus-Wear"
private const val UPSTREAM_URL = "https://github.com/yangFenTuoZi/DSU-Sideloader-Plus"

/** Version, updater, repository and licence entry points. */
@Composable
fun WearAboutPage(
    viewModel: AboutViewModel,
    onBack: () -> Unit,
    onOpenLibraries: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val uriHandler = LocalUriHandler.current
    val listState = rememberTransformingLazyColumnState()
    val updater = uiState.updaterCardState

    WearList(listState = listState, onBack = onBack, timeText = { WearTimeText(stringResource(R.string.about)) }) { spec ->
        item { WearPageHeader(spec, stringResource(R.string.app_name)) }
        item {
            WearChip(
                spec,
                stringResource(R.string.version_info, BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE),
                secondaryLabel = "Wear OS · wear_manager UI",
                icon = Icons.Rounded.Info,
            )
        }

        item { WearSectionHeader(spec, stringResource(R.string.check_updates_title)) }
        item {
            WearChip(
                spec,
                stringResource(R.string.check_updates_title),
                secondaryLabel = when (updater.updateStatus) {
                    UpdateStatus.NOT_CHECKED -> stringResource(R.string.check_updates_text_idle)
                    UpdateStatus.CHECKING_FOR_UPDATES -> stringResource(R.string.processing)
                    UpdateStatus.NO_UPDATE_FOUND -> stringResource(R.string.check_updates_text_updated)
                    UpdateStatus.UPDATE_FOUND -> stringResource(R.string.check_updates_text_found, updater.updateVersion)
                },
                icon = Icons.Rounded.Refresh,
                onClick = {
                    if (uiState.isUpdaterAvailable) viewModel.onClickCheckUpdates()
                    else uriHandler.openUri(FORK_URL)
                },
            )
        }
        if (updater.updateStatus == UpdateStatus.UPDATE_FOUND || updater.isDownloading) {
            item {
                WearChip(
                    spec,
                    stringResource(R.string.download),
                    secondaryLabel = updater.updateVersion,
                    icon = Icons.Rounded.Settings,
                    emphasis = WearChipEmphasis.HIGH,
                    onClick = { viewModel.onClickDownloadUpdate() },
                )
            }
        }
        if (updater.isDownloading) {
            item { WearProgressCard(spec, stringResource(R.string.download), updater.progressBar) }
        }

        item { WearSectionHeader(spec, stringResource(R.string.application)) }
        item {
            WearChip(
                spec,
                stringResource(R.string.github_repo),
                secondaryLabel = FORK_URL,
                icon = Icons.Rounded.Info,
                onClick = { uriHandler.openUri(FORK_URL) },
            )
        }
        item {
            WearChip(
                spec,
                stringResource(R.string.role_original_developer),
                secondaryLabel = UPSTREAM_URL,
                icon = Icons.Rounded.Check,
                onClick = { uriHandler.openUri(UPSTREAM_URL) },
            )
        }
        item {
            WearChip(
                spec,
                stringResource(R.string.libraries_title),
                secondaryLabel = stringResource(R.string.libraries_description),
                icon = Icons.Rounded.Settings,
                onClick = onOpenLibraries,
            )
        }
        item {
            WearChip(
                spec,
                "GPL-3.0",
                secondaryLabel = stringResource(R.string.wear_license_summary),
                icon = Icons.Rounded.Info,
            )
        }
    }
}
