package yangfentuozi.dsusideloaderplus.ui.wear.screen

import android.content.ClipData
import android.content.ClipboardManager
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Info
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import yangfentuozi.dsusideloaderplus.R
import yangfentuozi.dsusideloaderplus.ui.screen.adb.AdbViewModel
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearChip
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearList
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearPageHeader
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearStatusItem
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearStatusTone
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearTimeText
import yangfentuozi.dsusideloaderplus.ui.wear.component.LocalWearToast

/** The two shell commands needed to continue an ADB-mode installation. */
@Composable
fun WearAdbPage(
    viewModel: AdbViewModel,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val toast = LocalWearToast.current
    val scriptPath = viewModel.obtainScriptPath()
    val command = "sh \"$scriptPath\""
    val adbCommand = "adb shell $command"
    val copiedText = stringResource(R.string.copied)
    val listState = rememberTransformingLazyColumnState()

    WearList(listState = listState, onBack = onBack, timeText = { WearTimeText(stringResource(R.string.installation)) }) { spec ->
        item { WearPageHeader(spec, stringResource(R.string.installation)) }
        item { WearStatusItem(spec, Icons.Rounded.Info, stringResource(R.string.adb_how_to_adb_shell), tone = WearStatusTone.NEUTRAL) }
        item {
            WearChip(
                spec,
                adbCommand,
                secondaryLabel = stringResource(R.string.copy_text),
                icon = Icons.Rounded.Info,
                onClick = {
                    val clipboard = context.getSystemService(ClipboardManager::class.java)
                    clipboard?.setPrimaryClip(ClipData.newPlainText("DSU", adbCommand))
                    toast.show(copiedText)
                },
            )
        }
        item { WearStatusItem(spec, Icons.Rounded.Info, stringResource(R.string.adb_how_to_shell), tone = WearStatusTone.NEUTRAL) }
        item {
            WearChip(
                spec,
                command,
                secondaryLabel = stringResource(R.string.copy_text),
                icon = Icons.Rounded.Info,
                onClick = {
                    val clipboard = context.getSystemService(ClipboardManager::class.java)
                    clipboard?.setPrimaryClip(ClipData.newPlainText("DSU", command))
                    toast.show(copiedText)
                },
            )
        }
        item { WearStatusItem(spec, Icons.Rounded.Info, stringResource(R.string.adb_how_to_done), tone = WearStatusTone.NEUTRAL) }
    }
}
