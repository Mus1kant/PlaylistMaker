package com.example.androidiscool.ui.search

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.androidiscool.R
import com.example.androidiscool.domain.model.Track
import com.example.androidiscool.ui.library.TrackArtwork
import androidx.compose.material3.Button
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import com.example.androidiscool.ui.theme.PlaylistGray
import com.example.androidiscool.ui.theme.SearchBackground
import com.example.androidiscool.ui.theme.LocalDarkTheme
import com.example.androidiscool.ui.view_model.SearchError
import com.example.androidiscool.ui.view_model.SearchState
import com.example.androidiscool.ui.view_model.SearchViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun SearchScreen(
    navigateToDetailScreen: (Track) -> Unit,
    navigateBack: () -> Unit
) {
    val searchViewModel: SearchViewModel = koinViewModel()
    val screenState by searchViewModel.searchScreenState.collectAsState()
    val history by searchViewModel.history.collectAsState(initial = emptyList())
    var text by rememberSaveable { mutableStateOf("") }
    var isSearchFocused by remember { mutableStateOf(false) }
    val searchFocusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current

    LaunchedEffect(searchViewModel) {
        searchViewModel.updateQuery(text)
    }

    val updateText: (String) -> Unit = { newText ->
        text = newText
        searchViewModel.updateQuery(newText)
    }

    val submitSearch: () -> Unit = {
        if (text.isNotBlank()) {
            searchViewModel.searchTracks(text.trim())
            focusManager.clearFocus()
        }
    }

    Column(modifier = Modifier.fillMaxSize().safeDrawingPadding()) {
        Row(
            modifier = Modifier.fillMaxWidth().height(56.dp).padding(start = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = navigateBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.back)
                )
            }
            Text(
                text = stringResource(R.string.search_title),
                fontSize = 22.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(start = 12.dp)
            )
        }

        val hint = stringResource(R.string.search_hint)
        val searchActionDescription = stringResource(R.string.search_action)
        val clearSearchDescription = stringResource(R.string.clear_search)

        Column(
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp)
                .clip(RoundedCornerShape(8.dp)).background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
        BasicTextField(
            value = text,
            onValueChange = updateText,
            modifier = Modifier
                .fillMaxWidth()
                .height(36.dp)
                .focusRequester(searchFocusRequester)
                .onFocusChanged { isSearchFocused = it.isFocused }
                .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp)),
            singleLine = true,
            textStyle = TextStyle(fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurfaceVariant),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { submitSearch() }),
            decorationBox = { innerTextField ->
                Row(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(R.drawable.design_search),
                        contentDescription = searchActionDescription,
                        tint = PlaylistGray,
                        modifier = Modifier.size(16.dp).clickable { submitSearch() }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                        if (text.isEmpty()) {
                            Text(text = hint, fontSize = 16.sp, color = PlaylistGray)
                        }
                        innerTextField()
                    }
                    if (text.isNotEmpty()) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = clearSearchDescription,
                            tint = PlaylistGray,
                            modifier = Modifier.size(20.dp).clickable {
                                updateText("")
                                keyboard?.hide()
                                focusManager.clearFocus()
                            }
                        )
                    }
                }
            }
        )

        if (isSearchFocused && text.isEmpty() && history.isNotEmpty()) {
            HistoryRequests(history, onClick = updateText)
        }
        }

        SearchResults(
            screenState = screenState,
            modifier = Modifier.weight(1f).padding(top = 24.dp),
            onRetry = searchViewModel::retrySearch,
            onTrackClick = navigateToDetailScreen
        )
    }
}

@Composable
private fun HistoryRequests(history: List<String>, onClick: (String) -> Unit) {
    HorizontalDivider(modifier = Modifier.padding(horizontal = 10.dp), thickness = 0.5.dp)
    LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 200.dp)) {
        items(items = history, key = { it }) { query ->
            Row(
                modifier = Modifier.fillMaxWidth().height(41.dp).clickable { onClick(query) }.padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(16.dp), tint = PlaylistGray)
                Spacer(modifier = Modifier.width(8.dp))
                Text(query)
            }
        }
    }
}

@Composable
private fun SearchResults(
    screenState: SearchState,
    modifier: Modifier = Modifier,
    onTrackClick: (Track) -> Unit,
    onRetry: () -> Unit = {}
) {
    when (screenState) {
        SearchState.Initial -> Unit
        SearchState.Searching -> Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) { CircularProgressIndicator() }

        is SearchState.Success -> LazyColumn(modifier = modifier.fillMaxSize()) {
            items(items = screenState.foundList, key = { it.id }) { track ->
                TrackListItem(track = track, onClick = { onTrackClick(track) })
            }
        }

        SearchState.Empty -> InformerState(
            titleText = stringResource(R.string.search_nothing_found),
            imageRes = if (LocalDarkTheme.current) R.drawable.favorites_empty_dark else R.drawable.ic_nothing_found,
            modifier = modifier
        )

        is SearchState.Fail -> {
            val networkFailure = screenState.reason == SearchError.NETWORK
            InformerState(
                titleText = stringResource(
                    when (screenState.reason) {
                        SearchError.NETWORK -> R.string.search_no_internet
                        SearchError.SERVER -> R.string.search_server_error
                        SearchError.UNKNOWN -> R.string.search_error_title
                    }
                ),
                subtitleText = if (networkFailure) {
                    stringResource(R.string.search_check_internet)
                } else {
                    stringResource(R.string.search_generic_error)
                },
                onRetry = onRetry,
                imageRes = R.drawable.ic_no_internet,
                modifier = modifier
            )
        }
    }
}

@Composable
private fun InformerState(
    titleText: String,
    subtitleText: String? = null,
    imageRes: Int,
    onRetry: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize().padding(horizontal = 16.dp).padding(top = 88.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Image(
            painter = painterResource(id = imageRes),
            contentDescription = null,
            modifier = Modifier.size(120.dp),
            contentScale = ContentScale.Fit
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = titleText,
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center
        )
        if (subtitleText != null) {
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = subtitleText,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )
        }
        if (onRetry != null) {
            Spacer(Modifier.height(24.dp))
            Button(onClick = onRetry, shape = RoundedCornerShape(54.dp)) {
                Text(stringResource(R.string.retry_search))
            }
        }

    }
}

@Composable
internal fun TrackListItem(track: Track, onLongClick: (() -> Unit)? = null, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onLongClick == null) Modifier.clickable(onClick = onClick)
                else Modifier.combinedClickable(
                    onClick = onClick,
                    onLongClick = onLongClick,
                    onLongClickLabel = stringResource(R.string.remove_from_favorites)
                ))
            .height(61.dp).padding(horizontal = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TrackArtwork(track, Modifier.size(45.dp).clip(RoundedCornerShape(2.dp)))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = track.trackName,
                fontSize = 16.sp,
                fontWeight = FontWeight.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${track.artistName} • ${track.trackTime}",
                fontSize = 11.sp,
                color = PlaylistGray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = PlaylistGray, modifier = Modifier.size(24.dp))
    }
}

@Preview(showBackground = true)
@Composable
private fun EmptySearchPreview() {
    SearchResults(SearchState.Empty, Modifier.fillMaxSize(), onTrackClick = {})
}

@Preview(showBackground = true)
@Composable
private fun NoInternetPreview() {
    SearchResults(SearchState.Fail(SearchError.NETWORK), Modifier.fillMaxSize(), onTrackClick = {})
}
