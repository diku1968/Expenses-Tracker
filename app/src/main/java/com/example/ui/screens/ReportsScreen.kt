package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.TransactionEntity
import com.example.ui.utils.CurrencyUtils
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ReportsScreen(
    transactions: List<TransactionEntity>,
    onExportCsv: () -> String
) {
    val context = LocalContext.current
    var selectedFilterTab by remember { mutableIntStateOf(0) } // 0: Ledger, 1: Month-wise, 2: Category
    val filterTabs = listOf("Ledger Report", "Month-wise", "Category Breakdown")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Analytics & Reports",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Professional Date, Payee/Payer & Amount Ledger",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(onClick = {
                    val csv = onExportCsv()
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/csv"
                        putExtra(Intent.EXTRA_SUBJECT, "Expense_Tracker_Ledger.csv")
                        putExtra(Intent.EXTRA_TEXT, csv)
                    }
                    context.startActivity(Intent.createChooser(intent, "Open in Excel / Google Sheets"))
                }) {
                    Icon(imageVector = Icons.Default.Download, contentDescription = "Export to Excel/Sheets", tint = MaterialTheme.colorScheme.primary)
                }
                IconButton(onClick = {
                    val summary = buildReportSummaryText(transactions)
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, "Expense Tracker Ledger Report")
                        putExtra(Intent.EXTRA_TEXT, summary)
                    }
                    context.startActivity(Intent.createChooser(intent, "Share Ledger Report"))
                }) {
                    Icon(imageVector = Icons.Default.Share, contentDescription = "Share Report", tint = MaterialTheme.colorScheme.primary)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        ScrollableTabRow(
            selectedTabIndex = selectedFilterTab,
            edgePadding = 0.dp
        ) {
            filterTabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedFilterTab == index,
                    onClick = { selectedFilterTab = index },
                    text = { Text(title) }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        when (selectedFilterTab) {
            0 -> LedgerReportView(transactions = transactions)
            1 -> MonthWiseOverview(transactions = transactions)
            2 -> CategoryBreakdownView(transactions = transactions)
        }

        Spacer(modifier = Modifier.height(8.dp))
        AdMobBannerPlaceholder()
    }
}

@Composable
fun LedgerReportView(transactions: List<TransactionEntity>) {
    val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    if (transactions.isEmpty()) {
        Box(modifier = Modifier.fillMaxWidth().fillMaxHeight(0.6f), contentAlignment = Alignment.Center) {
            Text("No transactions recorded yet.")
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxWidth().fillMaxHeight(0.75f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(transactions) { tx ->
                val isPositive = tx.type == "INCOME" || tx.type == "RECEIVED"
                val partyName = tx.personName?.takeIf { it.isNotBlank() } ?: tx.category
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = sdf.format(Date(tx.date)),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = partyName,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${tx.type} • ${tx.paymentMode}${if (!tx.note.isNullOrBlank()) " • ${tx.note}" else ""}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "${if (isPositive) "+" else "-"}${CurrencyUtils.formatINR(tx.amount)}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isPositive) Color(0xFF2E7D32) else Color(0xFFC62828)
                        )
                    }
                }
            }
        }
    }
}

fun buildReportSummaryText(transactions: List<TransactionEntity>): String {
    val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    val totalIncome = transactions.filter { it.type == "INCOME" }.sumOf { it.amount }
    val totalExpense = transactions.filter { it.type == "EXPENSE" }.sumOf { it.amount }
    val netBalance = totalIncome - totalExpense

    val sb = StringBuilder()
    sb.append("=== PROFESSIONAL LEDGER REPORT ===\n")
    sb.append("Generated on: ${sdf.format(Date())}\n\n")
    transactions.forEach { tx ->
        val party = tx.personName?.takeIf { it.isNotBlank() } ?: tx.category
        val sign = if (tx.type == "INCOME" || tx.type == "RECEIVED") "+" else "-"
        sb.append("${sdf.format(Date(tx.date))} | $party ($sign${CurrencyUtils.formatINR(tx.amount)}) [${tx.type}]\n")
    }
    sb.append("\n-----------------------------------\n")
    sb.append("Total Income: ${CurrencyUtils.formatINR(totalIncome)}\n")
    sb.append("Total Expense: ${CurrencyUtils.formatINR(totalExpense)}\n")
    sb.append("Net Balance: ${CurrencyUtils.formatINR(netBalance)}\n")
    return sb.toString()
}

@Composable
fun MonthWiseOverview(transactions: List<TransactionEntity>) {
    val sdfMonth = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
    val groupedByMonth = transactions.groupBy { sdfMonth.format(Date(it.date)) }

    if (groupedByMonth.isEmpty()) {
        Box(modifier = Modifier.fillMaxWidth().fillMaxHeight(0.6f), contentAlignment = Alignment.Center) {
            Text("No transactions available for monthly overview.")
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxWidth().fillMaxHeight(0.75f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(groupedByMonth.entries.toList()) { entry ->
                val monthName = entry.key
                val monthTxs = entry.value
                val income = monthTxs.filter { it.type == "INCOME" }.sumOf { it.amount }
                val expense = monthTxs.filter { it.type == "EXPENSE" }.sumOf { it.amount }
                val netSavings = income - expense

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                        Text(
                            text = monthName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Income", style = MaterialTheme.typography.labelSmall)
                                Text(CurrencyUtils.formatINR(income), color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
                            }
                            Column {
                                Text("Expense", style = MaterialTheme.typography.labelSmall)
                                Text(CurrencyUtils.formatINR(expense), color = Color(0xFFC62828), fontWeight = FontWeight.Bold)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Net Savings", style = MaterialTheme.typography.labelSmall)
                                Text(
                                    CurrencyUtils.formatINR(netSavings),
                                    color = if (netSavings >= 0) Color(0xFF2E7D32) else Color(0xFFC62828),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryBreakdownView(transactions: List<TransactionEntity>) {
    val expenseTxs = transactions.filter { it.type == "EXPENSE" }
    val groupedByCategory = expenseTxs.groupBy { it.category }
    val totalExpense = expenseTxs.sumOf { it.amount }

    if (groupedByCategory.isEmpty()) {
        Box(modifier = Modifier.fillMaxWidth().fillMaxHeight(0.6f), contentAlignment = Alignment.Center) {
            Text("No expense transactions recorded.")
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxWidth().fillMaxHeight(0.75f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(groupedByCategory.entries.toList()) { entry ->
                val category = entry.key
                val catAmount = entry.value.sumOf { it.amount }
                val percentage = if (totalExpense > 0) (catAmount / totalExpense) * 100.0 else 0.0

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = category,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${CurrencyUtils.formatINR(catAmount)} (${String.format(Locale.getDefault(), "%.1f", percentage)}%)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFC62828)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { (percentage / 100.0).toFloat().coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().height(8.dp),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surface,
                        )
                    }
                }
            }
        }
    }
}
