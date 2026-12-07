
package ao.co.isptec.aplm.geskitinfo.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.BlendMode.Companion.Color
import androidx.compose.ui.graphics.Color


private val LightColorScheme = lightColorScheme(
    primary = GesKitBlue,
    onPrimary = GesKitWhite,
    primaryContainer = GesKitSkyBlue,
    onPrimaryContainer = GesKitNavy,

    secondary = GesKitBlueLight,
    onSecondary = GesKitWhite,
    secondaryContainer = Color(0xFFDCEBF7),
    onSecondaryContainer = GesKitNavy,

    tertiary = GesKitSuccess,
    onTertiary = GesKitWhite,

    background = GesKitBackground,
    onBackground = GesKitTextPrimary,

    surface = GesKitSurface,
    onSurface = GesKitTextPrimary,

    surfaceVariant = Color(0xFFE8EEF3),
    onSurfaceVariant = GesKitTextSecondary,

    outline = GesKitOutline,

    error = GesKitError,
    onError = GesKitWhite
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF8ABDE5),
    onPrimary = Color(0xFF103453),
    primaryContainer = Color(0xFF174A78),
    onPrimaryContainer = Color(0xFFDCEBF7),

    secondary = Color(0xFF9BC9EA),
    onSecondary = Color(0xFF103453),
    secondaryContainer = Color(0xFF244B69),
    onSecondaryContainer = Color(0xFFDCEBF7),

    tertiary = Color(0xFF75CDB5),
    onTertiary = Color(0xFF00382D),

    background = GesKitDarkBackground,
    onBackground = GesKitDarkText,

    surface = GesKitDarkSurface,
    onSurface = GesKitDarkText,

    surfaceVariant = GesKitDarkSurfaceVariant,
    onSurfaceVariant = GesKitDarkTextSecondary,

    outline = Color(0xFF52697C),

    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005)
)

@Composable
fun GesKitInfoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        DarkColorScheme
    } else {
        LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
