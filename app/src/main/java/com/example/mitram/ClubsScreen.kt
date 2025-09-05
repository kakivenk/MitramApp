package com.example.mitram

import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Event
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
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.UUID
import android.Manifest
import android.content.Context
import android.widget.DatePicker
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.material3.AlertDialog
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import java.io.IOException
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material3.ButtonDefaults
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

// =================== Clubs Screen ===================

// Data classes
//data class CoreMember(val name: String = "", val contact: String = "")
//data class Club(
//    val id: String = "",
//    val name: String = "",
//    val description: String = "",
//    val members: List<CoreMember> = emptyList()
//)
data class ClubActivity(
    val id: String = "",
    val clubName: String = "",
    val activityName: String = "",
    val date: String = "",
    val description: String = "",
    val venue: String = ""
)
data class GalleryImage(
    val id: String = "",
    val clubName: String = "",
    val description: String = "",
    val imageUrl: String = ""
)

fun fetchUserRole(onResult: (String?) -> Unit) {
    val user = FirebaseAuth.getInstance().currentUser
    user?.let {
        FirebaseFirestore.getInstance()
            .collection("users")
            .document(it.uid)
            .get()
            .addOnSuccessListener { documentSnapshot ->
                val role = documentSnapshot.getString("role")
                onResult(role)
            }
            .addOnFailureListener {
                onResult(null)
            }
    } ?: onResult(null)
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ClubsScreen() {
    val tabs = listOf("Club Info", "Activities", "Gallery")
    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState(initialPage = 0) { tabs.size }
    var selectedTab by remember { mutableStateOf(0) }
    var isClubsAdmin by remember { mutableStateOf(false) }

    val firestoreManager = remember { FirestoreManager() }
    var clubs by remember { mutableStateOf<List<Club>>(emptyList()) }
    var activities by remember { mutableStateOf<List<ClubActivity>>(emptyList()) }
    var galleryImages by remember { mutableStateOf<List<GalleryImage>>(emptyList()) }

    fun refreshData() {
        scope.launch {
            clubs = firestoreManager.getClubs()
            activities = firestoreManager.getActivities()
            galleryImages = firestoreManager.getGalleryImages()
        }
    }

    LaunchedEffect(Unit) {
        fetchUserRole { role ->
            isClubsAdmin = (role == "clubAdmin")
        }
        refreshData()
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
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = Color.White
                )
            }
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = {
                        scope.launch { pagerState.animateScrollToPage(index) }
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
                0 -> ClubInfoScreen(isClubsAdmin, clubs, firestoreManager, ::refreshData)
                1 -> ClubActivitiesScreen(isClubsAdmin, activities, firestoreManager, ::refreshData)
                2 -> GalleryScreen(isClubsAdmin, galleryImages, firestoreManager, ::refreshData)
            }
        }
    }
}

// ===================== Admin Controls =====================

@Composable
fun AdminControls(isClubsAdmin: Boolean, onAddClick: () -> Unit) {
    if (isClubsAdmin) {
        Box(modifier = Modifier.fillMaxSize()) {
            FloatingActionButton(
                onClick = onAddClick,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp),
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Item")
            }
        }
    }
}


