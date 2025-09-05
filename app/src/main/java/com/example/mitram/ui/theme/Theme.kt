package com.example.mitram.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.example.mitram.R

// Original Light Color Palette
private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF6200EE),
    onPrimary = Color.White,
    secondary = Color(0xFF03DAC5),
    tertiary = Color(0xFF3700B3),
    background = Color(0xFFF0F2F5),
    surface = Color.White,
    onSurface = Color.Black,
    primaryContainer = Color(0xFFEADDFF),
    onPrimaryContainer = Color(0xFF21005E),
    secondaryContainer = Color(0xFFE8DEF8),
    onSecondaryContainer = Color(0xFF1D192B),
    tertiaryContainer = Color(0xFFFFD8E4),
    onTertiaryContainer = Color(0xFF31111D),
    error = Color(0xFFB00020),
    onError = Color.White,
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B),
    surfaceVariant = Color(0xFFE7E0EC),
    onSurfaceVariant = Color(0xFF49454F),
    outline = Color(0xFF79747E)
)

// A new, visually striking dark palette with a deep navy background and vibrant accents
private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF00C896), // Vibrant teal for primary actions
    onPrimary = Color.Black,
    primaryContainer = Color(0xFF00523E),
    onPrimaryContainer = Color(0xFFB1FFD9),
    secondary = Color(0xFFD2BCFF), // Soft purple for secondary accents
    onSecondary = Color.Black,
    secondaryContainer = Color(0xFF4A4458),
    onSecondaryContainer = Color(0xFFE8DEF8),
    tertiary = Color(0xFFE8C0FF),
    onTertiary = Color.Black,
    tertiaryContainer = Color(0xFF632B7D),
    onTertiaryContainer = Color(0xFFFDD8FF),
    background = Color(0xFF161C26), // Deep navy blue
    onBackground = Color(0xFFE4E6EB), // Off-white for body text
    surface = Color(0xFF1C222B), // Slightly lighter navy for cards and surfaces
    onSurface = Color(0xFFE4E6EB),
    surfaceVariant = Color(0xFF343A45), // Lighter surface for containers/dividers
    onSurfaceVariant = Color(0xFFCDCDCD),
    error = Color(0xFFCF6679),
    onError = Color.Black,
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    outline = Color(0xFF7D8794)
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
