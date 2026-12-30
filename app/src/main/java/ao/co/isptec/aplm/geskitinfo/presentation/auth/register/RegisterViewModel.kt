package ao.co.isptec.aplm.geskitinfo.presentation.auth.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ao.co.isptec.aplm.geskitinfo.data.repository.AuthRepositoryImpl
import ao.co.isptec.aplm.geskitinfo.data.repository.DepartmentRepositoryImpl
import ao.co.isptec.aplm.geskitinfo.domain.model.Department
import ao.co.isptec.aplm.geskitinfo.domain.repository.AuthRepository
import ao.co.isptec.aplm.geskitinfo.domain.repository.DepartmentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RegisterUiState(
    val fullName: String = "",
    val email: String = "",
    val selectedDepartment: Department? = null,
    val password: String = "",
    val confirmPassword: String = "",
    val departments: List<Department> = emptyList(),
    val isLoadingDepartments: Boolean = false,
    val departmentsError: String? = null,
    val isLoadingRegister: Boolean = false,
    val registerError: String? = null,
    val registerSuccess: Boolean = false,
    val attemptedRegistration: Boolean = false
)

class RegisterViewModel(
    private val authRepository: AuthRepository = AuthRepositoryImpl(),
    private val departmentRepository: DepartmentRepository = DepartmentRepositoryImpl()
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    init {
        loadDepartments()
    }

    fun loadDepartments() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingDepartments = true, departmentsError = null) }
            val result = departmentRepository.getDepartments()
            result.fold(
                onSuccess = { list ->
                    _uiState.update { state ->
                        val defaultDept = state.selectedDepartment ?: list.firstOrNull()
                        state.copy(
                            departments = list,
                            selectedDepartment = defaultDept,
                            isLoadingDepartments = false
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoadingDepartments = false,
                            departmentsError = error.localizedMessage ?: "Não foi possível carregar os departamentos."
                        )
                    }
                }
            )
        }
    }

    fun onFullNameChanged(fullName: String) {
        _uiState.update { it.copy(fullName = fullName, registerError = null) }
    }

    fun onEmailChanged(email: String) {
        _uiState.update { it.copy(email = email, registerError = null) }
    }

    fun onDepartmentSelected(department: Department) {
        _uiState.update { it.copy(selectedDepartment = department, registerError = null) }
    }

    fun onPasswordChanged(password: String) {
        _uiState.update { it.copy(password = password, registerError = null) }
    }

    fun onConfirmPasswordChanged(confirmPassword: String) {
        _uiState.update { it.copy(confirmPassword = confirmPassword, registerError = null) }
    }

    fun register(onSuccess: () -> Unit) {
        val state = _uiState.value
        if (state.isLoadingRegister) return

        _uiState.update { it.copy(attemptedRegistration = true) }

        if (state.fullName.trim().isBlank()) {
            _uiState.update { it.copy(registerError = "Introduza o seu nome completo.") }
            return
        }

        val validEmail = Regex(
            "^[A-Za-z0-9._%+-]+@isptec\\.co\\.ao$",
            RegexOption.IGNORE_CASE
        ).matches(state.email.trim())

        if (!validEmail) {
            _uiState.update { it.copy(registerError = "Introduza um email institucional válido (@isptec.co.ao).") }
            return
        }

        if (state.password.length < 8) {
            _uiState.update { it.copy(registerError = "A palavra-passe deve ter pelo menos 8 caracteres.") }
            return
        }

        if (state.confirmPassword != state.password) {
            _uiState.update { it.copy(registerError = "As palavras-passe não coincidem.") }
            return
        }

        if (state.selectedDepartment == null) {
            _uiState.update { it.copy(registerError = "Selecione um departamento válido.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingRegister = true, registerError = null) }

            val result = authRepository.register(
                fullName = state.fullName.trim(),
                email = state.email.trim(),
                departmentId = state.selectedDepartment.id,
                password = state.password
            )

            result.fold(
                onSuccess = { _ ->
                    _uiState.update { it.copy(isLoadingRegister = false, registerSuccess = true) }
                    onSuccess()
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoadingRegister = false,
                            registerError = error.localizedMessage ?: "Erro ao efetuar o registo."
                        )
                    }
                }
            )
        }
    }
}
