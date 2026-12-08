
package ao.co.isptec.aplm.geskitinfo.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = SignalYellow,
    onPrimary = OnSignalYellow,

    secondary = PetrolGreen,
    onSecondary = Color.White,

    tertiary = BrickRed,
    onTertiary = Color.White,

    background = BackgroundLight,
    onBackground = Graphite,

    surface = SurfaceLight,
    onSurface = Graphite,

    surfaceVariant = TileLight,
    onSurfaceVariant = TextSecondaryLight,

    outline = OutlineLight,
    error = BrickRed,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = SignalYellow,
    onPrimary = OnSignalYellow,

    secondary = PetrolGreenDark,
    onSecondary = Color(0xFF102321),

    tertiary = BrickRedDark,
    onTertiary = Color(0xFF2B100A),

    background = BackgroundDark,
    onBackground = TextPrimaryDark,

    surface = SurfaceDark,
    onSurface = TextPrimaryDark,

    surfaceVariant = TileDark,
    onSurfaceVariant = TextSecondaryDark,

    outline = OutlineDark,
    error = BrickRedDark,
    onError = Color(0xFF2B100A)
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
