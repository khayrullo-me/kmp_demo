package uz.mrkhayrullo.demo.domain.repository

import uz.mrkhayrullo.demo.domain.models.LoyaltyBalance

// domain/repository/LoyaltyRepository.kt


interface LoyaltyRepository {
    suspend fun getLoyaltyBalance(userId: String): LoyaltyBalance
}