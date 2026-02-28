package com.om.project.ui.screens.addedit

import android.text.format.DateFormat
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.om.project.domain.model.AlarmCategory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditAlarmScreen(
    alarmId: Int?,
    onNavigateBack: () -> Unit,
    viewModel: AddEditViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(alarmId) {
        alarmId?.let { viewModel.loadAlarm(it) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (uiState.isEditMode) "Edit Alarm" else "New Alarm",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                }
            )
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 20.dp, vertical = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {

            // 🔥 Updated Time Picker Section
            TimePickerSection(
                hour = uiState.hour,
                minute = uiState.minute,
                onHour = viewModel::onHourChanged,
                onMinute = viewModel::onMinuteChanged
            )

            HorizontalDivider()

            // Subject
            OutlinedTextField(
                value = uiState.subject,
                onValueChange = {
                    viewModel.onSubjectChanged(it)
                    viewModel.clearSubjectError()
                },
                label = { Text("Subject (e.g., Maths, Physics)") },
                leadingIcon = { Icon(Icons.Default.Book, null) },
                isError = uiState.subjectError != null,
                supportingText = uiState.subjectError?.let { { Text(it) } },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Category
            CategorySelector(
                selected = uiState.category,
                onSelected = viewModel::onCategoryChanged
            )

            Spacer(Modifier.weight(1f))

            Button(
                onClick = {
                    viewModel.saveAlarm { onNavigateBack() }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Icon(Icons.Default.Save, null)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (uiState.isEditMode) "Update Alarm" else "Set Alarm",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}

////////////////////////////////////////////////////////////////////////////////////
// ✅ SCROLLABLE TIME PICKER (12/24 + AM/PM SUPPORT)
////////////////////////////////////////////////////////////////////////////////////

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimePickerSection(
    hour: Int,
    minute: Int,
    onHour: (Int) -> Unit,
    onMinute: (Int) -> Unit
) {
    val context = LocalContext.current
    val is24Hour = DateFormat.is24HourFormat(context)

    val timePickerState = rememberTimePickerState(
        initialHour = hour,
        initialMinute = minute,
        is24Hour = is24Hour
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {

        Text(
            text = "Select Time",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(16.dp))

        TimePicker(
            state = timePickerState
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                onHour(timePickerState.hour)
                onMinute(timePickerState.minute)

                Toast.makeText(
                    context,
                    "Time set ho gya h",
                    Toast.LENGTH_SHORT
                ).show()
            }
        ) {
            Text("Confirm Time")
        }
    }
}

////////////////////////////////////////////////////////////////////////////////////
// CATEGORY SELECTOR (Same as Before)
////////////////////////////////////////////////////////////////////////////////////

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CategorySelector(
    selected: AlarmCategory,
    onSelected: (AlarmCategory) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Text("Category", style = MaterialTheme.typography.labelLarge)
    Spacer(Modifier.height(8.dp))

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it }
    ) {
        OutlinedTextField(
            value = selected.displayName,
            onValueChange = {},
            readOnly = true,
            label = { Text("Select Category") },
            leadingIcon = {
                val icon = when (selected) {
                    AlarmCategory.Wakeup -> Icons.Default.Bed
                    AlarmCategory.Study -> Icons.Default.School
                    AlarmCategory.Lunch -> Icons.Default.LunchDining
                    AlarmCategory.Break -> Icons.Default.Coffee
                    AlarmCategory.Custom -> Icons.Default.Alarm
                }
                Icon(icon, null)
            },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
            },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor()
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            AlarmCategory.all().forEach { cat ->
                DropdownMenuItem(
                    text = { Text(cat.displayName) },
                    onClick = {
                        onSelected(cat)
                        expanded = false
                    }
                )
            }
        }
    }
}