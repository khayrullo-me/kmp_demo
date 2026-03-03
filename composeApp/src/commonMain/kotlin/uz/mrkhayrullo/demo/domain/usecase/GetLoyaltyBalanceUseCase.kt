
package uz.mrkhayrullo.demo.domain.usecase

import uz.mrkhayrullo.demo.domain.models.LoyaltyBalance
import uz.mrkhayrullo.demo.domain.repository.LoyaltyRepository
import uz.mrkhayrullo.demo.domain.repository.PurchaseRepository

/**
 * Calculates 0.5% cashback on all completed purchases and returns
 * the accumulated [uz.mrkhayrullo.demo.domain.models.LoyaltyBalance] for a given user.
 */
class GetLoyaltyBalanceUseCase(
    private val purchaseRepository: PurchaseRepository,
    private val loyaltyRepository: LoyaltyRepository
) {
    suspend operator fun invoke(userId: String): Result<LoyaltyBalance> = runCatching {
        loyaltyRepository.getLoyaltyBalance(userId)
    }
}
