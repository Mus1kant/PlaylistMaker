package com.example.androidiscool.data.storage

import android.content.Context
import android.net.Uri
import java.io.File
import java.io.IOException
import java.util.UUID

class PlaylistCoverStorage(private val context: Context) {
    private val directory get() = File(context.filesDir, "playlist_covers")

    fun importImage(source: Uri): String {
        val folder = directory
        if (!folder.isDirectory && !folder.mkdirs()) throw IOException("Cannot create cover directory")
        val target = File(folder, "${UUID.randomUUID()}.image")
        try {
            val input = context.contentResolver.openInputStream(source) ?: throw IOException("Image unavailable")
            input.use { from -> target.outputStream().use { to -> from.copyTo(to) } }
            if (target.length() == 0L) throw IOException("Empty image")
            return Uri.fromFile(target).toString()
        } catch (error: Exception) {
            target.delete()
            throw error
        }
    }

    fun deleteDraft(uri: String?) {
        if (uri == null) return
        val parsed = Uri.parse(uri)
        if (parsed.scheme != "file") return
        val file = parsed.path?.let(::File) ?: return
        if (file.canonicalFile.parentFile == directory.canonicalFile) file.delete()
    }
}
