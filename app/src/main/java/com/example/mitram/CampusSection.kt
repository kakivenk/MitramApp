package com.example.mitram

import android.content.Intent
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
//import androidx.compose.foundation.shape.RoundedCornerShape
//import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import com.example.mitram.FirestoreManager
import com.example.mitram.Complaint
import java.text.SimpleDateFormat
import java.util.*
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextOverflow
//import com.google.firebase.auth.FirebaseAuth
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.Instant
import java.time.ZoneId
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FindInPage
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.mitram.LostFoundItem
import kotlinx.coroutines.launch
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType

// =================== Campus Section ===================
 // Import FirestoreManager

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun CampusScreen() {
    val tabs = listOf("Map", "Contact", "Complain", "Lost & Found", "Professors")
    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState(initialPage = 0) { tabs.size }
    var selectedTab by remember { mutableStateOf(0) }

    val firestoreManager = remember { FirestoreManager() }

    LaunchedEffect(pagerState.currentPage) {
        selectedTab = pagerState.currentPage
    }

    Column(modifier = Modifier.fillMaxSize()) {
        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            edgePadding = 0.dp,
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
                    text = {
                        Text(
                            text = title,
                            textAlign = TextAlign.Center,
                            maxLines = 1
                        )
                    }
                )
            }
        }
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f)
        ) { page ->
            when (page) {
                0 -> CampusMapScreen()
                1 -> ContactInfoScreen()
                2 -> ComplaintsScreen()
                3 -> LostAndFoundScreen(firestoreManager = firestoreManager)
                4 -> ProfessorCabinsScreen()
            }
        }
    }
}

// Data class and composable for Campus Map Screen
data class CampusLocation(
    val name: String,
    val description: String,
    val color: Color
)

@Composable
fun CampusMapScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Updates in Progress",
            style = MaterialTheme.typography.headlineSmall,
            color = Color.Gray
        )
    }
}

@Composable
fun MapPin(location: CampusLocation, modifier: Modifier, isSelected: Boolean, onClick: (CampusLocation) -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clickable { onClick(location) }
    ) {
        Icon(
            Icons.Default.LocationOn,
            contentDescription = null,
            tint = if (isSelected) MaterialTheme.colorScheme.primary else location.color,
            modifier = Modifier.size(32.dp)
        )
        Text(
            text = location.name,
            style = MaterialTheme.typography.labelSmall,
            color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Black
        )
    }
}

