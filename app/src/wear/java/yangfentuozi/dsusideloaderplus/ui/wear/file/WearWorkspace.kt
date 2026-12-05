package yangfentuozi.dsusideloaderplus.ui.wear.file

import android.content.Context
import android.net.Uri

/**
 * The app-private workspace exposed by [WearWorkspaceProvider]. Using a provider keeps the
 * familiar SAF tree URIs of the phone build working on watches that ship no DocumentsUI.
 */
object WearWorkspace {
    fun authority(context: Context): String = "${context.packageName}.wearworkspace"

    fun treeUri(context: Context): Uri = Uri.parse("content://${authority(context)}/tree/root")
}
