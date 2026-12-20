package app.photidy

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import app.photidy.core.designsystem.components.PhotidyBackdropHost
import app.photidy.core.designsystem.components.PhotidyBottomBar
import app.photidy.core.designsystem.components.PhotidyTabItem
import app.photidy.core.designsystem.theme.PhotidySpacing
import app.photidy.core.localization.R as LocR
import app.photidy.feature.duplicates.DuplicatesRoute
import app.photidy.feature.favorites.FavoritesRoute
import app.photidy.feature.filters.FiltersRoute
import app.photidy.feature.home.HomeRoute
import app.photidy.feature.insights.InsightsRoute
import app.photidy.feature.organizer.OrganizerRoute
import app.photidy.feature.photodetail.PhotoDetailRoute
import app.photidy.feature.review.ReviewRoute
import app.photidy.feature.search.SearchRoute
import app.photidy.feature.settings.SettingsRoute
import app.photidy.feature.timeline.TimelineRoute

private object Routes {
    const val HOME = "home"
    const val FILTERS = "filters"
    const val ORGANIZER = "organizer"
    const val REVIEW = "review"
    const val FAVORITES = "favorites"
    const val TIMELINE = "timeline"
    const val DUPLICATES = "duplicates"
    const val SEARCH = "search"
    const val INSIGHTS = "insights"
    const val SETTINGS = "settings"
    const val PHOTO_DETAIL = "photo/{photoId}"

    fun photoDetail(photoId: String): String = "photo/$photoId"
}

@Composable
internal fun PhotidyNavHost() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val tabs = listOf(
        PhotidyTabItem(Routes.HOME, stringResource(LocR.string.tab_tidy), Icons.Filled.Home),
        PhotidyTabItem(
            Routes.TIMELINE,
            stringResource(LocR.string.tab_photos),
            Icons.Filled.DateRange,
        ),
        PhotidyTabItem(Routes.SEARCH, stringResource(LocR.string.tab_search), Icons.Filled.Search),
        PhotidyTabItem(
            Routes.FAVORITES,
            stringResource(LocR.string.tab_favorites),
            Icons.Filled.Favorite,
        ),
        PhotidyTabItem(
            Routes.INSIGHTS,
            stringResource(LocR.string.tab_insights),
            Icons.AutoMirrored.Filled.List,
        ),
    )

    PhotidyBackdropHost(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (tabs.any { it.route == currentRoute }) {
                    PhotidyBottomBar(
                        items = tabs,
                        currentRoute = currentRoute,
                        onSelect = { route -> navController.navigateTab(route) },
                        modifier = Modifier
                            .navigationBarsPadding()
                            .padding(
                                start = PhotidySpacing.lg,
                                end = PhotidySpacing.lg,
                                top = PhotidySpacing.xs,
                                bottom = PhotidySpacing.sm,
                            ),
                    )
                }
            },
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = Routes.HOME,
                modifier = Modifier.padding(innerPadding),
                enterTransition = { androidx.compose.animation.EnterTransition.None },
                exitTransition = { androidx.compose.animation.ExitTransition.None },
                popEnterTransition = { androidx.compose.animation.EnterTransition.None },
                popExitTransition = { androidx.compose.animation.ExitTransition.None },
            ) {
                composable(Routes.HOME) {
                    HomeRoute(
                        onStartOrganizer = { navController.navigate(Routes.FILTERS) },
                        onContinueOrganizer = { navController.navigate(Routes.ORGANIZER) },
                        onOpenReview = { navController.navigate(Routes.REVIEW) },
                        onOpenFavorites = { navController.navigate(Routes.FAVORITES) },
                        onOpenTimeline = { navController.navigate(Routes.TIMELINE) },
                        onOpenSearch = { navController.navigate(Routes.SEARCH) },
                        onOpenInsights = { navController.navigate(Routes.INSIGHTS) },
                        onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                    )
                }

                composable(Routes.FILTERS) {
                    FiltersRoute(
                        onBack = { navController.popBackStack() },
                        onSessionStarted = {
                            navController.navigate(Routes.ORGANIZER) {
                                popUpTo(Routes.HOME)
                            }
                        },
                    )
                }

                composable(Routes.ORGANIZER) {
                    OrganizerRoute(
                        onBack = {
                            navController.popBackStack(Routes.HOME, inclusive = false)
                        },
                        onOpenReview = { navController.navigate(Routes.REVIEW) },
                        onOpenPhoto = { photoId ->
                            navController.navigate(Routes.photoDetail(photoId))
                        },
                        onChoosePhotos = { navController.navigate(Routes.FILTERS) },
                    )
                }

                composable(Routes.REVIEW) {
                    ReviewRoute(
                        onBack = { navController.popBackStack() },
                        onOpenPhoto = { photoId ->
                            navController.navigate(Routes.photoDetail(photoId))
                        },
                        onStartTidying = { navController.navigate(Routes.FILTERS) },
                    )
                }

                composable(Routes.FAVORITES) {
                    FavoritesRoute(
                        onBack = null,
                        onOpenPhoto = { photoId ->
                            navController.navigate(Routes.photoDetail(photoId))
                        },
                        onSessionStarted = {
                            navController.navigate(Routes.ORGANIZER) {
                                popUpTo(Routes.HOME)
                            }
                        },
                    )
                }

                composable(Routes.TIMELINE) {
                    TimelineRoute(
                        onBack = null,
                        onOpenPhoto = { photoId ->
                            navController.navigate(Routes.photoDetail(photoId))
                        },
                    )
                }

                composable(Routes.DUPLICATES) {
                    DuplicatesRoute(onBack = { navController.popBackStack() })
                }

                composable(Routes.SEARCH) {
                    SearchRoute(
                        onBack = null,
                        onOpenPhoto = { photoId ->
                            navController.navigate(Routes.photoDetail(photoId))
                        },
                    )
                }

                composable(Routes.INSIGHTS) {
                    InsightsRoute(
                        onBack = null,
                        onOpenDuplicates = { navController.navigate(Routes.DUPLICATES) },
                    )
                }

                composable(Routes.SETTINGS) {
                    SettingsRoute(
                        appVersion = BuildConfig.VERSION_NAME,
                        onBack = { navController.popBackStack() },
                    )
                }

                composable(
                    route = Routes.PHOTO_DETAIL,
                    arguments = listOf(
                        navArgument("photoId") { type = NavType.StringType },
                    ),
                ) {
                    PhotoDetailRoute(onBack = { navController.popBackStack() })
                }
            }
        }
    }
}

/** Switches tabs without stacking them; each tab keeps its own scroll position. */
private fun NavHostController.navigateTab(route: String) {
    navigate(route) {
        popUpTo(Routes.HOME) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
