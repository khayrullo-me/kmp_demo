package uz.mrkhayrullo.demo.data.repository

// data/repository/PurchaseRepositoryImpl.kt

import kotlinx.coroutines.delay
import uz.mrkhayrullo.demo.data.MockDataSource
import uz.mrkhayrullo.demo.domain.models.Purchase
import uz.mrkhayrullo.demo.domain.repository.PurchaseRepository

class PurchaseRepositoryImpl(
    private val dataSource: MockDataSource
) : PurchaseRepository {

    override suspend fun getPurchaseHistory(userId: String): List<Purchase> {
        delay(600)
        return dataSource.getPurchasesByUserId(userId)
            .sortedByDescending { it.date }
    }

    override suspend fun getPurchaseById(purchaseId: String): Purchase? {
        delay(300)
        return dataSource.getPurchaseById(purchaseId)
    }
}