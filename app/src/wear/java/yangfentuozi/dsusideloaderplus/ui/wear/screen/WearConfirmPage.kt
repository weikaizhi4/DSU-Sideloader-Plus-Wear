package yangfentuozi.dsusideloaderplus.ui.wear.screen

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import yangfentuozi.dsusideloaderplus.util.collectAsStateWithLifecycle
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.AlertDialog
import androidx.wear.compose.material3.AlertDialogDefaults
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import yangfentuozi.dsusideloaderplus.R
import yangfentuozi.dsusideloaderplus.model.DSUConstants
import yangfentuozi.dsusideloaderplus.ui.screen.home.HomeViewModel
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearActionButton
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearChip
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearCrownStepper
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearList
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearPageHeader
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearSectionHeader
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearSettingsSwitchWidget
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearTimeText

private const val BYTES_PER_GB = 1024L * 1024L * 1024L

/**
 * Installation parameters. The crown edits whichever value row is selected (tap a row to select),
 * replacing the phone's numeric text fields.
 */
@Composable
fun WearConfirmPage(
    viewModel: HomeViewModel,
    onBack: () -> Unit,
    onConfirmed: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val listState = rememberTransformingLazyColumnState()
    val maxGb = viewModel.maximumAllowedForAllocationGb.coerceAtLeast(1)

    var userdataGb by remember {
        mutableFloatStateOf(
            viewModel.uiState.value.userDataCard.text.filter { it.isDigit() }.toFloatOrNull()
                ?: (DSUConstants.DEFAULT_USERDATA / BYTES_PER_GB).toFloat(),
        )
    }
    var imageSizeEnabled by remember { mutableStateOf(uiState.imageSizeCard.isSelected) }
    var imageGb by remember {
        mutableFloatStateOf(
            (uiState.imageSizeCard.text.filter { it.isDigit() }.toLongOrNull()?.div(BYTES_PER_GB) ?: 8L).toFloat(),
        )
    }
    var selected by remember { mutableStateOf("userdata") }
    var showImageWarning by remember { mutableStateOf(false) }

    fun setUserdata(value: Float) {
        userdataGb = value
        viewModel.updateUserdataSize("${value.toInt()} GB")
    }

    fun setImageSize(value: Float) {
        imageGb = value
        viewModel.updateImageSize((value.toLong() * BYTES_PER_GB).toString())
    }

    WearList(listState = listState, onBack = onBack, timeText = { WearTimeText(stringResource(R.string.proceed_installation)) }) { spec ->
        item { WearPageHeader(spec, stringResource(R.string.proceed_installation)) }
        item {
            WearChip(
                spec,
                stringResource(R.string.selected_file),
                secondaryLabel = viewModel.obtainSelectedFilename(),
                icon = Icons.Rounded.Info,
            )
        }
        item { WearSectionHeader(spec, stringResource(R.string.installation)) }
        item {
            WearCrownStepper(
                transformationSpec = spec,
                id = "userdata",
                selectedStepper = selected,
                onSelect = { selected = it },
                label = stringResource(R.string.userdata_size),
                valueText = "${userdataGb.toInt()} GB",
                value = userdataGb,
                valueRange = 1f..maxGb.toFloat(),
                step = 1f,
                onValueChange = ::setUserdata,
                icon = Icons.Rounded.Settings,
                supportingText = stringResource(R.string.wear_crown_hint),
            )
        }
        if (uiState.isDsuInstalled) {
            item {
                WearSettingsSwitchWidget(
                    spec,
                    stringResource(R.string.preserve_userdata),
                    uiState.userDataCard.preserveSelected,
                    { viewModel.onCheckPreserveUserdata(it) },
                    icon = Icons.Rounded.Check,
                    secondaryLabel = stringResource(R.string.preserve_userdata_desc),
                )
            }
        }
        item { WearSectionHeader(spec, stringResource(R.string.image_size)) }
        item {
            WearSettingsSwitchWidget(
                spec,
                stringResource(R.string.image_size),
                imageSizeEnabled,
                { enabled ->
                    imageSizeEnabled = enabled
                    if (enabled) {
                        showImageWarning = true
                    } else {
                        viewModel.onCheckImageSizeCard()
                    }
                },
                icon = Icons.Rounded.Warning,
                secondaryLabel = stringResource(R.string.not_recommended_option),
            )
        }
        if (imageSizeEnabled) {
            item {
                WearCrownStepper(
                    transformationSpec = spec,
                    id = "imageSize",
                    selectedStepper = selected,
                    onSelect = { selected = it },
                    label = stringResource(R.string.image_size_info),
                    valueText = "${imageGb.toInt()} GB",
                    value = imageGb,
                    valueRange = 1f..32f,
                    step = 1f,
                    onValueChange = ::setImageSize,
                    icon = Icons.Rounded.Settings,
                    supportingText = stringResource(R.string.wear_crown_hint),
                )
            }
        }
        item {
            WearActionButton(
                spec,
                Icons.Rounded.Check,
                stringResource(R.string.proceed),
                onClick = {
                    // Copies the edited values into the session, then starts like the phone sheet.
                    viewModel.onClickInstall()
                    viewModel.onConfirmInstallationSheet()
                    onConfirmed()
                },
                colors = ButtonDefaults.buttonColors(),
                largeIcon = true,
            )
        }
    }

    if (showImageWarning) {
        AlertDialog(
            visible = true,
            onDismissRequest = {
                showImageWarning = false
                imageSizeEnabled = false
            },
            icon = { Icon(Icons.Rounded.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
            title = { Text(stringResource(R.string.dialog_image_size), textAlign = TextAlign.Center) },
            text = { Text(stringResource(R.string.dialog_image_size_description)) },
            confirmButton = {
                AlertDialogDefaults.ConfirmButton(
                    onClick = {
                        showImageWarning = false
                        viewModel.onCheckImageSizeCard()
                        setImageSize(imageGb)
                        viewModel.dismissSheet()
                    },
                )
            },
            dismissButton = {
                AlertDialogDefaults.DismissButton(
                    onClick = {
                        showImageWarning = false
                        imageSizeEnabled = false
                    },
                )
            },
        )
    }
}
