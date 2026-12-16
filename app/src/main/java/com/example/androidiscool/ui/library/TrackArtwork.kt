package com.example.androidiscool.ui.library

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.androidiscool.domain.model.Track
import com.example.androidiscool.ui.theme.PlaylistGray
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URI
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private object ArtworkCache : LruCache<String, Bitmap>(8 * 1024 * 1024) {
    override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount
}

@Composable
internal fun TrackArtwork(track: Track, modifier: Modifier = Modifier) {
    val url = track.artworkUrl100
    val bitmap by produceState<Bitmap?>(initialValue = null, key1 = url) {
        value = null
        if (url.isNullOrBlank() || !url.startsWith("https://")) return@produceState
        value = withContext(Dispatchers.IO) {
            ArtworkCache.get(url) ?: try {
                val connection = URI(url).toURL().openConnection() as HttpURLConnection
                connection.connectTimeout = 10_000
                connection.readTimeout = 10_000
                try {
                    connection.inputStream.use { BitmapFactory.decodeStream(it) }
                        ?.also { ArtworkCache.put(url, it) }
                } finally {
                    connection.disconnect()
                }
            } catch (_: IOException) {
                null
            } catch (_: IllegalArgumentException) {
                null
            }
        }
    }
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        val loaded = bitmap
        val demoCover = trackCover(track)
        when {
            loaded != null -> Image(
                loaded.asImageBitmap(),
                contentDescription = null,
                modifier = Modifier.matchParentSize(),
                contentScale = ContentScale.Crop
            )
            demoCover != null && url == null -> Image(
                painterResource(demoCover),
                contentDescription = null,
                modifier = Modifier.matchParentSize(),
                contentScale = ContentScale.Crop
            )
            else -> Icon(
                Icons.Default.MusicNote,
                contentDescription = null,
                tint = PlaylistGray,
                modifier = Modifier.size(32.dp)
            )
        }
    }
}
