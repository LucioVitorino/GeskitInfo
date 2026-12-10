package ao.co.isptec.aplm.geskitinfo.core.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import ao.co.isptec.aplm.geskitinfo.ui.theme.*

@Composable
fun StatusBadge(
    status: String,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    val normalizedStatus = status.uppercase().trim().replace("_", " ")

    val (backgroundColor, contentColor) = when (normalizedStatus) {
        "PENDENTE" -> {
            SignalYellow to Graphite
        }

        "AGUARDA LEVANTAMENTO" -> {
            if (isDark) SignalYellowDarkSoft to SignalYellow else SignalYellowSoft to Graphite
        }

        "EM COMPOSIÇÃO", "EM COMPOSICAO" -> {
            if (isDark) TileDark to TextPrimaryDark else SurfaceLight to Graphite
        }

        "DEVOLVIDO", "NORMAL" -> {
            if (isDark) PetrolGreenDarkSoft to PetrolGreenDark else PetrolGreenSoft to PetrolGreen
        }

        "ATRASADA", "CANCELADO" -> {
            if (isDark) BrickRedDarkSoft to BrickRedDark else BrickRedSoft to BrickRed
        }

        "REPASSADO" -> {
            if (isDark) TileDark to TextSecondaryDark else TileLight to TextSecondaryLight
        }

        "ARQUIVADO" -> {
            Color.Transparent to (if (isDark) TextSecondaryDark else TextSecondaryLight)
        }

        else -> {
            MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
        }
    }

    val border = if (normalizedStatus == "ARQUIVADO") {
        BorderStroke(1.dp, if (isDark) OutlineDark else OutlineLight)
    } else if (normalizedStatus == "AGUARDA LEVANTAMENTO") {
        BorderStroke(1.dp, SignalYellow)
    } else {
        null
    }

    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = backgroundColor,
        contentColor = contentColor,
        border = border
    ) {
        Text(
            text = normalizedStatus.lowercase().replaceFirstChar { it.uppercase() },
            modifier = Modifier.padding(
                horizontal = 12.dp,
                vertical = 6.dp
            ),
            style = MaterialTheme.typography.labelLarge,
            color = contentColor
        )
    }
}
