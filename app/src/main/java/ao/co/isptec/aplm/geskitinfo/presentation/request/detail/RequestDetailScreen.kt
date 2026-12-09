package ao.co.isptec.aplm.geskitinfo.presentation.request.detail

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ao.co.isptec.aplm.geskitinfo.core.ui.components.PrimaryButton
import ao.co.isptec.aplm.geskitinfo.core.ui.components.SecondaryButton
import ao.co.isptec.aplm.geskitinfo.core.ui.components.StatusBadge
import ao.co.isptec.aplm.geskitinfo.domain.model.DeadlineStatus
import ao.co.isptec.aplm.geskitinfo.domain.model.Equipment
import ao.co.isptec.aplm.geskitinfo.domain.model.LoanRequest
import ao.co.isptec.aplm.geskitinfo.domain.model.RequestStatus
import ao.co.isptec.aplm.geskitinfo.presentation.request.detail.components.ConfirmPickupDialog
import ao.co.isptec.aplm.geskitinfo.ui.theme.BricolageGrotesque
import ao.co.isptec.aplm.geskitinfo.ui.theme.MartianMono

@Composable
fun RequestDetailScreen(
    request: LoanRequest = LoanRequest(
        code = "GKI-2026-0042",
        createdAt = "2026-03-01 09:30",
        technicianId = "TECH-001",
        technicianName = "Carlos Técnico",
        requesterId = "REQ-001",
        requesterName = "Ana Costa",
        department = "Engenharias",
        items = listOf(
            Equipment("EQ-001", "Portátil Dell", "Portátil"),
            Equipment("EQ-018", "Projector Epson", "Audiovisual")
        ),
        dueDate = "12/12",
        status = RequestStatus.PENDENTE,
        deadlineIndicator = DeadlineStatus.NORMAL
    ),
    isTechnician: Boolean = false,
    onConfirmPickup: () -> Unit,
    onReturnRequest: () -> Unit,
    onTransferRequest: () -> Unit,
    onRequestHelp: () -> Unit,
    onViewHistory: () -> Unit,
    onEquipmentClick: (Equipment) -> Unit,
    onNavigateToScanQr: () -> Unit
) {
    var showConfirmDialog by remember { mutableStateOf(false) }

    if (showConfirmDialog) {
        ConfirmPickupDialog(
            requestCode = request.code,
            onConfirm = {
                showConfirmDialog = false
                onConfirmPickup()
            },
            onDismiss = { showConfirmDialog = false }
        )
    }

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFF1F0EB)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Devices,
                            contentDescription = "GesKitInfo",
                            tint = Color(0xFF1C1B17)
                        )
                    }

                    Column {
                        Text(
                            text = "GesKitInfo",
                            fontFamily = BricolageGrotesque,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF1C1B17)
                        )
                        Text(
                            text = request.code,
                            fontFamily = MartianMono,
                            fontSize = 14.sp,
                            color = Color(0xFF5E5C54)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFF1F0EB))
                        .clickable { onNavigateToScanQr() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.QrCodeScanner,
                        contentDescription = "Ler código QR",
                        tint = Color(0xFF1C1B17)
                    )
                }
            }
        },
        containerColor = Color(0xFFFBFBF8)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                // Status Chips
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusBadge(status = request.status.label)

                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(
                                if (request.deadlineIndicator == DeadlineStatus.NORMAL) Color(0xFFD3EBE8)
                                else Color(0xFFF6D9D1)
                            )
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (request.deadlineIndicator == DeadlineStatus.NORMAL) Color(0xFF00504C)
                                        else Color(0xFFC93A1E)
                                    )
                            )
                            Text(
                                text = request.deadlineIndicator.label,
                                fontFamily = BricolageGrotesque,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (request.deadlineIndicator == DeadlineStatus.NORMAL) Color(0xFF00504C) else Color(0xFFC93A1E)
                            )
                        }
                    }
                }

                // Bento Grid 2 Columns
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // 1x1 Devolver até
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(116.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFFE6E5DE))
                                .padding(16.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Devolver até",
                                    fontFamily = BricolageGrotesque,
                                    fontSize = 12.sp,
                                    color = Color(0xFF5E5C54)
                                )
                                Column {
                                    Text(
                                        text = request.dueDate.ifEmpty { "12/12" },
                                        fontFamily = BricolageGrotesque,
                                        fontSize = 26.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFF1C1B17)
                                    )
                                    Text(
                                        text = request.location?.name ?: "DTI",
                                        fontFamily = BricolageGrotesque,
                                        fontSize = 14.sp,
                                        color = Color(0xFF5E5C54)
                                    )
                                }
                            }
                        }

                        // 1x1 Responsável
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(116.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFFE6E5DE))
                                .padding(16.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Responsável",
                                    fontFamily = BricolageGrotesque,
                                    fontSize = 12.sp,
                                    color = Color(0xFF5E5C54)
                                )
                                Column {
                                    Text(
                                        text = request.requesterName.ifEmpty { "Aguardando" },
                                        fontFamily = BricolageGrotesque,
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFF1C1B17)
                                    )
                                    Text(
                                        text = request.department.ifEmpty { "DTI" },
                                        fontFamily = BricolageGrotesque,
                                        fontSize = 14.sp,
                                        color = Color(0xFF5E5C54)
                                    )
                                }
                            }
                        }
                    }

                    // 2xn Lista de Equipamentos
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFFF1F0EB))
                            .padding(16.dp)
                    ) {
                        Column {
                            Text(
                                text = "${request.items.size} equipamentos",
                                fontFamily = BricolageGrotesque,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF1C1B17),
                                modifier = Modifier.padding(bottom = 8.dp)
                            )

                            LazyColumn(modifier = Modifier.fillMaxWidth()) {
                                items(request.items) { item ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onEquipmentClick(item) }
                                            .padding(vertical = 12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = item.name,
                                            fontFamily = BricolageGrotesque,
                                            fontSize = 16.sp,
                                            color = Color(0xFF1C1B17)
                                        )

                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(Color(0xFFFBFBF8))
                                                .padding(horizontal = 10.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = item.code,
                                                fontFamily = MartianMono,
                                                fontSize = 14.sp,
                                                color = Color(0xFF5E5C54)
                                            )
                                        }
                                    }
                                    Divider(color = Color(0xFFDAD8CF))
                                }
                            }
                        }
                    }
                }
            }

            // Actions según la Matriz de Acciones
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (request.status == RequestStatus.AGUARDA_LEVANTAMENTO && !isTechnician) {
                    PrimaryButton(
                        text = "Confirmar levantamento",
                        onClick = { showConfirmDialog = true }
                    )
                } else if (request.status == RequestStatus.PENDENTE && !isTechnician) {
                    PrimaryButton(
                        text = "Devolver",
                        onClick = onReturnRequest
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            SecondaryButton(
                                text = "Repassar",
                                onClick = onTransferRequest
                            )
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            SecondaryButton(
                                text = "Pedir ajuda",
                                onClick = onRequestHelp
                            )
                        }
                    }
                }

                Text(
                    text = "Histórico de eventos",
                    fontFamily = BricolageGrotesque,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF5E5C54),
                    textDecoration = TextDecoration.Underline,
                    modifier = Modifier
                        .clickable { onViewHistory() }
                        .padding(vertical = 8.dp)
                )
            }
        }
    }
}
