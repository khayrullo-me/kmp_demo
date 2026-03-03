package uz.mrkhayrullo.demo.data.repository
// data/repository/AuthRepositoryImpl.kt

import kotlinx.coroutines.delay
import uz.mrkhayrullo.demo.data.MockDataSource
import uz.mrkhayrullo.demo.domain.models.AuthResult
import uz.mrkhayrullo.demo.domain.models.LoginCredentials
import uz.mrkhayrullo.demo.domain.models.User
import uz.mrkhayrullo.demo.domain.repository.AuthRepository

class AuthRepositoryImpl(
    private val dataSource: MockDataSource
) : AuthRepository {

    // Xotirada session saqlash (real app → EncryptedSharedPreferences)
    private var currentSession: User? = null

    override suspend fun login(credentials: LoginCredentials): AuthResult {
        delay(800) // tarmoq kechikishini simulatsiya qilish

        val mockUser = dataSource.findUserByPhone(credentials.phoneNumber)
            ?: return AuthResult.Error("Bu telefon raqam topilmadi")

        if (mockUser.passwordHash != credentials.password) {
            return AuthResult.Error("Parol noto'g'ri")
        }

        val user = mockUser.toDomain()
        currentSession = user
        return AuthResult.Success(user)
    }

    override suspend fun getCurrentUser(): User? = currentSession

    override suspend fun saveSession(user: User) {
        currentSession = user
    }

    override suspend fun logout() {
        currentSession = null
    }
}