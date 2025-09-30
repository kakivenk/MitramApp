package com.example.mitram

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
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
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import kotlinx.coroutines.tasks.await
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.tasks.await
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import android.content.Intent

// ... (Your other composables like MainScreen, etc. are assumed to be here)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MitramTheme {
                var isLoggedIn by remember { mutableStateOf(false) }

                // Handle deep link when the app is launched from a notification
                var deepLinkUpdateId by remember { mutableStateOf<String?>(null) }
                LaunchedEffect(Unit) {
                    val intentData = intent.data
                    if (intentData != null && intentData.scheme == "mitramapp") {
                        if (intentData.host == "updates_screen") {
                            deepLinkUpdateId = intentData.getQueryParameter("updateId")
                            Log.d("DeepLink", "Found deep link with updateId: $deepLinkUpdateId")
                        }
                    }
                }

                var showSplashScreen by remember { mutableStateOf(true) }
                LaunchedEffect(Unit) {
                    delay(2000)
                    showSplashScreen = false
                }

                if (showSplashScreen) {
                    SplashScreen()
                } else {
                    if (isLoggedIn) {
                        // Pass the deep link ID to MainScreen for navigation
                        MainScreen(
                            onLogout = { isLoggedIn = false },
                            deepLinkUpdateId = deepLinkUpdateId
                        )
                    } else {
                        AuthScreen(
                            onLoginSuccess = {
                                isLoggedIn = true
                            }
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
                text = "Your College Companion",
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}

//@Composable
//fun AppLogo() {
//    Image(
//        painter = painterResource(id = R.mipmap.ic_launcher_round), // **Replace your_logo_name with your actual drawable file name**
//        contentDescription = "App Logo",
//        modifier = Modifier.size(120.dp) // Adjust the size as needed
//    )
//}

fun saveUserToken() {
    val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return
    FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
        if (task.isSuccessful) {
            val token = task.result
            if (token != null) {
                val db = FirebaseFirestore.getInstance()
                CoroutineScope(Dispatchers.IO).launch {
                    db.collection("users").document(userId).update("fcmToken", token).await()
                }
            }
        }
    }
}