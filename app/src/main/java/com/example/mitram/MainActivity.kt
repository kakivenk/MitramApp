package com.example.mitram

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContactPage
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Feedback
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarOutline
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.mitram.ui.theme.MitramTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import com.example.mitram.R
import kotlin.collections.List
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.List


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MitramTheme {
                var isLoggedIn by remember { mutableStateOf(false) }

                var showSplashScreen by remember { mutableStateOf(true) }
                LaunchedEffect(Unit) {
                    delay(2000)
                    showSplashScreen = false
                }

                if (showSplashScreen) {
                    SplashScreen()
                } else {
                    if (isLoggedIn) {
                        MainScreen(onLogout = { isLoggedIn = false })
                    } else {
                        WelcomeScreen(
                            onLoginSuccess = { isLoggedIn = true }
                        )
                    }
                }
            }
        }
    }
}

// =================== Splash Screen ===================
@Composable
fun SplashScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = stringResource(id = R.string.app_name),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Your Mess Companion",
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}

// =================== Welcome Screen ===================
@Composable
fun WelcomeScreen(onLoginSuccess: () -> Unit) {
    var currentScreen by remember { mutableStateOf("welcome") }

    Box(modifier = Modifier.fillMaxSize()) {
        Crossfade(targetState = currentScreen, animationSpec = tween(500), label = "WelcomeScreenCrossfade") { screen ->
            when (screen) {
                "welcome" -> WelcomeContent(
                    onLoginClick = { currentScreen = "login" },
                    onNewUserClick = { currentScreen = "setup" }
                )
                "login" -> LoginScreen(
                    onLoginSuccess = onLoginSuccess,
                    onBack = { currentScreen = "welcome" }
                )
                "setup" -> PasswordSetupScreen(
                    onPasswordSet = { currentScreen = "login" },
                    onBack = { currentScreen = "welcome" }
                )
            }
        }
    }
}

@Composable
fun WelcomeContent(onLoginClick: () -> Unit, onNewUserClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Welcome to Mitram",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(bottom = 32.dp)
        )
        Button(
            onClick = onLoginClick,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Login")
        }
        OutlinedButton(
            onClick = onNewUserClick,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("New User? Set Up Password")
        }
    }
}

// =================== Login Screen ===================
@Composable
fun LoginScreen(onLoginSuccess: () -> Unit, onBack: () -> Unit) {
    var studentId by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var loginError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier.align(Alignment.Start)
        ) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
        }
        Text(
            text = "Login to your account",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(bottom = 32.dp)
        )
        OutlinedTextField(
            value = studentId,
            onValueChange = { studentId = it },
            label = { Text("Student ID") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            shape = RoundedCornerShape(12.dp)
        )
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            shape = RoundedCornerShape(12.dp),
            visualTransformation = PasswordVisualTransformation()
        )
        loginError?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }
        Button(
            onClick = {
                loginError = null
                if (studentId.isNotBlank() && password.isNotBlank()) {
                    onLoginSuccess()
                } else {
                    loginError = "Please enter both Student ID and password."
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Login")
        }
    }
}

