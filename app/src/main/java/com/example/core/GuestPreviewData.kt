package com.example.core

import com.example.data.model.Account
import com.example.data.model.AccountType
import com.example.data.model.Budget
import com.example.data.model.Category
import com.example.data.model.DebtDirection
import com.example.data.model.DebtRecord
import com.example.data.model.Family
import com.example.data.model.FamilyMember
import com.example.data.model.SavingsGoal
import com.example.data.model.SplitEntryType
import com.example.data.model.SplitExpense
import com.example.data.model.SplitGroup
import com.example.data.model.SplitMode
import com.example.data.model.SyncState
import com.example.data.model.TransactionRecord
import com.example.data.model.TransactionType
import com.example.data.model.VisibilityScope
import com.example.ui.viewmodel.AccountWithBalance
import com.example.ui.viewmodel.WorkspaceData

object GuestPreviewData {

    const val GUEST_UID = "guest_preview_user"
    const val GUEST_FAMILY_ID = "guest_preview_family"

    fun build(language: AppLanguage): WorkspaceData {
        val now = System.currentTimeMillis()
        val hour = 60L * 60L * 1000L
        val day = 24L * hour
        val monthKey = MoneyFormatter.monthKeyFromMillis(now)
        val isBn = language == AppLanguage.BN

        val family = Family(
            id = GUEST_FAMILY_ID,
            name = if (isBn) "গেস্ট ডেমো পরিবার" else "Guest Demo Workspace",
            ownerId = GUEST_UID,
            inviteCode = "DEMO2026",
            memberUids = listOf(GUEST_UID),
            adminUids = listOf(GUEST_UID)
        )

        val members = listOf(
            FamilyMember(
                id = GUEST_UID,
                userId = GUEST_UID,
                familyId = GUEST_FAMILY_ID,
                displayName = if (isBn) "গেস্ট ব্যবহারকারী" else "Guest User",
                role = "member",
                memberUids = listOf(GUEST_UID),
                active = true
            ),
            FamilyMember(
                id = "guest_m2",
                userId = "guest_m2",
                familyId = GUEST_FAMILY_ID,
                displayName = if (isBn) "করিম" else "Karim",
                role = "member",
                memberUids = listOf(GUEST_UID),
                active = true
            ),
            FamilyMember(
                id = "guest_m3",
                userId = "guest_m3",
                familyId = GUEST_FAMILY_ID,
                displayName = if (isBn) "রহিম" else "Rahim",
                role = "member",
                memberUids = listOf(GUEST_UID),
                active = true
            )
        )

        val cashAcc = Account(
            id = "guest_acc_cash",
            familyId = GUEST_FAMILY_ID,
            name = if (isBn) "নগদ (Cash)" else "Cash",
            accountType = AccountType.CASH.wire,
            openingBalanceMinor = 4_500_00L,
            visibility = VisibilityScope.PERSONAL.wire,
            active = true,
            createdBy = GUEST_UID
        )
        val bkashAcc = Account(
            id = "guest_acc_bkash",
            familyId = GUEST_FAMILY_ID,
            name = if (isBn) "বিকাশ" else "bKash",
            accountType = AccountType.BKASH.wire,
            accountNumber = "017XX-XXX890",
            openingBalanceMinor = 6_200_00L,
            visibility = VisibilityScope.PERSONAL.wire,
            active = true,
            createdBy = GUEST_UID
        )
        val bankAcc = Account(
            id = "guest_acc_bank",
            familyId = GUEST_FAMILY_ID,
            name = if (isBn) "ব্যাংক" else "Bank",
            accountType = AccountType.BANK.wire,
            accountNumber = "AC •••• 4521",
            openingBalanceMinor = 15_000_00L,
            visibility = VisibilityScope.SHARED.wire,
            active = true,
            createdBy = GUEST_UID
        )

        val categories = CategoryDefaults.starterCategories.map { seed ->
            Category(
                id = "guest_cat_${seed.key}",
                familyId = GUEST_FAMILY_ID,
                key = seed.key,
                name = seed.nameBn,
                categoryType = seed.type,
                iconKey = seed.iconKey,
                colorHex = seed.colorHex,
                visibility = VisibilityScope.PERSONAL.wire,
                active = true,
                builtIn = true,
                createdBy = GUEST_UID
            )
        }

        val transactions = listOf(
            TransactionRecord(
                id = "g_tx_1",
                familyId = GUEST_FAMILY_ID,
                type = TransactionType.INCOME.wire,
                amountMinor = 32_000_00L,
                categoryId = "salary",
                accountId = bankAcc.id,
                occurredAtMillis = now - 4 * day,
                note = if (isBn) "মাসিক বেতন" else "Monthly salary",
                visibility = VisibilityScope.PERSONAL.wire,
                createdBy = GUEST_UID
            ),
            TransactionRecord(
                id = "g_tx_2",
                familyId = GUEST_FAMILY_ID,
                type = TransactionType.INCOME.wire,
                amountMinor = 7_500_00L,
                categoryId = "business",
                accountId = bkashAcc.id,
                occurredAtMillis = now - 2 * day,
                note = if (isBn) "ফ্রিল্যান্স প্রজেক্ট" else "Freelance project",
                visibility = VisibilityScope.PERSONAL.wire,
                createdBy = GUEST_UID
            ),
            TransactionRecord(
                id = "g_tx_3",
                familyId = GUEST_FAMILY_ID,
                type = TransactionType.EXPENSE.wire,
                amountMinor = 12_000_00L,
                categoryId = "rent",
                accountId = bankAcc.id,
                occurredAtMillis = now - 3 * day,
                note = if (isBn) "বাসা ভাড়া" else "Monthly house rent",
                visibility = VisibilityScope.SHARED.wire,
                createdBy = GUEST_UID
            ),
            TransactionRecord(
                id = "g_tx_4",
                familyId = GUEST_FAMILY_ID,
                type = TransactionType.EXPENSE.wire,
                amountMinor = 2_450_00L,
                categoryId = "groceries",
                accountId = bkashAcc.id,
                occurredAtMillis = now - 5 * hour,
                note = if (isBn) "সাপ্তাহিক বাজার" else "Weekly groceries",
                visibility = VisibilityScope.SHARED.wire,
                createdBy = GUEST_UID
            ),
            TransactionRecord(
                id = "g_tx_5",
                familyId = GUEST_FAMILY_ID,
                type = TransactionType.EXPENSE.wire,
                amountMinor = 650_00L,
                categoryId = "mobile_internet",
                accountId = bkashAcc.id,
                occurredAtMillis = now - 1 * day,
                note = if (isBn) "ওয়াইফাই ও মোবাইল প্যাক" else "Wi-Fi & mobile data",
                visibility = VisibilityScope.PERSONAL.wire,
                createdBy = GUEST_UID
            ),
            TransactionRecord(
                id = "g_tx_6",
                familyId = GUEST_FAMILY_ID,
                type = TransactionType.EXPENSE.wire,
                amountMinor = 480_00L,
                categoryId = "food",
                accountId = cashAcc.id,
                occurredAtMillis = now - 2 * hour,
                note = if (isBn) "দুপুরের খাবার ও চা" else "Lunch & snacks",
                visibility = VisibilityScope.PERSONAL.wire,
                createdBy = GUEST_UID
            ),
            TransactionRecord(
                id = "g_tx_7",
                familyId = GUEST_FAMILY_ID,
                type = TransactionType.EXPENSE.wire,
                amountMinor = 320_00L,
                categoryId = "transport",
                accountId = cashAcc.id,
                occurredAtMillis = now - 30 * 60 * 1000L,
                note = if (isBn) "যাতায়াত ভাড়া" else "Metro & commute",
                visibility = VisibilityScope.PERSONAL.wire,
                createdBy = GUEST_UID
            )
        )

        val rawAccounts = listOf(cashAcc, bkashAcc, bankAcc)
        val accountsWithBalance = rawAccounts.map { acc ->
            var balance = acc.openingBalanceMinor
            for (tx in transactions) {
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
        }

        val budgets = listOf(
            Budget(
                id = "g_budget_food",
                familyId = GUEST_FAMILY_ID,
                categoryId = "food",
                monthKey = monthKey,
                limitMinor = 3_500_00L,
                warningPercent = 80L,
                visibility = VisibilityScope.PERSONAL.wire,
                active = true
            ),
            Budget(
                id = "g_budget_groceries",
                familyId = GUEST_FAMILY_ID,
                categoryId = "groceries",
                monthKey = monthKey,
                limitMinor = 4_000_00L,
                warningPercent = 80L,
                visibility = VisibilityScope.SHARED.wire,
                active = true
            ),
            Budget(
                id = "g_budget_rent",
                familyId = GUEST_FAMILY_ID,
                categoryId = "rent",
                monthKey = monthKey,
                limitMinor = 12_000_00L,
                warningPercent = 80L,
                visibility = VisibilityScope.SHARED.wire,
                active = true
            )
        )

        val savingsGoals = listOf(
            SavingsGoal(
                id = "g_goal_1",
                familyId = GUEST_FAMILY_ID,
                title = if (isBn) "জরুরি সঞ্চয় তহবিল" else "Emergency Savings Fund",
                targetMinor = 50_000_00L,
                savedMinor = 21_500_00L,
                visibility = VisibilityScope.PERSONAL.wire,
                createdBy = GUEST_UID
            )
        )

        val debts = listOf(
            DebtRecord(
                id = "g_debt_1",
                familyId = GUEST_FAMILY_ID,
                direction = DebtDirection.LENT.wire,
                personName = if (isBn) "করিম" else "Karim",
                principalMinor = 2_000_00L,
                paidMinor = 500_00L,
                note = if (isBn) "বন্ধু ধার নিয়েছিল" else "Friend loan",
                visibility = VisibilityScope.PERSONAL.wire,
                createdBy = GUEST_UID
            ),
            DebtRecord(
                id = "g_debt_2",
                familyId = GUEST_FAMILY_ID,
                direction = DebtDirection.BORROWED.wire,
                personName = if (isBn) "রহিম" else "Rahim",
                principalMinor = 800_00L,
                paidMinor = 0L,
                note = if (isBn) "ট্যুরের টিকিট" else "Trip ticket",
                visibility = VisibilityScope.PERSONAL.wire,
                createdBy = GUEST_UID
            )
        )

        val splitGroup = SplitGroup(
            id = "g_split_grp_1",
            familyId = GUEST_FAMILY_ID,
            name = if (isBn) "মেস ও দুপুরের খাবার" else "Mess & Lunch Group",
            participantNames = if (isBn) listOf("সাইফুল", "করিম", "রহিম", "আরিফ") else listOf("Saiful", "Karim", "Rahim", "Arif"),
            visibility = VisibilityScope.SHARED.wire,
            active = true,
            createdBy = GUEST_UID
        )

        val participants = splitGroup.participantNames
        val splitExpenses = listOf(
            SplitExpense(
                id = "g_split_exp_1",
                familyId = GUEST_FAMILY_ID,
                groupId = splitGroup.id,
                entryType = SplitEntryType.EXPENSE.wire,
                title = if (isBn) "সাপ্তাহিক মেস বাজার" else "Weekly Mess Market",
                amountMinor = 2_400_00L,
                paidByName = participants[0],
                participantNames = participants,
                participantSharesMinor = listOf(600_00L, 600_00L, 600_00L, 600_00L),
                splitMode = SplitMode.EQUAL.wire,
                occurredAtMillis = now - 1 * day,
                visibility = VisibilityScope.SHARED.wire,
                createdBy = GUEST_UID
            ),
            SplitExpense(
                id = "g_split_exp_2",
                familyId = GUEST_FAMILY_ID,
                groupId = splitGroup.id,
                entryType = SplitEntryType.EXPENSE.wire,
                title = if (isBn) "রাতের খাবার" else "Dinner Bill",
                amountMinor = 1_200_00L,
                paidByName = participants[1],
                participantNames = listOf(participants[0], participants[1], participants[2]),
                participantSharesMinor = listOf(400_00L, 400_00L, 400_00L),
                splitMode = SplitMode.EQUAL.wire,
                occurredAtMillis = now - 4 * hour,
                visibility = VisibilityScope.SHARED.wire,
                createdBy = GUEST_UID
            )
        )

        return WorkspaceData(
            family = family,
            isPersonalWorkspace = false,
            isAdmin = false,
            members = members,
            joinRequests = emptyList(),
            accounts = accountsWithBalance,
            categories = categories,
            activeTransactions = transactions,
            deletedTransactions = emptyList(),
            budgets = budgets,
            savingsGoals = savingsGoals,
            debts = debts,
            splitGroups = listOf(splitGroup),
            splitExpenses = splitExpenses,
            syncState = SyncState.SYNCED,
            hasPendingWrites = false
        )
    }
}
