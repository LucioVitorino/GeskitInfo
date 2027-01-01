package ao.co.isptec.aplm.geskitinfo.presentation.inventory.equipment

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import ao.co.isptec.aplm.geskitinfo.data.repository.CategoryRepositoryImpl
import ao.co.isptec.aplm.geskitinfo.data.repository.EquipmentInventoryRepositoryImpl
import ao.co.isptec.aplm.geskitinfo.domain.model.Equipment
import ao.co.isptec.aplm.geskitinfo.domain.model.EquipmentCategory
import ao.co.isptec.aplm.geskitinfo.domain.repository.CategoryRepository
import ao.co.isptec.aplm.geskitinfo.domain.repository.EquipmentInventoryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EquipmentInventoryUiState(
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val equipments: List<Equipment> = emptyList(),
    val categories: List<EquipmentCategory> = emptyList(),
    val selectedCategory: EquipmentCategory? = null,
    val selectedStatus: String? = null,
    val searchQuery: String = "",
    val currentPage: Int = 1,
    val lastPage: Int = 1,
    val totalItems: Int = 0,
    val error: String? = null
)

class EquipmentInventoryViewModel @JvmOverloads constructor(
    application: Application,
    private val equipmentRepository: EquipmentInventoryRepository = EquipmentInventoryRepositoryImpl(),
    private val categoryRepository: CategoryRepository = CategoryRepositoryImpl()
) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(EquipmentInventoryUiState())
    val uiState: StateFlow<EquipmentInventoryUiState> = _uiState.asStateFlow()

    init {
        loadCategories()
        loadEquipments()
    }

    fun loadCategories() {
        viewModelScope.launch {
            categoryRepository.getCategories().onSuccess { list ->
                _uiState.update { it.copy(categories = list) }
            }
        }
    }

    fun loadEquipments(page: Int = 1) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = page == 1, isRefreshing = page > 1, error = null) }
            val state = _uiState.value
            val result = equipmentRepository.getEquipments(
                page = page,
                perPage = 15,
                categoryId = state.selectedCategory?.id,
                status = state.selectedStatus,
                search = state.searchQuery.trim().ifBlank { null }
            )

            result.fold(
                onSuccess = { paginated ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            equipments = paginated.data,
                            currentPage = paginated.meta.currentPage,
                            lastPage = paginated.meta.lastPage,
                            totalItems = paginated.meta.total
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            error = err.localizedMessage ?: "Erro ao carregar equipamentos."
                        )
                    }
                }
            )
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        loadEquipments(page = 1)
    }

    fun onCategorySelected(category: EquipmentCategory?) {
        _uiState.update { it.copy(selectedCategory = category) }
        loadEquipments(page = 1)
    }

    fun onStatusSelected(status: String?) {
        _uiState.update { it.copy(selectedStatus = status) }
        loadEquipments(page = 1)
    }

    fun nextPage() {
        val state = _uiState.value
        if (state.currentPage < state.lastPage) {
            loadEquipments(page = state.currentPage + 1)
        }
    }

    fun previousPage() {
        val state = _uiState.value
        if (state.currentPage > 1) {
            loadEquipments(page = state.currentPage - 1)
        }
    }

    fun refresh() {
        loadCategories()
        loadEquipments(page = 1)
    }
}
