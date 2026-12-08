
package ao.co.isptec.aplm.geskitinfo.core.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.isSystemInDarkTheme
import ao.co.isptec.aplm.geskitinfo.ui.theme.*

@Composable
fun StatusBadge(
    status: String,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()

    val normalizedStatus = status.uppercase().trim()

    val (backgroundColor, contentColor) = when (normalizedStatus) {

        "PENDENTE",
        "EM_COMPOSICAO",
        "EM COMPOSIÇÃO",
        "AGUARDA_LEVANTAMENTO",
        "AGUARDA LEVANTAMENTO" -> {
            if (isDark) {
                SignalYellowDarkSoft to SignalYellow
            } else {
                SignalYellowSoft to Graphite
            }
        }

        "DEVOLVIDO",
        "NORMAL" -> {
            if (isDark) {
                PetrolGreenDarkSoft to PetrolGreenDark
            } else {
                PetrolGreenSoft to PetrolGreen
            }
        }

        "ATRASADA",
        "CANCELADO" -> {
            if (isDark) {
                BrickRedDarkSoft to BrickRedDark
            } else {
                BrickRedSoft to BrickRed
            }
        }

        else -> {
            MaterialTheme.colorScheme.surfaceVariant to
                    MaterialTheme.colorScheme.onSurfaceVariant
        }
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = backgroundColor,
        contentColor = contentColor,
        border = BorderStroke(
            width = 1.dp,
            color = Color.Transparent
        )
    ) {
        Text(
            text = normalizedStatus
                .replace("_", " "),
            modifier = Modifier.padding(
                horizontal = 12.dp,
                vertical = 6.dp
            ),
            style = MaterialTheme.typography.labelLarge,
            color = contentColor
        )
    }
}