// =================== Password Setup Screen ===================
@Composable
fun PasswordSetupScreen(onPasswordSet: () -> Unit, onBack: () -> Unit) {
    var studentId by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordError by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier.align(Alignment.Start)
        ) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
        }
        Text(
            text = "Set up your password",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(bottom = 32.dp)
        )
        OutlinedTextField(
            value = studentId,
            onValueChange = { studentId = it },
            label = { Text("Student ID") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            shape = RoundedCornerShape(12.dp)
        )
        OutlinedTextField(
            value = newPassword,
            onValueChange = { newPassword = it },
            label = { Text("New Password") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            shape = RoundedCornerShape(12.dp),
            visualTransformation = PasswordVisualTransformation()
        )
        OutlinedTextField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            label = { Text("Confirm Password") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            shape = RoundedCornerShape(12.dp),
            visualTransformation = PasswordVisualTransformation()
        )
        if (passwordError) {
            Text(
                text = "Passwords do not match.",
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }
        Button(
            onClick = {
                if (newPassword.isNotBlank() && newPassword == confirmPassword) {
                    passwordError = false
                    onPasswordSet()
                } else {
                    passwordError = true
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Create Password")
        }
    }
}

// =================== Main Screen with Navigation and Logout ===================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(onLogout: () -> Unit) {
    // State for managing the current screen. It can be a bottom nav item, or a drawer item.
    var currentScreen by remember { mutableStateOf("Mess") }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val navItems = listOf(
        "Mess" to Icons.Default.RestaurantMenu,
        "Clubs" to Icons.Default.Star,
        "Events" to Icons.Default.Event,
        "Messages" to Icons.Default.Notifications,
        "Campus" to Icons.Default.Apartment
    )

    // A helper function to determine if the bottom bar should be shown
    fun showBottomBar(): Boolean {
        return navItems.any { it.first == currentScreen }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = showBottomBar(), // Only allow gestures on main screens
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
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Profile Placeholder",
                            modifier = Modifier.size(60.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Student Name", // Placeholder for user's name
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "2022CSB1234", // Placeholder for user's ID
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
                NavigationDrawerItem(
                    label = { Text("Logout") },
                    selected = false,
                    onClick = onLogout,
                    icon = { Icon(Icons.Default.Logout, contentDescription = "Logout") }
                )
            }
        }
    ) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (showBottomBar()) {
                    NavigationBar(
                        modifier = Modifier.clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        navItems.forEach { (title, icon) ->
                            NavigationBarItem(
                                icon = { Icon(icon, contentDescription = title) },
                                label = { Text(title) },
                                selected = currentScreen == title,
                                onClick = { currentScreen = title }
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
                            Icon(Icons.Default.Menu, contentDescription = "Menu", tint = Color.White)
                        }
                    },
                    actions = {
                        IconButton(onClick = onLogout) {
                            Icon(Icons.Default.Logout, contentDescription = "Logout", tint = Color.White)
                        }
                    }
                )
            }
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                Crossfade(targetState = currentScreen, animationSpec = tween(500), label = "MainScreenCrossfade") { screen ->
                    when (screen) {
                        "Mess" -> MessScreen()
                        "Clubs" -> ClubsScreen()
                        "Events" -> EventsScreen()
                        "Messages" -> MessagesScreen()
                        "Campus" -> CampusScreen()
                        "Profile" -> ProfileScreen(onBack = { currentScreen = "Mess" })
                        "Settings" -> SettingsScreen(onBack = { currentScreen = "Mess" })
                        "DosAndDonts" -> CampusDosAndDontsScreen(onBack = { currentScreen = "Mess" })
                        "ImportantWebsites" -> ImportantWebsitesScreen(onBack = { currentScreen = "Mess" })
                        "Donate" -> DonationScreen(snackbarHostState = snackbarHostState, onBack = { currentScreen = "Mess" })
                        "AboutApp" -> AboutAppScreen(onBack = { currentScreen = "Mess" }, onNavigateTo = { newScreen -> currentScreen = newScreen })
                        "PurposeAndVision" -> PurposeAndVisionScreen(onBack = { currentScreen = "AboutApp" })
                        "VersionInfo" -> VersionInfoScreen(onBack = { currentScreen = "AboutApp" })
                        "Feedback" -> FeedbackScreen(onBack = { currentScreen = "AboutApp" }, snackbarHostState = snackbarHostState)
                    }
                }
            }
        }
    }
}

// =================== New Drawer Screens ===================

@Composable
fun CampusDosAndDontsScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        IconButton(onClick = onBack, modifier = Modifier.align(Alignment.Start)) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
        }
        Text(
            text = "Campus Do's & Don'ts",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Do's Section
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            elevation = CardDefaults.cardElevation(4.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Do's", style = MaterialTheme.typography.titleLarge)
                Divider(modifier = Modifier.padding(vertical = 8.dp))
                Text("1. Attend all classes and maintain a minimum attendance.", style = MaterialTheme.typography.bodyLarge)
                Text("2. Respect faculty, staff, and fellow students.", style = MaterialTheme.typography.bodyLarge)
                Text("3. Keep the campus clean and use dustbins.", style = MaterialTheme.typography.bodyLarge)
                Text("4. Report any misconduct or suspicious activity to the authorities.", style = MaterialTheme.typography.bodyLarge)
            }
        }

        // Don'ts Section
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(4.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Don'ts", style = MaterialTheme.typography.titleLarge)
                Divider(modifier = Modifier.padding(vertical = 8.dp))
                Text("1. Don't engage in any form of ragging or bullying.", style = MaterialTheme.typography.bodyLarge)
                Text("2. Don't use mobile phones during class lectures.", style = MaterialTheme.typography.bodyLarge)
                Text("3. Don't damage college property or public infrastructure.", style = MaterialTheme.typography.bodyLarge)
                Text("4. Don't use foul language or participate in any form of violence.", style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

@Composable
fun ImportantWebsitesScreen(onBack: () -> Unit) {
    val uriHandler = LocalUriHandler.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        IconButton(onClick = onBack, modifier = Modifier.align(Alignment.Start)) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
        }
        Text(
            text = "Important Websites",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        WebsiteLinkCard(
            title = "IIT Bhilai Official Website",
            url = "https://www.iitbhilai.ac.in/",
            uriHandler = uriHandler
        )
        Spacer(modifier = Modifier.height(16.dp))
        WebsiteLinkCard(
            title = "AIMS Portal",
            url = "https://aimsportal.iitbhilai.ac.in/iitbhAims/",
            uriHandler = uriHandler
        )
    }
}

@Composable
fun WebsiteLinkCard(title: String, url: String, uriHandler: androidx.compose.ui.platform.UriHandler) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { uriHandler.openUri(url) },
        elevation = CardDefaults.cardElevation(4.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Link, contentDescription = "Link", modifier = Modifier.size(24.dp), tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(url, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }
        }
    }
}

