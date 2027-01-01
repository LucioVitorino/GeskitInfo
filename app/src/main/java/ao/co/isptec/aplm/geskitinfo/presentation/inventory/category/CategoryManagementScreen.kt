package ao.co.isptec.aplm.geskitinfo.presentation.inventory.category

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ao.co.isptec.aplm.geskitinfo.core.ui.components.*
import ao.co.isptec.aplm.geskitinfo.domain.model.EquipmentCategory
import ao.co.isptec.aplm.geskitinfo.domain.model.UserRole

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryManagementScreen(
    userRole: UserRole,
    viewModel: CategoryViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    onNavigateBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val isTechnician = userRole == UserRole.TECHNICIAN

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Categorias de Equipamento") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                },
                actions = {
                    if (isTechnician) {
                        IconButton(onClick = { viewModel.openCreateDialog() }) {
                            Icon(Icons.Default.Add, contentDescription = "Adicionar Categoria")
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            if (isTechnician) {
                FloatingActionButton(onClick = { viewModel.openCreateDialog() }) {
                    Icon(Icons.Default.Add, contentDescription = "Nova Categoria")
                }
            }
        }
    ) { paddingValues ->
        ScreenContainer(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Gestão de Categorias",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )

                if (state.successMessage != null) {
                    FeedbackState(
                        title = "Sucesso",
                        message = state.successMessage!!,
                        type = FeedbackType.SUCCESS
                    )
                }

                if (state.error != null) {
                    FeedbackState(
                        title = "Erro",
                        message = state.error!!,
                        type = FeedbackType.ERROR
                    )
                }

                if (state.isLoading) {
                    LoadingState(message = "A carregar categorias...")
                } else if (state.categories.isEmpty()) {
                    EmptyState(
                        title = "Nenhuma categoria encontrada",
                        description = "Não existem categorias registadas no sistema."
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(state.categories) { category ->
                            CategoryCard(
                                category = category,
                                isTechnician = isTechnician,
                                onEditClick = { viewModel.openEditDialog(category) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (state.isDialogVisible) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissDialog() },
            title = {
                Text(if (state.editingCategory == null) "Nova Categoria" else "Editar Categoria")
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (state.dialogError != null) {
                        Text(
                            text = state.dialogError!!,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    AppTextField(
                        value = state.dialogName,
                        onValueChange = { viewModel.onDialogNameChanged(it) },
                        label = "Nome da Categoria *"
                    )
                    AppTextField(
                        value = state.dialogDescription,
                        onValueChange = { viewModel.onDialogDescriptionChanged(it) },
                        label = "Descrição (Opcional)"
                    )
                }
            },
            confirmButton = {
                PrimaryButton(
                    text = if (state.isSubmitting) "A guardar..." else "Guardar",
                    onClick = { viewModel.saveCategory() },
                    enabled = !state.isSubmitting
                )
            },
            dismissButton = {
                SecondaryButton(
                    text = "Cancelar",
                    onClick = { viewModel.dismissDialog() }
                )
            }
        )
    }
}

@Composable
private fun CategoryCard(
    category: EquipmentCategory,
    isTechnician: Boolean,
    onEditClick: () -> Unit
) {
    AppCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = category.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                if (!category.description.isNullOrBlank()) {
                    Text(
                        text = category.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (isTechnician) {
                IconButton(onClick = onEditClick) {
                    Icon(Icons.Default.Edit, contentDescription = "Editar Categoria")
                }
            }
        }
    }
}
