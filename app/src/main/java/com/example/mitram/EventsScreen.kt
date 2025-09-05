package com.example.mitram

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlin.collections.List
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import java.time.Instant
import java.time.ZoneId
import android.util.Log
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.example.mitram.AdminControls

// This function now calls FirestoreManager directly, removing the need for a callback
suspend fun fetchUserRole(): String {
    val firestoreManager = FirestoreManager()
    return firestoreManager.fetchUserRole()
}

// =================== Events Screen ===================

data class CalendarItem(
    val title: String,
    val type: String,
    val description: String,
    val color: Color
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun EventsScreen() {
    val tabs = listOf("Upcoming Events", "Calendar")
    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState(initialPage = 0) { tabs.size }
    var selectedTab by remember { mutableStateOf(0) }
    var isEventsAdmin by remember { mutableStateOf(false) }

    val firestoreManager = remember { FirestoreManager() }
    var events by remember { mutableStateOf<List<AppEvent>>(emptyList()) }

    fun refreshEvents() {
        scope.launch {
            events = firestoreManager.getEvents()
        }
    }

    LaunchedEffect(Unit) {
        val role = fetchUserRole()
        isEventsAdmin = (role == "eventsAdmin")
        refreshEvents()
    }

    LaunchedEffect(pagerState.currentPage) {
        selectedTab = pagerState.currentPage
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            indicator = { tabPositions ->
                TabRowDefaults.Indicator(
                    modifier = Modifier
                        .tabIndicatorOffset(tabPositions[selectedTab])
                        .height(3.dp),
                    color = Color.White
                )
            }
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = {
                        scope.launch {
                            pagerState.animateScrollToPage(index)
                        }
                    },
                    text = { Text(title) }
                )
            }
        }
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f)
        ) { page ->
            when (page) {
                0 -> UpcomingEventsScreen(isEventsAdmin, events, firestoreManager, ::refreshEvents)
                1 -> CalendarScreen(isEventsAdmin, events, firestoreManager, ::refreshEvents)
            }
        }
    }
}

