package com.karmas.rpglife.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.karmas.rpglife.R

object RpgColors {
    val Background = Color(0xFF0E0C18)
    val Panel = Color(0xFF1A1730)
    val Panel2 = Color(0xFF241F38)
    val Panel3 = Color(0xFF2F2950)
    val Gold = Color(0xFFF0C060)
    val GoldDim = Color(0xFFB98A35)
    val Ink = Color(0xFF14121F)
    val Text = Color(0xFFF4F0E6)
    val Muted = Color(0xFFA9A3C2)
    val Purple = Color(0xFF8B5FD6)
    val Cyan = Color(0xFF57D8D0)
    val Green = Color(0xFF6FD08C)
    val Red = Color(0xFFE74C3C)
    val Orange = Color(0xFFE88A3A)
    val Blue = Color(0xFF70A5FF)
}

val PressStartFamily = FontFamily(Font(R.font.press_start_2p, FontWeight.Normal))
val VT323Family = FontFamily(Font(R.font.vt323, FontWeight.Normal))

private val RpgTypography = Typography(
    displaySmall = TextStyle(fontFamily = PressStartFamily, fontSize = 20.sp, lineHeight = 28.sp, color = RpgColors.Text),
    headlineSmall = TextStyle(fontFamily = PressStartFamily, fontSize = 17.sp, lineHeight = 25.sp, color = RpgColors.Text),
    titleLarge = TextStyle(fontFamily = PressStartFamily, fontSize = 15.sp, lineHeight = 23.sp, color = RpgColors.Text),
    titleMedium = TextStyle(fontFamily = PressStartFamily, fontSize = 12.sp, lineHeight = 20.sp, color = RpgColors.Gold),
    titleSmall = TextStyle(fontFamily = PressStartFamily, fontSize = 10.sp, lineHeight = 16.sp, color = RpgColors.Text),
    bodyLarge = TextStyle(fontFamily = VT323Family, fontSize = 23.sp, lineHeight = 26.sp, color = RpgColors.Text),
    bodyMedium = TextStyle(fontFamily = VT323Family, fontSize = 21.sp, lineHeight = 24.sp, color = RpgColors.Text),
    bodySmall = TextStyle(fontFamily = VT323Family, fontSize = 19.sp, lineHeight = 22.sp, color = RpgColors.Muted),
    labelLarge = TextStyle(fontFamily = PressStartFamily, fontSize = 11.sp, lineHeight = 16.sp, color = RpgColors.Ink),
    labelMedium = TextStyle(fontFamily = VT323Family, fontSize = 19.sp, lineHeight = 22.sp, color = RpgColors.Muted),
    labelSmall = TextStyle(fontFamily = VT323Family, fontSize = 17.sp, lineHeight = 20.sp, color = RpgColors.Muted)
)

private val RpgColorScheme = darkColorScheme(
    primary = RpgColors.Gold,
    onPrimary = RpgColors.Ink,
    primaryContainer = RpgColors.GoldDim,
    onPrimaryContainer = RpgColors.Ink,
    secondary = RpgColors.Purple,
    onSecondary = RpgColors.Text,
    secondaryContainer = RpgColors.Panel3,
    onSecondaryContainer = RpgColors.Text,
    tertiary = RpgColors.Cyan,
    onTertiary = RpgColors.Ink,
    background = RpgColors.Background,
    onBackground = RpgColors.Text,
    surface = RpgColors.Panel,
    onSurface = RpgColors.Text,
    surfaceVariant = RpgColors.Panel2,
    onSurfaceVariant = RpgColors.Muted,
    outline = RpgColors.GoldDim,
    error = RpgColors.Red,
    onError = RpgColors.Text
)

private val RpgShapes = Shapes(
    extraSmall = RoundedCornerShape(0.dp),
    small = RoundedCornerShape(0.dp),
    medium = RoundedCornerShape(0.dp),
    large = RoundedCornerShape(0.dp),
    extraLarge = RoundedCornerShape(0.dp)
)

@Composable
fun RpgLifeTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = RpgColorScheme,
        typography = RpgTypography,
        shapes = RpgShapes,
        content = content
    )
}
