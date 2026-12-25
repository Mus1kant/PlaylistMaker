package com.example.androidiscool.data.di

import android.content.Context
import androidx.room.Room
import androidx.datastore.preferences.preferencesDataStore
import com.example.androidiscool.data.database.AppDatabase
import com.example.androidiscool.data.preferences.SearchHistoryPreferences
import com.example.androidiscool.data.preferences.ThemePreferences
import com.example.androidiscool.data.storage.PlaylistCoverStorage
import com.example.androidiscool.domain.api.ThemeRepository
import com.example.androidiscool.data.NetworkClient
import com.example.androidiscool.data.network.ItunesNetworkClient
import com.example.androidiscool.data.network.ItunesApi
import com.example.androidiscool.data.repository.PlaylistsRepositoryImpl
import com.example.androidiscool.data.repository.SearchHistoryRepositoryImpl
import com.example.androidiscool.data.repository.TracksRepositoryImpl
import com.example.androidiscool.domain.api.PlaylistsRepository
import com.example.androidiscool.domain.api.SearchHistoryRepository
import com.example.androidiscool.domain.api.TracksRepository
import org.koin.dsl.module
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

private val Context.searchHistoryDataStore by preferencesDataStore(name = "search_history")
private val Context.settingsDataStore by preferencesDataStore(name = "settings")

val repositoryModule = module {
    single {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
    }
    single<ItunesApi> {
        Retrofit.Builder()
            .baseUrl("https://itunes.apple.com/")
            .client(get())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ItunesApi::class.java)
    }
    single<NetworkClient> { ItunesNetworkClient(get()) }
    single {
        Room.databaseBuilder(get<Context>(), AppDatabase::class.java, "playlist_maker.db")
            .addMigrations(AppDatabase.MIGRATION_1_2).build()
    }
    single { PlaylistCoverStorage(get()) }
    single { SearchHistoryPreferences(get<Context>().searchHistoryDataStore) }
    single<ThemeRepository> { ThemePreferences(get<Context>().settingsDataStore) }
    single<TracksRepository> { TracksRepositoryImpl(get(), get()) }
    single<PlaylistsRepository> { PlaylistsRepositoryImpl(get()) }
    single<SearchHistoryRepository> { SearchHistoryRepositoryImpl(get()) }
}
