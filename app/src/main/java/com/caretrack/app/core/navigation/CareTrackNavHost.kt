package com.caretrack.app.core.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.caretrack.app.domain.model.MetricType
import com.caretrack.app.feature.activity.ActivityRoute
import com.caretrack.app.feature.dashboard.DashboardRoute
import com.caretrack.app.feature.metrics.MetricDetailRoute
import com.caretrack.app.feature.metrics.MetricsOverviewRoute
import com.caretrack.app.feature.profile.ProfileRoute
import com.caretrack.app.feature.readings.AddEditReadingRoute
import com.caretrack.app.feature.reminders.RemindersRoute

@Composable
fun CareTrackNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    fun navigateTopLevel(destination: TopLevelDestination) {
        navController.navigate(destination.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    NavHost(
        navController = navController,
        startDestination = TopLevelDestination.HOME.route,
        modifier = modifier,
        enterTransition = { fadeIn() },
        exitTransition = { fadeOut() }
    ) {
        composable(TopLevelDestination.HOME.route) {
            DashboardRoute(
                onMetricClick = { metricType ->
                    navController.navigate(CareTrackRoutes.metricDetail(metricType))
                },
                onAddReadingClick = {
                    navController.navigate(CareTrackRoutes.readingEditor())
                },
                onEditReadingClick = { reading ->
                    navController.navigate(
                        CareTrackRoutes.readingEditor(
                            readingId = reading.id,
                            metricType = reading.metricType
                        )
                    )
                },
                onActivityClick = { navigateTopLevel(TopLevelDestination.ACTIVITY) },
                onRemindersClick = { navigateTopLevel(TopLevelDestination.REMINDERS) },
                onProfileClick = { navigateTopLevel(TopLevelDestination.PROFILE) }
            )
        }

        composable(TopLevelDestination.METRICS.route) {
            MetricsOverviewRoute(
                onMetricClick = { metricType ->
                    navController.navigate(CareTrackRoutes.metricDetail(metricType))
                },
                onAddReadingClick = {
                    navController.navigate(CareTrackRoutes.readingEditor())
                }
            )
        }

        composable(TopLevelDestination.ACTIVITY.route) {
            ActivityRoute()
        }

        composable(TopLevelDestination.REMINDERS.route) {
            RemindersRoute()
        }

        composable(TopLevelDestination.PROFILE.route) {
            ProfileRoute()
        }

        composable(
            route = CareTrackRoutes.METRIC_DETAIL,
            arguments = listOf(
                navArgument(CareTrackRoutes.ARG_METRIC_TYPE) {
                    type = NavType.StringType
                }
            )
        ) {
            MetricDetailRoute(
                onBackClick = { navController.popBackStack() },
                onAddReadingClick = { metricType ->
                    navController.navigate(
                        CareTrackRoutes.readingEditor(metricType = metricType)
                    )
                },
                onEditReadingClick = { reading ->
                    navController.navigate(
                        CareTrackRoutes.readingEditor(
                            readingId = reading.id,
                            metricType = reading.metricType
                        )
                    )
                }
            )
        }

        composable(
            route = CareTrackRoutes.READING_EDITOR,
            arguments = listOf(
                navArgument(CareTrackRoutes.ARG_READING_ID) {
                    type = NavType.LongType
                    defaultValue = -1L
                },
                navArgument(CareTrackRoutes.ARG_METRIC_TYPE) {
                    type = NavType.StringType
                    defaultValue = MetricType.HEART_RATE.name
                }
            )
        ) {
            AddEditReadingRoute(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
