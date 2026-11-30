package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.AppLanguage
import com.example.core.CategoryDefaults
import com.example.core.LocalStrings
import com.example.core.MoneyFormatter
import com.example.data.model.AccountType
import com.example.data.model.DashboardScopeFilter
import com.example.data.model.DatePeriodFilter
import com.example.data.model.TransactionRecord
import com.example.data.model.TransactionType
import com.example.ui.components.CategoryDonutChart
import com.example.ui.components.PeriodFilterRow
import com.example.ui.components.ScopeFilterRow
import com.example.ui.components.TransactionItemCard
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldPrimaryDark
import com.example.ui.theme.ExpenseCoral
import com.example.ui.theme.IncomeGreen
import com.example.ui.theme.WarningAmber
import com.example.ui.viewmodel.WorkspaceData
import com.example.ui.viewmodel.WorkspaceViewModel

@Composable
fun DashboardScreen(
    data: WorkspaceData,
    viewModel: WorkspaceViewModel,
    language: AppLanguage,
    scopeFilter: DashboardScopeFilter,
    periodFilter: DatePeriodFilter,
    onEditTransaction: (TransactionRecord) -> Unit,
    onSeeAllTransactions: () -> Unit,
    onOpenBudgets: () -> Unit,
    onOpenSavings: () -> Unit,
    onOpenDebts: () -> Unit
) {
    val s = LocalStrings.current

    val scopedAccounts = remember(data.accounts, scopeFilter) {
        data.accounts.filter {
            it.account.active && when (scopeFilter) {
                DashboardScopeFilter.ALL -> true
                DashboardScopeFilter.PERSONAL -> it.account.visibility == "personal"
                DashboardScopeFilter.SHARED -> it.account.visibility == "shared"
            }
        }
    }
    val totalBalanceMinor = remember(scopedAccounts) {
        scopedAccounts.sumOf { it.currentBalanceMinor }
    }

    val filteredTx = remember(data.activeTransactions, scopeFilter, periodFilter) {
        viewModel.filterTransactions(data.activeTransactions, scopeFilter, periodFilter)
    }

    val periodIncomeMinor = remember(filteredTx) {
        filteredTx.filter { it.type == TransactionType.INCOME.wire }.sumOf { it.amountMinor }
    }
    val periodExpenseMinor = remember(filteredTx) {
        filteredTx.filter { it.type == TransactionType.EXPENSE.wire }.sumOf { it.amountMinor }
    }

    val todayTx = remember(data.activeTransactions, scopeFilter) {
        viewModel.filterTransactions(data.activeTransactions, scopeFilter, DatePeriodFilter.TODAY)
    }
    val todayIncomeMinor = remember(todayTx) {
        todayTx.filter { it.type == TransactionType.INCOME.wire }.sumOf { it.amountMinor }
    }
    val todayExpenseMinor = remember(todayTx) {
        todayTx.filter { it.type == TransactionType.EXPENSE.wire }.sumOf { it.amountMinor }
    }

    val currentMonthKey = remember { MoneyFormatter.monthKeyFromMillis(System.currentTimeMillis()) }
    val budgetStatuses = remember(data.budgets, data.activeTransactions, currentMonthKey) {
        viewModel.computeBudgetStatuses(data.budgets, data.activeTransactions, currentMonthKey)
    }

    val breakdown = remember(filteredTx, data.categories, language) {
        viewModel.computeCategoryBreakdown(filteredTx, data.categories, s.categoryNameByKey)
    }

    val categoryMap = remember(data.categories) { data.categories.associateBy { it.key } }
    val accountMap = remember(data.accounts) { data.accounts.associateBy { it.account.id }.mapValues { it.value.account } }

    val totalSavedMinor = remember(data.savingsGoals) { data.savingsGoals.sumOf { it.savedMinor } }
    val activeDebtsCount = remember(data.debts) { data.debts.count { !it.settled } }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("dashboard_list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Hero Balance Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(EmeraldPrimaryDark, EmeraldPrimary, Color(0xFF14966D))
                        )
                    )
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = s.totalBalance,
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                            Text(
                                text = MoneyFormatter.formatBdt(totalBalanceMinor, language),
                                style = MaterialTheme.typography.displayLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.testTag("hero_total_balance")
                            )
                        }
                        Surface(
                            color = Color.White.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    Icons.Filled.AccountBalanceWallet,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = data.family.name,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    // Today quick strip
                    Surface(
                        color = Color.White.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = s.todayLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                Text(
                                    text = "+${MoneyFormatter.formatBdt(todayIncomeMinor, language)}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color(0xFFA7F3D0),
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "-${MoneyFormatter.formatBdt(todayExpenseMinor, language)}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color(0xFFFECACA),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    // Period Income & Expense KPIs
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            color = Color.White.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Filled.ArrowDownward,
                                    contentDescription = s.incomeLabel,
                                    tint = Color(0xFFA7F3D0),
                                    modifier = Modifier.size(20.dp)
                                )
                                Column {
                                    Text(
                                        text = "${s.periodText(periodFilter)} ${s.incomeLabel}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.8f)
                                    )
                                    Text(
                                        text = MoneyFormatter.formatBdt(periodIncomeMinor, language),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                        Surface(
                            color = Color.White.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Filled.ArrowUpward,
                                    contentDescription = s.expenseLabel,
                                    tint = Color(0xFFFECACA),
                                    modifier = Modifier.size(20.dp)
                                )
                                Column {
                                    Text(
                                        text = "${s.periodText(periodFilter)} ${s.expenseLabel}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.8f)
                                    )
                                    Text(
                                        text = MoneyFormatter.formatBdt(periodExpenseMinor, language),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Scope & Period Filters
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                ScopeFilterRow(
                    selected = scopeFilter,
                    onSelect = viewModel::setScopeFilter
                )
                PeriodFilterRow(
                    selected = periodFilter,
                    onSelect = viewModel::setPeriodFilter
                )
            }
        }

        // Accounts Strip
        if (scopedAccounts.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    scopedAccounts.forEach { accBal ->
                        val type = AccountType.fromWire(accBal.account.accountType)
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                            modifier = Modifier.width(148.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = CategoryDefaults.accountIcon(type),
                                        contentDescription = accBal.account.name,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = accBal.account.name,
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = MoneyFormatter.formatBdt(accBal.currentBalanceMinor, language),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (accBal.currentBalanceMinor < 0) ExpenseCoral else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        // Quick Savings & Debts Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onOpenSavings)
                        .testTag("dashboard_savings_card"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Filled.Savings, contentDescription = s.savingsLabel, tint = IncomeGreen)
                        Column {
                            Text(s.savingsLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                MoneyFormatter.formatBdt(totalSavedMinor, language),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onOpenDebts)
                        .testTag("dashboard_debts_card"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Filled.Handshake, contentDescription = s.debtsLabel, tint = AmberAccent)
                        Column {
                            Text(s.debtsLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                "${MoneyFormatter.formatNumber(activeDebtsCount.toLong(), language)} ${s.activeLabel}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Budget Overview Card
        if (budgetStatuses.isNotEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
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
                            Text(s.budgetOverview, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            TextButton(onClick = onOpenBudgets) { Text(s.seeAll) }
                        }
                        budgetStatuses.take(3).forEach { status ->
                            val catName = s.categoryNameByKey(status.budget.categoryId, status.budget.categoryId)
                            val barColor = when {
                                status.percentUsed >= 100 -> ExpenseCoral
                                status.percentUsed >= status.budget.warningPercent -> WarningAmber
                                else -> IncomeGreen
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(catName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                    Text(
                                        "${MoneyFormatter.formatBdt(status.spentMinor, language)} / ${MoneyFormatter.formatBdt(status.budget.limitMinor, language)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = barColor,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { (status.percentUsed / 100f).coerceIn(0f, 1f) },
                                    color = barColor,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(7.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                )
                            }
                        }
                    }
                }
            }
        }

        // Category Donut Chart
        if (breakdown.isNotEmpty()) {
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
                        Text(
                            text = s.categoryBreakdown,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        CategoryDonutChart(
                            items = breakdown,
                            totalLabel = s.expenseLabel,
                            totalAmountFormatted = MoneyFormatter.formatBdt(periodExpenseMinor, language)
                        )
                    }
                }
            }
        }

        // Recent Transactions Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = s.recentTransactions,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                if (filteredTx.isNotEmpty()) {
                    TextButton(onClick = onSeeAllTransactions) {
                        Text(s.seeAll)
                    }
                }
            }
        }

        if (filteredTx.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AccountBalanceWallet,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(s.noTransactionsTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text(s.noTransactionsHint, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        } else {
            items(filteredTx.take(10), key = { it.id }) { tx ->
                TransactionItemCard(
                    tx = tx,
                    language = language,
                    categoryMap = categoryMap,
                    accountMap = accountMap,
                    onClick = { onEditTransaction(tx) }
                )
            }
        }
    }
}
