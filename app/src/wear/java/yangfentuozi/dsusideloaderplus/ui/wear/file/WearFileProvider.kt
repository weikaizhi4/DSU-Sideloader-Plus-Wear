package yangfentuozi.dsusideloaderplus.ui.wear.file

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

/** FileProvider used to hand a file chosen in the built-in browser back to the app as a content URI. */
class WearFileProvider : FileProvider()

object WearPickedFiles {
    fun uriFor(context: Context, file: File): Uri =
        FileProvider.getUriForFile(context, "${context.packageName}.wearfiles", file)
}
