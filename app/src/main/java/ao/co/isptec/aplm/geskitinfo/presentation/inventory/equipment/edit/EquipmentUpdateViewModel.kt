package ao.co.isptec.aplm.geskitinfo.presentation.inventory.equipment.edit

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import ao.co.isptec.aplm.geskitinfo.data.remote.dto.EquipmentUpdateRequest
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

data class EquipmentUpdateUiState(
    val isLoading: Boolean = false,
    val categories: List<EquipmentCategory> = emptyList(),
    val code: String = "",
    val currentStatus: String = "",
    val name: String = "",
    val selectedCategory: EquipmentCategory? = null,
    val brand: String = "",
    val model: String = "",
    val description: String = "",
    val isSubmitting: Boolean = false,
    val error: String? = null,
    val isSuccess: Boolean = false
)

class EquipmentUpdateViewModel(
    application: Application,
    private val equipmentId: Int,
    private val equipmentRepository: EquipmentInventoryRepository = EquipmentInventoryRepositoryImpl(),
    private val categoryRepository: CategoryRepository = CategoryRepositoryImpl()
) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(EquipmentUpdateUiState())
    val uiState: StateFlow<EquipmentUpdateUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val catResult = categoryRepository.getCategories()
            val eqResult = equipmentRepository.getEquipmentById(equipmentId)

            val categories = catResult.getOrNull() ?: emptyList()
            val eq = eqResult.getOrNull()

            if (eq != null) {
                val matchedCategory = categories.find { it.id == eq.categoryId } ?: categories.find { it.name.equals(eq.type, ignoreCase = true) }
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        categories = categories,
                        code = eq.code,
                        currentStatus = eq.status,
                        name = eq.name,
                        selectedCategory = matchedCategory,
                        brand = eq.brand ?: "",
                        model = eq.model ?: "",
                        description = eq.description
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        categories = categories,
                        error = eqResult.exceptionOrNull()?.localizedMessage ?: "Erro ao carregar equipamento."
                    )
                }
            }
        }
    }

    fun onNameChanged(v: String) = _uiState.update { it.copy(name = v, error = null) }
    fun onCategorySelected(c: EquipmentCategory?) = _uiState.update { it.copy(selectedCategory = c, error = null) }
    fun onBrandChanged(v: String) = _uiState.update { it.copy(brand = v, error = null) }
    fun onModelChanged(v: String) = _uiState.update { it.copy(model = v, error = null) }
    fun onDescriptionChanged(v: String) = _uiState.update { it.copy(description = v, error = null) }

    fun updateEquipment(onSuccess: () -> Unit) {
        val state = _uiState.value
        val name = state.name.trim()
        val catId = state.selectedCategory?.id

        if (name.isBlank()) {
            _uiState.update { it.copy(error = "O nome do equipamento é obrigatório.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, error = null) }
            val request = EquipmentUpdateRequest(
                name = name,
                categoryId = catId,
                brand = state.brand.trim().ifBlank { null },
                model = state.model.trim().ifBlank { null },
                description = state.description.trim().ifBlank { null }
            )

            equipmentRepository.updateEquipment(equipmentId, request).fold(
                onSuccess = {
                    _uiState.update { it.copy(isSubmitting = false, isSuccess = true) }
                    onSuccess()
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isSubmitting = false, error = err.localizedMessage ?: "Erro ao atualizar equipamento.") }
                }
            )
        }
    }
}

class EquipmentUpdateViewModelFactory(
    private val application: Application,
    private val equipmentId: Int
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(EquipmentUpdateViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return EquipmentUpdateViewModel(application, equipmentId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
