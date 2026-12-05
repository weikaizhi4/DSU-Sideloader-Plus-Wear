package yangfentuozi.dsusideloaderplus.ui.wear.file

import android.database.Cursor
import android.database.MatrixCursor
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.provider.DocumentsContract.Document
import android.provider.DocumentsContract.Root
import android.provider.DocumentsProvider
import android.webkit.MimeTypeMap
import java.io.File
import java.io.FileNotFoundException

/**
 * A single-root DocumentsProvider over the app's external files directory.
 *
 * The phone build asks the user for a SAF tree; most watches have no DocumentsUI to grant one, so
 * the watch build exposes its own tree and reports it through [yangfentuozi.dsusideloaderplus.core.StorageManager].
 */
class WearWorkspaceProvider : DocumentsProvider() {

    private val baseDir: File
        get() = (context?.getExternalFilesDir(null) ?: context?.filesDir)
            ?: throw FileNotFoundException("No workspace directory")

    override fun onCreate(): Boolean = true

    override fun queryRoots(projection: Array<out String>?): Cursor {
        val cursor = MatrixCursor(projection ?: DEFAULT_ROOT_PROJECTION)
        val row = cursor.newRow()
        row.add(Root.COLUMN_ROOT_ID, ROOT_ID)
        row.add(Root.COLUMN_DOCUMENT_ID, ROOT_ID)
        row.add(Root.COLUMN_TITLE, "DSU workspace")
        row.add(Root.COLUMN_FLAGS, Root.FLAG_LOCAL_ONLY or Root.FLAG_SUPPORTS_CREATE or Root.FLAG_SUPPORTS_IS_CHILD)
        row.add(Root.COLUMN_ICON, android.R.drawable.ic_menu_save)
        row.add(Root.COLUMN_MIME_TYPES, "*/*")
        row.add(Root.COLUMN_AVAILABLE_BYTES, baseDir.usableSpace)
        return cursor
    }

    override fun queryDocument(documentId: String, projection: Array<out String>?): Cursor {
        val file = fileFor(documentId)
        val columns = projection ?: DEFAULT_DOCUMENT_PROJECTION
        return MatrixCursor(columns).apply { addRow(documentRow(file, documentId, columns)) }
    }

    override fun queryChildDocuments(
        parentDocumentId: String,
        projection: Array<out String>?,
        sortOrder: String?,
    ): Cursor {
        val parent = fileFor(parentDocumentId)
        val columns = projection ?: DEFAULT_DOCUMENT_PROJECTION
        val cursor = MatrixCursor(columns)
        parent.listFiles()?.sortedWith(compareBy<File>({ !it.isDirectory }, { it.name.lowercase() }))
            ?.forEach { child ->
                cursor.addRow(documentRow(child, child.relativeTo(baseDir).path, columns))
            }
        return cursor
    }

    override fun isChildDocument(parentDocumentId: String, documentId: String): Boolean {
        val parent = fileFor(parentDocumentId)
        val child = fileFor(documentId)
        return child.path.startsWith(parent.path + File.separator) || parent == child
    }

    override fun openDocument(
        documentId: String,
        mode: String,
        signal: CancellationSignal?,
    ): ParcelFileDescriptor {
        val file = fileFor(documentId)
        if (!file.exists()) throw FileNotFoundException(documentId)
        return ParcelFileDescriptor.open(file, modeToMode(mode))
    }

    override fun createDocument(parentDocumentId: String, mimeType: String, displayName: String): String {
        val parent = fileFor(parentDocumentId)
        val target = File(parent, displayName)
        val created = if (mimeType == Document.MIME_TYPE_DIR) target.mkdirs() else {
            parent.mkdirs()
            target.createNewFile()
        }
        if (!created && !target.exists()) throw FileNotFoundException(target.path)
        return target.relativeTo(baseDir).path
    }

