/*
 * Derived from BakaSU (wear_manager branch) `data/file/WearFileRepository.kt`,
 * Copyright (C) 2026 Hanhan_awa, GPL-3.0. Adapted to this app's permissions and
 * FileProvider; see THIRD_PARTY_NOTICES.md.
 */

package yangfentuozi.dsusideloaderplus.ui.wear.file

import android.Manifest
import android.app.Application
import android.content.pm.PackageManager
import android.os.Build
import android.os.Environment
import android.webkit.MimeTypeMap
import androidx.core.content.ContextCompat
import com.topjohnwu.superuser.Shell
import com.topjohnwu.superuser.io.SuFile
import java.io.File
import java.io.FileNotFoundException
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class WearFileEntry(val path: String, val name: String, val directory: Boolean, val size: Long)

data class WearDirectory(
    val path: String,
    val parent: String?,
    val entries: List<WearFileEntry>,
    val writable: Boolean,
)

/** A failure whose message is already a localized, user-facing string. */
class WearFileException(message: String) : Exception(message)

fun wearFileMimeType(name: String): String =
    MimeTypeMap.getSingleton().getMimeTypeFromExtension(name.substringAfterLast('.', "").lowercase(Locale.ROOT))
        ?: "application/octet-stream"

/** Accepts exact MIME types, type wildcards and the all-types wildcard. */
fun matchesMimeType(mimeType: String, filters: List<String>): Boolean = filters.any { filter ->
    filter == "*/*" || filter.equals(mimeType, ignoreCase = true) ||
        filter.endsWith("/*") && mimeType.startsWith(filter.dropLast(1), ignoreCase = true)
}

/**
 * Lists and creates files for the built-in picker.
 *
 * Root, when granted, is used to browse directories the app process cannot read (many watches
 * restrict shared storage even with the all-files permission). Selected files are handed to the
 * installer through [WearFileProvider]; root-only files are copied into the app cache first.
 */
class WearFileRepository(private val application: Application) {

    private fun needsStoragePermission(): Boolean {
        if (!application.packageManager.hasSystemFeature(PackageManager.FEATURE_WATCH)) return false
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            !Environment.isExternalStorageManager()
        } else {
            ContextCompat.checkSelfPermission(application, Manifest.permission.READ_EXTERNAL_STORAGE) !=
                PackageManager.PERMISSION_GRANTED
        }
    }

    private suspend fun rootShellOrNull(): Shell? = withContext(Dispatchers.IO) {
        runCatching { Shell.getShell().takeIf { it.isRoot } }.getOrNull()
    }

    /** Reports storage access before listing [path], so permission guidance survives a failure. */
    suspend fun list(
        path: String?,
        mimeTypes: List<String>,
        directoriesOnly: Boolean,
        onStoragePermissionChecked: (Boolean) -> Unit,
    ): WearDirectory = withContext(Dispatchers.IO) {
        val shell = rootShellOrNull()
        onStoragePermissionChecked(shell == null && needsStoragePermission())
        fun file(path: String): File = if (shell != null) SuFile(path).apply { this.shell = shell } else File(path)

        val directory = path?.let(::file) ?: listOf(
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).path,
            Environment.getExternalStorageDirectory().path,
            application.getExternalFilesDir(null)?.path,
            application.filesDir.path,
        ).filterNotNull().map(::file).firstOrNull { it.isDirectory && it.canRead() }
            ?: throw WearFileException(application.getString(yangfentuozi.dsusideloaderplus.R.string.wear_directory_unavailable))

        val children = directory.listFiles()
            ?: throw WearFileException(application.getString(yangfentuozi.dsusideloaderplus.R.string.wear_directory_unavailable))
        WearDirectory(
            directory.path,
            directory.parent,
            children.filter { child ->
                child.canRead() && (
                    child.isDirectory ||
                        !directoriesOnly && matchesMimeType(wearFileMimeType(child.name), mimeTypes)
                    )
            }.sortedWith(compareBy<File> { !it.isDirectory }.thenBy { it.name.lowercase(Locale.ROOT) })
                .map { WearFileEntry(it.path, it.name, it.isDirectory, if (it.isDirectory) 0 else it.length()) },
            directory.canWrite(),
        )
    }

    /** The path of a new file [name] in [directory], checked to be a plain name that does not exist yet. */
    suspend fun newFile(directory: String, name: String): String = withContext(Dispatchers.IO) {
        if (name.isBlank() || name == "." || name == ".." || '/' in name || '\\' in name) {
            throw WearFileException(application.getString(yangfentuozi.dsusideloaderplus.R.string.error))
        }
        val shell = rootShellOrNull()
        val target = if (shell != null) {
            SuFile(File(directory, name).path).apply { this.shell = shell }
        } else {
            File(directory, name)
        }
        if (target.exists()) {
            throw WearFileException(application.getString(yangfentuozi.dsusideloaderplus.R.string.wear_file_exists))
        }
        if (shell != null) {
            // Prefer a file created by this process so FileProvider can write it later; a root-only
            // directory falls back to the shell and opens the created file up to this app.
            val appFile = File(directory, name)
            val appCreated = runCatching {
                File(directory).mkdirs()
                appFile.createNewFile()
            }.getOrDefault(false)
            if (!appCreated) {
                val result = Shell.cmd(": > '${target.path}' && chmod 666 '${target.path}'").exec()
                if (!result.isSuccess || !target.exists()) throw FileNotFoundException(target.path)
            }
        } else {
            File(directory).mkdirs()
            if (!target.createNewFile() && !target.exists()) throw FileNotFoundException(target.path)
        }
        target.path
    }

    /**
     * Turns a selected path into something the app can open. Files readable by this process are
     * used directly; root-only files are copied into the app cache (the picker cannot stream a
     * root-owned file otherwise).
     */
    suspend fun readablePath(path: String): String = withContext(Dispatchers.IO) {
        val file = File(path)
        if (file.canRead()) return@withContext path
        val shell = rootShellOrNull()
            ?: throw WearFileException(application.getString(yangfentuozi.dsusideloaderplus.R.string.wear_directory_unavailable))
        val cacheDir = File(application.cacheDir, "picked").apply { mkdirs() }
        val target = File(cacheDir, file.name)
        if (target.exists()) target.delete()
        // Create the cache file as this app first: a shell redirect would leave it root-owned.
        if (!target.createNewFile()) throw WearFileException(application.getString(yangfentuozi.dsusideloaderplus.R.string.wear_directory_unavailable))
        val result = Shell.cmd("cat -- '${file.path}' > '${target.path}'").exec()
        if (!result.isSuccess || !target.exists()) {
            target.delete()
            throw WearFileException(application.getString(yangfentuozi.dsusideloaderplus.R.string.wear_directory_unavailable))
        }
        target.path
    }
}
