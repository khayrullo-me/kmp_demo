// shared/src/commonMain/kotlin/uz/mrkhayrullo/demo/presentation/auth/AuthViewModel.kt
package uz.mrkhayrullo.demo.presentation.auth.viewmodule

import androidx.lifecycle.ViewModel          // ✅ ViewModel extend qilish shart
import androidx.lifecycle.viewModelScope     // ✅ scope ni viewModelScope ga o'zgartirish
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import uz.mrkhayrullo.demo.bio.BiometricAuthenticator
import uz.mrkhayrullo.demo.domain.models.AuthResult
import uz.mrkhayrullo.demo.domain.models.BiometricResult
import uz.mrkhayrullo.demo.domain.models.LoginCredentials
import uz.mrkhayrullo.demo.domain.models.User
import uz.mrkhayrullo.demo.domain.usecase.LoginUseCase
import uz.mrkhayrullo.demo.domain.usecase.LogoutUseCase

// ── UI State ──────────────────────────────────────────────────────────────────

data class AuthUiState(
    val phoneNumber: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val isPasswordVisible: Boolean = false,
    val loggedInUser: User? = null,
    val errorMessage: String? = null,
    val isBiometricAvailable: Boolean = false
)

// ── ViewModel ─────────────────────────────────────────────────────────────────

class AuthViewModel(                         // ✅ ViewModel() extend qilindi
    private val loginUseCase: LoginUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val biometricAuthenticator: BiometricAuthenticator
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        _uiState.update {
            it.copy(isBiometricAvailable = biometricAuthenticator.isAvailable())
        }
    }

    fun onPhoneChanged(value: String) =
        _uiState.update { it.copy(phoneNumber = value, errorMessage = null) }

    fun onPasswordChanged(value: String) =
        _uiState.update { it.copy(password = value, errorMessage = null) }

    fun togglePasswordVisibility() =
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }

    fun login() {
        val state = _uiState.value
        viewModelScope.launch {              // ✅ viewModelScope ishlatildi
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = loginUseCase(
                LoginCredentials(
                    phoneNumber = state.phoneNumber,
                    password    = state.password
                )
            )
            when (result) {
                is AuthResult.Success ->
                    _uiState.update { it.copy(isLoading = false, loggedInUser = result.user) }
                is AuthResult.Error ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
            }
        }
    }

    fun loginWithBiometrics() {
        biometricAuthenticator.authenticate(
            title    = "Loyalty App",
            subtitle = "Biometrik orqali kiring"
        ) { result ->
            when (result) {
                is BiometricResult.Success ->
                    _uiState.update {
                        it.copy(
                            loggedInUser = User(
                                id          = "user_001",
                                fullName    = "Alisher Nazarov",
                                phoneNumber = "+998901234567"
                            )
                        )
                    }
                is BiometricResult.Error ->
                    _uiState.update { it.copy(errorMessage = result.message) }
                BiometricResult.Cancelled    -> Unit
                BiometricResult.NotAvailable ->
                    _uiState.update { it.copy(errorMessage = "Biometrik mavjud emas") }
            }
        }
    }

    fun logout() {
        viewModelScope.launch {             // ✅ viewModelScope
            logoutUseCase()
            _uiState.update {
                AuthUiState(isBiometricAvailable = biometricAuthenticator.isAvailable())
            }
        }
    }

    fun clearError() = _uiState.update { it.copy(errorMessage = null) }
}