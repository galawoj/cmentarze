package pl.katowickiecmentarze.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Paleta: grafit nagrobka, jasny kamień, ciepłe złoto płomienia znicza.
object Palette {
    val Graphite = Color(0xFF141416)
    val Slate = Color(0xFF1C1C1F)
    val SlateRaised = Color(0xFF242428)
    val Line = Color(0xFF34343A)
    val Stone = Color(0xFFE8E4DC)
    val StoneMuted = Color(0xFFA8A39A)
    val Candle = Color(0xFFC9A96E)
    val CandleSoft = Color(0xFF8A7650)
    val Insurgent = Color(0xFFB04A4A)   // akcent działu powstańców (stonowana czerwień)
    val OnCandle = Color(0xFF1A1508)
}

private val Colors = darkColorScheme(
    primary = Palette.Candle,
    onPrimary = Palette.OnCandle,
    primaryContainer = Color(0xFF3A3020),
    onPrimaryContainer = Color(0xFFF1E2C0),
    secondary = Palette.StoneMuted,
    onSecondary = Palette.Graphite,
    secondaryContainer = Palette.SlateRaised,
    onSecondaryContainer = Palette.Stone,
    tertiary = Palette.Insurgent,
    onTertiary = Color.White,
    background = Palette.Graphite,
    onBackground = Palette.Stone,
    surface = Palette.Slate,
    onSurface = Palette.Stone,
    surfaceVariant = Palette.SlateRaised,
    onSurfaceVariant = Palette.StoneMuted,
    surfaceContainer = Palette.Slate,
    surfaceContainerHigh = Palette.SlateRaised,
    surfaceContainerHighest = Color(0xFF2C2C31),
    surfaceContainerLow = Color(0xFF18181A),
    outline = Palette.Line,
    outlineVariant = Color(0xFF2A2A2F),
)

private val Serif = FontFamily.Serif
private val Sans = FontFamily.SansSerif

private val AppTypography = Typography(
    displaySmall = TextStyle(fontFamily = Serif, fontWeight = FontWeight.Normal, fontSize = 34.sp, lineHeight = 40.sp, letterSpacing = 0.2.sp),
    headlineMedium = TextStyle(fontFamily = Serif, fontWeight = FontWeight.Normal, fontSize = 28.sp, lineHeight = 34.sp),
    headlineSmall = TextStyle(fontFamily = Serif, fontWeight = FontWeight.Normal, fontSize = 24.sp, lineHeight = 30.sp),
    titleLarge = TextStyle(fontFamily = Serif, fontWeight = FontWeight.Medium, fontSize = 21.sp, lineHeight = 27.sp),
    titleMedium = TextStyle(fontFamily = Serif, fontWeight = FontWeight.Medium, fontSize = 17.sp, lineHeight = 23.sp),
    titleSmall = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.1.sp),
    bodyLarge = TextStyle(fontFamily = Sans, fontSize = 16.sp, lineHeight = 25.sp, letterSpacing = 0.15.sp),
    bodyMedium = TextStyle(fontFamily = Sans, fontSize = 14.sp, lineHeight = 21.sp, letterSpacing = 0.15.sp),
    bodySmall = TextStyle(fontFamily = Sans, fontSize = 12.sp, lineHeight = 17.sp, letterSpacing = 0.2.sp),
    labelLarge = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Medium, fontSize = 14.sp, letterSpacing = 0.4.sp),
    labelMedium = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Medium, fontSize = 12.sp, letterSpacing = 1.2.sp),
    labelSmall = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Medium, fontSize = 11.sp, letterSpacing = 0.8.sp),
)

@Composable
fun CmentarzeTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Colors, typography = AppTypography, content = content)
}
