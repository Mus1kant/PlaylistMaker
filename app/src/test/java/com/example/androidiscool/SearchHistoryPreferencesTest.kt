package com.example.androidiscool

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.example.androidiscool.data.preferences.SearchHistoryPreferences
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import org.junit.Assert.*
import org.junit.Test
import java.nio.file.Files

class SearchHistoryPreferencesTest {
    @Test fun historyKeepsTenRecentUniqueQueriesAndSurvivesReopening() = runBlocking {
        val file = Files.createTempDirectory("search-history").resolve("history.preferences_pb").toFile()
        var job = SupervisorJob()
        var scope = CoroutineScope(job + Dispatchers.IO)
        var store = PreferenceDataStoreFactory.create(scope = scope, produceFile = { file })
        var preferences = SearchHistoryPreferences(store, scope)
        try {
            // Await the actual write rather than racing Flow subscription cancellation.
            for (i in 0..11) {
                preferences.addEntry("query$i")?.join()
                assertEquals("query$i", preferences.getEntries().first())
            }
            preferences.addEntry("query5")?.join()
            val entries = preferences.getEntries()
            assertEquals(10, entries.size)
            assertEquals(1, entries.count { it == "query5" })
            assertEquals("query11", entries[1])
            preferences.addEntry("AC/DC, музыка + ?")?.join()
            val expected = preferences.getEntries()
            assertEquals("AC/DC, музыка + ?", expected.first())
            job.cancelAndJoin()
            job = SupervisorJob()
            scope = CoroutineScope(job + Dispatchers.IO)
            store = PreferenceDataStoreFactory.create(scope = scope, produceFile = { file })
            preferences = SearchHistoryPreferences(store, scope)
            assertEquals(expected, preferences.getEntries())
        } finally {
            job.cancelAndJoin()
            file.delete()
            file.parentFile?.delete()
        }
    }
}
