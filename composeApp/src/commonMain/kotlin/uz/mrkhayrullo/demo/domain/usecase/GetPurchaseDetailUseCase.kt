package uz.mrkhayrullo.demo.domain.usecase

import uz.mrkhayrullo.demo.domain.models.Purchase
import uz.mrkhayrullo.demo.domain.repository.PurchaseRepository

class GetPurchaseDetailUseCase(private val purchaseRepository: PurchaseRepository) {

    suspend operator fun invoke(purchaseId: String): Result<Purchase> = runCatching {
        purchaseRepository.getPurchaseById(purchaseId)
            ?: error("Purchase not found: $purchaseId")
    }
}
