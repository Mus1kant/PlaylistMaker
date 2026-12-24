package com.example.androidiscool.ui.library

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import coil.compose.AsyncImage
import com.example.androidiscool.R

@Composable
internal fun PlaylistArtwork(uri: String?, modifier: Modifier = Modifier) {
    val placeholder = painterResource(R.drawable.playlist_placeholder)
    Box(modifier) {
        if (uri == null) Image(placeholder, stringResource(R.string.playlist_cover), Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
        else AsyncImage(
            model = uri,
            contentDescription = stringResource(R.string.playlist_cover),
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
            placeholder = placeholder, error = placeholder, fallback = placeholder
        )
    }
}
