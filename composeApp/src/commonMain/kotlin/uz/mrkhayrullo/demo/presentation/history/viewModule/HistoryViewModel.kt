// shared/src/commonMain/kotlin/uz/mrkhayrullo/demo/presentation/history/HistoryViewModel.kt
package uz.mrkhayrullo.demo.presentation.history.viewModule


import androidx.lifecycle.ViewModel          // ✅ ViewModel extend qilish shart
import androidx.lifecycle.viewModelScope     // ✅ scope ni viewModelScope ga o'zgartirish
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import uz.mrkhayrullo.demo.domain.models.Purchase
import uz.mrkhayrullo.demo.domain.usecase.GetPurchaseDetailUseCase
import uz.mrkhayrullo.demo.domain.usecase.GetPurchaseHistoryUseCase

// ══════════════════════════════════════════════════════════════════════════════
// UI STATE
// ══════════════════════════════════════════════════════════════════════════════

data class HistoryUiState(
    val isLoading: Boolean = false,
    val purchases: List<Purchase> = emptyList(),
    val selectedPurchase: Purchase? = null,
    val errorMessage: String? = null
) {
    val isEmpty: Boolean get() = !isLoading && purchases.isEmpty()
    val totalSpent: Double get() = purchases.sumOf { it.totalAmount }
    val totalCashback: Double get() = purchases.sumOf { it.cashbackAmount }
}

// ══════════════════════════════════════════════════════════════════════════════
// VIEWMODEL
// ══════════════════════════════════════════════════════════════════════════════

class HistoryViewModel(
    private val getHistoryUseCase: GetPurchaseHistoryUseCase,
    private val getDetailUseCase: GetPurchaseDetailUseCase
) : ViewModel() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

    fun loadHistory(userId: String) {
        scope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            getHistoryUseCase(userId)
                .onSuccess { list ->
                    _uiState.update { it.copy(isLoading = false, purchases = list) }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    fun selectPurchase(purchaseId: String) {
        scope.launch {
            getDetailUseCase(purchaseId)
                .onSuccess { purchase ->
                    _uiState.update { it.copy(selectedPurchase = purchase) }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(errorMessage = err.message) }
                }
        }
    }

    fun dismissDetail() = _uiState.update { it.copy(selectedPurchase = null) }
    fun clearError()    = _uiState.update { it.copy(errorMessage = null) }
}