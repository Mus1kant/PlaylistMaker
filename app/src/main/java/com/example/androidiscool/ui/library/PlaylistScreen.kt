package com.example.androidiscool.ui.library

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.androidiscool.R
import com.example.androidiscool.domain.model.Track
import com.example.androidiscool.ui.search.TrackListItem
import com.example.androidiscool.ui.view_model.PlaylistViewModel
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun PlaylistScreen(playlistId: Long, navigateBack: () -> Unit, onTrackClick: (Track) -> Unit) {
    val viewModel: PlaylistViewModel = koinViewModel(parameters = { parametersOf(playlistId) })
    val state by viewModel.playlist.collectAsState()
    var confirmDeletion by rememberSaveable { mutableStateOf(false) }
    val currentPlaylist = state.playlist
    if (confirmDeletion && currentPlaylist != null) {
        DeletePlaylistDialog(playlistId, currentPlaylist.name,
            onDismiss = { confirmDeletion = false }, onDeleted = {
                confirmDeletion = false
                navigateBack()
            })
    }
    Scaffold { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            val playlist = state.playlist
            when {
                state.loading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                playlist == null -> Text(stringResource(R.string.playlist_not_found), modifier = Modifier.align(Alignment.Center))
                else -> LazyColumn(modifier = Modifier.fillMaxSize()) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().aspectRatio(1f).padding(horizontal = 24.dp)) {
                            PlaylistArtwork(playlist.coverImageUri,
                                if (playlist.coverImageUri == null) Modifier.size(100.dp).align(Alignment.Center).offset(y = 58.dp)
                                else Modifier.fillMaxWidth().aspectRatio(1f).offset(y = 56.dp).clip(RoundedCornerShape(8.dp)))
                        }
                        Column(modifier = Modifier.padding(horizontal = 16.dp).padding(top = 24.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(playlist.name, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                            if (playlist.description.isNotBlank()) Text(playlist.description, fontSize = 18.sp)
                            val minutes = playlist.tracks.sumOf { it.durationMillis } / 60_000
                            val count = pluralStringResource(R.plurals.playlist_track_count, playlist.tracks.size, playlist.tracks.size)
                            Text(stringResource(R.string.playlist_summary, minutes, count), fontSize = 18.sp)
                        }
                    }
                    if (playlist.tracks.isEmpty()) {
                        item { Text(stringResource(R.string.playlist_no_tracks), modifier = Modifier.padding(16.dp)) }
                    }
                    items(playlist.tracks, key = { it.id }) { track ->
                        TrackListItem(track) { onTrackClick(track) }
                    }
                    item { Spacer(Modifier.height(24.dp)) }
                }
            }
            IconButton(onClick = navigateBack, modifier = Modifier.padding(start = 4.dp, top = 4.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back))
            }
            if (currentPlaylist != null) {
                IconButton(onClick = { confirmDeletion = true },
                    modifier = Modifier.align(Alignment.TopEnd).padding(end = 4.dp, top = 4.dp)) {
                    Icon(Icons.Default.Delete, stringResource(R.string.delete_playlist))
                }
            }
        }
    }
}
