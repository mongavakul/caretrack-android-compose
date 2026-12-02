package com.caretrack.app.feature.activity

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.caretrack.app.core.common.DateTimeUtils
import com.caretrack.app.core.designsystem.component.BarChartEntry
import com.caretrack.app.core.designsystem.component.CareTrackCard
import com.caretrack.app.core.designsystem.component.EmptyStateView
import com.caretrack.app.core.designsystem.component.ErrorStateView
import com.caretrack.app.core.designsystem.component.LoadingStateView
import com.caretrack.app.core.designsystem.component.WeeklyBarChart
import com.caretrack.app.core.designsystem.theme.CareTrackSpacing
import com.caretrack.app.domain.model.ActivityRecord
import java.text.NumberFormat
import java.time.LocalDate
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun ActivityRoute(
    viewModel: ActivityViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ActivityScreen(
        uiState = uiState,
        onRetry = viewModel::observeActivity,
        onSelectDay = viewModel::selectDay
    )
}

@Composable
fun ActivityScreen(
    uiState: ActivityUiState,
    onRetry: () -> Unit,
    onSelectDay: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    when {
        uiState.isLoading -> LoadingStateView(modifier = modifier)
        uiState.errorMessage != null -> ErrorStateView(
            message = uiState.errorMessage,
            onRetry = onRetry,
            modifier = modifier
        )
        else -> {
            val numberFormatter = remember { NumberFormat.getIntegerInstance(Locale.getDefault()) }
            val selected = uiState.selectedRecord

            LazyColumn(
                modifier = modifier
                    .fillMaxSize()
                    .testTag("activity_list"),
                contentPadding = PaddingValues(CareTrackSpacing.md),
                verticalArrangement = Arrangement.spacedBy(CareTrackSpacing.md)
            ) {
                item {
                    Column {
                        Text(
                            text = "Activity",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Daily movement & weekly activity trends (sample data)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (selected == null) {
                    item {
                        EmptyStateView(
                            icon = Icons.AutoMirrored.Rounded.DirectionsWalk,
                            title = "No activity records available",
                            description = "Activity records will appear once synced from a data source."
                        )
                    }
                } else {
                    item {
                        DailyGoalProgressCard(
                            record = selected,
                            numberFormatter = numberFormatter
                        )
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(CareTrackSpacing.sm)
                        ) {
                            ActivityStatTile(
                                icon = Icons.Rounded.Route,
                                label = "Distance",
                                value = String.format(Locale.US, "%.1f km", selected.distanceKm),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f)
                            )
                            ActivityStatTile(
                                icon = Icons.Rounded.Timer,
                                label = "Active Time",
                                value = "${selected.activeMinutes} min",
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    item {
                        val barEntries = remember(uiState.weeklyRecords) {
                            uiState.weeklyRecords.map { record ->
                                val date = LocalDate.ofEpochDay(record.epochDay)
                                BarChartEntry(
                                    id = record.epochDay.toString(),
                                    label = DateTimeUtils.formatDayOfWeekShort(date),
                                    value = record.steps.toFloat(),
                                    formattedValue = "${(record.steps / 1000f * 10).roundToInt() / 10f}k"
                                )
                            }
                        }
                        CareTrackCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "Weekly Steps",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Tap any day to inspect activity",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = "${numberFormatter.format(uiState.weeklyTotalSteps)} total",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(modifier = Modifier.height(CareTrackSpacing.md))
                            WeeklyBarChart(
                                entries = barEntries,
                                selectedIndex = uiState.selectedDayIndex,
                                onSelectDay = onSelectDay,
                                barColor = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    item {
                        CareTrackCard(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(CareTrackSpacing.sm)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.HealthAndSafety,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                                Column {
                                    Text(
                                        text = "Health Connect Ready Architecture",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Currently displaying local mock activity via ActivityDataSource so Google Health Connect can be plugged in without UI changes.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyGoalProgressCard(
    record: ActivityRecord,
    numberFormatter: NumberFormat
) {
    val selectedDate = LocalDate.ofEpochDay(record.epochDay)
    val progress = record.goalProgress
    val percent = (progress * 100).roundToInt()
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val progressColor = MaterialTheme.colorScheme.primary

    CareTrackCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = DateTimeUtils.formatHeaderDate(selectedDate),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${numberFormatter.format(record.steps)} steps",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Goal: ${numberFormatter.format(record.stepGoal)} steps",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Box(
                modifier = Modifier.size(92.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 10.dp.toPx()
                    drawArc(
                        color = trackColor,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = progressColor,
                        startAngle = -90f,
                        sweepAngle = 360f * progress,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }
                Text(
                    text = "$percent%",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun ActivityStatTile(
    icon: ImageVector,
    label: String,
    value: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    CareTrackCard(modifier = modifier) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.height(CareTrackSpacing.xs))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