// ===================== Club Info Tab =====================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClubInfoScreen(
    isClubsAdmin: Boolean,
    clubs: List<Club>,
    firestoreManager: FirestoreManager,
    onRefresh: () -> Unit
) {
    var searchText by remember { mutableStateOf("") }
    val filteredClubs = clubs.filter { club ->
        club.name.contains(searchText, ignoreCase = true) || club.description.contains(searchText, ignoreCase = true)
    }

    var showAddDialog by remember { mutableStateOf(false) }
    var selectedClubForEdit by remember { mutableStateOf<Club?>(null) }
    var clubToDelete by remember { mutableStateOf<Club?>(null) } // State for deletion
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        OutlinedTextField(
            value = searchText,
            onValueChange = { searchText = it },
            label = { Text("Search Clubs...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search Icon") },
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            singleLine = true,
            shape = RoundedCornerShape(24.dp)
        )

        Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (filteredClubs.isEmpty()) {
                    item {
                        Text(
                            text = "No clubs found.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.Gray,
                            modifier = Modifier.padding(top = 32.dp)
                        )
                    }
                } else {
                    items(filteredClubs) { club ->
                        ClubCard(
                            club = club,
                            isClubsAdmin = isClubsAdmin,
                            onEditClick = { selectedClubForEdit = club },
                            onDeleteClick = {
                                clubToDelete = club // Set the club to delete
                            }
                        )
                    }
                }
            }
            AdminControls(isClubsAdmin) {
                showAddDialog = true
            }
        }
    }

    if (showAddDialog || selectedClubForEdit != null) {
        AddEditClubDialog(
            clubToEdit = selectedClubForEdit,
            onDismiss = {
                showAddDialog = false
                selectedClubForEdit = null
            },
            onConfirm = { club ->
                scope.launch {
                    if (club.id.isEmpty()) {
                        firestoreManager.addClub(club)
                    } else {
                        firestoreManager.updateClub(club)
                    }
                    onRefresh()
                }
                showAddDialog = false
                selectedClubForEdit = null
            }
        )
    }

    // Confirmation dialog for deletion
    if (clubToDelete != null) {
        DeleteClubConfirmationDialog(
            clubName = clubToDelete!!.name,
            onConfirm = {
                scope.launch {
                    firestoreManager.deleteClub(clubToDelete!!.id)
                    clubToDelete = null
                    onRefresh()
                }
            },
            onDismiss = {
                clubToDelete = null
            }
        )
    }
}

// =========================================================================

@Composable
fun ClubCard(club: Club, isClubsAdmin: Boolean, onEditClick: () -> Unit, onDeleteClick: () -> Unit) {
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
                    text = club.name,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                if (isClubsAdmin) {
                    IconButton(onClick = onEditClick) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit Club")
                    }
                    IconButton(onClick = onDeleteClick) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete Club", tint = Color.Red)
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = club.description,
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Core Members",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            club.members.forEach { member ->
                Text(
                    text = "${member.name} (${member.contact})",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

// =========================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditClubDialog(
    clubToEdit: Club?,
    onDismiss: () -> Unit,
    onConfirm: (Club) -> Unit
) {
    var name by remember { mutableStateOf(clubToEdit?.name ?: "") }
    var description by remember { mutableStateOf(clubToEdit?.description ?: "") }
    var members = remember { mutableStateListOf(*(clubToEdit?.members?.toTypedArray() ?: arrayOf())) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = if (clubToEdit == null) "Add New Club" else "Edit Club") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Club Name") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text("Core Members", style = MaterialTheme.typography.titleSmall)

                LazyColumn(modifier = Modifier.height(150.dp)) {
                    items(members) { member ->
                        val index = members.indexOf(member)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = member.name,
                                onValueChange = { newName ->
                                    members[index] = members[index].copy(name = newName)
                                },
                                label = { Text("Name") },
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = member.contact,
                                onValueChange = { newContact ->
                                    members[index] = members[index].copy(contact = newContact)
                                },
                                label = { Text("Contact") },
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { members.removeAt(index) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete member", tint = Color.Red)
                            }
                        }
                    }
                }

                Button(onClick = { members.add(CoreMember("", "")) }) {
                    Text("Add Member")
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val newClub = (clubToEdit ?: Club(id = "")).copy(
                    name = name,
                    description = description,
                    members = members.toList()
                )
                onConfirm(newClub)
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
}

// =========================================================================

@Composable
fun DeleteClubConfirmationDialog(
    clubName: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Confirm Deletion") },
        text = { Text("Are you sure you want to delete the club: $clubName?") },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
            ) {
                Text("Delete")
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

// ===================== Club Activities Tab =====================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClubActivitiesScreen(
    isClubsAdmin: Boolean,
    activities: List<ClubActivity>,
    firestoreManager: FirestoreManager,
    onRefresh: () -> Unit
) {
    var searchText by remember { mutableStateOf("") }
    val filteredActivities = activities.filter { activity ->
        activity.clubName.contains(searchText, ignoreCase = true) ||
                activity.activityName.contains(searchText, ignoreCase = true)
    }

    var showAddDialog by remember { mutableStateOf(false) }
    var selectedActivityForEdit by remember { mutableStateOf<ClubActivity?>(null) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        OutlinedTextField(
            value = searchText,
            onValueChange = { searchText = it },
            label = { Text("Search Activities...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search Icon") },
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            singleLine = true,
            shape = RoundedCornerShape(24.dp)
        )

        Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (filteredActivities.isEmpty()) {
                    item {
                        Text(
                            text = "No activities found.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.Gray,
                            modifier = Modifier.padding(top = 32.dp)
                        )
                    }
                } else {
                    items(filteredActivities) { activity ->
                        ActivityCard(
                            activity = activity,
                            isClubsAdmin = isClubsAdmin,
                            onEditClick = { selectedActivityForEdit = activity },
                            onDeleteClick = {
                                scope.launch {
                                    firestoreManager.deleteActivity(activity.id)
                                    onRefresh()
                                }
                            }
                        )
                    }
                }
            }
            AdminControls(isClubsAdmin) {
                showAddDialog = true
            }
        }
    }

    if (showAddDialog || selectedActivityForEdit != null) {
        AddEditActivityDialog(
            activityToEdit = selectedActivityForEdit,
            onDismiss = {
                showAddDialog = false
                selectedActivityForEdit = null
            },
            onConfirm = { activity ->
                scope.launch {
                    if (activity.id.isEmpty()) {
                        firestoreManager.addActivity(activity)
                    } else {
                        firestoreManager.updateActivity(activity)
                    }
                    onRefresh()
                }
                showAddDialog = false
                selectedActivityForEdit = null
            }
        )
    }
}

