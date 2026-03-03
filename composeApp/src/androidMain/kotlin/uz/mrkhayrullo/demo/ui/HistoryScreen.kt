// androidApp/src/main/java/uz/mrkhayrullo/demo/ui/history/HistoryScreen.kt
package uz.mrkhayrullo.demo.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.koin.compose.viewmodel.koinViewModel
import uz.mrkhayrullo.demo.domain.models.Purchase
import uz.mrkhayrullo.demo.domain.models.PurchaseStatus
import uz.mrkhayrullo.demo.presentation.history.viewModule.HistoryUiState
import uz.mrkhayrullo.demo.presentation.history.viewModule.HistoryViewModel
import java.text.NumberFormat
import java.util.Locale

// ── Formatter ─────────────────────────────────────────────────────────────────

private fun Double.fmt(): String {
    val nf = NumberFormat.getNumberInstance(Locale.US)
    nf.maximumFractionDigits = 0
    return nf.format(this)
}

// ── Screen ────────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    userId: String,
    viewModel: HistoryViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(userId) { viewModel.loadHistory(userId) }

    AnimatedContent(
        targetState = uiState.isLoading,
        label       = "history_loading",
        modifier    = Modifier.fillMaxSize()
    ) { isLoading ->
        if (isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            HistoryContent(
                uiState         = uiState,
                onSelectPurchase = { viewModel.selectPurchase(it.id) },
                onDismissDetail  = viewModel::dismissDetail
            )
        }
    }

    // Xato dialog
    uiState.errorMessage?.let { msg ->
        AlertDialog(
            onDismissRequest = viewModel::clearError,
            title   = { Text("Xato") },
            text    = { Text(msg) },
            confirmButton = {
                TextButton(onClick = viewModel::clearError) { Text("OK") }
            }
        )
    }
}

// ── Content ───────────────────────────────────────────────────────────────────

@Composable
private fun HistoryContent(
    uiState: HistoryUiState,
    onSelectPurchase: (Purchase) -> Unit,
    onDismissDetail: () -> Unit
) {
    if (uiState.isEmpty) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Xaridlar mavjud emas", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        return
    }

    Column(modifier = Modifier.fillMaxSize()) {

        // ── Umumiy ma'lumot ───────────────────────────────────────────────────
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                SummaryItem("Jami xarid", "${uiState.totalSpent.fmt()} UZS")
                SummaryItem("Cashback",   "${uiState.totalCashback.fmt()} UZS")
            }
        }

        // ── Xaridlar ro'yxati ─────────────────────────────────────────────────
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(
                items = uiState.purchases,
                key   = { it.id }
            ) { purchase ->
                PurchaseCard(
                    purchase = purchase,
                    onClick  = { onSelectPurchase(purchase) }
                )
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }

    // ── Detail bottom sheet ───────────────────────────────────────────────────
    uiState.selectedPurchase?.let { purchase ->
        PurchaseDetailSheet(
            purchase  = purchase,
            onDismiss = onDismissDetail
        )
    }
}

// ── Purchase Card ─────────────────────────────────────────────────────────────

@Composable
private fun PurchaseCard(purchase: Purchase, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape     = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text  = purchase.date.take(10),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                StatusChip(purchase.status)
            }

            Spacer(Modifier.height(8.dp))

            purchase.products.take(2).forEach { product ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text     = "• ${product.name}",
                        style    = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text       = product.totalPrice.fmt(),
                        style      = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            if (purchase.products.size > 2) {
                Text(
                    text  = "+${purchase.products.size - 2} ta mahsulot",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.outline
                )
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Jami", fontWeight = FontWeight.Bold)
                Text("${purchase.totalAmount.fmt()} UZS", fontWeight = FontWeight.Bold)
            }

            if (purchase.status == PurchaseStatus.COMPLETED) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text  = "Cashback (0.5%)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                    Text(
                        text       = "+${purchase.cashbackAmount.fmt()} UZS",
                        style      = MaterialTheme.typography.labelSmall,
                        color      = MaterialTheme.colorScheme.tertiary,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

// ── Detail Sheet ──────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PurchaseDetailSheet(purchase: Purchase, onDismiss: () -> Unit) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp)
        ) {
            Text("Chek", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("Buyurtma #${purchase.id}", style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(purchase.date, style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)

            Spacer(Modifier.height(16.dp))
            HorizontalDivider()
            Spacer(Modifier.height(8.dp))

            purchase.products.forEach { product ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(product.name, fontWeight = FontWeight.Medium)
                        Text(
                            text  = "${product.quantity} × ${product.priceUzs.fmt()} UZS",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text("${product.totalPrice.fmt()} UZS", fontWeight = FontWeight.Medium)
                }
            }

            Spacer(Modifier.height(8.dp))
            HorizontalDivider()
            Spacer(Modifier.height(8.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Jami", fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium)
                Text("${purchase.totalAmount.fmt()} UZS", fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Cashback (0.5%)", color = MaterialTheme.colorScheme.tertiary)
                Text("+${purchase.cashbackAmount.fmt()} UZS",
                    color = MaterialTheme.colorScheme.tertiary, fontWeight = FontWeight.Medium)
            }
        }
    }
}

// ── Yordamchi komponentlar ────────────────────────────────────────────────────

@Composable
private fun StatusChip(status: PurchaseStatus) {
    val (icon, color, label) = when (status) {
        PurchaseStatus.COMPLETED -> Triple(Icons.Default.CheckCircle,   MaterialTheme.colorScheme.tertiary,  "Bajarildi")
        PurchaseStatus.PENDING   -> Triple(Icons.Default.HourglassEmpty, MaterialTheme.colorScheme.secondary, "Kutilmoqda")
        PurchaseStatus.REFUNDED  -> Triple(Icons.Default.Refresh,        MaterialTheme.colorScheme.error,     "Qaytarildi")
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(4.dp))
        Text(label, color = color, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun SummaryItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
        Text(label, style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}