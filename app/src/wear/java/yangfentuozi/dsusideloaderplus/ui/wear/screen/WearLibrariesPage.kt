package yangfentuozi.dsusideloaderplus.ui.wear.screen

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Info
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import com.mikepenz.aboutlibraries.Libs
import com.mikepenz.aboutlibraries.util.withContext
import yangfentuozi.dsusideloaderplus.R
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearChip
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearList
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearPageHeader
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearTimeText

/** Open-source libraries bundled with the app, as a Wear list. */
@Composable
fun WearLibrariesPage(onBack: () -> Unit) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val libraries = remember(context) { Libs.Builder().withContext(context).build().libraries }
    val listState = rememberTransformingLazyColumnState()

    WearList(listState = listState, onBack = onBack, timeText = { WearTimeText(stringResource(R.string.libraries_title)) }) { spec ->
        item { WearPageHeader(spec, stringResource(R.string.libraries_title)) }
        libraries.forEach { library ->
            item(key = library.uniqueId) {
                WearChip(
                    spec,
                    library.name,
                    secondaryLabel = library.licenses.joinToString { it.name }.ifBlank { null },
                    icon = Icons.Rounded.Info,
                    onClick = library.website?.takeIf { it.isNotBlank() }?.let { url -> { uriHandler.openUri(url) } },
                )
            }
        }
    }
}
