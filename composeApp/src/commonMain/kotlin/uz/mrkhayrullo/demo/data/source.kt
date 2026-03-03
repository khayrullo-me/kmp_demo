package uz.mrkhayrullo.demo.data

import uz.mrkhayrullo.demo.domain.models.Product
import uz.mrkhayrullo.demo.domain.models.Purchase
import uz.mrkhayrullo.demo.domain.models.PurchaseStatus
import uz.mrkhayrullo.demo.domain.models.User

// shared/src/commonMain/kotlin/com/loyalty/data/source/MockDataSource.kt


/**
 * Hardcoded mock data source simulating a backend API.
 * All data is deterministic and suitable for UI demos and testing.
 */
class MockDataSource {

    // ─── Users ───────────────────────────────────────────────────────────────

    private val users: List<MockUserData> = listOf(
        MockUserData(
            id = "user_001",
            fullName = "Alisher Nazarov",
            phoneNumber = "+998901234567",
            passwordHash = "pass123",   // In real app: bcrypt hash
            avatarUrl = "https://static.desygner.com/wp-content/uploads/sites/13/2022/05/04141642/Free-Stock-Photos-01.jpg"
        ),
        MockUserData(
            id = "user_002",
            fullName = "Malika Yusupova",
            phoneNumber = "+998907654321",
            passwordHash = "pass123",
            avatarUrl = "https://static.desygner.com/wp-content/uploads/sites/13/2022/05/04150103/Free-Stock-Photos-03-2048x1366.jpg"
        )
    )

    // ─── Purchases ────────────────────────────────────────────────────────────

    private val purchases: List<Purchase> = listOf(
        Purchase(
            id = "txn_001",
            date = "2024-05-20T14:30:00",
            products = listOf(
                Product("p01", "Samsung Galaxy A55", 1_299_000.0, 1),
                Product("p02", "Phone Case",               45_000.0, 2),
                Product("p03", "Screen Protector",         25_000.0, 1),
            ),
            status = PurchaseStatus.COMPLETED
        ),
        Purchase(
            id = "txn_002",
            date = "2024-05-15T09:15:00",
            products = listOf(
                Product("p04", "Xiaomi Redmi Buds 5",   189_000.0, 1),
                Product("p05", "USB-C Cable",             35_000.0, 3),
            ),
            status = PurchaseStatus.COMPLETED
        ),
        Purchase(
            id = "txn_003",
            date = "2024-05-10T18:45:00",
            products = listOf(
                Product("p06", "Logitech MX Master 3", 899_000.0, 1),
            ),
            status = PurchaseStatus.COMPLETED
        ),
        Purchase(
            id = "txn_004",
            date = "2024-04-28T11:00:00",
            products = listOf(
                Product("p07", "Mechanical Keyboard",  450_000.0, 1),
                Product("p08", "Wrist Rest",            85_000.0, 1),
            ),
            status = PurchaseStatus.COMPLETED
        ),
        Purchase(
            id = "txn_005",
            date = "2024-04-10T16:20:00",
            products = listOf(
                Product("p09", "HDMI Cable 2m",          55_000.0, 2),
                Product("p10", "USB Hub 4-port",         120_000.0, 1),
                Product("p11", "Laptop Stand",           175_000.0, 1),
            ),
            status = PurchaseStatus.PENDING
        ),
        Purchase(
            id = "txn_006",
            date = "2024-03-22T13:00:00",
            products = listOf(
                Product("p12", "Wireless Charger",       159_000.0, 1),
            ),
            status = PurchaseStatus.REFUNDED
        )
    )

    // ─── Purchases per user (simulating user-scoped data) ─────────────────────

    private val userPurchaseMap: Map<String, List<String>> = mapOf(
        "user_001" to listOf("txn_001", "txn_002", "txn_003", "txn_004"),
        "user_002" to listOf("txn_003", "txn_005", "txn_006")
    )

    // ─── Public API ───────────────────────────────────────────────────────────

    fun findUserByPhone(phoneNumber: String): MockUserData? =
        users.firstOrNull { it.phoneNumber == phoneNumber }

    fun getUserById(userId: String): MockUserData? =
        users.firstOrNull { it.id == userId }

    fun getPurchasesByUserId(userId: String): List<Purchase> {
        val ids = userPurchaseMap[userId] ?: emptyList()
        return purchases.filter { it.id in ids }
    }

    fun getPurchaseById(purchaseId: String): Purchase? =
        purchases.firstOrNull { it.id == purchaseId }
}

// ─── Internal Mock DTO ────────────────────────────────────────────────────────

data class MockUserData(
    val id: String,
    val fullName: String,
    val phoneNumber: String,
    val passwordHash: String,
    val avatarUrl: String?
) {
    fun toDomain() = User(
        id = id,
        fullName = fullName,
        phoneNumber = phoneNumber,
        avatarUrl = avatarUrl
    )
}