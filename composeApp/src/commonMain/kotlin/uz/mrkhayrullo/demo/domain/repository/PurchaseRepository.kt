package uz.mrkhayrullo.demo.domain.repository

import uz.mrkhayrullo.demo.domain.models.Purchase

interface PurchaseRepository {
    suspend fun getPurchaseHistory(userId: String): List<Purchase>
    suspend fun getPurchaseById(purchaseId: String): Purchase?
}