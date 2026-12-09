
package ao.co.isptec.aplm.geskitinfo.presentation.home.dashboard.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ao.co.isptec.aplm.geskitinfo.core.ui.components.SectionHeader

@Composable
fun TechnicianToolsSection(
    onEquipmentClick: () -> Unit,
    onRequestsClick: () -> Unit,
    onLocationsClick: () -> Unit,
    onReportsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {

        SectionHeader(
            title = "Ferramentas do DTI",
            description = "Acesso às funcionalidades técnicas"
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            TechnicianToolItem(
                title = "Equipamentos",
                description = "Gestão do inventário informático",
                icon = {
                    Icon(
                        imageVector = Icons.Default.Computer,
                        contentDescription = null
                    )
                },
                onClick = onEquipmentClick
            )

            TechnicianToolItem(
                title = "Gestão de pedidos",
                description = "Acompanhar e gerir solicitações",
                icon = {
                    Icon(
                        imageVector = Icons.Default.Inventory,
                        contentDescription = null
                    )
                },
                onClick = onRequestsClick
            )

            TechnicianToolItem(
                title = "Gestão de locais",
                description = "Administrar locais de atendimento",
                icon = {
                    Icon(
                        imageVector = Icons.Default.Place,
                        contentDescription = null
                    )
                },
                onClick = onLocationsClick
            )

            TechnicianToolItem(
                title = "Relatórios",
                description = "Consultar indicadores operacionais",
                icon = {
                    Icon(
                        imageVector = Icons.Default.Assessment,
                        contentDescription = null
                    )
                },
                onClick = onReportsClick
            )
        }
    }
}

@Composable
private fun TechnicianToolItem(
    title: String,
    description: String,
    icon: @Composable () -> Unit,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier
                        .padding(10.dp)
                        .size(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    icon()
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
