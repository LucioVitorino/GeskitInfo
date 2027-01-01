package ao.co.isptec.aplm.geskitinfo.presentation.auth.login

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import ao.co.isptec.aplm.geskitinfo.data.local.TokenManager
import ao.co.isptec.aplm.geskitinfo.data.repository.AuthRepositoryImpl
import ao.co.isptec.aplm.geskitinfo.domain.model.UserSession
import ao.co.isptec.aplm.geskitinfo.domain.repository.AuthRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val email: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val attemptedLogin: Boolean = false
)

class LoginViewModel @JvmOverloads constructor(
    application: Application,
    private val tokenManager: TokenManager = TokenManager(application),
    private val authRepository: AuthRepository = AuthRepositoryImpl(tokenManager = tokenManager)
) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChanged(email: String) {
        _uiState.update { it.copy(email = email, error = null) }
    }

    fun login(password: String, onLoginSuccess: (UserSession) -> Unit) {
        val state = _uiState.value
        if (state.isLoading) return

        _uiState.update { it.copy(attemptedLogin = true) }

        val email = state.email.trim()
        val validEmail = Regex(
            "^[A-Za-z0-9._%+-]+@isptec\\.co\\.ao$",
            RegexOption.IGNORE_CASE
        ).matches(email)

        if (!validEmail) {
            _uiState.update { it.copy(error = "Introduza um email institucional válido.") }
            return
        }

        if (password.isBlank()) {
            _uiState.update { it.copy(error = "A palavra-passe é obrigatória.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            try {
                // Obter device_id através da instância partilhada de TokenManager
                val deviceId = tokenManager.getDeviceId()

                val result = authRepository.login(
                    email = email,
                    password = password,
                    deviceId = deviceId
                )

                result.fold(
                    onSuccess = { authResult ->
                        _uiState.update { it.copy(isLoading = false, error = null) }
                        onLoginSuccess(authResult.session)
                    },
                    onFailure = { error ->
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                error = error.localizedMessage ?: "Falha ao efetuar o login."
                            )
                        }
                    }
                )
            } catch (e: CancellationException) {
                _uiState.update { it.copy(isLoading = false) }
                throw e
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = "Ocorreu um erro inesperado durante o login."
                    )
                }
            }
        }
    }
}
