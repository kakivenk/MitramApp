package com.example.mitram

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.google.firebase.firestore.FirebaseFirestore
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Cancel
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.mitram.FirestoreManager
import com.example.mitram.User
import kotlinx.coroutines.launch
import android.net.Uri
import android.widget.Toast
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Password
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.launch
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.tasks.await
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Password
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// =================== Profile Screen ===================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(onBack: () -> Unit) {
    val auth = FirebaseAuth.getInstance()
    val userId = auth.currentUser?.uid ?: ""
    val context = LocalContext.current
    if (userId.isEmpty()) {
        Text("User not authenticated.")
        return
    }

    val firestoreManager = remember { FirestoreManager() }
    val coroutineScope = rememberCoroutineScope()

    // State for user data and UI
    var user by remember { mutableStateOf<User?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var isEditing by remember { mutableStateOf(false) }
    var isMessSet by remember { mutableStateOf(false) } // New state to track if mess is set

    // State for editable fields
    var name by remember { mutableStateOf("") }
    var studentId by remember { mutableStateOf("") }
    var program by remember { mutableStateOf("") }
    var hostel by remember { mutableStateOf("") }
    var currentMess by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var profileImageUrl by remember { mutableStateOf<String?>(null) }
    var uploadingImage by remember { mutableStateOf(false) }

    // Dropdown menu state
    var programExpanded by remember { mutableStateOf(false) }
    var messExpanded by remember { mutableStateOf(false) }
    val programs = listOf("B.Tech", "M.Tech", "M.Sc", "PhD")
    val messes = listOf("Galav Veg Mess", "Galav Non-veg Mess", "Shree Sai Veg Mess", "Shree Sai Non-veg Mess")

    // Image picker launcher
    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            uploadingImage = true
            coroutineScope.launch {
                try {
                    val downloadUrl = firestoreManager.uploadProfileImage(it, userId)
                    if (downloadUrl != null) {
                        firestoreManager.updateUserProfile(userId, mapOf("profileImageUrl" to downloadUrl))
                        profileImageUrl = downloadUrl
                        Toast.makeText(context, "Profile picture updated", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, "Failed to upload image", Toast.LENGTH_SHORT).show()
                    }
                } finally {
                    uploadingImage = false
                }
            }
        }
    }

    // Fetch user data from Firestore on initial composition
    LaunchedEffect(userId) {
        val fetchedUser = firestoreManager.getUserProfile(userId)
        user = fetchedUser
        isLoading = false

        if (fetchedUser != null) {
            name = fetchedUser.name
            studentId = fetchedUser.studentId
            program = fetchedUser.program
            hostel = fetchedUser.hostel
            currentMess = fetchedUser.currentMess
            phone = fetchedUser.phone
            profileImageUrl = fetchedUser.profileImageUrl
            isMessSet = fetchedUser.isMessSetInitially // Set the new state
        }
    }

    // Function to save profile updates
    fun saveProfile() {
        val updates = mutableMapOf<String, Any>()
        if (name.isNotEmpty()) updates["name"] = name
        if (program.isNotEmpty()) updates["program"] = program
        if (hostel.isNotEmpty()) updates["hostel"] = hostel
        if (phone.isNotEmpty()) updates["phone"] = phone
        if (studentId.isNotEmpty()) updates["studentId"] = studentId
        profileImageUrl?.let { updates["profileImageUrl"] = it }

        // Only update currentMess if it has not been set initially
        if (!isMessSet && currentMess.isNotEmpty()) {
            updates["currentMess"] = currentMess
            updates["isMessSetInitially"] = true
        }

        coroutineScope.launch {
            firestoreManager.updateUserProfile(userId, updates)
            isEditing = false
            // Update the isMessSet state if the mess was just set
            if (!isMessSet && updates.containsKey("isMessSetInitially")) {
                isMessSet = true
            }
            Toast.makeText(context, "Profile updated successfully!", Toast.LENGTH_SHORT).show()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // Top action bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
            }
            if (isEditing) {
                Row {
                    IconButton(onClick = {
                        isEditing = false
                        // Reset fields to original data if editing is cancelled
                        user?.let {
                            name = it.name
                            program = it.program
                            hostel = it.hostel
                            currentMess = it.currentMess
                            phone = it.phone
                        }
                    }) {
                        Icon(Icons.Default.Cancel, contentDescription = "Cancel")
                    }
                    IconButton(onClick = ::saveProfile) {
                        Icon(Icons.Default.Check, contentDescription = "Save")
                    }
                }
            } else {
                IconButton(onClick = { isEditing = true }) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit")
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        if (isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (user == null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("User data not found.")
            }
        } else {
            // Profile details section
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Profile Picture Box
                Box(
                    modifier = Modifier
                        .size(120.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (uploadingImage) {
                        CircularProgressIndicator(modifier = Modifier.size(120.dp))
                    } else {
                        // Display the profile picture from URL or a default icon
                        AsyncImage(
                            model = profileImageUrl,
                            contentDescription = "Profile Picture",
                            modifier = Modifier
                                .size(120.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .clickable(enabled = isEditing) {
                                    imagePicker.launch("image/*")
                                },
                            contentScale = ContentScale.Crop,
                            error = rememberVectorPainter(image = Icons.Default.Person)
                        )

                        if (isEditing) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = "Change Profile Picture",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .size(36.dp)
                                    .align(Alignment.BottomEnd)
                                    .offset(x = 8.dp, y = 8.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))

                // Editable Name and Program
                if (isEditing) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Name") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    // Exposed Dropdown Menu for Program
                    ExposedDropdownMenuBox(
                        expanded = programExpanded,
                        onExpandedChange = { programExpanded = !programExpanded },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = program,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Program") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = programExpanded) },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = programExpanded,
                            onDismissRequest = { programExpanded = false }
                        ) {
                            programs.forEach { selectionOption ->
                                DropdownMenuItem(
                                    text = { Text(selectionOption) },
                                    onClick = {
                                        program = selectionOption
                                        programExpanded = false
                                    }
                                )
                            }
                        }
                    }
                } else {
                    Text(
                        text = name,
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = program,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.Gray
                    )
                }

                Text(
                    text = "Student ID: $studentId",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.Gray
                )
                Text(
                    text = "Email: ${auth.currentUser?.email ?: ""}",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.height(24.dp))

                // Personal Details Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(4.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Personal Details",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Divider(modifier = Modifier.padding(vertical = 8.dp))

                        if (isEditing) {
                            OutlinedTextField(
                                value = hostel,
                                onValueChange = { hostel = it },
                                label = { Text("Hostel") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            // Exposed Dropdown Menu for Mess
                            ExposedDropdownMenuBox(
                                expanded = messExpanded,
                                onExpandedChange = { messExpanded = !messExpanded },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                OutlinedTextField(
                                    value = currentMess,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Mess") },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = messExpanded) },
                                    modifier = Modifier
                                        .menuAnchor()
                                        .fillMaxWidth(),
                                    enabled = !isMessSet // Disable if mess is already set
                                )
                                ExposedDropdownMenu(
                                    expanded = messExpanded,
                                    onDismissRequest = { messExpanded = false }
                                ) {
                                    messes.forEach { selectionOption ->
                                        DropdownMenuItem(
                                            text = { Text(selectionOption) },
                                            onClick = {
                                                currentMess = selectionOption
                                                messExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                            if (isMessSet) {
                                Text("Mess can only be set once from this screen.", style = MaterialTheme.typography.bodySmall, color = Color.Red)
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = phone,
                                onValueChange = { phone = it },
                                label = { Text("Phone") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                        } else {
                            Text("Hostel: $hostel", style = MaterialTheme.typography.bodyLarge)
                            Text("Mess: $currentMess", style = MaterialTheme.typography.bodyLarge)
                            Text("Phone: $phone", style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            }
        }
    }
}

@Composable

fun SettingsScreen(

    onBack: () -> Unit,

    isDarkTheme: Boolean,

    onThemeChange: (Boolean) -> Unit

) {

    var currentSettingScreen by remember { mutableStateOf<SettingsScreenType>(SettingsScreenType.Main) }



    when (currentSettingScreen) {

        SettingsScreenType.Main -> SettingsMainScreen(

            onBack = onBack,

            onNavigateTo = { screenType -> currentSettingScreen = screenType }

        )

        SettingsScreenType.ChangePassword -> ChangePasswordScreen(onBack = { currentSettingScreen = SettingsScreenType.Main })

        SettingsScreenType.NotificationPreferences -> NotificationPreferencesScreen(onBack = { currentSettingScreen = SettingsScreenType.Main })

        SettingsScreenType.AppTheme -> AppThemeScreen(

            onBack = { currentSettingScreen = SettingsScreenType.Main },

            isDarkTheme = isDarkTheme,

            onThemeChange = onThemeChange

        )

    }

}



enum class SettingsScreenType {
    Main,
    ChangePassword,
    NotificationPreferences,
    AppTheme
}

@Composable
fun SettingsMainScreen(onBack: () -> Unit, onNavigateTo: (SettingsScreenType) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Settings",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier
                .padding(bottom = 16.dp)
                .fillMaxWidth(),
            textAlign = TextAlign.Center
        )

        SettingsItem(
            title = "Change Password",
            description = "Update your account password",
            icon = Icons.Default.Password,
            onClick = { onNavigateTo(SettingsScreenType.ChangePassword) }
        )
        SettingsItem(
            title = "Notification Preferences",
            description = "Manage what notifications you receive",
            icon = Icons.Default.Notifications,
            onClick = { onNavigateTo(SettingsScreenType.NotificationPreferences) }
        )
        SettingsItem(
            title = "App Theme",
            description = "Switch between light and dark mode",
            icon = Icons.Default.WbSunny,
            onClick = { onNavigateTo(SettingsScreenType.AppTheme) }
        )
    }
}

@Composable
fun SettingsItem(title: String, description: String, icon: ImageVector, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(2.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(text = title, style = MaterialTheme.typography.titleMedium)
                Text(text = description, style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
            }
        }
    }
}

// =================== Placeholder Screens for Settings ===================

@Composable
fun ChangePasswordScreen(onBack: () -> Unit) {
    var oldPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmNewPassword by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var oldPasswordVisible by remember { mutableStateOf(false) }
    var newPasswordVisible by remember { mutableStateOf(false) }
    var confirmNewPasswordVisible by remember { mutableStateOf(false) }
    val auth = Firebase.auth
    val currentUser = auth.currentUser
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        IconButton(onClick = onBack, modifier = Modifier.align(Alignment.Start)) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text("Change Password", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = oldPassword,
            onValueChange = { oldPassword = it },
            label = { Text("Old Password") },
            visualTransformation = if (oldPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                val image = if (oldPasswordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff
                IconButton(onClick = { oldPasswordVisible = !oldPasswordVisible }) {
                    Icon(imageVector = image, contentDescription = "Toggle old password visibility")
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = newPassword,
            onValueChange = { newPassword = it },
            label = { Text("New Password") },
            visualTransformation = if (newPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                val image = if (newPasswordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff
                IconButton(onClick = { newPasswordVisible = !newPasswordVisible }) {
                    Icon(imageVector = image, contentDescription = "Toggle new password visibility")
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = confirmNewPassword,
            onValueChange = { confirmNewPassword = it },
            label = { Text("Confirm New Password") },
            visualTransformation = if (confirmNewPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                val image = if (confirmNewPasswordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff
                IconButton(onClick = { confirmNewPasswordVisible = !confirmNewPasswordVisible }) {
                    Icon(imageVector = image, contentDescription = "Toggle confirm new password visibility")
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                if (newPassword.isEmpty() || confirmNewPassword.isEmpty() || oldPassword.isEmpty()) {
                    Toast.makeText(context, "All fields are required.", Toast.LENGTH_SHORT).show()
                    return@Button
                }
                if (newPassword != confirmNewPassword) {
                    Toast.makeText(context, "New passwords do not match.", Toast.LENGTH_SHORT).show()
                    return@Button
                }

                isLoading = true
                scope.launch {
                    try {
                        currentUser?.updatePassword(newPassword)?.await()
                        Toast.makeText(context, "Password changed successfully!", Toast.LENGTH_SHORT).show()
                        onBack()
                    } catch (e: Exception) {
                        Toast.makeText(context, "Failed to change password. Please check your old password.", Toast.LENGTH_LONG).show()
                        println("Error changing password: $e")
                    } finally {
                        isLoading = false
                    }
                }
            },
            enabled = !isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp))
            } else {
                Text("Change Password")
            }
        }
    }
}

@Composable
fun NotificationPreferencesScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        IconButton(onClick = onBack, modifier = Modifier.align(Alignment.Start)) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
        }
        Text("Notification Preferences Screen", style = MaterialTheme.typography.headlineSmall)
        Text("This is a placeholder.", style = MaterialTheme.typography.bodyLarge)
    }
}

// =================== Functional Theme Screen ===================

@Composable

fun AppThemeScreen(onBack: () -> Unit, isDarkTheme: Boolean, onThemeChange: (Boolean) -> Unit) {

    Column(

        modifier = Modifier

            .fillMaxSize()

            .padding(16.dp)

    ) {

        IconButton(onClick = onBack, modifier = Modifier.align(Alignment.Start)) {

            Icon(Icons.Default.ArrowBack, contentDescription = "Back")

        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(

            text = "App Theme",

            style = MaterialTheme.typography.headlineSmall,

            modifier = Modifier.fillMaxWidth(),

            textAlign = TextAlign.Center

        )

        Spacer(modifier = Modifier.height(24.dp))



        Row(

            modifier = Modifier.fillMaxWidth(),

            horizontalArrangement = Arrangement.SpaceEvenly

        ) {

            OutlinedButton(

                onClick = { onThemeChange(false) },

                modifier = Modifier.weight(1f).padding(horizontal = 4.dp),

                enabled = isDarkTheme

            ) {

                Text("Light Theme")

            }

            Button(

                onClick = { onThemeChange(true) },

                modifier = Modifier.weight(1f).padding(horizontal = 4.dp),

                enabled = !isDarkTheme

            ) {

                Text("Dark Theme")

            }

        }

    }

}
