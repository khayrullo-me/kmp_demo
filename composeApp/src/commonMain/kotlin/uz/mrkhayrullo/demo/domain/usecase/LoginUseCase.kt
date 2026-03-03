package uz.mrkhayrullo.demo.domain.usecase

import uz.mrkhayrullo.demo.domain.models.AuthResult
import uz.mrkhayrullo.demo.domain.models.LoginCredentials
import uz.mrkhayrullo.demo.domain.repository.AuthRepository

class LoginUseCase(private val authRepository: AuthRepository) {

    suspend operator fun invoke(credentials: LoginCredentials): AuthResult {
        if (credentials.phoneNumber.isBlank() || credentials.password.isBlank()) {
            return AuthResult.Error("Phone number and password cannot be empty")
        }
        if (!isValidPhoneNumber(credentials.phoneNumber)) {
            return AuthResult.Error("Invalid phone number format. Use: +998XXXXXXXXX")
        }
        if (credentials.password.length < 6) {
            return AuthResult.Error("Password must be at least 6 characters")
        }
        return authRepository.login(credentials)
    }

    private fun isValidPhoneNumber(phone: String): Boolean =
        phone.matches(Regex("^\\+998[0-9]{9}$"))
}