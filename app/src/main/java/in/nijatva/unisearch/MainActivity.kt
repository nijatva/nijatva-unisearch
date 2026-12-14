package `in`.nijatva.unisearch

import android.os.Bundle
import `in`.nijatva.unisearch.data.UnisearchPreferencesRepository
import `in`.nijatva.unisearch.ui.screens.SetupScreen
import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import `in`.nijatva.unisearch.ui.screens.AppSettingsScreen
import `in`.nijatva.unisearch.ui.screens.AppearanceScreen
import `in`.nijatva.unisearch.ui.screens.AppsSettingsScreen
import `in`.nijatva.unisearch.ui.screens.ContactSearchScreen
import `in`.nijatva.unisearch.ui.screens.ExcludedAppsScreen
import `in`.nijatva.unisearch.ui.screens.FeedbackScreen
import `in`.nijatva.unisearch.ui.screens.FileSearchScreen
import `in`.nijatva.unisearch.ui.screens.LaunchIntegrationScreen
import `in`.nijatva.unisearch.ui.screens.QuickSearchAppsScreen
import `in`.nijatva.unisearch.ui.screens.SearchEngineScreen
import `in`.nijatva.unisearch.ui.screens.SearchHistoryScreen
import `in`.nijatva.unisearch.ui.screens.SearchResultsScreen
import `in`.nijatva.unisearch.ui.screens.AppShortcutsScreen
import `in`.nijatva.unisearch.ui.screens.ShortcutsScreen
import `in`.nijatva.unisearch.ui.screens.UniversalSearchHomeScreen
import `in`.nijatva.unisearch.ui.screens.WebSearchScreen
import `in`.nijatva.unisearch.ui.screens.WidgetOptionsScreen
import `in`.nijatva.unisearch.ui.theme.NijatvaUnisearchTheme
import `in`.nijatva.unisearch.viewmodel.UnisearchViewModel

