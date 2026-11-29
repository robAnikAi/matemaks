package com.matemaks.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.matemaks.app.R

val Paper = Color(0xFFF5F2EA)
val PaperTint = Color(0xFFEBE6D9)
val Ink = Color(0xFF15191C)
val InkMuted = Color(0xFF6C6759)
val Accent = Color(0xFFD8552B)
val AccentTint = Color(0xFFF4DED2)
val Correct = Color(0xFF2C6A4E)
val CorrectTint = Color(0xFFDDEBE2)
val Wrong = Color(0xFFAE3B2B)
val WrongTint = Color(0xFFF3DAD5)
val Hairline = Color(0x2615191C)

val Serif = FontFamily(
    Font(R.font.pt_serif, FontWeight.Normal),
    Font(R.font.pt_serif_bold, FontWeight.Bold),
)

val Mono = FontFamily(
    Font(R.font.plex_mono, FontWeight.Normal),
    Font(R.font.plex_mono_semibold, FontWeight.SemiBold),
)

private val AppColors = lightColorScheme(
    primary = Accent,
    onPrimary = Paper,
    secondary = Ink,
    onSecondary = Paper,
    background = Paper,
    onBackground = Ink,
    surface = Paper,
    onSurface = Ink,
    surfaceVariant = PaperTint,
    onSurfaceVariant = InkMuted,
    outline = Hairline,
    error = Wrong,
    onError = Paper,
)

private val AppTypography = Typography(
    bodyLarge = TextStyle(fontFamily = Serif, fontSize = 17.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontFamily = Serif, fontSize = 15.sp, lineHeight = 21.sp),
    labelLarge = TextStyle(fontFamily = Mono, fontSize = 12.sp, letterSpacing = 1.2.sp),
)

@Composable
fun MatemaksTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AppColors,
        typography = AppTypography,
        content = content,
    )
}
