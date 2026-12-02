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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.caretrack.app.core.designsystem.component.EmptyStateView
import com.caretrack.app.core.designsystem.component.ErrorStateView
import com.caretrack.app.core.designsystem.component.InteractiveLineChart
import com.caretrack.app.core.designsystem.component.LineChartPoint
import com.caretrack.app.core.designsystem.component.LoadingStateView
import com.caretrack.app.core.designsystem.component.StatusBadge
import com.caretrack.app.core.designsystem.component.accentColor
import com.caretrack.app.core.designsystem.component.containerColor
import com.caretrack.app.core.designsystem.component.icon
import com.caretrack.app.core.designsystem.component.toStatusTone
import com.caretrack.app.core.designsystem.theme.BloodPressureSecondaryAccent
import com.caretrack.app.core.designsystem.theme.CareTrackSpacing
import com.caretrack.app.domain.model.DateRange
import com.caretrack.app.domain.model.HealthReading
import com.caretrack.app.domain.model.MetricType

@Composable
fun MetricDetailRoute(
    onBackClick: () -> Unit,
    onAddReadingClick: (MetricType) -> Unit,
    onEditReadingClick: (HealthReading) -> Unit,
    viewModel: MetricDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    MetricDetailScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onRetry = viewModel::observeReadings,
        onSelectDateRange = viewModel::selectDateRange,
        onAddReadingClick = { onAddReadingClick(uiState.metricType) },
        onEditReadingClick = onEditReadingClick,
        onDeleteReading = viewModel::deleteReading
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MetricDetailScreen(
    uiState: MetricDetailUiState,
    onBackClick: () -> Unit,
    onRetry: () -> Unit,
    onSelectDateRange: (DateRange) -> Unit,
    onAddReadingClick: () -> Unit,
    onEditReadingClick: (HealthReading) -> Unit,
    onDeleteReading: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var pendingDelete by remember { mutableStateOf<HealthReading?>(null) }

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(text = uiState.metricType.displayName) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddReadingClick,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(imageVector = Icons.Rounded.Add, contentDescription = "Log Reading")
            }
        }
    ) { innerPadding ->
        when {
            uiState.isLoading -> LoadingStateView(modifier = Modifier.padding(innerPadding))
            uiState.errorMessage != null -> ErrorStateView(
                message = uiState.errorMessage,
                onRetry = onRetry,
                modifier = Modifier.padding(innerPadding)
            )
            else -> {
                MetricDetailContent(
                    uiState = uiState,
                    onSelectDateRange = onSelectDateRange,
                    onAddReadingClick = onAddReadingClick,
                    onEditReadingClick = onEditReadingClick,
                    onRequestDelete = { pendingDelete = it },
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }

    pendingDelete?.let { reading ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text(text = "Delete reading?") },
            text = {
                Text(
                    text = "Remove ${reading.formattedValue()} logged on ${
                        DateTimeUtils.formatDateTime(reading.timestampMillis)
                    }?"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteReading(reading.id)
                        pendingDelete = null
                    }
                ) {
                    Text(text = "Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text(text = "Cancel")
                }
            }
        )
    }
}

