package ao.co.isptec.aplm.geskitinfo.presentation.request.receive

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
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import ao.co.isptec.aplm.geskitinfo.core.ui.components.PrimaryButton
import ao.co.isptec.aplm.geskitinfo.core.ui.components.SecondaryButton
import ao.co.isptec.aplm.geskitinfo.core.ui.components.StatusBadge
import ao.co.isptec.aplm.geskitinfo.domain.model.Equipment
import ao.co.isptec.aplm.geskitinfo.domain.model.LoanRequest
import ao.co.isptec.aplm.geskitinfo.domain.model.RequestStatus
import ao.co.isptec.aplm.geskitinfo.ui.theme.BricolageGrotesque
import ao.co.isptec.aplm.geskitinfo.ui.theme.MartianMono

@Composable
fun ReceiveReturnScreen(
    request: LoanRequest = LoanRequest(
        code = "GKI-2026-0042",
        createdAt = "12/12/2026 09:30",
        technicianId = "TECH-001",
        technicianName = "Carlos Técnico",
        requesterId = "REQ-001",
        requesterName = "Ana Costa",
        department = "Engenharias",
        items = listOf(
            Equipment("EQ-001", "Portátil Dell", "Portátil"),
            Equipment("EQ-018", "Projector Epson", "Audiovisual")
        ),
        status = RequestStatus.PENDENTE
    ),
    onConfirmReceipt: () -> Unit,
    onReportEquipmentIssue: (Equipment, String) -> Unit,
    onNavigateToScanQr: () -> Unit
) {
    var showConfirmModal by remember { mutableStateOf(false) }
    var selectedEquipmentForIssue by remember { mutableStateOf<Equipment?>(null) }
    var issueDescription by remember { mutableStateOf("") }

    if (showConfirmModal) {
        Dialog(onDismissRequest = { showConfirmModal = false }) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .border(2.dp, Color(0xFF1C1B17), RoundedCornerShape(16.dp)),
                color = Color(0xFFFBFBF8)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Confirmar recepção?",
                            fontFamily = BricolageGrotesque,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF1C1B17)
                        )
                        Text(
                            text = "Os ${request.items.size} equipamentos do pedido ${request.code} serão marcados como devolvidos ao DTI.",
                            fontFamily = BricolageGrotesque,
                            fontSize = 14.sp,
                            color = Color(0xFF5E5C54)
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        PrimaryButton(
                            text = "Registar recepção",
                            onClick = {
                                showConfirmModal = false
                                onConfirmReceipt()
                            }
                        )

                        SecondaryButton(
                            text = "Voltar",
                            onClick = { showConfirmModal = false }
                        )
                    }
                }
            }
        }
    }

    if (selectedEquipmentForIssue != null) {
        Dialog(onDismissRequest = { selectedEquipmentForIssue = null }) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .border(2.dp, Color(0xFF1C1B17), RoundedCornerShape(16.dp)),
                color = Color(0xFFFBFBF8)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Relatar problema?",
                            fontFamily = BricolageGrotesque,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF1C1B17)
                        )
                        Text(
                            text = "${selectedEquipmentForIssue!!.name} (${selectedEquipmentForIssue!!.code})",
                            fontFamily = MartianMono,
                            fontSize = 14.sp,
                            color = Color(0xFF5E5C54)
                        )
                    }

                    OutlinedTextField(
                        value = issueDescription,
                        onValueChange = { issueDescription = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(96.dp),
                        placeholder = {
                            Text(
                                text = "Descreva a avaria ou peça em falta...",
                                fontFamily = BricolageGrotesque,
                                fontSize = 14.sp,
                                color = Color(0xFF5E5C54)
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedBorderColor = Color(0xFF1C1B17),
                            unfocusedBorderColor = Color(0xFF1C1B17)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SecondaryButton(
                            text = "Registar problema",
                            onClick = {
                                onReportEquipmentIssue(selectedEquipmentForIssue!!, issueDescription)
                                selectedEquipmentForIssue = null
                                issueDescription = ""
                            }
                        )

                        SecondaryButton(
                            text = "Voltar",
                            onClick = { selectedEquipmentForIssue = null }
                        )
                    }
                }
            }
        }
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
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFF1F0EB)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Devices,
                            contentDescription = "Dispositivos",
                            tint = Color(0xFF1C1B17)
                        )
                    }
                    Column {
                        Text(
                            text = "Receber devolução",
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
                        .size(40.dp)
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
                    StatusBadge(status = "Pendente")

                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0xFFD3EBE8))
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Normal",
                            fontFamily = BricolageGrotesque,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF00504C)
                        )
                    }
                }

                // Bento Grid 2 Columns
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // 1x1 Solicitante
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(112.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFFE6E5DE))
                                .padding(16.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Solicitante",
                                    fontFamily = BricolageGrotesque,
                                    fontSize = 12.sp,
                                    color = Color(0xFF5E5C54)
                                )
                                Column {
                                    Text(
                                        text = request.requesterName.ifEmpty { "Ana Costa" },
                                        fontFamily = BricolageGrotesque,
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFF1C1B17)
                                    )
                                    Text(
                                        text = request.department.ifEmpty { "Engenharias" },
                                        fontFamily = BricolageGrotesque,
                                        fontSize = 14.sp,
                                        color = Color(0xFF5E5C54)
                                    )
                                }
                            }
                        }

                        // 1x1 Data do pedido
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(112.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFFE6E5DE))
                                .padding(16.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Data do pedido",
                                    fontFamily = BricolageGrotesque,
                                    fontSize = 12.sp,
                                    color = Color(0xFF5E5C54)
                                )
                                Column {
                                    Text(
                                        text = "12/12/2026",
                                        fontFamily = BricolageGrotesque,
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFF1C1B17)
                                    )
                                    Text(
                                        text = "09:30",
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
                                            .padding(vertical = 12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                text = item.name,
                                                fontFamily = BricolageGrotesque,
                                                fontSize = 17.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Color(0xFF1C1B17)
                                            )
                                            Text(
                                                text = item.code,
                                                fontFamily = MartianMono,
                                                fontSize = 14.sp,
                                                color = Color(0xFF5E5C54)
                                            )
                                        }

                                        TextButton(onClick = { selectedEquipmentForIssue = item }) {
                                            Text(
                                                text = "Relatar problema",
                                                fontFamily = BricolageGrotesque,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Color(0xFFB32A0F)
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

            // Primary Action
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                PrimaryButton(
                    text = "Registar recepção",
                    onClick = { showConfirmModal = true }
                )
            }
        }
    }
}