@Composable
fun DonationScreen(snackbarHostState: SnackbarHostState, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        IconButton(onClick = onBack, modifier = Modifier.align(Alignment.Start)) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
        }
        Text(
            text = "Support Our Cause",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(4.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(Icons.Default.Handshake, contentDescription = "Donation", modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Your contribution helps us improve student facilities and services on campus. Thank you for your support!",
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = {
                        scope.launch {
                            snackbarHostState.showSnackbar("Thank you for your donation! This is a placeholder.")
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Donate Now")
                }
            }
        }
    }
}

@Composable
fun AboutAppScreen(onBack: () -> Unit, onNavigateTo: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        IconButton(onClick = onBack, modifier = Modifier.align(Alignment.Start)) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
        }
        Text(
            text = "About Mitram",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        AboutAppCard(
            title = "Purpose and Vision",
            description = "Learn about the mission and goals of this app.",
            icon = Icons.Default.Info,
            onClick = { onNavigateTo("PurposeAndVision") }
        )
        Spacer(modifier = Modifier.height(16.dp))
        AboutAppCard(
            title = "Give Feedback",
            description = "Report an issue or provide suggestions.",
            icon = Icons.Default.Feedback,
            onClick = { onNavigateTo("Feedback") }
        )
        Spacer(modifier = Modifier.height(16.dp))
        AboutAppCard(
            title = "Version Info",
            description = "See the current version of the app.",
            icon = Icons.Default.Info,
            onClick = { onNavigateTo("VersionInfo") }
        )
    }
}

@Composable
fun AboutAppCard(title: String, description: String, icon: ImageVector, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(4.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = title, modifier = Modifier.size(24.dp), tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(description, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }
        }
    }
}

@Composable
fun PurposeAndVisionScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        IconButton(onClick = onBack, modifier = Modifier.align(Alignment.Start)) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
        }
        Text(
            text = "Purpose and Vision",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(4.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Our Purpose",
                    style = MaterialTheme.typography.titleLarge
                )
                Divider(modifier = Modifier.padding(vertical = 8.dp))
                Text(
                    text = "Mitram is designed to be the ultimate companion for IIT Bhilai students, streamlining daily activities from managing mess services to staying updated on campus events and news.",
                    style = MaterialTheme.typography.bodyLarge
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Our Vision",
                    style = MaterialTheme.typography.titleLarge
                )
                Divider(modifier = Modifier.padding(vertical = 8.dp))
                Text(
                    text = "To create a seamless, integrated digital platform that fosters a stronger sense of community and makes campus life more efficient and connected for every student.",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}

@Composable
fun VersionInfoScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        IconButton(onClick = onBack, modifier = Modifier.align(Alignment.Start)) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
        }
        Text(
            text = "Version Info",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(4.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Mitram App", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Version: 1.0.0", style = MaterialTheme.typography.headlineMedium)
                Text("First Release", style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedbackScreen(onBack: () -> Unit, snackbarHostState: SnackbarHostState) {
    var feedbackTitle by remember { mutableStateOf("") }
    var feedbackDescription by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        IconButton(onClick = onBack, modifier = Modifier.align(Alignment.Start)) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
        }
        Text(
            text = "Give Feedback",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        OutlinedTextField(
            value = feedbackTitle,
            onValueChange = { feedbackTitle = it },
            label = { Text("Title of your feedback") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            shape = RoundedCornerShape(12.dp)
        )
        OutlinedTextField(
            value = feedbackDescription,
            onValueChange = { feedbackDescription = it },
            label = { Text("Describe your issue or suggestion...") },
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .padding(bottom = 16.dp),
            shape = RoundedCornerShape(12.dp)
        )
        Button(
            onClick = {
                // Handle feedback submission
                scope.launch {
                    snackbarHostState.showSnackbar("Thank you for your feedback! It has been submitted.")
                    feedbackTitle = ""
                    feedbackDescription = ""
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            enabled = feedbackTitle.isNotBlank() && feedbackDescription.isNotBlank()
        ) {
            Text("Submit Feedback")
        }
    }
}


// =================== Profile Screen ===================

@Composable
fun ProfileScreen(onBack: () -> Unit) {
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
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Profile Picture",
                    modifier = Modifier.size(90.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Student Name",
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = "Student ID: 2022CSB1234",
                style = MaterialTheme.typography.titleMedium,
                color = Color.Gray
            )
            Text(
                text = "Email: student.name@iitbhilai.ac.in",
                style = MaterialTheme.typography.titleMedium,
                color = Color.Gray
            )
            Spacer(modifier = Modifier.height(24.dp))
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
                    Text("Hostel: Kanhar Hostel", style = MaterialTheme.typography.bodyLarge)
                    Text("Mess: Mess 1", style = MaterialTheme.typography.bodyLarge)
                    Text("Phone: 9876543210", style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(onBack: () -> Unit) {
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
            modifier = Modifier.padding(bottom = 16.dp).fillMaxWidth(),
            textAlign = TextAlign.Center
        )

        SettingsItem(title = "Change Password", description = "Update your account password")
        SettingsItem(title = "Notification Preferences", description = "Manage what notifications you receive")
        SettingsItem(title = "App Theme", description = "Switch between light and dark mode")
    }
}

@Composable
fun SettingsItem(title: String, description: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        elevation = CardDefaults.cardElevation(2.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Text(text = description, style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
        }
    }
}

// =================== Mess Screen ===================
@Composable
fun MessScreen() {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Today's Menu", "Weekly Menu", "My Mess")

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(title) }
                )
            }
        }
        Box(modifier = Modifier.weight(1f)) {
            Crossfade(targetState = selectedTab, animationSpec = tween(300), label = "MessScreenCrossfade") { tabIndex ->
                when (tabIndex) {
                    0 -> DailyMenuContent()
                    1 -> WeeklyMenuScreen()
                    2 -> MyMessScreen()
                }
            }
        }
    }
}

