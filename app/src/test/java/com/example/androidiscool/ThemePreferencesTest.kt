package com.example.androidiscool

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.example.androidiscool.data.preferences.ThemePreferences
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import org.junit.Assert.*
import org.junit.Test
import java.nio.file.Files

class ThemePreferencesTest {
    @Test fun defaultsToLightAndPreservesBothChoicesAfterReopening() = runBlocking {
        val file = Files.createTempDirectory("theme").resolve("settings.preferences_pb").toFile()
        var job = SupervisorJob()
        fun preferences() = ThemePreferences(PreferenceDataStoreFactory.create(
            scope = CoroutineScope(job + Dispatchers.IO), produceFile = { file }
        ))
        try {
            var repository = preferences()
            assertFalse(repository.isDarkTheme.first())
            repository.setDarkTheme(true)
            job.cancelAndJoin()
            job = SupervisorJob()
            repository = preferences()
            assertTrue(repository.isDarkTheme.first())
            repository.setDarkTheme(false)
            job.cancelAndJoin()
            job = SupervisorJob()
            assertFalse(preferences().isDarkTheme.first())
        } finally {
            job.cancelAndJoin()
            file.delete()
            file.parentFile?.delete()
        }
    }
}
