package com.example.androidiscool.ui.library

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import com.example.androidiscool.ui.view_model.NewPlaylistViewModel

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.material3.Button
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.androidiscool.R
import com.example.androidiscool.domain.model.Playlist
import com.example.androidiscool.ui.view_model.PlaylistsViewModel
import com.example.androidiscool.ui.view_model.FavoritesViewModel
import com.example.androidiscool.domain.model.Track
import com.example.androidiscool.ui.search.TrackListItem
import com.example.androidiscool.ui.theme.PlaylistGray
import com.example.androidiscool.ui.theme.PlaylistInk
import com.example.androidiscool.ui.theme.LocalDarkTheme
import org.koin.androidx.compose.koinViewModel

@Composable
fun PlaylistsScreen(navigateBack: () -> Unit, navigateToNewPlaylist: () -> Unit, navigateToPlaylist: (Long) -> Unit) {
    val viewModel: PlaylistsViewModel = koinViewModel()
    val playlists by viewModel.playlists.collectAsState(initial = emptyList())
    var deletionId by rememberSaveable { mutableStateOf<Long?>(null) }
    var deletionName by rememberSaveable { mutableStateOf("") }
    deletionId?.let { id ->
        DeletePlaylistDialog(id, deletionName,
            onDismiss = { deletionId = null }, onDeleted = { deletionId = null })
    }

    Scaffold(
        topBar = { LibraryTopBar(R.string.playlists, navigateBack) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = navigateToNewPlaylist,
                shape = CircleShape,
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = Color.White,
                elevation = FloatingActionButtonDefaults.elevation(0.dp),
                modifier = Modifier.padding(bottom = 16.dp).size(51.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.new_playlist), modifier = Modifier.size(32.dp))
            }
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding)) {
            items(items = playlists, key = { it.id }) { playlist ->
                PlaylistListItem(playlist, onLongClick = {
                    deletionName = playlist.name
                    deletionId = playlist.id
                }) { navigateToPlaylist(playlist.id) }
            }
        }
    }
}

@Composable
fun NewPlaylistScreen(navigateBack: () -> Unit) {
    val viewModel: NewPlaylistViewModel = koinViewModel()
    var name by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    val coverUri by viewModel.coverImageUri.collectAsState()
    val busy by viewModel.busy.collectAsState()
    val error by viewModel.error.collectAsState()
    val context = LocalContext.current
    val permissionMessage = stringResource(R.string.permission_required)
    val selectImage = stringResource(R.string.select_image)
    val pickerUnavailable = stringResource(R.string.image_picker_unavailable)
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let { viewModel.setCoverImageUri(it.toString()) }
    }
    val openPicker: () -> Unit = {
        try { imagePicker.launch("image/*") }
        catch (_: ActivityNotFoundException) {
            Toast.makeText(context, pickerUnavailable, Toast.LENGTH_SHORT).show()
        }
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) openPicker()
        else Toast.makeText(context, permissionMessage, Toast.LENGTH_SHORT).show()
    }
    val pickImage: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED
        ) openPicker()
        else permissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE)
    }

    Scaffold(
        modifier = Modifier.imePadding(),
        topBar = { LibraryTopBar(R.string.new_playlist, navigateBack) },
        bottomBar = {
            Button(
                onClick = { viewModel.createPlaylist(name, description, navigateBack) },
                enabled = name.isNotBlank() && !busy,
                modifier = Modifier.navigationBarsPadding().fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 32.dp).height(44.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(disabledContainerColor = PlaylistGray, disabledContentColor = Color.White)
            ) {
                Text(stringResource(R.string.create_playlist))
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            Box(
                modifier = Modifier.fillMaxWidth().aspectRatio(1f)
                    .clickable(enabled = !busy, onClickLabel = selectImage, onClick = pickImage),
                contentAlignment = Alignment.Center
            ) {
                if (coverUri == null) {
                    Image(painterResource(R.drawable.playlist_placeholder), contentDescription = selectImage, modifier = Modifier.size(100.dp))
                } else {
                    PlaylistArtwork(coverUri, Modifier.align(Alignment.TopCenter).padding(top = 26.dp)
                        .padding(horizontal = 24.dp).fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(8.dp)))
                }
                if (busy) CircularProgressIndicator()
            }
            if (error) Text(stringResource(R.string.cover_save_error), color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(horizontal = 16.dp))
            Spacer(Modifier.height(2.dp))
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(stringResource(R.string.playlist_name_required)) },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(4.dp),
                singleLine = true
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text(stringResource(R.string.playlist_description)) },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(4.dp)
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
fun FavoritesScreen(navigateBack: () -> Unit, onTrackClick: (Track) -> Unit) {
    val viewModel: FavoritesViewModel = koinViewModel()
    val tracks by viewModel.tracks.collectAsState(initial = emptyList())
    BackHandler(onBack = navigateBack)
    Scaffold(
        topBar = { LibraryTopBar(R.string.favorites, navigateBack) }
    ) { padding ->
        if (tracks.isNotEmpty()) {
            LazyColumn(Modifier.fillMaxSize().padding(padding).padding(top = 4.dp)) {
                items(tracks, key = { it.id }) { track ->
                    TrackListItem(
                        track = track,
                        onLongClick = { viewModel.removeFromFavorites(track) },
                        onClick = { onTrackClick(track) }
                    )
                    HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                }
            }
        } else BoxWithConstraints(
            modifier = Modifier.fillMaxSize().padding(padding)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(top = maxHeight * 0.2f)
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(if (LocalDarkTheme.current) R.drawable.favorites_empty_dark else R.drawable.favorites_empty),
                    contentDescription = null,
                    modifier = Modifier.size(120.dp)
                )
                Spacer(Modifier.height(24.dp))
                Text(
                    text = stringResource(R.string.favorites_empty),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun LibraryTopBar(@StringRes title: Int, navigateBack: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().statusBarsPadding().height(56.dp).padding(start = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = navigateBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
        }
        Text(stringResource(title), fontSize = 22.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(start = 12.dp))
    }
}

@Composable
internal fun PlaylistListItem(playlist: Playlist, onLongClick: (() -> Unit)? = null, onClick: (() -> Unit)? = null) {
    val deleteLabel = stringResource(R.string.delete_playlist)
    val clickModifier = when {
        onLongClick != null -> Modifier.combinedClickable(
            onLongClickLabel = deleteLabel, onLongClick = onLongClick, onClick = { onClick?.invoke() })
        onClick != null -> Modifier.clickable(onClick = onClick)
        else -> Modifier
    }
    Row(
        modifier = Modifier.fillMaxWidth().then(clickModifier).height(61.dp).padding(horizontal = 13.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PlaylistArtwork(playlist.coverImageUri, Modifier.size(45.dp).clip(RoundedCornerShape(2.dp)))
        Column(modifier = Modifier.weight(1f)) {
            Text(playlist.name, fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                pluralStringResource(R.plurals.playlist_track_count, playlist.tracks.size, playlist.tracks.size),
                fontSize = 11.sp,
                color = PlaylistGray
            )
        }
    }
}