@Composable
fun DailyMenuContent() {
    val todayMenu = mapOf(
        "Breakfast 🍳" to "Idli, Sambar, Coconut Chutney",
        "Lunch 🍽️" to "Dal, Rice, Roti, Mixed Veg Curry, Salad",
        "Dinner 🍲" to "Chicken Curry, Rice, Roti, Gulab Jamun"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SeatAvailabilityCard()
        Spacer(modifier = Modifier.height(16.dp))
        todayMenu.forEach { (mealTime, menuItems) ->
            MealCard(mealTime = mealTime, menuItems = menuItems)
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun WeeklyMenuScreen() {
    val weeklyMenu = mapOf(
        "Monday" to "Idli, Sambar (Breakfast)\nDal, Rice, Paneer Curry (Lunch)\nKhichdi, Papad (Dinner)",
        "Tuesday" to "Aloo Paratha, Curd (Breakfast)\nRajma, Rice, Roti (Lunch)\nChicken Curry, Rice, Roti (Dinner)",
        "Wednesday" to "Poha, Jalebi (Breakfast)\nDal, Rice, Bhindi Fry (Lunch)\nVeg Biryani, Raita (Dinner)",
        "Thursday" to "Upma, Coconut Chutney (Breakfast)\nChole, Bhature (Lunch)\nDal, Rice, Mixed Veg (Dinner)",
        "Friday" to "Dosa, Sambar (Breakfast)\nDal Makhani, Rice, Roti (Lunch)\nBiryani, Kheer (Dinner)",
        "Saturday" to "Bread Omelette (Breakfast)\nDal, Rice, Aloo Curry (Lunch)\nChicken Fry, Rice, Roti (Dinner)",
        "Sunday" to "Puri, Sabzi (Breakfast)\nChicken Biryani, Raita (Lunch)\nVeg Fried Rice, Manchurian (Dinner)"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        items(weeklyMenu.toList()) { (day, menu) ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(4.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = day,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = menu,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }
    }
}

@Composable
fun MyMessScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        PaymentSummaryCard()
        Spacer(modifier = Modifier.height(24.dp))
        ChangeMessSection()
    }
}

@Composable
fun PaymentSummaryCard() {
    val remainingBalance by remember { mutableStateOf(350.50) }
    var paymentStatus by remember { mutableStateOf("pending") }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Outstanding Mess Dues",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Text(
                text = "₹ %.2f".format(remainingBalance),
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            Button(
                onClick = { paymentStatus = "paid" },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Pay Now")
            }
        }
    }
}

@Composable
fun ChangeMessSection() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Change Your Mess",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Text(
            text = "Request to change your mess. This requires approval.",
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        OutlinedButton(
            onClick = { /* Handle change mess request */ },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text("Request Mess Change")
        }
    }
}

@Composable
fun SeatAvailabilityCard() {
    val messStatus = "low" // Can be "low", "medium", or "high"

    val (statusText, statusColor) = when (messStatus) {
        "low" -> Pair("Come Now, Plenty of Seats!", Color(0xFF4CAF50)) // Green
        "medium" -> Pair("Filling Up, Find a Seat Quickly!", Color(0xFFFFC107)) // Yellow
        else -> Pair("Very Crowded, Consider Waiting...", Color(0xFFF4436)) // Red
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp),
        elevation = CardDefaults.cardElevation(4.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Mess Status:",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = statusText,
                style = MaterialTheme.typography.titleLarge,
                color = statusColor,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@Composable
fun MealCard(mealTime: String, menuItems: String) {
    var showFeedback by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = mealTime,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = menuItems,
                style = MaterialTheme.typography.bodyLarge
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = { showFeedback = !showFeedback },
                modifier = Modifier
                    .fillMaxWidth(),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Give Feedback")
            }
            if (showFeedback) {
                FeedbackForMeal(mealTime)
            }
        }
    }
}

