package wtf.lampe.timetrackr_app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Indigo = Color(0xFF4F5BD5)
private val IndigoDark = Color(0xFF3742A8)
private val Teal = Color(0xFF14B8A6)
private val Coral = Color(0xFFFF6B6B)
private val Amber = Color(0xFFF59E0B)

private val LightColors = lightColorScheme(
    primary = Indigo,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0E3FF),
    onPrimaryContainer = Color(0xFF111645),
    secondary = Teal,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFC9F7F0),
    onSecondaryContainer = Color(0xFF003731),
    tertiary = Amber,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFEBC2),
    onTertiaryContainer = Color(0xFF4A3000),
    error = Coral,
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFF7F8FC),
    onBackground = Color(0xFF1A1B22),
    surface = Color.White,
    onSurface = Color(0xFF1A1B22),
    surfaceVariant = Color(0xFFEEF0F7),
    onSurfaceVariant = Color(0xFF565869),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF2F3FB),
    surfaceContainer = Color(0xFFEDEFF8),
    surfaceContainerHigh = Color(0xFFE7E9F4),
    surfaceContainerHighest = Color(0xFFE1E4F1),
    outline = Color(0xFFADB0C0),
    outlineVariant = Color(0xFFD7DAE6),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFB7BDFF),
    onPrimary = Color(0xFF111645),
    primaryContainer = IndigoDark,
    onPrimaryContainer = Color(0xFFE0E3FF),
    secondary = Teal,
    onSecondary = Color(0xFF00201C),
    secondaryContainer = Color(0xFF005048),
    onSecondaryContainer = Color(0xFFC9F7F0),
    tertiary = Color(0xFFFFD089),
    onTertiary = Color(0xFF402D00),
    tertiaryContainer = Color(0xFF5C4200),
    onTertiaryContainer = Color(0xFFFFEBC2),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF111318),
    onBackground = Color(0xFFE3E5EE),
    surface = Color(0xFF1A1C22),
    onSurface = Color(0xFFE3E5EE),
    surfaceVariant = Color(0xFF2A2D36),
    onSurfaceVariant = Color(0xFFB7BAC9),
    surfaceContainerLowest = Color(0xFF0C0E12),
    surfaceContainerLow = Color(0xFF1A1C22),
    surfaceContainer = Color(0xFF1E2026),
    surfaceContainerHigh = Color(0xFF282A31),
    surfaceContainerHighest = Color(0xFF33353D),
    outline = Color(0xFF8B8E9E),
    outlineVariant = Color(0xFF44464F),
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun TimetrackerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = dynamicColorScheme(darkTheme) ?: if (darkTheme) DarkColors else LightColors
    MaterialExpressiveTheme(
        colorScheme = colorScheme,
        motionScheme = MotionScheme.expressive(),
        content = content,
    )
}
