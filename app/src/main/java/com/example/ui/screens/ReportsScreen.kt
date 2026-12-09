package com.example.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.AppLanguage
import com.example.core.CategoryDefaults
import com.example.core.LocalStrings
import com.example.core.MoneyFormatter
import com.example.data.model.AccountType
import com.example.data.model.DashboardScopeFilter
import com.example.data.model.DatePeriodFilter
import com.example.data.model.TransactionType
import com.example.ui.components.CategoryDonutChart
import com.example.ui.components.PeriodFilterRow
import com.example.ui.components.ScopeFilterRow
import com.example.ui.theme.ExpenseCoral
import com.example.ui.theme.IncomeGreen
import com.example.ui.viewmodel.WorkspaceData
import com.example.ui.viewmodel.WorkspaceViewModel

@Composable
fun ReportsScreen(
    data: WorkspaceData,
    viewModel: WorkspaceViewModel,
    language: AppLanguage,
    scopeFilter: DashboardScopeFilter,
    periodFilter: DatePeriodFilter
) {
    val s = LocalStrings.current
    val context = LocalContext.current
    var showDigitalNumbers by remember { mutableStateOf(false) }

    val exportCsvLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv")
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                val csv = viewModel.buildCsvExport(data, includeNumbers = showDigitalNumbers)
                context.contentResolver.openOutputStream(uri)?.use { it.write(csv.toByteArray()) }
                Toast.makeText(context, "CSV Saved", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(context, e.localizedMessage, Toast.LENGTH_SHORT).show()
            }
        }
    }

    val filteredTx = remember(data.activeTransactions, scopeFilter, periodFilter) {
        viewModel.filterTransactions(data.activeTransactions, scopeFilter, periodFilter)
    }
    val totalIncome = remember(filteredTx) {
        filteredTx.filter { it.type == TransactionType.INCOME.wire }.sumOf { it.amountMinor }
    }
    val totalExpense = remember(filteredTx) {
        filteredTx.filter { it.type == TransactionType.EXPENSE.wire }.sumOf { it.amountMinor }
    }
    val net = totalIncome - totalExpense

    val breakdown = remember(filteredTx, data.categories, language) {
        viewModel.computeCategoryBreakdown(filteredTx, data.categories, s.categoryNameByKey)
    }

    // Month-to-month comparison
    val thisMonthKey = remember { MoneyFormatter.monthKeyFromMillis(System.currentTimeMillis()) }
    val prevMonthKey = remember(thisMonthKey) { MoneyFormatter.previousMonthKey(thisMonthKey) }
    val thisMonthExpense = remember(data.activeTransactions, scopeFilter, thisMonthKey) {
        viewModel.filterTransactions(data.activeTransactions, scopeFilter, DatePeriodFilter.ALL)
            .filter { it.type == TransactionType.EXPENSE.wire && MoneyFormatter.monthKeyFromMillis(it.occurredAtMillis) == thisMonthKey }
            .sumOf { it.amountMinor }
    }
    val prevMonthExpense = remember(data.activeTransactions, scopeFilter, prevMonthKey) {
        viewModel.filterTransactions(data.activeTransactions, scopeFilter, DatePeriodFilter.ALL)
            .filter { it.type == TransactionType.EXPENSE.wire && MoneyFormatter.monthKeyFromMillis(it.occurredAtMillis) == prevMonthKey }
            .sumOf { it.amountMinor }
    }

    val accountMap = remember(data.accounts) { data.accounts.associateBy { it.account.id }.mapValues { it.value.account } }
    val categoryMap = remember(data.categories) { data.categories.associateBy { it.key } }
    val accountsWithNumbers = remember(data.accounts) {
        data.accounts.filter { it.account.active && it.account.accountNumber.isNotBlank() }
    }
    val txWithNumbers = remember(filteredTx, accountMap) {
        filteredTx.filter { tx ->
            tx.referenceNumber.isNotBlank() || (accountMap[tx.accountId]?.accountNumber?.isNotBlank() == true)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("reports_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                ScopeFilterRow(
                    selected = scopeFilter,
                    onSelect = viewModel::setScopeFilter,
                    showSharedChip = !data.isPersonalWorkspace
                )
                PeriodFilterRow(selected = periodFilter, onSelect = viewModel::setPeriodFilter)
            }
        }

        // Income vs Expense Summary Card
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(s.incomeVsExpense, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(s.incomeLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                MoneyFormatter.formatBdt(totalIncome, language),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = IncomeGreen
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(s.expenseLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                MoneyFormatter.formatBdt(totalExpense, language),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = ExpenseCoral
                            )
                        }
                    }
                    val totalFlow = (totalIncome + totalExpense).coerceAtLeast(1L)
                    LinearProgressIndicator(
                        progress = { (totalIncome.toFloat() / totalFlow.toFloat()).coerceIn(0f, 1f) },
                        color = IncomeGreen,
                        trackColor = ExpenseCoral.copy(alpha = 0.45f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                    )
                    Text(
                        text = "${s.remainingLabel}: ${MoneyFormatter.formatBdt(net, language, showSign = true)}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (net >= 0) IncomeGreen else ExpenseCoral
                    )
                }
            }
        }

        // Month-to-month & Top Category
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(s.monthComparisonLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        val diff = thisMonthExpense - prevMonthExpense
                        Text(
                            text = MoneyFormatter.formatBdt(diff, language, showSign = true),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (diff <= 0) IncomeGreen else ExpenseCoral
                        )
                        Text(
                            text = "${MoneyFormatter.formatMonthYear(prevMonthKey, language)}: ${MoneyFormatter.formatBdt(prevMonthExpense, language)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(s.topCategoryLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        val top = breakdown.firstOrNull()
                        Text(
                            text = top?.categoryName ?: "—",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                        Text(
                            text = top?.let { MoneyFormatter.formatBdt(it.amountMinor, language) } ?: "৳ ০",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Category Breakdown Chart + Bars
        if (breakdown.isNotEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(s.categoryBreakdown, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        CategoryDonutChart(
                            items = breakdown,
                            totalLabel = s.expenseLabel,
                            totalAmountFormatted = MoneyFormatter.formatBdt(totalExpense, language)
                        )
                        breakdown.forEach { item ->
                            val color = CategoryDefaults.parseColorSafe(item.colorHex)
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(item.categoryName, style = MaterialTheme.typography.bodyMedium)
                                    Text(
                                        "${MoneyFormatter.formatBdt(item.amountMinor, language)} (${item.sharePercent}%)",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { (item.sharePercent / 100f).coerceIn(0f, 1f) },
                                    color = color,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                )
                            }
                        }
                    }
                }
            }
        }

        // Account Summary
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(s.accountSummary, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    data.accounts.filter { it.account.active }.forEach { accBal ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(accBal.account.name, style = MaterialTheme.typography.bodyMedium)
                            Text(
                                MoneyFormatter.formatBdt(accBal.currentBalanceMinor, language),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (accBal.currentBalanceMinor < 0) ExpenseCoral else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Hidden Digital Numbers Toggle & Report Export
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (showDigitalNumbers) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = s.showNumbersInReportLabel,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Switch(
                            checked = showDigitalNumbers,
                            onCheckedChange = { showDigitalNumbers = it },
                            modifier = Modifier.testTag("reports_show_numbers_switch")
                        )
                    }

                    if (showDigitalNumbers) {
                        HorizontalDivider()
                        Text(
                            text = s.digitalNumbersReportTitle,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (accountsWithNumbers.isEmpty() && txWithNumbers.isEmpty()) {
                            Text(
                                text = s.noDigitalNumbersHint,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            accountsWithNumbers.forEach { accBal ->
                                val typeLabel = s.accountTypeLabelFn(AccountType.fromWire(accBal.account.accountType))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${accBal.account.name} ($typeLabel)", fontWeight = FontWeight.Medium)
                                        Text(
                                            accBal.account.accountNumber,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    Text(
                                        MoneyFormatter.formatBdt(accBal.currentBalanceMinor, language),
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            txWithNumbers.take(30).forEach { tx ->
                                val catName = s.categoryNameByKey(tx.categoryId, categoryMap[tx.categoryId]?.name ?: tx.categoryId)
                                val acc = accountMap[tx.accountId]
                                val numText = listOfNotNull(
                                    tx.referenceNumber.takeIf { it.isNotBlank() },
                                    acc?.accountNumber?.takeIf { it.isNotBlank() }?.let { "${acc.name}: $it" }
                                ).joinToString(" | ")
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            "$catName • ${MoneyFormatter.formatDate(tx.occurredAtMillis, language)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Text(
                                            numText,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Text(
                                        MoneyFormatter.formatBdt(tx.amountMinor, language),
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = { exportCsvLauncher.launch("Expense_Manager_Report.csv") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reports_export_csv_btn")
                    ) {
                        Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.size(6.dp))
                        Text(s.exportCsvBtn)
                    }
                }
            }
        }
    }
}

