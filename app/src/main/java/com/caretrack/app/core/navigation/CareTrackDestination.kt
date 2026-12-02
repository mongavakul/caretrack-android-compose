package com.caretrack.app.core.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.DirectionsWalk
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MonitorHeart
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.ui.graphics.vector.ImageVector
import com.caretrack.app.domain.model.MetricType

enum class TopLevelDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME(
        route = "home",
        label = "Home",
        selectedIcon = Icons.Rounded.Home,
        unselectedIcon = Icons.Outlined.Home
    ),
    METRICS(
        route = "metrics",
        label = "Metrics",
        selectedIcon = Icons.Rounded.MonitorHeart,
        unselectedIcon = Icons.Outlined.MonitorHeart
    ),
    ACTIVITY(
        route = "activity",
        label = "Activity",
        selectedIcon = Icons.AutoMirrored.Rounded.DirectionsWalk,
        unselectedIcon = Icons.AutoMirrored.Outlined.DirectionsWalk
    ),
    REMINDERS(
        route = "reminders",
        label = "Reminders",
        selectedIcon = Icons.Rounded.Notifications,
        unselectedIcon = Icons.Outlined.Notifications
    ),
    PROFILE(
        route = "profile",
        label = "Profile",
        selectedIcon = Icons.Rounded.Person,
        unselectedIcon = Icons.Outlined.Person
    )
}

object CareTrackRoutes {
    const val ARG_METRIC_TYPE = "metricType"
    const val ARG_READING_ID = "readingId"

    const val METRIC_DETAIL = "metric_detail/{$ARG_METRIC_TYPE}"
    const val READING_EDITOR =
        "reading_editor?$ARG_READING_ID={$ARG_READING_ID}&$ARG_METRIC_TYPE={$ARG_METRIC_TYPE}"

    fun metricDetail(metricType: MetricType): String = "metric_detail/${metricType.name}"

    fun readingEditor(
        readingId: Long? = null,
        metricType: MetricType = MetricType.HEART_RATE
    ): String {
        val idArg = readingId ?: -1L
        return "reading_editor?$ARG_READING_ID=$idArg&$ARG_METRIC_TYPE=${metricType.name}"
    }
}
