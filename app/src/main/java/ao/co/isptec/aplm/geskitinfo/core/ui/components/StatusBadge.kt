
package ao.co.isptec.aplm.geskitinfo.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class StatusStyle(
    val background: Color,
    val content: Color
)

@Composable
fun StatusBadge(
    status: String,
    modifier: Modifier = Modifier
) {
    val style = when (status.uppercase()) {

        "DEVOLVIDO", "NORMAL" -> StatusStyle(
            background = Color(0xFFDDF3EA),
            content = Color(0xFF126B4F)
        )

        "PENDENTE", "AGUARDA_LEVANTAMENTO" -> StatusStyle(
            background = Color(0xFFFFEBCB),
            content = Color(0xFF895600)
        )

        "ATRASADA", "CANCELADO" -> StatusStyle(
            background = Color(0xFFFCE1E1),
            content = Color(0xFFAD3030)
        )

        "REPASSADO", "EM_COMPOSICAO" -> StatusStyle(
            background = Color(0xFFDCEBF7),
            content = Color(0xFF174A78)
        )

        "ARQUIVADO" -> StatusStyle(
            background = Color(0xFFE8E8E8),
            content = Color(0xFF555555)
        )

        else -> StatusStyle(
            background = MaterialTheme.colorScheme.surfaceVariant,
            content = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    Text(
        text = status.replace("_", " "),
        modifier = modifier
            .background(
                color = style.background,
                shape = RoundedCornerShape(50)
            )
            .padding(
                horizontal = 12.dp,
                vertical = 6.dp
            ),
        color = style.content,
        fontSize = 12.sp,
        style = MaterialTheme.typography.labelMedium
    )
}
