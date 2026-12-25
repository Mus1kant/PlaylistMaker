package com.example.androidiscool

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.click
import com.example.androidiscool.domain.model.Track
import com.example.androidiscool.ui.search.TrackListItem
import com.example.androidiscool.ui.theme.AndroidIsCoolTheme
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class FavoriteTrackGestureTest {
    @get:Rule val compose = createComposeRule()
    private val track = Track(100, "Gesture test track", "Artist", "03:30")

    private fun awaitTrack() {
        compose.waitUntil(timeoutMillis = 15_000) {
            runCatching {
                compose.onAllNodesWithText(track.trackName).fetchSemanticsNodes().isNotEmpty()
            }.getOrDefault(false)
        }
    }

    @Test fun longPressRemovesWithoutOpeningDetails() {
        var removed = false
        var opened = false
        compose.setContent {
            AndroidIsCoolTheme {
                TrackListItem(track, onLongClick = { removed = true }, onClick = { opened = true })
            }
        }
        awaitTrack()
        compose.onNodeWithText(track.trackName).performTouchInput { longClick() }
        compose.runOnIdle {
            assertTrue(removed)
            assertFalse(opened)
        }
    }

    @Test fun normalTapOpensWithoutRemovingInDarkTheme() {
        var removed = false
        var opened = false
        compose.setContent {
            AndroidIsCoolTheme(darkTheme = true) {
                TrackListItem(track, onLongClick = { removed = true }, onClick = { opened = true })
            }
        }
        awaitTrack()
        compose.onNodeWithText(track.trackName).performTouchInput { click() }
        compose.runOnIdle {
            assertTrue(opened)
            assertFalse(removed)
        }
    }
}
