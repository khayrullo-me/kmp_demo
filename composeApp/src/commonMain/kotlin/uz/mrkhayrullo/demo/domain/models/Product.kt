package uz.mrkhayrullo.demo.domain.models

data class Product(
    val id: String,
    val name: String,
    val priceUzs: Double,     // Price in UZS (Uzbek Som)
    val quantity: Int = 1
) {
    val totalPrice: Double get() = priceUzs * quantity
}