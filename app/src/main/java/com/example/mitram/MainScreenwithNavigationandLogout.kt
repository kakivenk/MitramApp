package com.example.mitram

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.mitram.ui.theme.MitramTheme
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import coil.compose.AsyncImage
import com.example.mitram.UpdatesScreen

// =================== Main Screen with Navigation and Logout ===================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    onLogout: () -> Unit,
    deepLinkUpdateId: String? // Added the new parameter here
) {
    var currentScreen by remember { mutableStateOf("Mess") }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var isAdminUser by remember { mutableStateOf(false) }
    var isLoadingRole by remember { mutableStateOf(true) }
    var userName by remember { mutableStateOf("Student Name") }
    var studentId by remember { mutableStateOf("Loading...") }
    var profileImageUrl by remember { mutableStateOf<String?>(null) }
    val dark = isSystemInDarkTheme()
    var isDarkTheme by remember { mutableStateOf(dark) }

    // Logic to handle the deep link when the screen is first loaded
    LaunchedEffect(deepLinkUpdateId) {
        if (deepLinkUpdateId != null) {
            currentScreen = "Updates"
        }
    }

    LaunchedEffect(Unit) {
        val currentUser = Firebase.auth.currentUser
        if (currentUser != null) {
            try {
                val userDocRef = Firebase.firestore.collection("users").document(currentUser.uid)
                val userDoc = userDocRef.get().await()
                if (userDoc.exists()) {
                    val role = userDoc.getString("role")
                    isAdminUser = role == "Mess_admin"
                    userName = userDoc.getString("name") ?: "Student Name"
                    studentId = userDoc.getString("studentId") ?: "N/A"
                    // Fetch the profile image URL
                    profileImageUrl = userDoc.getString("profileImageUrl")
                }
            } catch (e: Exception) {
                println("Error fetching user data: $e")
                isAdminUser = false
                userName = "Error"
                studentId = "Error"
                profileImageUrl = null
            }
        }
        isLoadingRole = false
    }

    // --- Back Handler Implementation ---
    BackHandler(enabled = currentScreen != "Mess") {
        currentScreen = "Mess"
    }

    val navItems = listOf(
        "Mess" to Icons.Default.RestaurantMenu,
        "Clubs" to Icons.Default.Star,
        "Events" to Icons.Default.Event,
        "Updates" to Icons.Default.Notifications,
        "Campus" to Icons.Default.Apartment
    )

    fun showBottomBar(): Boolean {
        return navItems.any { it.first == currentScreen }
    }

    val iconTint = if (isDarkTheme) Color.Black else Color.White

    MitramTheme(darkTheme = isDarkTheme) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                ModalDrawerSheet {
                    // Drawer Header
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            if (profileImageUrl != null) {
                                AsyncImage(
                                    model = profileImageUrl,
                                    contentDescription = "Profile Picture",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = "Profile Placeholder",
                                    modifier = Modifier.size(60.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = userName,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = studentId,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Divider(modifier = Modifier.padding(vertical = 8.dp))

                    // Navigation items for the drawer
                    NavigationDrawerItem(
                        label = { Text("Profile") },
                        selected = currentScreen == "Profile",
                        onClick = {
                            currentScreen = "Profile"
                            scope.launch { drawerState.close() }
                        },
                        icon = { Icon(Icons.Default.Person, contentDescription = "Profile") }
                    )
                    NavigationDrawerItem(
                        label = { Text("Settings") },
                        selected = currentScreen == "Settings",
                        onClick = {
                            currentScreen = "Settings"
                            scope.launch { drawerState.close() }
                        },
                        icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") }
                    )
                    Divider(modifier = Modifier.padding(vertical = 8.dp))
                    NavigationDrawerItem(
                        label = { Text("Campus Do's & Don'ts") },
                        selected = currentScreen == "DosAndDonts",
                        onClick = {
                            currentScreen = "DosAndDonts"
                            scope.launch { drawerState.close() }
                        },
                        icon = { Icon(Icons.Default.List, contentDescription = "Do's and Don'ts") }
                    )
                    NavigationDrawerItem(
                        label = { Text("Important Websites") },
                        selected = currentScreen == "ImportantWebsites",
                        onClick = {
                            currentScreen = "ImportantWebsites"
                            scope.launch { drawerState.close() }
                        },
                        icon = { Icon(Icons.Default.Link, contentDescription = "Important Websites") }
                    )
                    NavigationDrawerItem(
                        label = { Text("Donate") },
                        selected = currentScreen == "Donate",
                        onClick = {
                            currentScreen = "Donate"
                            scope.launch { drawerState.close() }
                        },
                        icon = { Icon(Icons.Default.Handshake, contentDescription = "Donate") }
                    )
                    Divider(modifier = Modifier.padding(vertical = 8.dp))
                    NavigationDrawerItem(
                        label = { Text("About App") },
                        selected = currentScreen == "AboutApp",
                        onClick = {
                            currentScreen = "AboutApp"
                            scope.launch { drawerState.close() }
                        },
                        icon = { Icon(Icons.Default.Info, contentDescription = "About App") }
                    )
                    Divider(modifier = Modifier.padding(vertical = 8.dp))
                }
            }
        ) {
            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (showBottomBar()) {
                        NavigationBar(
                            modifier = Modifier.clip(
                                RoundedCornerShape(
                                    topStart = 16.dp,
                                    topEnd = 16.dp
                                )
                            ),
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            navItems.forEach { (title, icon) ->
                                NavigationBarItem(
                                    icon = { Icon(icon, contentDescription = title) },
                                    label = { Text(title) },
                                    selected = currentScreen == title,
                                    onClick = { currentScreen = title },
                                    // FIX: Use onSurface for selected text to ensure contrast in both themes
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedTextColor = MaterialTheme.colorScheme.onSurface
                                    )
                                )
                            }
                        }
                    }
                },
                topBar = {
                    TopAppBar(
                        title = {
                            Text(
                                stringResource(id = R.string.app_name),
                                fontWeight = FontWeight.Bold
                            )
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            titleContentColor = MaterialTheme.colorScheme.onPrimary,
                            actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        navigationIcon = {
                            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                Icon(Icons.Default.Menu, contentDescription = "Menu", tint = iconTint)
                            }
                        },
                        actions = {
                            IconButton(onClick = onLogout) {
                                Icon(
                                    Icons.Default.Logout,
                                    contentDescription = "Logout",
                                    tint = iconTint
                                )
                            }
                        }
                    )
                }
            ) { innerPadding ->
                Box(modifier = Modifier.padding(innerPadding)) {
                    if (isLoadingRole) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    } else {
                        Crossfade(
                            targetState = currentScreen,
                            animationSpec = tween(500),
                            label = "MainScreenCrossfade"
                        ) { screen ->
                            when (screen) {
                                "AboutUs" -> AboutUsScreen(onBack = { currentScreen = "AboutApp" })
                                "Mess" -> MessScreen(isAdmin = isAdminUser, snackbarHostState = snackbarHostState)
                                "Clubs" -> ClubsScreen()
                                "Events" -> EventsScreen()
                                "Updates" -> UpdatesScreen(deepLinkUpdateId)
                                "Campus" -> CampusScreen()
                                "Profile" -> ProfileScreen(onBack = { currentScreen = "Mess" })
                                "Settings" -> SettingsScreen(
                                    onBack = { currentScreen = "Mess" },
                                    isDarkTheme = isDarkTheme,
                                    onThemeChange = { isDarkTheme = it }
                                )
                                "DosAndDonts" -> CampusDosAndDontsScreen(onBack = {
                                    currentScreen = "Mess"
                                })
                                "ImportantWebsites" -> ImportantWebsitesScreen(onBack = {
                                    currentScreen = "Mess"
                                })
                                "Donate" -> DonationScreen(
                                    snackbarHostState = snackbarHostState,
                                    onBack = { currentScreen = "Mess" })
                                "AboutApp" -> AboutAppScreen(
                                    onBack = { currentScreen = "Mess" },
                                    onNavigateTo = { newScreen -> currentScreen = newScreen })
                                "PurposeAndVision" -> PurposeAndVisionScreen(onBack = {
                                    currentScreen = "AboutApp"
                                })
                                "VersionInfo" -> VersionInfoScreen(onBack = { currentScreen = "AboutApp" })
                                "Feedback" -> FeedbackScreen(
                                    onBack = { currentScreen = "AboutApp" },
                                    snackbarHostState = snackbarHostState
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}