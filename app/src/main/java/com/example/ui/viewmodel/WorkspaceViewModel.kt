package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.ConnectivityObserver
import com.example.core.MoneyFormatter
import com.example.data.model.Account
import com.example.data.model.AccountType
import com.example.data.model.BackupPreview
import com.example.data.model.Budget
import com.example.data.model.Category
import com.example.data.model.DashboardScopeFilter
import com.example.data.model.DatePeriodFilter
import com.example.data.model.DebtDirection
import com.example.data.model.DebtRecord
import com.example.data.model.Family
import com.example.data.model.FamilyMember
import com.example.data.model.JoinRequest
import com.example.data.model.isPersonalWorkspace
import com.example.data.model.SavingsGoal
import com.example.data.model.SplitEntryType
import com.example.data.model.SplitExpense
import com.example.data.model.SplitGroup
import com.example.data.model.SplitMode
import com.example.data.model.SyncState
import com.example.data.model.TransactionRecord
import com.example.data.model.TransactionType
import com.example.data.model.UiState
import com.example.data.model.VisibilityScope
import com.example.data.repository.ExpenseRepository
import com.example.data.repository.SyncSnapshot
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

data class AccountWithBalance(
    val account: Account,
    val currentBalanceMinor: Long
)

data class BudgetStatus(
    val budget: Budget,
    val spentMinor: Long,
    val remainingMinor: Long,
    val percentUsed: Int
)

data class CategoryBreakdownItem(
    val categoryKey: String,
    val categoryName: String,
    val colorHex: String,
    val iconKey: String,
    val amountMinor: Long,
    val sharePercent: Int
)

data class WorkspaceData(
    val family: Family,
    val isPersonalWorkspace: Boolean,
    val isAdmin: Boolean,
    val members: List<FamilyMember>,
    val joinRequests: List<JoinRequest>,
    val accounts: List<AccountWithBalance>,
    val categories: List<Category>,
    val activeTransactions: List<TransactionRecord>,
    val deletedTransactions: List<TransactionRecord>,
    val budgets: List<Budget>,
    val savingsGoals: List<SavingsGoal>,
    val debts: List<DebtRecord>,
    val splitGroups: List<SplitGroup>,
    val splitExpenses: List<SplitExpense>,
    val syncState: SyncState,
    val hasPendingWrites: Boolean
)

