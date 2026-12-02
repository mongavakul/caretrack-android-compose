package com.caretrack.app.feature.metrics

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.caretrack.app.core.common.DateTimeUtils
import com.caretrack.app.core.designsystem.component.CareTrackCard
import com.caretrack.app.core.designsystem.component.ErrorStateView
import com.caretrack.app.core.designsystem.component.LoadingStateView
import com.caretrack.app.core.designsystem.component.StatusBadge
import com.caretrack.app.core.designsystem.component.accentColor
import com.caretrack.app.core.designsystem.component.containerColor
import com.caretrack.app.core.designsystem.component.icon
import com.caretrack.app.core.designsystem.component.toStatusTone
import com.caretrack.app.core.designsystem.theme.CareTrackSpacing
import com.caretrack.app.domain.model.MetricSnapshot
import com.caretrack.app.domain.model.MetricType

@Composable
fun MetricsOverviewRoute(
    onMetricClick: (MetricType) -> Unit,
    onAddReadingClick: () -> Unit,
    viewModel: MetricsOverviewViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    MetricsOverviewScreen(
        uiState = uiState,
        onRetry = viewModel::observeMetrics,
        onMetricClick = onMetricClick,
        onAddReadingClick = onAddReadingClick
    )
}

@Composable
fun MetricsOverviewScreen(
    uiState: MetricsOverviewUiState,
    onRetry: () -> Unit,
    onMetricClick: (MetricType) -> Unit,
    onAddReadingClick: () -> Unit,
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
            LazyColumn(
                modifier = modifier
                    .fillMaxSize()
                    .testTag("metrics_overview_list"),
                contentPadding = PaddingValues(CareTrackSpacing.md),
                verticalArrangement = Arrangement.spacedBy(CareTrackSpacing.md)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Health Metrics",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "Sample local readings & trend tracking",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Button(onClick = onAddReadingClick) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "Log")
                        }
                    }
                }

                items(
                    items = uiState.snapshots,
                    key = { it.metricType.name }
                ) { snapshot ->
                    MetricOverviewCard(
                        snapshot = snapshot,
                        onClick = { onMetricClick(snapshot.metricType) }
                    )
                }
            }
        }
    }
}

@Composable
private fun MetricOverviewCard(
    snapshot: MetricSnapshot,
    onClick: () -> Unit
) {
    val metric = snapshot.metricType
    val latest = snapshot.latestReading

    CareTrackCard(
        onClick = onClick,
        modifier = Modifier.testTag("overview_card_${metric.name}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(CareTrackSpacing.sm)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(metric.containerColor()),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = metric.icon(),
                        contentDescription = null,
                        tint = metric.accentColor(),
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column {
                    Text(
                        text = metric.displayName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = metric.referenceRangeText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = "Open ${metric.displayName}",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(CareTrackSpacing.md))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Column {
                Text(
                    text = latest?.formattedValue() ?: "No readings yet",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = latest?.let {
                        "Updated ${DateTimeUtils.formatDateTime(it.timestampMillis)} • ${it.comparisonText(snapshot.previousReading)}"
                    } ?: "Tap to add your first reading",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            snapshot.status?.let { status ->
                StatusBadge(label = status.label, tone = status.toStatusTone())
            }
        }
    }
}
