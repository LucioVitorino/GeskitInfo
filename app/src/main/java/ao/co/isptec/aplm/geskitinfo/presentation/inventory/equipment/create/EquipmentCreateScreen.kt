package ao.co.isptec.aplm.geskitinfo.presentation.inventory.equipment.create

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ao.co.isptec.aplm.geskitinfo.core.ui.components.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EquipmentCreateScreen(
    viewModel: EquipmentCreateViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    onNavigateBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var categoryMenuExpanded by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Registar Novo Equipamento") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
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
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (state.error != null) {
                    FeedbackState(
                        title = "Erro",
                        message = state.error!!,
                        type = FeedbackType.ERROR
                    )
                }

                AppTextField(
                    value = state.name,
                    onValueChange = { viewModel.onNameChanged(it) },
                    label = "Nome do Equipamento *"
                )

                // Categoria Dropdown
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { categoryMenuExpanded = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(state.selectedCategory?.name ?: "Selecione a Categoria *")
                    }
                    DropdownMenu(
                        expanded = categoryMenuExpanded,
                        onDismissRequest = { categoryMenuExpanded = false }
                    ) {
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

                AppTextField(
                    value = state.brand,
                    onValueChange = { viewModel.onBrandChanged(it) },
                    label = "Marca (Opcional)"
                )

                AppTextField(
                    value = state.model,
                    onValueChange = { viewModel.onModelChanged(it) },
                    label = "Modelo (Opcional)"
                )

                AppTextField(
                    value = state.description,
                    onValueChange = { viewModel.onDescriptionChanged(it) },
                    label = "Descrição (Opcional)"
                )

                Spacer(modifier = Modifier.weight(1f))

                PrimaryButton(
                    text = if (state.isSubmitting) "A registar..." else "Registar Equipamento",
                    onClick = { viewModel.createEquipment { onNavigateBack() } },
                    enabled = !state.isSubmitting
                )
            }
        }
    }
}
