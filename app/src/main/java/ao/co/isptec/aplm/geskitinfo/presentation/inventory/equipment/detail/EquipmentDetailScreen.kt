package ao.co.isptec.aplm.geskitinfo.presentation.inventory.equipment.detail

import android.app.Application
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import ao.co.isptec.aplm.geskitinfo.core.ui.components.*
import ao.co.isptec.aplm.geskitinfo.domain.model.EquipmentPhoto
import ao.co.isptec.aplm.geskitinfo.domain.model.UserRole

val CANONICAL_STATUSES = listOf("DISPONIVEL", "EMPRESTADO", "EM_MANUTENCAO", "INDISPONIVEL", "INACTIVO")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EquipmentDetailScreen(
    equipmentId: Int,
    userRole: UserRole,
    viewModel: EquipmentDetailViewModel = viewModel(
        factory = EquipmentDetailViewModelFactory(LocalContext.current.applicationContext as Application, equipmentId)
    ),
    onNavigateBack: () -> Unit,
    onNavigateToEdit: (Int) -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val isTechnician = userRole == UserRole.TECHNICIAN

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.uploadPhoto(uri, context)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalhes do Equipamento") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                },
                actions = {
                    if (isTechnician) {
                        IconButton(onClick = { onNavigateToEdit(equipmentId) }) {
                            Icon(Icons.Default.Edit, contentDescription = "Editar Equipamento")
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        ScreenContainer(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (state.isLoading && state.equipment == null) {
                LoadingState(message = "A carregar detalhes...")
            } else if (state.error != null && state.equipment == null) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    FeedbackState(title = "Erro", message = state.error!!, type = FeedbackType.ERROR)
                    Spacer(modifier = Modifier.height(16.dp))
                    PrimaryButton(text = "Tentar novamente", onClick = { viewModel.loadEquipmentDetails() })
                }
            } else {
                val eq = state.equipment
                if (eq != null) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        if (state.successMessage != null) {
                            FeedbackState(title = "Sucesso", message = state.successMessage!!, type = FeedbackType.SUCCESS)
                        }
                        if (state.photoError != null) {
                            FeedbackState(title = "Erro", message = state.photoError!!, type = FeedbackType.ERROR)
                        }

                        // Cabeçalho Principal (Bento Card)
                        AppCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = eq.code,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    StatusBadge(status = eq.status)
                                }

                                Text(
                                    text = eq.name,
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold
                                )

                                Text(
                                    text = "Categoria: ${eq.type}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                if (!eq.brand.isNullOrBlank() || !eq.model.isNullOrBlank()) {
                                    Text(
                                        text = "Marca / Modelo: ${listOfNotNull(eq.brand, eq.model).joinToString(" - ")}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        // Descrição
                        AppCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Descrição",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = eq.description.ifEmpty { "Sem descrição adicional." },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // Secção de Fotografias
                        AppCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Fotografias (${state.photos.size}/5)",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (isTechnician) {
                                        SecondaryButton(
                                            text = "Adicionar Foto",
                                            onClick = { photoPickerLauncher.launch("image/*") },
                                            enabled = !state.isUploadingPhoto && state.photos.size < 5
                                        )
                                    }
                                }

                                if (state.photos.isEmpty()) {
                                    Text(
                                        text = "Nenhuma fotografia registada.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                } else {
                                    LazyRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        items(state.photos) { photo ->
                                            Box(
                                                modifier = Modifier
                                                    .size(90.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(MaterialTheme.colorScheme.surfaceVariant),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                // Como não temos biblioteca de imagem externa (Glide/Coil), exibimos indicador ou ID da foto
                                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                    Text(text = "Foto #${photo.id}", style = MaterialTheme.typography.labelSmall)
                                                }
                                                if (isTechnician) {
                                                    IconButton(
                                                        onClick = { viewModel.deletePhoto(photo.id) },
                                                        modifier = Modifier.align(Alignment.TopEnd)
                                                    ) {
                                                        Icon(
                                                            Icons.Default.Delete,
                                                            contentDescription = "Eliminar",
                                                            tint = MaterialTheme.colorScheme.error,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Ações exclusivas do Técnico (Alterar Estado)
                        if (isTechnician) {
                            PrimaryButton(
                                text = "Alterar Estado do Equipamento",
                                onClick = { viewModel.setStatusDialogVisible(true) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }

    if (state.isStatusDialogVisible) {
        AlertDialog(
            onDismissRequest = { viewModel.setStatusDialogVisible(false) },
            title = { Text("Alterar Estado do Equipamento") },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Selecione o novo estado canónico:")
                    CANONICAL_STATUSES.forEach { status ->
                        OutlinedButton(
                            onClick = { viewModel.updateStatus(status) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(status)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                SecondaryButton(text = "Cancelar", onClick = { viewModel.setStatusDialogVisible(false) })
            }
        )
    }
}
