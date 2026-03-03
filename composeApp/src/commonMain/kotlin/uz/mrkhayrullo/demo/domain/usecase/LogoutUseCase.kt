package uz.mrkhayrullo.demo.domain.usecase

import uz.mrkhayrullo.demo.domain.repository.AuthRepository

class LogoutUseCase(private val authRepository: AuthRepository) {
    suspend operator fun invoke() = authRepository.logout()
}
