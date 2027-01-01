package ao.co.isptec.aplm.geskitinfo.presentation.home.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ao.co.isptec.aplm.geskitinfo.core.ui.components.DashboardTitle
import ao.co.isptec.aplm.geskitinfo.core.ui.components.HomeHeader
import ao.co.isptec.aplm.geskitinfo.domain.model.UserRole
import ao.co.isptec.aplm.geskitinfo.domain.model.UserSession
import ao.co.isptec.aplm.geskitinfo.presentation.home.dashboard.components.AlertsCard
import ao.co.isptec.aplm.geskitinfo.presentation.home.dashboard.components.EquipmentInventoryCard
import ao.co.isptec.aplm.geskitinfo.presentation.home.dashboard.components.PendingRequestsCard
import ao.co.isptec.aplm.geskitinfo.presentation.home.dashboard.components.PickupRequestCard
import ao.co.isptec.aplm.geskitinfo.presentation.home.dashboard.components.RequestListCard
import ao.co.isptec.aplm.geskitinfo.presentation.home.dashboard.components.SharedRequestsCard
import ao.co.isptec.aplm.geskitinfo.presentation.home.dashboard.components.TechnicianToolsSection
import ao.co.isptec.aplm.geskitinfo.presentation.home.navigation.HomeRoutes

@Composable
fun DashboardScreen(
    userSession: UserSession,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {

        // Cabeçalho da aplicação
        HomeHeader()

        // Título e saudação
        DashboardTitle(
            userName = userSession.name
        )

        // Resumo dos pedidos
        PendingRequestsCard(
            pendingCount = 2,
            overdueCount = 1
        )

        // Acção principal: Abrir pedido por código / Leitor QR
        PickupRequestCard(
            onClick = {
                onNavigate(HomeRoutes.SCAN_CODE)
            }
        )

        // Consulta de Equipamentos / Inventário (Disponível para Solicitante e Técnico)
        EquipmentInventoryCard(
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                onNavigate(HomeRoutes.EQUIPMENT_INVENTORY)
            }
        )

        // Lista de pedidos
        RequestListCard(
            onClick = {
                onNavigate(HomeRoutes.REQUESTS)
            }
        )

        // Pedidos partilhados
        SharedRequestsCard(
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                onNavigate(HomeRoutes.SHARED_REQUESTS)
            }
        )

        // Alertas
        AlertsCard(
            unreadCount = 1,
            onClick = {
                onNavigate(HomeRoutes.ALERTS)
            }
        )

        // Ferramentas exclusivas do Técnico
        if (userSession.role == UserRole.TECHNICIAN) {
            Spacer(modifier = Modifier.height(4.dp))

            TechnicianToolsSection(
                onRequestsClick = {
                    onNavigate(HomeRoutes.TECHNICIAN_REQUESTS)
                },
                onLocationsClick = {
                    onNavigate(HomeRoutes.TECHNICIAN_LOCATIONS)
                },
                onReportsClick = {
                    onNavigate(HomeRoutes.TECHNICIAN_REPORTS)
                }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}
