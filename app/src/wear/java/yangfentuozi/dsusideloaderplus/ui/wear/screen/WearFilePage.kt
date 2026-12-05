/*
 * Derived from BakaSU (wear_manager branch) `ui/wear/screen/file/WearFilePage.kt`,
 * Copyright (C) 2026 Hanhan_awa, GPL-3.0. Adapted to this app's theme, strings and
 * FileProvider. See THIRD_PARTY_NOTICES.md.
 */

package yangfentuozi.dsusideloaderplus.ui.wear.screen

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.text.format.Formatter
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.AlertDialog
import androidx.wear.compose.material3.AlertDialogDefaults
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.IconButtonDefaults
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import java.io.File
import yangfentuozi.dsusideloaderplus.R
import yangfentuozi.dsusideloaderplus.ui.wear.file.WearPickedFiles
import yangfentuozi.dsusideloaderplus.util.collectAsStateWithLifecycle
import yangfentuozi.dsusideloaderplus.ui.wear.component.LocalWearToast
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearActionButton
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearChip
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearChipEmphasis
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearEmptyState
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearList
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearPageHeader
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearScaledItem
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearStatusItem
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearStatusTone
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearTextInputPage
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearTimeText
import yangfentuozi.dsusideloaderplus.ui.wear.file.WearFileEvent
import yangfentuozi.dsusideloaderplus.ui.wear.file.WearFileViewModel
import yangfentuozi.dsusideloaderplus.ui.wear.file.matchesMimeType
import yangfentuozi.dsusideloaderplus.ui.wear.file.wearFileMimeType

/**
 * The built-in file picker: browses storage with crown scrolling, asks for the all-files
 * permission when needed and can create a new file for export/save requests.
 */
