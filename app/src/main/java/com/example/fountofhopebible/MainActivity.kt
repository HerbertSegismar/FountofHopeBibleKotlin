package com.example.fountofhopebible

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.fountofhopebible.data.BibleRepository
import com.example.fountofhopebible.data.BookmarksRepository
import com.example.fountofhopebible.data.HighlightsRepository
import com.example.fountofhopebible.data.SettingsRepository
import com.example.fountofhopebible.ui.screens.BookmarksScreen
import com.example.fountofhopebible.ui.screens.HomeScreen
import com.example.fountofhopebible.ui.screens.ReaderScreen
import com.example.fountofhopebible.ui.screens.SearchScreen
import com.example.fountofhopebible.ui.screens.SettingsScreen
import com.example.fountofhopebible.ui.theme.AppTheme
import com.example.fountofhopebible.ui.theme.FountOfHopeBibleTheme
import com.example.fountofhopebible.ui.viewmodels.SettingsViewModel
import com.example.fountofhopebible.ui.viewmodels.ViewModelFactory
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private var isLoading = true

    @SuppressLint("RestrictedApi")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        lifecycleScope.launch {
            delay(2000) // Simulate font loading and other setup
            isLoading = false
        }

        installSplashScreen().setKeepOnScreenCondition {
            isLoading
        }

        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val bibleRepository = remember { BibleRepository(context, "esv.sqlite3") }
            val settingsRepository = remember { SettingsRepository(context) }
            val bookmarksRepository = remember { BookmarksRepository(context) }
            val highlightsRepository = remember { HighlightsRepository(context) }

            val viewModelFactory = remember {
                ViewModelFactory(
                    context = context,
                    bibleRepository = bibleRepository,
                    settingsRepository = settingsRepository,
                    bookmarksRepository = bookmarksRepository,
                    highlightsRepository = highlightsRepository
                )
            }

            val settingsViewModel: SettingsViewModel = viewModel(factory = viewModelFactory)
            val theme by settingsViewModel.theme.collectAsState()
            val useDarkTheme = when (theme) {
                AppTheme.LIGHT -> false
                AppTheme.DARK -> true
            }

            FountOfHopeBibleTheme(darkTheme = useDarkTheme, settingsViewModel = settingsViewModel) {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    BibleApp(modifier = Modifier.padding(innerPadding), viewModelFactory = viewModelFactory)
                }
            }
        }
    }
}

@Composable
fun BibleApp(modifier: Modifier = Modifier, viewModelFactory: ViewModelFactory) {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = "home",
        modifier = modifier
    ) {
        composable("home") { HomeScreen(navController, homeViewModel = viewModel(factory = viewModelFactory)) }
        composable(
            "reader/{bookId}/{chapter}/{bookName}/{verse}",
            arguments = listOf(
                navArgument("bookId") { type = NavType.IntType },
                navArgument("chapter") { type = NavType.IntType },
                navArgument("bookName") { type = NavType.StringType },
                navArgument("verse") {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) { backStackEntry ->
            ReaderScreen(
                navController = navController,
                readerViewModel = viewModel(factory = viewModelFactory),
                enhancedModalViewModel = viewModel(factory = viewModelFactory),
                settingsViewModel = TODO(),
                verse = TODO()
            )
        }
        composable("search") { SearchScreen(navController = navController, searchViewModel = viewModel(factory = viewModelFactory)) }
        composable("bookmarks") { BookmarksScreen(navController = navController, bookmarksViewModel = viewModel(factory = viewModelFactory)) }
        composable("settings") {
            SettingsScreen(
                settingsViewModel = viewModel(factory = viewModelFactory),
                mainViewModel = viewModel(factory = viewModelFactory)
            )
        }
    }
}
