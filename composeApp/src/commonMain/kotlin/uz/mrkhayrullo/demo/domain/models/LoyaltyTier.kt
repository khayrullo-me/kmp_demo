package uz.mrkhayrullo.demo.domain.models

enum class LoyaltyTier(val label: String, val minBalance: Double) {
    BRONZE("Bronze", 0.0),
    SILVER("Silver", 50_000.0),
    GOLD("Gold", 200_000.0),
    PLATINUM("Platinum", 500_000.0);

    companion object {
        fun fromBalance(balance: Double): LoyaltyTier =
            entries.sortedByDescending { it.minBalance }.first { balance >= it.minBalance }
    }
}