@Composable
fun WearFilePage(
    mimeTypes: List<String>,
    saving: Boolean,
    initialName: String,
    onBack: () -> Unit,
    onPicked: (Uri) -> Unit,
) {
    val viewModel: WearFileViewModel = viewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val toast = LocalWearToast.current
    val permissionToast = stringResource(R.string.wear_storage_permission)

    var editingName by remember { mutableStateOf(false) }
    var lastOperation by remember { mutableStateOf<(() -> Unit)?>(null) }
    fun perform(operation: () -> Unit) {
        lastOperation = operation
        operation()
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            if (event is WearFileEvent.Picked) {
                onPicked(WearPickedFiles.uriFor(context, File(event.path)))
            }
        }
    }

    LaunchedEffect(viewModel) {
        if (viewModel.state.value.directory == null) {
            viewModel.setName(initialName)
            perform { viewModel.load(null, mimeTypes, saving) }
        }
    }

    // Storage permission is asked once per visit; returning from settings reloads the listing.
    var permissionAsked by rememberSaveable { mutableStateOf(false) }
    var awaitingPermission by rememberSaveable { mutableStateOf(false) }
    var permissionFailed by remember { mutableStateOf(false) }
    fun reload() = perform { viewModel.load(state.directory?.path, mimeTypes, saving) }
    val readPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { reload() }
    fun requestStoragePermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val app = Uri.parse("package:${context.packageName}")
            val opened = listOf(
                Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION, app),
                Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION),
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, app),
            ).any { runCatching { context.startActivity(it) }.isSuccess }
            if (opened) awaitingPermission = true else permissionFailed = true
        } else {
            readPermissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
    }
    OnResumeEffect {
        if (awaitingPermission) {
            awaitingPermission = false
            reload()
        }
    }
    LaunchedEffect(permissionFailed) {
        if (permissionFailed) {
            toast.show(permissionToast)
            permissionFailed = false
        }
    }

    var showPermissionDialog by remember { mutableStateOf(false) }
    LaunchedEffect(state.storagePermissionRequired) {
        if (state.storagePermissionRequired && !permissionAsked) {
            permissionAsked = true
            showPermissionDialog = true
        }
    }

    if (editingName) {
        WearTextInputPage(
            title = stringResource(R.string.wear_file_name),
            initialValue = state.name,
            onBack = { editingName = false },
        ) {
            viewModel.setName(it)
            editingName = false
        }
        return
    }

    val directory = state.directory
    WearList(
        isLoading = state.loading || directory == null && !state.failed,
        listState = rememberTransformingLazyColumnState(),
        onBack = onBack,
        onConfirm = if (saving && directory?.writable == true) ({ perform { viewModel.create() } }) else null,
        timeText = { WearTimeText(stringResource(R.string.wear_file_picker)) },
    ) { spec ->
        item { WearPageHeader(spec, stringResource(R.string.wear_file_picker)) }
        directory?.let {
            item {
                WearScaledItem(spec) {
                    Text(
                        it.path,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                        style = MaterialTheme.typography.bodyExtraSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.StartEllipsis,
                    )
                }
            }
        }
        directory?.parent?.let { parent ->
            item {
                WearChip(
                    spec,
                    stringResource(R.string.wear_parent_directory),
                    icon = Icons.Rounded.KeyboardArrowRight,
                    emphasis = WearChipEmphasis.HIGH,
                    onClick = { perform { viewModel.load(parent, mimeTypes, saving) } },
                )
            }
        }
        if (directory != null && directory.entries.isEmpty()) {
            item { WearEmptyState(spec, Icons.Rounded.Info, stringResource(R.string.wear_directory_empty)) }
        }
        items(directory?.entries.orEmpty(), key = { it.path }) { entry ->
            val mimeType = wearFileMimeType(entry.name)
            WearActionButton(
                spec,
                icon = when {
                    entry.directory -> Icons.Rounded.KeyboardArrowRight
                    matchesMimeType(mimeType, listOf("application/zip")) -> Icons.Rounded.Info
                    else -> Icons.Rounded.Info
                },
                label = entry.name,
                onClick = {
                    perform {
                        if (entry.directory) {
                            viewModel.load(entry.path, mimeTypes, saving)
                        } else {
                            viewModel.select(entry.path)
                        }
                    }
                },
                secondaryText = if (entry.directory) null else Formatter.formatShortFileSize(context, entry.size),
                colors = ButtonDefaults.filledTonalButtonColors(),
            )
        }
        if (saving) {
            item { WearStatusItem(spec, Icons.Rounded.Info, stringResource(R.string.wear_save_here), tone = WearStatusTone.NEUTRAL) }
            if (directory?.writable == false) {
                item { WearStatusItem(spec, Icons.Rounded.Warning, stringResource(R.string.wear_directory_unavailable), tone = WearStatusTone.ERROR) }
            }
            item {
                WearActionButton(
                    spec,
                    Icons.Rounded.Edit,
                    state.name,
                    { editingName = true },
                    secondaryText = stringResource(R.string.wear_file_name),
                    colors = ButtonDefaults.filledTonalButtonColors(),
                )
            }
        }
    }

    if (showPermissionDialog) {
        AlertDialog(
            visible = true,
            onDismissRequest = {
                showPermissionDialog = false
                if (state.failed) lastOperation?.invoke()
            },
            icon = { Icon(Icons.Rounded.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
            title = { Text(stringResource(R.string.wear_storage_permission_title), textAlign = TextAlign.Center) },
            text = { Text(stringResource(R.string.wear_storage_permission_message)) },
            confirmButton = {
                AlertDialogDefaults.ConfirmButton(
                    onClick = {
                        showPermissionDialog = false
                        requestStoragePermission()
                    },
                )
            },
            dismissButton = {
                AlertDialogDefaults.DismissButton(
                    onClick = {
                        showPermissionDialog = false
                        if (state.failed) lastOperation?.invoke()
                    },
                )
            },
        )
    }

    if (state.failed && !showPermissionDialog) {
        AlertDialog(
            visible = true,
            onDismissRequest = {
                viewModel.clearError()
                if (state.directory == null) onBack()
            },
            icon = { Icon(Icons.Rounded.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
            title = { Text(stringResource(R.string.wear_file_access_failed), textAlign = TextAlign.Center) },
            text = { Text(state.error ?: stringResource(R.string.error)) },
            confirmButton = {
                AlertDialogDefaults.ConfirmButton(
                    onClick = {
                        viewModel.clearError()
                        lastOperation?.invoke()
                    },
                    colors = IconButtonDefaults.filledIconButtonColors(),
                )
            },
            dismissButton = {
                AlertDialogDefaults.DismissButton(
                    onClick = {
                        viewModel.clearError()
                        if (state.directory == null) onBack()
                    },
                )
            },
        )
    }
}

/** Runs [block] every time the owner resumes (used to reload after the settings screen). */
@Composable
private fun OnResumeEffect(block: () -> Unit) {
    val owner = LocalLifecycleOwner.current
    val current by rememberUpdatedState(block)
    DisposableEffect(owner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) current()
        }
        owner.lifecycle.addObserver(observer)
        onDispose { owner.lifecycle.removeObserver(observer) }
    }
}
