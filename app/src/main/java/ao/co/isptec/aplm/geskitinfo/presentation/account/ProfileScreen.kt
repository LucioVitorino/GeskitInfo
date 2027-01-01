package ao.co.isptec.aplm.geskitinfo.presentation.account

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
import androidx.compose.material.icons.automirrored.filled.NavigateNext
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ao.co.isptec.aplm.geskitinfo.domain.model.UserSession
import ao.co.isptec.aplm.geskitinfo.ui.theme.BricolageGrotesque

@Composable
fun ProfileScreen(
    userSession: UserSession,
    onNavigateToAlerts: () -> Unit,
    onLogout: () -> Unit,
    onNavigateToScanQr: () -> Unit,
    accountViewModel: AccountViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
) {
    val state by accountViewModel.uiState.collectAsState()
    val currentUser = state.user

    val displayName = currentUser?.fullName ?: userSession.name
    val displayEmail = currentUser?.email ?: userSession.email
    val displayDepartment = currentUser?.departmentId?.toString() ?: userSession.department
    val displayRole = currentUser?.role ?: userSession.role.name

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
                        text = "Perfil",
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (state.isLoadingProfile) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Color(0xFF1C1B17))
                }
            } else {
                // User Profile Bento Card (2x1)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFF1F0EB))
                        .padding(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFF5C518)),
                                contentAlignment = Alignment.Center
                            ) {
                                val initials = displayName.split(" ").mapNotNull { it.firstOrNull()?.toString() }.take(2).joinToString("")
                                Text(
                                    text = initials.ifEmpty { "AC" },
                                    fontFamily = BricolageGrotesque,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF1C1B17)
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = displayName,
                                    fontFamily = BricolageGrotesque,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF1C1B17)
                                )
                                Text(
                                    text = displayEmail,
                                    fontFamily = BricolageGrotesque,
                                    fontSize = 14.sp,
                                    color = Color(0xFF5E5C54)
                                )
                            }
                        }

                        Divider(color = Color(0xFFDAD8CF))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "Departamento / ID",
                                    fontFamily = BricolageGrotesque,
                                    fontSize = 12.sp,
                                    color = Color(0xFF5E5C54)
                                )
                                Text(
                                    text = displayDepartment,
                                    fontFamily = BricolageGrotesque,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF1C1B17)
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color(0xFFD3EBE8))
                                    .padding(horizontal = 12.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = displayRole.lowercase().replaceFirstChar { it.uppercase() },
                                    fontFamily = BricolageGrotesque,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF00504C)
                                )
                            }
                        }
                    }
                }
            }

            if (state.profileError != null) {
                Text(
                    text = state.profileError!!,
                    color = Color(0xFFB32A0F),
                    fontFamily = BricolageGrotesque,
                    fontSize = 13.sp
                )
            }

            // Secção de Edição de Perfil (Fase E)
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
                        Text(
                            text = "Dados pessoais",
                            fontFamily = BricolageGrotesque,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF1C1B17)
                        )

                        TextButton(onClick = {
                            accountViewModel.setEditing(!state.isEditing)
                        }) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = Color(0xFF1C1B17)
                            )
                            Text(
                                text = if (state.isEditing) " Cancelar" else " Editar perfil",
                                fontFamily = BricolageGrotesque,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1C1B17)
                            )
                        }
                    }

                    if (state.isEditing) {
                        OutlinedTextField(
                            value = state.editFullName,
                            onValueChange = { accountViewModel.onEditFullNameChanged(it) },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Nome completo") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF1C1B17),
                                unfocusedBorderColor = Color(0xFFDAD8CF),
                                focusedLabelColor = Color(0xFF1C1B17)
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )

                        OutlinedButton(
                            onClick = { accountViewModel.saveProfile() },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF1C1B17))
                        ) {
                            Text(text = "Guardar alterações")
                        }
                    }

                    if (state.editInfoMessage != null) {
                        Text(
                            text = state.editInfoMessage!!,
                            color = Color(0xFF5E5C54),
                            fontFamily = BricolageGrotesque,
                            fontSize = 12.sp
                        )
                    }

                    if (state.editError != null) {
                        Text(
                            text = state.editError!!,
                            color = Color(0xFFB32A0F),
                            fontFamily = BricolageGrotesque,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            // Mosaico de atalho: Alertas e notificações (2x1)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFFF1F0EB))
                    .clickable { onNavigateToAlerts() }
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
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFFBEFB3)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = null,
                                tint = Color(0xFF1C1B17)
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Alertas e notificações",
                                fontFamily = BricolageGrotesque,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF1C1B17)
                            )
                            Text(
                                text = "1 por ler",
                                fontFamily = BricolageGrotesque,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFFB32A0F)
                            )
                        }
                    }

                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.NavigateNext,
                        contentDescription = null,
                        tint = Color(0xFF5E5C54)
                    )
                }
            }

            // Terminar sessão (2x1)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        accountViewModel.logout(onLogoutSuccess = onLogout)
                    },
                    enabled = !state.isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFB32A0F)),
                    border = androidx.compose.foundation.BorderStroke(2.dp, Color(0xFFB32A0F))
                ) {
                    if (state.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = Color(0xFFB32A0F)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = null,
                            tint = Color(0xFFB32A0F),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Text(
                        text = if (state.isLoading) " A terminar..." else " Terminar sessão",
                        fontFamily = BricolageGrotesque,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
