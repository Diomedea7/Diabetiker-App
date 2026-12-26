package de.diabetesapp.android.ui

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val Navy = Color(0xFF102C4E)
val Mint = Color(0xFF8CDBCA)
private val LightColors = lightColorScheme(
    primary = Color(0xFF173B67), onPrimary = Color.White,
    primaryContainer = Color(0xFFE4ECF7), onPrimaryContainer = Navy,
    secondary = Color(0xFF27655B), secondaryContainer = Color(0xFFDCF4EB), onSecondaryContainer = Color(0xFF174E43),
    background = Color(0xFFF5F7FB), onBackground = Color(0xFF142940),
    surface = Color.White, onSurface = Color(0xFF142940),
    surfaceVariant = Color(0xFFE9EEF5), onSurfaceVariant = Color(0xFF536579),
    outline = Color(0xFF7C8EA2), outlineVariant = Color(0xFFDCE3ED),
)
private val DarkColors = darkColorScheme(
    primary = Color(0xFFA8C9F0), onPrimary = Color(0xFF102C4E),
    primaryContainer = Color(0xFF233F61), onPrimaryContainer = Color(0xFFDAE9FC),
    secondary = Mint, secondaryContainer = Color(0xFF1F4D44), onSecondaryContainer = Color(0xFFB7F0E1),
    background = Color(0xFF0D1726), onBackground = Color(0xFFE2EAF4),
    surface = Color(0xFF142338), onSurface = Color(0xFFE2EAF4),
    surfaceVariant = Color(0xFF26384D), onSurfaceVariant = Color(0xFFBAC9DB),
    outline = Color(0xFF8D9DB1), outlineVariant = Color(0xFF34465E),
)

@Composable
fun DiabetesTheme(dark: Boolean, content: @Composable () -> Unit) {
    val typography = Typography(
        headlineLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 30.sp, lineHeight = 36.sp),
        headlineMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 25.sp, lineHeight = 31.sp),
        titleLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 21.sp, lineHeight = 27.sp),
        titleMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp),
        bodyLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp),
        bodyMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 21.sp),
        labelLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp),
    )
    MaterialTheme(colorScheme = if (dark) DarkColors else LightColors, typography = typography, content = content)
}
