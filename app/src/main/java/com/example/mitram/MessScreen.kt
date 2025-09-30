package com.example.mitram

import android.icu.text.SimpleDateFormat
import android.icu.util.Calendar
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LocalDining
import androidx.compose.material.icons.filled.Nightlight
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarOutline
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.rememberDatePickerState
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import java.util.concurrent.TimeUnit
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.DatePicker
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Card
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarOutline
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.ktx.firestore
import kotlinx.coroutines.tasks.await

data class Meal(val mealTime: String, val menuItems: String, val isVeg: Boolean = true)

data class DailyMenu(val day: String, val meals: List<Meal>)

data class Transaction(val date: String, val description: String, val amount: Double)

data class MessChangeRequest(

    val id: String,

    val userId: String,

    val studentId: String,

    val currentMess: String,

    val requestedMess: String,

    val status: String,

    val timestamp: Timestamp? = null

)



// =================== Mess Screen ===================

// =================== Mess Screen ===================

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MessScreen(isAdmin: Boolean, snackbarHostState: SnackbarHostState) {
    val tabs = if (isAdmin) {
        listOf("Today's Menu", "Weekly Menu", "My Mess", "Requests", "Meal Feedback")
    } else {
        listOf("Today's Menu", "Weekly Menu", "My Mess")
    }
    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState(initialPage = 0) { tabs.size }
    var selectedTab by remember { mutableStateOf(0) }

    LaunchedEffect(pagerState.currentPage) {
        selectedTab = pagerState.currentPage
    }

    Column(modifier = Modifier.fillMaxSize()) {
        if (isAdmin) {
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
                        text = { Text(title) }
                    )
                }
            }
        } else {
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
        }
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f)
        ) { page ->
            when (page) {
                0 -> DailyMenuContent(isAdmin, snackbarHostState)
                1 -> WeeklyMenuScreen(isAdmin)
                2 -> MyMessScreen(snackbarHostState)
                3 -> if (isAdmin) MessChangeRequestsScreen() else Spacer(Modifier)
                4 -> if (isAdmin) FeedbackAdminScreen() else Spacer(Modifier)
            }
        }
    }
}


// =================== Daily Menu Section ===================

