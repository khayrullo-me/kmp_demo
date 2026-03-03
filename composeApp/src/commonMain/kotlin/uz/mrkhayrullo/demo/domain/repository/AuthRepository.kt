package uz.mrkhayrullo.demo.domain.repository

import uz.mrkhayrullo.demo.domain.models.AuthResult
import uz.mrkhayrullo.demo.domain.models.LoginCredentials
import uz.mrkhayrullo.demo.domain.models.User


interface AuthRepository {
    suspend fun login(credentials: LoginCredentials): AuthResult
    suspend fun getCurrentUser(): User?
    suspend fun saveSession(user: User)
    suspend fun logout()
}