@Composable
fun ActivityCard(activity: ClubActivity, isClubsAdmin: Boolean, onEditClick: () -> Unit, onDeleteClick: () -> Unit) {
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
                    text = activity.clubName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                if (isClubsAdmin) {
                    IconButton(onClick = onEditClick) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit Activity")
                    }
                    IconButton(onClick = onDeleteClick) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete Activity", tint = Color.Red)
                    }
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = activity.activityName,
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Event,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = Color.Gray
                )
                Spacer(modifier = Modifier.size(4.dp))
                Text(
                    text = activity.date,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Venue: ${activity.venue}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = activity.description,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditActivityDialog(
    activityToEdit: ClubActivity?,
    onDismiss: () -> Unit,
    onConfirm: (ClubActivity) -> Unit
) {
    var clubName by remember { mutableStateOf(activityToEdit?.clubName ?: "") }
    var activityName by remember { mutableStateOf(activityToEdit?.activityName ?: "") }
    var description by remember { mutableStateOf(activityToEdit?.description ?: "") }
    var venue by remember { mutableStateOf(activityToEdit?.venue ?: "") }

    // State for the Date Picker Dialog
    var showDatePickerDialog by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()
    var selectedDateMillis by remember { mutableStateOf<Long?>(null) }
    var dateText by remember { mutableStateOf(activityToEdit?.date ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = if (activityToEdit == null) "Add New Activity" else "Edit Activity") },
        text = {
            Column {
                OutlinedTextField(value = clubName, onValueChange = { clubName = it }, label = { Text("Club Name") })
                OutlinedTextField(value = activityName, onValueChange = { activityName = it }, label = { Text("Activity Name") })
                // This is the modified date field with a date picker
                OutlinedTextField(
                    value = dateText,
                    onValueChange = { }, // On-change is not needed for a read-only date field
                    label = { Text("Date") },
                    readOnly = true,
                    trailingIcon = {
                        IconButton(onClick = { showDatePickerDialog = true }) {
                            Icon(Icons.Default.CalendarToday, contentDescription = "Select Date")
                        }
                    }
                )
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") })
                OutlinedTextField(value = venue, onValueChange = { venue = it }, label = { Text("Venue") })
            }
        },
        confirmButton = {
            Button(onClick = {
                val newActivity = (activityToEdit ?: ClubActivity(id = "")).copy(
                    clubName = clubName,
                    activityName = activityName,
                    date = dateText,
                    description = description,
                    venue = venue
                )
                onConfirm(newActivity)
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
                            // Format the selected timestamp into a string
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

// ===================== Gallery Tab =====================

// =================== Gallery Screen Section ===================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GalleryScreen(
    isClubsAdmin: Boolean,
    allImages: List<GalleryImage>,
    firestoreManager: FirestoreManager,
    onRefresh: () -> Unit
) {
    var searchText by remember { mutableStateOf("") }
    val groupedImages = allImages.filter { image ->
        image.clubName.contains(searchText, ignoreCase = true) ||
                image.description.contains(searchText, ignoreCase = true)
    }.groupBy { it.clubName }

    var selectedImage by remember { mutableStateOf<GalleryImage?>(null) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showUploadDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        OutlinedTextField(
            value = searchText,
            onValueChange = { searchText = it },
            label = { Text("Search Photos...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search Icon") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            singleLine = true,
            shape = RoundedCornerShape(24.dp)
        )

        Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (groupedImages.isEmpty() && searchText.isEmpty()) {
                    item {
                        Text(
                            text = "No photos found.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.Gray,
                            modifier = Modifier.padding(top = 32.dp)
                        )
                    }
                } else if (groupedImages.isEmpty() && searchText.isNotEmpty()) {
                    item {
                        Text(
                            text = "No photos match your search.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.Gray,
                            modifier = Modifier.padding(top = 32.dp)
                        )
                    }
                } else {
                    groupedImages.forEach { (clubName, images) ->
                        item {
                            Text(
                                text = clubName,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                        }
                        item {
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(2),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(images) { image ->
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { selectedImage = image },
                                        shape = RoundedCornerShape(8.dp),
                                        elevation = CardDefaults.cardElevation(4.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .aspectRatio(1f)
                                        ) {
                                            AsyncImage(
                                                model = image.imageUrl,
                                                contentDescription = image.description,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                            Text(
                                                text = image.description,
                                                color = Color.White,
                                                modifier = Modifier.padding(8.dp),
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                            if (isClubsAdmin) {
                                                val scope = rememberCoroutineScope()
                                                IconButton(
                                                    onClick = {
                                                        scope.launch {
                                                            try {
                                                                firestoreManager.deleteGalleryImage(image.id)
                                                                onRefresh()
                                                            } catch (e: Exception) {
                                                                Log.e("GalleryScreen", "Failed to delete image", e)
                                                            }
                                                        }
                                                    },
                                                    modifier = Modifier
                                                        .align(Alignment.TopEnd)
                                                        .padding(4.dp)
                                                ) {
                                                    Icon(
                                                        Icons.Default.Delete,
                                                        contentDescription = "Delete Image",
                                                        tint = Color.Red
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
            AdminControls(isClubsAdmin) {
                showUploadDialog = true
            }
        }
    }

    if (selectedImage != null) {
        ModalBottomSheet(
            onDismissRequest = { selectedImage = null },
            sheetState = sheetState
        ) {
            FullScreenImageView(
                image = selectedImage!!,
                onClose = { selectedImage = null }
            )
        }
    }

    if (showUploadDialog) {
        ImageUploadDialog(
            onDismissRequest = { showUploadDialog = false },
            firestoreManager = firestoreManager,
            onRefresh = onRefresh
        )
    }
}

@Composable
fun FullScreenImageView(image: GalleryImage, onClose: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        AsyncImage(
            model = image.imageUrl,
            contentDescription = image.description,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
        )
        IconButton(
            onClick = onClose,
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
        Text(
            text = image.description,
            color = Color.White,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        )
    }
}

private suspend fun copyUriToInternalStorage(context: Context, uri: Uri): File? {
    return withContext(Dispatchers.IO) {
        try {
            val inputStream = context.contentResolver.openInputStream(uri)
            if (inputStream == null) {
                Log.e("ImageUploadDialog", "Failed to open input stream for URI: $uri")
                return@withContext null
            }
            val cacheDir = context.cacheDir
            val extension = context.contentResolver.getType(uri)?.substringAfterLast("/")?.substringBefore(";") ?: "jpg"
            val newFile = File(cacheDir, "temp_image_${UUID.randomUUID()}.$extension")
            val outputStream = FileOutputStream(newFile)
            inputStream.use { input ->
                outputStream.use { output ->
                    input.copyTo(output)
                }
            }
            newFile
        } catch (e: Exception) {
            Log.e("ImageUploadDialog", "Error copying file to internal storage", e)
            null
        }
    }
}

@Composable
fun ImageUploadDialog(
    onDismissRequest: () -> Unit,
    firestoreManager: FirestoreManager,
    onRefresh: () -> Unit
) {
    var clubName by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri: Uri? ->
            selectedImageUri = uri
        }
    )

    val permissionToRequest = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_IMAGES
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted: Boolean ->
            if (isGranted) {
                imagePickerLauncher.launch("image/*")
            } else {
                Toast.makeText(context, "Permission denied to read storage.", Toast.LENGTH_SHORT).show()
            }
        }
    )

    AlertDialog(
        onDismissRequest = { if (!isLoading) onDismissRequest() },
        title = { Text("Upload New Photo") },
        text = {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedTextField(
                    value = clubName,
                    onValueChange = { clubName = it },
                    label = { Text("Club Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        if (ContextCompat.checkSelfPermission(context, permissionToRequest) == PackageManager.PERMISSION_GRANTED) {
                            imagePickerLauncher.launch("image/*")
                        } else {
                            permissionLauncher.launch(permissionToRequest)
                        }
                    }
                ) {
                    Text(text = "Select Image")
                }
                if (selectedImageUri != null) {
                    Text(text = "Image selected!")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    selectedImageUri?.let { uri ->
                        isLoading = true
                        scope.launch {
                            try {
                                val downloadUrl = uploadImageToFirebase(context, uri)
                                val newImage = GalleryImage(
                                    clubName = clubName,
                                    description = description,
                                    imageUrl = downloadUrl
                                )
                                firestoreManager.addGalleryImage(newImage)
                                onRefresh()
                                Toast.makeText(context, "Image uploaded successfully!", Toast.LENGTH_SHORT).show()
                            } catch (e: Exception) {
                                Log.e("ImageUploadDialog", "Upload failed", e)
                                Toast.makeText(context, "Upload failed: ${e.message}", Toast.LENGTH_SHORT).show()
                            } finally {
                                isLoading = false
                                onDismissRequest()
                            }
                        }
                    }
                },
                enabled = !isLoading && selectedImageUri != null && clubName.isNotBlank() && description.isNotBlank()
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White)
                } else {
                    Text("Upload")
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = { if (!isLoading) onDismissRequest() },
                enabled = !isLoading
            ) {
                Text("Cancel")
            }
        }
    )
}

private suspend fun uploadImageToFirebase(context: Context, uri: Uri): String {
    return withContext(Dispatchers.IO) {
        try {
            // Copy the image to internal storage to ensure accessibility
            val file = copyUriToInternalStorage(context, uri)
                ?: throw IOException("Failed to copy image to internal storage")

            val storageRef = FirebaseStorage.getInstance().reference
            val imageRef = storageRef.child("gallery_images/${UUID.randomUUID()}.jpg")

            // Upload the file directly
            val uploadTask = imageRef.putFile(Uri.fromFile(file)).await()
            if (!uploadTask.task.isSuccessful) {
                throw uploadTask.task.exception ?: IOException("Upload task failed")
            }

            // Get the download URL
            val downloadUrl = imageRef.downloadUrl.await().toString()

            // Clean up the temporary file
            file.delete()

            downloadUrl
        } catch (e: Exception) {
            Log.e("ImageUploadDialog", "Error uploading image to Firebase", e)
            throw e
        }
    }
}