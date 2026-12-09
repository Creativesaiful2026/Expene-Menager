package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.AppLanguage
import com.example.core.LocalStrings
import com.example.core.MoneyFormatter
import com.example.data.model.DashboardScopeFilter
import com.example.data.model.DatePeriodFilter
import com.example.data.model.TransactionRecord
import com.example.data.model.TransactionType
import com.example.ui.components.PeriodFilterRow
import com.example.ui.components.ScopeFilterRow
import com.example.ui.components.TransactionItemCard
import com.example.ui.theme.ExpenseCoral
import com.example.ui.viewmodel.WorkspaceData
import com.example.ui.viewmodel.WorkspaceViewModel

@Composable
fun TransactionsScreen(
    data: WorkspaceData,
    viewModel: WorkspaceViewModel,
    language: AppLanguage,
    scopeFilter: DashboardScopeFilter,
    periodFilter: DatePeriodFilter,
    searchQuery: String,
    typeFilter: TransactionType?,
    onEditTransaction: (TransactionRecord) -> Unit,
    onSoftDeleteTransaction: (TransactionRecord) -> Unit
) {
    val s = LocalStrings.current
    val categoryMap = remember(data.categories) { data.categories.associateBy { it.key } }
    val accountMap = remember(data.accounts) { data.accounts.associateBy { it.account.id }.mapValues { it.value.account } }
    var pendingDeleteTx by remember { mutableStateOf<TransactionRecord?>(null) }

    if (pendingDeleteTx != null) {
        val txToDelete = pendingDeleteTx!!
        val catTitle = s.categoryNameByKey(
            txToDelete.categoryId,
            categoryMap[txToDelete.categoryId]?.name ?: txToDelete.categoryId
        )
        AlertDialog(
            onDismissRequest = { pendingDeleteTx = null },
            title = { Text(s.deleteConfirmTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        "$catTitle • ${MoneyFormatter.formatBdt(txToDelete.amountMinor, language)}",
                        fontWeight = FontWeight.Bold
                    )
                    Text(s.deleteConfirmMessage, style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSoftDeleteTransaction(txToDelete)
                        pendingDeleteTx = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ExpenseCoral),
                    modifier = Modifier.testTag("tx_confirm_delete_btn")
                ) { Text(s.deleteBtn) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteTx = null }) { Text(s.cancelBtn) }
            }
        )
    }

    val filtered = remember(data.activeTransactions, scopeFilter, periodFilter, searchQuery, typeFilter, language) {
        val byScopePeriod = viewModel.filterTransactions(data.activeTransactions, scopeFilter, periodFilter)
        val q = searchQuery.trim().lowercase()
        byScopePeriod.filter { tx ->
            val typeOk = typeFilter == null || tx.type == typeFilter.wire
            val catName = s.categoryNameByKey(tx.categoryId, categoryMap[tx.categoryId]?.name ?: tx.categoryId)
            val accName = accountMap[tx.accountId]?.name ?: ""
            val queryOk = q.isEmpty() ||
                tx.note.lowercase().contains(q) ||
                catName.lowercase().contains(q) ||
                accName.lowercase().contains(q)
            typeOk && queryOk
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = viewModel::setSearchQuery,
            placeholder = { Text(s.searchHint) },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { viewModel.setSearchQuery("") }) {
                        Icon(Icons.Filled.Clear, contentDescription = s.cancelBtn)
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
                .testTag("tx_search_input")
        )

        ScopeFilterRow(
            selected = scopeFilter,
            onSelect = viewModel::setScopeFilter,
            showSharedChip = !data.isPersonalWorkspace,
            modifier = Modifier.padding(top = 8.dp)
        )

        @OptIn(ExperimentalLayoutApi::class)
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FilterChip(
                selected = typeFilter == null,
                onClick = { viewModel.setTxTypeFilter(null) },
                label = { Text(s.filterAll, maxLines = 1, softWrap = false) },
                modifier = Modifier.testTag("tx_type_all")
            )
            TransactionType.entries.forEach { t ->
                FilterChip(
                    selected = typeFilter == t,
                    onClick = { viewModel.setTxTypeFilter(if (typeFilter == t) null else t) },
                    label = { Text(s.transactionTypeText(t), maxLines = 1, softWrap = false) },
                    modifier = Modifier.testTag("tx_type_${t.wire}")
                )
            }
        }

        PeriodFilterRow(
            selected = periodFilter,
            onSelect = viewModel::setPeriodFilter,
            modifier = Modifier.padding(top = 4.dp, bottom = 8.dp)
        )

        if (filtered.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 48.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(s.noTransactionsTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(s.noTransactionsHint, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("transactions_lazy_list"),
                contentPadding = PaddingValues(bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered, key = { it.id }) { tx ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        TransactionItemCard(
                            tx = tx,
                            language = language,
                            categoryMap = categoryMap,
                            accountMap = accountMap,
                            onClick = { onEditTransaction(tx) },
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { pendingDeleteTx = tx },
                            modifier = Modifier.testTag("tx_delete_${tx.id}")
                        ) {
                            Icon(
                                Icons.Filled.DeleteOutline,
                                contentDescription = s.deleteBtn,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