@Composable
fun FeedbackForMeal(mealTime: String) {
    var rating by remember { mutableStateOf(0) }
    var comment by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Rate your $mealTime experience:",
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Row(
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(bottom = 8.dp)
        ) {
            for (i in 1..5) {
                IconButton(onClick = { rating = i }) {
                    Icon(
                        imageVector = if (i <= rating) Icons.Default.Star else Icons.Default.StarOutline,
                        contentDescription = "$i stars",
                        tint = if (i <= rating) Color(0xFFFFD700) else Color.Gray,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
        OutlinedTextField(
            value = comment,
            onValueChange = { comment = it },
            label = { Text("Comments...") },
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
                .padding(bottom = 8.dp)
        )
        Button(
            onClick = { /* Handle feedback submission */ },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text("Submit")
        }
    }
}

// =================== Clubs Screen ===================
data class CoreMember(val name: String, val contact: String)

data class Club(
    val name: String,
    val description: String,
    val members: List<CoreMember>
)

data class ClubActivity(
    val clubName: String,
    val activityName: String,
    val date: String,
    val description: String
)

@Composable
fun ClubsScreen() {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Club Info", "Activities")

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(title) }
                )
            }
        }
        Box(modifier = Modifier.weight(1f)) {
            Crossfade(targetState = selectedTab, animationSpec = tween(300), label = "ClubsScreenCrossfade") { tabIndex ->
                when (tabIndex) {
                    0 -> ClubInfoScreen()
                    1 -> ClubActivitiesScreen()
                }
            }
        }
    }
}

@Composable
fun ClubInfoScreen() {
    val clubs = listOf(
        Club(
            "Robotics Club",
            "Focuses on building and programming autonomous robots. Open to all skill levels.",
            listOf(
                CoreMember("John Doe", "j.doe@email.com"),
                CoreMember("Jane Smith", "j.smith@email.com")
            )
        ),
        Club(
            "Photography Club",
            "For students passionate about photography. Organizes workshops and photo walks.",
            listOf(
                CoreMember("Alice Johnson", "a.johnson@email.com")
            )
        ),
        Club(
            "Coding Club",
            "Promoting coding culture and competitive programming.",
            listOf(
                CoreMember("Bob Williams", "b.williams@email.com"),
                CoreMember("Charlie Brown", "c.brown@email.com")
            )
        )
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        items(clubs) { club ->
            ClubCard(club)
        }
    }
}

@Composable
fun ClubCard(club: Club) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = club.name,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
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

@Composable
fun ClubActivitiesScreen() {
    val activities = listOf(
        ClubActivity(
            "Robotics Club",
            "Robot building workshop",
            "Oct 20, 2025",
            "Hands-on session for beginners to build a simple robot from scratch."
        ),
        ClubActivity(
            "Photography Club",
            "Campus Photo Walk",
            "Oct 22, 2025",
            "Explore the beautiful campus and capture its essence with your camera."
        ),
        ClubActivity(
            "Coding Club",
            "Competitive Programming Practice",
            "Oct 21, 2025",
            "Weekly practice session for competitive coders. All are welcome."
        )
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        items(activities) { activity ->
            ActivityCard(activity)
        }
    }
}

@Composable
fun ActivityCard(activity: ClubActivity) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = activity.clubName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = activity.activityName,
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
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
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = activity.description,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

// =================== Events Screen ===================
data class Event(
    val name: String,
    val description: String,
    val date: String,
    val time: String,
    val location: String
)

data class CalendarItem(
    val title: String,
    val type: String,
    val description: String,
    val color: Color
)

@Composable
fun EventsScreen() {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Upcoming Events", "Calendar")

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(title) }
                )
            }
        }
        Box(modifier = Modifier.weight(1f)) {
            Crossfade(targetState = selectedTab, animationSpec = tween(300), label = "EventsScreenCrossfade") { tabIndex ->
                when (tabIndex) {
                    0 -> UpcomingEventsScreen()
                    1 -> CalendarScreen()
                }
            }
        }
    }
}

@Composable
fun UpcomingEventsScreen() {
    val events = listOf(
        Event(
            "Annual Sports Day",
            "A day of sports, games, and competitions for all students.",
            "Oct 25, 2025", "10:00 AM", "College Grounds"
        ),
        Event(
            "Cultural Fest 2025",
            "A celebration of art, music, and dance with performances and workshops.",
            "Nov 15-17, 2025", "5:00 PM onwards", "Auditorium"
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Upcoming Events",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(bottom = 24.dp)
        )
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(events) { event ->
                EventCard(event)
            }
        }
    }
}

