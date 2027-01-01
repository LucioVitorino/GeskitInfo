package ao.co.isptec.aplm.geskitinfo.presentation.account

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import ao.co.isptec.aplm.geskitinfo.data.local.TokenManager
import ao.co.isptec.aplm.geskitinfo.data.repository.AuthRepositoryImpl
import ao.co.isptec.aplm.geskitinfo.domain.model.User
import ao.co.isptec.aplm.geskitinfo.domain.repository.AuthRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AccountUiState(
    val isLoading: Boolean = false,
    val isLoadingProfile: Boolean = false,
    val user: User? = null,
    val error: String? = null,
    val profileError: String? = null,
    val isEditing: Boolean = false,
    val editFullName: String = "",
    val editError: String? = null,
    val editInfoMessage: String? = null
)

class AccountViewModel @JvmOverloads constructor(
    application: Application,
    val tokenManager: TokenManager = TokenManager(application),
    val authRepository: AuthRepository = AuthRepositoryImpl(tokenManager = tokenManager)
) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(AccountUiState())
    val uiState: StateFlow<AccountUiState> = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    fun loadProfile() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingProfile = true, profileError = null) }
            val result = authRepository.me()
            result.fold(
                onSuccess = { user ->
                    _uiState.update {
                        it.copy(
                            isLoadingProfile = false,
                            user = user,
                            editFullName = user.fullName
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoadingProfile = false,
                            profileError = error.localizedMessage ?: "Não foi possível carregar o perfil."
                        )
                    }
                }
            )
        }
    }

    fun setEditing(editing: Boolean) {
        _uiState.update { 
            it.copy(
                isEditing = editing, 
                editError = null, 
                editInfoMessage = if (editing) "Nota: A actualização de dados requer suporte dedicado no Backend (Fase E)." else null 
            ) 
        }
    }

    fun onEditFullNameChanged(name: String) {
        _uiState.update { it.copy(editFullName = name, editError = null) }
    }

    fun saveProfile() {
        val state = _uiState.value
        if (state.editFullName.trim().isBlank()) {
            _uiState.update { it.copy(editError = "O nome completo não pode estar vazio.") }
            return
        }
        _uiState.update { 
            it.copy(
                editError = "A auto-actualização de perfil ainda não é suportada pelo Backend atual."
            ) 
        }
    }

    fun logout(onLogoutSuccess: () -> Unit) {
        val state = _uiState.value
        if (state.isLoading) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val result = authRepository.logout()
                result.fold(
                    onSuccess = {
                        _uiState.update { it.copy(isLoading = false, error = null) }
                        onLogoutSuccess()
                    },
                    onFailure = { error ->
                        _uiState.update { it.copy(isLoading = false, error = error.localizedMessage) }
                        onLogoutSuccess()
                    }
                )
            } catch (e: CancellationException) {
                _uiState.update { it.copy(isLoading = false) }
                throw e
            } catch (_: Exception) {
                _uiState.update { it.copy(isLoading = false) }
                onLogoutSuccess()
            }
        }
    }
}
