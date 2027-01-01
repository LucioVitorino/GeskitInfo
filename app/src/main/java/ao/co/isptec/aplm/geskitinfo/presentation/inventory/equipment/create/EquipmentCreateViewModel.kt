package ao.co.isptec.aplm.geskitinfo.presentation.inventory.equipment.create

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import ao.co.isptec.aplm.geskitinfo.data.remote.dto.EquipmentCreateRequest
import ao.co.isptec.aplm.geskitinfo.data.repository.CategoryRepositoryImpl
import ao.co.isptec.aplm.geskitinfo.data.repository.EquipmentInventoryRepositoryImpl
import ao.co.isptec.aplm.geskitinfo.domain.model.EquipmentCategory
import ao.co.isptec.aplm.geskitinfo.domain.repository.CategoryRepository
import ao.co.isptec.aplm.geskitinfo.domain.repository.EquipmentInventoryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EquipmentCreateUiState(
    val isLoadingCategories: Boolean = false,
    val categories: List<EquipmentCategory> = emptyList(),
    val name: String = "",
    val selectedCategory: EquipmentCategory? = null,
    val brand: String = "",
    val model: String = "",
    val description: String = "",
    val isSubmitting: Boolean = false,
    val error: String? = null,
    val isSuccess: Boolean = false
)

class EquipmentCreateViewModel @JvmOverloads constructor(
    application: Application,
    private val equipmentRepository: EquipmentInventoryRepository = EquipmentInventoryRepositoryImpl(),
    private val categoryRepository: CategoryRepository = CategoryRepositoryImpl()
) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(EquipmentCreateUiState())
    val uiState: StateFlow<EquipmentCreateUiState> = _uiState.asStateFlow()

    init {
        loadCategories()
    }

    fun loadCategories() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingCategories = true) }
            categoryRepository.getCategories().fold(
                onSuccess = { list ->
                    _uiState.update { it.copy(isLoadingCategories = false, categories = list) }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoadingCategories = false, error = err.localizedMessage ?: "Erro ao carregar categorias.") }
                }
            )
        }
    }

    fun onNameChanged(v: String) = _uiState.update { it.copy(name = v, error = null) }
    fun onCategorySelected(c: EquipmentCategory?) = _uiState.update { it.copy(selectedCategory = c, error = null) }
    fun onBrandChanged(v: String) = _uiState.update { it.copy(brand = v, error = null) }
    fun onModelChanged(v: String) = _uiState.update { it.copy(model = v, error = null) }
    fun onDescriptionChanged(v: String) = _uiState.update { it.copy(description = v, error = null) }

    fun createEquipment(onSuccess: () -> Unit) {
        val state = _uiState.value
        val name = state.name.trim()
        val catId = state.selectedCategory?.id

        if (name.isBlank()) {
            _uiState.update { it.copy(error = "O nome do equipamento é obrigatório.") }
            return
        }
        if (catId == null || catId <= 0) {
            _uiState.update { it.copy(error = "Selecione uma categoria válida.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, error = null) }
            val request = EquipmentCreateRequest(
                name = name,
                categoryId = catId,
                brand = state.brand.trim().ifBlank { null },
                model = state.model.trim().ifBlank { null },
                description = state.description.trim().ifBlank { null }
            )

            equipmentRepository.createEquipment(request).fold(
                onSuccess = {
                    _uiState.update { it.copy(isSubmitting = false, isSuccess = true) }
                    onSuccess()
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isSubmitting = false, error = err.localizedMessage ?: "Erro ao registar equipamento.") }
                }
            )
        }
    }

    fun clearError() = _uiState.update { it.copy(error = null) }
}
