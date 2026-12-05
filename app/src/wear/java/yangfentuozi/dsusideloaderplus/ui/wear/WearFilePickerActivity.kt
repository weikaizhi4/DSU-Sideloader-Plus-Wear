package yangfentuozi.dsusideloaderplus.ui.wear

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearToastHost
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearToastState
import yangfentuozi.dsusideloaderplus.ui.wear.screen.WearFilePage

/**
 * Built-in document picker. Declared for OPEN_DOCUMENT / GET_CONTENT / CREATE_DOCUMENT with a
 * low priority, so watches without DocumentsUI still get a working picker while devices that
 * ship one keep using the system UI.
 */
class WearFilePickerActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val saving = intent.action == Intent.ACTION_CREATE_DOCUMENT
        val mimeTypes = intent.getStringArrayExtra(Intent.EXTRA_MIME_TYPES)
            ?.takeIf { it.isNotEmpty() }
            ?.toList()
            ?: listOf(intent.type ?: "*/*")
        val name = intent.getStringExtra(Intent.EXTRA_TITLE).orEmpty()
        val toast = WearToastState()
        setContent {
            DsuWearTheme {
                WearToastHost(toast) {
                    WearFilePage(
                        mimeTypes = mimeTypes,
                        saving = saving,
                        initialName = name,
                        onBack = { finish() },
                        onPicked = { uri ->
                            setResult(RESULT_OK, Intent().setData(uri))
                            finish()
                        },
                    )
                }
            }
        }
    }
}
