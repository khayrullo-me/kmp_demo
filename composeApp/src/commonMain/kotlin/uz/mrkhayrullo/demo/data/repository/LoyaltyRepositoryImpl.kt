package uz.mrkhayrullo.demo.data.repository

// data/repository/LoyaltyRepositoryImpl.kt

import kotlinx.coroutines.delay
import uz.mrkhayrullo.demo.data.MockDataSource
import uz.mrkhayrullo.demo.domain.models.LoyaltyBalance
import uz.mrkhayrullo.demo.domain.models.LoyaltyTier
import uz.mrkhayrullo.demo.domain.models.PurchaseStatus
import uz.mrkhayrullo.demo.domain.repository.LoyaltyRepository

class LoyaltyRepositoryImpl(
    private val dataSource: MockDataSource
) : LoyaltyRepository {

    override suspend fun getLoyaltyBalance(userId: String): LoyaltyBalance {
        delay(400)

        val purchases = dataSource.getPurchasesByUserId(userId)

        // Faqat COMPLETED statusdagi xaridlardan 0.5% cashback hisoblanadi
        val totalCashback = purchases
            .filter { it.status == PurchaseStatus.COMPLETED }
            .sumOf { it.cashbackAmount }

        return LoyaltyBalance(
            totalCashback = totalCashback,
            currency = "UZS",
            tier = LoyaltyTier.fromBalance(totalCashback)
        )
    }
}