@Composable
fun EventCard(event: Event) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = event.name,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "Date: ${event.date}", style = MaterialTheme.typography.bodyMedium)
            Text(text = "Time: ${event.time}", style = MaterialTheme.typography.bodyMedium)
            Text(text = "Location: ${event.location}", style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = event.description, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
fun CalendarScreen() {
    val today = LocalDate.now()
    var currentMonth by remember { mutableStateOf(today.withDayOfMonth(1)) }
    var selectedDate by remember { mutableStateOf<LocalDate?>(null) }

    val calendarData = remember {
        val map = mutableMapOf<LocalDate, MutableList<CalendarItem>>()
        map[LocalDate.of(2025, 10, 25)] = mutableListOf(
            CalendarItem("Annual Sports Day", "Event", "A day of sports, games, and competitions for all students.", Color(0xFF42A5F5))
        )
        map[LocalDate.of(2025, 11, 15)] = mutableListOf(
            CalendarItem("Cultural Fest 2025", "Event", "A celebration of art, music, and dance.", Color(0xFF42A5F5))
        )
        map[LocalDate.of(2025, 10, 10)] = mutableListOf(
            CalendarItem("Mid-Sem Exams start", "Exam", "All mid-semester exams begin today.", Color(0xFFEF5350))
        )
        map[LocalDate.of(2025, 10, 17)] = mutableListOf(
            CalendarItem("Mid-Sem Exams end", "Exam", "Final day of mid-semester exams.", Color(0xFFEF5350))
        )
        map[LocalDate.of(2025, 10, 2)] = mutableListOf(
            CalendarItem("Gandhi Jayanti", "Holiday", "A national holiday.", Color(0xFF66BB6A))
        )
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
                    val eventColor = calendarData[date]?.firstOrNull()?.color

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

        selectedDate?.let { date ->
            val eventsForDate = calendarData[date] ?: emptyList()
            EventListForDate(date, eventsForDate)
        }
    }
}

@Composable
fun EventListForDate(date: LocalDate, events: List<CalendarItem>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp)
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
                EventDetailCard(item)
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
fun EventDetailCard(item: CalendarItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(item.color)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = item.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }
        }
    }
}

// =================== Messages Screen ===================
data class Message(val content: String, val relativeTime: String, val detailedTime: String, var isRead: Boolean)

@Composable
fun MessagesScreen() {
    val messages = remember {
        mutableStateListOf(
            Message(
                content = "Special dinner on Friday: Biryani and Kheer!",
                relativeTime = "10:30 AM",
                detailedTime = "Friday, Aug 9, 2025, at 10:30 AM",
                isRead = false
            ),
            Message(
                content = "Mess timings changed for Sunday: Breakfast from 8 AM to 10 AM.",
                relativeTime = "Yesterday",
                detailedTime = "Thursday, Aug 8, 2025, at 5:00 PM",
                isRead = false
            ),
            Message(
                content = "Mess will be closed for maintenance on Tuesday from 2 PM to 5 PM.",
                relativeTime = "Last Week",
                detailedTime = "Tuesday, Aug 5, 2025, at 9:00 AM",
                isRead = true
            )
        )
    }

    var selectedMessage by remember { mutableStateOf<Message?>(null) }

    Crossfade(targetState = selectedMessage, animationSpec = tween(500), label = "MessagesScreenCrossfade") { message ->
        if (message == null) {
            MessagesList(messages) { clickedMessage ->
                clickedMessage.isRead = true
                selectedMessage = clickedMessage
            }
        } else {
            MessageDetailScreen(message) {
                selectedMessage = null
            }
        }
    }
}

@Composable
fun MessagesList(messages: List<Message>, onMessageClick: (Message) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Messages",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(bottom = 24.dp)
        )
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(messages) { message ->
                MessageCard(message) { onMessageClick(message) }
            }
        }
    }
}

@Composable
fun MessageCard(message: Message, onCardClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onCardClick),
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
                    text = message.content,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = if (!message.isRead) FontWeight.Bold else FontWeight.Normal
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = message.relativeTime,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }
            if (!message.isRead) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(Color.Green)
                )
            }
        }
    }
}

@Composable
fun MessageDetailScreen(message: Message, onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Back to Messages")
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Message Details",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        Text(
            text = message.content,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Text(
            text = "Sent: ${message.detailedTime}",
            style = MaterialTheme.typography.bodySmall,
            color = Color.Gray
        )
    }
}

