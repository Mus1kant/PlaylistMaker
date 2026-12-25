package com.example.androidiscool

import android.graphics.Bitmap
import android.net.Uri
import android.content.ContentValues
import android.provider.MediaStore
import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.example.androidiscool.data.database.AppDatabase
import com.example.androidiscool.data.repository.PlaylistsRepositoryImpl
import com.example.androidiscool.data.storage.PlaylistCoverStorage
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import java.io.File

class PlaylistCoverPersistenceTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test fun coverCopyAndUriSurviveReopeningWithoutOriginalImage() = runBlocking {
        val source = requireNotNull(context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, "cover-test-${System.nanoTime()}.png")
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/PlaylistMakerTests")
            }))
        val bitmap = Bitmap.createBitmap(32, 32, Bitmap.Config.ARGB_8888)
        bitmap.eraseColor(android.graphics.Color.BLUE)
        requireNotNull(context.contentResolver.openOutputStream(source)).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        bitmap.recycle()
        val storage = PlaylistCoverStorage(context)
        val uri = storage.importImage(source)
        val name = "cover-persistence-test.db"
        context.deleteDatabase(name)
        var db = Room.databaseBuilder(context, AppDatabase::class.java, name).build()
        var sourceDeleted = false
        try {
            PlaylistsRepositoryImpl(db).addNewPlaylist("With cover", "Description", uri)
            context.contentResolver.delete(source, null, null)
            sourceDeleted = true
            db.close()
            db = Room.databaseBuilder(context, AppDatabase::class.java, name).build()
            val saved = PlaylistsRepositoryImpl(db).playlists.first().single()
            assertEquals(uri, saved.coverImageUri)
            val copy = File(requireNotNull(Uri.parse(uri).path))
            assertTrue(copy.isFile && copy.length() > 0)
            assertNotNull(android.graphics.BitmapFactory.decodeFile(copy.path))
        } finally {
            db.close()
            context.deleteDatabase(name)
            storage.deleteDraft(uri)
            if (!sourceDeleted) context.contentResolver.delete(source, null, null)
        }
    }

    @Test fun draftCleanupCannotDeleteFilesOutsideCoverDirectory() {
        val outside = File(context.cacheDir, "must-keep.txt")
        outside.writeText("keep")
        try {
            PlaylistCoverStorage(context).deleteDraft(Uri.fromFile(outside).toString())
            assertTrue(outside.exists())
        } finally { outside.delete() }
    }
}
