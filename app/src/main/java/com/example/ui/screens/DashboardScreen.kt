package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.AppLanguage
import com.example.core.CategoryDefaults
import com.example.core.LocalStrings
import com.example.core.MoneyFormatter
import com.example.core.SplitCalculator
import com.example.data.model.AccountType
import com.example.data.model.DashboardScopeFilter
import com.example.data.model.DatePeriodFilter
import com.example.data.model.SplitEntryType
import com.example.data.model.SplitExpense
import com.example.data.model.SplitGroup
import com.example.data.model.SplitSettlementSuggestion
import com.example.data.model.TransactionRecord
import com.example.data.model.TransactionType
import com.example.data.model.VisibilityScope
import com.example.ui.components.CategoryDonutChart
import com.example.ui.components.PeriodFilterRow
import com.example.ui.components.ScopeFilterRow
import com.example.ui.components.StyledHeroBalanceCard
import com.example.ui.components.TransactionItemCard
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.ExpenseCoral
import com.example.ui.theme.HeroCardStyle
import com.example.ui.theme.IncomeGreen
import com.example.ui.theme.WarningAmber
import com.example.ui.viewmodel.WorkspaceData
import com.example.ui.viewmodel.WorkspaceViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DashboardScreen(
    data: WorkspaceData,
    viewModel: WorkspaceViewModel,
    language: AppLanguage,
    scopeFilter: DashboardScopeFilter,
    periodFilter: DatePeriodFilter,
    heroCardStyle: HeroCardStyle = HeroCardStyle.GRADIENT_WAVE,
    userDisplayName: String = "",
    onEditTransaction: (TransactionRecord) -> Unit,
    onSeeAllTransactions: () -> Unit,
    onOpenBudgets: () -> Unit,
    onOpenSavings: () -> Unit,
    onOpenDebts: () -> Unit,
    onOpenGroupSplit: () -> Unit
) {
    val s = LocalStrings.current
    val context = LocalContext.current
    var showGroupSection by remember { mutableStateOf(false) }

    val groups = data.splitGroups
    var selectedGroupId by remember(groups) {
        mutableStateOf(groups.firstOrNull()?.id.orEmpty())
    }
    val selectedGroup = remember(groups, selectedGroupId) {
        groups.firstOrNull { it.id == selectedGroupId } ?: groups.firstOrNull()
    }
    var showGroupDialog by remember { mutableStateOf(false) }
    var editingGroup by remember { mutableStateOf<SplitGroup?>(null) }
    var showExpenseSheet by remember { mutableStateOf(false) }
    var editingExpense by remember { mutableStateOf<SplitExpense?>(null) }
    var settlingSuggestion by remember { mutableStateOf<SplitSettlementSuggestion?>(null) }
    var pendingSettlementConfirm by remember { mutableStateOf<PendingSettlementConfirmation?>(null) }
    var pendingDeleteEntry by remember { mutableStateOf<SplitExpense?>(null) }

    val groupEntries = remember(data.splitExpenses, selectedGroup) {
        if (selectedGroup == null) emptyList()
        else data.splitExpenses.filter { it.groupId == selectedGroup.id }
    }
    val groupBalances = remember(selectedGroup, groupEntries) {
        if (selectedGroup == null) emptyList()
        else SplitCalculator.computeGroupBalances(selectedGroup.participantNames, groupEntries)
    }
    val groupSettlements = remember(groupBalances) {
        SplitCalculator.computeSimplifiedSettlements(groupBalances)
    }
    val groupTotalSpendMinor = remember(groupEntries) {
        groupEntries
            .filter { SplitEntryType.fromWire(it.entryType) == SplitEntryType.EXPENSE }
            .sumOf { it.amountMinor }
    }

    if (showGroupDialog) {
        SplitGroupDialog(
            data = data,
            userDisplayName = userDisplayName.ifBlank { data.members.firstOrNull()?.displayName ?: "User" },
            existingGroup = editingGroup,
            onDismiss = {
                showGroupDialog = false
                editingGroup = null
            },
            onSave = { name, participants, visibility, _ ->
                viewModel.saveSplitGroup(
                    family = data.family,
                    existingId = editingGroup?.id,
                    name = name,
                    participantNames = participants,
                    visibility = visibility,
                    onCreated = { createdId -> selectedGroupId = createdId }
                )
                showGroupDialog = false
                editingGroup = null
            }
        )
    }

    if (showExpenseSheet && selectedGroup != null) {
        AddSplitExpenseSheet(
            data = data,
            group = selectedGroup,
            language = language,
            userDisplayName = userDisplayName.ifBlank { data.members.firstOrNull()?.displayName ?: "User" },
            editingExpense = editingExpense,
            onDismiss = {
                showExpenseSheet = false
                editingExpense = null
            },
            onSave = { title, amountMinor, paidBy, payerNames, payerAmounts, participants, shares, mode, note, vis, accountId ->
                viewModel.saveSplitExpense(
                    family = data.family,
                    existingId = editingExpense?.id,
                    groupId = selectedGroup.id,
                    title = title,
                    amountMinor = amountMinor,
                    paidByName = paidBy,
                    participantNames = participants,
                    participantSharesMinor = shares,
                    splitMode = mode,
                    occurredAtMillis = editingExpense?.occurredAtMillis ?: System.currentTimeMillis(),
                    note = note,
                    visibility = vis,
                    alsoRecordAccountId = accountId,
                    payerNames = payerNames,
                    payerAmountsMinor = payerAmounts
                )
                showExpenseSheet = false
                editingExpense = null
            }
        )
    }

    if (settlingSuggestion != null && selectedGroup != null) {
        SplitSettlementAmountDialog(
            suggestion = settlingSuggestion!!,
            onDismiss = { settlingSuggestion = null },
            onProceedToConfirm = { amt, settleNote ->
                pendingSettlementConfirm = PendingSettlementConfirmation(
                    group = selectedGroup,
                    fromName = settlingSuggestion!!.fromName,
                    toName = settlingSuggestion!!.toName,
                    amountMinor = amt,
                    note = settleNote
                )
                settlingSuggestion = null
            }
        )
    }

    if (pendingSettlementConfirm != null) {
        SplitSettlementConfirmDialog(
            pending = pendingSettlementConfirm!!,
            language = language,
            onDismiss = { pendingSettlementConfirm = null },
            onConfirm = {
                val p = pendingSettlementConfirm!!
                viewModel.recordSplitSettlement(
                    family = data.family,
                    groupId = p.group.id,
                    fromName = p.fromName,
                    toName = p.toName,
                    amountMinor = p.amountMinor,
                    visibility = VisibilityScope.fromWire(p.group.visibility),
                    settlementTitle = "${s.settlementTag}: ${p.fromName} ➔ ${p.toName}",
                    note = p.note.ifBlank { "${p.fromName} -> ${p.toName}" }
                )
                pendingSettlementConfirm = null
            }
        )
    }

    if (pendingDeleteEntry != null) {
        SplitDeleteConfirmDialog(
            entry = pendingDeleteEntry!!,
            onDismiss = { pendingDeleteEntry = null },
            onConfirm = {
                viewModel.deleteSplitExpense(pendingDeleteEntry!!.id)
                pendingDeleteEntry = null
            }
        )
    }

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
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Hero Balance Card (customizable styles)
        item {
            StyledHeroBalanceCard(
                style = heroCardStyle,
                language = language,
                totalBalanceMinor = totalBalanceMinor,
                todayIncomeMinor = todayIncomeMinor,
                todayExpenseMinor = todayExpenseMinor,
                periodLabel = s.periodText(periodFilter),
                periodIncomeMinor = periodIncomeMinor,
                periodExpenseMinor = periodExpenseMinor,
                workspaceBadge = if (data.isPersonalWorkspace) s.personalWorkspaceTitle else data.family.name
            )
        }

        // Scope & Period Filters (with Group Split beside Personal & Family)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                ScopeFilterRow(
                    selected = scopeFilter,
                    onSelect = {
                        showGroupSection = false
                        viewModel.setScopeFilter(it)
                    },
                    showSharedChip = !data.isPersonalWorkspace,
                    showGroupSplitChip = true,
                    groupSplitSelected = showGroupSection,
                    onSelectGroupSplit = { showGroupSection = true }
                )
                if (!showGroupSection) {
                    PeriodFilterRow(
                        selected = periodFilter,
                        onSelect = viewModel::setPeriodFilter
                    )
                }
            }
        }

        // Animated Transition Between Home Scopes and Group Split Section
        item {
            AnimatedContent(
                targetState = Triple(showGroupSection, scopeFilter, periodFilter),
                transitionSpec = {
                    val forward = (targetState.first && !initialState.first) ||
                        (targetState.second.ordinal > initialState.second.ordinal) ||
                        (targetState.third.ordinal > initialState.third.ordinal)
                    (slideInHorizontally(
                        animationSpec = tween(250, easing = FastOutSlowInEasing)
                    ) { width -> if (forward) width / 8 else -width / 8 } + fadeIn(tween(220)))
                        .togetherWith(
                            slideOutHorizontally(
                                animationSpec = tween(200, easing = FastOutSlowInEasing)
                            ) { width -> if (forward) -width / 8 else width / 8 } + fadeOut(tween(160))
                        )
                },
                label = "dashboard_scope_transition"
            ) { (isGroupView, _, _) ->
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    if (isGroupView) {
                        if (groups.isEmpty()) {
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                                        modifier = Modifier.size(56.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                Icons.Filled.Group,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(30.dp)
                                            )
                                        }
                                    }
                                    Text(s.noSplitGroupsTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(s.noSplitGroupsHint, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Button(
                                        onClick = {
                                            editingGroup = null
                                            showGroupDialog = true
                                        },
                                        modifier = Modifier.testTag("home_create_split_group_btn")
                                    ) {
                                        Icon(Icons.Filled.Add, contentDescription = null)
                                        Spacer(Modifier.size(6.dp))
                                        Text(s.createGroupBtn)
                                    }
                                }
                            }
                        } else {
                            // Group selector + Create New Group (wrapped cleanly inside screen bounds)
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                groups.forEach { grp ->
                                    FilterChip(
                                        selected = selectedGroup?.id == grp.id,
                                        onClick = { selectedGroupId = grp.id },
                                        label = {
                                            Text(
                                                "${grp.name} (${MoneyFormatter.formatNumber(grp.participantNames.size.toLong(), language)})",
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        },
                                        leadingIcon = {
                                            Icon(Icons.Filled.Group, contentDescription = null, modifier = Modifier.size(16.dp))
                                        }
                                    )
                                }
                                OutlinedButton(
                                    onClick = {
                                        editingGroup = null
                                        showGroupDialog = true
                                    },
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.size(4.dp))
                                    Text(s.createGroupBtn)
                                }
                            }

                            if (selectedGroup != null) {
                                // Group Summary Card
                                Card(
                                    shape = RoundedCornerShape(22.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)),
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
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    selectedGroup.name,
                                                    style = MaterialTheme.typography.titleLarge,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    selectedGroup.participantNames.joinToString(", "),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Column(horizontalAlignment = Alignment.End) {
                                                Text(
                                                    s.expenseLabel,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                Text(
                                                    MoneyFormatter.formatBdt(groupTotalSpendMinor, language),
                                                    style = MaterialTheme.typography.titleLarge,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Button(
                                                onClick = {
                                                    editingExpense = null
                                                    showExpenseSheet = true
                                                },
                                                modifier = Modifier.weight(1f).testTag("home_split_add_bill_btn")
                                            ) {
                                                Icon(Icons.Filled.Restaurant, contentDescription = null, modifier = Modifier.size(18.dp))
                                                Spacer(Modifier.size(6.dp))
                                                Text(s.addSplitBillBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            }
                                            OutlinedButton(
                                                onClick = {
                                                    val summaryText = SplitCalculator.buildGroupShareSummary(
                                                        groupName = selectedGroup.name,
                                                        balances = groupBalances,
                                                        settlements = groupSettlements,
                                                        totalSpendMinor = groupTotalSpendMinor,
                                                        language = language,
                                                        familyInviteCode = data.family.inviteCode
                                                    )
                                                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                                        type = "text/plain"
                                                        putExtra(Intent.EXTRA_TEXT, summaryText)
                                                    }
                                                    context.startActivity(Intent.createChooser(sendIntent, s.shareGroupBtn))
                                                }
                                            ) {
                                                Icon(Icons.Filled.Share, contentDescription = s.shareGroupBtn, modifier = Modifier.size(18.dp))
                                            }
                                        }

                                        if (!data.isPersonalWorkspace && data.family.inviteCode.isNotBlank()) {
                                            Surface(
                                                shape = RoundedCornerShape(12.dp),
                                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
                                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Text(
                                                        text = data.family.inviteCode,
                                                        style = MaterialTheme.typography.titleSmall,
                                                        fontFamily = FontFamily.Monospace,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                    IconButton(
                                                        onClick = {
                                                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                            cm.setPrimaryClip(ClipData.newPlainText("FamilyCode", data.family.inviteCode))
                                                            Toast.makeText(context, data.family.inviteCode, Toast.LENGTH_SHORT).show()
                                                        },
                                                        modifier = Modifier.testTag("home_copy_invite_code_btn")
                                                    ) {
                                                        Icon(Icons.Filled.ContentCopy, contentDescription = s.copyCode, modifier = Modifier.size(18.dp))
                                                    }
                                                    OutlinedButton(
                                                        onClick = {
                                                            val inviteMsg = s.shareInviteCodeMessage(selectedGroup.name, data.family.inviteCode)
                                                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                                                type = "text/plain"
                                                                putExtra(Intent.EXTRA_TEXT, inviteMsg)
                                                            }
                                                            context.startActivity(Intent.createChooser(sendIntent, s.shareInviteCodeBtn))
                                                        },
                                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                                        modifier = Modifier.testTag("home_share_invite_code_btn")
                                                    ) {
                                                        Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(15.dp))
                                                        Spacer(Modifier.size(4.dp))
                                                        Text(s.shareInviteCodeBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                    }
                                                }
                                            }
                                        } else {
                                            OutlinedButton(
                                                onClick = onOpenGroupSplit,
                                                modifier = Modifier.fillMaxWidth().testTag("home_create_invite_code_btn")
                                            ) {
                                                Icon(Icons.Filled.GroupAdd, contentDescription = null, modifier = Modifier.size(17.dp))
                                                Spacer(Modifier.size(6.dp))
                                                Text(s.createGroupInviteCodeBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            }
                                        }
                                    }
                                }

                                // Member Net Balances (2-column grid so nothing clips off-screen)
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        s.netBalancesTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    groupBalances.chunked(2).forEach { pair ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            pair.forEach { bal ->
                                                val debtorSuggestion = groupSettlements.firstOrNull {
                                                    it.fromName.equals(bal.name, ignoreCase = true)
                                                }
                                                MemberBalanceCard(
                                                    balance = bal,
                                                    language = language,
                                                    onSettleClick = if (bal.netMinor < 0L && debtorSuggestion != null) {
                                                        { settlingSuggestion = debtorSuggestion }
                                                    } else null,
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                            if (pair.size == 1) {
                                                Spacer(Modifier.weight(1f))
                                            }
                                        }
                                    }
                                }

                                // Who Owes Whom (with 2-step confirmation)
                                WhoOwesWhomCard(
                                    settlements = groupSettlements,
                                    language = language,
                                    onSettleClick = { settlingSuggestion = it }
                                )

                                // Recent group entries + Open Full Group Split button
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        s.splitHistoryTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    TextButton(onClick = onOpenGroupSplit) {
                                        Text(s.openFullGroupSplitBtn)
                                    }
                                }

                                if (groupEntries.isEmpty()) {
                                    Text(
                                        s.noSplitBillsHint,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                } else {
                                    groupEntries.take(5).forEach { entry ->
                                        SplitEntryCard(
                                            entry = entry,
                                            totalGroupMembers = selectedGroup.participantNames.size,
                                            language = language,
                                            onEdit = {
                                                if (SplitEntryType.fromWire(entry.entryType) == SplitEntryType.EXPENSE) {
                                                    editingExpense = entry
                                                    showExpenseSheet = true
                                                }
                                            },
                                            onDelete = { pendingDeleteEntry = entry }
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        // Accounts Grid (2-column responsive grid so cards never clip off the right edge)
                        if (scopedAccounts.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                scopedAccounts.chunked(2).forEach { pair ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        pair.forEach { accBal ->
                                            val type = AccountType.fromWire(accBal.account.accountType)
                                            Card(
                                                shape = RoundedCornerShape(20.dp),
                                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)),
                                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(14.dp),
                                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        Surface(
                                                            shape = CircleShape,
                                                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                                                            modifier = Modifier.size(30.dp)
                                                        ) {
                                                            Box(contentAlignment = Alignment.Center) {
                                                                Icon(
                                                                    imageVector = CategoryDefaults.accountIcon(type),
                                                                    contentDescription = accBal.account.name,
                                                                    tint = MaterialTheme.colorScheme.primary,
                                                                    modifier = Modifier.size(16.dp)
                                                                )
                                                            }
                                                        }
                                                        Text(
                                                            text = accBal.account.name,
                                                            style = MaterialTheme.typography.labelMedium,
                                                            fontWeight = FontWeight.Medium,
                                                            maxLines = 2,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                    Text(
                                                        text = MoneyFormatter.formatBdt(accBal.currentBalanceMinor, language),
                                                        style = MaterialTheme.typography.titleMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (accBal.currentBalanceMinor < 0) ExpenseCoral else MaterialTheme.colorScheme.onSurface
                                                    )
                                                    if (accBal.account.accountNumber.isNotBlank()) {
                                                        Text(
                                                            text = MoneyFormatter.maskSensitiveNumber(accBal.account.accountNumber),
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                        if (pair.size == 1) {
                                            Spacer(Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }

                        // Quick Savings & Debts Bento Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable(onClick = onOpenSavings)
                                    .testTag("dashboard_savings_card"),
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = IncomeGreen.copy(alpha = 0.14f),
                                        modifier = Modifier.size(38.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                Icons.Filled.Savings,
                                                contentDescription = s.savingsLabel,
                                                tint = IncomeGreen,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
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
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable(onClick = onOpenDebts)
                                    .testTag("dashboard_debts_card"),
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = AmberAccent.copy(alpha = 0.16f),
                                        modifier = Modifier.size(38.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                Icons.Filled.Handshake,
                                                contentDescription = s.debtsLabel,
                                                tint = AmberAccent,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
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

                        // Quick Group Dining & Bill Split Card (shown only when an active split group exists)
                        if (data.splitGroups.isNotEmpty()) {
                            val activeGroupsCount = data.splitGroups.size
                            val billsCount = data.splitExpenses.count { it.entryType == "expense" }
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable(onClick = onOpenGroupSplit)
                                    .testTag("dashboard_group_split_card"),
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.36f)),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)),
                                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                Icons.Filled.Restaurant,
                                                contentDescription = s.groupSplitTitle,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(s.groupSplitTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text(
                                            "${MoneyFormatter.formatNumber(activeGroupsCount.toLong(), language)} ${s.activeLabel} • ${MoneyFormatter.formatNumber(billsCount.toLong(), language)} ${s.expenseLabel}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }

                        // Budget Overview Card
                        if (budgetStatuses.isNotEmpty()) {
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)),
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
                                                    .height(8.dp)
                                                    .clip(RoundedCornerShape(4.dp))
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Category Donut Chart
                        if (breakdown.isNotEmpty()) {
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)),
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

                        // Recent Transactions Header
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

                        if (filteredTx.isEmpty()) {
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(28.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                                        modifier = Modifier.size(52.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Filled.AccountBalanceWallet,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(26.dp)
                                            )
                                        }
                                    }
                                    Text(s.noTransactionsTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                    Text(s.noTransactionsHint, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                filteredTx.take(10).forEach { tx ->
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
                }
            }
        }
    }
}
