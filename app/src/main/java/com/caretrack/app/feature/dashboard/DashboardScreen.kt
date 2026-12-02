package com.caretrack.app.feature.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.caretrack.app.core.common.DateTimeUtils
import com.caretrack.app.core.designsystem.component.CareTrackCard
import com.caretrack.app.core.designsystem.component.EmptyStateView
import com.caretrack.app.core.designsystem.component.ErrorStateView
import com.caretrack.app.core.designsystem.component.LoadingStateView
import com.caretrack.app.core.designsystem.component.StatusBadge
import com.caretrack.app.core.designsystem.component.accentColor
import com.caretrack.app.core.designsystem.component.containerColor
import com.caretrack.app.core.designsystem.component.icon
import com.caretrack.app.core.designsystem.component.toStatusTone
import com.caretrack.app.core.designsystem.theme.CareTrackSpacing
import com.caretrack.app.domain.model.ActivityRecord
import com.caretrack.app.domain.model.HealthReading
import com.caretrack.app.domain.model.MetricSnapshot
import com.caretrack.app.domain.model.MetricType
import java.text.NumberFormat
import java.util.Locale

@Composable
fun DashboardRoute(
    onMetricClick: (MetricType) -> Unit,
    onAddReadingClick: () -> Unit,
    onEditReadingClick: (HealthReading) -> Unit,
    onActivityClick: () -> Unit,
    onRemindersClick: () -> Unit,
    onProfileClick: () -> Unit,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    DashboardScreen(
        uiState = uiState,
        onRetry = viewModel::observeDashboard,
        onMetricClick = onMetricClick,
        onAddReadingClick = onAddReadingClick,
        onEditReadingClick = onEditReadingClick,
        onActivityClick = onActivityClick,
        onRemindersClick = onRemindersClick,
        onProfileClick = onProfileClick
    )
}

@Composable
fun DashboardScreen(
    uiState: DashboardUiState,
    onRetry: () -> Unit,
    onMetricClick: (MetricType) -> Unit,
    onAddReadingClick: () -> Unit,
    onEditReadingClick: (HealthReading) -> Unit,
    onActivityClick: () -> Unit,
    onRemindersClick: () -> Unit,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    when (uiState) {
        is DashboardUiState.Loading -> LoadingStateView(modifier = modifier)
        is DashboardUiState.Error -> ErrorStateView(
            message = uiState.message,
            onRetry = onRetry,
            modifier = modifier
        )
        is DashboardUiState.Success -> {
            DashboardContent(
                state = uiState,
                onMetricClick = onMetricClick,
                onAddReadingClick = onAddReadingClick,
                onEditReadingClick = onEditReadingClick,
                onActivityClick = onActivityClick,
                onRemindersClick = onRemindersClick,
                onProfileClick = onProfileClick,
                modifier = modifier
            )
        }
    }
}

@Composable
private fun DashboardContent(
    state: DashboardUiState.Success,
    onMetricClick: (MetricType) -> Unit,
    onAddReadingClick: () -> Unit,
    onEditReadingClick: (HealthReading) -> Unit,
    onActivityClick: () -> Unit,
    onRemindersClick: () -> Unit,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("dashboard_list"),
        contentPadding = PaddingValues(
            start = CareTrackSpacing.md,
            end = CareTrackSpacing.md,
            top = CareTrackSpacing.md,
            bottom = CareTrackSpacing.xl
        ),
        verticalArrangement = Arrangement.spacedBy(CareTrackSpacing.md)
    ) {
        item {
            DashboardHeader(
                greeting = state.greeting,
                firstName = state.userProfile.firstName,
                currentDate = state.currentDate,
                initials = state.userProfile.initials,
                onProfileClick = onProfileClick
            )
        }

        item {
            HealthSummaryBanner(
                statusLabel = state.overallStatusLabel,
                statusBadgeText = state.overallStatus.label,
                statusTone = state.overallStatus.toStatusTone(),
                upcomingRemindersCount = state.upcomingRemindersCount,
                onRemindersClick = onRemindersClick
            )
        }

        item {
            QuickActionsRow(
                onAddReadingClick = onAddReadingClick,
                onRemindersClick = onRemindersClick,
                onActivityClick = onActivityClick
            )
        }

        item {
            SectionHeader(title = "Vitals Overview")
        }

        item {
            MetricSnapshotsGrid(
                snapshots = state.metricSnapshots,
                onMetricClick = onMetricClick
            )
        }

        item {
            WeeklyActivitySummaryCard(
                todayActivity = state.todayActivity,
                weeklyActivity = state.weeklyActivity,
                onClick = onActivityClick
            )
        }

        item {
            SectionHeader(
                title = "Recent Readings",
                actionLabel = "Log New",
                onActionClick = onAddReadingClick
            )
        }

        if (state.recentReadings.isEmpty()) {
            item {
                EmptyStateView(
                    icon = Icons.Rounded.Add,
                    title = "No health readings yet",
                    description = "Log your first sample vitals measurement to populate your timeline.",
                    actionLabel = "Add Reading",
                    onActionClick = onAddReadingClick
                )
            }
        } else {
            items(
                items = state.recentReadings,
                key = { it.id }
            ) { reading ->
                RecentReadingRow(
                    reading = reading,
                    onClick = { onEditReadingClick(reading) }
                )
            }
        }
    }
}

