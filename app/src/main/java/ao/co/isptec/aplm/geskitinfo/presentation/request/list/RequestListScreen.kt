package ao.co.isptec.aplm.geskitinfo.presentation.request.list

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ao.co.isptec.aplm.geskitinfo.core.ui.components.StatusBadge
import ao.co.isptec.aplm.geskitinfo.data.mock.MockDataProvider
import ao.co.isptec.aplm.geskitinfo.domain.model.DeadlineStatus
import ao.co.isptec.aplm.geskitinfo.domain.model.LoanRequest
import ao.co.isptec.aplm.geskitinfo.ui.theme.BricolageGrotesque
import ao.co.isptec.aplm.geskitinfo.ui.theme.MartianMono

@Composable
fun RequestListScreen(
    requests: List<LoanRequest> = MockDataProvider.sampleRequests,
    onRequestClick: (LoanRequest) -> Unit,
    onNavigateToScanQr: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("Todos") }

    val filters = listOf("Todos", "Aguarda levantamento", "Pendente", "Repassado", "Devolvido")

    val filteredRequests = remember(searchQuery, selectedFilter, requests) {
        requests.filter { req ->
            val matchesSearch = searchQuery.isBlank() ||
                    req.code.contains(searchQuery, ignoreCase = true) ||
                    req.requesterName.contains(searchQuery, ignoreCase = true)
            val matchesFilter = selectedFilter == "Todos" ||
                    req.status.label.equals(selectedFilter, ignoreCase = true)
            matchesSearch && matchesFilter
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
                    Text(
                        text = "Pedidos",
                        fontFamily = BricolageGrotesque,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF1C1B17)
                    )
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
                        contentDescription = "Leitor QR",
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
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Seção de Pesquisa
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                placeholder = {
                    Text(
                        text = "Pesquisar por código ou solicitante",
                        fontFamily = BricolageGrotesque,
                        fontSize = 14.sp,
                        color = Color(0xFF5E5C54)
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = Color(0xFF5E5C54)
                    )
                },
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = Color(0xFF1C1B17),
                    unfocusedBorderColor = Color(0xFF1C1B17)
                ),
                singleLine = true
            )

            // Chips de Filtro Horizontal
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filters.forEach { filter ->
                    val isSelected = filter == selectedFilter
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (isSelected) Color(0xFFF5C518) else Color(0xFFF1F0EB))
                            .clickable { selectedFilter = filter }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = filter,
                            fontFamily = BricolageGrotesque,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF1C1B17)
                        )
                    }
                }
            }

            // Lista Bento
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFFF1F0EB))
                    .padding(horizontal = 16.dp)
            ) {
                if (filteredRequests.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Nenhum pedido encontrado.",
                            fontFamily = BricolageGrotesque,
                            fontSize = 16.sp,
                            color = Color(0xFF5E5C54)
                        )
                    }
                } else {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(filteredRequests) { req ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onRequestClick(req) }
                                    .padding(vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = req.code,
                                        fontFamily = MartianMono,
                                        fontSize = 14.sp,
                                        color = Color(0xFF1C1B17)
                                    )
                                    Text(
                                        text = req.dueDate.ifEmpty { "12/12" },
                                        fontFamily = BricolageGrotesque,
                                        fontSize = 12.sp,
                                        color = Color(0xFF5E5C54)
                                    )
                                }

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    StatusBadge(status = req.status.label)

                                    if (req.deadlineIndicator == DeadlineStatus.ATRASADA) {
                                        Box(
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(Color(0xFFF6D9D1))
                                                .padding(horizontal = 12.dp, vertical = 4.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(8.dp)
                                                        .clip(CircleShape)
                                                        .background(Color(0xFFC93A1E))
                                                )
                                                Text(
                                                    text = "Atrasada",
                                                    fontFamily = BricolageGrotesque,
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = Color(0xFFC93A1E)
                                                )
                                            }
                                        }
                                    } else if (req.status.label == "Pendente") {
                                        Box(
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(Color(0xFFD3EBE8))
                                                .padding(horizontal = 12.dp, vertical = 4.dp)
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
                                }
                            }
                            Divider(color = Color(0xFFDAD8CF))
                        }
                    }
                }
            }
        }
    }
}