class WorkspaceViewModel(
    private val repository: ExpenseRepository?,
    connectivityObserver: ConnectivityObserver?,
    private val currentUserId: String,
    private val familyId: String,
    val isGuestMode: Boolean = false,
    guestPreviewData: WorkspaceData? = null
) : ViewModel() {

    private val _scopeFilter = MutableStateFlow(DashboardScopeFilter.ALL)
    val scopeFilter: StateFlow<DashboardScopeFilter> = _scopeFilter.asStateFlow()

    private val _periodFilter = MutableStateFlow(DatePeriodFilter.MONTH)
    val periodFilter: StateFlow<DatePeriodFilter> = _periodFilter.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _txTypeFilter = MutableStateFlow<TransactionType?>(null)
    val txTypeFilter: StateFlow<TransactionType?> = _txTypeFilter.asStateFlow()

    private val _selectedMonthKey = MutableStateFlow(MoneyFormatter.monthKeyFromMillis(System.currentTimeMillis()))
    val selectedMonthKey: StateFlow<String> = _selectedMonthKey.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    private val _backupPreview = MutableStateFlow<BackupPreview?>(null)
    val backupPreview: StateFlow<BackupPreview?> = _backupPreview.asStateFlow()

    private val _guestLoginPrompt = MutableStateFlow(false)
    val guestLoginPrompt: StateFlow<Boolean> = _guestLoginPrompt.asStateFlow()

    private val _guestWorkspaceFlow = MutableStateFlow<UiState<WorkspaceData>>(
        if (guestPreviewData != null) UiState.Success(guestPreviewData) else UiState.Loading
    )

    fun requestGuestLogin() {
        _guestLoginPrompt.value = true
    }

    fun dismissGuestLoginPrompt() {
        _guestLoginPrompt.value = false
    }

    fun updateGuestPreviewData(data: WorkspaceData) {
        if (isGuestMode) {
            _guestWorkspaceFlow.value = UiState.Success(data)
        }
    }

    val workspaceState: StateFlow<UiState<WorkspaceData>> = if (isGuestMode || repository == null || connectivityObserver == null) {
        _guestWorkspaceFlow.asStateFlow()
    } else {
        val coreStreams = combine(
            repository.observeFamily(familyId),
            repository.observeFamilyMembers(familyId),
            repository.observeAdminJoinRequests(familyId),
            repository.observeAccounts(familyId),
            repository.observeCategories(familyId)
        ) { family, members, requests, accSnap, catSnap ->
            CoreBundle(family, members, requests, accSnap, catSnap)
        }

        val ledgerStreams = combine(
            repository.observeTransactions(familyId),
            repository.observeBudgets(familyId),
            repository.observeSavingsGoals(familyId),
            repository.observeDebts(familyId),
            connectivityObserver.isOnline
        ) { txSnap, budgetSnap, goalSnap, debtSnap, isOnline ->
            LedgerBundle(txSnap, budgetSnap, goalSnap, debtSnap, isOnline)
        }

        val splitStreams = combine(
            repository.observeSplitGroups(familyId),
            repository.observeSplitExpenses(familyId)
        ) { groupSnap, splitSnap ->
            SplitBundle(groupSnap, splitSnap)
        }

        combine(coreStreams, ledgerStreams, splitStreams) { core, ledger, split ->
            val fam = core.family ?: throw IllegalStateException("Workspace unavailable")
            val isPersonal = fam.isPersonalWorkspace()
            val isAdmin = !isPersonal && (currentUserId in fam.adminUids || fam.ownerId == currentUserId)

            val allTx = ledger.txSnap.items
            val activeTx = allTx.filter { !it.deleted }.sortedByDescending { it.occurredAtMillis }
            val deletedTx = allTx.filter { it.deleted }.sortedByDescending { it.occurredAtMillis }

            // Exact integer account balance reconciliation:
            // openingBalance + income - expense + transferIn - transferOut
            val accountsWithBalance = core.accSnap.items.map { acc ->
                var balance = acc.openingBalanceMinor
                for (tx in activeTx) {
                    when (TransactionType.fromWire(tx.type)) {
                        TransactionType.INCOME -> if (tx.accountId == acc.id) balance += tx.amountMinor
                        TransactionType.EXPENSE -> if (tx.accountId == acc.id) balance -= tx.amountMinor
                        TransactionType.TRANSFER -> {
                            if (tx.accountId == acc.id) balance -= tx.amountMinor
                            if (tx.toAccountId == acc.id) balance += tx.amountMinor
                        }
                    }
                }
                AccountWithBalance(account = acc, currentBalanceMinor = balance)
            }.sortedBy { it.account.name }

            val anyPending = core.accSnap.hasPendingWrites ||
                core.catSnap.hasPendingWrites ||
                ledger.txSnap.hasPendingWrites ||
                ledger.budgetSnap.hasPendingWrites ||
                ledger.goalSnap.hasPendingWrites ||
                ledger.debtSnap.hasPendingWrites ||
                split.groupSnap.hasPendingWrites ||
                split.splitSnap.hasPendingWrites

            val syncState = when {
                !ledger.isOnline -> SyncState.OFFLINE
                anyPending -> SyncState.PENDING
                else -> SyncState.SYNCED
            }

            WorkspaceData(
                family = fam,
                isPersonalWorkspace = isPersonal,
                isAdmin = isAdmin,
                members = core.members.filter { it.active },
                joinRequests = core.requests,
                accounts = accountsWithBalance,
                categories = core.catSnap.items.sortedBy { it.name },
                activeTransactions = activeTx,
                deletedTransactions = deletedTx,
                budgets = ledger.budgetSnap.items.filter { it.active },
                savingsGoals = ledger.goalSnap.items.filter { !it.deleted },
                debts = ledger.debtSnap.items.filter { !it.deleted },
                splitGroups = split.groupSnap.items.filter { it.active }.sortedBy { it.name },
                splitExpenses = split.splitSnap.items.filter { !it.deleted }.sortedByDescending { it.occurredAtMillis },
                syncState = syncState,
                hasPendingWrites = anyPending
            )
        }
            .map<WorkspaceData, UiState<WorkspaceData>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing workspace $familyId", rootError)
                emit(UiState.Error(rootError.localizedMessage ?: "Failed to load workspace"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )
    }

    fun setScopeFilter(filter: DashboardScopeFilter) { _scopeFilter.value = filter }
    fun setPeriodFilter(filter: DatePeriodFilter) { _periodFilter.value = filter }
    fun setSearchQuery(query: String) { _searchQuery.value = query }
    fun setTxTypeFilter(type: TransactionType?) { _txTypeFilter.value = type }
    fun setSelectedMonthKey(monthKey: String) { _selectedMonthKey.value = monthKey }
    fun clearFeedback() { _feedbackMessage.value = null }
    fun clearBackupPreview() { _backupPreview.value = null }

    fun filterTransactions(
        list: List<TransactionRecord>,
        scope: DashboardScopeFilter,
        period: DatePeriodFilter
    ): List<TransactionRecord> {
        val startMillis = periodStartMillis(period)
        return list.filter { tx ->
            val matchesScope = when (scope) {
                DashboardScopeFilter.ALL -> true
                DashboardScopeFilter.PERSONAL -> tx.visibility == VisibilityScope.PERSONAL.wire
                DashboardScopeFilter.SHARED -> tx.visibility == VisibilityScope.SHARED.wire
            }
            val matchesPeriod = tx.occurredAtMillis >= startMillis
            matchesScope && matchesPeriod
        }
    }

    fun computeBudgetStatuses(
        budgets: List<Budget>,
        transactions: List<TransactionRecord>,
        monthKey: String
    ): List<BudgetStatus> {
        val monthExpenses = transactions.filter {
            it.type == TransactionType.EXPENSE.wire &&
                MoneyFormatter.monthKeyFromMillis(it.occurredAtMillis) == monthKey
        }
        return budgets.filter { it.monthKey == monthKey }.map { budget ->
            val spent = monthExpenses.filter { tx ->
                val scopeMatch = tx.visibility == budget.visibility
                val catMatch = budget.categoryId == "all" || tx.categoryId == budget.categoryId
                scopeMatch && catMatch
            }.sumOf { it.amountMinor }
            val remaining = budget.limitMinor - spent
            val pct = if (budget.limitMinor > 0L) ((spent * 100L) / budget.limitMinor).toInt() else 0
            BudgetStatus(budget = budget, spentMinor = spent, remainingMinor = remaining, percentUsed = pct)
        }.sortedByDescending { it.percentUsed }
    }

    fun computeCategoryBreakdown(
        transactions: List<TransactionRecord>,
        categories: List<Category>,
        localizedCatName: (String, String) -> String
    ): List<CategoryBreakdownItem> {
        val expenses = transactions.filter { it.type == TransactionType.EXPENSE.wire }
        val total = expenses.sumOf { it.amountMinor }
        if (total <= 0L) return emptyList()
        val catByKey = categories.associateBy { it.key }
        return expenses.groupBy { it.categoryId }
            .map { (catKey, list) ->
                val sum = list.sumOf { it.amountMinor }
                val cat = catByKey[catKey]
                CategoryBreakdownItem(
                    categoryKey = catKey,
                    categoryName = localizedCatName(catKey, cat?.name ?: catKey),
                    colorHex = cat?.colorHex ?: "#64748B",
                    iconKey = cat?.iconKey ?: "category",
                    amountMinor = sum,
                    sharePercent = ((sum * 100L) / total).toInt().coerceIn(1, 100)
                )
            }
            .sortedByDescending { it.amountMinor }
    }

    // --- MUTATIONS ---

    private fun requireAuthenticated(): ExpenseRepository? {
        if (isGuestMode || repository == null) {
            _guestLoginPrompt.value = true
            return null
        }
        return repository
    }

    fun saveTransaction(
        family: Family,
        existingId: String?,
        type: TransactionType,
        amountMinor: Long,
        categoryId: String,
        accountId: String,
        toAccountId: String?,
        paymentMethod: String,
        occurredAtMillis: Long,
        note: String,
        visibility: VisibilityScope,
        referenceNumber: String = ""
    ) {
        val repo = requireAuthenticated() ?: return
        viewModelScope.launch {
            val res = repo.saveTransaction(
                family, existingId, type, amountMinor, categoryId,
                accountId, toAccountId, paymentMethod, occurredAtMillis, note, visibility, referenceNumber
            )
            res.onFailure { _feedbackMessage.value = it.localizedMessage ?: "Failed to save" }
        }
    }

    fun softDeleteTransaction(txId: String) {
        val repo = requireAuthenticated() ?: return
        viewModelScope.launch {
            val res = repo.setTransactionDeleted(familyId, txId, true)
            res.onFailure { _feedbackMessage.value = it.localizedMessage }
        }
    }

    fun restoreTransaction(txId: String) {
        val repo = requireAuthenticated() ?: return
        viewModelScope.launch {
            val res = repo.setTransactionDeleted(familyId, txId, false)
            res.onFailure { _feedbackMessage.value = it.localizedMessage }
        }
    }

    fun permanentlyDeleteTransaction(txId: String) {
        val repo = requireAuthenticated() ?: return
        viewModelScope.launch {
            val res = repo.permanentlyDeleteTransaction(familyId, txId)
            res.onFailure { _feedbackMessage.value = it.localizedMessage }
        }
    }

    fun restoreTransactions(
        txIds: List<String>,
        successMessage: String? = null,
        onComplete: (Boolean) -> Unit = {}
    ) {
        val repo = requireAuthenticated() ?: run {
            onComplete(false)
            return
        }
        viewModelScope.launch {
            val res = repo.restoreTransactions(familyId, txIds)
            res.onSuccess {
                if (!successMessage.isNullOrBlank()) {
                    _feedbackMessage.value = successMessage
                }
                onComplete(true)
            }.onFailure {
                _feedbackMessage.value = it.localizedMessage
                onComplete(false)
            }
        }
    }

    fun permanentlyDeleteTransactions(
        txIds: List<String>,
        successMessage: String? = null,
        onComplete: (Boolean) -> Unit = {}
    ) {
        val repo = requireAuthenticated() ?: run {
            onComplete(false)
            return
        }
        viewModelScope.launch {
            val res = repo.permanentlyDeleteTransactions(familyId, txIds)
            res.onSuccess {
                if (!successMessage.isNullOrBlank()) {
                    _feedbackMessage.value = successMessage
                }
                onComplete(true)
            }.onFailure {
                _feedbackMessage.value = it.localizedMessage
                onComplete(false)
            }
        }
    }

    fun saveAccount(
        family: Family,
        existingId: String?,
        name: String,
        type: AccountType,
        openingBalanceMinor: Long,
        visibility: VisibilityScope,
        active: Boolean = true,
        accountNumber: String = ""
    ) {
        val repo = requireAuthenticated() ?: return
        viewModelScope.launch {
            val res = repo.saveAccount(family, existingId, name, type, openingBalanceMinor, visibility, active, accountNumber)
            res.onFailure { _feedbackMessage.value = it.localizedMessage }
        }
    }

    fun saveCategory(
        family: Family,
        existingId: String?,
        name: String,
        categoryType: String,
        iconKey: String,
        colorHex: String,
        visibility: VisibilityScope,
        active: Boolean = true
    ) {
        val repo = requireAuthenticated() ?: return
        viewModelScope.launch {
            val res = repo.saveCategory(family, existingId, name, categoryType, iconKey, colorHex, visibility, active)
            res.onFailure { _feedbackMessage.value = it.localizedMessage }
        }
    }

    fun saveBudget(
        family: Family,
        existingId: String?,
        categoryId: String,
        monthKey: String,
        limitMinor: Long,
        warningPercent: Long,
        visibility: VisibilityScope
    ) {
        val repo = requireAuthenticated() ?: return
        viewModelScope.launch {
            val res = repo.saveBudget(family, existingId, categoryId, monthKey, limitMinor, warningPercent, visibility)
            res.onFailure { _feedbackMessage.value = it.localizedMessage }
        }
    }

    fun deleteBudget(budgetId: String) {
        val repo = requireAuthenticated() ?: return
        viewModelScope.launch {
            val res = repo.deleteBudget(familyId, budgetId)
            res.onFailure { _feedbackMessage.value = it.localizedMessage }
        }
    }

    fun saveSavingsGoal(
        family: Family,
        title: String,
        targetMinor: Long,
        initialSavedMinor: Long,
        accountId: String?,
        visibility: VisibilityScope
    ) {
        val repo = requireAuthenticated() ?: return
        viewModelScope.launch {
            val res = repo.saveSavingsGoal(family, title, targetMinor, initialSavedMinor, accountId, visibility)
            res.onFailure { _feedbackMessage.value = it.localizedMessage }
        }
    }

    fun contributeToGoal(goal: SavingsGoal, amountMinor: Long) {
        val repo = requireAuthenticated() ?: return
        viewModelScope.launch {
            val res = repo.contributeToSavingsGoal(familyId, goal, amountMinor)
            res.onFailure { _feedbackMessage.value = it.localizedMessage }
        }
    }

    fun deleteGoal(goalId: String) {
        val repo = requireAuthenticated() ?: return
        viewModelScope.launch {
            val res = repo.deleteSavingsGoal(familyId, goalId)
            res.onFailure { _feedbackMessage.value = it.localizedMessage }
        }
    }

    fun saveDebt(
        family: Family,
        direction: DebtDirection,
        personName: String,
        principalMinor: Long,
        note: String,
        dueDateMillis: Long?,
        visibility: VisibilityScope
    ) {
        val repo = requireAuthenticated() ?: return
        viewModelScope.launch {
            val res = repo.saveDebt(family, direction, personName, principalMinor, note, dueDateMillis, visibility)
            res.onFailure { _feedbackMessage.value = it.localizedMessage }
        }
    }

    fun repayDebt(debt: DebtRecord, amountMinor: Long) {
        val repo = requireAuthenticated() ?: return
        viewModelScope.launch {
            val res = repo.recordDebtPayment(familyId, debt, amountMinor)
            res.onFailure { _feedbackMessage.value = it.localizedMessage }
        }
    }

    fun deleteDebt(debtId: String) {
        val repo = requireAuthenticated() ?: return
        viewModelScope.launch {
            val res = repo.deleteDebt(familyId, debtId)
            res.onFailure { _feedbackMessage.value = it.localizedMessage }
        }
    }

    fun saveSplitGroup(
        family: Family,
        existingId: String?,
        name: String,
        participantNames: List<String>,
        visibility: VisibilityScope,
        onCreated: (String) -> Unit = {}
    ) {
        val repo = requireAuthenticated() ?: return
        viewModelScope.launch {
            val res = repo.saveSplitGroup(family, existingId, name, participantNames, visibility)
            res.onSuccess { groupId -> onCreated(groupId) }
                .onFailure { _feedbackMessage.value = it.localizedMessage }
        }
    }

    fun archiveSplitGroup(groupId: String) {
        val repo = requireAuthenticated() ?: return
        viewModelScope.launch {
            val res = repo.archiveSplitGroup(familyId, groupId)
            res.onFailure { _feedbackMessage.value = it.localizedMessage }
        }
    }

    fun makeSplitGroupShared(family: Family, group: SplitGroup, entries: List<SplitExpense>) {
        val repo = requireAuthenticated() ?: return
        viewModelScope.launch {
            val res = repo.shareSplitGroupWithMembers(family, group, entries)
            res.onFailure { _feedbackMessage.value = it.localizedMessage }
        }
    }

    fun saveSplitExpense(
        family: Family,
        existingId: String?,
        groupId: String,
        title: String,
        amountMinor: Long,
        paidByName: String,
        participantNames: List<String>,
        participantSharesMinor: List<Long>,
        splitMode: SplitMode,
        occurredAtMillis: Long,
        note: String,
        visibility: VisibilityScope,
        alsoRecordAccountId: String? = null,
        payerNames: List<String> = emptyList(),
        payerAmountsMinor: List<Long> = emptyList()
    ) {
        val repo = requireAuthenticated() ?: return
        viewModelScope.launch {
            val res = repo.saveSplitExpense(
                family = family,
                existingId = existingId,
                groupId = groupId,
                entryType = SplitEntryType.EXPENSE,
                title = title,
                amountMinor = amountMinor,
                paidByName = paidByName,
                participantNames = participantNames,
                participantSharesMinor = participantSharesMinor,
                splitMode = splitMode,
                occurredAtMillis = occurredAtMillis,
                note = note,
                visibility = visibility,
                payerNames = payerNames,
                payerAmountsMinor = payerAmountsMinor
            )
            res.onSuccess {
                if (existingId == null && !alsoRecordAccountId.isNullOrBlank()) {
                    val payerSummary = if (payerNames.size > 1) payerNames.joinToString(", ") else paidByName
                    repo.saveTransaction(
                        family = family,
                        existingId = null,
                        type = TransactionType.EXPENSE,
                        amountMinor = amountMinor,
                        categoryId = "food",
                        accountId = alsoRecordAccountId,
                        toAccountId = null,
                        paymentMethod = "Split",
                        occurredAtMillis = occurredAtMillis,
                        note = "$title ($payerSummary)",
                        visibility = visibility
                    )
                }
            }.onFailure { _feedbackMessage.value = it.localizedMessage }
        }
    }

    fun recordSplitSettlement(
        family: Family,
        groupId: String,
        fromName: String,
        toName: String,
        amountMinor: Long,
        visibility: VisibilityScope,
        settlementTitle: String,
        note: String = "$fromName -> $toName"
    ) {
        val repo = requireAuthenticated() ?: return
        viewModelScope.launch {
            val res = repo.saveSplitExpense(
                family = family,
                existingId = null,
                groupId = groupId,
                entryType = SplitEntryType.SETTLEMENT,
                title = settlementTitle,
                amountMinor = amountMinor,
                paidByName = fromName,
                participantNames = listOf(toName),
                participantSharesMinor = listOf(amountMinor),
                splitMode = SplitMode.CUSTOM,
                occurredAtMillis = System.currentTimeMillis(),
                note = note.ifBlank { "$fromName -> $toName" },
                visibility = visibility
            )
            res.onFailure { _feedbackMessage.value = it.localizedMessage }
        }
    }

    fun deleteSplitExpense(expenseId: String) {
        val repo = requireAuthenticated() ?: return
        viewModelScope.launch {
            val res = repo.softDeleteSplitExpense(familyId, expenseId)
            res.onFailure { _feedbackMessage.value = it.localizedMessage }
        }
    }

    fun approveJoinRequest(family: Family, req: JoinRequest) {
        val repo = requireAuthenticated() ?: return
        viewModelScope.launch {
            val res = repo.approveJoinRequest(family, req)
            res.onFailure { _feedbackMessage.value = it.localizedMessage }
        }
    }

    fun rejectJoinRequest(requesterUid: String) {
        val repo = requireAuthenticated() ?: return
        viewModelScope.launch {
            val res = repo.rejectJoinRequest(familyId, requesterUid)
            res.onFailure { _feedbackMessage.value = it.localizedMessage }
        }
    }

    fun removeMember(family: Family, targetUid: String) {
        val repo = requireAuthenticated() ?: return
        viewModelScope.launch {
            val res = repo.removeFamilyMember(family, targetUid)
            res.onFailure { _feedbackMessage.value = it.localizedMessage }
        }
    }

    fun updateMemberRole(family: Family, targetUid: String, makeAdmin: Boolean) {
        val repo = requireAuthenticated() ?: return
        viewModelScope.launch {
            val res = repo.updateMemberRole(family, targetUid, makeAdmin)
            res.onFailure { _feedbackMessage.value = it.localizedMessage }
        }
    }

    fun showFeedback(message: String) {
        _feedbackMessage.value = message
    }

    fun regenerateInviteCode(family: Family) {
        val repo = requireAuthenticated() ?: return
        viewModelScope.launch {
            val res = repo.regenerateInviteCode(family)
            res.onFailure { _feedbackMessage.value = it.localizedMessage }
        }
    }

    fun buildJsonBackup(data: WorkspaceData): String {
        val repo = requireAuthenticated() ?: return ""
        return repo.exportBackupJson(
            family = data.family,
            accounts = data.accounts.map { it.account },
            categories = data.categories,
            transactions = data.activeTransactions + data.deletedTransactions,
            budgets = data.budgets,
            goals = data.savingsGoals,
            debts = data.debts
        )
    }

    fun buildCsvExport(data: WorkspaceData, includeNumbers: Boolean = false): String {
        val repo = requireAuthenticated() ?: return ""
        return repo.exportTransactionsCsv(
            transactions = data.activeTransactions,
            accounts = data.accounts.map { it.account },
            categories = data.categories,
            includeNumbers = includeNumbers
        )
    }

    fun previewBackupJson(rawJson: String) {
        val repo = requireAuthenticated() ?: return
        repo.parseBackupPreview(rawJson)
            .onSuccess { _backupPreview.value = it }
            .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Invalid backup JSON" }
    }

    fun confirmRestore(family: Family, rawJson: String) {
        val repo = requireAuthenticated() ?: return
        viewModelScope.launch {
            val res = repo.restoreFromBackupJson(family, rawJson)
            _backupPreview.value = null
            res.onSuccess { count -> _feedbackMessage.value = "Restored $count items" }
                .onFailure { _feedbackMessage.value = it.localizedMessage }
        }
    }

    private fun periodStartMillis(period: DatePeriodFilter): Long {
        if (period == DatePeriodFilter.ALL) return 0L
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        when (period) {
            DatePeriodFilter.TODAY -> {}
            DatePeriodFilter.WEEK -> cal.add(Calendar.DAY_OF_YEAR, -6)
            DatePeriodFilter.MONTH -> cal.set(Calendar.DAY_OF_MONTH, 1)
            DatePeriodFilter.YEAR -> cal.set(Calendar.DAY_OF_YEAR, 1)
            DatePeriodFilter.ALL -> return 0L
        }
        return cal.timeInMillis
    }

    private data class CoreBundle(
        val family: Family?,
        val members: List<FamilyMember>,
        val requests: List<JoinRequest>,
        val accSnap: SyncSnapshot<Account>,
        val catSnap: SyncSnapshot<Category>
    )

    private data class LedgerBundle(
        val txSnap: SyncSnapshot<TransactionRecord>,
        val budgetSnap: SyncSnapshot<Budget>,
        val goalSnap: SyncSnapshot<SavingsGoal>,
        val debtSnap: SyncSnapshot<DebtRecord>,
        val isOnline: Boolean
    )

    private data class SplitBundle(
        val groupSnap: SyncSnapshot<SplitGroup>,
        val splitSnap: SyncSnapshot<SplitExpense>
    )

    private companion object {
        const val TAG = "WorkspaceVM"
    }
}