// =================== Campus Section ===================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CampusScreen() {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Map", "Contact", "Complaints", "Lost &\nFound")

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.fillMaxWidth()
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(title, textAlign = TextAlign.Center) }
                )
            }
        }
        Box(modifier = Modifier.weight(1f)) {
            Crossfade(targetState = selectedTab, animationSpec = tween(300), label = "CampusScreenCrossfade") { tabIndex ->
                when (tabIndex) {
                    0 -> CampusMapScreen()
                    1 -> ContactInfoScreen()
                    2 -> ComplaintsScreen()
                    3 -> LostAndFoundScreen()
                }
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
    val locations = listOf(
        CampusLocation("Academic Block 1", "The main building for B.Tech classes.", Color(0xFFE57373)),
        CampusLocation("Library", "Central library with extensive resources.", Color(0xFF64B5F6)),
        CampusLocation("Sports Complex", "Includes a gym, swimming pool, and courts.", Color(0xFF81C784)),
        CampusLocation("Kanhar Hostel", "Boys' Hostel (BH1).", Color(0xFFFFB74D)),
        CampusLocation("Indravati Hostel", "Girls' Hostel (GH1).", Color(0xFF9575CD)),
        CampusLocation("Gopad Hostel", "Boys' Hostel (BH2).", Color(0xFFFFD54F)),
        CampusLocation("Shivnath Hostel", "Married Scholar Hostel (MSH).", Color(0xFF4DB6AC)),
    )

    var selectedLocation by remember { mutableStateOf<CampusLocation?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "IIT Bhilai Campus Map",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
            textAlign = TextAlign.Center
        )
        Text(
            text = "Tap on a location to view details.",
            style = MaterialTheme.typography.bodyLarge,
            color = Color.Gray,
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            textAlign = TextAlign.Center
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp),
            elevation = CardDefaults.cardElevation(4.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFEFEBE9))
            ) {
                MapPin(
                    location = locations.first { it.name == "Academic Block 1" },
                    modifier = Modifier.align(Alignment.TopCenter).offset(y = 20.dp),
                    onClick = { selectedLocation = it },
                    isSelected = selectedLocation == locations.first { it.name == "Academic Block 1" }
                )

                MapPin(
                    location = locations.first { it.name == "Library" },
                    modifier = Modifier.align(Alignment.Center).offset(y = (-40).dp),
                    onClick = { selectedLocation = it },
                    isSelected = selectedLocation == locations.first { it.name == "Library" }
                )

                MapPin(
                    location = locations.first { it.name == "Sports Complex" },
                    modifier = Modifier.align(Alignment.BottomCenter).offset(y = (-20).dp),
                    onClick = { selectedLocation = it },
                    isSelected = selectedLocation == locations.first { it.name == "Sports Complex" }
                )

                MapPin(
                    location = locations.first { it.name == "Kanhar Hostel" },
                    modifier = Modifier.align(Alignment.CenterStart).offset(x = 20.dp),
                    onClick = { selectedLocation = it },
                    isSelected = selectedLocation == locations.first { it.name == "Kanhar Hostel" }
                )
                MapPin(
                    location = locations.first { it.name == "Gopad Hostel" },
                    modifier = Modifier.align(Alignment.CenterEnd).offset(x = (-20).dp),
                    onClick = { selectedLocation = it },
                    isSelected = selectedLocation == locations.first { it.name == "Gopad Hostel" }
                )
                MapPin(
                    location = locations.first { it.name == "Indravati Hostel" },
                    modifier = Modifier.align(Alignment.TopStart).offset(x = 20.dp, y = 100.dp),
                    onClick = { selectedLocation = it },
                    isSelected = selectedLocation == locations.first { it.name == "Indravati Hostel" }
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(locations) { location ->
                LocationCard(
                    location = location,
                    isSelected = selectedLocation == location,
                    onClick = { selectedLocation = location }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        selectedLocation?.let { location ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(4.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = location.name,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Text(
                        text = location.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }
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
data class Contact(val name: String, val role: String, val phone: String, val email: String? = null)

@Composable
fun ContactInfoScreen() {
    val contacts = listOf(
        Contact("Health Center", "Reception", "123-456-7890"),
        Contact("Emergency Ambulance", "Health Center", "123-456-7891"),
        Contact("Dr. Priya Sharma", "Health Center", "123-456-7892"),
        Contact("R. P. Singh", "Warden (Kanhar Hostel)", "987-654-3210"),
        Contact("Anjali Gupta", "Warden (Indravati Hostel)", "987-654-3211"),
        Contact("Anti-Ragging Helpline", "Helpline", "1800-123-4567"),
        Contact("Nasha Mukthi Committee", "Helpline", "1800-987-6543"),
        Contact("Maintenance", "Power & Water", "987-654-3212")
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Important Contacts",
                style = MaterialTheme.typography.headlineLarge,
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                textAlign = TextAlign.Center
            )
        }
        items(contacts) { contact ->
            ContactCard(contact)
        }
    }
}

@Composable
fun ContactCard(contact: Contact) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(2.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = contact.name,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = contact.role,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Phone,
                    contentDescription = "Phone",
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = contact.phone)
            }
        }
    }
}

