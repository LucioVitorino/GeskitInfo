package ao.co.isptec.aplm.geskitinfo.presentation.request.transfer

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.WifiTethering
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
import ao.co.isptec.aplm.geskitinfo.core.ui.components.PrimaryButton
import ao.co.isptec.aplm.geskitinfo.ui.theme.BricolageGrotesque
import ao.co.isptec.aplm.geskitinfo.ui.theme.MartianMono

@Composable
fun WifiDirectScreen(
    onContinue: () -> Unit,
    onNavigateBack: () -> Unit
) {
    var isConnected by remember { mutableStateOf(false) }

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
                        text = "Rede Wi-Fi Direct",
                        fontFamily = BricolageGrotesque,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF1C1B17)
                    )
                }

                Text(
                    text = "E20",
                    fontFamily = MartianMono,
                    fontSize = 14.sp,
                    color = Color(0xFF5E5C54)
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
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                // Status Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFF1F0EB))
                        .padding(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color(0xFFD3EBE8))
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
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
                                        text = "Wi-Fi Direct activo",
                                        fontFamily = BricolageGrotesque,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFF00504C)
                                    )
                                }
                            }

                            Text(
                                text = "P2P-DTI",
                                fontFamily = MartianMono,
                                fontSize = 14.sp,
                                color = Color(0xFF5E5C54)
                            )
                        }

                        Text(
                            text = "Mantenha o equipamento próximo para estabelecer ligação directa sem rede local.",
                            fontFamily = BricolageGrotesque,
                            fontSize = 14.sp,
                            color = Color(0xFF5E5C54)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp),
                                shape = RoundedCornerShape(12.dp),
                                border = androidx.compose.foundation.BorderStroke(2.dp, Color(0xFF1C1B17))
                            ) {
                                Icon(
                                    imageVector = Icons.Default.WifiTethering,
                                    contentDescription = null,
                                    tint = Color(0xFF1C1B17),
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = " Activar",
                                    fontFamily = BricolageGrotesque,
                                    fontSize = 16.sp,
                                    color = Color(0xFF1C1B17)
                                )
                            }

                            OutlinedButton(
                                onClick = { },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp),
                                shape = RoundedCornerShape(12.dp),
                                border = androidx.compose.foundation.BorderStroke(2.dp, Color(0xFF1C1B17))
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = null,
                                    tint = Color(0xFF1C1B17),
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = " Procurar",
                                    fontFamily = BricolageGrotesque,
                                    fontSize = 16.sp,
                                    color = Color(0xFF1C1B17)
                                )
                            }
                        }
                    }
                }

                // Header de Dispositivos Próximos
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Dispositivos próximos",
                        fontFamily = BricolageGrotesque,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF1C1B17)
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFF5C518))
                        )
                        Text(
                            text = "A procurar…",
                            fontFamily = BricolageGrotesque,
                            fontSize = 13.sp,
                            color = Color(0xFF5E5C54)
                        )
                    }
                }

                // Lista de Dispositivos
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        // Dispositivo 1: Galaxy A54
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFFF1F0EB))
                                .padding(16.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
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
                                                .background(Color(0xFFE6E5DE)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Smartphone,
                                                contentDescription = null,
                                                tint = Color(0xFF1C1B17)
                                            )
                                        }

                                        Column {
                                            Text(
                                                text = "Galaxy A54",
                                                fontFamily = BricolageGrotesque,
                                                fontSize = 17.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Color(0xFF1C1B17)
                                            )
                                            Text(
                                                text = "João Silva",
                                                fontFamily = BricolageGrotesque,
                                                fontSize = 14.sp,
                                                color = Color(0xFF5E5C54)
                                            )
                                            Text(
                                                text = "WIFI-DIR • A54-09",
                                                fontFamily = MartianMono,
                                                fontSize = 12.sp,
                                                color = Color(0xFF5E5C54)
                                            )
                                        }
                                    }

                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(Color(0xFFD3EBE8))
                                            .padding(horizontal = 12.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = "disponível",
                                            fontFamily = BricolageGrotesque,
                                            fontSize = 13.sp,
                                            color = Color(0xFF00504C)
                                        )
                                    }
                                }

                                OutlinedButton(
                                    onClick = { isConnected = !isConnected },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = if (isConnected) {
                                        androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                                            containerColor = Color(0xFFD3EBE8),
                                            contentColor = Color(0xFF00504C)
                                        )
                                    } else {
                                        androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                                            contentColor = Color(0xFF1C1B17)
                                        )
                                    },
                                    border = androidx.compose.foundation.BorderStroke(2.dp, if (isConnected) Color(0xFF00504C) else Color(0xFF1C1B17))
                                ) {
                                    if (isConnected) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = Color(0xFF00504C),
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = " Ligado a Galaxy A54",
                                            fontFamily = BricolageGrotesque,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    } else {
                                        Text(
                                            text = "Ligar ao dispositivo",
                                            fontFamily = BricolageGrotesque,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        // Dispositivo 2: Pixel 7
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFFE6E5DE))
                                .padding(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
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
                                            imageVector = Icons.Default.Smartphone,
                                            contentDescription = null,
                                            tint = Color(0xFF1C1B17)
                                        )
                                    }

                                    Column {
                                        Text(
                                            text = "Pixel 7",
                                            fontFamily = BricolageGrotesque,
                                            fontSize = 17.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFF1C1B17)
                                        )
                                        Text(
                                            text = "Maria Lopes",
                                            fontFamily = BricolageGrotesque,
                                            fontSize = 14.sp,
                                            color = Color(0xFF5E5C54)
                                        )
                                        Text(
                                            text = "WIFI-DIR • PX7-21",
                                            fontFamily = MartianMono,
                                            fontSize = 12.sp,
                                            color = Color(0xFF5E5C54)
                                        )
                                    }
                                }

                                Text(
                                    text = "Em espera",
                                    fontFamily = BricolageGrotesque,
                                    fontSize = 12.sp,
                                    color = Color(0xFF5E5C54)
                                )
                            }
                        }
                    }
                }
            }

            // Continuar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                PrimaryButton(
                    text = "Continuar",
                    onClick = onContinue
                )
            }
        }
    }
}
