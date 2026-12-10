package ao.co.isptec.aplm.geskitinfo.presentation.request.history

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ao.co.isptec.aplm.geskitinfo.domain.model.LoanRequest
import ao.co.isptec.aplm.geskitinfo.domain.model.RequestEvent
import ao.co.isptec.aplm.geskitinfo.ui.theme.BricolageGrotesque
import ao.co.isptec.aplm.geskitinfo.ui.theme.MartianMono

@Composable
fun EventHistoryScreen(
    request: LoanRequest = LoanRequest(
        code = "GKI-2026-0042",
        createdAt = "06/12, 14:20",
        technicianId = "TECH-001",
        technicianName = "Carlos Mendes",
        events = listOf(
            RequestEvent(
                id = "EVT-003",
                timestamp = "06/12, 15:10",
                actorName = "Ana Costa",
                contextRole = "Solicitante",
                eventType = "Pedido de ajuda",
                notes = "Para João Silva (Ajudador)"
            ),
            RequestEvent(
                id = "EVT-002",
                timestamp = "06/12, 14:32",
                actorName = "Ana Costa",
                contextRole = "Solicitante",
                eventType = "Levantamento confirmado",
                notes = "2 equipamentos recebidos no Balcão DTI"
            ),
            RequestEvent(
                id = "EVT-001",
                timestamp = "06/12, 14:20",
                actorName = "Carlos Mendes",
                contextRole = "Técnico",
                eventType = "Pedido criado",
                notes = "Balcão DTI"
            )
        )
    ),
    onNavigateBack: () -> Unit
) {
    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onNavigateBack() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Voltar",
                        tint = Color(0xFF1C1B17)
                    )
                }
                Text(
                    text = "Histórico de eventos",
                    fontFamily = BricolageGrotesque,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF1C1B17)
                )
            }
        },
        containerColor = Color(0xFFFBFBF8)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Bento Identificação do Pedido
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFFF1F0EB))
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Código do pedido",
                            fontFamily = BricolageGrotesque,
                            fontSize = 12.sp,
                            color = Color(0xFF5E5C54)
                        )
                        Text(
                            text = request.code,
                            fontFamily = MartianMono,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF1C1B17)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0xFFE6E5DE))
                            .border(1.dp, Color(0xFF5E5C54), CircleShape)
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = Color(0xFF5E5C54),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Só leitura",
                                fontFamily = BricolageGrotesque,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF5E5C54)
                            )
                        }
                    }
                }
            }

            // Resumo do Registo (1x1x2)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFF1F0EB))
                        .padding(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Eventos registados",
                            fontFamily = BricolageGrotesque,
                            fontSize = 12.sp,
                            color = Color(0xFF5E5C54)
                        )
                        Text(
                            text = "${request.events.size}",
                            fontFamily = BricolageGrotesque,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF1C1B17)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFF1F0EB))
                        .padding(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Última acção",
                            fontFamily = BricolageGrotesque,
                            fontSize = 12.sp,
                            color = Color(0xFF5E5C54)
                        )
                        Text(
                            text = request.events.firstOrNull()?.timestamp ?: "06/12 · 15:10",
                            fontFamily = MartianMono,
                            fontSize = 14.sp,
                            color = Color(0xFF1C1B17)
                        )
                    }
                }
            }

            // Timeline Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Registo cronológico",
                    fontFamily = BricolageGrotesque,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF5E5C54)
                )
                Text(
                    text = "Mais recente primeiro",
                    fontFamily = BricolageGrotesque,
                    fontSize = 12.sp,
                    color = Color(0xFF5E5C54)
                )
            }

            // Timeline List
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(request.events) { evt ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFFF1F0EB))
                            .padding(16.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        when {
                                            evt.eventType.contains("ajuda", ignoreCase = true) -> Color(0xFFF5C518)
                                            evt.eventType.contains("levantamento", ignoreCase = true) -> Color(0xFFD3EBE8)
                                            else -> Color(0xFFE6E5DE)
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = when {
                                        evt.eventType.contains("ajuda", ignoreCase = true) -> Icons.Default.Handshake
                                        evt.eventType.contains("levantamento", ignoreCase = true) -> Icons.Default.Inventory2
                                        else -> Icons.Default.AddCircle
                                    },
                                    contentDescription = null,
                                    tint = if (evt.eventType.contains("levantamento", ignoreCase = true)) Color(0xFF00504C) else Color(0xFF1C1B17),
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = evt.eventType,
                                        fontFamily = BricolageGrotesque,
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFF1C1B17)
                                    )
                                    Text(
                                        text = evt.timestamp,
                                        fontFamily = MartianMono,
                                        fontSize = 14.sp,
                                        color = Color(0xFF5E5C54)
                                    )
                                }

                                Text(
                                    text = "Actor: ${evt.actorName} (${evt.contextRole})",
                                    fontFamily = BricolageGrotesque,
                                    fontSize = 14.sp,
                                    color = Color(0xFF1C1B17)
                                )

                                if (evt.notes.isNotBlank()) {
                                    Text(
                                        text = evt.notes,
                                        fontFamily = BricolageGrotesque,
                                        fontSize = 14.sp,
                                        color = Color(0xFF5E5C54)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
