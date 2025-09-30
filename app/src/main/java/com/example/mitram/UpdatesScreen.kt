// UpdatesScreen.kt

package com.example.mitram

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale
import androidx.compose.runtime.collectAsState
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import androidx.compose.material3.TextFieldDefaults
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdatesScreen(deepLinkUpdateId: String? = null) {
    val firestoreManager = remember { FirestoreManager() }
    val scope = rememberCoroutineScope()

    var selectedUpdate by remember { mutableStateOf<Update?>(null) }
    var isUpdatesAdmin by remember { mutableStateOf(false) }
    var showAddDialog by remember { mutableStateOf(false) }

    // State for admin actions
    var updateToEditOrDelete by remember { mutableStateOf<Update?>(null) }
    var showEditDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    // State for search functionality
    var searchQuery by remember { mutableStateOf("") }

    var currentUserId by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: ""
        firestoreManager.fetchUserRole { role ->
            isUpdatesAdmin = (role == "updatesAdmin")
        }
    }

    // NEW: Combine two flows to get updates with per-user read status
    val updatesAndReadIdsFlow = combine(
        firestoreManager.getUpdatesRealtime(),
        if (currentUserId.isNotEmpty()) {
            firestoreManager.getReadUpdateIdsRealtime(currentUserId)
        } else {
            flowOf(emptyList())
        }
    ) { allUpdates, readIds ->
        allUpdates.map { update ->
            update.copy(isRead = readIds.contains(update.id))
        }
    }

    val updates by updatesAndReadIdsFlow.collectAsState(initial = emptyList())

    // Filter updates based on search query
    val filteredUpdates = updates.filter {
        it.content.contains(searchQuery, ignoreCase = true)
    }

    // Use LaunchedEffect to handle the deep link ID
    LaunchedEffect(deepLinkUpdateId, updates) {
        if (deepLinkUpdateId != null && updates.isNotEmpty()) {
            val update = updates.find { it.id == deepLinkUpdateId }
            if (update != null) {
                selectedUpdate = update
                if (currentUserId.isNotEmpty()) {
                    firestoreManager.markUpdateAsRead(currentUserId, update.id)
                }
            }
        }
    }

    Crossfade(targetState = selectedUpdate, animationSpec = tween(500), label = "UpdatesScreenCrossfade") { update ->
        if (update == null) {
            UpdatesList(
                updates = filteredUpdates, // Pass filtered list
                isUpdatesAdmin = isUpdatesAdmin,
                searchQuery = searchQuery,
                onSearchQueryChange = { searchQuery = it },
                onUpdateClick = { clickedUpdate ->
                    scope.launch {
                        if (currentUserId.isNotEmpty()) {
                            firestoreManager.markUpdateAsRead(currentUserId, clickedUpdate.id)
                        }
                        selectedUpdate = clickedUpdate
                    }
                },
                onAddClick = {
                    showAddDialog = true
                },
                onEditClick = { updateToEdit ->
                    updateToEditOrDelete = updateToEdit
                    showEditDialog = true
                },
                onDeleteClick = { updateToDelete ->
                    updateToEditOrDelete = updateToDelete
                    showDeleteDialog = true
                }
            )
        } else {
            UpdateDetailScreen(update) {
                selectedUpdate = null
            }
        }
    }

    if (showAddDialog) {
        AddUpdateDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { newUpdateContent ->
                scope.launch {
                    val newUpdate = Update(content = newUpdateContent, timestamp = System.currentTimeMillis())
                    firestoreManager.addUpdate(newUpdate)
                    showAddDialog = false
                }
            }
        )
    }

    // Edit Dialog
    if (showEditDialog && updateToEditOrDelete != null) {
        EditUpdateDialog(
            update = updateToEditOrDelete!!,
            onDismiss = { showEditDialog = false },
            onConfirm = { editedContent ->
                scope.launch {
                    val editedUpdate = updateToEditOrDelete!!.copy(
                        content = editedContent,
                        timestamp = System.currentTimeMillis()
                    )
                    firestoreManager.updateUpdate(editedUpdate)
                    showEditDialog = false
                    updateToEditOrDelete = null
                }
            }
        )
    }

    // Delete Confirmation Dialog
    if (showDeleteDialog && updateToEditOrDelete != null) {
        DeleteConfirmationDialog(
            onDismiss = { showDeleteDialog = false },
            onConfirm = {
                scope.launch {
                    firestoreManager.deleteUpdate(updateToEditOrDelete!!.id)
                    showDeleteDialog = false
                    updateToEditOrDelete = null
                }
            }
        )
    }
}

