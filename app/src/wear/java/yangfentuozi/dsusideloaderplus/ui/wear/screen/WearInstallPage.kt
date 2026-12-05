package yangfentuozi.dsusideloaderplus.ui.wear.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import yangfentuozi.dsusideloaderplus.util.collectAsStateWithLifecycle
import androidx.wear.compose.foundation.lazy.TransformingLazyColumnItemScope
import androidx.wear.compose.foundation.lazy.TransformingLazyColumnScope
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.AlertDialog
import androidx.wear.compose.material3.AlertDialogDefaults
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.IconButtonDefaults
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.lazy.TransformationSpec
import kotlinx.coroutines.flow.collectLatest
import yangfentuozi.dsusideloaderplus.R
import yangfentuozi.dsusideloaderplus.preparation.InstallationStep
import yangfentuozi.dsusideloaderplus.ui.screen.home.AdditionalCardState
import yangfentuozi.dsusideloaderplus.ui.screen.home.HomeUiState
import yangfentuozi.dsusideloaderplus.ui.screen.home.HomeViewModel
import yangfentuozi.dsusideloaderplus.ui.util.KeepScreenOn
import yangfentuozi.dsusideloaderplus.ui.wear.WearRoute
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearActionButton
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearChip
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearChipEmphasis
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearInfoCard
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearList
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearLoadingIndicator
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearPageHeader
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearProgressRing
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearSectionHeader
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearStatusItem
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearStatusTone
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearTimeText
import yangfentuozi.dsusideloaderplus.ui.wear.file.WearWorkspace

/**
 * The watch home page: prerequisite notices, the installation state machine and the entry points
 * for the rest of the app. The state machine mirrors the phone InstallationCard one-to-one.
 */
