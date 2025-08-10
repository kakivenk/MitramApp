package com.example.mitram.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.example.mitram.R

// Custom Color Palette
private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF6200EE),
    onPrimary = Color.White,
    secondary = Color(0xFF03DAC5),
    tertiary = Color(0xFF3700B3),
    background = Color(0xFFF0F2F5),
    surface = Color.White,
    onSurface = Color.Black
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFBB86FC),
    onPrimary = Color.Black,
    secondary = Color(0xFF03DAC5),
    tertiary = Color(0xFF3700B3),
    background = Color(0xFF121212),
    surface = Color(0xFF212121),
    onSurface = Color.White
)

// Custom Typography (using the Poppins font)
val poppinsFamily = FontFamily(
    Font(R.font.poppins_regular, FontWeight.Normal),
    Font(R.font.poppins_bold, FontWeight.Bold)
)

val MitramTypography = Typography(
    displayLarge = Typography().displayLarge.copy(fontFamily = poppinsFamily, fontWeight = FontWeight.Bold),
    displayMedium = Typography().displayMedium.copy(fontFamily = poppinsFamily, fontWeight = FontWeight.Bold),
    displaySmall = Typography().displaySmall.copy(fontFamily = poppinsFamily, fontWeight = FontWeight.Bold),
    headlineLarge = Typography().headlineLarge.copy(fontFamily = poppinsFamily, fontWeight = FontWeight.Bold),
    headlineMedium = Typography().headlineMedium.copy(fontFamily = poppinsFamily, fontWeight = FontWeight.Bold),
    headlineSmall = Typography().headlineSmall.copy(fontFamily = poppinsFamily, fontWeight = FontWeight.Bold),
    titleLarge = Typography().titleLarge.copy(fontFamily = poppinsFamily, fontWeight = FontWeight.Bold),
    titleMedium = Typography().titleMedium.copy(fontFamily = poppinsFamily, fontWeight = FontWeight.Bold),
    titleSmall = Typography().titleSmall.copy(fontFamily = poppinsFamily, fontWeight = FontWeight.Bold),
    bodyLarge = Typography().bodyLarge.copy(fontFamily = poppinsFamily, fontWeight = FontWeight.Normal),
    bodyMedium = Typography().bodyMedium.copy(fontFamily = poppinsFamily, fontWeight = FontWeight.Normal),
    bodySmall = Typography().bodySmall.copy(fontFamily = poppinsFamily, fontWeight = FontWeight.Normal),
    labelLarge = Typography().labelLarge.copy(fontFamily = poppinsFamily, fontWeight = FontWeight.Bold),
    labelMedium = Typography().labelMedium.copy(fontFamily = poppinsFamily, fontWeight = FontWeight.Bold),
    labelSmall = Typography().labelSmall.copy(fontFamily = poppinsFamily, fontWeight = FontWeight.Bold),
)

@Composable
fun MitramTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) {
        DarkColorScheme
    } else {
        LightColorScheme
    }

    MaterialTheme(
        colorScheme = colors,
        typography = MitramTypography,
        content = content
    )
}