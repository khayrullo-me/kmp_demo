package uz.mrkhayrullo.demo.domain.models

import kotlin.math.roundToInt

data class Purchase(
    val id: String,
    val date: String,          // ISO-8601: "2024-05-20T14:30:00"
    val products: List<Product>,
    val status: PurchaseStatus = PurchaseStatus.COMPLETED
) {
    val totalAmount: Double get() = products.sumOf { it.totalPrice }

    /** 0.5% cashback for this purchase */
    val cashbackAmount: Double get() = (totalAmount * CASHBACK_RATE * 100).roundToInt() / 100.0

    companion object {
        const val CASHBACK_RATE = 0.005   // 0.5%
    }
}