// =================== Daily Menu Section ===================
@Composable
fun DailyMenuContent(isAdmin: Boolean, snackbarHostState: SnackbarHostState) {
    // State to hold today's menu from Firestore
    var todayMenu by remember { mutableStateOf<List<Meal>>(emptyList()) }
    // State to track which meals the user has already submitted feedback for
    var submittedFeedbackMeals by remember { mutableStateOf<Set<String>>(emptySet()) }
    // Other states for user and date information
    val todayDayOfWeek = LocalDate.now().dayOfWeek.getDisplayName(TextStyle.FULL, Locale.ENGLISH)
    val todayDate = LocalDate.now().toString()
    var userMessFound by remember { mutableStateOf(true) }

    // Use a LaunchedEffect to fetch data from Firestore only once
    LaunchedEffect(Unit) {
        val db = Firebase.firestore
        val currentUser = Firebase.auth.currentUser?.uid ?: return@LaunchedEffect

        // Fetch user's current mess
        val userDoc = db.collection("users").document(currentUser).get().await()
        val userMess = userDoc.getString("currentMess")

        if (userMess != null && userMess.isNotEmpty()) {
            try {
                // Fetch today's menu for the user's mess
                val docRef = db.collection("mess_menus").document(userMess).collection("menu").document(todayDayOfWeek).get().await()
                if (docRef.exists()) {
                    val mealsFromFirestore = docRef.get("meals") as? List<Map<String, Any>>
                    val mealsList = mealsFromFirestore?.map {
                        Meal(
                            mealTime = it["mealTime"] as String,
                            menuItems = it["menuItems"] as String
                        )
                    }
                    if (mealsList != null) {
                        todayMenu = mealsList
                    }
                }
            } catch (e: Exception) {
                println("Error fetching daily menu: $e")
            }
            userMessFound = true
        } else {
            userMessFound = false
        }

        // Fetch user's feedback for today to check for prior submissions
        try {
            val feedbackDocs = db.collection("meal_feedback")
                .whereEqualTo("userId", currentUser)
                .whereEqualTo("day", todayDate)
                .get().await()
            // Update the set with the meal times for which feedback has been submitted
            submittedFeedbackMeals = feedbackDocs.documents.mapNotNull { it.getString("mealTime") }.toSet()
        } catch (e: Exception) {
            println("Error fetching user feedback: $e")
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        NoFoodWasteCard()
        Spacer(modifier = Modifier.height(16.dp))
        // Only show status cards if it's currently meal time
        if (isMealTime()) {
            SeatAvailabilityCard()
            Spacer(modifier = Modifier.height(16.dp))
            if (isAdmin) {
                AdminMessStatusControl()
                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        // Render the menu cards or a placeholder message
        if (todayMenu.isNotEmpty()) {
            todayMenu.forEach { meal ->
                MealCard(
                    mealTime = meal.mealTime,
                    menuItems = meal.menuItems,
                    snackbarHostState = snackbarHostState,
                    isFeedbackSubmitted = submittedFeedbackMeals.contains(meal.mealTime),
                    // Pass a callback to update the state immediately after submission
                    onFeedbackSubmitted = {
                        // This updates the set, triggering a recomposition
                        submittedFeedbackMeals = submittedFeedbackMeals + meal.mealTime
                    }
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        } else {
            if (!userMessFound) {
                Text(
                    text = "Please set up your mess in profile",
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.error
                )
            } else {
                Text(text = "Menu not available for today.", style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}


@Composable
fun NoFoodWasteCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.Fastfood,
                contentDescription = "Food Icon",
                tint = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Please do not waste food.",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
        }
    }
}


@Composable
fun SeatAvailabilityCard() {
    var messStatus by remember { mutableStateOf("loading") }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        val statusDocRef = Firebase.firestore.collection("mess_status").document("current_status")
        statusDocRef.addSnapshotListener { snapshot, e ->
            if (e != null) {
                println("Listen failed: $e")
                return@addSnapshotListener
            }
            if (snapshot != null && snapshot.exists()) {
                messStatus = snapshot.getString("status") ?: "low"
            }
        }
    }

    val (statusText, statusColor) = when (messStatus) {
        "low" -> Pair("Come Now, Plenty of Seats!", Color(0xFF4CAF50))
        "medium" -> Pair("Filling Up, Find a Seat Quickly!", Color(0xFFFFC107))
        "crowded" -> Pair("Very Crowded, Please Wait!", Color(0xFFFF0000))
        else -> Pair("Loading status...", Color.Gray)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth(), // Removed the fixed height constraint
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
fun AdminMessStatusControl() {
    val scope = rememberCoroutineScope()
    var currentStatus by remember { mutableStateOf("loading") }

    LaunchedEffect(Unit) {
        val statusDocRef = Firebase.firestore.collection("mess_status").document("current_status")
        statusDocRef.addSnapshotListener { snapshot, e ->
            if (e != null) {
                println("Listen failed: $e")
                return@addSnapshotListener
            }
            if (snapshot != null && snapshot.exists()) {
                currentStatus = snapshot.getString("status") ?: "low"
            }
        }
    }

    // Function to update mess status in Firestore
    fun updateMessStatus(status: String) {
        val statusDocRef = Firebase.firestore.collection("mess_status").document("current_status")
        statusDocRef.set(mapOf("status" to status))
            .addOnSuccessListener { println("Mess status updated to $status") }
            .addOnFailureListener { e -> println("Error updating status: $e") }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp), // Added horizontal padding for the card itself
        elevation = CardDefaults.cardElevation(4.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant) // A subtle background color
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Set Mess Status",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 12.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Button for "Low" status
                StatusButton(
                    text = "Low",
                    status = "low",
                    currentStatus = currentStatus,
                    onClick = { scope.launch { updateMessStatus("low") } }
                )
                // Button for "Medium" status
                StatusButton(
                    text = "Medium",
                    status = "medium",
                    currentStatus = currentStatus,
                    onClick = { scope.launch { updateMessStatus("medium") } }
                )
                // Button for "High" (Crowded) status
                StatusButton(
                    text = "High",
                    status = "crowded", // Ensure consistency with Firestore value
                    currentStatus = currentStatus,
                    onClick = { scope.launch { updateMessStatus("crowded") } }
                )
            }
        }
    }
}

@Composable
fun RowScope.StatusButton(
    text: String,
    status: String,
    currentStatus: String,
    onClick: () -> Unit
) {
    val isSelected = currentStatus == status
    val buttonColors = if (isSelected) {
        ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary, // Active color
            contentColor = MaterialTheme.colorScheme.onPrimary
        )
    } else {
        ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer, // Inactive color
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
        )
    }

    Button(
        onClick = onClick,
        // The button should always be enabled, but its appearance changes
        enabled = true,
        modifier = Modifier
            .weight(1f) // Ensures equal width distribution
            .padding(horizontal = 4.dp), // Space between buttons
        shape = RoundedCornerShape(8.dp),
        colors = buttonColors,
        contentPadding = PaddingValues(vertical = 12.dp) // Added vertical padding for better height
    ) {
        Text(
            text = text,
            textAlign = TextAlign.Center,
            maxLines = 1, // Ensure text stays on one line
            overflow = TextOverflow.Ellipsis // Add ellipsis if text is too long (though unlikely here)
        )
    }
}

private fun getMealEmoji(mealTime: String): String {
    return when (mealTime.toLowerCase(Locale.ROOT)) {
        "breakfast" -> "🍳"
        "lunch" -> "🥗"
        "dinner" -> "🍲"
        else -> ""
    }
}

// =================== Meal Card Section ===================
@Composable
fun MealCard(
    mealTime: String,
    menuItems: String,
    snackbarHostState: SnackbarHostState,
    isFeedbackSubmitted: Boolean,
    onFeedbackSubmitted: () -> Unit
) {
    var showFeedback by remember { mutableStateOf(false) }
    var showThankYouMessage by remember { mutableStateOf(false) }

    val canGiveFeedback = isFeedbackPeriodActive(mealTime)

    LaunchedEffect(showThankYouMessage) {
        if (showThankYouMessage) {
            delay(1000)
            showThankYouMessage = false
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${getMealEmoji(mealTime)} ",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = mealTime,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            MealItemsList(menuItems = menuItems)
            Spacer(modifier = Modifier.height(16.dp))

            if (isFeedbackSubmitted) {
                if (showThankYouMessage) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Star icon",
                            tint = Color(0xFFFFD700),
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Thank You For Your Feedback!",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    Text(
                        text = "Feedback Submitted",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else if (canGiveFeedback) {
                Button(
                    onClick = { showFeedback = !showFeedback },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Give Feedback")
                }
                if (showFeedback) {
                    FeedbackForMeal(
                        mealTime = mealTime,
                        snackbarHostState = snackbarHostState,
                        onFeedbackSubmitted = {
                            showFeedback = false
                            showThankYouMessage = true
                            onFeedbackSubmitted()
                        }
                    )
                }
            }
        }
    }
}

// Private helper function to check if the current time is after the meal time
private fun isAfterMealTime(mealTime: String): Boolean {
    val now = LocalTime.now()
    val mealEndTime = when (mealTime.toLowerCase(Locale.ROOT)) {
        "breakfast" -> LocalTime.of(10, 0) // End of breakfast
        "lunch" -> LocalTime.of(14, 30)   // End of lunch
        "dinner" -> LocalTime.of(22, 0)   // End of dinner
        else -> null
    }
    return mealEndTime != null && now.isAfter(mealEndTime)
}


// --- NEW HELPER COMPOSABLE ---
@Composable
fun MealItemsList(menuItems: String) {
    // Split the comma-separated string into a list of individual items
    val itemsList = menuItems.split(", ")

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        itemsList.forEach { item ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                // You can use a bullet point or a small icon here
                Icon(
                    imageVector = Icons.Default.LocalDining,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = item.trim(), // trim() removes leading/trailing whitespace
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}


// =================== Feedback Composable ===================
@Composable
fun FeedbackForMeal(
    mealTime: String,
    snackbarHostState: SnackbarHostState,
    onFeedbackSubmitted: () -> Unit
) {
    var rating by remember { mutableStateOf(0) }
    var comment by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val today = LocalDate.now().toString()

    val isFeedbackEnabled = isFeedbackPeriodActive(mealTime)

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
            onClick = {
                if (rating > 0) {
                    scope.launch {
                        val success = saveMealFeedback(mealTime, rating, comment, today)
                        if (success) {
                            snackbarHostState.showSnackbar("Feedback submitted! Thank you.")
                            onFeedbackSubmitted()
                        } else {
                            snackbarHostState.showSnackbar("Failed to submit feedback. Please try again.")
                        }
                    }
                } else {
                    scope.launch {
                        snackbarHostState.showSnackbar("Please provide a rating before submitting.")
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            enabled = isFeedbackEnabled && rating > 0
        ) {
            Text("Submit")
        }
    }
}

// Helper function to simulate saving feedback to a backend or local database.
//private suspend fun saveMealFeedback(mealTime: String, rating: Int, comment: String, date: String): Boolean {
//    // In a real application, this would involve API calls or database operations.
//    // For this example, we'll return true to simulate a successful submission.
//    delay(500) // Simulate a network delay
//    return true
//}

// A new helper function to check if the current time is within a meal's feedback window.
fun isFeedbackPeriodActive(mealTime: String): Boolean {
    val currentTime = LocalTime.now()
    val mealStartTime = when (mealTime) {
        "Breakfast" -> LocalTime.of(7, 45) // 7:45 AM
        "Lunch" -> LocalTime.of(12, 30) // 12:30 PM
        "Dinner" -> LocalTime.of(20, 0) // 8:00 PM
        else -> null
    }
    return mealStartTime != null && currentTime.isAfter(mealStartTime)
}

private fun calculateAverageRatings(list: List<Map<String, Any>>): Map<String, Double> {
    val ratingsMap = mutableMapOf<String, MutableList<Long>>()
    list.forEach { feedback ->
        val mealTime = feedback["mealTime"] as? String
        val rating = feedback["rating"] as? Long
        if (mealTime != null && rating != null) {
            ratingsMap.getOrPut(mealTime) { mutableListOf() }.add(rating)
        }
    }
    return ratingsMap.mapValues { (_, ratings) ->
        ratings.average()
    }
}

// =================== Admin Feedback Section ===================
// =================== Admin Feedback Section ===================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedbackAdminScreen() {
    // State variables
    var feedbackList by remember { mutableStateOf<List<Map<String, Any>>>(emptyList()) }
    var selectedMealTime by remember { mutableStateOf<String?>(null) }
    var averageRatings by remember { mutableStateOf<Map<String, Double>>(emptyMap()) }
    val currentUser = Firebase.auth.currentUser?.uid
    var userMessId by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    // New state for selected date
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    val showDatePicker = remember { mutableStateOf(false) }

    // Fetch user's mess ID first
    LaunchedEffect(currentUser) {
        if (currentUser != null) {
            val userDoc = Firebase.firestore.collection("users").document(currentUser).get().await()
            userMessId = userDoc.getString("currentMess")
            isLoading = false
        }
    }

    // Fetch feedback data based on the user's mess and selected date
    LaunchedEffect(userMessId, selectedDate) {
        if (userMessId != null) {
            isLoading = true
            // Use a Firestore listener for real-time updates
            val listenerRegistration = Firebase.firestore.collection("meal_feedback")
                .whereEqualTo("messId", userMessId)
                // Filter by the selected date
                .whereEqualTo("day", selectedDate.toString())
                .addSnapshotListener { snapshot, e ->
                    if (e != null) {
                        println("Listen failed: $e")
                        isLoading = false
                        return@addSnapshotListener
                    }
                    if (snapshot != null) {
                        feedbackList = snapshot.documents.mapNotNull { it.data }
                        averageRatings = calculateAverageRatings(feedbackList)
                        isLoading = false
                    }
                }
        }
    }

    // Handle the date picker dialog
    if (showDatePicker.value) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = selectedDate.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker.value = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            selectedDate = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()
                        }
                        showDatePicker.value = false
                    }
                ) {
                    Text("OK")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Center the heading
        Text(
            text = "Meal Feedback",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.fillMaxWidth(), // Make the Text composable fill the width
            textAlign = TextAlign.Center // Apply the centered alignment
        )
        Spacer(modifier = Modifier.height(16.dp))

        // Date selection row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Feedback for: ${selectedDate.format(DateTimeFormatter.ofPattern("MMM dd, yyyy"))}",
                style = MaterialTheme.typography.bodyLarge
            )
            Spacer(Modifier.weight(1f))
            IconButton(onClick = { showDatePicker.value = true }) {
                Icon(Icons.Default.CalendarToday, contentDescription = "Select Date")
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
        } else if (feedbackList.isEmpty()) {
            Text(
                text = "No feedback available for this date.",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            // Average Ratings Display
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                averageRatings.forEach { (mealTime, avgRating) ->
                    Card(
                        elevation = CardDefaults.cardElevation(2.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = mealTime, style = MaterialTheme.typography.bodyLarge)
                            Text(
                                text = String.format("%.1f/5", avgRating),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))

            // Filter buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                Button(
                    onClick = { selectedMealTime = null },
                    colors = if (selectedMealTime == null) ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary) else ButtonDefaults.buttonColors()
                ) {
                    Text("All")
                }
                Button(
                    onClick = { selectedMealTime = "Breakfast" },
                    colors = if (selectedMealTime == "Breakfast") ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary) else ButtonDefaults.buttonColors()
                ) {
                    Text("Breakfast")
                }
                Button(
                    onClick = { selectedMealTime = "Lunch" },
                    colors = if (selectedMealTime == "Lunch") ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary) else ButtonDefaults.buttonColors()
                ) {
                    Text("Lunch")
                }
                Button(
                    onClick = { selectedMealTime = "Dinner" },
                    colors = if (selectedMealTime == "Dinner") ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary) else ButtonDefaults.buttonColors()
                ) {
                    Text("Dinner")
                }
            }
            Spacer(modifier = Modifier.height(16.dp))

            // Display filtered feedback list
            LazyColumn {
                val filteredList = feedbackList.filter {
                    if (selectedMealTime == null) true
                    else (it["mealTime"] as? String) == selectedMealTime
                }
                items(filteredList) { feedback ->
                    FeedbackItemCard(feedback)
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

// Composable to display a single feedback entry
@Composable
fun FeedbackItemCard(feedback: Map<String, Any>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(2.dp),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            val timestamp = feedback["timestamp"] as? com.google.firebase.Timestamp
            val formattedDate = timestamp?.toDate()?.let {
                SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(it)
            } ?: feedback["day"] as String

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${feedback["mealTime"] as String} | $formattedDate",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            // Display stars for the rating
            Row {
                val rating = (feedback["rating"] as? Long)?.toInt() ?: 0
                for (i in 1..5) {
                    Icon(
                        imageVector = if (i <= rating) Icons.Default.Star else Icons.Default.StarOutline,
                        contentDescription = null,
                        tint = if (i <= rating) Color(0xFFFFD700) else Color.Gray,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            val comment = feedback["comment"] as? String
            if (!comment.isNullOrBlank()) {
                Text(text = "Comment: \"$comment\"", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}



// =================== Weekly Menu Section ===================

// In the Weekly Menu Section
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun WeeklyMenuScreen(isAdmin: Boolean) {
    if (isAdmin) {
        AdminWeeklyMenuScreen()
    } else {
        var weeklyMenu by remember { mutableStateOf<List<DailyMenu>>(emptyList()) }
        var currentMess by remember { mutableStateOf("Loading...") }

        LaunchedEffect(Unit) {
            val user = Firebase.auth.currentUser
            if (user != null) {
                val userDoc = Firebase.firestore.collection("users").document(user.uid).get().await()
                currentMess = userDoc.getString("currentMess") ?: "Default"
                weeklyMenu = fetchWeeklyMenuForMess(currentMess)
            }
        }
        Box(modifier = Modifier.fillMaxSize()) {
            WeeklyMenuDisplay(weeklyMenu)
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AdminWeeklyMenuScreen() {
    var weeklyMenu by remember { mutableStateOf<List<DailyMenu>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var messOptions by remember { mutableStateOf<List<String>>(emptyList()) }
    var selectedMess by remember { mutableStateOf(0) }
    var showEditMenuScreen by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        isLoading = true
        messOptions = fetchAllMessNames()
        if (messOptions.isNotEmpty()) {
            weeklyMenu = fetchWeeklyMenuForMess(messOptions[selectedMess])
        }
        isLoading = false
    }

    LaunchedEffect(selectedMess) {
        if (messOptions.isNotEmpty()) {
            isLoading = true
            weeklyMenu = fetchWeeklyMenuForMess(messOptions[selectedMess])
            isLoading = false
        }
    }

    if (showEditMenuScreen) {
        AdminEditMenuScreen(
            messName = messOptions[selectedMess],
            onBack = { showEditMenuScreen = false },
            onSave = { updatedMenu ->
                scope.launch {
                    saveWeeklyMenuToFirestore(messOptions[selectedMess], updatedMenu)
                    weeklyMenu = updatedMenu
                    showEditMenuScreen = false
                }
            }
        )
    } else {
        Column(modifier = Modifier.fillMaxSize()) {
            if (messOptions.isNotEmpty()) {
                ScrollableTabRow(
                    selectedTabIndex = selectedMess,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    edgePadding = 0.dp,
                    indicator = { tabPositions ->
                        TabRowDefaults.Indicator(
                            modifier = Modifier
                                .tabIndicatorOffset(tabPositions[selectedMess])
                                .height(3.dp),
                            color = Color.White
                        )
                    }
                ) {
                    messOptions.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedMess == index,
                            onClick = { selectedMess = index },
                            text = { Text(title) }
                        )
                    }
                }
            }
            Box(modifier = Modifier.weight(1f)) {
                if (isLoading) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else if (weeklyMenu.isNotEmpty()) {
                    WeeklyMenuDisplay(weeklyMenu)
                } else {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No weekly menu available for ${messOptions.getOrNull(selectedMess) ?: "this mess"}.",
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
                FloatingActionButton(
                    onClick = {
                        if (messOptions.isNotEmpty()) {
                            showEditMenuScreen = true
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(16.dp),
                    shape = CircleShape
                ) {
                    Icon(Icons.Filled.Edit, contentDescription = "Edit Weekly Menu")
                }
            }
        }
    }
}

@Composable
fun AdminEditMenuScreen(messName: String, onBack: () -> Unit, onSave: (List<DailyMenu>) -> Unit) {
    var weeklyMenu by remember { mutableStateOf<List<DailyMenu>>(emptyList()) }
    val scope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        isLoading = true
        weeklyMenu = fetchWeeklyMenuForMess(messName)
        isLoading = false
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                }
                Text(
                    text = "Edit $messName Menu",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(weeklyMenu) { dailyMenu ->
                        MenuEditCard(
                            dailyMenu = dailyMenu,
                            onUpdate = { updatedMenu ->
                                weeklyMenu = weeklyMenu.map { if (it.day == updatedMenu.day) updatedMenu else it }
                            }
                        )
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = {
                scope.launch {
                    onSave(weeklyMenu)
                }
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            shape = CircleShape,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ) {
            Icon(Icons.Filled.Save, contentDescription = "Save Weekly Menu")
        }
    }
}

@Composable

fun WeeklyMenuDisplay(weeklyMenu: List<DailyMenu>) {

    val listState = rememberLazyListState()

    val today = LocalDate.now().dayOfWeek.getDisplayName(TextStyle.FULL, Locale.ENGLISH)

    val todayIndex = weeklyMenu.indexOfFirst { it.day == today }



    if (weeklyMenu.isEmpty()) {

        Box(

            modifier = Modifier.fillMaxSize(),

            contentAlignment = Alignment.Center

        ) {

            Text(

                text = "No weekly menu available yet. Please check back later.",

                style = MaterialTheme.typography.bodyLarge,

                textAlign = TextAlign.Center,

                modifier = Modifier.padding(16.dp)

            )

        }

        return

    }



    LaunchedEffect(Unit) {

        if (todayIndex != -1) {

            listState.animateScrollToItem(todayIndex)

        }

    }



    LazyColumn(

        modifier = Modifier

            .fillMaxSize()

            .padding(horizontal = 16.dp, vertical = 8.dp),

        state = listState,

        verticalArrangement = Arrangement.spacedBy(12.dp)

    ) {

        items(weeklyMenu) { dailyMenu ->

            val isToday = dailyMenu.day == today

            var isExpanded by remember { mutableStateOf(isToday) }



            val cardColor by animateColorAsState(

                targetValue = if (isToday) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,

                animationSpec = tween(500),

                label = "Card color animation"

            )



            Card(

                modifier = Modifier.fillMaxWidth(),

                elevation = CardDefaults.cardElevation(if (isToday) 8.dp else 4.dp),

                shape = RoundedCornerShape(16.dp),

                colors = CardDefaults.cardColors(containerColor = cardColor)

            ) {

                Column(modifier = Modifier.padding(20.dp)) {

                    Row(

                        modifier = Modifier

                            .fillMaxWidth()

                            .clickable { isExpanded = !isExpanded },

                        horizontalArrangement = Arrangement.SpaceBetween,

                        verticalAlignment = Alignment.CenterVertically

                    ) {

                        Text(

                            text = dailyMenu.day,

                            style = MaterialTheme.typography.titleLarge,

                            fontWeight = FontWeight.Bold,

                            color = MaterialTheme.colorScheme.onSurface

                        )

                        Row(verticalAlignment = Alignment.CenterVertically) {

                            if (isToday) {

                                Text(

                                    text = "Today",

                                    style = MaterialTheme.typography.labelMedium,

                                    fontWeight = FontWeight.Bold,

                                    color = MaterialTheme.colorScheme.onPrimary,

                                    modifier = Modifier

                                        .clip(RoundedCornerShape(12.dp))

                                        .background(MaterialTheme.colorScheme.primary)

                                        .padding(horizontal = 12.dp, vertical = 6.dp)

                                )

                                Spacer(modifier = Modifier.width(8.dp))

                            }

                            IconToggleButton(

                                checked = isExpanded,

                                onCheckedChange = { isExpanded = it },

                                colors = IconButtonDefaults.iconToggleButtonColors(

                                    contentColor = MaterialTheme.colorScheme.primary,

                                    checkedContentColor = MaterialTheme.colorScheme.primary

                                )

                            ) {

                                Icon(

                                    imageVector = if (isExpanded) Icons.Default.ArrowBack else Icons.Default.ArrowForward,

                                    contentDescription = if (isExpanded) "Collapse" else "Expand",

                                    modifier = Modifier.size(24.dp)

                                )

                            }

                        }

                    }

                    AnimatedVisibility(

                        visible = isExpanded,

                        enter = expandVertically(),

                        exit = shrinkVertically()

                    ) {

                        Column(modifier = Modifier.padding(top = 16.dp)) {

                            dailyMenu.meals.forEach { meal ->

                                MealRow(meal)

                            }

                        }

                    }

                }

            }

        }

    }

}

@Composable
fun MealRow(meal: Meal) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.LocalDining,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = getMealEmoji(meal.mealTime.split(" ")[0]),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(end = 4.dp)
                )
                Text(
                    text = meal.mealTime.split(" ")[0],
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = meal.menuItems,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}



// =================== Admin Section ===================

@Composable
fun MenuEditCard(dailyMenu: DailyMenu, onUpdate: (DailyMenu) -> Unit) {
    var meals by remember { mutableStateOf(dailyMenu.meals) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(4.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = dailyMenu.day,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            meals.forEachIndexed { index, meal ->
                MealEditField(
                    mealTime = meal.mealTime,
                    menuItems = meal.menuItems,
                    onMenuItemsChange = { newItems ->
                        val updatedMeals = meals.toMutableList().apply {
                            this[index] = this[index].copy(menuItems = newItems)
                        }
                        meals = updatedMeals
                        onUpdate(dailyMenu.copy(meals = updatedMeals))
                    }
                )
            }
        }
    }
}

@Composable
fun MealEditField(mealTime: String, menuItems: String, onMenuItemsChange: (String) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "$mealTime:",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.width(90.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        OutlinedTextField(
            value = menuItems,
            onValueChange = onMenuItemsChange,
            modifier = Modifier.fillMaxWidth(),
            textStyle = MaterialTheme.typography.bodyLarge
        )
    }
}

// =================== My Mess Screen ===================

@Composable

fun MyMessScreen(snackbarHostState: SnackbarHostState) {

    var currentMess by remember { mutableStateOf("Loading...") }

    var mealCounts by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }

    var semesterMealStatus by remember { mutableStateOf<Map<String, List<DailyStatus>>>(emptyMap()) }



// Sample data for demonstration

    val sampleDailyStatuses = listOf(

        DailyStatus(

            date = "25-10-2023",

            meals = mapOf("breakfast" to true, "lunch" to true, "dinner" to false)

        ),

        DailyStatus(

            date = "24-10-2023",

            meals = mapOf("breakfast" to true, "lunch" to false, "dinner" to true)

        ),

        DailyStatus(

            date = "23-10-2023",

            meals = mapOf("breakfast" to true, "lunch" to true, "dinner" to true)

        ),

        DailyStatus(

            date = "22-10-2023",

            meals = mapOf("breakfast" to false, "lunch" to true, "dinner" to true)

        ),

        DailyStatus(

            date = "21-10-2023",

            meals = mapOf("breakfast" to true, "lunch" to true, "dinner" to false)

        ),

        DailyStatus(

            date = "15-11-2023",

            meals = mapOf("breakfast" to true, "lunch" to false, "dinner" to true)

        ),

        DailyStatus(

            date = "14-11-2023",

            meals = mapOf("breakfast" to true, "lunch" to true, "dinner" to true)

        ),

        DailyStatus(

            date = "01-11-2023",

            meals = mapOf("breakfast" to true, "lunch" to false, "dinner" to false)

        ),

        DailyStatus(

            date = "30-09-2023",

            meals = mapOf("breakfast" to true, "lunch" to true, "dinner" to true)

        ),

        DailyStatus(

            date = "29-09-2023",

            meals = mapOf("breakfast" to false, "lunch" to true, "dinner" to false)

        )

    )



    LaunchedEffect(Unit) {

        val user = Firebase.auth.currentUser

        if (user != null) {

            val userDoc = Firebase.firestore.collection("users").document(user.uid).get().await()

            val mess = userDoc.getString("currentMess")

            if (mess != null) {

                currentMess = mess

            }



// Fetch semester meal counts

            val mealsDoc = Firebase.firestore.collection("semester_meal_counts").document(user.uid).get().await()

            if (mealsDoc.exists()) {

                mealCounts = mealsDoc.data?.mapValues { it.value.toString().toIntOrNull() ?: 0 } ?: emptyMap()

            }



// Group sample data by month for the new UI

            semesterMealStatus = sampleDailyStatuses

                .groupBy { status ->

                    val date = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).parse(status.date)

                    SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(date)

                }

                .toSortedMap(compareByDescending {

                    val date = SimpleDateFormat("MMMM yyyy", Locale.getDefault()).parse(it)

                    date.time

                })

        }

    }



    Column(

        modifier = Modifier

            .fillMaxSize()

            .verticalScroll(rememberScrollState())

            .padding(16.dp),

        horizontalAlignment = Alignment.CenterHorizontally,

        ) {

        CurrentMessCard(messName = currentMess)

        Spacer(modifier = Modifier.height(24.dp))

        SemesterMealSummaryCard(mealCounts = mealCounts)

        Spacer(modifier = Modifier.height(24.dp))

        SemesterMealStatusCard(groupedDailyStatuses = semesterMealStatus)

        Spacer(modifier = Modifier.height(24.dp))

        ChangeMessSection(snackbarHostState = snackbarHostState)

    }

}



// =================== Updated Composable: Semester Meal Status ===================

@OptIn(ExperimentalFoundationApi::class)

@Composable

fun SemesterMealStatusCard(groupedDailyStatuses: Map<String, List<DailyStatus>>) {

    var isExpanded by remember { mutableStateOf(false) }



    Card(

        modifier = Modifier.fillMaxWidth(),

        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),

        shape = RoundedCornerShape(12.dp),

        ) {

        Column(

            modifier = Modifier

                .fillMaxWidth()

                .clickable { isExpanded = !isExpanded }

                .padding(16.dp)

        ) {

            Row(

                modifier = Modifier.fillMaxWidth(),

                verticalAlignment = Alignment.CenterVertically,

                horizontalArrangement = Arrangement.SpaceBetween

            ) {

                Text(

                    text = "Semester Meal Status",

                    style = MaterialTheme.typography.titleMedium,

                    fontWeight = FontWeight.Bold

                )

                Icon(

                    imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,

                    contentDescription = if (isExpanded) "Collapse" else "Expand",

                    modifier = Modifier.size(24.dp)

                )

            }

            AnimatedVisibility(

                visible = isExpanded,

                enter = expandVertically(),

                exit = shrinkVertically()

            ) {

                Box(modifier = Modifier.heightIn(max = 400.dp)) { // Adjust max height as needed

                    if (groupedDailyStatuses.isEmpty()) {

                        Text("No meal status data available.", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(top = 16.dp))

                    } else {

                        LazyColumn(

                            state = rememberLazyListState(),

                            modifier = Modifier.padding(top = 16.dp)

                        ) {

                            groupedDailyStatuses.forEach { (month, dailyStatuses) ->

                                stickyHeader {

                                    Card(

                                        modifier = Modifier

                                            .fillMaxWidth()

                                            .padding(vertical = 8.dp),

                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),

                                        ) {

                                        Text(

                                            text = month,

                                            style = MaterialTheme.typography.titleSmall,

                                            fontWeight = FontWeight.Bold,

                                            modifier = Modifier.padding(8.dp)

                                        )

                                    }

                                }

                                items(dailyStatuses) { status ->

                                    DailyStatusItem(status)

                                    Divider(modifier = Modifier.padding(vertical = 4.dp))

                                }

                            }

                        }

                    }

                }

            }

        }

    }

}



@Composable

fun DailyStatusItem(status: DailyStatus) {

    Column(

        modifier = Modifier

            .fillMaxWidth()

            .padding(vertical = 8.dp)

    ) {

        Text(

            text = "Date: ${status.date}",

            style = MaterialTheme.typography.bodyLarge,

            fontWeight = FontWeight.Medium

        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(

            modifier = Modifier.fillMaxWidth(),

            horizontalArrangement = Arrangement.SpaceBetween

        ) {

// Breakfast

            Row(verticalAlignment = Alignment.CenterVertically) {

                Text(text = "Breakfast: ", style = MaterialTheme.typography.bodyMedium)

                Icon(

                    imageVector = if (status.meals["breakfast"] == true) Icons.Default.CheckCircle else Icons.Default.Cancel,

                    contentDescription = null,

                    tint = if (status.meals["breakfast"] == true) Color(0xFF4CAF50) else Color(0xFFF44336),

                    modifier = Modifier.size(20.dp)

                )

            }

// Lunch

            Row(verticalAlignment = Alignment.CenterVertically) {

                Text(text = "Lunch: ", style = MaterialTheme.typography.bodyMedium)

                Icon(

                    imageVector = if (status.meals["lunch"] == true) Icons.Default.CheckCircle else Icons.Default.Cancel,

                    contentDescription = null,

                    tint = if (status.meals["lunch"] == true) Color(0xFF4CAF50) else Color(0xFFF44336),

                    modifier = Modifier.size(20.dp)

                )

            }

// Dinner

            Row(verticalAlignment = Alignment.CenterVertically) {

                Text(text = "Dinner: ", style = MaterialTheme.typography.bodyMedium)

                Icon(

                    imageVector = if (status.meals["dinner"] == true) Icons.Default.CheckCircle else Icons.Default.Cancel,

                    contentDescription = null,

                    tint = if (status.meals["dinner"] == true) Color(0xFF4CAF50) else Color(0xFFF44336),

                    modifier = Modifier.size(20.dp)

                )

            }

        }

    }

}



// =================== Rest of the code remains unchanged ===================



@Composable

fun SemesterMealSummaryCard(mealCounts: Map<String, Int>) {

    Card(

        modifier = Modifier.fillMaxWidth(),

        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),

        shape = RoundedCornerShape(12.dp),

        ) {

        Column(

            modifier = Modifier

                .fillMaxWidth()

                .padding(16.dp),

            horizontalAlignment = Alignment.CenterHorizontally

        ) {

            Text(

                text = "Semester Meal Summary",

                style = MaterialTheme.typography.titleMedium,

                fontWeight = FontWeight.Bold,

                modifier = Modifier.padding(bottom = 16.dp)

            )

            val meals = listOf("Breakfast", "Lunch", "Dinner")

            meals.forEach { meal ->

                Row(

                    modifier = Modifier

                        .fillMaxWidth()

                        .padding(vertical = 8.dp),

                    horizontalArrangement = Arrangement.SpaceBetween,

                    verticalAlignment = Alignment.CenterVertically

                ) {

                    Row(verticalAlignment = Alignment.CenterVertically) {

                        Icon(

                            imageVector = when (meal) {

                                "Breakfast" -> Icons.Default.WbSunny

                                "Lunch" -> Icons.Default.Fastfood

                                "Dinner" -> Icons.Default.Nightlight

                                else -> Icons.Default.WbSunny

                            },

                            contentDescription = null,

                            tint = MaterialTheme.colorScheme.primary,

                            modifier = Modifier.size(24.dp)

                        )

                        Spacer(modifier = Modifier.width(16.dp))

                        Text(

                            text = meal,

                            style = MaterialTheme.typography.bodyLarge,

                            fontWeight = FontWeight.SemiBold

                        )

                    }

                    Text(

                        text = (mealCounts[meal.toLowerCase()] ?: 0).toString(),

                        style = MaterialTheme.typography.headlineSmall,

                        color = MaterialTheme.colorScheme.secondary,

                        fontWeight = FontWeight.Bold

                    )

                }

            }

        }

    }

}

@Composable

fun CurrentMessCard(messName: String?) {

    Card(

        modifier = Modifier.fillMaxWidth(),

        shape = RoundedCornerShape(12.dp),

        elevation = CardDefaults.cardElevation(4.dp)

    ) {

        Row(

            modifier = Modifier

                .fillMaxWidth()

                .padding(16.dp),

            verticalAlignment = Alignment.CenterVertically,

            horizontalArrangement = Arrangement.Center

        ) {

            Icon(

                imageVector = Icons.Default.RestaurantMenu,

                contentDescription = "Mess Icon",

                tint = MaterialTheme.colorScheme.onSurface,

                modifier = Modifier.size(24.dp)

            )

            Spacer(modifier = Modifier.width(8.dp))

            Text(

                text = "You are in ${messName ?: "N/A"}",

                style = MaterialTheme.typography.titleMedium,

                fontWeight = FontWeight.Bold,

                color = MaterialTheme.colorScheme.onSurface

            )

        }

    }

}



// In the ChangeMessSection
@Composable
fun ChangeMessSection(snackbarHostState: SnackbarHostState) {
    val scope = rememberCoroutineScope()
    var requestState by remember { mutableStateOf<MessChangeRequest?>(null) }
    var isCheckingRequest by remember { mutableStateOf(true) }
    var showMessOptions by remember { mutableStateOf(false) }
    var lastMessChangeTimestamp by remember { mutableStateOf<Timestamp?>(null) }
    var currentMessName by remember { mutableStateOf("") }
    var userMessIsSet by remember { mutableStateOf(false) } // New state variable
    var showApprovedCard by remember { mutableStateOf(false) } // New state variable for approved card visibility

    val messOptions = listOf(
        "Galav Veg Mess",
        "Galav Non-veg Mess",
        "Shree Sai Veg Mess",
        "Shree Sai Non-veg Mess"
    )

    LaunchedEffect(Unit) {
        val currentUser = Firebase.auth.currentUser ?: return@LaunchedEffect
        val userDoc = Firebase.firestore.collection("users").document(currentUser.uid).get().await()
        lastMessChangeTimestamp = userDoc.getTimestamp("lastMessChangeTimestamp")
        currentMessName = userDoc.getString("currentMess") ?: ""
        userMessIsSet = userDoc.contains("currentMess") && userDoc.getString("currentMess")?.isNotEmpty() == true

        Firebase.firestore.collection("mess_change_requests")
            .whereEqualTo("userId", currentUser.uid)
            .addSnapshotListener { snapshots, e ->
                if (e != null) {
                    println("Listen failed: $e")
                    return@addSnapshotListener
                }

                if (snapshots != null && !snapshots.isEmpty) {
                    val doc = snapshots.documents.first()
                    val newRequestState = MessChangeRequest(
                        id = doc.id,
                        userId = doc.getString("userId") ?: "",
                        studentId = doc.getString("studentId") ?: "",
                        currentMess = doc.getString("currentMess") ?: "",
                        requestedMess = doc.getString("requestedMess") ?: "",
                        status = doc.getString("status") ?: "",
                        timestamp = doc.getTimestamp("timestamp")
                    )
                    requestState = newRequestState
                    // Check if approved card should be shown
                    if (newRequestState.status == "approved" && newRequestState.timestamp != null) {
                        val hoursSinceApproved = TimeUnit.MILLISECONDS.toHours(System.currentTimeMillis() - newRequestState.timestamp.toDate().time)
                        showApprovedCard = hoursSinceApproved < 12
                    } else {
                        showApprovedCard = false
                    }
                } else {
                    requestState = null
                    showApprovedCard = false
                }
                isCheckingRequest = false
            }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Change Your Mess",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        if (isCheckingRequest) {
            CircularProgressIndicator(modifier = Modifier.size(32.dp))
        } else {
            if (userMessIsSet) {
                // Display the mess change section only if a mess is already set
                val cooldownTimestamp = when (requestState?.status) {
                    "approved", "rejected" -> requestState?.timestamp
                    else -> lastMessChangeTimestamp
                }

                val now = System.currentTimeMillis()
                val lastEventTime = cooldownTimestamp?.toDate()?.time ?: 0
                val hoursSinceChange = TimeUnit.MILLISECONDS.toHours(now - lastEventTime)
                val daysRemaining = (7 - (hoursSinceChange / 24)).coerceAtLeast(0)

                if (showApprovedCard) {
                    // Display approved card for 12 hours
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        elevation = CardDefaults.cardElevation(4.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Approved",
                                tint = Color(0xFF4CAF50),
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "Request Approved!",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "Your mess has been changed to ${requestState?.requestedMess}.",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "You can change your mess again in $daysRemaining days.",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                } else if (requestState?.status == "pending") {
                    // Display pending request status
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Mess change request pending",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            Text(
                                text = "You requested to change from ${requestState?.currentMess} to ${requestState?.requestedMess}.",
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else if (requestState?.status == "rejected" && hoursSinceChange < 12) {
                    // Display rejected request status for 12 hours
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFCDD2))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Request Rejected 😢",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFC62828)
                            )
                            Text(
                                text = "Your request to change to ${requestState?.requestedMess} was rejected.",
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                } else {
                    // Fallback to the mess change button
                    if (daysRemaining > 0) {
                        Text(
                            text = "You can change your mess again in $daysRemaining days.",
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )
                    } else {
                        ShowMessChangeButton(
                            showMessOptions,
                            messOptions,
                            scope,
                            snackbarHostState,
                            currentMessName,
                            onShowOptions = { showMessOptions = it }
                        )
                    }
                }
            } else {
                // Display message if mess is not set
                Text(
                    text = "Please set up your mess in the profile section to be able to change it.",
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 32.dp)
                )
            }
        }
    }
}



@Composable
fun ShowMessChangeButton(
    showMessOptions: Boolean,
    messOptions: List<String>,
    scope: CoroutineScope,
    snackbarHostState: SnackbarHostState,
    currentMessName: String,
    onShowOptions: (Boolean) -> Unit
) {
    if (showMessOptions) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(4.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                // Header with title and a "Cancel" button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Select a new mess:",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Start,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { onShowOptions(false) }) {
                        Icon(
                            imageVector = Icons.Default.Cancel,
                            contentDescription = "Cancel",
                            tint = Color.Gray
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                messOptions.forEach { mess ->
                    val isCurrentMess = mess == currentMessName
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                val currentUser = Firebase.auth.currentUser
                                if (currentUser != null) {
                                    val userDoc = Firebase.firestore.collection("users").document(currentUser.uid).get().await()
                                    val studentId = userDoc.getString("studentId")
                                    val currentMess = userDoc.getString("currentMess")

                                    val pendingRequest = getPendingMessChangeRequest(currentUser.uid)

                                    if (pendingRequest != null) {
                                        snackbarHostState.showSnackbar("You already have a pending mess change request.")
                                    } else if (studentId != null && currentMess != null) {
                                        val success = sendMessChangeRequest(currentUser.uid, studentId, currentMess, mess)
                                        if (success) {
                                            snackbarHostState.showSnackbar("Mess change request sent to $mess!")
                                            onShowOptions(false)
                                        } else {
                                            snackbarHostState.showSnackbar("Failed to send request. Please try again.")
                                        }
                                    } else {
                                        snackbarHostState.showSnackbar("User data is incomplete. Cannot send request.")
                                    }
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        enabled = !isCurrentMess
                    ) {
                        Text(mess)
                    }
                }
            }
        }
    } else {
        Text(
            text = "Request to change your mess. This requires approval.",
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        OutlinedButton(
            onClick = { onShowOptions(true) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text("Request Mess Change")
        }
    }
}





// Data Classes (keep these as they define the data structure from Firestore)

data class DailyStatus(val date: String, val meals: Map<String, Boolean>)

//data class MessChangeRequest(val id: String, val userId: String, val studentId: String, val currentMess: String, val requestedMess: String, val status: String, val timestamp: Timestamp)

// =================== Admin Requests Section ===================

@Composable

fun MessChangeRequestsScreen() {

    var requests by remember { mutableStateOf<List<MessChangeRequest>>(emptyList()) }

    var isLoading by remember { mutableStateOf(true) }

    val scope = rememberCoroutineScope()



    LaunchedEffect(Unit) {

        requests = fetchAllMessChangeRequests()

        isLoading = false

    }



    Column(

        modifier = Modifier

            .fillMaxSize()

            .padding(16.dp)

    ) {

        Box(

            modifier = Modifier.fillMaxWidth(),

            contentAlignment = Alignment.Center

        ) {

            Text(

                text = "Mess Change Requests",

                style = MaterialTheme.typography.headlineSmall,

                fontWeight = FontWeight.Bold,

                modifier = Modifier.padding(bottom = 16.dp)

            )

        }



        if (isLoading) {

            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {

                CircularProgressIndicator()

            }

        } else {

            val pendingRequests = requests.filter { it.status == "pending" }

            if (pendingRequests.isEmpty()) {

                Box(

                    modifier = Modifier.fillMaxSize(),

                    contentAlignment = Alignment.Center

                ) {

                    Text(

                        text = "No requests for approval.",

                        style = MaterialTheme.typography.titleMedium,

                        color = MaterialTheme.colorScheme.onSurfaceVariant,

                        textAlign = TextAlign.Center,

                        modifier = Modifier.padding(16.dp)

                    )

                }

            } else {

                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {

                    items(pendingRequests) { request ->

                        MessChangeRequestCard(

                            request = request,

                            onAction = { newStatus, userId, newMess ->

                                scope.launch {

                                    val success = updateMessChangeRequestStatus(

                                        requestId = request.id,

                                        newStatus = newStatus,

                                        userId = userId,

                                        newMess = newMess

                                    )

                                    if (success) {

                                        requests = fetchAllMessChangeRequests()

                                    }

                                }

                            }

                        )

                    }

                }

            }

        }

    }

}



@Composable

fun MessChangeRequestCard(request: MessChangeRequest, onAction: (String, String, String) -> Unit) {

    Card(

        modifier = Modifier.fillMaxWidth(),

        elevation = CardDefaults.cardElevation(4.dp),

        shape = RoundedCornerShape(12.dp)

    ) {

        Column(modifier = Modifier.padding(16.dp)) {

            Text(

                text = "Student ID: ${request.studentId}",

                style = MaterialTheme.typography.titleMedium,

                fontWeight = FontWeight.Bold

            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(

                text = "From: ${request.currentMess}",

                style = MaterialTheme.typography.bodyLarge

            )

            Text(

                text = "To: ${request.requestedMess}",

                style = MaterialTheme.typography.bodyLarge

            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(

                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement = Arrangement.SpaceAround

            ) {

                Button(onClick = { onAction("approved", request.userId, request.requestedMess) }) {

                    Text("Approve")

                }

                OutlinedButton(onClick = { onAction("rejected", request.userId, request.requestedMess) }) {

                    Text("Reject")

                }

            }

        }

    }

}





// =================== Firestore Functions ===================

suspend fun fetchWeeklyMenuFromFirestore(messName: String): List<DailyMenu> {
    val db = Firebase.firestore
    val daysOfWeek = DayOfWeek.values().map { it.getDisplayName(TextStyle.FULL, Locale.ENGLISH) }
    try {
        val querySnapshot = db.collection("mess_menus").document(messName).collection("menu").get().await()
        val fetchedMenus = querySnapshot.documents.mapNotNull { doc ->
            val day = doc.id
            val mealsData = doc.get("meals") as? List<Map<String, Any>>
            if (mealsData != null) {
                val mealsList = mealsData.map {
                    Meal(
                        mealTime = it["mealTime"] as String,
                        menuItems = it["menuItems"] as String
                    )
                }
                DailyMenu(day, mealsList)
            } else {
                null
            }
        }
        return daysOfWeek.mapNotNull { day ->
            fetchedMenus.find { it.day.lowercase(Locale.ENGLISH) == day.lowercase(Locale.ENGLISH) }
        }
    } catch (e: Exception) {
        println("Error fetching weekly menu for $messName: $e")
    }
    return emptyList()
}

// New function to fetch all mess names
suspend fun fetchAllMessNames(): List<String> {
    val db = Firebase.firestore
    return try {
        val querySnapshot = db.collection("mess_menus").get().await()
        querySnapshot.documents.map { it.id }
    } catch (e: Exception) {
        println("Error fetching all mess names: $e")
        emptyList()
    }
}

// New function to fetch weekly menu for a specific mess
suspend fun fetchWeeklyMenuForMess(messName: String): List<DailyMenu> {
    val db = Firebase.firestore
    val daysOfWeek = DayOfWeek.values().map { it.getDisplayName(TextStyle.FULL, Locale.ENGLISH) }
    return try {
        val querySnapshot = db.collection("mess_menus").document(messName).collection("menu").get().await()
        val fetchedMenus = querySnapshot.documents.mapNotNull { doc ->
            val day = doc.id
            val mealsData = doc.get("meals") as? List<Map<String, Any>>
            if (mealsData != null) {
                val mealsList = mealsData.map {
                    Meal(
                        mealTime = it["mealTime"] as String,
                        menuItems = it["menuItems"] as String
                    )
                }
                DailyMenu(day, mealsList)
            } else {
                null
            }
        }
        daysOfWeek.mapNotNull { day ->
            fetchedMenus.find { it.day.lowercase(Locale.ENGLISH) == day.lowercase(Locale.ENGLISH) }
        }
    } catch (e: Exception) {
        println("Error fetching weekly menu for $messName: $e")
        emptyList()
    }
}

// In the Firestore functions section
suspend fun saveWeeklyMenuToFirestore(messName: String, weeklyMenu: List<DailyMenu>) {
    val db = Firebase.firestore
    val batch = db.batch()
    weeklyMenu.forEach { dailyMenu ->
        val docRef = db.collection("mess_menus").document(messName).collection("menu").document(dailyMenu.day)
        batch.set(docRef, mapOf(
            "meals" to dailyMenu.meals.map { mapOf("mealTime" to it.mealTime, "menuItems" to it.menuItems) }
        ))
    }
    try {
        batch.commit().await()
        println("Weekly menu for $messName saved successfully!")
    } catch (e: Exception) {
        println("Error saving weekly menu: $e")
    }
}



// In the Firestore functions section
suspend fun saveMealFeedback(
    mealTime: String,
    rating: Int,
    comment: String,
    day: String
): Boolean {
    val db = Firebase.firestore
    val currentUser = Firebase.auth.currentUser ?: return false
    val feedbackData = hashMapOf(
        "timestamp" to FieldValue.serverTimestamp(),
        "mealTime" to mealTime,
        "rating" to rating,
        "comment" to comment,
        "userId" to currentUser.uid,
        "day" to day
    )

    return try {
        // Fetch user's mess ID and student ID
        val userDoc = db.collection("users").document(currentUser.uid).get().await()
        val studentId = userDoc.getString("studentId")
        val messId = userDoc.getString("currentMess")

        if (studentId != null) {
            feedbackData["studentId"] = studentId
        }
        if (messId != null) {
            feedbackData["messId"] = messId
        }

        db.collection("meal_feedback").add(feedbackData).await()
        println("Feedback saved successfully!")
        true
    } catch (e: Exception) {
        println("Error saving feedback: $e")
        false
    }
}



suspend fun sendMessChangeRequest(userId: String, studentId: String, currentMess: String, requestedMess: String): Boolean {

    val db = Firebase.firestore

    val requestData = hashMapOf(

        "userId" to userId,

        "studentId" to studentId,

        "currentMess" to currentMess,

        "requestedMess" to requestedMess,

        "status" to "pending",

        "timestamp" to FieldValue.serverTimestamp()

    )



    return try {

        db.collection("mess_change_requests").add(requestData).await()

        println("Mess change request sent successfully!")

        true

    } catch (e: Exception) {

        println("Error sending mess change request: $e")

        false

    }

}



suspend fun getPendingMessChangeRequest(userId: String): MessChangeRequest? {

    val db = Firebase.firestore

    return try {

        val querySnapshot = db.collection("mess_change_requests")

            .whereEqualTo("userId", userId)

            .whereEqualTo("status", "pending")

            .limit(1)

            .get()

            .await()

        if (querySnapshot.documents.isNotEmpty()) {

            val doc = querySnapshot.documents.first()

            MessChangeRequest(

                id = doc.id,

                userId = doc.getString("userId") ?: "",

                studentId = doc.getString("studentId") ?: "",

                currentMess = doc.getString("currentMess") ?: "",

                requestedMess = doc.getString("requestedMess") ?: "",

                status = doc.getString("status") ?: "",

                timestamp = doc.getTimestamp("timestamp")

            )

        } else {

            null

        }

    } catch (e: Exception) {

        println("Error fetching pending request: $e")

        null

    }

}



suspend fun fetchAllMessChangeRequests(): List<MessChangeRequest> {

    val db = Firebase.firestore

    val requests = mutableListOf<MessChangeRequest>()

    return try {

        val querySnapshot = db.collection("mess_change_requests")

            .get()

            .await()

        querySnapshot.documents.forEach { doc ->

            requests.add(

                MessChangeRequest(

                    id = doc.id,

                    userId = doc.getString("userId") ?: "",

                    studentId = doc.getString("studentId") ?: "",

                    currentMess = doc.getString("currentMess") ?: "",

                    requestedMess = doc.getString("requestedMess") ?: "",

                    status = doc.getString("status") ?: "",

                    timestamp = doc.getTimestamp("timestamp")

                )

            )

        }

        requests

    } catch (e: Exception) {

        println("Error fetching all mess change requests: $e")

        emptyList()

    }

}



suspend fun updateMessChangeRequestStatus(

    requestId: String,

    newStatus: String,

    userId: String? = null,

    newMess: String? = null

): Boolean {

    val db = Firebase.firestore

    return try {

        db.collection("mess_change_requests").document(requestId).update("status", newStatus).await()

        if (newStatus == "approved" && userId != null && newMess != null) {

            val userUpdates = hashMapOf<String, Any>(

                "currentMess" to newMess,

                "lastMessChangeTimestamp" to FieldValue.serverTimestamp()

            )

            db.collection("users").document(userId).update(userUpdates).await()

        }

        true

    } catch (e: Exception) {

        println("Error updating request status: $e")

        false

    }

}



suspend fun updateMessStatus(newStatus: String): Boolean {

    val db = Firebase.firestore

    return try {

        val statusDocRef = db.collection("mess_status").document("current_status")

        statusDocRef.set(mapOf("status" to newStatus)).await()

        true

    } catch (e: Exception) {

        println("Error updating mess status: $e")

        false

    }

}

fun isMealTime(): Boolean {

    val calendar = Calendar.getInstance(Locale.getDefault())

    val hour = calendar.get(Calendar.HOUR_OF_DAY)

    val minute = calendar.get(Calendar.MINUTE)



// Breakfast: 7:45 AM to 10:00 AM

    val isBreakfast = (hour == 7 && minute >= 45) || (hour in 8..9) || (hour == 10 && minute == 0)



// Lunch: 12:30 PM to 2:30 PM

    val isLunch = (hour == 12 && minute >= 30) || (hour == 13) || (hour == 14 && minute <= 30)



// Dinner: 8:00 PM to 10:00 PM

    val isDinner = (hour == 20) || (hour in 21..22) || (hour == 23 && minute == 0)

    return isBreakfast || isLunch || isDinner

}