// ===================== Upcoming Events Tab =====================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpcomingEventsScreen(
    isEventsAdmin: Boolean,
    events: List<AppEvent>,
    firestoreManager: FirestoreManager,
    onRefresh: () -> Unit
) {
    var selectedEventForEdit by remember { mutableStateOf<AppEvent?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }
    var searchText by remember { mutableStateOf("") }
    // New state for delete confirmation
    var showDeleteDialog by remember { mutableStateOf(false) }
    var eventToDelete by remember { mutableStateOf<AppEvent?>(null) }

    val filteredEvents = events.filter { event ->
        event.name.contains(searchText, ignoreCase = true) ||
                event.description.contains(searchText, ignoreCase = true) ||
                event.location.contains(searchText, ignoreCase = true)
    }

    val scope = rememberCoroutineScope()

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            OutlinedTextField(
                value = searchText,
                onValueChange = { searchText = it },
                label = { Text("Search Events...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search Icon") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                singleLine = true,
                shape = RoundedCornerShape(24.dp)
            )

            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (filteredEvents.isEmpty()) {
                    item {
                        Text(
                            text = "No upcoming events found.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.Gray,
                            modifier = Modifier.padding(top = 32.dp)
                        )
                    }
                } else {
                    items(filteredEvents) { event ->
                        EventCard(
                            event = event,
                            isEventsAdmin = isEventsAdmin,
                            onEditClick = { selectedEventForEdit = event },
                            onDeleteClick = {
                                eventToDelete = event
                                showDeleteDialog = true
                            }
                        )
                    }
                }
            }
        }

        AdminControls(isEventsAdmin) {
            showAddDialog = true
        }
    }

    if (showAddDialog || selectedEventForEdit != null) {
        AddEditEventDialog(
            eventToEdit = selectedEventForEdit,
            onDismiss = {
                showAddDialog = false
                selectedEventForEdit = null
            },
            onConfirm = { event ->
                scope.launch {
                    if (event.id.isEmpty()) {
                        firestoreManager.addEvent(event)
                    } else {
                        firestoreManager.updateEvent(event)
                    }
                    onRefresh()
                }
                showAddDialog = false
                selectedEventForEdit = null
            }
        )
    }

    // The corrected delete confirmation dialog
    if (showDeleteDialog && eventToDelete != null) {
        val eventIdToDelete = eventToDelete!!.id
        AlertDialog(
            onDismissRequest = {
                showDeleteDialog = false
                eventToDelete = null
            },
            title = {
                Text(text = "Confirm Deletion")
            },
            text = {
                Text(text = "Are you sure you want to delete the event \"${eventToDelete?.name}\"? This action cannot be undone.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        scope.launch {
                            firestoreManager.deleteEvent(eventIdToDelete)
                            onRefresh()
                        }
                        showDeleteDialog = false
                        eventToDelete = null
                    }
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        eventToDelete = null
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun EventCard(event: AppEvent, isEventsAdmin: Boolean, onEditClick: () -> Unit, onDeleteClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = event.name,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                if (isEventsAdmin) {
                    IconButton(onClick = onEditClick) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit Event")
                    }
                    IconButton(onClick = onDeleteClick) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete Event", tint = Color.Red)
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "Date: ${event.date}", style = MaterialTheme.typography.bodyMedium)
            Text(text = "Time: ${event.time}", style = MaterialTheme.typography.bodyMedium)
            Text(text = "Location: ${event.location}", style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = event.description, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditEventDialog(
    eventToEdit: AppEvent?,
    onDismiss: () -> Unit,
    onConfirm: (AppEvent) -> Unit
) {
    var name by remember { mutableStateOf(eventToEdit?.name ?: "") }
    var description by remember { mutableStateOf(eventToEdit?.description ?: "") }
    var time by remember { mutableStateOf(eventToEdit?.time ?: "") }
    var location by remember { mutableStateOf(eventToEdit?.location ?: "") }

    // State for the Date Picker
    var showDatePickerDialog by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()
    var selectedDateMillis by remember { mutableStateOf<Long?>(null) }
    var dateText by remember { mutableStateOf(eventToEdit?.date ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = if (eventToEdit == null) "Add New Event" else "Edit Event") },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Event Name") })
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") })
                Spacer(modifier = Modifier.height(8.dp))
                // This is the modified date field with the date picker
                OutlinedTextField(
                    value = dateText,
                    onValueChange = {}, // Read-only
                    label = { Text("Date (DD/MM/YYYY)") },
                    readOnly = true,
                    trailingIcon = {
                        IconButton(onClick = { showDatePickerDialog = true }) {
                            Icon(Icons.Default.CalendarToday, contentDescription = "Select Date")
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = time, onValueChange = { time = it }, label = { Text("Time (e.g., 10:00 AM)") })
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("Location") })
            }
        },
        confirmButton = {
            Button(onClick = {
                val newEvent = (eventToEdit ?: AppEvent(id = "")).copy(
                    name = name,
                    description = description,
                    date = dateText,
                    time = time,
                    location = location
                )
                onConfirm(newEvent)
            }) {
                Text("Save")
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )

    // Date Picker Dialog
    if (showDatePickerDialog) {
        DatePickerDialog(
            onDismissRequest = { showDatePickerDialog = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        selectedDateMillis = datePickerState.selectedDateMillis
                        selectedDateMillis?.let {
                            val instant = Instant.ofEpochMilli(it)
                            val localDate = instant.atZone(ZoneId.systemDefault()).toLocalDate()
                            dateText = localDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                        }
                        showDatePickerDialog = false
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePickerDialog = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    isEventsAdmin: Boolean,
    events: List<AppEvent>,
    firestoreManager: FirestoreManager,
    onRefresh: () -> Unit
) {
    val today = LocalDate.now()
    var currentMonth by remember { mutableStateOf(today.withDayOfMonth(1)) }
    var selectedDate by remember { mutableStateOf<LocalDate?>(null) }
    var selectedEventForEdit by remember { mutableStateOf<AppEvent?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    // State for delete confirmation
    var showDeleteDialog by remember { mutableStateOf(false) }
    var eventToDelete by remember { mutableStateOf<AppEvent?>(null) }

    val calendarData = remember(events) {
        val map = mutableMapOf<LocalDate, MutableList<AppEvent>>()
        events.forEach { event ->
            val date = try {
                LocalDate.parse(event.date, DateTimeFormatter.ofPattern("dd/MM/yyyy"))
            } catch (e: Exception) {
                null
            }
            if (date != null) {
                val list = map.getOrPut(date) { mutableListOf() }
                list.add(event)
            }
        }
        map
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { currentMonth = currentMonth.minusMonths(1) }) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Previous Month")
            }
            Text(
                text = currentMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy")),
                style = MaterialTheme.typography.headlineSmall
            )
            IconButton(onClick = { currentMonth = currentMonth.plusMonths(1) }) {
                Icon(Icons.Default.ArrowForward, contentDescription = "Next Month")
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            DayOfWeek.values().forEach { dayOfWeek ->
                Text(
                    text = dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()),
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))

        val daysInMonth = currentMonth.lengthOfMonth()
        val firstDayOfMonth = currentMonth.withDayOfMonth(1)
        val firstDayOfWeek = (firstDayOfMonth.dayOfWeek.value % 7)
        val daysList = (1..firstDayOfWeek).map { 0 } + (1..daysInMonth).toList()

        LazyVerticalGrid(
            columns = GridCells.Fixed(7),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.height(300.dp)
        ) {
            items(daysList) { day ->
                if (day > 0) {
                    val date = currentMonth.withDayOfMonth(day)
                    val isToday = date == today
                    val hasEvents = calendarData.containsKey(date)
                    val eventColor = if (hasEvents) MaterialTheme.colorScheme.primary else null

                    DayCell(
                        day = day,
                        isToday = isToday,
                        hasEvent = hasEvents,
                        eventColor = eventColor,
                        onClick = {
                            selectedDate = date
                        }
                    )
                } else {
                    Spacer(modifier = Modifier.size(40.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        selectedDate?.let { date ->
            val eventsForDate = calendarData[date] ?: emptyList()
            EventListForDate(
                date = date,
                events = eventsForDate,
                isEventsAdmin = isEventsAdmin,
                onEditClick = { selectedEventForEdit = it },
                onDeleteClick = {
                    eventToDelete = it
                    showDeleteDialog = true
                }
            )
        }
    }

    if (showAddDialog || selectedEventForEdit != null) {
        AddEditEventDialog(
            eventToEdit = selectedEventForEdit,
            onDismiss = {
                showAddDialog = false
                selectedEventForEdit = null
            },
            onConfirm = { event ->
                scope.launch {
                    if (event.id.isEmpty()) {
                        firestoreManager.addEvent(event)
                    } else {
                        firestoreManager.updateEvent(event)
                    }
                    onRefresh()
                }
                showAddDialog = false
                selectedEventForEdit = null
            }
        )
    }

    // The corrected delete confirmation dialog
    if (showDeleteDialog && eventToDelete != null) {
        val eventIdToDelete = eventToDelete!!.id
        AlertDialog(
            onDismissRequest = {
                showDeleteDialog = false
                eventToDelete = null
            },
            title = {
                Text(text = "Confirm Deletion")
            },
            text = {
                Text(text = "Are you sure you want to delete the event \"${eventToDelete?.name}\"? This action cannot be undone.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        scope.launch {
                            firestoreManager.deleteEvent(eventIdToDelete)
                            onRefresh()
                        }
                        showDeleteDialog = false
                        eventToDelete = null
                    }
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        eventToDelete = null
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun EventListForDate(
    date: LocalDate,
    events: List<AppEvent>,
    isEventsAdmin: Boolean,
    onEditClick: (AppEvent) -> Unit,
    onDeleteClick: (AppEvent) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()) // Applied here
            .padding(top = 8.dp)
    ) {
        Text(
            text = "Events on ${date.format(DateTimeFormatter.ofPattern("EEE, MMM d"))}",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        if (events.isEmpty()) {
            Text("No events scheduled for this day.")
        } else {
            events.forEach { item ->
                EventDetailCard(
                    item = item,
                    isEventsAdmin = isEventsAdmin,
                    onEditClick = onEditClick,
                    onDeleteClick = onDeleteClick
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun DayCell(day: Int, isToday: Boolean, hasEvent: Boolean, eventColor: Color?, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(if (isToday) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = day.toString(),
            style = MaterialTheme.typography.bodyLarge,
            color = if (isToday) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
        )
        if (hasEvent) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(eventColor ?: MaterialTheme.colorScheme.primary)
                    .align(Alignment.BottomCenter)
                    .offset(y = (-4).dp)
            )
        }
    }
}

@Composable
fun EventDetailCard(
    item: AppEvent,
    isEventsAdmin: Boolean,
    onEditClick: (AppEvent) -> Unit,
    onDeleteClick: (AppEvent) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${item.date} at ${item.time}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
                Text(
                    text = item.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }
            if (isEventsAdmin) {
                IconButton(onClick = { onEditClick(item) }) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit Event")
                }
                IconButton(onClick = { onDeleteClick(item) }) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete Event", tint = Color.Red)
                }
            }
        }
    }
}