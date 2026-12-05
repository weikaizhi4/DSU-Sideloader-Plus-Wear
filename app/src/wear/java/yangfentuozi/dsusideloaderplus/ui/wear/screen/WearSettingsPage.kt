package yangfentuozi.dsusideloaderplus.ui.wear.screen

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import yangfentuozi.dsusideloaderplus.util.collectAsStateWithLifecycle
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.AlertDialog
import androidx.wear.compose.material3.AlertDialogDefaults
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import yangfentuozi.dsusideloaderplus.R
import yangfentuozi.dsusideloaderplus.preferences.AppPrefs
import yangfentuozi.dsusideloaderplus.ui.screen.settings.SettingsViewModel
import yangfentuozi.dsusideloaderplus.ui.wear.WearRoute
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearChip
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearList
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearPageHeader
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearSectionHeader
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearSettingsSwitchWidget
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearTimeText
import yangfentuozi.dsusideloaderplus.util.OperationMode

/** Settings page: the same preferences as the phone build, as Wear switches. */
@Composable
fun WearSettingsPage(
    viewModel: SettingsViewModel,
    onNavigate: (WearRoute) -> Unit,
    onExit: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val listState = rememberTransformingLazyColumnState()
    var showBuiltinWarning by remember { mutableStateOf(false) }
    var showStorageWarning by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { viewModel.checkDevOpt() }

    fun pref(key: String): Boolean = uiState.preferences[key] ?: false

    WearList(listState = listState, timeText = { WearTimeText() }) { spec ->
        item { WearPageHeader(spec, stringResource(R.string.settings)) }

        item { WearSectionHeader(spec, stringResource(R.string.installation)) }
        item {
            WearSettingsSwitchWidget(
                spec,
                stringResource(R.string.builtin_installer),
                pref(AppPrefs.USE_BUILTIN_INSTALLER),
                { enabled ->
                    if (enabled) showBuiltinWarning = true
                    viewModel.togglePreference(AppPrefs.USE_BUILTIN_INSTALLER, enabled)
                },
                enabled = uiState.isRoot && !viewModel.isAndroidQ(),
                icon = Icons.Rounded.Settings,
                secondaryLabel = when {
                    viewModel.isAndroidQ() -> stringResource(R.string.unsupported)
                    uiState.isRoot -> stringResource(R.string.builtin_installer_description)
                    else -> stringResource(R.string.requires_root)
                },
            )
        }
        item {
            WearSettingsSwitchWidget(
                spec,
                stringResource(R.string.unmount_sd_title),
                pref(AppPrefs.UMOUNT_SD),
                { viewModel.togglePreference(AppPrefs.UMOUNT_SD, it) },
                icon = Icons.Rounded.Delete,
                secondaryLabel = stringResource(R.string.unmount_sd_description),
            )
        }
        item {
            WearSettingsSwitchWidget(
                spec,
                stringResource(R.string.keep_screen_on),
                pref(AppPrefs.KEEP_SCREEN_ON),
                { viewModel.togglePreference(AppPrefs.KEEP_SCREEN_ON, it) },
                icon = Icons.Rounded.Info,
            )
        }

        if (uiState.isDevOptEnabled) {
            item { WearSectionHeader(spec, stringResource(R.string.developer_options)) }
            item {
                WearSettingsSwitchWidget(
                    spec,
                    stringResource(R.string.storage_check_title),
                    pref(AppPrefs.DISABLE_STORAGE_CHECK),
                    { enabled ->
                        if (enabled) showStorageWarning = true
                        viewModel.togglePreference(AppPrefs.DISABLE_STORAGE_CHECK, enabled)
                    },
                    icon = Icons.Rounded.Warning,
                    secondaryLabel = stringResource(R.string.storage_check_description),
                )
            }
            if (viewModel.getOperationMode() != OperationMode.ADB) {
                item {
                    WearSettingsSwitchWidget(
                        spec,
                        stringResource(R.string.full_logcat_logging_title),
                        pref(AppPrefs.FULL_LOGCAT_LOGGING),
                        { viewModel.togglePreference(AppPrefs.FULL_LOGCAT_LOGGING, it) },
                        icon = Icons.Rounded.Info,
                        secondaryLabel = stringResource(R.string.full_logcat_logging_description),
                    )
                }
            }
        }

        item { WearSectionHeader(spec, stringResource(R.string.other)) }
        item {
            WearChip(
                spec,
                stringResource(R.string.operation_mode),
                secondaryLabel = viewModel.checkOperationMode(),
                icon = Icons.Rounded.Settings,
            )
        }
        item {
            WearChip(
                spec,
                stringResource(R.string.about),
                secondaryLabel = stringResource(R.string.about_description),
                icon = Icons.Rounded.Info,
                onClick = { onNavigate(WearRoute.About) },
            )
        }
        item {
            WearChip(
                spec,
                stringResource(R.string.close_app),
                icon = Icons.Rounded.Delete,
                onClick = onExit,
            )
        }
    }

    if (showBuiltinWarning) {
        AlertDialog(
            visible = true,
            onDismissRequest = {
                showBuiltinWarning = false
                viewModel.togglePreference(AppPrefs.USE_BUILTIN_INSTALLER, false)
            },
            icon = { Icon(Icons.Rounded.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
            title = { Text(stringResource(R.string.experimental_feature), textAlign = TextAlign.Center) },
            text = { Text(stringResource(R.string.experimental_feature_description)) },
            confirmButton = { AlertDialogDefaults.ConfirmButton(onClick = { showBuiltinWarning = false }) },
            dismissButton = {
                AlertDialogDefaults.DismissButton(
                    onClick = {
                        showBuiltinWarning = false
                        viewModel.togglePreference(AppPrefs.USE_BUILTIN_INSTALLER, false)
                    },
                )
            },
        )
    }

    if (showStorageWarning) {
        AlertDialog(
            visible = true,
            onDismissRequest = {
                showStorageWarning = false
                viewModel.togglePreference(AppPrefs.DISABLE_STORAGE_CHECK, false)
            },
            icon = { Icon(Icons.Rounded.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
            title = { Text(stringResource(R.string.warning_storage_check_title), textAlign = TextAlign.Center) },
            text = { Text(stringResource(R.string.warning_storage_check_description)) },
            confirmButton = { AlertDialogDefaults.ConfirmButton(onClick = { showStorageWarning = false }) },
            dismissButton = {
                AlertDialogDefaults.DismissButton(
                    onClick = {
                        showStorageWarning = false
                        viewModel.togglePreference(AppPrefs.DISABLE_STORAGE_CHECK, false)
                    },
                )
            },
        )
    }
}
