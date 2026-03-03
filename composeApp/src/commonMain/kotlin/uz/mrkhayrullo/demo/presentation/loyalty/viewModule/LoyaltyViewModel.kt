// shared/src/commonMain/kotlin/uz/mrkhayrullo/demo/presentation/loyalty/LoyaltyViewModel.kt
package uz.mrkhayrullo.demo.presentation.loyalty.viewModule

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

import androidx.lifecycle.ViewModel          // ✅ ViewModel extend qilish shart
import androidx.lifecycle.viewModelScope     // ✅ scope ni viewModelScope ga o'zgartirish
import kotlinx.coroutines.launch
import uz.mrkhayrullo.demo.domain.models.LoyaltyBalance
import uz.mrkhayrullo.demo.domain.models.PurchaseStatus
import uz.mrkhayrullo.demo.domain.usecase.CalculateCashbackUseCase
import uz.mrkhayrullo.demo.domain.usecase.GetLoyaltyBalanceUseCase
import uz.mrkhayrullo.demo.domain.usecase.GetPurchaseHistoryUseCase

// ══════════════════════════════════════════════════════════════════════════════
// UI STATE
// ══════════════════════════════════════════════════════════════════════════════

data class CashbackEntry(
    val purchaseId: String,
    val date: String,
    val purchaseAmount: Double,
    val cashbackEarned: Double
)

data class LoyaltyUiState(
    val isLoading: Boolean = false,
    val balance: LoyaltyBalance? = null,
    val cashbackHistory: List<CashbackEntry> = emptyList(),
    val errorMessage: String? = null
)

// ══════════════════════════════════════════════════════════════════════════════
// VIEWMODEL
// ══════════════════════════════════════════════════════════════════════════════

class LoyaltyViewModel(
    private val getLoyaltyBalanceUseCase: GetLoyaltyBalanceUseCase,
    private val getPurchaseHistoryUseCase: GetPurchaseHistoryUseCase,
    private val calculateCashbackUseCase: CalculateCashbackUseCase
) : ViewModel(){
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    private val _uiState = MutableStateFlow(LoyaltyUiState())
    val uiState: StateFlow<LoyaltyUiState> = _uiState.asStateFlow()

    fun loadLoyaltyData(userId: String) {
        scope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val balanceResult = getLoyaltyBalanceUseCase(userId)
            val historyResult = getPurchaseHistoryUseCase(userId)

            if (balanceResult.isFailure) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = balanceResult.exceptionOrNull()?.message)
                }
                return@launch
            }

            val entries = historyResult.getOrElse { emptyList() }
                .filter { it.status == PurchaseStatus.COMPLETED }
                .map { purchase ->
                    CashbackEntry(
                        purchaseId    = purchase.id,
                        date          = purchase.date,
                        purchaseAmount = purchase.totalAmount,
                        cashbackEarned = purchase.cashbackAmount
                    )
                }

            _uiState.update {
                it.copy(
                    isLoading       = false,
                    balance         = balanceResult.getOrNull(),
                    cashbackHistory = entries
                )
            }
        }
    }

    fun clearError() = _uiState.update { it.copy(errorMessage = null) }
}