@Composable
private fun MetricDetailContent(
    uiState: MetricDetailUiState,
    onSelectDateRange: (DateRange) -> Unit,
    onAddReadingClick: () -> Unit,
    onEditReadingClick: (HealthReading) -> Unit,
    onRequestDelete: (HealthReading) -> Unit,
    modifier: Modifier = Modifier
) {
    val metric = uiState.metricType

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("metric_detail_list"),
        contentPadding = PaddingValues(
            start = CareTrackSpacing.md,
            end = CareTrackSpacing.md,
            top = CareTrackSpacing.xs,
            bottom = 88.dp
        ),
        verticalArrangement = Arrangement.spacedBy(CareTrackSpacing.md)
    ) {
        item {
            CurrentMetricHeroCard(uiState = uiState)
        }

        item {
            DateRangeSelector(
                selectedRange = uiState.selectedRange,
                onSelectRange = onSelectDateRange
            )
        }

        if (uiState.filteredReadings.isEmpty()) {
            item {
                EmptyStateView(
                    icon = metric.icon(),
                    title = "No ${metric.displayName.lowercase()} readings in ${uiState.selectedRange.label}",
                    description = "Try widening the date filter or log a new ${metric.displayName.lowercase()} entry.",
                    actionLabel = "Log ${metric.shortName}",
                    onActionClick = onAddReadingClick
                )
            }
        } else {
            item {
                val chartPoints = remember(uiState.filteredReadings) {
                    uiState.filteredReadings
                        .sortedBy { it.timestampMillis }
                        .map { reading ->
                            LineChartPoint(
                                id = reading.id,
                                label = DateTimeUtils.formatShortDate(reading.timestampMillis),
                                fullTimestamp = DateTimeUtils.formatDateTime(reading.timestampMillis),
                                primaryValue = reading.primaryValue.toFloat(),
                                secondaryValue = reading.secondaryValue?.toFloat(),
                                formattedValue = reading.formattedValue()
                            )
                        }
                }
                CareTrackCard {
                    Text(
                        text = "Trend Chart",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Tap or drag across points to inspect values",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(CareTrackSpacing.sm))
                    InteractiveLineChart(
                        points = chartPoints,
                        primaryColor = metric.accentColor(),
                        primaryLabel = metric.primaryLabel,
                        secondaryColor = if (metric == MetricType.BLOOD_PRESSURE) {
                            BloodPressureSecondaryAccent
                        } else {
                            null
                        },
                        secondaryLabel = metric.secondaryLabel
                    )
                }
            }

            item {
                Text(
                    text = "History (${uiState.filteredReadings.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            items(
                items = uiState.filteredReadings,
                key = { it.id }
            ) { reading ->
                HistoryReadingCard(
                    reading = reading,
                    onEdit = { onEditReadingClick(reading) },
                    onDelete = { onRequestDelete(reading) }
                )
            }
        }
    }
}

@Composable
private fun CurrentMetricHeroCard(uiState: MetricDetailUiState) {
    val metric = uiState.metricType
    val latest = uiState.latestReading

    CareTrackCard {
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
                        .size(40.dp)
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
                        text = "Current Reading",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = metric.referenceRangeText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            uiState.latestStatus?.let { status ->
                StatusBadge(label = status.label, tone = status.toStatusTone())
            }
        }

        Spacer(modifier = Modifier.height(CareTrackSpacing.md))

        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = latest?.formattedValue(includeUnit = false) ?: "--",
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = metric.unit,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 5.dp)
            )
        }

        Spacer(modifier = Modifier.height(CareTrackSpacing.xs))

        Text(
            text = uiState.comparisonText,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary
        )

        if (latest != null) {
            Spacer(modifier = Modifier.height(CareTrackSpacing.xxs))
            val sampleTag = if (latest.isSampleData) " • Sample entry (not clinical)" else ""
            Text(
                text = "Latest: ${DateTimeUtils.formatDateTime(latest.timestampMillis)}$sampleTag",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun DateRangeSelector(
    selectedRange: DateRange,
    onSelectRange: (DateRange) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(CareTrackSpacing.xs)
    ) {
        DateRange.entries.forEach { range ->
            FilterChip(
                selected = range == selectedRange,
                onClick = { onSelectRange(range) },
                label = { Text(text = range.label) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("range_chip_${range.name}")
            )
        }
    }
}

@Composable
private fun HistoryReadingCard(
    reading: HealthReading,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    CareTrackCard(contentPadding = CareTrackSpacing.sm) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(CareTrackSpacing.xs)
                ) {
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
                Text(
                    text = DateTimeUtils.formatDateTime(reading.timestampMillis),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (reading.notes.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = reading.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Row {
                IconButton(onClick = onEdit) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Edit reading",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete reading",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}
