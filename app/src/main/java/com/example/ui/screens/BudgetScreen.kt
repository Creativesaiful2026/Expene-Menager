package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.AppLanguage
import com.example.core.LocalStrings
import com.example.core.MoneyFormatter
import com.example.data.model.Budget
import com.example.data.model.VisibilityScope
import com.example.ui.theme.ExpenseCoral
import com.example.ui.theme.IncomeGreen
import com.example.ui.theme.WarningAmber
import com.example.ui.viewmodel.WorkspaceData
import com.example.ui.viewmodel.WorkspaceViewModel
import java.util.Calendar
import java.util.Locale

@Composable
fun BudgetScreen(
    data: WorkspaceData,
    viewModel: WorkspaceViewModel,
    language: AppLanguage,
    selectedMonthKey: String
) {
    val s = LocalStrings.current
    var selectedVis by remember { mutableStateOf<VisibilityScope?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }
    var editingBudget by remember { mutableStateOf<Budget?>(null) }

    val statuses = remember(data.budgets, data.activeTransactions, selectedMonthKey, selectedVis) {
        viewModel.computeBudgetStatuses(data.budgets, data.activeTransactions, selectedMonthKey)
            .filter { selectedVis == null || it.budget.visibility == selectedVis?.wire }
    }

    if (showAddDialog || editingBudget != null) {
        BudgetEditorDialog(
            data = data,
            monthKey = selectedMonthKey,
            editing = editingBudget,
            onDismiss = { showAddDialog = false; editingBudget = null },
            onSave = { catId, limitMinor, warnPct, vis ->
                viewModel.saveBudget(
                    family = data.family,
                    existingId = editingBudget?.id,
                    categoryId = catId,
                    monthKey = selectedMonthKey,
                    limitMinor = limitMinor,
                    warningPercent = warnPct,
                    visibility = vis
                )
                showAddDialog = false
                editingBudget = null
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        // Month Switcher
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { viewModel.setSelectedMonthKey(MoneyFormatter.previousMonthKey(selectedMonthKey)) },
                modifier = Modifier.testTag("budget_prev_month")
            ) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous")
            }
            Text(
                text = MoneyFormatter.formatMonthYear(selectedMonthKey, language),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            IconButton(
                onClick = { viewModel.setSelectedMonthKey(nextMonthKey(selectedMonthKey)) },
                modifier = Modifier.testTag("budget_next_month")
            ) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next")
            }
        }

        // Scope filter chips + full-width Add Budget button so text never wraps vertically
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedVis == null,
                    onClick = { selectedVis = null },
                    label = { Text(s.filterAll, maxLines = 1, softWrap = false) }
                )
                FilterChip(
                    selected = selectedVis == VisibilityScope.PERSONAL,
                    onClick = { selectedVis = VisibilityScope.PERSONAL },
                    label = { Text(s.filterPersonal, maxLines = 1, softWrap = false) }
                )
                if (!data.isPersonalWorkspace) {
                    FilterChip(
                        selected = selectedVis == VisibilityScope.SHARED,
                        onClick = { selectedVis = VisibilityScope.SHARED },
                        label = { Text(s.filterShared, maxLines = 1, softWrap = false) }
                    )
                }
            }
            OutlinedButton(
                onClick = { showAddDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_budget_button")
            ) {
                Icon(Icons.Filled.Add, contentDescription = s.addBudgetBtn, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(6.dp))
                Text(s.addBudgetBtn, maxLines = 1, softWrap = false, fontWeight = FontWeight.SemiBold)
            }
        }

        if (statuses.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 48.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(s.noBudgetsTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(s.noBudgetsHint, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = 8.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(statuses, key = { it.budget.id }) { status ->
                    val vis = VisibilityScope.fromWire(status.budget.visibility)
                    val cat = data.categories.firstOrNull { it.key == status.budget.categoryId }
                    val title = s.categoryNameByKey(status.budget.categoryId, cat?.name ?: status.budget.categoryId)
                    val barColor = when {
                        status.percentUsed >= 100 -> ExpenseCoral
                        status.percentUsed >= status.budget.warningPercent -> WarningAmber
                        status.percentUsed >= 50 -> MaterialTheme.colorScheme.primary
                        else -> IncomeGreen
                    }
                    val alertLabel = when {
                        status.percentUsed >= 100 -> s.budgetOver100
                        status.percentUsed >= status.budget.warningPercent -> s.budgetWarn80
                        status.percentUsed >= 50 -> s.budgetWarn50
                        else -> null
                    }

                    Card(
                        onClick = { editingBudget = status.budget },
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("budget_card_${status.budget.id}")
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
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (vis == VisibilityScope.PERSONAL) Icons.Filled.Lock else Icons.Filled.Group,
                                                contentDescription = null,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Text(s.visibilityText(vis), style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                }
                                IconButton(
                                    onClick = { viewModel.deleteBudget(status.budget.id) },
                                    modifier = Modifier.testTag("delete_budget_${status.budget.id}")
                                ) {
                                    Icon(Icons.Filled.DeleteOutline, contentDescription = s.deleteBtn)
                                }
                            }

                            LinearProgressIndicator(
                                progress = { (status.percentUsed / 100f).coerceIn(0f, 1f) },
                                color = barColor,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(5.dp))
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    "${s.spentLabel}: ${MoneyFormatter.formatBdt(status.spentMinor, language)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = barColor,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    "${s.remainingLabel}: ${MoneyFormatter.formatBdt(status.remainingMinor, language)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            if (alertLabel != null) {
                                Surface(
                                    color = barColor.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Filled.WarningAmber, contentDescription = null, tint = barColor, modifier = Modifier.size(14.dp))
                                        Text(
                                            text = "$alertLabel (${MoneyFormatter.formatNumber(status.percentUsed.toLong(), language)}%)",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = barColor,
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
    }
}

@Composable
private fun BudgetEditorDialog(
    data: WorkspaceData,
    monthKey: String,
    editing: Budget?,
    onDismiss: () -> Unit,
    onSave: (categoryId: String, limitMinor: Long, warningPercent: Long, visibility: VisibilityScope) -> Unit
) {
    val s = LocalStrings.current
    val expenseCategories = remember(data.categories) {
        data.categories.filter { it.active && it.categoryType == "expense" }
    }
    var selectedCategory by remember { mutableStateOf(editing?.categoryId ?: "all") }
    var limitText by remember { mutableStateOf(editing?.let { MoneyFormatter.minorToEditableString(it.limitMinor) } ?: "") }
    var warnText by remember { mutableStateOf((editing?.warningPercent ?: 80L).toString()) }
    var vis by remember { mutableStateOf(editing?.let { VisibilityScope.fromWire(it.visibility) } ?: VisibilityScope.PERSONAL) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${s.addBudgetBtn} (${MoneyFormatter.formatMonthYear(monthKey, AppLanguage.BN)})") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(s.categoryLabel, style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = selectedCategory == "all",
                        onClick = { selectedCategory = "all" },
                        label = { Text(s.categoryNameByKey("all", "All")) }
                    )
                    expenseCategories.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat.key,
                            onClick = { selectedCategory = cat.key },
                            label = { Text(s.categoryNameByKey(cat.key, cat.name)) }
                        )
                    }
                }
                OutlinedTextField(
                    value = limitText,
                    onValueChange = { limitText = it },
                    label = { Text(s.monthlyLimitLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("budget_limit_input")
                )
                OutlinedTextField(
                    value = warnText,
                    onValueChange = { warnText = it },
                    label = { Text(s.warningThresholdLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (!data.isPersonalWorkspace) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = vis == VisibilityScope.PERSONAL,
                            onClick = { vis = VisibilityScope.PERSONAL },
                            label = { Text(s.filterPersonal) }
                        )
                        FilterChip(
                            selected = vis == VisibilityScope.SHARED,
                            onClick = { vis = VisibilityScope.SHARED },
                            label = { Text(s.filterShared) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val limit = MoneyFormatter.parseBdtToMinor(limitText) ?: return@Button
                    if (limit <= 0L) return@Button
                    val warn = warnText.toLongOrNull()?.coerceIn(1L, 100L) ?: 80L
                    onSave(selectedCategory, limit, warn, vis)
                },
                modifier = Modifier.testTag("budget_save_button")
            ) { Text(s.saveBtn) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(s.cancelBtn) }
        }
    )
}

private fun nextMonthKey(monthKey: String): String {
    val parts = monthKey.split("-")
    val y = parts.getOrNull(0)?.toIntOrNull() ?: Calendar.getInstance().get(Calendar.YEAR)
    val m = parts.getOrNull(1)?.toIntOrNull() ?: (Calendar.getInstance().get(Calendar.MONTH) + 1)
    return if (m == 12) String.format(Locale.US, "%04d-01", y + 1)
    else String.format(Locale.US, "%04d-%02d", y, m + 1)
}
