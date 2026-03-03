package uz.mrkhayrullo.demo.domain.usecase

import uz.mrkhayrullo.demo.domain.models.User
import uz.mrkhayrullo.demo.domain.repository.AuthRepository

class GetCurrentUserUseCase(private val authRepository: AuthRepository) {
    suspend operator fun invoke(): User? = authRepository.getCurrentUser()
}
