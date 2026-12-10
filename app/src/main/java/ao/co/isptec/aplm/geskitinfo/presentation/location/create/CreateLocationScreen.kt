package ao.co.isptec.aplm.geskitinfo.presentation.location.create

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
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
import ao.co.isptec.aplm.geskitinfo.core.ui.components.PrimaryButton
import ao.co.isptec.aplm.geskitinfo.domain.model.Location
import ao.co.isptec.aplm.geskitinfo.domain.model.LocationType
import ao.co.isptec.aplm.geskitinfo.ui.theme.BricolageGrotesque
import ao.co.isptec.aplm.geskitinfo.ui.theme.MartianMono

@Composable
fun CreateLocationScreen(
    onSaveLocation: (Location) -> Unit,
    onNavigateBack: () -> Unit
) {
    var name by remember { mutableStateOf("Laboratório Redes 2") }
    var selectedType by remember { mutableStateOf(LocationType.GPS) }
    var latitude by remember { mutableStateOf("-8.9054") }
    var longitude by remember { mutableStateOf("13.2148") }
    var radius by remember { mutableStateOf("40") }
    var wifiIds by remember { mutableStateOf("") }
    var isDti by remember { mutableStateOf(false) }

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
                        text = "Novo local",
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
                        .background(Color(0xFFF1F0EB)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Devices,
                        contentDescription = "Dispositivos",
                        tint = Color(0xFF5E5C54)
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
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Nome do local (2x1)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFF1F0EB))
                        .padding(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Nome do local",
                            fontFamily = BricolageGrotesque,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF1C1B17)
                        )
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            placeholder = {
                                Text(
                                    text = "Ex: Laboratório Redes 2",
                                    fontFamily = BricolageGrotesque,
                                    fontSize = 16.sp,
                                    color = Color(0xFF5E5C54)
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White,
                                focusedBorderColor = Color(0xFF1C1B17),
                                unfocusedBorderColor = Color(0xFF1C1B17)
                            ),
                            singleLine = true
                        )
                    }
                }

                // Selector de modo de detecção (2x1)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFF1F0EB))
                        .padding(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Modo de detecção",
                            fontFamily = BricolageGrotesque,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF1C1B17)
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFE6E5DE))
                                .padding(6.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val isGps = selectedType == LocationType.GPS
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isGps) Color(0xFFF5C518) else Color.Transparent)
                                    .clickable { selectedType = LocationType.GPS },
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.MyLocation,
                                        contentDescription = null,
                                        tint = Color(0xFF1C1B17),
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "GPS + raio",
                                        fontFamily = BricolageGrotesque,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFF1C1B17)
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (!isGps) Color(0xFFF5C518) else Color.Transparent)
                                    .clickable { selectedType = LocationType.WIFI_BEACON },
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Wifi,
                                        contentDescription = null,
                                        tint = Color(0xFF1C1B17),
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "IDs Wi-Fi/beacon",
                                        fontFamily = BricolageGrotesque,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFF1C1B17)
                                    )
                                }
                            }
                        }
                    }
                }

                // Painel Conforme o Modo
                if (selectedType == LocationType.GPS) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // 1x1 Latitude
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFFF1F0EB))
                                .padding(16.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "Latitude",
                                    fontFamily = BricolageGrotesque,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF1C1B17)
                                )
                                OutlinedTextField(
                                    value = latitude,
                                    onValueChange = { latitude = it },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp),
                                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                                        fontFamily = MartianMono,
                                        fontSize = 14.sp,
                                        color = Color(0xFF1C1B17)
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = Color.White,
                                        unfocusedContainerColor = Color.White,
                                        focusedBorderColor = Color(0xFF1C1B17),
                                        unfocusedBorderColor = Color(0xFF1C1B17)
                                    ),
                                    singleLine = true
                                )
                            }
                        }

                        // 1x1 Longitude
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFFF1F0EB))
                                .padding(16.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "Longitude",
                                    fontFamily = BricolageGrotesque,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF1C1B17)
                                )
                                OutlinedTextField(
                                    value = longitude,
                                    onValueChange = { longitude = it },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp),
                                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                                        fontFamily = MartianMono,
                                        fontSize = 14.sp,
                                        color = Color(0xFF1C1B17)
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = Color.White,
                                        unfocusedContainerColor = Color.White,
                                        focusedBorderColor = Color(0xFF1C1B17),
                                        unfocusedBorderColor = Color(0xFF1C1B17)
                                    ),
                                    singleLine = true
                                )
                            }
                        }
                    }

                    // 2x1 Raio (metros)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFFF1F0EB))
                            .padding(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Raio (metros)",
                                    fontFamily = BricolageGrotesque,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF1C1B17)
                                )
                                Text(
                                    text = "Alcance de validação",
                                    fontFamily = BricolageGrotesque,
                                    fontSize = 12.sp,
                                    color = Color(0xFF5E5C54)
                                )
                            }
                            OutlinedTextField(
                                value = radius,
                                onValueChange = { radius = it },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp),
                                textStyle = MaterialTheme.typography.bodyLarge.copy(
                                    fontFamily = MartianMono,
                                    fontSize = 14.sp,
                                    color = Color(0xFF1C1B17)
                                ),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = Color.White,
                                    unfocusedContainerColor = Color.White,
                                    focusedBorderColor = Color(0xFF1C1B17),
                                    unfocusedBorderColor = Color(0xFF1C1B17)
                                ),
                                singleLine = true
                            )
                        }
                    }
                } else {
                    // Painel Wi-Fi
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFFF1F0EB))
                            .padding(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "BSSID / UUID de beacon",
                                fontFamily = BricolageGrotesque,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF1C1B17)
                            )
                            OutlinedTextField(
                                value = wifiIds,
                                onValueChange = { wifiIds = it },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp),
                                placeholder = {
                                    Text(
                                        text = "00:1A:2B:3C:4D:5E",
                                        fontFamily = MartianMono,
                                        fontSize = 14.sp,
                                        color = Color(0xFF5E5C54)
                                    )
                                },
                                textStyle = MaterialTheme.typography.bodyLarge.copy(
                                    fontFamily = MartianMono,
                                    fontSize = 14.sp,
                                    color = Color(0xFF1C1B17)
                                ),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = Color.White,
                                    unfocusedContainerColor = Color.White,
                                    focusedBorderColor = Color(0xFF1C1B17),
                                    unfocusedBorderColor = Color(0xFF1C1B17)
                                ),
                                singleLine = true
                            )
                        }
                    }
                }

                // Marcar como DTI Switch Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFF1F0EB))
                        .clickable { isDti = !isDti }
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Marcar como DTI",
                                fontFamily = BricolageGrotesque,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF1C1B17)
                            )
                            Text(
                                text = "Habilita operações técnicas de balcão neste local",
                                fontFamily = BricolageGrotesque,
                                fontSize = 14.sp,
                                color = Color(0xFF5E5C54)
                            )
                        }

                        Checkbox(
                            checked = isDti,
                            onCheckedChange = { isDti = it },
                            colors = CheckboxDefaults.colors(
                                checkedColor = Color(0xFFF5C518),
                                checkmarkColor = Color(0xFF1C1B17)
                            )
                        )
                    }
                }
            }

            // Save Button
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp, bottom = 16.dp)
            ) {
                PrimaryButton(
                    text = "Guardar local",
                    onClick = {
                        val newLoc = Location(
                            id = "LOC-${System.currentTimeMillis()}",
                            name = name,
                            type = selectedType,
                            latitude = latitude.toDoubleOrNull(),
                            longitude = longitude.toDoubleOrNull(),
                            radiusMeters = radius.toDoubleOrNull() ?: 40.0,
                            wifiBeaconIds = if (wifiIds.isNotBlank()) listOf(wifiIds) else emptyList(),
                            isDti = isDti,
                            creatorId = "Técnico DTI"
                        )
                        onSaveLocation(newLoc)
                    }
                )
            }
        }
    }
}
