package yangfentuozi.dsusideloaderplus.ui.wear.screen

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.sp
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import yangfentuozi.dsusideloaderplus.R
import yangfentuozi.dsusideloaderplus.ui.screen.home.HomeViewModel
import yangfentuozi.dsusideloaderplus.util.collectAsStateWithLifecycle
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearChip
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearInfoCard
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearList
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearPageHeader
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearTimeText

private const val MAX_LOG_LINES = 300

/** Installation log tail with copy and save affordances. */
@Composable
fun WearLogsPage(
    viewModel: HomeViewModel,
    onBack: () -> Unit,
    onSave: () -> Unit,
    onCopy: (String) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val logs = uiState.installationLogs
    val listState = rememberTransformingLazyColumnState()
    val lines = logs.lineSequence().filter { it.isNotBlank() }.toList().takeLast(MAX_LOG_LINES)

    WearList(listState = listState, onBack = onBack, timeText = { WearTimeText(stringResource(R.string.installation_logs)) }) { spec ->
        item { WearPageHeader(spec, stringResource(R.string.installation_logs)) }
        item {
            WearChip(
                spec,
                stringResource(R.string.copy_text),
                icon = Icons.Rounded.Info,
                onClick = { onCopy(logs) },
            )
        }
        item {
            WearChip(
                spec,
                stringResource(R.string.save_logs),
                icon = Icons.Rounded.Settings,
                onClick = onSave,
            )
        }
        if (lines.isEmpty()) {
            item {
                WearInfoCard(spec) {
                    Text(
                        stringResource(R.string.wear_no_logs),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        } else {
            item {
                WearInfoCard(spec) {
                    Text(
                        lines.joinToString("\n"),
                        style = MaterialTheme.typography.bodyExtraSmall.copy(fontFamily = FontFamily.Monospace, fontSize = 10.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = MAX_LOG_LINES,
                    )
                }
            }
        }
    }
}
