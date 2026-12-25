package com.example.androidiscool

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.click
import com.example.androidiscool.domain.model.Playlist
import com.example.androidiscool.ui.library.PlaylistListItem
import com.example.androidiscool.ui.theme.AndroidIsCoolTheme
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class PlaylistGestureTest {
    @get:Rule val compose = createComposeRule()

    private fun verifyGesture(longPress: Boolean) {
        var opened = false
        var deletionRequested = false
        compose.setContent {
            AndroidIsCoolTheme(darkTheme = !longPress) {
                PlaylistListItem(Playlist(id = 1, name = "Gesture playlist", description = ""),
                    onLongClick = { deletionRequested = true }, onClick = { opened = true })
            }
        }
        compose.waitUntil(15_000) {
            compose.onAllNodesWithText("Gesture playlist").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Gesture playlist").performTouchInput {
            if (longPress) longClick() else click()
        }
        compose.runOnIdle {
            assertEquals(longPress, deletionRequested)
            assertEquals(!longPress, opened)
        }
    }

    @Test fun longPressRequestsDeletionWithoutOpening() = verifyGesture(true)
    @Test fun normalTapOpensWithoutDeleting() = verifyGesture(false)
}
