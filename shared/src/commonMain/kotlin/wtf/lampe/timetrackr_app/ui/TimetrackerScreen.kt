package wtf.lampe.timetrackr_app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.drop
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import wtf.lampe.timetrackr_app.model.EntryDate
import wtf.lampe.timetrackr_app.model.EntryTime
import wtf.lampe.timetrackr_app.platform.nowTime
import wtf.lampe.timetrackr_app.model.PresetLabels
import wtf.lampe.timetrackr_app.model.RunningEntry
import wtf.lampe.timetrackr_app.model.YearMonth
import wtf.lampe.timetrackr_app.model.TimeEntry
import wtf.lampe.timetrackr_app.model.WorkGoal

private enum class Tab { Track, Data }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimetrackerScreen(viewModel: TimetrackerViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var tab by remember { mutableStateOf(Tab.Track) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = if (tab == Tab.Track) "TimeTrackR" else "Data",
                        fontWeight = FontWeight.Bold,
                    )
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                ),
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = tab == Tab.Track,
                    onClick = { tab = Tab.Track },
                    icon = { Text("⏱") },
                    label = { Text("Track") },
                )
                NavigationBarItem(
                    selected = tab == Tab.Data,
                    onClick = { tab = Tab.Data },
                    icon = { Text("⇄") },
                    label = { Text("Data") },
                )
            }
        },
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when (tab) {
                Tab.Track -> TrackScreen(state, viewModel)
                Tab.Data -> DataScreen(state, viewModel)
            }
            ToastBar(
                message = state.message,
                undoAvailable = state.undoAvailable,
                onUndo = viewModel::undoDelete,
                onDismiss = viewModel::consumeMessage,
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
    }
}

@Composable
private fun TrackScreen(state: UiState, viewModel: TimetrackerViewModel) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = state.todayDate.format(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            if (state.todayEntries.size >= 2) {
                FilledTonalButton(
                    onClick = viewModel::combineToday,
                    enabled = state.running == null,
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
                ) { Text("Combine all") }
            }
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            if (state.todayEntries.isEmpty() && state.running == null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "No entries today.\nTap Start to track time.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(state.todayEntries, key = { it.id }) { entry ->
                        EntryRow(
                            entry = entry,
                            onEditStart = { viewModel.updateEntryStart(entry, it) },
                            onEditEnd = { viewModel.updateEntryEnd(entry, it) },
                            onEditLabel = { viewModel.updateEntryLabel(entry, it) },
                            onDelete = { viewModel.deleteEntry(entry) },
                        )
                    }
                    state.running?.let { running ->
                        item(key = "running") {
                            RunningRow(
                                running = running,
                                elapsedMillis = state.elapsedMillis,
                                onEditStart = viewModel::updateRunningStart,
                            )
                        }
                    }
                }
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(top = 8.dp, bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            LabelPicker(
                selectedLabel = state.selectedLabel,
                onSelect = viewModel::selectLabel,
            )

            if (state.todayEntries.isNotEmpty() || state.running != null) {
                val runningMinutes = (state.elapsedMillis / 60_000).toInt()
                DailyGoalBar(
                    totalMinutes = state.todayEntries.sumOf { it.end.minutesOfDay - it.start.minutesOfDay } + runningMinutes,
                    entryCount = state.todayEntries.size + if (state.running != null) 1 else 0,
                )
            }

            val running = state.running
            val interaction = remember { MutableInteractionSource() }
            val pressed by interaction.collectIsPressedAsState()
            val restRadius = if (running != null) 22.dp else 34.dp
            val cornerRadius by animateDpAsState(
                targetValue = if (pressed) 12.dp else restRadius,
                label = "buttonCorner",
            )
            Button(
                onClick = viewModel::toggleTracking,
                modifier = Modifier.fillMaxWidth().height(68.dp),
                shape = RoundedCornerShape(cornerRadius),
                interactionSource = interaction,
                colors = if (running != null) {
                    ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                } else {
                    ButtonDefaults.buttonColors()
                },
            ) {
                Text(
                    text = if (running != null) "⏹  Stop" else "▶  Start",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun DailyGoalBar(totalMinutes: Int, entryCount: Int) {
    val goal = WorkGoal.goalMinutes(entryCount)
    val fraction = WorkGoal.fraction(totalMinutes, entryCount)
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = WorkGoal.formatGoal(totalMinutes),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = "Goal ${WorkGoal.formatGoal(goal)}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        LinearProgressIndicator(
            progress = { fraction },
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            modifier = Modifier.fillMaxWidth().height(14.dp).clip(RoundedCornerShape(7.dp)),
        )
    }
}

@Composable
private fun LabelPicker(selectedLabel: String, onSelect: (String) -> Unit, stretchQuickChips: Boolean = true) {
    var menuOpen by remember { mutableStateOf(false) }
    val moreLabel = if (selectedLabel in PresetLabels.quick) "More ▾" else selectedLabel
    val rowModifier = if (stretchQuickChips) {
        Modifier.fillMaxWidth()
    } else {
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
    }
    Row(
        modifier = rowModifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box {
            FilterChip(
                selected = selectedLabel !in PresetLabels.quick,
                onClick = { menuOpen = true },
                label = { Text(moreLabel, maxLines = 1) },
            )
            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                PresetLabels.all.filter { it !in PresetLabels.quick }.forEach { label ->
                    DropdownMenuItem(
                        text = { Text(label) },
                        onClick = {
                            onSelect(label)
                            menuOpen = false
                        },
                    )
                }
            }
        }
        PresetLabels.quick.reversed().forEach { label ->
            FilterChip(
                selected = selectedLabel == label,
                onClick = { onSelect(label) },
                label = { Text(label, maxLines = 1) },
                modifier = if (stretchQuickChips) Modifier.weight(1f) else Modifier,
            )
        }
    }
}

