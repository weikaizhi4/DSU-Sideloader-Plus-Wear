package yangfentuozi.dsusideloaderplus.ui.wear.screen

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import yangfentuozi.dsusideloaderplus.R
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearChip
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearList
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearPageHeader
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearStatusItem
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearStatusTone
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearTimeText
import java.io.File
import java.util.Locale

/** Extensions accepted by the DSU installer. */
private val ACCEPTED_EXTENSIONS = setOf("img", "gz", "gzip", "xz", "zip")

/**
 * A small built-in file browser for watches without DocumentsUI. Crown scrolling, parent
 * navigation and large file entries make it usable on a 1.4" round display.
 */
@Composable
fun WearFilePickerPage(
    onBack: () -> Unit,
    onPicked: (File) -> Unit,
) {
    val context = LocalContext.current
    val listState = rememberTransformingLazyColumnState()
    val startDir = remember {
        listOf(
            File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).path),
            Environment.getExternalStorageDirectory(),
            context.getExternalFilesDir(null),
            context.filesDir,
        ).filterNotNull().firstOrNull { it.isDirectory && it.canRead() } ?: context.filesDir
    }
    var current by remember { mutableStateOf(startDir) }
    var entries by remember { mutableStateOf(loadEntries(current)) }
    var error by remember { mutableStateOf<String?>(null) }
    val unavailableText = stringResource(R.string.wear_directory_unavailable)

    LaunchedEffect(current) {
        entries = loadEntries(current)
        error = if (entries.isEmpty() && !current.canRead()) unavailableText else null
    }

    WearList(listState = listState, onBack = onBack, timeText = { WearTimeText(stringResource(R.string.wear_file_picker)) }) { spec ->
        item { WearPageHeader(spec, stringResource(R.string.wear_file_picker)) }
        item { WearStatusItem(spec, Icons.Rounded.Info, current.path, tone = WearStatusTone.NEUTRAL) }

        val parentDirectory = current.parentFile
        val canGoUp = parentDirectory != null && parentDirectory.canRead()
        if (canGoUp) {
            item {
                WearChip(
                    spec,
                    stringResource(R.string.wear_parent_directory),
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    onClick = { parentDirectory?.let { current = it } },
                )
            }
        }

        if (!current.canRead() || (error != null && entries.isEmpty())) {
            item {
                WearStatusItem(
                    spec,
                    Icons.Rounded.Warning,
                    stringResource(R.string.wear_storage_permission),
                    tone = WearStatusTone.WARNING,
                )
            }
            item {
                WearChip(
                    spec,
                    stringResource(R.string.wear_grant_access),
                    icon = Icons.Rounded.Settings,
                    onClick = {
                        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                            Intent(
                                Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                                Uri.parse("package:${context.packageName}"),
                            )
                        } else {
                            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}"))
                        }
                        runCatching { context.startActivity(intent) }
                    },
                )
            }
        }

        if (entries.isEmpty()) {
            item { WearStatusItem(spec, Icons.Rounded.Info, stringResource(R.string.wear_directory_empty), tone = WearStatusTone.NEUTRAL) }
        }

        entries.forEach { file ->
            val key = file.absolutePath
            item(key = key) {
                if (file.isDirectory) {
                    WearChip(
                        spec,
                        file.name,
                        icon = Icons.Rounded.Settings,
                        onClick = { current = file },
                    )
                } else {
                    WearChip(
                        spec,
                        file.name,
                        secondaryLabel = formatSize(file.length()),
                        icon = Icons.Rounded.Info,
                        emphasis = yangfentuozi.dsusideloaderplus.ui.wear.component.WearChipEmphasis.HIGH,
                        onClick = { onPicked(file) },
                    )
                }
            }
        }
    }
}

private fun loadEntries(dir: File): List<File> {
    val children = runCatching { dir.listFiles() }.getOrNull() ?: return emptyList()
    return children
        .filter { it.isDirectory || it.extension.lowercase(Locale.ROOT) in ACCEPTED_EXTENSIONS }
        .sortedWith(compareBy<File>({ !it.isDirectory }, { it.name.lowercase(Locale.ROOT) }))
}

private fun formatSize(bytes: Long): String {
    if (bytes <= 0) return ""
    val gb = bytes / (1024.0 * 1024.0 * 1024.0)
    return if (gb >= 1.0) String.format(Locale.ROOT, "%.2f GB", gb) else {
        String.format(Locale.ROOT, "%.0f MB", bytes / (1024.0 * 1024.0))
    }
}
