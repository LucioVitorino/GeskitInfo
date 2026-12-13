package ao.co.isptec.aplm.geskitinfo.presentation.location.detail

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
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
import ao.co.isptec.aplm.geskitinfo.core.ui.components.SecondaryButton
import ao.co.isptec.aplm.geskitinfo.domain.model.Location
import ao.co.isptec.aplm.geskitinfo.domain.model.LocationType
import ao.co.isptec.aplm.geskitinfo.presentation.location.detail.components.DeleteLocationDialog
import ao.co.isptec.aplm.geskitinfo.ui.theme.BricolageGrotesque
import ao.co.isptec.aplm.geskitinfo.ui.theme.MartianMono

@Composable
fun LocationDetailScreen(
    location: Location = Location(
        id = "LOC-001",
        name = "Balcão DTI",
        type = LocationType.GPS,
        latitude = -8.9052,
        longitude = 13.2145,
        radiusMeters = 50.0,
        isDti = true,
        creatorId = "Carlos Mendes"
    ),
    onDeleteLocation: (String) -> Unit,
    onNavigateBack: () -> Unit
) {
    var showDeleteDialog by remember { mutableStateOf(false) }

    if (showDeleteDialog) {
        DeleteLocationDialog(
            locationName = location.name,
            onConfirmDelete = {
                showDeleteDialog = false
                onDeleteLocation(location.id)
            },
            onDismiss = { showDeleteDialog = false }
        )
    }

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
                    text = "Detalhe do local",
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
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                // Header
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = location.name,
                        fontFamily = BricolageGrotesque,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF1C1B17)
                    )

                    if (location.isDti) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color(0xFFD3EBE8))
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF00504C))
                                )
                                Text(
                                    text = "Local DTI",
                                    fontFamily = BricolageGrotesque,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF00504C)
                                )
                            }
                        }
                    }
                }

                // Bento Grid 2 Columns
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // 1x1 Tipo
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFFF1F0EB))
                                .padding(16.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "Tipo",
                                    fontFamily = BricolageGrotesque,
                                    fontSize = 12.sp,
                                    color = Color(0xFF5E5C54)
                                )
                                Text(
                                    text = if (location.type == LocationType.GPS) "GPS + raio" else "Wi-Fi / Beacon",
                                    fontFamily = BricolageGrotesque,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF1C1B17)
                                )
                            }
                        }

                        // 1x1 Criador
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFFF1F0EB))
                                .padding(16.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "Criador",
                                    fontFamily = BricolageGrotesque,
                                    fontSize = 12.sp,
                                    color = Color(0xFF5E5C54)
                                )
                                Text(
                                    text = location.creatorId.ifEmpty { "Carlos Mendes" },
                                    fontFamily = BricolageGrotesque,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF1C1B17)
                                )
                            }
                        }
                    }

                    // 2x1 Coordenadas e Raio ou IDs
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFFF1F0EB))
                            .padding(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = if (location.type == LocationType.GPS) "Coordenadas e raio" else "IDs Wi-Fi / Beacon",
                                fontFamily = BricolageGrotesque,
                                fontSize = 12.sp,
                                color = Color(0xFF5E5C54)
                            )
                            if (location.type == LocationType.GPS) {
                                Text(
                                    text = "Lat ${location.latitude ?: -8.9052} · Lon ${location.longitude ?: 13.2145}",
                                    fontFamily = MartianMono,
                                    fontSize = 14.sp,
                                    color = Color(0xFF1C1B17)
                                )
                                Text(
                                    text = "Raio: ${location.radiusMeters?.toInt() ?: 50} metros",
                                    fontFamily = BricolageGrotesque,
                                    fontSize = 14.sp,
                                    color = Color(0xFF5E5C54)
                                )
                            } else {
                                Text(
                                    text = location.wifiBeaconIds.joinToString(", ").ifEmpty { "WIFI-AUD-01, WIFI-AUD-02" },
                                    fontFamily = MartianMono,
                                    fontSize = 14.sp,
                                    color = Color(0xFF1C1B17)
                                )
                            }
                        }
                    }
                }
            }

            // Buttons
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { showDeleteDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFB32A0F)),
                    border = androidx.compose.foundation.BorderStroke(2.dp, Color(0xFFB32A0F))
                ) {
                    Text(
                        text = "Excluir local",
                        fontFamily = BricolageGrotesque,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                SecondaryButton(
                    text = "Voltar",
                    onClick = onNavigateBack
                )
            }
        }
    }
}
