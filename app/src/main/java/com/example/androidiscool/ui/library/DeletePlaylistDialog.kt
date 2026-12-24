package com.example.androidiscool.ui.library

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import com.example.androidiscool.R
import com.example.androidiscool.ui.view_model.DeletePlaylistViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
internal fun DeletePlaylistDialog(id: Long, name: String, onDismiss: () -> Unit, onDeleted: () -> Unit) {
    val viewModel: DeletePlaylistViewModel = koinViewModel()
    val busy by viewModel.busy.collectAsState()
    val error by viewModel.error.collectAsState()
    LaunchedEffect(id) { viewModel.clearError() }
    AlertDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        title = { Text(stringResource(R.string.delete_playlist)) },
        text = { Text(stringResource(if (error) R.string.delete_playlist_error else R.string.delete_playlist_confirmation, name)) },
        confirmButton = {
            TextButton(enabled = !busy, onClick = { viewModel.deletePlaylist(id, onDeleted) }) {
                Text(stringResource(R.string.delete_action))
            }
        },
        dismissButton = {
            TextButton(enabled = !busy, onClick = onDismiss) { Text(stringResource(R.string.cancel_action)) }
        }
    )
}
