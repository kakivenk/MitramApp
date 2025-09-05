package com.example.mitram

import android.content.ActivityNotFoundException
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Feedback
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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import android.content.Intent
import android.net.Uri
import android.widget.Toast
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.People
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.net.URLEncoder
import androidx.compose.foundation.text.KeyboardOptions
//import androidx.compose.foundation.text.KeyboardType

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
        Spacer(modifier = Modifier.height(16.dp))
        WebsiteLinkCard(
            title = "Polaris",
            url = "https://polaris.iitbhilai.ac.in/",
            uriHandler = uriHandler
        )
        Spacer(modifier = Modifier.height(16.dp))
        WebsiteLinkCard(
            title = "Placement Cell(CCPS)",
            url = "https://www.iitbhilai.ac.in/index.php?pid=placement_login",
            uriHandler = uriHandler
        )
        Spacer(modifier = Modifier.height(16.dp))
        WebsiteLinkCard(
            title = "Smart Card Attendance",
            url = "https://attendance.iitbhilai.ac.in/smartaccess/",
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
    val context = LocalContext.current
    var amountText by remember { mutableStateOf("1") } // Default amount is 10
    val founderUpiId = "kesgiremahesh005@okicici" // Replace with the founder's UPI ID
    val founderName = "Mahesh Kesgire" // Replace with the founder's name

    // Function to generate and launch the UPI intent
    fun launchUpiPayment() {
        val amount = amountText.toFloatOrNull() ?: 0f
//        if (amount < 10) {
//            Toast.makeText(context, "Minimum donation amount is ₹10", Toast.LENGTH_SHORT).show()
//            return
//        }

        // Encode parameters for the deep link
        val encodedNote = URLEncoder.encode("Donation for MITRAM app", "UTF-8")
        val encodedName = URLEncoder.encode(founderName, "UTF-8")

        // Construct the UPI deep link
        val uri = Uri.parse("upi://pay?pa=$founderUpiId&pn=$encodedName&mc=8732&tr=&am=$amount&cu=INR&tn=$encodedNote")

        // Create a new Intent for the UPI URI
        val upiIntent = Intent(Intent.ACTION_VIEW, uri)

        try {
            // Use Intent.createChooser to show a list of all UPI apps
            val chooserIntent = Intent.createChooser(upiIntent, "Pay via...")
            context.startActivity(chooserIntent)
        } catch (e: ActivityNotFoundException) {
            // Handle cases where no UPI app is available
            Toast.makeText(context, "No UPI app found on your device.", Toast.LENGTH_SHORT).show()
        }
    }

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

                // Donation amount input field
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Enter Amount (₹)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = ::launchUpiPayment,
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
        // New card for "About Us"
        AboutAppCard(
            title = "About Us",
            description = "Learn about the team behind the app.",
            icon = Icons.Default.People,
            onClick = { onNavigateTo("AboutUs") }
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
            Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    "Mitram App",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Version: 1.0.0",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(16.dp))
                Divider()
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    "A student companion app for IIT Bhilai.",
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "First Release",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedbackScreen(
    onBack: () -> Unit,
    snackbarHostState: SnackbarHostState
) {
    // This part of the code is not shown in the original prompt, but it's
    // required for the functionality, so it's included here.
    val firestoreManager = remember { FirestoreManager() }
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
        IconButton(
            onClick = onBack,
            modifier = Modifier.align(Alignment.Start)
        ) {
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
                scope.launch {
                    val success = firestoreManager.submitFeedback(feedbackTitle, feedbackDescription)
                    if (success) {
                        snackbarHostState.showSnackbar("Thank you for your feedback! It has been submitted.")
                        feedbackTitle = ""
                        feedbackDescription = ""
                    } else {
                        snackbarHostState.showSnackbar("Failed to submit feedback. Please try again.")
                    }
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
// This is a placeholder for the FirestoreManager class.
// In a real app, this should be in its own file.
// For demonstration purposes, it's defined here to make the code runnable.
data class FeedbackItem(
    val studentId: String? = null,
    val title: String = "",
    val description: String = "",
    val userId: String = "",
    val timestamp: Long = 0
)



// New About Us Screen
@Composable
fun AboutUsScreen(onBack: () -> Unit) {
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
            text = "About Us",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(4.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Section for Team Name
                Text(
                    text = "Team Ekta",
                    style = MaterialTheme.typography.titleLarge
                )
                Divider(modifier = Modifier.padding(vertical = 8.dp))
                Text(
                    text = "Team Ekta is a group of dedicated students from IIT Bhilai, united by a common goal: to create a comprehensive digital solution that enhances campus life for every student.",
                    style = MaterialTheme.typography.bodyLarge
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Section for Mission Statement
                Text(
                    text = "Our Mission",
                    style = MaterialTheme.typography.titleLarge
                )
                Divider(modifier = Modifier.padding(vertical = 8.dp))
                Text(
                    text = "Our mission is to foster a more connected and efficient community by providing a platform that addresses the daily needs and challenges of students.",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}