/*
 * Derived from BakaSU (wear_manager branch) `ui/viewmodel/WearFileViewModel.kt`,
 * Copyright (C) 2026 Hanhan_awa, GPL-3.0. See THIRD_PARTY_NOTICES.md.
 */

package yangfentuozi.dsusideloaderplus.ui.wear.file

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * [error] is a localized message; [failed] without it means an unexpected, generic failure.
 * [storagePermissionRequired] is set when browsing without root lacks the storage permission.
 */
data class WearFileUiState(
    val directory: WearDirectory? = null,
    val loading: Boolean = false,
    val error: String? = null,
    val failed: Boolean = false,
    val storagePermissionRequired: Boolean = false,
    val name: String = "",
)

sealed interface WearFileEvent {
    /** A picked or newly created file path that the app can open directly. */
    data class Picked(val path: String) : WearFileEvent
}

class WearFileViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = WearFileRepository(application)

    private val mutableState = MutableStateFlow(WearFileUiState())
    val state = mutableState.asStateFlow()

    private val mutableEvents = MutableSharedFlow<WearFileEvent>()
    val events = mutableEvents.asSharedFlow()

    private var task: Job? = null

    fun setName(name: String) {
        mutableState.update { it.copy(name = name) }
    }

    fun load(path: String?, mimeTypes: List<String>, directoriesOnly: Boolean) = submit {
        val directory = repository.list(path, mimeTypes, directoriesOnly) { permissionRequired ->
            mutableState.update { it.copy(storagePermissionRequired = permissionRequired) }
        }
        mutableState.update { it.copy(directory = directory) }
    }

    fun select(path: String) = submit {
        val readable = repository.readablePath(path)
        mutableEvents.emit(WearFileEvent.Picked(readable))
    }

    fun create() = submit {
        val current = state.value
        val directory = requireNotNull(current.directory)
        val path = repository.newFile(directory.path, current.name)
        mutableEvents.emit(WearFileEvent.Picked(path))
    }

    fun clearError() {
        mutableState.update { it.copy(error = null, failed = false) }
    }

    private fun submit(block: suspend () -> Unit) {
        if (task?.isActive == true) return
        task = viewModelScope.launch {
            mutableState.update { it.copy(loading = true, error = null, failed = false) }
            try {
                block()
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                mutableState.update { it.copy(error = (error as? WearFileException)?.message, failed = true) }
            } finally {
                mutableState.update { it.copy(loading = false) }
            }
        }
    }
}
