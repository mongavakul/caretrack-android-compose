package com.caretrack.app.feature.reminders

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.caretrack.app.core.common.DateTimeUtils
import com.caretrack.app.core.designsystem.component.CareTrackCard
import com.caretrack.app.core.designsystem.component.EmptyStateView
import com.caretrack.app.core.designsystem.component.ErrorStateView
import com.caretrack.app.core.designsystem.component.LoadingStateView
import com.caretrack.app.core.designsystem.theme.CareTrackSpacing
import com.caretrack.app.domain.model.Reminder
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

@Composable
fun RemindersRoute(
    viewModel: RemindersViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    RemindersScreen(
        uiState = uiState,
        onRetry = viewModel::observeReminders,
        onSelectTab = viewModel::selectTab,
        onAddClick = viewModel::openAddEditor,
        onEditClick = viewModel::openEditEditor,
        onDismissEditor = viewModel::dismissEditor,
        onEditorTitleChange = viewModel::updateEditorTitle,
        onEditorDescriptionChange = viewModel::updateEditorDescription,
        onEditorDateChange = viewModel::updateEditorDate,
        onEditorTimeChange = viewModel::updateEditorTime,
        onSaveEditor = viewModel::saveEditorReminder,
        onToggleCompleted = viewModel::toggleCompleted,
        onDeleteReminder = viewModel::deleteReminder
    )
}