@Composable
fun LocationCard(location: CampusLocation, isSelected: Boolean, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(if (isSelected) 8.dp else 2.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(location.color)
            )
            Spacer(modifier = Modifier.size(16.dp))
            Text(
                text = location.name,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// Data class and composable for Contact Info Screen
// ... all your existing imports

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactInfoScreen() {
    val firestoreManager = remember { FirestoreManager() }
    val contacts by firestoreManager.getContactsRealtime().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var isAdmin by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        firestoreManager.fetchUserRole { role ->
            isAdmin = role == "campusAdmin"
        }
    }

    var searchText by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var contactToEditOrDelete by remember { mutableStateOf<Contact?>(null) }

    val filteredContacts = contacts.filter { contact ->
        contact.name.contains(searchText, ignoreCase = true) ||
                contact.role.contains(searchText, ignoreCase = true) ||
                contact.phone.contains(searchText, ignoreCase = true) ||
                contact.email.contains(searchText, ignoreCase = true)
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            if (isAdmin) {
                FloatingActionButton(onClick = { showAddDialog = true }) {
                    Icon(Icons.Default.Add, contentDescription = "Add Contact")
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            OutlinedTextField(
                value = searchText,
                onValueChange = { searchText = it },
                label = { Text("Search Contacts...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search Icon") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                singleLine = true,
                shape = RoundedCornerShape(24.dp)
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (filteredContacts.isEmpty()) {
                    item {
                        Text(
                            text = "No contacts found.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.Gray,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 32.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    items(filteredContacts) { contact ->
                        ContactCard(
                            contact = contact,
                            isAdmin = isAdmin,
                            onEdit = {
                                contactToEditOrDelete = contact
                                showEditDialog = true
                            },
                            onDelete = {
                                contactToEditOrDelete = contact
                                showDeleteDialog = true
                            }
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddContactDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { name, role, phone, email ->
                scope.launch {
                    try {
                        firestoreManager.addContact(Contact(name = name, role = role, phone = phone, email = email))
                        snackbarHostState.showSnackbar("Contact added successfully")
                    } catch (e: Exception) {
                        snackbarHostState.showSnackbar("Failed to add contact: ${e.message}")
                    }
                    showAddDialog = false
                }
            }
        )
    }

    if (showEditDialog && contactToEditOrDelete != null) {
        EditContactDialog(
            contact = contactToEditOrDelete!!,
            onDismiss = {
                showEditDialog = false
                contactToEditOrDelete = null
            },
            onConfirm = { name, role, phone, email ->
                val idToUpdate = contactToEditOrDelete!!.id
                scope.launch {
                    try {
                        val updatedContact = Contact(id = idToUpdate, name = name, role = role, phone = phone, email = email)
                        firestoreManager.updateContact(updatedContact)
                        snackbarHostState.showSnackbar("Contact updated successfully")
                    } catch (e: Exception) {
                        snackbarHostState.showSnackbar("Failed to update contact: ${e.message}")
                    }
                    showEditDialog = false
                    contactToEditOrDelete = null
                }
            }
        )
    }

    if (showDeleteDialog && contactToEditOrDelete != null) {
        DeleteContactDialog(
            contact = contactToEditOrDelete!!,
            onDismiss = {
                showDeleteDialog = false
                contactToEditOrDelete = null
            },
            onConfirmDelete = {
                scope.launch {
                    try {
                        firestoreManager.deleteContact(contactToEditOrDelete!!.id)
                        snackbarHostState.showSnackbar("Contact deleted successfully")
                    } catch (e: Exception) {
                        snackbarHostState.showSnackbar("Failed to delete contact: ${e.message}")
                    }
                    showDeleteDialog = false
                    contactToEditOrDelete = null
                }
            }
        )
    }
}

@Composable
fun ContactCard(contact: Contact, isAdmin: Boolean, onEdit: () -> Unit, onDelete: () -> Unit) {
    val context = LocalContext.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(2.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = contact.role,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = contact.name,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable {
                        val intent = Intent(Intent.ACTION_DIAL).apply {
                            data = Uri.parse("tel:${contact.phone}")
                        }
                        context.startActivity(intent)
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Phone,
                        contentDescription = "Phone",
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = contact.phone)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable {
                        val intent = Intent(Intent.ACTION_SENDTO).apply {
                            data = Uri.parse("mailto:${contact.email}")
                        }
                        context.startActivity(intent)
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Email,
                        contentDescription = "Email",
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = contact.email)
                }
            }
            if (isAdmin) {
                Row {
                    IconButton(onClick = onEdit) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit Contact",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete Contact",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddContactDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add New Contact") },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                )
                OutlinedTextField(
                    value = role,
                    onValueChange = { role = it },
                    label = { Text("Role") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotEmpty() && role.isNotEmpty() && phone.isNotEmpty() && email.isNotEmpty()) {
                        onConfirm(name, role, phone, email)
                    }
                }
            ) {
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditContactDialog(
    contact: Contact,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf(contact.name) }
    var role by remember { mutableStateOf(contact.role) }
    var phone by remember { mutableStateOf(contact.phone) }
    var email by remember { mutableStateOf(contact.email) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Contact") },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                )
                OutlinedTextField(
                    value = role,
                    onValueChange = { role = it },
                    label = { Text("Role") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotEmpty() && role.isNotEmpty() && phone.isNotEmpty() && email.isNotEmpty()) {
                        onConfirm(name, role, phone, email)
                    }
                }
            ) {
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

@Composable
fun DeleteContactDialog(
    contact: Contact,
    onDismiss: () -> Unit,
    onConfirmDelete: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Delete Contact") },
        text = { Text("Are you sure you want to delete the contact for ${contact.name} (${contact.role})?") },
        confirmButton = {
            Button(onClick = onConfirmDelete) {
                Text("Delete", color = Color.White)
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

// Define the data class outside the Composable functions
//data class Complaint(
//    val id: String,
//    val userId: String,
//    val title: String,
//    val description: String,
//    var status: String,
//    val date: String,
//    val resolvedTimestamp: Long? = null,
//    val timestamp: Long = 0L
//)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComplaintsScreen(firestoreManager: FirestoreManager = FirestoreManager()) {
    val coroutineScope = rememberCoroutineScope()
    val complaints by firestoreManager.getComplaintsRealtime().collectAsState(initial = emptyList())
    var showAddComplaintDialog by remember { mutableStateOf(false) }
    var complaintToEdit by remember { mutableStateOf<Complaint?>(null) }
    var userRole by remember { mutableStateOf("user") }
    var complaintToResolve by remember { mutableStateOf<Complaint?>(null) }
    var searchQuery by remember { mutableStateOf("") } // New state for search query

    val currentUserId = FirebaseAuth.getInstance().currentUser?.uid

    // Fetch user role on initial composition
    LaunchedEffect(Unit) {
        firestoreManager.fetchUserRole { role ->
            userRole = role
        }
    }

    // Filter complaints based on the search query
    val filteredComplaints = complaints.filter {
        it.title.contains(searchQuery, ignoreCase = true) ||
                it.description.contains(searchQuery, ignoreCase = true)
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddComplaintDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add Complaint")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                placeholder = { Text("Search complaints...") },
                leadingIcon = {
                    Icon(
                        Icons.Default.Search,
                        contentDescription = "Search"
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(24.dp)
            )

            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredComplaints) { complaint -> // Use filtered list
                    ComplaintCard(
                        complaint = complaint,
                        currentUserId = currentUserId,
                        userRole = userRole,
                        onDelete = {
                            coroutineScope.launch {
                                firestoreManager.deleteComplaint(it)
                            }
                        },
                        onEdit = {
                            complaintToEdit = it
                        },
                        onStatusChange = {
                            complaintToResolve = it
                        }
                    )
                }
            }
        }
    }

    if (showAddComplaintDialog) {
        AddComplaintDialog(
            onDismiss = { showAddComplaintDialog = false },
            onAddComplaint = { title, description ->
                val userId = FirebaseAuth.getInstance().currentUser?.uid
                if (userId != null) {
                    coroutineScope.launch {
                        val newComplaint = Complaint(
                            id = "",
                            userId = userId,
                            title = title,
                            description = description,
                            status = "Pending",
                            date = LocalDate.now().format(DateTimeFormatter.ofPattern("MMM d, yyyy")),
                            timestamp = System.currentTimeMillis()
                        )
                        firestoreManager.addComplaint(newComplaint)
                        showAddComplaintDialog = false
                    }
                }
            }
        )
    }

    if (complaintToEdit != null) {
        EditComplaintDialog(
            complaint = complaintToEdit!!,
            onDismiss = { complaintToEdit = null },
            onUpdateComplaint = { updatedComplaint ->
                coroutineScope.launch {
                    firestoreManager.updateComplaint(updatedComplaint)
                    complaintToEdit = null
                }
            }
        )
    }

    if (complaintToResolve != null) {
        ResolveConfirmationDialog(
            complaintTitle = complaintToResolve!!.title,
            onConfirm = {
                coroutineScope.launch {
                    firestoreManager.updateComplaintStatus(complaintToResolve!!.id, "Resolved")
                    complaintToResolve = null
                }
            },
            onDismiss = {
                complaintToResolve = null
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComplaintCard(
    complaint: Complaint,
    currentUserId: String?,
    userRole: String,
    onDelete: (String) -> Unit,
    onEdit: (Complaint) -> Unit,
    onStatusChange: (Complaint) -> Unit // The change is here
) {
    val isUserComplaint = currentUserId == complaint.userId
    val isCampusAdmin = userRole == "campusAdmin"
    val canUserModify = isUserComplaint && complaint.status != "Resolved"

    var showDeleteDialog by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = canUserModify) {
                onEdit(complaint)
            },
        elevation = CardDefaults.cardElevation(2.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = complaint.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = complaint.description,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val resolvedColor = Color(0xFF4CAF50)
                    val pendingColor = Color(0xFFF44336)
                    val statusColor = if (complaint.status == "Resolved") resolvedColor else pendingColor
                    val statusIcon = if (complaint.status == "Resolved") Icons.Default.CheckCircle else Icons.Default.Warning

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = statusIcon,
                            contentDescription = "Status",
                            tint = statusColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Status: ${complaint.status}",
                            color = statusColor,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    if (isCampusAdmin && complaint.status != "Resolved") {
                        Button(
                            onClick = { onStatusChange(complaint) }, // The change is here
                            modifier = Modifier.padding(start = 8.dp)
                        ) {
                            Text("Mark Resolved")
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = complaint.date,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }

            if (canUserModify) {
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 4.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = { onEdit(complaint) },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit Complaint",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(
                        onClick = { showDeleteDialog = true },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete Complaint",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Confirm Deletion") },
            text = { Text("Are you sure you want to delete this complaint? This action cannot be undone.") },
            confirmButton = {
                Button(
                    onClick = {
                        onDelete(complaint.id)
                        showDeleteDialog = false
                    }
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                Button(
                    onClick = { showDeleteDialog = false }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddComplaintDialog(onDismiss: () -> Unit, onAddComplaint: (String, String) -> Unit) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add a New Complaint") },
        text = {
            Column(
                modifier = Modifier.padding(top = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .padding(bottom = 16.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onAddComplaint(title, description)
                }
            ) {
                Text("Submit Complaint")
            }
        },
        dismissButton = {
            Button(
                onClick = onDismiss
            ) {
                Text("Cancel")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditComplaintDialog(complaint: Complaint, onDismiss: () -> Unit, onUpdateComplaint: (Complaint) -> Unit) {
    var title by remember { mutableStateOf(complaint.title) }
    var description by remember { mutableStateOf(complaint.description) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Complaint") },
        text = {
            Column(
                modifier = Modifier.padding(top = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .padding(bottom = 16.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val updatedComplaint = complaint.copy(title = title, description = description)
                    onUpdateComplaint(updatedComplaint)
                }
            ) {
                Text("Save Changes")
            }
        },
        dismissButton = {
            Button(
                onClick = onDismiss
            ) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun ResolveConfirmationDialog(
    complaintTitle: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Confirm Resolution") },
        text = {
            Text(
                text = "Are you sure you want to mark the complaint '$complaintTitle' as resolved? This action is permanent.",
                textAlign = TextAlign.Center
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("Confirm", color = MaterialTheme.colorScheme.onPrimary)
            }
        },
        dismissButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Text("Cancel", color = MaterialTheme.colorScheme.onSecondaryContainer)
            }
        }
    )
}
// Data models for Lost and Found screen
data class LostItem(
    val id: Int,
    val title: String,
    val location: String,
    val image: ImageVector,
    val dateFound: String,
    val contactInfo: String,
    var isCollected: Boolean
)

enum class ItemType { LOST, FOUND }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LostAndFoundScreen(firestoreManager: FirestoreManager) {
    val currentUserId = FirebaseAuth.getInstance().currentUser?.uid
    val lostItems by firestoreManager.getLostFoundItemsRealtime().collectAsState(initial = emptyList())
    val coroutineScope = rememberCoroutineScope()

    var showAddItemSheet by remember { mutableStateOf(false) }
    var showSelectionDialog by remember { mutableStateOf(false) }
    var selectedItemType by remember { mutableStateOf<ItemType?>(null) }
    var itemToEdit by remember { mutableStateOf<LostFoundItem?>(null) }
    var showZoomedImage by remember { mutableStateOf(false) }
    var currentZoomedImage: String? by remember { mutableStateOf(null) }
    var itemToDelete by remember { mutableStateOf<LostFoundItem?>(null) }
    var itemToMarkCollected by remember { mutableStateOf<LostFoundItem?>(null) }

    var searchQuery by remember { mutableStateOf("") }

    val filteredItems = lostItems.filter {
        it.title.contains(searchQuery, ignoreCase = true) ||
                it.description.contains(searchQuery, ignoreCase = true) ||
                it.location.contains(searchQuery, ignoreCase = true)
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = {
                itemToEdit = null
                showSelectionDialog = true
            }) {
                Icon(Icons.Default.Add, contentDescription = "Add Lost or Found Item")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                placeholder = { Text("Search lost & found items...") },
                leadingIcon = {
                    Icon(
                        Icons.Default.Search,
                        contentDescription = "Search"
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(24.dp)
            )

            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (filteredItems.isEmpty()) {
                    item {
                        Text(
                            text = "No items found.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.Gray,
                            modifier = Modifier.padding(top = 32.dp)
                        )
                    }
                } else {
                    items(filteredItems) { item ->
                        LostFoundItemCard(
                            item = item,
                            onImageClick = { imageUrl ->
                                currentZoomedImage = imageUrl
                                showZoomedImage = true
                            },
                            isUserItem = item.userId == currentUserId,
                            onCollectedClick = {
                                itemToMarkCollected = item
                            },
                            onEditClick = {
                                itemToEdit = item
                                showAddItemSheet = true
                            },
                            onDeleteClick = {
                                itemToDelete = item
                            }
                        )
                    }
                }
            }
        }
    }

    if (showSelectionDialog) {
        ItemTypeSelectionDialog(
            onDismiss = { showSelectionDialog = false },
            onSelectType = { itemType ->
                showSelectionDialog = false
                selectedItemType = itemType
                showAddItemSheet = true
            }
        )
    }

    if (showAddItemSheet) {
        AddItemSheet(
            onDismiss = { showAddItemSheet = false },
            itemToEdit = itemToEdit,
            onAddItem = { title, location, contactInfo, description, imageUri ->
                coroutineScope.launch {
                    if (itemToEdit == null) {
                        // Generate a new ID first to use for both the Firestore document and the image file name
                        val newId = UUID.randomUUID().toString()
                        val imageUrl = if (imageUri != null) {
                            firestoreManager.uploadImage(imageUri, itemId = newId)
                        } else {
                            null
                        }
                        val newItem = LostFoundItem(
                            id = newId,
                            title = title,
                            location = location,
                            contactInfo = contactInfo,
                            description = description,
                            type = selectedItemType.toString(),
                            imageUrl = imageUrl
                        )
                        firestoreManager.addLostFoundItem(newItem)
                    } else {
                        var imageUrl = itemToEdit!!.imageUrl
                        if (imageUri != null) {
                            imageUrl = firestoreManager.uploadImage(imageUri, itemId = itemToEdit!!.id)
                        }
                        val updatedItem = itemToEdit!!.copy(
                            title = title,
                            location = location,
                            contactInfo = contactInfo,
                            description = description,
                            imageUrl = imageUrl
                        )
                        firestoreManager.updateLostFoundItem(updatedItem)
                    }
                    showAddItemSheet = false
                    itemToEdit = null
                }
            }
        )
    }

    if (showZoomedImage && currentZoomedImage != null) {
        ZoomedImageDialog(
            imageUrl = currentZoomedImage!!,
            onDismiss = { showZoomedImage = false }
        )
    }

    if (itemToDelete != null) {
        DeleteConfirmationDialog(
            itemName = itemToDelete?.title ?: "this item",
            onConfirm = {
                coroutineScope.launch {
                    itemToDelete?.let { firestoreManager.deleteLostFoundItem(it.id) }
                    itemToDelete = null
                }
            },
            onDismiss = {
                itemToDelete = null
            }
        )
    }

    if (itemToMarkCollected != null) {
        MarkCollectedConfirmationDialog(
            itemName = itemToMarkCollected!!.title,
            onConfirm = {
                coroutineScope.launch {
                    firestoreManager.updateLostFoundItemStatus(itemToMarkCollected!!.id, true)
                    itemToMarkCollected = null
                }
            },
            onDismiss = {
                itemToMarkCollected = null
            }
        )
    }
}

@Composable
fun LostFoundItemCard(
    item: LostFoundItem,
    onImageClick: (String) -> Unit,
    isUserItem: Boolean,
    onCollectedClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val statusColor by animateColorAsState(
        targetValue = if (item.collected) Color(0xFF4CAF50) else Color(0xFFF44336),
        label = "statusColorAnimation"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Image at the top of the card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.LightGray.copy(alpha = 0.5f))
                    .clickable { item.imageUrl?.let { onImageClick(it) } }, // This line makes the image clickable
                contentAlignment = Alignment.Center
            ) {
                if (item.imageUrl != null) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(item.imageUrl)
                            .crossfade(true)
                            .build(),
                        contentDescription = "Item Image",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Image,
                        contentDescription = "Item Image",
                        modifier = Modifier.size(50.dp),
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Title and action buttons section
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )

                // Action buttons - conditionally displayed
                if (isUserItem && !item.collected) {
                    Row {
                        IconButton(
                            onClick = onEditClick,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit Item", tint = MaterialTheme.colorScheme.primary)
                        }
                        IconButton(
                            onClick = onDeleteClick,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete Item", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }

            // Description below the title, left-aligned
            if (item.description.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Description: ${item.description}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Details section for location, contact, and date, left-aligned
            Column(modifier = Modifier.fillMaxWidth()) {
                // Found at:
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = "Found at location",
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${if (item.type == "FOUND") "Found" else "Lost"} at: ${item.location}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Contact Info
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Contact Person",
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Contact: ${item.contactInfo}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Date is now at the bottom of the details section
                Text(
                    text = "Date: ${item.dateReported}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Status and Action Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Status Indicator
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (item.collected) Icons.Default.CheckCircle else Icons.Default.Warning,
                        contentDescription = "Status",
                        tint = statusColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (item.collected) "Collected" else "Not Collected",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = statusColor
                    )
                }

                // User Action button
                if (isUserItem && !item.collected) {
                    Button(
                        onClick = onCollectedClick,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.height(36.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp)
                    ) {
                        Text("Mark as Collected", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddItemSheet(
    onDismiss: () -> Unit,
    itemToEdit: LostFoundItem?,
    onAddItem: (String, String, String, String, Uri?) -> Unit
) {
    var title by remember { mutableStateOf(itemToEdit?.title ?: "") }
    var location by remember { mutableStateOf(itemToEdit?.location ?: "") }
    var contactInfo by remember { mutableStateOf(itemToEdit?.contactInfo ?: "") }
    var description by remember { mutableStateOf(itemToEdit?.description ?: "") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        imageUri = uri
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .padding(24.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (itemToEdit == null) "Add New Item" else "Edit Item",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 24.dp)
            )
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Item Name") },
                leadingIcon = { Icon(Icons.Default.Inventory2, contentDescription = null) },
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
            )
            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                label = { Text("Location") },
                leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null) },
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
            )
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description (optional)") },
                leadingIcon = { Icon(Icons.Default.Description, contentDescription = null) },
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
            )
            OutlinedTextField(
                value = contactInfo,
                onValueChange = { contactInfo = it },
                label = { Text("Contact Info") },
                leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
            )

            ImagePickerButton(
                imageUri = imageUri,
                onClick = { imagePickerLauncher.launch("image/*") }
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { onAddItem(title, location, contactInfo, description, imageUri) },
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(vertical = 16.dp)
            ) {
                Text(
                    text = if (itemToEdit == null) "Submit" else "Save Changes",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
fun ImagePickerButton(imageUri: Uri?, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                if (imageUri != null) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current).data(imageUri).build(),
                        contentDescription = "Selected Image",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.CameraAlt,
                        contentDescription = "Add Image",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = "Select an Image",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}


@Composable
fun ZoomedImageDialog(imageUrl: String, onDismiss: () -> Unit) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            AsyncImage(
                model = imageUrl,
                contentDescription = "Zoomed Image",
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentScale = ContentScale.Fit
            )
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }
        }
    }
}

@Composable
fun ItemTypeSelectionDialog(onDismiss: () -> Unit, onSelectType: (ItemType) -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "What would you like to add?",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Select whether you are reporting a lost item or a found item.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Button(
                    onClick = { onSelectType(ItemType.FOUND) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    contentPadding = PaddingValues(vertical = 16.dp)
                ) {
                    Icon(Icons.Default.FindInPage, contentDescription = "Found Something", modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("I Found Something", style = MaterialTheme.typography.labelLarge)
                }
                OutlinedButton(
                    onClick = { onSelectType(ItemType.LOST) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
                    border = ButtonDefaults.outlinedButtonBorder.copy(width = 2.dp),
                    contentPadding = PaddingValues(vertical = 16.dp)
                ) {
                    Icon(Icons.Default.HelpOutline, contentDescription = "Lost Something", modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("I Lost Something", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    )
}

@Composable
fun MarkCollectedConfirmationDialog(
    itemName: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Confirm Collection") },
        text = { Text("Are you sure you want to mark '$itemName' as collected? This will indicate the item has been returned.") },
        confirmButton = {
            Button(onClick = onConfirm) {
                Text("Confirm")
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun DeleteConfirmationDialog(
    itemName: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Confirm Deletion",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                Text(
                    text = "Are you sure you want to delete this item? This action cannot be undone.",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 24.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                        contentPadding = PaddingValues(vertical = 12.dp)
                    ) {
                        Text("Cancel", color = MaterialTheme.colorScheme.onSecondaryContainer)
                    }
                    Button(
                        onClick = onConfirm,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        contentPadding = PaddingValues(vertical = 12.dp)
                    ) {
                        Text("Delete", color = MaterialTheme.colorScheme.onError)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfessorCabinsScreen(firestoreManager: FirestoreManager = FirestoreManager()) {
    val professors by firestoreManager.getProfessorsRealtime().collectAsState(initial = emptyList())
    val coroutineScope = rememberCoroutineScope()
    var isAdmin by remember { mutableStateOf(false) }
    var currentUserId by remember { mutableStateOf<String?>(null) }
    var isProfessorOrAdmin by remember { mutableStateOf(false) }
    var showAddProfessorDialog by remember { mutableStateOf(false) }
    var showDeleteConfirmation by remember { mutableStateOf(false) }
    var professorToDelete by remember { mutableStateOf<Professor?>(null) }
    var showEditDialog by remember { mutableStateOf(false) }
    var professorToEdit by remember { mutableStateOf<Professor?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    var searchText by remember { mutableStateOf("") }

    val filteredProfessors = remember(professors, searchText) {
        if (searchText.isBlank()) {
            professors
        } else {
            professors.filter { professor ->
                professor.name.contains(searchText, ignoreCase = true) ||
                        professor.department.contains(searchText, ignoreCase = true) ||
                        professor.designation.contains(searchText, ignoreCase = true) ||
                        professor.building.contains(searchText, ignoreCase = true)
            }
        }
    }

    LaunchedEffect(Unit) {
        currentUserId = FirebaseAuth.getInstance().currentUser?.uid
        // Replace with your actual implementation of fetchUserRole
        // firestoreManager.fetchUserRole { role ->
        //     isAdmin = role == "campusAdmin"
        //     isProfessorOrAdmin = role == "professor" || role == "campusAdmin"
        // }
        isAdmin = true
        isProfessorOrAdmin = true
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            if (isAdmin) {
                FloatingActionButton(onClick = { showAddProfessorDialog = true }) {
                    Icon(Icons.Default.Add, contentDescription = "Add Professor")
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding) // Apply padding to the entire Column
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            OutlinedTextField(
                value = searchText,
                onValueChange = { searchText = it },
                placeholder = { Text("Search Professors") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                trailingIcon = {
                    if (searchText.isNotEmpty()) {
                        IconButton(onClick = { searchText = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear Search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            )

            if (professors.isEmpty()) {
                Text(
                    text = "No professor details available.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.Gray,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 32.dp),
                    textAlign = TextAlign.Center
                )
            } else if (filteredProfessors.isEmpty() && searchText.isNotEmpty()) {
                Text(
                    text = "No results found for \"$searchText\".",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.Gray,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 32.dp),
                    textAlign = TextAlign.Center
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredProfessors) { professor ->
                        ProfessorCard(
                            professor = professor,
                            canToggleAvailability = isProfessorOrAdmin,
                            isAdmin = isAdmin,
                            onToggleAvailability = { isAvailable ->
                                coroutineScope.launch {
                                    firestoreManager.toggleProfessorAvailability(professor.id, isAvailable)
                                }
                            },
                            onEdit = {
                                professorToEdit = it
                                showEditDialog = true
                            },
                            onDelete = {
                                professorToDelete = it
                                showDeleteConfirmation = true
                            }
                        )
                    }
                }
            }
        }
    }

    if (showAddProfessorDialog) {
        AddEditProfessorDialog(
            onDismiss = { showAddProfessorDialog = false },
            onConfirm = { name, dept, designation, building, room ->
                coroutineScope.launch {
                    try {
                        val newProfessor = Professor(
                            name = name,
                            department = dept,
                            designation = designation,
                            building = building,
                            roomNumber = room
                        )
                        firestoreManager.addProfessor(newProfessor)
                        snackbarHostState.showSnackbar("Professor added successfully")
                    } catch (e: Exception) {
                        snackbarHostState.showSnackbar("Failed to add professor: ${e.message}")
                    }
                    showAddProfessorDialog = false
                }
            }
        )
    }

    if (showEditDialog && professorToEdit != null) {
        AddEditProfessorDialog(
            professorToEdit = professorToEdit,
            onDismiss = { showEditDialog = false },
            onConfirm = { name, dept, designation, building, room ->
                coroutineScope.launch {
                    try {
                        val updatedProfessor = professorToEdit!!.copy(
                            name = name,
                            department = dept,
                            designation = designation,
                            building = building,
                            roomNumber = room
                        )
                        firestoreManager.updateProfessor(updatedProfessor)
                        snackbarHostState.showSnackbar("Professor updated successfully")
                    } catch (e: Exception) {
                        snackbarHostState.showSnackbar("Failed to update professor: ${e.message}")
                    }
                    showEditDialog = false
                }
            }
        )
    }

    if (showDeleteConfirmation && professorToDelete != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmation = false },
            title = { Text("Delete Professor") },
            text = { Text("Are you sure you want to delete the details for ${professorToDelete!!.name}?") },
            confirmButton = {
                Button(
                    onClick = {
                        coroutineScope.launch {
                            try {
                                firestoreManager.deleteProfessor(professorToDelete!!.id)
                                snackbarHostState.showSnackbar("Professor deleted successfully")
                            } catch (e: Exception) {
                                snackbarHostState.showSnackbar("Failed to delete professor: ${e.message}")
                            }
                            showDeleteConfirmation = false
                        }
                    }
                ) { Text("Delete") }
            },
            dismissButton = {
                Button(onClick = { showDeleteConfirmation = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun ProfessorCard(
    professor: Professor,
    canToggleAvailability: Boolean,
    isAdmin: Boolean,
    onToggleAvailability: (Boolean) -> Unit,
    onEdit: (Professor) -> Unit,
    onDelete: (Professor) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(2.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Prof. ${professor.name}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = professor.designation,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = professor.department,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isAdmin) {
                        IconButton(onClick = { onEdit(professor) }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit", tint = MaterialTheme.colorScheme.primary)
                        }
                        IconButton(onClick = { onDelete(professor) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                        }
                    }

                    if (canToggleAvailability) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(
                            checked = professor.isAvailable,
                            onCheckedChange = { onToggleAvailability(it) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = "Building",
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${professor.building}, Room ${professor.roomNumber}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                val statusColor by animateColorAsState(
                    targetValue = if (professor.isAvailable) Color(0xFF4CAF50) else Color(0xFFF44336),
                    label = "availabilityColorAnimation"
                )
                Icon(
                    imageVector = if (professor.isAvailable) Icons.Default.CheckCircle else Icons.Default.Close,
                    contentDescription = "Availability Status",
                    modifier = Modifier.size(18.dp),
                    tint = statusColor
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (professor.isAvailable) "Available" else "Not Available",
                    style = MaterialTheme.typography.bodyMedium,
                    color = statusColor
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditProfessorDialog(
    professorToEdit: Professor? = null,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf(professorToEdit?.name ?: "") }
    var department by remember { mutableStateOf(professorToEdit?.department ?: "") }
    var designation by remember { mutableStateOf(professorToEdit?.designation ?: "") }
    var building by remember { mutableStateOf(professorToEdit?.building ?: "") }
    var roomNumber by remember { mutableStateOf(professorToEdit?.roomNumber ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = if (professorToEdit == null) "Add New Professor" else "Edit Professor") },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                )
                OutlinedTextField(
                    value = department,
                    onValueChange = { department = it },
                    label = { Text("Department") },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                )
                OutlinedTextField(
                    value = designation,
                    onValueChange = { designation = it },
                    label = { Text("Designation") },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                )
                OutlinedTextField(
                    value = building,
                    onValueChange = { building = it },
                    label = { Text("Building Name") },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                )
                OutlinedTextField(
                    value = roomNumber,
                    onValueChange = { roomNumber = it },
                    label = { Text("Room Number") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotEmpty() && department.isNotEmpty() && designation.isNotEmpty() && building.isNotEmpty() && roomNumber.isNotEmpty()) {
                        onConfirm(name, department, designation, building, roomNumber)
                    }
                }
            ) {
                Text(text = if (professorToEdit == null) "Add" else "Save")
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}