@Composable
fun UpdatesList(
    updates: List<Update>,
    isUpdatesAdmin: Boolean,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onUpdateClick: (Update) -> Unit,
    onAddClick: () -> Unit,
    // Callbacks for admin actions
    onEditClick: (Update) -> Unit,
    onDeleteClick: (Update) -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // New search bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                placeholder = { Text("Search updates...") },
                leadingIcon = {
                    Icon(
                        Icons.Default.Search,
                        contentDescription = "Search Icon"
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(24.dp)
            )
            // End of new code

            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (updates.isEmpty()) {
                    item {
                        Text(
                            text = "No updates found.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.Gray,
                            modifier = Modifier.padding(top = 32.dp)
                        )
                    }
                } else {
                    items(updates) { update ->
                        UpdateCard(
                            update = update,
                            onCardClick = onUpdateClick,
                            isUpdatesAdmin = isUpdatesAdmin,
                            onEditClick = onEditClick,
                            onDeleteClick = onDeleteClick
                        )
                    }
                }
            }
        }
        AdminControls(isUpdatesAdmin, onAddClick)
    }
}

@Composable
fun UpdateCard(
    update: Update,
    onCardClick: (Update) -> Unit,
    isUpdatesAdmin: Boolean, // Admin flag
    onEditClick: (Update) -> Unit, // Edit callback
    onDeleteClick: (Update) -> Unit // Delete callback
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = { onCardClick(update) }),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = update.content,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = if (!update.isRead) FontWeight.Bold else FontWeight.Normal
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = getRelativeTime(update.timestamp),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }
            // This is the blue dot logic
            if (!update.isRead) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                        .padding(end = 8.dp)
                )
            }
            // Admin edit and delete buttons
            if (isUpdatesAdmin) {
                IconButton(onClick = { onEditClick(update) }) {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = "Edit Update",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(onClick = { onDeleteClick(update) }) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Delete Update",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
fun UpdateDetailScreen(update: Update, onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Back to Updates")
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Update Details",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        Text(
            text = update.content,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Text(
            text = "Sent: ${getDetailedTime(update.timestamp)}",
            style = MaterialTheme.typography.bodySmall,
            color = Color.Gray
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddUpdateDialog(onDismiss: () -> Unit, onConfirm: (String) -> Unit) {
    var updateContent by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add New Update") },
        text = {
            OutlinedTextField(
                value = updateContent,
                onValueChange = { updateContent = it },
                label = { Text("Update content") },
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(onClick = { onConfirm(updateContent) }) {
                Text("Add")
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

// Edit Update Dialog
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditUpdateDialog(
    update: Update,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var updateContent by remember { mutableStateOf(update.content) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Update") },
        text = {
            OutlinedTextField(
                value = updateContent,
                onValueChange = { updateContent = it },
                label = { Text("Update content") },
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(onClick = { onConfirm(updateContent) }) {
                Text("Save")
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

// Delete Confirmation Dialog
@Composable
fun DeleteConfirmationDialog(onDismiss: () -> Unit, onConfirm: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Confirm Deletion") },
        text = { Text("Are you sure you want to delete this update?") },
        confirmButton = {
            Button(onClick = onConfirm) {
                Text("Delete")
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

private fun getRelativeTime(timestamp: Long): String {
    val now = LocalDateTime.now()
    val updateTime = LocalDateTime.ofInstant(Instant.ofEpochMilli(timestamp), ZoneId.systemDefault())

    val daysBetween = ChronoUnit.DAYS.between(updateTime.toLocalDate(), now.toLocalDate())

    return when {
        daysBetween == 0L -> updateTime.format(DateTimeFormatter.ofPattern("h:mm a"))
        daysBetween == 1L -> "Yesterday"
        daysBetween < 7L -> updateTime.dayOfWeek.getDisplayName(java.time.format.TextStyle.FULL, Locale.getDefault())
        else -> updateTime.format(DateTimeFormatter.ofPattern("MMM d"))
    }
}

private fun getDetailedTime(timestamp: Long): String {
    val updateTime = LocalDateTime.ofInstant(Instant.ofEpochMilli(timestamp), ZoneId.systemDefault())
    return updateTime.format(DateTimeFormatter.ofPattern("EEEE, MMM d, yyyy, 'at' h:mm a"))
}