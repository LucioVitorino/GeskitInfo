package ao.co.isptec.aplm.geskitinfo.presentation.inventory.category

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import ao.co.isptec.aplm.geskitinfo.data.repository.CategoryRepositoryImpl
import ao.co.isptec.aplm.geskitinfo.domain.model.EquipmentCategory
import ao.co.isptec.aplm.geskitinfo.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CategoryUiState(
    val isLoading: Boolean = false,
    val categories: List<EquipmentCategory> = emptyList(),
    val error: String? = null,
    val successMessage: String? = null,
    val isDialogVisible: Boolean = false,
    val editingCategory: EquipmentCategory? = null,
    val dialogName: String = "",
    val dialogDescription: String = "",
    val dialogError: String? = null,
    val isSubmitting: Boolean = false
)

class CategoryViewModel @JvmOverloads constructor(
    application: Application,
    private val categoryRepository: CategoryRepository = CategoryRepositoryImpl()
) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(CategoryUiState())
    val uiState: StateFlow<CategoryUiState> = _uiState.asStateFlow()

    init {
        loadCategories()
    }

    fun loadCategories() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val result = categoryRepository.getCategories()
            result.fold(
                onSuccess = { list ->
                    _uiState.update { it.copy(isLoading = false, categories = list) }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, error = err.localizedMessage ?: "Erro ao carregar categorias.") }
                }
            )
        }
    }

    fun openCreateDialog() {
        _uiState.update {
            it.copy(
                isDialogVisible = true,
                editingCategory = null,
                dialogName = "",
                dialogDescription = "",
                dialogError = null
            )
        }
    }

    fun openEditDialog(category: EquipmentCategory) {
        _uiState.update {
            it.copy(
                isDialogVisible = true,
                editingCategory = category,
                dialogName = category.name,
                dialogDescription = category.description ?: "",
                dialogError = null
            )
        }
    }

    fun dismissDialog() {
        _uiState.update { it.copy(isDialogVisible = false, editingCategory = null, dialogError = null) }
    }

    fun onDialogNameChanged(name: String) {
        _uiState.update { it.copy(dialogName = name, dialogError = null) }
    }

    fun onDialogDescriptionChanged(desc: String) {
        _uiState.update { it.copy(dialogDescription = desc, dialogError = null) }
    }

    fun saveCategory() {
        val state = _uiState.value
        val name = state.dialogName.trim()
        if (name.isBlank()) {
            _uiState.update { it.copy(dialogError = "O nome da categoria é obrigatório.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, dialogError = null) }
            val editing = state.editingCategory
            val result = if (editing == null) {
                categoryRepository.createCategory(name, state.dialogDescription.trim().ifBlank { null })
            } else {
                categoryRepository.updateCategory(editing.id, name, state.dialogDescription.trim().ifBlank { null })
            }

            result.fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            isDialogVisible = false,
                            successMessage = if (editing == null) "Categoria criada com sucesso!" else "Categoria atualizada com sucesso!"
                        )
                    }
                    loadCategories()
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            dialogError = err.localizedMessage ?: "Erro ao guardar categoria."
                        )
                    }
                }
            )
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(error = null, successMessage = null) }
    }
}
