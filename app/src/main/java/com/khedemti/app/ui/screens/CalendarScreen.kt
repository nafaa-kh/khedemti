package com.khedemti.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EventRepeat
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.khedemti.app.data.entity.CustomerEntity
import com.khedemti.app.data.entity.TaskPriority
import com.khedemti.app.data.entity.TaskStatus
import com.khedemti.app.data.entity.WorkTaskEntity
import com.khedemti.app.ui.components.ConfirmDeleteDialog
import com.khedemti.app.ui.components.EmptyStateBox
import com.khedemti.app.ui.components.SimpleDropdownSelector
import com.khedemti.app.ui.components.StatusPill
import com.khedemti.app.ui.components.priorityLabel
import com.khedemti.app.ui.components.taskStatusColors
import com.khedemti.app.ui.components.taskStatusLabel
import com.khedemti.app.ui.i18n.LocalAppStrings
import com.khedemti.app.ui.theme.KhedemtiColors
import com.khedemti.app.ui.viewmodel.KhedemtiUiState
import com.khedemti.app.util.Formatters
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

@Composable
fun CalendarScreen(
    state: KhedemtiUiState,
    onSaveTask: (WorkTaskEntity) -> Unit,
    onReplanTask: (WorkTaskEntity, LocalDate, Int, Boolean) -> Unit,
    onUpdateTaskStatus: (WorkTaskEntity, String) -> Unit,
    onDeleteTask: (WorkTaskEntity) -> Unit
) {
    val s = LocalAppStrings.current
    val today = remember { LocalDate.now() }
    var weekOffset by remember { mutableIntStateOf(0) }
    var selectedDate by remember { mutableStateOf<LocalDate?>(today) } // null = show full week

    val weekStart = remember(today, weekOffset) {
        today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).plusWeeks(weekOffset.toLong())
    }
    val weekDays = remember(weekStart) { (0..6).map { weekStart.plusDays(it.toLong()) } }

    val tasksByEpochDay = remember(state.tasks) { state.tasks.groupBy { it.scheduledEpochDay } }

    val visibleTasks = remember(state.tasks, selectedDate, weekStart) {
        if (selectedDate != null) {
            state.tasks.filter { it.scheduledEpochDay == selectedDate!!.toEpochDay() }
        } else {
            val startEpoch = weekStart.toEpochDay()
            val endEpoch = weekStart.plusDays(6).toEpochDay()
            state.tasks.filter { it.scheduledEpochDay in startEpoch..endEpoch }
        }
    }

    var showTaskDialog by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<WorkTaskEntity?>(null) }
    var replanningTask by remember { mutableStateOf<WorkTaskEntity?>(null) }
    var deletingTask by remember { mutableStateOf<WorkTaskEntity?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Week Header & Navigation
            Card(
                shape = RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = {
                            weekOffset--
                            selectedDate = null
                        }) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = s.prevWeek)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                "${Formatters.shortDate(weekDays.first())} - ${Formatters.shortDate(weekDays.last())}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = KhedemtiColors.Navy
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TextButton(
                                    onClick = {
                                        weekOffset = 0
                                        selectedDate = today
                                    },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                                ) {
                                    Text(s.today, style = MaterialTheme.typography.labelSmall)
                                }
                                TextButton(
                                    onClick = { selectedDate = null },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                                ) {
                                    Text(
                                        s.all,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (selectedDate == null) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        }
                        IconButton(onClick = {
                            weekOffset++
                            selectedDate = null
                        }) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = s.nextWeek)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Visual 7-Day Strip with Workload Dots
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        weekDays.forEachIndexed { idx, day ->
                            val isSelected = selectedDate == day
                            val isToday = day == today
                            val dayTasks = tasksByEpochDay[day.toEpochDay()].orEmpty()
                            val bgColor = when {
                                isSelected -> KhedemtiColors.Navy
                                isToday -> KhedemtiColors.AmberContainer
                                else -> KhedemtiColors.SlateBg
                            }
                            val textColor = when {
                                isSelected -> Color.White
                                isToday -> Color(0xFF78350F)
                                else -> KhedemtiColors.TextPrimary
                            }
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 2.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(bgColor)
                                    .clickable { selectedDate = if (isSelected) null else day }
                                    .padding(vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = s.dayNamesShort.getOrElse(idx) { "" },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = textColor.copy(alpha = 0.8f)
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = day.dayOfMonth.toString(),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = textColor
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                    dayTasks.take(3).forEach { t ->
                                        val dotColor = if (isSelected) {
                                            Color(0xFFFDE68A)
                                        } else {
                                            KhedemtiColors.TaskTagPalette[t.colorTag.coerceIn(0, KhedemtiColors.TaskTagPalette.lastIndex)]
                                        }
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(dotColor)
                                        )
                                    }
                                    if (dayTasks.isEmpty()) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Task list for selected day or full week
            if (visibleTasks.isEmpty()) {
                EmptyStateBox(Icons.Default.CalendarMonth, s.noTasksDay)
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(visibleTasks, key = { it.id }) { task ->
                        val taskDate = LocalDate.ofEpochDay(task.scheduledEpochDay)
                        val (bg, fg) = taskStatusColors(task.status)
                        val tagColor = KhedemtiColors.TaskTagPalette[task.colorTag.coerceIn(0, KhedemtiColors.TaskTagPalette.lastIndex)]

                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.Top) {
                                    Box(
                                        modifier = Modifier
                                            .width(5.dp)
                                            .height(54.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(tagColor)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                "${Formatters.shortDate(taskDate)} • ${Formatters.hourRange(task.startHour, task.durationHours)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = KhedemtiColors.Navy,
                                                fontWeight = FontWeight.Bold
                                            )
                                            StatusPill(
                                                text = taskStatusLabel(task.status, s),
                                                containerColor = bg,
                                                contentColor = fg
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(task.title, style = MaterialTheme.typography.titleMedium)
                                        val meta = listOf(task.customerNameSnapshot, task.location, priorityLabel(task.priority, s))
                                            .filter { it.isNotBlank() }
                                            .joinToString(" • ")
                                        Text(meta, style = MaterialTheme.typography.bodySmall, color = KhedemtiColors.TextSecondary)
                                        if (task.description.isNotBlank()) {
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(task.description, style = MaterialTheme.typography.bodySmall, color = KhedemtiColors.TextSecondary)
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                HorizontalDivider(color = KhedemtiColors.BorderLight)
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row {
                                        IconButton(onClick = {
                                            editingTask = task
                                            showTaskDialog = true
                                        }) {
                                            Icon(Icons.Default.Edit, contentDescription = s.edit, tint = KhedemtiColors.Navy)
                                        }
                                        IconButton(onClick = { deletingTask = task }) {
                                            Icon(Icons.Default.Delete, contentDescription = s.delete, tint = KhedemtiColors.Crimson)
                                        }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        OutlinedButton(
                                            onClick = { replanningTask = task },
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                        ) {
                                            Icon(Icons.Default.EventRepeat, contentDescription = null, modifier = Modifier.size(15.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(s.replan, style = MaterialTheme.typography.labelSmall)
                                        }
                                        if (task.status != TaskStatus.COMPLETED) {
                                            val nextStatus = if (task.status == TaskStatus.IN_PROGRESS) TaskStatus.COMPLETED else TaskStatus.IN_PROGRESS
                                            Button(
                                                onClick = { onUpdateTaskStatus(task, nextStatus) },
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = if (nextStatus == TaskStatus.COMPLETED) KhedemtiColors.Emerald else KhedemtiColors.Amber
                                                )
                                            ) {
                                                Icon(
                                                    if (nextStatus == TaskStatus.COMPLETED) Icons.Default.CheckCircle else Icons.Default.PlayArrow,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    if (nextStatus == TaskStatus.COMPLETED) s.markDone else s.markInProgress,
                                                    style = MaterialTheme.typography.labelSmall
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
        }

        FloatingActionButton(
            onClick = {
                editingTask = null
                showTaskDialog = true
            },
            containerColor = KhedemtiColors.Amber,
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = s.newTask)
        }
    }

    if (showTaskDialog) {
        TaskEditorDialog(
            initial = editingTask,
            defaultDate = selectedDate ?: today,
            customers = state.customers,
            onSave = {
                onSaveTask(it)
                showTaskDialog = false
            },
            onDismiss = { showTaskDialog = false }
        )
    }

    replanningTask?.let { task ->
        ReplanTaskDialog(
            task = task,
            onReplan = { newDate, newHour ->
                onReplanTask(task, newDate, newHour, false)
                replanningTask = null
            },
            onDismiss = { replanningTask = null }
        )
    }

    deletingTask?.let { task ->
        ConfirmDeleteDialog(
            itemName = task.title,
            onConfirm = {
                onDeleteTask(task)
                deletingTask = null
            },
            onDismiss = { deletingTask = null }
        )
    }
}

@Composable
private fun TaskEditorDialog(
    initial: WorkTaskEntity?,
    defaultDate: LocalDate,
    customers: List<CustomerEntity>,
    onSave: (WorkTaskEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var description by remember { mutableStateOf(initial?.description ?: "") }
    var selectedCustomer by remember { mutableStateOf(customers.firstOrNull { it.id == initial?.customerId }) }
    var location by remember { mutableStateOf(initial?.location ?: "") }
    var date by remember {
        mutableStateOf(
            if (initial != null) LocalDate.ofEpochDay(initial.scheduledEpochDay) else defaultDate
        )
    }
    var startHour by remember { mutableStateOf((initial?.startHour ?: 9).toString()) }
    var duration by remember { mutableStateOf((initial?.durationHours ?: 2).toString()) }
    var priority by remember { mutableStateOf(initial?.priority ?: TaskPriority.MEDIUM) }
    var status by remember { mutableStateOf(initial?.status ?: TaskStatus.PLANNED) }
    var colorTag by remember { mutableIntStateOf(initial?.colorTag ?: 0) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) s.newTask else s.edit) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text(s.title) }, modifier = Modifier.fillMaxWidth())
                if (customers.isNotEmpty()) {
                    SimpleDropdownSelector(
                        label = s.customer,
                        options = customers,
                        selectedOption = selectedCustomer,
                        optionLabel = { it.name },
                        onSelect = {
                            selectedCustomer = it
                            if (location.isBlank()) location = listOf(it.address, it.city).filter { x -> x.isNotBlank() }.joinToString(", ")
                        }
                    )
                }
                OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text(s.location) }, modifier = Modifier.fillMaxWidth())

                // Quick date stepper
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(onClick = { date = date.minusDays(1) }) { Text("-1j") }
                    Text(Formatters.localDate(date), fontWeight = FontWeight.Bold, color = KhedemtiColors.Navy)
                    OutlinedButton(onClick = { date = date.plusDays(1) }) { Text("+1j") }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = startHour,
                        onValueChange = { startHour = it },
                        label = { Text(s.startHour) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = duration,
                        onValueChange = { duration = it },
                        label = { Text(s.durationHours) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }

                SimpleDropdownSelector(
                    label = s.priority,
                    options = TaskPriority.all,
                    selectedOption = priority,
                    optionLabel = { priorityLabel(it, s) },
                    onSelect = { priority = it }
                )

                SimpleDropdownSelector(
                    label = s.status,
                    options = TaskStatus.all,
                    selectedOption = status,
                    optionLabel = { taskStatusLabel(it, s) },
                    onSelect = { status = it }
                )

                // Color tag selector
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(vertical = 4.dp)) {
                    KhedemtiColors.TaskTagPalette.forEachIndexed { idx, color ->
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(color)
                                .then(
                                    if (colorTag == idx) Modifier.border(3.dp, Color.Black, CircleShape) else Modifier
                                )
                                .clickable { colorTag = idx }
                        )
                    }
                }

                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text(s.description) }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (title.isNotBlank()) {
                    onSave(
                        WorkTaskEntity(
                            id = initial?.id ?: 0,
                            title = title.trim(),
                            description = description.trim(),
                            customerId = selectedCustomer?.id,
                            customerNameSnapshot = selectedCustomer?.name ?: initial?.customerNameSnapshot.orEmpty(),
                            devisId = initial?.devisId,
                            invoiceId = initial?.invoiceId,
                            scheduledEpochDay = date.toEpochDay(),
                            startHour = (startHour.toIntOrNull() ?: 9).coerceIn(6, 21),
                            durationHours = (duration.toIntOrNull() ?: 2).coerceIn(1, 12),
                            location = location.trim(),
                            priority = priority,
                            status = status,
                            colorTag = colorTag
                        )
                    )
                }
            }) { Text(s.save, fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(s.cancel) } }
    )
}