@Composable
fun RemindersScreen(
    uiState: RemindersUiState,
    onRetry: () -> Unit,
    onSelectTab: (ReminderFilterTab) -> Unit,
    onAddClick: () -> Unit,
    onEditClick: (Reminder) -> Unit,
    onDismissEditor: () -> Unit,
    onEditorTitleChange: (String) -> Unit,
    onEditorDescriptionChange: (String) -> Unit,
    onEditorDateChange: (LocalDate) -> Unit,
    onEditorTimeChange: (LocalTime) -> Unit,
    onSaveEditor: () -> Unit,
    onToggleCompleted: (Reminder) -> Unit,
    onDeleteReminder: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var hasNotificationPermission by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotificationPermission = granted
    }

    var pendingDelete by remember { mutableStateOf<Reminder?>(null) }

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddClick,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("add_reminder_fab")
            ) {
                Icon(imageVector = Icons.Rounded.Add, contentDescription = "Add Reminder")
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
                val displayedList = if (uiState.selectedTab == ReminderFilterTab.UPCOMING) {
                    uiState.upcomingReminders
                } else {
                    uiState.completedReminders
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .testTag("reminders_list"),
                    contentPadding = PaddingValues(
                        start = CareTrackSpacing.md,
                        end = CareTrackSpacing.md,
                        top = CareTrackSpacing.md,
                        bottom = 88.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(CareTrackSpacing.md)
                ) {
                    item {
                        Column {
                            Text(
                                text = "Reminders",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "Manage check-ins, hydration, and wellness schedules",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotificationPermission) {
                        item {
                            NotificationPermissionCard(
                                onEnableClick = {
                                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                            )
                        }
                    }

                    item {
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            ReminderFilterTab.entries.forEachIndexed { index, tab ->
                                val count = if (tab == ReminderFilterTab.UPCOMING) {
                                    uiState.upcomingReminders.size
                                } else {
                                    uiState.completedReminders.size
                                }
                                SegmentedButton(
                                    selected = uiState.selectedTab == tab,
                                    onClick = { onSelectTab(tab) },
                                    shape = SegmentedButtonDefaults.itemShape(
                                        index = index,
                                        count = ReminderFilterTab.entries.size
                                    ),
                                    modifier = Modifier.testTag("reminder_tab_${tab.name}")
                                ) {
                                    Text(text = "${tab.label} ($count)")
                                }
                            }
                        }
                    }

                    if (displayedList.isEmpty()) {
                        item {
                            val isUpcoming = uiState.selectedTab == ReminderFilterTab.UPCOMING
                            EmptyStateView(
                                icon = if (isUpcoming) {
                                    Icons.Rounded.NotificationsActive
                                } else {
                                    Icons.Rounded.CheckCircleOutline
                                },
                                title = if (isUpcoming) {
                                    "No upcoming reminders"
                                } else {
                                    "No completed reminders yet"
                                },
                                description = if (isUpcoming) {
                                    "Create a reminder for blood pressure checks, hydration, or medication."
                                } else {
                                    "Completed reminders will appear here for your reference."
                                },
                                actionLabel = if (isUpcoming) "Add Reminder" else null,
                                onActionClick = if (isUpcoming) onAddClick else null
                            )
                        }
                    } else {
                        items(
                            items = displayedList,
                            key = { it.id }
                        ) { reminder ->
                            ReminderItemCard(
                                reminder = reminder,
                                onToggleCompleted = { onToggleCompleted(reminder) },
                                onEdit = { onEditClick(reminder) },
                                onDelete = { pendingDelete = reminder }
                            )
                        }
                    }
                }
            }
        }
    }

    if (uiState.editorState.isOpen) {
        ReminderEditorDialog(
            state = uiState.editorState,
            onDismiss = onDismissEditor,
            onTitleChange = onEditorTitleChange,
            onDescriptionChange = onEditorDescriptionChange,
            onDateChange = onEditorDateChange,
            onTimeChange = onEditorTimeChange,
            onSave = onSaveEditor
        )
    }

    pendingDelete?.let { reminder ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Delete reminder?") },
            text = { Text("Remove \"${reminder.title}\"?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteReminder(reminder.id)
                        pendingDelete = null
                    }
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun NotificationPermissionCard(
    onEnableClick: () -> Unit
) {
    CareTrackCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(CareTrackSpacing.sm)
        ) {
            Icon(
                imageVector = Icons.Rounded.NotificationsOff,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Enable reminder alerts",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = "Grant notification permission to receive scheduled local alerts.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Button(onClick = onEnableClick) {
                Text("Allow")
            }
        }
    }
}

@Composable
private fun ReminderItemCard(
    reminder: Reminder,
    onToggleCompleted: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    CareTrackCard(contentPadding = CareTrackSpacing.sm) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Checkbox(
                checked = reminder.isCompleted,
                onCheckedChange = { onToggleCompleted() },
                modifier = Modifier.testTag("reminder_checkbox_${reminder.id}")
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(top = 6.dp)
            ) {
                Text(
                    text = reminder.title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        textDecoration = if (reminder.isCompleted) {
                            TextDecoration.LineThrough
                        } else {
                            TextDecoration.None
                        }
                    ),
                    color = if (reminder.isCompleted) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                )
                if (reminder.description.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = reminder.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = DateTimeUtils.formatDateTime(reminder.scheduledAtMillis),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Row {
                IconButton(onClick = onEdit) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Edit reminder",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete reminder",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReminderEditorDialog(
    state: ReminderEditorState,
    onDismiss: () -> Unit,
    onTitleChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onDateChange: (LocalDate) -> Unit,
    onTimeChange: (LocalTime) -> Unit,
    onSave: () -> Unit
) {
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    val dateFormatter = remember { DateTimeFormatter.ofPattern("MMM d, yyyy") }
    val timeFormatter = remember { DateTimeFormatter.ofPattern("h:mm a") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = if (state.editingId > 0L) "Edit Reminder" else "New Reminder")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(CareTrackSpacing.sm)) {
                OutlinedTextField(
                    value = state.title,
                    onValueChange = onTitleChange,
                    label = { Text("Title") },
                    placeholder = { Text("Evening blood pressure check") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reminder_title_input")
                )
                OutlinedTextField(
                    value = state.description,
                    onValueChange = onDescriptionChange,
                    label = { Text("Description (optional)") },
                    placeholder = { Text("Additional notes") },
                    minLines = 2,
                    maxLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reminder_description_input")
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(CareTrackSpacing.xs)
                ) {
                    OutlinedButton(
                        onClick = { showDatePicker = true },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarToday,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = state.date.format(dateFormatter),
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                    OutlinedButton(
                        onClick = { showTimePicker = true },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = state.time.format(timeFormatter),
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
                state.validationError?.let { error ->
                    Text(
                        text = error,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onSave,
                modifier = Modifier.testTag("save_reminder_button")
            ) {
                Text(text = if (state.editingId > 0L) "Update" else "Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )

    if (showDatePicker) {
        val initialMillis = state.date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { millis ->
                            val date = Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                            onDateChange(date)
                        }
                        showDatePicker = false
                    }
                ) { Text("Confirm") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    if (showTimePicker) {
        val timeState = rememberTimePickerState(
            initialHour = state.time.hour,
            initialMinute = state.time.minute,
            is24Hour = false
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text("Reminder Time") },
            text = { TimePicker(state = timeState) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onTimeChange(LocalTime.of(timeState.hour, timeState.minute))
                        showTimePicker = false
                    }
                ) { Text("Confirm") }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text("Cancel") }
            }
        )
    }
}