@Composable
private fun RunningRow(running: RunningEntry, elapsedMillis: Long, onEditStart: (EntryTime) -> Unit) {
    var showStartPicker by remember { mutableStateOf(false) }
    Card(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val pulse = rememberInfiniteTransition(label = "rec")
            val dotAlpha by pulse.animateFloat(
                initialValue = 0.3f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse),
                label = "recAlpha",
            )
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.error.copy(alpha = dotAlpha)),
            )
            Text(
                text = "${running.start.format()}–now",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier
                    .width(124.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .clickable { showStartPicker = true }
                    .padding(4.dp),
            )
            Text(
                text = running.label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                maxLines = 1,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = formatElapsed(elapsedMillis),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
    }

    if (showStartPicker) {
        TimePickerDialog(
            initial = running.start,
            maxTime = nowTime(),
            onPicked = { onEditStart(it); showStartPicker = false },
            onDismiss = { showStartPicker = false },
        )
    }
}

@Composable
private fun DataScreen(state: UiState, viewModel: TimetrackerViewModel) {
    var selectedDate by remember { mutableStateOf<EntryDate?>(null) }
    val entriesByDate = state.monthDays.associate { it.date to it.entries }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            TextButton(onClick = viewModel::showPreviousMonth) { Text("‹ Prev") }
            Text(
                text = state.selectedMonth.displayName(),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            TextButton(onClick = viewModel::showNextMonth) { Text("Next ›") }
        }

        CalendarView(
            month = state.selectedMonth,
            today = state.todayDate,
            datesWithEntries = entriesByDate.keys,
            modifier = Modifier.weight(1f).fillMaxWidth().padding(16.dp),
            onDayClick = { date -> selectedDate = date },
        )

        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedButton(onClick = viewModel::importCsv, modifier = Modifier.weight(1f)) { Text("Import CSV") }
            Button(onClick = viewModel::exportMonth, modifier = Modifier.weight(1f)) { Text("Export CSV") }
        }
    }

    selectedDate?.let { date ->
        DayEntriesSheet(
            date = date,
            entries = entriesByDate[date] ?: emptyList(),
            onEditStart = { entry, time -> viewModel.updateEntryStart(entry, time) },
            onEditEnd = { entry, time -> viewModel.updateEntryEnd(entry, time) },
            onEditLabel = { entry, label -> viewModel.updateEntryLabel(entry, label) },
            onDelete = { entry -> viewModel.deleteEntry(entry) },
            onDismiss = { selectedDate = null },
        )
    }
}

