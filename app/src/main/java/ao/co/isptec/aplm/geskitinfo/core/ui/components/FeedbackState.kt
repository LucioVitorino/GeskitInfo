
package ao.co.isptec.aplm.geskitinfo.core.ui.components

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ao.co.isptec.aplm.geskitinfo.ui.theme.*

enum class FeedbackType {
    SUCCESS,
    INFO,
    ERROR
}

@Composable
fun FeedbackState(
    title: String,
    message: String,
    type: FeedbackType,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()

    val (backgroundColor, contentColor) = when (type) {
        FeedbackType.SUCCESS -> {
            if (isDark) {
                PetrolGreenDarkSoft to PetrolGreenDark
            } else {
                PetrolGreenSoft to PetrolGreen
            }
        }

        FeedbackType.INFO -> {
            if (isDark) {
                SignalYellowDarkSoft to SignalYellow
            } else {
                SignalYellowSoft to Graphite
            }
        }

        FeedbackType.ERROR -> {
            if (isDark) {
                BrickRedDarkSoft to BrickRedDark
            } else {
                BrickRedSoft to BrickRed
            }
        }
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = backgroundColor,
        contentColor = contentColor
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = contentColor
            )

            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = contentColor
            )
        }
    }
}