@Composable
private fun DashboardHeader(
    greeting: String,
    firstName: String,
    currentDate: String,
    initials: String,
    onProfileClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = currentDate,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "$greeting, $firstName",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.tertiary
                        )
                    )
                )
                .clickable(onClick = onProfileClick)
                .testTag("dashboard_avatar"),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = initials,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onPrimary
            )
        }
    }
}

@Composable
private fun HealthSummaryBanner(
    statusLabel: String,
    statusBadgeText: String,
    statusTone: com.caretrack.app.core.designsystem.component.StatusTone,
    upcomingRemindersCount: Int,
    onRemindersClick: () -> Unit
) {
    CareTrackCard(
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Health Summary",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            StatusBadge(label = statusBadgeText, tone = statusTone)
        }
        Spacer(modifier = Modifier.height(CareTrackSpacing.xs))
        Text(
            text = statusLabel,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(CareTrackSpacing.sm))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "Sample wellness log • Not medical advice",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (upcomingRemindersCount > 0) {
                TextButton(
                    onClick = onRemindersClick,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "$upcomingRemindersCount due",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickActionsRow(
    onAddReadingClick: () -> Unit,
    onRemindersClick: () -> Unit,
    onActivityClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(CareTrackSpacing.xs)
    ) {
        QuickActionPill(
            icon = Icons.Rounded.Add,
            label = "Log Reading",
            onClick = onAddReadingClick,
            modifier = Modifier
                .weight(1f)
                .testTag("quick_action_log")
        )
        QuickActionPill(
            icon = Icons.Rounded.NotificationsActive,
            label = "Reminders",
            onClick = onRemindersClick,
            modifier = Modifier.weight(1f)
        )
        QuickActionPill(
            icon = Icons.AutoMirrored.Rounded.DirectionsWalk,
            label = "Activity",
            onClick = onActivityClick,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun QuickActionPill(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    FilledTonalButton(
        onClick = onClick,
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun MetricSnapshotsGrid(
    snapshots: List<MetricSnapshot>,
    onMetricClick: (MetricType) -> Unit
) {
    val rows = snapshots.chunked(2)
    Column(verticalArrangement = Arrangement.spacedBy(CareTrackSpacing.sm)) {
        rows.forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(CareTrackSpacing.sm)
            ) {
                pair.forEach { snapshot ->
                    DashboardMetricCard(
                        snapshot = snapshot,
                        onClick = { onMetricClick(snapshot.metricType) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun DashboardMetricCard(
    snapshot: MetricSnapshot,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val metric = snapshot.metricType
    val accent = metric.accentColor()
    val container = metric.containerColor()
    val latest = snapshot.latestReading

    CareTrackCard(
        onClick = onClick,
        modifier = modifier.testTag("metric_card_${metric.name}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(container),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = metric.icon(),
                    contentDescription = metric.displayName,
                    tint = accent,
                    modifier = Modifier.size(19.dp)
                )
            }
            snapshot.status?.let { status ->
                StatusBadge(label = status.label, tone = status.toStatusTone())
            }
        }
        Spacer(modifier = Modifier.height(CareTrackSpacing.sm))
        Text(
            text = metric.shortName,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(2.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = latest?.formattedValue(includeUnit = false) ?: "--",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = metric.unit,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 3.dp)
            )
        }
        Spacer(modifier = Modifier.height(CareTrackSpacing.xxs))
        Text(
            text = latest?.let { DateTimeUtils.formatShortDate(it.timestampMillis) } ?: "No data",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun WeeklyActivitySummaryCard(
    todayActivity: ActivityRecord?,
    weeklyActivity: List<ActivityRecord>,
    onClick: () -> Unit
) {
    val formatter = NumberFormat.getIntegerInstance(Locale.getDefault())
    val weeklyAverageSteps = if (weeklyActivity.isNotEmpty()) {
        weeklyActivity.map { it.steps }.average().toInt()
    } else {
        0
    }

    CareTrackCard(onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Weekly Activity",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Mock sensor summary • Avg ${formatter.format(weeklyAverageSteps)} steps/day",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = "Open Activity",
                tint = MaterialTheme.colorScheme.primary
            )
        }

        Spacer(modifier = Modifier.height(CareTrackSpacing.sm))

        if (todayActivity != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = "${formatter.format(todayActivity.steps)} steps today",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${todayActivity.distanceKm} km • ${todayActivity.activeMinutes} min",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.height(CareTrackSpacing.xs))
            LinearProgressIndicator(
                progress = { todayActivity.goalProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                strokeCap = StrokeCap.Round
            )
        } else {
            Text(
                text = "Tap to view daily movement and weekly trends",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun RecentReadingRow(
    reading: HealthReading,
    onClick: () -> Unit
) {
    val metric = reading.metricType
    CareTrackCard(
        onClick = onClick,
        contentPadding = CareTrackSpacing.sm
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(CareTrackSpacing.sm),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(metric.containerColor()),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = metric.icon(),
                        contentDescription = null,
                        tint = metric.accentColor(),
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column {
                    Text(
                        text = metric.displayName,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = DateTimeUtils.formatDateTime(reading.timestampMillis),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = reading.formattedValue(),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (reading.isSampleData) {
                    Text(
                        text = "Sample",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        if (actionLabel != null && onActionClick != null) {
            TextButton(onClick = onActionClick) {
                Text(text = actionLabel)
            }
        }
    }
}