@Composable
private fun CalendarView(
    month: YearMonth,
    today: EntryDate,
    datesWithEntries: Set<EntryDate>,
    modifier: Modifier = Modifier,
    onDayClick: (EntryDate) -> Unit,
) {
    val daysInMonth = EntryDate.daysInMonth(month.year, month.month)
    val leading = EntryDate(month.year, month.month, 1).dayOfWeek() - 1
    val totalCells = leading + daysInMonth
    val weeks = (totalCells + 6) / 7

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(modifier = Modifier.fillMaxWidth()) {
            listOf("Mo", "Tu", "We", "Th", "Fr", "Sa", "Su").forEach { label ->
                Text(
                    label,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        for (week in 0 until weeks) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for (col in 0 until 7) {
                    val index = week * 7 + col
                    val dayNum = index - leading + 1
                    if (dayNum in 1..daysInMonth) {
                        val date = EntryDate(month.year, month.month, dayNum)
                        DayCell(
                            day = dayNum,
                            hasEntries = date in datesWithEntries,
                            isToday = date == today,
                            modifier = Modifier.weight(1f),
                            onClick = { onDayClick(date) },
                        )
                    } else {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun DayCell(
    day: Int,
    hasEntries: Boolean,
    isToday: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(10.dp)
    val background = if (hasEntries) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(shape)
            .background(background)
            .then(
                if (isToday) Modifier.border(2.dp, MaterialTheme.colorScheme.secondary, shape) else Modifier,
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            day.toString(),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = if (hasEntries) FontWeight.Bold else FontWeight.Normal,
            color = if (hasEntries) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DayEntriesSheet(
    date: EntryDate,
    entries: List<TimeEntry>,
    onEditStart: (TimeEntry, EntryTime) -> Unit,
    onEditEnd: (TimeEntry, EntryTime) -> Unit,
    onEditLabel: (TimeEntry, String) -> Unit,
    onDelete: (TimeEntry) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                date.format(),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 8.dp, bottom = 8.dp),
            )
            if (entries.isEmpty()) {
                Text(
                    "No entries on this day.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 8.dp),
                )
            } else {
                entries.forEach { entry ->
                    EntryRow(
                        entry = entry,
                        onEditStart = { onEditStart(entry, it) },
                        onEditEnd = { onEditEnd(entry, it) },
                        onEditLabel = { onEditLabel(entry, it) },
                        onDelete = { onDelete(entry) },
                    )
                }
            }
        }
    }
}

@Composable
private fun DeleteSwipeBackground(direction: SwipeToDismissBoxValue, corner: Dp) {
    val alignment = if (direction == SwipeToDismissBoxValue.StartToEnd) Alignment.CenterStart else Alignment.CenterEnd
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(corner))
            .background(MaterialTheme.colorScheme.error)
            .padding(horizontal = 24.dp),
        contentAlignment = alignment,
    ) {
        Text(
            text = "Delete 🗑",
            color = MaterialTheme.colorScheme.onError,
            fontWeight = FontWeight.Bold,
        )
    }
}

private enum class RowPicker { Start, End, Type }

@Composable
private fun EntryRow(
    entry: TimeEntry,
    onEditStart: (EntryTime) -> Unit,
    onEditEnd: (EntryTime) -> Unit,
    onEditLabel: (String) -> Unit,
    onDelete: () -> Unit,
) {
    var picker by remember { mutableStateOf<RowPicker?>(null) }
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { target ->
            if (target != SwipeToDismissBoxValue.Settled) {
                onDelete()
                true
            } else {
                false
            }
        },
    )
    val swipeFraction = (dismissState.progress.coerceIn(0f, 1f)).takeIf {
        dismissState.dismissDirection != SwipeToDismissBoxValue.Settled
    } ?: 0f
    val cardCorner = lerp(20.dp, 36.dp, swipeFraction)
    SwipeToDismissBox(
        state = dismissState,
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(cardCorner)),
        backgroundContent = { DeleteSwipeBackground(dismissState.dismissDirection, cardCorner) },
    ) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(cardCorner),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(modifier = Modifier.width(124.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = entry.start.format(),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clip(RoundedCornerShape(6.dp)).clickable { picker = RowPicker.Start }.padding(4.dp),
                )
                Text(text = "–", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                Text(
                    text = entry.end.format(),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clip(RoundedCornerShape(6.dp)).clickable { picker = RowPicker.End }.padding(4.dp),
                )
            }
            Text(
                text = entry.label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                modifier = Modifier.weight(1f).clip(RoundedCornerShape(6.dp)).clickable { picker = RowPicker.Type }.padding(4.dp),
            )
            Text(
                text = formatDuration(entry.end.minutesOfDay - entry.start.minutesOfDay),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
    }

    when (picker) {
        RowPicker.Start -> TimePickerDialog(
            initial = entry.start,
            onPicked = { onEditStart(it); picker = null },
            onDismiss = { picker = null },
        )
        RowPicker.End -> TimePickerDialog(
            initial = entry.end,
            onPicked = { onEditEnd(it); picker = null },
            onDismiss = { picker = null },
        )
        RowPicker.Type -> TypePickerDialog(
            selected = entry.label,
            onSelect = { onEditLabel(it); picker = null },
            onDismiss = { picker = null },
        )
        null -> Unit
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimePickerDialog(
    initial: EntryTime,
    maxTime: EntryTime? = null,
    onPicked: (EntryTime) -> Unit,
    onDismiss: () -> Unit,
) {
    val pickerState = rememberTimePickerState(initialHour = initial.hour, initialMinute = initial.minute, is24Hour = true)
    val haptics = LocalHapticFeedback.current
    LaunchedEffect(pickerState) {
        snapshotFlow { pickerState.hour to pickerState.minute }
            .drop(1)
            .collect { haptics.performHapticFeedback(HapticFeedbackType.SegmentTick) }
    }
    val isFutureSelection = maxTime != null && EntryTime(pickerState.hour, pickerState.minute) > maxTime
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = { onPicked(EntryTime(pickerState.hour, pickerState.minute)) },
                enabled = !isFutureSelection,
            ) { Text("OK") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        text = {
            Column {
                TimePicker(state = pickerState)
                if (isFutureSelection) {
                    Text(
                        text = "Cannot be in the future",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
    )
}

@Composable
private fun TypePickerDialog(selected: String, onSelect: (String) -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        title = { Text("Select type") },
        text = { LabelPicker(selectedLabel = selected, onSelect = onSelect, stretchQuickChips = false) },
    )
}

@Composable
private fun ToastBar(
    message: String?,
    undoAvailable: Boolean,
    onUndo: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var lastMessage by remember { mutableStateOf(message) }
    LaunchedEffect(message) {
        if (message != null) {
            lastMessage = message
            delay(3_500)
            onDismiss()
        }
    }
    AnimatedVisibility(
        visible = message != null,
        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
        modifier = modifier,
    ) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.inverseSurface),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp).fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.padding(start = 16.dp, end = 8.dp, top = 10.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = lastMessage ?: "",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.inverseOnSurface,
                    modifier = Modifier.weight(1f),
                )
                if (undoAvailable) {
                    TextButton(onClick = onUndo) {
                        Text(
                            text = "Undo",
                            color = MaterialTheme.colorScheme.inversePrimary,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}

private fun formatDuration(minutes: Int): String {
    val hours = minutes / 60
    val mins = minutes % 60
    return if (hours > 0) "${hours}h ${mins}m" else "${mins}m"
}

private fun formatElapsed(millis: Long): String {
    val totalSeconds = millis / 1000
    val h = totalSeconds / 3600
    val m = (totalSeconds % 3600) / 60
    val s = totalSeconds % 60
    return "${pad(h)}:${pad(m)}:${pad(s)}"
}

private fun pad(value: Long): String = if (value < 10) "0$value" else value.toString()
