package com.example.androidiscool.ui.search

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import com.example.androidiscool.ui.library.TrackArtwork
import com.example.androidiscool.ui.theme.PlaylistInk
import com.example.androidiscool.ui.theme.PlaylistGray
import com.example.androidiscool.ui.theme.PlaylistBlue
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.androidiscool.R
import com.example.androidiscool.domain.model.Track
import com.example.androidiscool.ui.library.PlaylistListItem
import com.example.androidiscool.ui.view_model.TrackDetailsViewModel
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailsScreen(track: Track, navigateBack: () -> Unit) {
    val viewModel: TrackDetailsViewModel = koinViewModel(parameters = { parametersOf(track) })
    val currentTrack by viewModel.track.collectAsState(initial = track)
    var showPlaylists by rememberSaveable { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState())) {
        Box(modifier = Modifier.fillMaxWidth().height(56.dp).padding(start = 4.dp), contentAlignment = Alignment.CenterStart) {
            IconButton(onClick = navigateBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
            }
        }
        Column(modifier = Modifier.padding(horizontal = 24.dp)) {
            Box(
                modifier = Modifier.padding(top = 26.dp).fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                TrackArtwork(currentTrack, Modifier.fillMaxSize())
            }
            Spacer(Modifier.height(24.dp))
            Text(currentTrack.trackName, fontSize = 22.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(12.dp))
            Text(currentTrack.artistName, fontSize = 14.sp)
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 52.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = { showPlaylists = true },
                    modifier = Modifier.size(51.dp).background(MaterialTheme.colorScheme.secondaryContainer, CircleShape)
                ) {
                    Icon(painterResource(R.drawable.design_add_playlist), contentDescription = stringResource(R.string.add_to_playlist), tint = Color.White, modifier = Modifier.size(51.dp))
                }
                IconButton(
                    onClick = viewModel::toggleFavorite,
                    modifier = Modifier.size(51.dp).background(MaterialTheme.colorScheme.secondaryContainer, CircleShape)
                ) {
                    if (currentTrack.favorite) Icon(Icons.Default.Favorite, contentDescription = stringResource(R.string.remove_from_favorites), tint = PlaylistBlue, modifier = Modifier.size(25.dp))
                    else Icon(painterResource(R.drawable.design_favorite), contentDescription = stringResource(R.string.add_to_favorites), tint = Color.White, modifier = Modifier.size(51.dp))
                }
            }
        }
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 32.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(stringResource(R.string.duration), fontSize = 13.sp, color = PlaylistGray)
            Text(currentTrack.trackTime, fontSize = 13.sp)
        }
    }

    if (showPlaylists) {
        val playlists by viewModel.playlists.collectAsState(initial = emptyList())
        ModalBottomSheet(
            onDismissRequest = { showPlaylists = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
        ) {
            Text(
                stringResource(R.string.add_to_playlist),
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 24.dp),
                textAlign = TextAlign.Center,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium
            )
            LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(min = 400.dp, max = 500.dp)) {
                items(items = playlists, key = { it.id }) { playlist ->
                    PlaylistListItem(playlist) {
                        viewModel.addToPlaylist(playlist.id)
                        showPlaylists = false
                    }
                }
            }
        }
    }
}
