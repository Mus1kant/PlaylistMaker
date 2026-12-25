package com.example.androidiscool.ui.view_model

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.androidiscool.data.storage.PlaylistCoverStorage
import com.example.androidiscool.domain.api.PlaylistsRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class NewPlaylistViewModel(
    private val repository: PlaylistsRepository,
    private val covers: PlaylistCoverStorage,
    private val savedState: SavedStateHandle
) : ViewModel() {
    val coverImageUri = savedState.getStateFlow<String?>("cover_uri", null)
    private val _busy = MutableStateFlow(false)
    val busy = _busy.asStateFlow()
    private val _error = MutableStateFlow(false)
    val error = _error.asStateFlow()

    fun setCoverImageUri(uri: String) {
        if (_busy.value) return
        _busy.value = true
        _error.value = false
        viewModelScope.launch {
            var imported: String? = null
            try {
                val localUri = withContext(Dispatchers.IO) {
                    covers.importImage(Uri.parse(uri)).also { imported = it }
                }
                val previous = coverImageUri.value
                savedState["cover_uri"] = localUri
                withContext(Dispatchers.IO) { covers.deleteDraft(previous) }
            } catch (cancelled: CancellationException) {
                covers.deleteDraft(imported)
                throw cancelled
            } catch (_: Exception) {
                _error.value = true
            } finally {
                _busy.value = false
            }
        }
    }

    fun createPlaylist(name: String, description: String, onSaved: () -> Unit) {
        if (name.isBlank() || _busy.value) return
        _busy.value = true
        _error.value = false
        viewModelScope.launch {
            try {
                repository.addNewPlaylist(name.trim(), description.trim(), coverImageUri.value)
                savedState["cover_committed"] = true
                onSaved()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                _error.value = true
            } finally {
                _busy.value = false
            }
        }
    }

    override fun onCleared() {
        if (savedState.get<Boolean>("cover_committed") != true) covers.deleteDraft(coverImageUri.value)
        super.onCleared()
    }
}
