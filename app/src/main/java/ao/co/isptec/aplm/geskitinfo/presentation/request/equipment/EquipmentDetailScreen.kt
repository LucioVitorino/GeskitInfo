package ao.co.isptec.aplm.geskitinfo.presentation.request.equipment

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LaptopMac
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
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
import ao.co.isptec.aplm.geskitinfo.core.ui.components.SecondaryButton
import ao.co.isptec.aplm.geskitinfo.domain.model.Equipment
import ao.co.isptec.aplm.geskitinfo.ui.theme.BricolageGrotesque
import ao.co.isptec.aplm.geskitinfo.ui.theme.MartianMono

@Composable
fun EquipmentDetailScreen(
    equipment: Equipment = Equipment(
        code = "EQ-001",
        name = "Portátil Dell",
        type = "Portátil",
        description = "Dell Latitude 5420 · i5 · 16GB RAM · Carregador incluído",
        status = "Operacional"
    ),
    onReportIssue: () -> Unit,
    onNavigateBack: () -> Unit
) {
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
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onNavigateBack() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Voltar",
                            tint = Color(0xFF1C1B17)
                        )
                    }
                    Text(
                        text = "Detalhe do equipamento",
                        fontFamily = BricolageGrotesque,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF1C1B17)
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
            Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                // Header Info
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = equipment.code,
                            fontFamily = MartianMono,
                            fontSize = 14.sp,
                            color = Color(0xFF5E5C54)
                        )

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
                                    text = equipment.status,
                                    fontFamily = BricolageGrotesque,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF00504C)
                                )
                            }
                        }
                    }

                    Text(
                        text = equipment.name,
                        fontFamily = BricolageGrotesque,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF1C1B17)
                    )
                }

                // Bento Grid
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
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Tipo",
                                        fontFamily = BricolageGrotesque,
                                        fontSize = 12.sp,
                                        color = Color(0xFF5E5C54)
                                    )
                                    Icon(
                                        imageVector = Icons.Default.LaptopMac,
                                        contentDescription = null,
                                        tint = Color(0xFF5E5C54),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Text(
                                    text = equipment.type,
                                    fontFamily = BricolageGrotesque,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF1C1B17)
                                )
                            }
                        }

                        // 1x1 Estado Observado
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFFE6E5DE))
                                .padding(16.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Estado observado",
                                        fontFamily = BricolageGrotesque,
                                        fontSize = 12.sp,
                                        color = Color(0xFF5E5C54)
                                    )
                                    Icon(
                                        imageVector = Icons.Default.Verified,
                                        contentDescription = null,
                                        tint = Color(0xFF5E5C54),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Text(
                                    text = "Sem danos registados",
                                    fontFamily = BricolageGrotesque,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF1C1B17)
                                )
                            }
                        }
                    }

                    // 2x1 Descrição
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFFF1F0EB))
                            .padding(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Descrição",
                                    fontFamily = BricolageGrotesque,
                                    fontSize = 12.sp,
                                    color = Color(0xFF5E5C54)
                                )
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = null,
                                    tint = Color(0xFF5E5C54),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Text(
                                text = equipment.description.ifEmpty { "Sem descrição adicional." },
                                fontFamily = BricolageGrotesque,
                                fontSize = 16.sp,
                                color = Color(0xFF1C1B17)
                            )
                        }
                    }
                }
            }

            // Actions
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SecondaryButton(
                    text = "Relatar problema",
                    onClick = onReportIssue
                )

                SecondaryButton(
                    text = "Voltar ao pedido",
                    onClick = onNavigateBack
                )
            }
        }
    }
}