object Routes {
    const val SEARCH_HOME = "search_home"
    const val APP_SETTINGS = "app_settings"
    const val APPEARANCE = "appearance"
    const val SEARCH_RESULTS = "search_results"
    const val SEARCH_ENGINE = "search_engine"
    const val QUICK_SEARCH_APPS = "quick_search_apps"
    const val WIDGET_OPTIONS = "widget_options"
    const val LAUNCH_INTEGRATION = "launch_integration"
    const val APPS_SETTINGS = "apps_settings"
    const val EXCLUDED_APPS = "excluded_apps"
    const val WEB_SEARCH = "web_search"
    const val CONTACT_SEARCH = "contact_search"
    const val FILE_SEARCH = "file_search"
    const val SEARCH_HISTORY = "search_history"
    const val FEEDBACK = "feedback"
<<<<<<< ours
<<<<<<< ours
    const val SHORTCUTS = "shortcuts"
    const val APP_SHORTCUTS = "app_shortcuts"
=======
>>>>>>> theirs
=======
    const val SHORTCUTS = "shortcuts"
    const val APP_SHORTCUTS = "app_shortcuts"
>>>>>>> theirs
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.BLACK),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.BLACK)
        )
        super.onCreate(savedInstanceState)

        setContent {
            val viewModel: UnisearchViewModel = viewModel()
            val state by viewModel.uiState.collectAsState()

            NijatvaUnisearchTheme(
                themeMode = state.appThemeMode,
                seasonalTheme = state.seasonalTheme,
            ) {

                val permissionLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.RequestMultiplePermissions()
                ) { }

                if (!state.setupDone) {
                    SetupScreen(
                        onFinish = {
                            viewModel.setPreference(
                                UnisearchPreferencesRepository.Keys.SETUP_DONE, true
                            )
                        },
                        onRequestContacts = {
                            permissionLauncher.launch(
                                arrayOf(Manifest.permission.READ_CONTACTS)
                            )
                        },
                        onRequestFiles = {
                            // Android 11+ needs All files access for a real file search; the
                            // media permissions alone only cover the photo and audio libraries.
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R &&
                                !Environment.isExternalStorageManager()
                            ) {
                                runCatching {
                                    startActivity(
                                        Intent(
                                            Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                                            Uri.parse("package:$packageName")
                                        )
                                    )
                                }
                            }
                            val media = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                arrayOf(
                                    Manifest.permission.READ_MEDIA_IMAGES,
                                    Manifest.permission.READ_MEDIA_AUDIO,
                                )
                            } else {
                                arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
                            }
                            permissionLauncher.launch(media + Manifest.permission.READ_CALENDAR)
                        }
                    )
                } else {
                val navController = rememberNavController()

                NavHost(
                    navController = navController,
                    startDestination = Routes.SEARCH_HOME,
                    enterTransition = { slideInHorizontally { it } },
                    exitTransition = { slideOutHorizontally { -it / 3 } },
                    popEnterTransition = { slideInHorizontally { -it / 3 } },
                    popExitTransition = { slideOutHorizontally { it } }
                ) {
                    composable(Routes.SEARCH_HOME) {
                        UniversalSearchHomeScreen(
                            viewModel = viewModel,
                            onOpenSettings = { navController.navigate(Routes.APP_SETTINGS) }
                        )
                    }
                    composable(Routes.APP_SETTINGS) {
                        AppSettingsScreen(
                            viewModel = viewModel,
                            onBack = {
                                if (!navController.popBackStack()) {
                                    navController.navigate(Routes.SEARCH_HOME)
                                }
                            },
                            onNavigateToAppearance = { navController.navigate(Routes.APPEARANCE) },
                            onNavigateToSearchResults = { navController.navigate(Routes.SEARCH_RESULTS) },
                            onNavigateToSearchEngine = { navController.navigate(Routes.SEARCH_ENGINE) },
                            onNavigateToWidgetOptions = { navController.navigate(Routes.WIDGET_OPTIONS) },
                            onNavigateToLaunchIntegration = { navController.navigate(Routes.LAUNCH_INTEGRATION) },
                            onNavigateToFeedback = { navController.navigate(Routes.FEEDBACK) }
                        )
                    }
                    composable(Routes.APPEARANCE) {
                        AppearanceScreen(
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() },
                            onNavigateToSearchEngine = { navController.navigate(Routes.SEARCH_ENGINE) }
                        )
                    }
                    composable(Routes.SEARCH_RESULTS) {
                        SearchResultsScreen(
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() },
                            onNavigateToApps = { navController.navigate(Routes.APPS_SETTINGS) },
                            onNavigateToWebSearch = { navController.navigate(Routes.WEB_SEARCH) },
                            onNavigateToContacts = { navController.navigate(Routes.CONTACT_SEARCH) },
                            onNavigateToFiles = { navController.navigate(Routes.FILE_SEARCH) },
                            onNavigateToShortcuts = { navController.navigate(Routes.SHORTCUTS) }
                        )
                    }
                    composable(Routes.SEARCH_ENGINE) {
                        SearchEngineScreen(
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() },
                            onNavigateToQuickSearchApps = { navController.navigate(Routes.QUICK_SEARCH_APPS) }
                        )
                    }
                    composable(Routes.QUICK_SEARCH_APPS) {
                        QuickSearchAppsScreen(
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable(Routes.WIDGET_OPTIONS) {
                        WidgetOptionsScreen(
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable(Routes.LAUNCH_INTEGRATION) {
                        LaunchIntegrationScreen(
                            onBack = { navController.popBackStack() },
                            onNavigateToWidgetOptions = { navController.navigate(Routes.WIDGET_OPTIONS) }
                        )
                    }
                    composable(Routes.APPS_SETTINGS) {
                        AppsSettingsScreen(
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() },
                            onNavigateToExcludedApps = { navController.navigate(Routes.EXCLUDED_APPS) }
                        )
                    }
                    composable(Routes.EXCLUDED_APPS) {
                        ExcludedAppsScreen(
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable(Routes.WEB_SEARCH) {
                        WebSearchScreen(
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() },
                            onNavigateToHistory = { navController.navigate(Routes.SEARCH_HISTORY) }
                        )
                    }
                    composable(Routes.CONTACT_SEARCH) {
                        ContactSearchScreen(
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable(Routes.FILE_SEARCH) {
                        FileSearchScreen(
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable(Routes.SEARCH_HISTORY) {
                        SearchHistoryScreen(
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable(Routes.FEEDBACK) {
                        FeedbackScreen(
                            onBack = { navController.popBackStack() }
                        )
                    }
<<<<<<< ours
<<<<<<< ours
=======
>>>>>>> theirs
                    composable(Routes.SHORTCUTS) {
                        ShortcutsScreen(
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() },
                            onNavigateToAppShortcuts = { navController.navigate(Routes.APP_SHORTCUTS) }
                        )
                    }
                    composable(Routes.APP_SHORTCUTS) {
                        AppShortcutsScreen(
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }
<<<<<<< ours
=======
>>>>>>> theirs
=======
>>>>>>> theirs
                }
                }
            }
        }
    }
}
