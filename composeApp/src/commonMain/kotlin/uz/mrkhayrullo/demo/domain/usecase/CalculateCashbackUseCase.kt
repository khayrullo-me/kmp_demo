package uz.mrkhayrullo.demo.domain.usecase

import uz.mrkhayrullo.demo.domain.models.Purchase
import uz.mrkhayrullo.demo.domain.models.PurchaseStatus

class CalculateCashbackUseCase {
    /**
     * Calculates 0.5% cashback for a list of purchases.
     * Only COMPLETED purchases are eligible.
     */
    operator fun invoke(purchases: List<Purchase>): Double {
        return purchases
            .filter { it.status == PurchaseStatus.COMPLETED }
            .sumOf { it.cashbackAmount }
    }
}