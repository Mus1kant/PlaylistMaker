package com.example.androidiscool.data.di

import com.example.androidiscool.data.DatabaseMock
import com.example.androidiscool.data.NetworkClient
import com.example.androidiscool.data.network.ItunesNetworkClient
import com.example.androidiscool.data.repository.PlaylistsRepositoryImpl
import com.example.androidiscool.data.repository.SearchHistoryRepositoryImpl
import com.example.androidiscool.data.repository.TracksRepositoryImpl
import com.example.androidiscool.domain.api.PlaylistsRepository
import com.example.androidiscool.domain.api.SearchHistoryRepository
import com.example.androidiscool.domain.api.TracksRepository
import org.koin.dsl.module

val repositoryModule = module {
    single<NetworkClient> { ItunesNetworkClient() }
    single { DatabaseMock() }
    single<TracksRepository> { TracksRepositoryImpl(get(), get()) }
    single<PlaylistsRepository> { PlaylistsRepositoryImpl(get()) }
    single<SearchHistoryRepository> { SearchHistoryRepositoryImpl(get()) }
}
