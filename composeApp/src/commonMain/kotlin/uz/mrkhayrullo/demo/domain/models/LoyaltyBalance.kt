package uz.mrkhayrullo.demo.domain.models

import kotlin.math.roundToLong

data class LoyaltyBalance(
    val totalCashback: Double,
    val currency: String = "UZS",
    val tier: LoyaltyTier
) {
    val formatted: String get() = "${totalCashback.formatAmount()} $currency"
}

fun Double.formatAmount(): String {
    val long = this.roundToLong()
    val str = long.toString()

    val result = StringBuilder()
    str.forEachIndexed { index, char ->
        val reverseIndex = str.length - 1 - index
        result.append(char)
        if (reverseIndex > 0 && reverseIndex % 3 == 0) {
            result.append(',')
        }
    }
    return result.toString()
}