
package ao.co.isptec.aplm.geskitinfo.presentation.demo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ao.co.isptec.aplm.geskitinfo.core.ui.components.AppTextField
import ao.co.isptec.aplm.geskitinfo.core.ui.components.PrimaryButton
import ao.co.isptec.aplm.geskitinfo.core.ui.components.SecondaryButton
import ao.co.isptec.aplm.geskitinfo.core.ui.components.StatusBadge

@Composable
fun ComponentsDemoScreen() {
    var equipmentName by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("Os componentes estão prontos para teste.") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "GesKitInfo",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            text = "Demonstração de componentes",
            style = MaterialTheme.typography.titleMedium
        )

        HorizontalDivider()

        // Campo de texto
        Text(
            text = "Campo de texto",
            style = MaterialTheme.typography.titleMedium
        )

        AppTextField(
            value = equipmentName,
            onValueChange = { equipmentName = it },
            label = "Nome do equipamento",
            placeholder = "Ex.: Computador portátil"
        )

        // Botões
        Text(
            text = "Botões",
            style = MaterialTheme.typography.titleMedium
        )

        PrimaryButton(
            text = "Testar botão principal",
            onClick = {
                message = if (equipmentName.isBlank()) {
                    "Introduza primeiro o nome de um equipamento."
                } else {
                    "Equipamento introduzido: $equipmentName"
                }
            }
        )

        SecondaryButton(
            text = "Limpar campo",
            onClick = {
                equipmentName = ""
                message = "Campo de texto limpo."
            }
        )

        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        HorizontalDivider()

        // Indicadores de estado
        Text(
            text = "Indicadores de estado",
            style = MaterialTheme.typography.titleMedium
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatusBadge(status = "EM_COMPOSICAO")
            StatusBadge(status = "AGUARDA_LEVANTAMENTO")
            StatusBadge(status = "PENDENTE")
            StatusBadge(status = "DEVOLVIDO")
            StatusBadge(status = "ATRASADA")
            StatusBadge(status = "REPASSADO")
            StatusBadge(status = "CANCELADO")
        }

        HorizontalDivider()

        // Tipografia e cores
        Text(
            text = "Tipografia",
            style = MaterialTheme.typography.titleMedium
        )

        Text(
            text = "Título principal",
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = "Título de secção",
            style = MaterialTheme.typography.titleLarge
        )

        Text(
            text = "Texto normal utilizado para apresentar informações ao utilizador.",
            style = MaterialTheme.typography.bodyLarge
        )

        Text(
            text = "Texto auxiliar ou informação complementar.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(8.dp))
    }
}
