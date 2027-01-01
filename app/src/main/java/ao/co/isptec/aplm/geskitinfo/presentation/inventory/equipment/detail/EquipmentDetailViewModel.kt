package ao.co.isptec.aplm.geskitinfo.presentation.inventory.equipment.detail

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import ao.co.isptec.aplm.geskitinfo.data.repository.EquipmentInventoryRepositoryImpl
import ao.co.isptec.aplm.geskitinfo.domain.model.Equipment
import ao.co.isptec.aplm.geskitinfo.domain.model.EquipmentPhoto
import ao.co.isptec.aplm.geskitinfo.domain.repository.EquipmentInventoryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EquipmentDetailUiState(
    val isLoading: Boolean = false,
    val equipment: Equipment? = null,
    val photos: List<EquipmentPhoto> = emptyList(),
    val error: String? = null,
    val successMessage: String? = null,
    val isStatusDialogVisible: Boolean = false,
    val isUploadingPhoto: Boolean = false,
    val photoError: String? = null
)

class EquipmentDetailViewModel(
    application: Application,
    private val equipmentId: Int,
    private val repository: EquipmentInventoryRepository = EquipmentInventoryRepositoryImpl()
) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(EquipmentDetailUiState())
    val uiState: StateFlow<EquipmentDetailUiState> = _uiState.asStateFlow()

    init {
        loadEquipmentDetails()
    }

    fun loadEquipmentDetails() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val result = repository.getEquipmentById(equipmentId)
            result.fold(
                onSuccess = { eq ->
                    _uiState.update { it.copy(isLoading = false, equipment = eq, photos = eq.photos) }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, error = err.localizedMessage ?: "Erro ao carregar detalhes.") }
                }
            )
        }
    }

    fun updateStatus(newStatus: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val result = repository.updateEquipmentStatus(equipmentId, newStatus)
            result.fold(
                onSuccess = { updated ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            equipment = updated,
                            isStatusDialogVisible = false,
                            successMessage = "Estado atualizado com sucesso para $newStatus"
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isStatusDialogVisible = false,
                            error = err.localizedMessage ?: "Erro ao alterar estado."
                        )
                    }
                }
            )
        }
    }

    fun uploadPhoto(uri: Uri, context: android.content.Context) {
        viewModelScope.launch {
            try {
                val contentResolver = context.contentResolver
                val mimeType = contentResolver.getType(uri) ?: "image/jpeg"
                if (mimeType !in listOf("image/jpeg", "image/png", "image/webp", "image/jpg")) {
                    _uiState.update { it.copy(photoError = "Formato não suportado. Utilize JPEG, PNG ou WebP.") }
                    return@launch
                }

                val inputStream = contentResolver.openInputStream(uri)
                val bytes = inputStream?.readBytes()
                inputStream?.close()

                if (bytes == null) {
                    _uiState.update { it.copy(photoError = "Não foi possível ler o ficheiro da imagem.") }
                    return@launch
                }

                if (bytes.size > 5 * 1024 * 1024) {
                    _uiState.update { it.copy(photoError = "O ficheiro excede o limite máximo de 5 MB.") }
                    return@launch
                }

                if (_uiState.value.photos.size >= 5) {
                    _uiState.update { it.copy(photoError = "Limite máximo de 5 fotografias atingido.") }
                    return@launch
                }

                val fileName = "photo_${System.currentTimeMillis()}.jpg"

                _uiState.update { it.copy(isUploadingPhoto = true, photoError = null) }
                val result = repository.uploadPhoto(equipmentId, bytes, fileName, mimeType)

                result.fold(
                    onSuccess = { newPhoto ->
                        _uiState.update {
                            it.copy(
                                isUploadingPhoto = false,
                                photos = it.photos + newPhoto,
                                successMessage = "Fotografia carregada com sucesso!"
                            )
                        }
                    },
                    onFailure = { err ->
                        val msg = if (err.message?.contains("409") == true || err.message?.contains("limit") == true) {
                            "Limite máximo de 5 fotografias atingido (HTTP 409)."
                        } else {
                            err.localizedMessage ?: "Erro no upload da fotografia."
                        }
                        _uiState.update { it.copy(isUploadingPhoto = false, photoError = msg) }
                    }
                )
            } catch (e: Exception) {
                _uiState.update { it.copy(isUploadingPhoto = false, photoError = "Erro ao processar imagem: ${e.localizedMessage}") }
            }
        }
    }

    fun deletePhoto(photoId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isUploadingPhoto = true, photoError = null) }
            val result = repository.deletePhoto(equipmentId, photoId)
            result.fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isUploadingPhoto = false,
                            photos = it.photos.filter { p -> p.id != photoId },
                            successMessage = "Fotografia eliminada com sucesso!"
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isUploadingPhoto = false, photoError = err.localizedMessage ?: "Erro ao eliminar fotografia.") }
                }
            )
        }
    }

    fun setStatusDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(isStatusDialogVisible = visible) }
    }

    fun clearMessages() {
        _uiState.update { it.copy(error = null, successMessage = null, photoError = null) }
    }
}

class EquipmentDetailViewModelFactory(
    private val application: Application,
    private val equipmentId: Int
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(EquipmentDetailViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return EquipmentDetailViewModel(application, equipmentId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