// Data class and composable for Complaints Screen
data class Complaint(
    val id: Int,
    val title: String,
    val description: String,
    var status: String,
    val date: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComplaintsScreen() {
    val complaints = remember {
        mutableStateListOf(
            Complaint(1, "Mess food quality issue", "The quality of rice and dal is very poor today.", "Pending", "Aug 1, 2025"),
            Complaint(2, "Water cooler not working", "Water cooler on the 2nd floor of Kanhar hostel is broken.", "Resolved", "Jul 28, 2025")
        )
    }

    var showAddComplaintSheet by remember { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddComplaintSheet = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add Complaint")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "My Complaints",
                    style = MaterialTheme.typography.headlineLarge,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    textAlign = TextAlign.Center
                )
            }
            items(complaints) { complaint ->
                ComplaintCard(complaint)
            }
        }
    }

    if (showAddComplaintSheet) {
        AddComplaintSheet(
            onDismiss = { showAddComplaintSheet = false },
            onAddComplaint = { title, description ->
                val newId = complaints.size + 1
                complaints.add(
                    0, Complaint(newId, title, description, "Pending", LocalDate.now().format(DateTimeFormatter.ofPattern("MMM d, yyyy")))
                )
                showAddComplaintSheet = false
            }
        )
    }
}

@Composable
fun ComplaintCard(complaint: Complaint) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(2.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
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
            Row(verticalAlignment = Alignment.CenterVertically) {
                val statusColor = if (complaint.status == "Resolved") Color.Green else Color.Red
                val statusIcon = if (complaint.status == "Resolved") Icons.Default.CheckCircle else Icons.Default.Warning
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
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddComplaintSheet(onDismiss: () -> Unit, onAddComplaint: (String, String) -> Unit) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Add a New Complaint",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            Button(
                onClick = { /* Handle image upload */ },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Upload Image")
            }
            Spacer(modifier = Modifier.height(16.dp))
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
            Button(
                onClick = { onAddComplaint(title, description) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Submit Complaint")
            }
        }
    }
}

// Data class and composable for Lost and Found Screen
data class LostItem(
    val id: Int,
    val title: String,
    val location: String,
    val image: ImageVector,
    val dateFound: String,
    val contactInfo: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LostAndFoundScreen() {
    val lostItems = remember {
        mutableStateListOf(
            LostItem(1, "Red Water Bottle", "Near Academic Block 1", Icons.Default.Image, "Aug 5, 2025", "Contact: John Doe, 9876543210"),
            LostItem(2, "Silver Key Ring", "Hostel Mess", Icons.Default.Image, "Aug 3, 2025", "Contact: Jane Smith, 9876543211")
        )
    }
    var showAddItemSheet by remember { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddItemSheet = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add Found Item")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "Lost & Found",
                    style = MaterialTheme.typography.headlineLarge,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    textAlign = TextAlign.Center
                )
            }
            items(lostItems) { item ->
                LostItemCard(item)
            }
        }
    }

    if (showAddItemSheet) {
        AddItemSheet(
            onDismiss = { showAddItemSheet = false },
            onAddItem = { title, location, contactInfo ->
                val newId = lostItems.size + 1
                lostItems.add(
                    0, LostItem(newId, title, location, Icons.Default.Image, LocalDate.now().format(DateTimeFormatter.ofPattern("MMM d, yyyy")), contactInfo)
                )
                showAddItemSheet = false
            }
        )
    }
}

@Composable
fun LostItemCard(item: LostItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(2.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.LightGray),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = item.image,
                    contentDescription = null,
                    modifier = Modifier.size(40.dp),
                    tint = Color.Gray
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Found at: ${item.location}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "Date: ${item.dateFound}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Contact: ${item.contactInfo}",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddItemSheet(onDismiss: () -> Unit, onAddItem: (String, String, String) -> Unit) {
    var title by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var contactInfo by remember { mutableStateOf("") }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Add a Found Item",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            Button(
                onClick = { /* Handle image upload */ },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Upload Image")
            }
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Item Name") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            )
            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                label = { Text("Found Location") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            )
            OutlinedTextField(
                value = contactInfo,
                onValueChange = { contactInfo = it },
                label = { Text("Contact Info") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            )
            Button(
                onClick = { onAddItem(title, location, contactInfo) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Submit")
            }
        }
    }
}

// =================== Previews ===================
@Preview(showBackground = true, name = "Welcome Screen Preview")
@Composable
fun WelcomeScreenPreview() {
    MitramTheme {
        WelcomeScreen(onLoginSuccess = {})
    }
}

@Preview(showBackground = true, name = "Login Screen Preview")
@Composable
fun LoginScreenPreview() {
    MitramTheme {
        LoginScreen(onLoginSuccess = {}, onBack = {})
    }
}

@Preview(showBackground = true, name = "Password Setup Screen Preview")
@Composable
fun PasswordSetupScreenPreview() {
    MitramTheme {
        PasswordSetupScreen(onPasswordSet = {}, onBack = {})
    }
}
