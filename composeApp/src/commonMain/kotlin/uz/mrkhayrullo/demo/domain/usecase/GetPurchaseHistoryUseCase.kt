package uz.mrkhayrullo.demo.domain.usecase

import uz.mrkhayrullo.demo.domain.models.Purchase
import uz.mrkhayrullo.demo.domain.repository.PurchaseRepository

class GetPurchaseHistoryUseCase(private val purchaseRepository: PurchaseRepository) {

    suspend operator fun invoke(userId: String): Result<List<Purchase>> = runCatching {
        purchaseRepository.getPurchaseHistory(userId)
            .sortedByDescending { it.date }
    }
}