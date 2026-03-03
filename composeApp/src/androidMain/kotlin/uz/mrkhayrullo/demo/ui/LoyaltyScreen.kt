// androidApp/src/main/java/uz/mrkhayrullo/demo/ui/loyalty/LoyaltyScreen.kt
package uz.mrkhayrullo.demo.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.koin.compose.viewmodel.koinViewModel
import uz.mrkhayrullo.demo.domain.models.LoyaltyTier
import uz.mrkhayrullo.demo.presentation.loyalty.viewModule.CashbackEntry
import uz.mrkhayrullo.demo.presentation.loyalty.viewModule.LoyaltyViewModel
import java.text.NumberFormat
import java.util.Locale

// ── Formatter ─────────────────────────────────────────────────────────────────

private fun Double.fmt(): String {
    val nf = NumberFormat.getNumberInstance(Locale.US)
    nf.maximumFractionDigits = 0
    return nf.format(this)
}

// ── Screen ────────────────────────────────────────────────────────────────────

@Composable
fun LoyaltyScreen(
    userId: String,
    viewModel: LoyaltyViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(userId) { viewModel.loadLoyaltyData(userId) }

    if (uiState.isLoading) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        // ── Balans kartasi ────────────────────────────────────────────────────
        uiState.balance?.let { balance ->
            item {
                BalanceCard(
                    balance  = balance.totalCashback,
                    currency = balance.currency,
                    tier     = balance.tier
                )
            }

            // Keyingi tier progress
            item {
                TierProgressCard(
                    currentBalance = balance.totalCashback,
                    currentTier    = balance.tier
                )
            }
        }

        // ── Cashback ma'lumoti ────────────────────────────────────────────────
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("💰", fontSize = 24.sp)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            "Har xariddan 0.5% cashback",
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            "Barcha bajarilgan buyurtmalardan",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // ── Cashback tarixi ───────────────────────────────────────────────────
        if (uiState.cashbackHistory.isNotEmpty()) {
            item {
                Text(
                    "Cashback tarixi",
                    style      = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            items(
                items = uiState.cashbackHistory,
                key   = { it.purchaseId }
            ) { entry ->
                CashbackEntryCard(entry)
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

// ── Balance Card ──────────────────────────────────────────────────────────────

@Composable
private fun BalanceCard(
    balance: Double,
    currency: String,
    tier: LoyaltyTier
) {
    val gradient = when (tier) {
        LoyaltyTier.BRONZE   -> Brush.linearGradient(listOf(Color(0xFFCD7F32), Color(0xFFA0522D)))
        LoyaltyTier.SILVER   -> Brush.linearGradient(listOf(Color(0xFFC0C0C0), Color(0xFF808080)))
        LoyaltyTier.GOLD     -> Brush.linearGradient(listOf(Color(0xFFFFD700), Color(0xFFFFA500)))
        LoyaltyTier.PLATINUM -> Brush.linearGradient(listOf(Color(0xFFE5E4E2), Color(0xFF737373)))
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(gradient)
            .padding(24.dp)
    ) {
        Column {
            Text(
                text  = "💎 ${tier.label} A'zo",
                color = Color.White.copy(alpha = 0.85f),
                style = MaterialTheme.typography.labelLarge
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text       = "${balance.fmt()} $currency",
                color      = Color.White,
                fontSize   = 32.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text  = "Jami cashback balansi",
                color = Color.White.copy(alpha = 0.75f),
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

// ── Tier Progress Card ────────────────────────────────────────────────────────

@Composable
private fun TierProgressCard(currentBalance: Double, currentTier: LoyaltyTier) {
    val nextTier = LoyaltyTier.entries
        .sortedBy { it.minBalance }
        .firstOrNull { it.minBalance > currentBalance }
        ?: return  // Platinum — eng yuqori daraja

    val progress = run {
        val current = currentBalance - currentTier.minBalance
        val range   = nextTier.minBalance - currentTier.minBalance
        (current / range).toFloat().coerceIn(0f, 1f)
    }
    val remaining = nextTier.minBalance - currentBalance

    Card(shape = RoundedCornerShape(12.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(currentTier.label, style = MaterialTheme.typography.labelMedium)
                Text(nextTier.label,    style = MaterialTheme.typography.labelMedium)
            }
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
                progress    = { progress },
                modifier    = Modifier.fillMaxWidth().clip(RoundedCornerShape(4.dp)),
                trackColor  = MaterialTheme.colorScheme.surfaceVariant
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text  = "${nextTier.label} ga ${remaining.fmt()} UZS qoldi",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// ── Cashback Entry Card ───────────────────────────────────────────────────────

@Composable
private fun CashbackEntryCard(entry: CashbackEntry) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape    = RoundedCornerShape(10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment     = Alignment.CenterVertically
        ) {
            Column {
                Text(entry.date.take(10), fontWeight = FontWeight.Medium)
                Text(
                    text  = "Xarid: ${entry.purchaseAmount.fmt()} UZS",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text       = "+${entry.cashbackEarned.fmt()} UZS",
                color      = MaterialTheme.colorScheme.tertiary,
                fontWeight = FontWeight.Bold
            )
        }
    }
}