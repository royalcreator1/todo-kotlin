package com.todo.app.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.todo.app.domain.Todo
import com.todo.app.ui.theme.*
import com.vanpra.composematerialdialogs.datetime.date.datepicker
import com.vanpra.composematerialdialogs.datetime.time.timepicker
import com.vanpra.composematerialdialogs.rememberMaterialDialogState
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTodoDialog(
    todo: Todo? = null,
    onDismiss: () -> Unit,
    onSave: (String, String, Long?, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var title by remember { mutableStateOf(todo?.title ?: "") }
    var description by remember { mutableStateOf(todo?.description ?: "") }
    var reminderTime by remember { mutableStateOf<Long?>(todo?.reminderTime) }
    var priority by remember { mutableStateOf(todo?.priority ?: 0) }
    
    val dateDialogState = rememberMaterialDialogState()
    val timeDialogState = rememberMaterialDialogState()
    
    val scale = remember { Animatable(0.8f) }
    
    LaunchedEffect(Unit) {
        scale.animateTo(1f, animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ))
    }
    
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Card(
            modifier = modifier
                .fillMaxWidth(0.9f)
                .scale(scale.value),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                PrimaryStart.copy(alpha = 0.1f),
                                PrimaryEnd.copy(alpha = 0.1f)
                            )
                        )
                    )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                ) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (todo != null) "Edit Task" else "New Task",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    // Title input
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Task Title") },
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = {
                            Icon(Icons.Default.Create, contentDescription = "Title")
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryStart,
                            focusedLabelColor = PrimaryStart
                        )
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Description input
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Description (optional)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp),
                        leadingIcon = {
                            Icon(Icons.Default.Description, contentDescription = "Description")
                        },
                        maxLines = 4,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryStart,
                            focusedLabelColor = PrimaryStart
                        )
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Priority selector
                    Text(
                        text = "Priority",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        PriorityChip("Low", 0, priority) { priority = 0 }
                        PriorityChip("Medium", 1, priority) { priority = 1 }
                        PriorityChip("High", 2, priority) { priority = 2 }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Reminder button
                    Button(
                        onClick = { dateDialogState.show() },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (reminderTime != null) SecondaryStart else MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Reminder",
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (reminderTime != null) {
                                val date = Date(reminderTime!!)
                                java.text.SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault()).format(date)
                            } else {
                                "Set Reminder"
                            }
                        )
                        if (reminderTime != null) {
                            Spacer(modifier = Modifier.width(8.dp))
                            IconButton(
                                onClick = { reminderTime = null },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = "Clear",
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    // Save button
                    Button(
                        onClick = {
                            if (title.isNotBlank()) {
                                onSave(title, description, reminderTime, priority)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrimaryStart
                        ),
                        enabled = title.isNotBlank()
                    ) {
                        Text(
                            text = "Save",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
    
    // Date picker dialog
    com.vanpra.composematerialdialogs.MaterialDialog(
        dialogState = dateDialogState,
        buttons = {
            positiveButton("OK") {
                timeDialogState.show()
            }
            negativeButton("Cancel")
        }
    ) {
        datepicker(
            initialDate = reminderTime?.let { 
                Date(it).toInstant().atZone(ZoneId.systemDefault()).toLocalDate()
            } ?: LocalDate.now(),
            onDateChange = { localDate ->
                val calendar = Calendar.getInstance()
                // Convert LocalDate to Calendar
                calendar.set(Calendar.YEAR, localDate.year)
                calendar.set(Calendar.MONTH, localDate.monthValue - 1)
                calendar.set(Calendar.DAY_OF_MONTH, localDate.dayOfMonth)
                if (reminderTime != null) {
                    val existingCalendar = Calendar.getInstance()
                    existingCalendar.timeInMillis = reminderTime!!
                    calendar.set(Calendar.HOUR_OF_DAY, existingCalendar.get(Calendar.HOUR_OF_DAY))
                    calendar.set(Calendar.MINUTE, existingCalendar.get(Calendar.MINUTE))
                }
                reminderTime = calendar.timeInMillis
            }
        )
    }
    
    // Time picker dialog
    com.vanpra.composematerialdialogs.MaterialDialog(
        dialogState = timeDialogState,
        buttons = {
            positiveButton("OK")
            negativeButton("Cancel")
        }
    ) {
        timepicker(
            initialTime = reminderTime?.let {
                val calendar = Calendar.getInstance()
                calendar.timeInMillis = it
                LocalTime.of(calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE))
            } ?: LocalTime.now(),
            onTimeChange = { time ->
                val calendar = Calendar.getInstance()
                if (reminderTime != null) {
                    calendar.timeInMillis = reminderTime!!
                }
                calendar.set(Calendar.HOUR_OF_DAY, time.hour)
                calendar.set(Calendar.MINUTE, time.minute)
                calendar.set(Calendar.SECOND, 0)
                if (calendar.timeInMillis <= System.currentTimeMillis()) {
                    calendar.add(Calendar.DAY_OF_MONTH, 1)
                }
                reminderTime = calendar.timeInMillis
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PriorityChip(
    label: String,
    value: Int,
    selectedValue: Int,
    onClick: () -> Unit
) {
    val isSelected = selectedValue == value
    val color = when (value) {
        2 -> Error
        1 -> Warning
        else -> Accent
    }
    
    FilterChip(
        selected = isSelected,
        onClick = onClick,
        label = { Text(label) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = color.copy(alpha = 0.2f),
            selectedLabelColor = color
        )
    )
}

