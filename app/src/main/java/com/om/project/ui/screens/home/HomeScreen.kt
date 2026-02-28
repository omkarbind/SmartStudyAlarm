package com.om.project.ui.screens.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.om.project.domain.model.AlarmCategory
import com.om.project.domain.model.AlarmModel
import java.text.SimpleDateFormat
import java.util.*

/**
 * Home Screen – displays the list of all alarms.
 * Users can add new alarms, toggle, edit, or delete existing ones.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onAddAlarm  : () -> Unit,
    onEditAlarm : (Int) -> Unit,
    viewModel   : HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var deleteTarget by remember { mutableStateOf<AlarmModel?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector   = Icons.Default.Alarm,
                            contentDescription = null,
                            tint          = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text       = "Smart Study Alarm",
                            fontWeight = FontWeight.Bold,
                            fontSize   = 20.sp
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddAlarm,
                icon    = { Icon(Icons.Default.Add, contentDescription = "Add Alarm") },
                text    = { Text("New Alarm") },
                containerColor = MaterialTheme.colorScheme.primary
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                uiState.isLoading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                uiState.alarms.isEmpty() -> {
                    EmptyState(modifier = Modifier.align(Alignment.Center))
                }
                else -> {
                    AlarmList(
                        alarms      = uiState.alarms,
                        onToggle    = viewModel::toggleAlarm,
                        onEdit      = { alarm -> onEditAlarm(alarm.id) },
                        onDelete    = { alarm -> deleteTarget = alarm }
                    )
                }
            }

            // Error Snackbar
            uiState.errorMessage?.let { msg ->
                Snackbar(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(16.dp),
                    action = {
                        TextButton(onClick = viewModel::clearError) { Text("Dismiss") }
                    }
                ) { Text(msg) }
            }
        }
    }

    // Delete confirmation dialog
    deleteTarget?.let { alarm ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title            = { Text("Delete Alarm?") },
            text             = { Text("Are you sure you want to delete the ${alarm.subject} alarm?") },
            confirmButton    = {
                TextButton(onClick = {
                    viewModel.deleteAlarm(alarm)
                    deleteTarget = null
                }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton    = {
                TextButton(onClick = { deleteTarget = null }) { Text("Cancel") }
            }
        )
    }
}

// ── Sub-composables ─────────────────────────────────────────────────────────

@Composable
private fun EmptyState(modifier: Modifier = Modifier) {
    Column(
        modifier          = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector        = Icons.Default.AlarmOff,
            contentDescription = null,
            modifier           = Modifier.size(80.dp),
            tint               = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text  = "No Alarms Yet",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
        )
        Text(
            text  = "Tap + to add your first study alarm",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
        )
    }
}

@Composable
private fun AlarmList(
    alarms   : List<AlarmModel>,
    onToggle : (AlarmModel) -> Unit,
    onEdit   : (AlarmModel) -> Unit,
    onDelete : (AlarmModel) -> Unit
) {
    LazyColumn(
        contentPadding    = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(alarms, key = { it.id }) { alarm ->
            AnimatedVisibility(
                visible = true,
                enter   = fadeIn() + slideInVertically(),
                exit    = fadeOut()
            ) {
                AlarmCard(
                    alarm    = alarm,
                    onToggle = { onToggle(alarm) },
                    onEdit   = { onEdit(alarm) },
                    onDelete = { onDelete(alarm) }
                )
            }
        }
        item { Spacer(Modifier.height(80.dp)) } // FAB clearance
    }
}

@Composable
private fun AlarmCard(
    alarm    : AlarmModel,
    onToggle : () -> Unit,
    onEdit   : () -> Unit,
    onDelete : () -> Unit
) {
    val timeFormat = remember { SimpleDateFormat("hh:mm a", Locale.getDefault()) }
    val timeText   = timeFormat.format(Date(alarm.timeInMillis))
    val categoryColor = when (alarm.category) {
        AlarmCategory.Wakeup -> MaterialTheme.colorScheme.surface
        AlarmCategory.Study  -> MaterialTheme.colorScheme.primary
        AlarmCategory.Lunch  -> MaterialTheme.colorScheme.tertiary
        AlarmCategory.Break  -> MaterialTheme.colorScheme.secondary
        AlarmCategory.Custom -> MaterialTheme.colorScheme.outline
    }
    val categoryIcon = when (alarm.category) {
        AlarmCategory.Wakeup -> Icons.Default.Bed
        AlarmCategory.Study  -> Icons.Default.School
        AlarmCategory.Lunch  -> Icons.Default.LunchDining
        AlarmCategory.Break  -> Icons.Default.Coffee
        AlarmCategory.Custom -> Icons.Default.Alarm
    }

    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier         = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Category icon badge
            Box(
                modifier          = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(categoryColor.copy(alpha = 0.15f)),
                contentAlignment  = Alignment.Center
            ) {
                Icon(
                    imageVector        = categoryIcon,
                    contentDescription = alarm.category.displayName,
                    tint               = categoryColor,
                    modifier           = Modifier.size(24.dp)
                )
            }

            Spacer(Modifier.width(12.dp))

            // Alarm info
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text       = timeText,
                    style      = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color      = if (alarm.isEnabled)
                        MaterialTheme.colorScheme.onSurface
                    else
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text  = alarm.subject,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(
                            alpha = if (alarm.isEnabled) 0.8f else 0.4f
                        )
                    )
                    Text(
                        text   = " · ",
                        color  = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                    )
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = categoryColor.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text     = alarm.category.displayName,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            style    = MaterialTheme.typography.labelSmall,
                            color    = categoryColor
                        )
                    }
                }
            }

            // Toggle switch
            Switch(
                checked         = alarm.isEnabled,
                onCheckedChange = { onToggle() }
            )

            Spacer(Modifier.width(4.dp))

            // Overflow: edit / delete
            var expanded by remember { mutableStateOf(false) }
            Box {
                IconButton(onClick = { expanded = true }) {
                    Icon(Icons.Default.MoreVert, contentDescription = "Options")
                }
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    DropdownMenuItem(
                        text         = { Text("Edit") },
                        leadingIcon  = { Icon(Icons.Default.Edit, null) },
                        onClick      = { expanded = false; onEdit() }
                    )
                    DropdownMenuItem(
                        text         = { Text("Delete", color = MaterialTheme.colorScheme.error) },
                        leadingIcon  = {
                            Icon(
                                Icons.Default.Delete, null,
                                tint = MaterialTheme.colorScheme.error
                            )
                        },
                        onClick      = { expanded = false; onDelete() }
                    )
                }
            }
        }
    }
}

