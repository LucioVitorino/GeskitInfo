package ao.co.isptec.aplm.geskitinfo.presentation.inventory.equipment

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Category
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ao.co.isptec.aplm.geskitinfo.core.ui.components.*
import ao.co.isptec.aplm.geskitinfo.domain.model.Equipment
import ao.co.isptec.aplm.geskitinfo.domain.model.UserRole

val ALLOWED_STATUSES = listOf("DISPONIVEL", "EMPRESTADO", "EM_MANUTENCAO", "INDISPONIVEL", "INACTIVO")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EquipmentInventoryScreen(
    userRole: UserRole,
    viewModel: EquipmentInventoryViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    onNavigateBack: () -> Unit,
    onNavigateToCategories: () -> Unit,
    onNavigateToCreateEquipment: () -> Unit,
    onEquipmentClick: (Equipment) -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val isTechnician = userRole == UserRole.TECHNICIAN

    var statusMenuExpanded by remember { mutableStateOf(false) }
    var categoryMenuExpanded by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Inventário de Equipamentos") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                },
                actions = {
                    if (isTechnician) {
                        IconButton(onClick = onNavigateToCategories) {
                            Icon(Icons.Default.Category, contentDescription = "Gerir Categorias")
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            if (isTechnician) {
                FloatingActionButton(onClick = onNavigateToCreateEquipment) {
                    Icon(Icons.Default.Add, contentDescription = "Registar Equipamento")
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
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Barra de Pesquisa
                AppTextField(
                    value = state.searchQuery,
                    onValueChange = { viewModel.onSearchQueryChanged(it) },
                    label = "Pesquisar por nome ou código..."
                )

                // Filtros (Categoria e Estado)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Filtro de Categoria
                    Box(modifier = Modifier.weight(1f)) {
                        OutlinedButton(
                            onClick = { categoryMenuExpanded = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(state.selectedCategory?.name ?: "Todas Categorias")
                        }
                        DropdownMenu(
                            expanded = categoryMenuExpanded,
                            onDismissRequest = { categoryMenuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Todas Categorias") },
                                onClick = {
                                    viewModel.onCategorySelected(null)
                                    categoryMenuExpanded = false
                                }
                            )
                            state.categories.forEach { category ->
                                DropdownMenuItem(
                                    text = { Text(category.name) },
                                    onClick = {
                                        viewModel.onCategorySelected(category)
                                        categoryMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Filtro de Estado
                    Box(modifier = Modifier.weight(1f)) {
                        OutlinedButton(
                            onClick = { statusMenuExpanded = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(state.selectedStatus ?: "Todos Estados")
                        }
                        DropdownMenu(
                            expanded = statusMenuExpanded,
                            onDismissRequest = { statusMenuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Todos Estados") },
                                onClick = {
                                    viewModel.onStatusSelected(null)
                                    statusMenuExpanded = false
                                }
                            )
                            ALLOWED_STATUSES.forEach { status ->
                                DropdownMenuItem(
                                    text = { Text(status) },
                                    onClick = {
                                        viewModel.onStatusSelected(status)
                                        statusMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                if (state.error != null) {
                    FeedbackState(
                        title = "Erro",
                        message = state.error!!,
                        type = FeedbackType.ERROR
                    )
                }

                if (state.isLoading) {
                    LoadingState(message = "A carregar inventário...")
                } else if (state.equipments.isEmpty()) {
                    EmptyState(
                        title = "Nenhum equipamento encontrado",
                        description = "Tente ajustar os filtros ou a pesquisa."
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(state.equipments) { equipment ->
                            EquipmentItemCard(
                                equipment = equipment,
                                onClick = { onEquipmentClick(equipment) }
                            )
                        }
                    }

                    // Paginação
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SecondaryButton(
                            text = "Anterior",
                            onClick = { viewModel.previousPage() },
                            enabled = state.currentPage > 1
                        )

                        Text(
                            text = "Página ${state.currentPage} de ${state.lastPage}",
                            style = MaterialTheme.typography.bodyMedium
                        )

                        SecondaryButton(
                            text = "Seguinte",
                            onClick = { viewModel.nextPage() },
                            enabled = state.currentPage < state.lastPage
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EquipmentItemCard(
    equipment: Equipment,
    onClick: () -> Unit
) {
    AppCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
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
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = equipment.code,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "• ${equipment.type}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    text = equipment.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                if (!equipment.brand.isNullOrBlank() || !equipment.model.isNullOrBlank()) {
                    Text(
                        text = listOfNotNull(equipment.brand, equipment.model).joinToString(" "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            StatusBadge(
                status = equipment.status
            )
        }
    }
}
