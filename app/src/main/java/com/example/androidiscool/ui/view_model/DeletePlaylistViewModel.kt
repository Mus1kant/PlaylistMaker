package com.example.androidiscool.ui.view_model

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.androidiscool.domain.api.PlaylistsRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DeletePlaylistViewModel(private val repository: PlaylistsRepository) : ViewModel() {
    private val _busy = MutableStateFlow(false)
    val busy = _busy.asStateFlow()
    private val _error = MutableStateFlow(false)
    val error = _error.asStateFlow()

    fun clearError() { _error.value = false }

    fun deletePlaylist(id: Long, onDeleted: () -> Unit) {
        if (_busy.value) return
        _busy.value = true
        _error.value = false
        viewModelScope.launch {
            try {
                repository.deletePlaylist(id)
                onDeleted()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _error.value = true
            } finally {
                _busy.value = false
            }
        }
    }
}
