package yangfentuozi.dsusideloaderplus.ui.wear.screen

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import yangfentuozi.dsusideloaderplus.util.collectAsStateWithLifecycle
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.AlertDialog
import androidx.wear.compose.material3.AlertDialogDefaults
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.IconButtonDefaults
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import yangfentuozi.dsusideloaderplus.R
import yangfentuozi.dsusideloaderplus.ui.screen.images.DsuImageState
import yangfentuozi.dsusideloaderplus.ui.screen.images.ImagesOperationState
import yangfentuozi.dsusideloaderplus.ui.screen.images.ImagesSheetDisplayState
import yangfentuozi.dsusideloaderplus.ui.screen.images.ImagesViewModel
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearChip
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearChipEmphasis
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearEmptyState
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearList
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearPageHeader
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearStatusItem
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearStatusTone
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearTimeText

/** Lists every DSU backing image; each row opens the replace/export/delete page. */
@Composable
fun WearImagesPage(
    viewModel: ImagesViewModel,
    onOpenActions: (DsuImageState) -> Unit,
    onPickAdd: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val listState = rememberTransformingLazyColumnState()
    val busy = uiState.operationState != ImagesOperationState.IDLE && uiState.operationState != ImagesOperationState.ERROR

    WearList(listState = listState, timeText = { WearTimeText() }) { spec ->
        item { WearPageHeader(spec, stringResource(R.string.dsu_images)) }

        if (busy) {
            item {
                WearStatusItem(
                    spec,
                    Icons.Rounded.Refresh,
                    when (uiState.operationState) {
                        ImagesOperationState.ADDING -> stringResource(R.string.adding_dsu_image, uiState.currentImageName)
                        ImagesOperationState.EXPORTING -> stringResource(R.string.exporting_dsu_image, uiState.currentImageName)
                        ImagesOperationState.REPLACING -> stringResource(R.string.replacing_dsu_image, uiState.currentImageName)
                        ImagesOperationState.DELETING -> stringResource(R.string.deleting_dsu_image, uiState.currentImageName)
                        else -> stringResource(R.string.loading_dsu_images)
                    },
                    tone = WearStatusTone.NEUTRAL,
                )
            }
        }
        if (uiState.operationState == ImagesOperationState.ERROR) {
            item { WearStatusItem(spec, Icons.Rounded.Warning, uiState.errorText, tone = WearStatusTone.ERROR) }
            item { WearChip(spec, stringResource(R.string.try_again), icon = Icons.Rounded.Refresh, onClick = { viewModel.refreshImages() }) }
        }

        item {
            WearChip(
                spec,
                stringResource(R.string.add_dsu_image),
                secondaryLabel = stringResource(R.string.add_dsu_image_description),
                icon = Icons.Rounded.Add,
                emphasis = WearChipEmphasis.HIGH,
                onClick = {
                    if (viewModel.onClickAddImage()) onPickAdd()
                },
            )
        }
        item { WearChip(spec, stringResource(R.string.wear_refresh), icon = Icons.Rounded.Refresh, onClick = { viewModel.refreshImages() }) }

        if (uiState.images.isEmpty()) {
            item { WearEmptyState(spec, Icons.Rounded.Info, stringResource(R.string.no_installed_dsu_images)) }
        } else {
            uiState.images.forEach { image ->
                item(key = "${image.prefix}/${image.name}") {
                    WearChip(
                        spec,
                        image.name,
                        secondaryLabel = image.prefix,
                        icon = Icons.Rounded.Settings,
                        onClick = { onOpenActions(image) },
                    )
                }
            }
        }
    }

    when (uiState.sheetDisplay) {
        ImagesSheetDisplayState.CONFIRM_ADD_DSU_IMAGE -> AlertDialog(
            visible = true,
            onDismissRequest = { viewModel.dismissSheet() },
            icon = { Icon(Icons.Rounded.Add, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
            title = { Text(stringResource(R.string.add_dsu_image_question), textAlign = TextAlign.Center) },
            text = {
                Text(
                    stringResource(R.string.add_dsu_image_warning) + "\n\n" +
                        stringResource(R.string.dsu_image_name) + ": " + uiState.newImageName +
                        if (uiState.newImageNameError) "\n" + stringResource(R.string.dsu_image_name_error) else "",
                )
            },
            confirmButton = {
                AlertDialogDefaults.ConfirmButton(
                    onClick = { viewModel.confirmAddImage() },
                )
            },
            dismissButton = { AlertDialogDefaults.DismissButton(onClick = { viewModel.dismissSheet() }) },
        )

        ImagesSheetDisplayState.CONFIRM_REPLACE_DSU_IMAGE -> AlertDialog(
            visible = true,
            onDismissRequest = { viewModel.dismissSheet() },
            icon = { Icon(Icons.Rounded.Settings, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
            title = { Text(stringResource(R.string.replace_dsu_image_question), textAlign = TextAlign.Center) },
            text = { Text(stringResource(R.string.replace_dsu_image_warning) + "\n\n" + uiState.replacementFileName) },
            confirmButton = { AlertDialogDefaults.ConfirmButton(onClick = { viewModel.confirmReplaceImage() }) },
            dismissButton = { AlertDialogDefaults.DismissButton(onClick = { viewModel.dismissSheet() }) },
        )

        ImagesSheetDisplayState.DELETE_DSU_IMAGE -> AlertDialog(
            visible = true,
            onDismissRequest = { viewModel.dismissSheet() },
            icon = { Icon(Icons.Rounded.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
            title = { Text(stringResource(R.string.delete_dsu_image_question), textAlign = TextAlign.Center) },
            text = { Text(stringResource(R.string.delete_dsu_image_warning, uiState.pendingImage?.name.orEmpty())) },
            confirmButton = {
                AlertDialogDefaults.ConfirmButton(
                    onClick = { viewModel.confirmDeleteImage() },
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    ),
                )
            },
            dismissButton = { AlertDialogDefaults.DismissButton(onClick = { viewModel.dismissSheet() }) },
        )

        ImagesSheetDisplayState.NONE -> Unit
    }
}

/** Replace / export / delete for one image. */
@Composable
fun WearImageActionsPage(
    image: DsuImageState,
    onBack: () -> Unit,
    onReplace: () -> Unit,
    onExport: () -> Unit,
    onDelete: () -> Unit,
) {
    val listState = rememberTransformingLazyColumnState()
    var askDelete by remember { mutableStateOf(false) }
    WearList(listState = listState, onBack = onBack, timeText = { WearTimeText(stringResource(R.string.dsu_images)) }) { spec ->
        item { WearPageHeader(spec, image.name) }
        item { WearChip(spec, stringResource(R.string.dsu_image_prefix), secondaryLabel = image.prefix, icon = Icons.Rounded.Info) }
        item {
            WearChip(
                spec,
                stringResource(R.string.replace_dsu_image),
                secondaryLabel = stringResource(R.string.replace_dsu_image_warning),
                icon = Icons.Rounded.Settings,
                onClick = onReplace,
            )
        }
        item {
            WearChip(
                spec,
                stringResource(R.string.export_dsu_image),
                icon = Icons.Rounded.Refresh,
                onClick = onExport,
            )
        }
        item {
            WearChip(
                spec,
                stringResource(R.string.delete_dsu_image),
                icon = Icons.Rounded.Delete,
                emphasis = WearChipEmphasis.ERROR,
                onClick = { askDelete = true },
            )
        }
    }
    if (askDelete) {
        AlertDialog(
            visible = true,
            onDismissRequest = { askDelete = false },
            icon = { Icon(Icons.Rounded.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
            title = { Text(stringResource(R.string.delete_dsu_image_question), textAlign = TextAlign.Center) },
            text = { Text(stringResource(R.string.delete_dsu_image_warning, image.name)) },
            confirmButton = {
                AlertDialogDefaults.ConfirmButton(
                    onClick = {
                        askDelete = false
                        onDelete()
                    },
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    ),
                )
            },
            dismissButton = { AlertDialogDefaults.DismissButton(onClick = { askDelete = false }) },
        )
    }
}