@Composable
fun WearInstallPage(
    viewModel: HomeViewModel,
    onNavigate: (WearRoute) -> Unit,
    onPickFile: () -> Unit,
    onOpenImages: () -> Unit,
    onExit: () -> Unit,
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val listState = rememberTransformingLazyColumnState()
    var notice by remember { mutableStateOf<InstallNotice?>(null) }
    var askDiscard by remember { mutableStateOf(false) }

    if (uiState.shouldKeepScreenOn) KeepScreenOn()

    LaunchedEffect(Unit) {
        viewModel.setupUserPreferences()
        viewModel.session.operationMode.collectLatest {
            viewModel.initialChecks()
        }
    }

    val whatIsDsu = stringResource(R.string.what_is_dsu)
    val whatIsDsuDescription = stringResource(R.string.what_is_dsu_description)

    WearList(listState = listState, timeText = { WearTimeText() }) { spec ->
        item { WearPageHeader(spec, stringResource(R.string.app_name)) }

        if (uiState.additionalCard != AdditionalCardState.NONE) {
            item {
                when (uiState.additionalCard) {
                    AdditionalCardState.NO_DYNAMIC_PARTITIONS ->
                        WearStatusItem(spec, Icons.Rounded.Warning, stringResource(R.string.device_unsupported_description), tone = WearStatusTone.ERROR)

                    AdditionalCardState.SETUP_STORAGE ->
                        WearStatusItem(spec, Icons.Rounded.Settings, stringResource(R.string.setup_storage_description), tone = WearStatusTone.WARNING)

                    AdditionalCardState.UNAVAIABLE_STORAGE ->
                        WearStatusItem(
                            spec,
                            Icons.Rounded.Warning,
                            stringResource(R.string.storage_warning_description, viewModel.allocPercentageInt.toString()),
                            tone = WearStatusTone.WARNING,
                        )

                    AdditionalCardState.MISSING_READ_LOGS_PERMISSION ->
                        WearStatusItem(spec, Icons.Rounded.Info, stringResource(R.string.missing_permission_description), tone = WearStatusTone.WARNING)

                    AdditionalCardState.GRANTING_READ_LOGS_PERMISSION ->
                        WearInfoCard(spec) {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                WearLoadingIndicator(Modifier.size(20.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(stringResource(R.string.granting_permission), style = MaterialTheme.typography.bodySmall)
                            }
                        }

                    AdditionalCardState.BOOTLOADER_UNLOCKED_WARNING ->
                        WearStatusItem(spec, Icons.Rounded.Warning, stringResource(R.string.unlocked_bl_warn_desc), tone = WearStatusTone.WARNING)

                    AdditionalCardState.NONE -> Unit
                }
            }
        }

        when (uiState.additionalCard) {
            AdditionalCardState.SETUP_STORAGE -> item {
                WearActionButton(
                    spec,
                    Icons.Rounded.Check,
                    stringResource(R.string.wear_prepare_workspace),
                    { viewModel.useInternalWorkspace(WearWorkspace.treeUri(context)) },
                    colors = ButtonDefaults.buttonColors(),
                    largeIcon = true,
                )
            }

            AdditionalCardState.BOOTLOADER_UNLOCKED_WARNING -> item {
                WearActionButton(
                    spec,
                    Icons.Rounded.Check,
                    stringResource(R.string.wear_i_understand),
                    { viewModel.onClickBootloaderUnlockedWarning() },
                    colors = ButtonDefaults.buttonColors(),
                )
            }

            AdditionalCardState.NO_DYNAMIC_PARTITIONS -> {
                item {
                    WearActionButton(spec, Icons.Rounded.PlayArrow, stringResource(R.string.continue_anyway), { viewModel.overrideDynamicPartitionCheck() })
                }
                item {
                    WearActionButton(
                        spec,
                        Icons.Rounded.Delete,
                        stringResource(R.string.close_app),
                        onExit,
                        colors = ButtonDefaults.filledTonalButtonColors(),
                    )
                }
            }

            AdditionalCardState.UNAVAIABLE_STORAGE -> item {
                WearActionButton(spec, Icons.Rounded.PlayArrow, stringResource(R.string.continue_anyway), { viewModel.overrideUnavaiableStorage() })
            }

            AdditionalCardState.MISSING_READ_LOGS_PERMISSION -> {
                item {
                    WearActionButton(
                        spec,
                        Icons.Rounded.Check,
                        stringResource(R.string.grant),
                        { viewModel.grantReadLogs() },
                        colors = ButtonDefaults.buttonColors(),
                    )
                }
                item {
                    WearActionButton(
                        spec,
                        Icons.Rounded.Delete,
                        stringResource(R.string.refuse),
                        { viewModel.refuseReadLogs() },
                        colors = ButtonDefaults.filledTonalButtonColors(),
                    )
                }
            }

            else -> Unit
        }

        if (uiState.passedInitialChecks && uiState.additionalCard == AdditionalCardState.NONE) {
            installationSection(
                spec = spec,
                uiState = uiState,
                onPickFile = onPickFile,
                onNavigate = onNavigate,
                onAskDiscard = { askDiscard = true },
                onOpenImages = onOpenImages,
                viewModel = viewModel,
            )
        } else if (uiState.additionalCard == AdditionalCardState.NONE) {
            item { WearInfoCard(spec) { WearLoadingIndicator(Modifier.align(Alignment.CenterHorizontally)) } }
        }

        item { WearSectionHeader(spec, stringResource(R.string.other)) }
        item {
            WearChip(
                spec,
                whatIsDsu,
                secondaryLabel = whatIsDsuDescription,
                icon = Icons.Rounded.Info,
                onClick = { notice = InstallNotice(whatIsDsu, whatIsDsuDescription) },
            )
        }
    }

    notice?.let { current ->
        AlertDialog(
            visible = true,
            onDismissRequest = { notice = null },
            icon = { Icon(Icons.Rounded.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
            title = { Text(current.title, textAlign = TextAlign.Center) },
            text = { Text(current.message) },
            confirmButton = { AlertDialogDefaults.ConfirmButton(onClick = { notice = null }) },
        )
    }

    if (askDiscard) {
        AlertDialog(
            visible = true,
            onDismissRequest = { askDiscard = false },
            icon = { Icon(Icons.Rounded.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
            title = { Text(stringResource(R.string.discard_dsu_question), textAlign = TextAlign.Center) },
            text = { Text(stringResource(R.string.dsu_already_installed_warning)) },
            confirmButton = {
                AlertDialogDefaults.ConfirmButton(
                    onClick = {
                        askDiscard = false
                        viewModel.onClickDiscardGsi()
                    },
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    ),
                )
            },
            dismissButton = { AlertDialogDefaults.DismissButton(onClick = { askDiscard = false }) },
        )
    }
}

/** A notice that only needs an acknowledgement. */
private data class InstallNotice(val title: String, val message: String)

private fun TransformingLazyColumnScope.installationSection(
    spec: TransformationSpec,
    uiState: HomeUiState,
    onPickFile: () -> Unit,
    onNavigate: (WearRoute) -> Unit,
    onAskDiscard: () -> Unit,
    onOpenImages: () -> Unit,
    viewModel: HomeViewModel,
) {
    val step = uiState.installationCard.installationStep
    item { WearSectionHeader(spec, stringResource(R.string.installation)) }

    when (step) {
        InstallationStep.NOT_INSTALLING -> item {
            WearChip(
                spec,
                stringResource(R.string.install),
                secondaryLabel = stringResource(R.string.select_gsi_info),
                icon = Icons.Rounded.Add,
                emphasis = WearChipEmphasis.HIGH,
                onClick = onPickFile,
            )
        }

        InstallationStep.DSU_ALREADY_INSTALLED -> {
            item { WearStatusItem(spec, Icons.Rounded.Check, stringResource(R.string.dsu_already_installed), tone = WearStatusTone.NEUTRAL) }
            item {
                WearChip(
                    spec,
                    stringResource(R.string.update),
                    secondaryLabel = stringResource(R.string.select_gsi_info),
                    icon = Icons.Rounded.Add,
                    emphasis = WearChipEmphasis.HIGH,
                    onClick = onPickFile,
                )
            }
            item {
                WearChip(
                    spec,
                    stringResource(R.string.manage_dsu_images),
                    icon = Icons.Rounded.Settings,
                    onClick = onOpenImages,
                )
            }
            item {
                WearChip(spec, stringResource(R.string.reboot_into_dsu), icon = Icons.Rounded.PlayArrow, onClick = { viewModel.onClickRebootToDynOS() })
            }
            item {
                WearChip(spec, stringResource(R.string.discard), icon = Icons.Rounded.Delete, emphasis = WearChipEmphasis.ERROR, onClick = onAskDiscard)
            }
        }

        InstallationStep.DSU_ALREADY_RUNNING_DYN_OS -> item {
            WearStatusItem(spec, Icons.Rounded.Warning, stringResource(R.string.already_running_dsu), tone = WearStatusTone.WARNING)
        }

        InstallationStep.PROCESSING, InstallationStep.COPYING_FILE, InstallationStep.DECOMPRESSING_XZ,
        InstallationStep.COMPRESSING_TO_GZ, InstallationStep.DECOMPRESSING_GZIP, InstallationStep.EXTRACTING_FILE,
        InstallationStep.CREATING_PARTITION, InstallationStep.INSTALLING, InstallationStep.INSTALLING_ROOTED,
        -> {
            val progress = uiState.installationCard.installationProgress
            item {
                val text = when (step) {
                    InstallationStep.PROCESSING -> stringResource(R.string.processing)
                    InstallationStep.COPYING_FILE -> stringResource(R.string.copying_file)
                    InstallationStep.DECOMPRESSING_XZ -> stringResource(R.string.decompressing_xz)
                    InstallationStep.COMPRESSING_TO_GZ -> stringResource(R.string.compressing_to_gz)
                    InstallationStep.DECOMPRESSING_GZIP, InstallationStep.EXTRACTING_FILE -> stringResource(R.string.extracting_file)
                    InstallationStep.CREATING_PARTITION ->
                        stringResource(R.string.creating_partition, uiState.installationCard.currentPartitionText)
                    else -> stringResource(R.string.installing_partition, uiState.installationCard.currentPartitionText)
                }
                WearProgressCard(spec, text, progress)
            }
            item { WearChip(spec, stringResource(R.string.view_logs), icon = Icons.Rounded.Info, onClick = { onNavigate(WearRoute.Logs) }) }
            item { WearChip(spec, stringResource(R.string.cancel), icon = Icons.Rounded.Delete, emphasis = WearChipEmphasis.ERROR, onClick = { viewModel.onClickCancel() }) }
        }

        InstallationStep.PROCESSING_LOG_READABLE -> {
            item { WearProgressCard(spec, stringResource(R.string.installing), null) }
            item { WearChip(spec, stringResource(R.string.view_logs), icon = Icons.Rounded.Info, onClick = { onNavigate(WearRoute.Logs) }) }
            item { WearChip(spec, stringResource(R.string.cancel), icon = Icons.Rounded.Delete, emphasis = WearChipEmphasis.ERROR, onClick = { viewModel.onClickCancel() }) }
        }

        InstallationStep.WAITING_USER_CONFIRMATION -> {
            item { WearStatusItem(spec, Icons.Rounded.Info, stringResource(R.string.installation_prompt), tone = WearStatusTone.NEUTRAL) }
            item { WearChip(spec, stringResource(R.string.try_again), icon = Icons.Rounded.Refresh, onClick = { viewModel.onClickRetryInstallation() }) }
            item { WearChip(spec, stringResource(R.string.cancel), icon = Icons.Rounded.Delete, emphasis = WearChipEmphasis.ERROR, onClick = { viewModel.onClickCancel() }) }
        }

        InstallationStep.DISCARD_CURRENT_GSI -> {
            item { WearStatusItem(spec, Icons.Rounded.Warning, stringResource(R.string.discard_dsu_otg), tone = WearStatusTone.WARNING) }
            item {
                WearChip(
                    spec,
                    stringResource(R.string.discard_dsu),
                    icon = Icons.Rounded.Delete,
                    emphasis = WearChipEmphasis.ERROR,
                    onClick = { viewModel.onClickDiscardGsiAndStartInstallation() },
                )
            }
            item { WearChip(spec, stringResource(R.string.cancel), onClick = { viewModel.onClickCancel() }) }
        }

        InstallationStep.INSTALL_SUCCESS -> {
            item { WearStatusItem(spec, Icons.Rounded.Check, stringResource(R.string.installation_finished_rootless), tone = WearStatusTone.NEUTRAL) }
            item { WearChip(spec, stringResource(R.string.mreturn), icon = Icons.Rounded.Check, onClick = { viewModel.resetInstallationCard() }) }
        }

        InstallationStep.INSTALL_SUCCESS_REBOOT_DYN_OS -> {
            item { WearStatusItem(spec, Icons.Rounded.Check, stringResource(R.string.installation_finished), tone = WearStatusTone.NEUTRAL) }
            item {
                WearChip(
                    spec,
                    stringResource(R.string.reboot_into_dsu),
                    icon = Icons.Rounded.PlayArrow,
                    emphasis = WearChipEmphasis.HIGH,
                    onClick = { viewModel.onClickRebootToDynOS() },
                )
            }
            item { WearChip(spec, stringResource(R.string.discard), icon = Icons.Rounded.Delete, emphasis = WearChipEmphasis.ERROR, onClick = onAskDiscard) }
        }

        InstallationStep.REQUIRES_ADB_CMD_TO_CONTINUE -> {
            item { WearStatusItem(spec, Icons.Rounded.Info, stringResource(R.string.require_adb_cmd_to_continue), tone = WearStatusTone.NEUTRAL) }
            item { WearChip(spec, stringResource(R.string.see_commands), icon = Icons.Rounded.Info, onClick = { onNavigate(WearRoute.Adb) }) }
            item { WearChip(spec, stringResource(R.string.mreturn), onClick = { viewModel.resetInstallationCard() }) }
        }

        else -> item {
            WearInstallError(
                spec = spec,
                step = step,
                uiState = uiState,
                viewModel = viewModel,
                onViewLogs = { onNavigate(WearRoute.Logs) },
                onReturn = { viewModel.resetInstallationCard() },
            )
        }
    }
}

/** Renders the error card and its recovery actions inside one Wear list item. */
@Composable
private fun TransformingLazyColumnItemScope.WearInstallError(
    spec: TransformationSpec,
    step: InstallationStep,
    uiState: HomeUiState,
    viewModel: HomeViewModel,
    onViewLogs: () -> Unit,
    onReturn: () -> Unit,
) {
    val message = when (step) {
        InstallationStep.ERROR -> stringResource(R.string.unknown_error) + "\n" + uiState.installationCard.errorText
        InstallationStep.ERROR_CANCELED -> stringResource(R.string.installation_canceled)
        InstallationStep.ERROR_REQUIRES_DISCARD_DSU -> stringResource(R.string.discard_dsu_otg)
        InstallationStep.ERROR_ALREADY_RUNNING_DYN_OS -> stringResource(R.string.already_running_dsu)
        InstallationStep.ERROR_CREATE_PARTITION -> stringResource(R.string.failed_create_partition, uiState.installationCard.errorText)
        InstallationStep.ERROR_EXTERNAL_SDCARD_ALLOC -> stringResource(R.string.allocation_error_description, uiState.installationCard.errorText)
        InstallationStep.ERROR_NO_AVAIL_STORAGE -> stringResource(R.string.storage_error_description, viewModel.allocPercentageInt.toString())
        InstallationStep.ERROR_F2FS_WRONG_PATH -> stringResource(R.string.fs_features_error_description, uiState.installationCard.errorText)
        InstallationStep.ERROR_EXTENTS -> stringResource(R.string.extents_error_description)
        else -> stringResource(R.string.selinux_error_description)
    }
    WearStatusItem(spec, Icons.Rounded.Warning, message, tone = WearStatusTone.ERROR)
    val retry: Pair<String, () -> Unit>? = when (step) {
        InstallationStep.ERROR_REQUIRES_DISCARD_DSU -> stringResource(R.string.discard) to { viewModel.onClickDiscardGsiAndStartInstallation() }
        InstallationStep.ERROR_EXTERNAL_SDCARD_ALLOC -> stringResource(R.string.allocation_error_action) to { viewModel.onClickUnmountSdCardAndRetry() }
        InstallationStep.ERROR_NO_AVAIL_STORAGE -> stringResource(R.string.try_again) to { viewModel.onClickRetryInstallation() }
        InstallationStep.ERROR_SELINUX -> stringResource(R.string.selinux_error_action) to { viewModel.onClickSetSeLinuxPermissive() }
        else -> null
    }
    WearChip(spec, stringResource(R.string.view_logs), icon = Icons.Rounded.Info, onClick = onViewLogs)
    retry?.let { (label, action) ->
        WearChip(spec, label, icon = Icons.Rounded.Refresh, emphasis = WearChipEmphasis.MEDIUM, onClick = action)
    }
    WearChip(spec, stringResource(R.string.mreturn), icon = Icons.Rounded.Check, onClick = onReturn)
}

/** A progress card: a ring plus the current step text. */
@Composable
fun TransformingLazyColumnItemScope.WearProgressCard(
    spec: TransformationSpec,
    text: String,
    progress: Float?,
    indeterminate: Boolean = progress == null,
) {
    WearInfoCard(spec) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            if (indeterminate || progress == null) {
                WearLoadingIndicator(Modifier.size(36.dp))
            } else {
                WearProgressRing(progress = progress, modifier = Modifier.size(36.dp))
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(text, style = MaterialTheme.typography.bodySmall)
                if (progress != null) {
                    Text(
                        "${(progress * 100).toInt()}%",
                        style = MaterialTheme.typography.bodyExtraSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
