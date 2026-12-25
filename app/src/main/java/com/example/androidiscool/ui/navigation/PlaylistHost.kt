package com.example.androidiscool.ui.navigation

import android.net.Uri
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.example.androidiscool.ui.library.PlaylistScreen
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.androidiscool.SettingsScreen
import com.example.androidiscool.domain.model.Track
import com.example.androidiscool.ui.activity.MainScreen
import com.example.androidiscool.ui.library.FavoritesScreen
import com.example.androidiscool.ui.library.NewPlaylistScreen
import com.example.androidiscool.ui.library.PlaylistsScreen
import com.example.androidiscool.ui.search.DetailsScreen
import com.example.androidiscool.ui.search.SearchScreen
import com.google.gson.Gson

enum class Screen(val route: String) {
    MAIN("main"),
    SEARCH("search"),
    PLAYLISTS("playlists"),
    NEW_PLAYLIST("new_playlist"),
    PLAYLIST("playlist/{playlistId}"),
    FAVORITES("favorites"),
    SETTINGS("settings"),
    DETAILS("details/{trackJson}")
}

@Composable
fun PlaylistHost(
    navController: NavHostController,
    darkTheme: Boolean = false,
    onThemeChange: (Boolean) -> Unit = {}
) {

    val gson = Gson()

    val navigateSearch: () -> Unit = {
        navController.navigate(Screen.SEARCH.route)
    }

    val navigateSettings: () -> Unit = {
        navController.navigate(Screen.SETTINGS.route)
    }

    val navigateBack: () -> Unit = {
        navController.popBackStack()
    }

    NavHost(
        navController = navController,
        startDestination = Screen.MAIN.route
    ) {

        // Главный экран
        composable(Screen.MAIN.route) {
            MainScreen(
                onSearchClick = navigateSearch,
                onPlaylistsClick = { navController.navigate(Screen.PLAYLISTS.route) },
                onFavoritesClick = { navController.navigate(Screen.FAVORITES.route) },
                onSettingsClick = navigateSettings
            )
        }

        // Экран поиска
        composable(Screen.SEARCH.route) {
            SearchScreen(
                navigateToDetailScreen = { track ->
                    val trackJson = gson.toJson(track)

                    navController.navigate(
                        "details/${Uri.encode(trackJson)}"
                    )
                },

                navigateBack = navigateBack
            )
        }

        // Экран деталей трека
        composable(Screen.DETAILS.route) { backStackEntry ->

            val trackJson = backStackEntry.arguments
                ?.getString("trackJson")

            if (trackJson != null) {

                val track = gson.fromJson(
                    trackJson,
                    Track::class.java
                )

                DetailsScreen(
                    track = track,
                    navigateBack = navigateBack
                )
            }
        }

        composable(Screen.PLAYLISTS.route) {
            PlaylistsScreen(
                navigateBack = navigateBack,
                navigateToNewPlaylist = { navController.navigate(Screen.NEW_PLAYLIST.route) },
                navigateToPlaylist = { id -> navController.navigate("playlist/$id") }
            )
        }

        composable(
            route = Screen.PLAYLIST.route,
            arguments = listOf(navArgument("playlistId") { type = NavType.LongType })
        ) { entry ->
            PlaylistScreen(
                playlistId = requireNotNull(entry.arguments).getLong("playlistId"),
                navigateBack = navigateBack,
                onTrackClick = { track ->
                    navController.navigate("details/${Uri.encode(gson.toJson(track))}")
                }
            )
        }

        composable(Screen.NEW_PLAYLIST.route) {
            NewPlaylistScreen(navigateBack = navigateBack)
        }

        composable(Screen.FAVORITES.route) {
            FavoritesScreen(navigateBack = navigateBack, onTrackClick = { track ->
                navController.navigate("details/${Uri.encode(gson.toJson(track))}")
            })
        }

        // Экран настроек
        composable(Screen.SETTINGS.route) {
            SettingsScreen(
                onBackClick = navigateBack,
                darkThemeEnabled = darkTheme,
                onThemeChange = onThemeChange
            )
        }
    }
}