    override fun deleteDocument(documentId: String) {
        val file = fileFor(documentId)
        if (file == baseDir) throw FileNotFoundException("Cannot delete the workspace root")
        if (!file.delete() && file.exists()) throw FileNotFoundException(documentId)
    }

    override fun getDocumentType(documentId: String): String {
        val file = fileFor(documentId)
        return if (file.isDirectory) Document.MIME_TYPE_DIR else mimeTypeOf(file.name)
    }

    private fun documentRow(file: File, documentId: String, columns: Array<out String>): Array<Any?> =
        columns.map { column ->
            when (column) {
                Document.COLUMN_DOCUMENT_ID -> documentId
                Document.COLUMN_DISPLAY_NAME -> file.name
                Document.COLUMN_MIME_TYPE -> if (file.isDirectory) Document.MIME_TYPE_DIR else mimeTypeOf(file.name)
                Document.COLUMN_FLAGS -> if (file.isDirectory) {
                    Document.FLAG_DIR_SUPPORTS_CREATE
                } else {
                    Document.FLAG_SUPPORTS_WRITE or Document.FLAG_SUPPORTS_DELETE
                }
                Document.COLUMN_SIZE -> file.length()
                Document.COLUMN_LAST_MODIFIED -> file.lastModified()
                Document.COLUMN_SUMMARY -> null
                else -> null
            }
        }.toTypedArray()

    private fun mimeTypeOf(name: String): String {
        if (!name.contains('.')) return "application/octet-stream"
        return MimeTypeMap.getSingleton().getMimeTypeFromExtension(name.substringAfterLast('.').lowercase())
            ?: "application/octet-stream"
    }

    /** Resolves a document id to a file below [baseDir], rejecting path traversal. */
    private fun fileFor(documentId: String): File {
        val root = baseDir
        val file = if (documentId == ROOT_ID || documentId.isEmpty()) root else File(root, documentId)
        val canonicalRoot = root.canonicalFile
        val canonical = file.canonicalFile
        if (canonical != canonicalRoot && !canonical.path.startsWith(canonicalRoot.path + File.separator)) {
            throw SecurityException("Outside of the workspace: $documentId")
        }
        return canonical
    }

    private fun modeToMode(mode: String): Int = when (mode) {
        "r" -> ParcelFileDescriptor.MODE_READ_ONLY
        "w", "wt" -> ParcelFileDescriptor.MODE_WRITE_ONLY or ParcelFileDescriptor.MODE_CREATE or ParcelFileDescriptor.MODE_TRUNCATE
        "wa" -> ParcelFileDescriptor.MODE_WRITE_ONLY or ParcelFileDescriptor.MODE_CREATE or ParcelFileDescriptor.MODE_APPEND
        "rw" -> ParcelFileDescriptor.MODE_READ_WRITE or ParcelFileDescriptor.MODE_CREATE
        "rwt" -> ParcelFileDescriptor.MODE_READ_WRITE or ParcelFileDescriptor.MODE_CREATE or ParcelFileDescriptor.MODE_TRUNCATE
        else -> throw IllegalArgumentException("Unsupported mode: $mode")
    }

    private companion object {
        const val ROOT_ID = "root"
        val DEFAULT_ROOT_PROJECTION = arrayOf(
            Root.COLUMN_ROOT_ID,
            Root.COLUMN_DOCUMENT_ID,
            Root.COLUMN_TITLE,
            Root.COLUMN_FLAGS,
            Root.COLUMN_ICON,
            Root.COLUMN_MIME_TYPES,
            Root.COLUMN_AVAILABLE_BYTES,
        )
        val DEFAULT_DOCUMENT_PROJECTION = arrayOf(
            Document.COLUMN_DOCUMENT_ID,
            Document.COLUMN_DISPLAY_NAME,
            Document.COLUMN_MIME_TYPE,
            Document.COLUMN_FLAGS,
            Document.COLUMN_SIZE,
            Document.COLUMN_LAST_MODIFIED,
            Document.COLUMN_SUMMARY,
        )
    }
}