@Composable
private fun ReplanTaskDialog(
    task: WorkTaskEntity,
    onReplan: (LocalDate, Int) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    val originalDate = LocalDate.ofEpochDay(task.scheduledEpochDay)
    var targetDate by remember { mutableStateOf(originalDate.plusDays(1)) }
    var targetHour by remember { mutableStateOf(task.startHour.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(s.replanTaskTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(task.title, style = MaterialTheme.typography.titleSmall, color = KhedemtiColors.Navy)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = targetDate == originalDate.plusDays(1),
                        onClick = { targetDate = originalDate.plusDays(1) },
                        label = { Text(s.tomorrow, style = MaterialTheme.typography.labelSmall) }
                    )
                    FilterChip(
                        selected = targetDate == originalDate.plusDays(2),
                        onClick = { targetDate = originalDate.plusDays(2) },
                        label = { Text("+2j", style = MaterialTheme.typography.labelSmall) }
                    )
                    FilterChip(
                        selected = targetDate == originalDate.plusWeeks(1),
                        onClick = { targetDate = originalDate.plusWeeks(1) },
                        label = { Text("+7j", style = MaterialTheme.typography.labelSmall) }
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(onClick = { targetDate = targetDate.minusDays(1) }) { Text("-1j") }
                    Text(Formatters.localDate(targetDate), fontWeight = FontWeight.Bold, color = KhedemtiColors.Navy)
                    OutlinedButton(onClick = { targetDate = targetDate.plusDays(1) }) { Text("+1j") }
                }
                OutlinedTextField(
                    value = targetHour,
                    onValueChange = { targetHour = it },
                    label = { Text(s.startHour) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onReplan(targetDate, (targetHour.toIntOrNull() ?: task.startHour).coerceIn(6, 21))
            }) { Text(s.replan, fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(s.cancel) } }
    )
}
