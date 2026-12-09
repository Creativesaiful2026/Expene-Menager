package com.example.core

import com.example.data.model.SplitEntryType
import com.example.data.model.SplitExpense
import com.example.data.model.SplitMemberBalance
import com.example.data.model.SplitSettlementSuggestion

object SplitCalculator {

    /**
     * Splits [totalMinor] across [count] participants using exact integer division.
     * Any remainder paisa is distributed +1 to the earliest participants so sum() == totalMinor always.
     */
    fun computeEqualShares(totalMinor: Long, count: Int): List<Long> {
        if (count <= 0 || totalMinor < 0L) return emptyList()
        val base = totalMinor / count
        val remainder = (totalMinor % count).toInt()
        return List(count) { idx ->
            if (idx < remainder) base + 1L else base
        }
    }

    /**
     * Parses comma-, newline-, or semicolon-separated participant names cleanly.
     */
    fun parseParticipantNames(raw: String, existing: List<String> = emptyList()): List<String> {
        val seen = linkedMapOf<String, String>()
        existing.forEach { name ->
            val trimmed = name.trim().take(80)
            if (trimmed.isNotEmpty()) {
                seen.putIfAbsent(trimmed.lowercase(), trimmed)
            }
        }
        raw.split(',', '\n', ';', '।').forEach { token ->
            val trimmed = token.trim().take(80)
            if (trimmed.isNotEmpty()) {
                seen.putIfAbsent(trimmed.lowercase(), trimmed)
            }
        }
        return seen.values.take(20)
    }

    /**
     * Computes paid, share, settlements, and net balance per participant.
     * Positive netMinor means the person is owed money (পাওনা).
     * Negative netMinor means the person owes money (দেনা).
     */
    fun computeGroupBalances(
        groupParticipants: List<String>,
        entries: List<SplitExpense>
    ): List<SplitMemberBalance> {
        val orderedNames = linkedMapOf<String, String>()
        groupParticipants.forEach { p ->
            val trimmed = p.trim()
            if (trimmed.isNotEmpty()) orderedNames.putIfAbsent(trimmed.lowercase(), trimmed)
        }
        entries.filter { !it.deleted }.forEach { entry ->
            val payer = entry.paidByName.trim()
            if (payer.isNotEmpty() && entry.payerNames.isEmpty()) {
                orderedNames.putIfAbsent(payer.lowercase(), payer)
            }
            entry.payerNames.forEach { p ->
                val trimmed = p.trim()
                if (trimmed.isNotEmpty()) orderedNames.putIfAbsent(trimmed.lowercase(), trimmed)
            }
            entry.participantNames.forEach { part ->
                val trimmed = part.trim()
                if (trimmed.isNotEmpty()) orderedNames.putIfAbsent(trimmed.lowercase(), trimmed)
            }
        }

        val paidMap = mutableMapOf<String, Long>()
        val shareMap = mutableMapOf<String, Long>()
        val settledPaidMap = mutableMapOf<String, Long>()
        val settledReceivedMap = mutableMapOf<String, Long>()

        entries.filter { !it.deleted }.forEach { entry ->
            val payerKey = entry.paidByName.trim().lowercase()
            when (SplitEntryType.fromWire(entry.entryType)) {
                SplitEntryType.EXPENSE -> {
                    if (entry.payerNames.isNotEmpty() && entry.payerNames.size == entry.payerAmountsMinor.size) {
                        entry.payerNames.forEachIndexed { idx, pName ->
                            val key = pName.trim().lowercase()
                            val paidAmt = entry.payerAmountsMinor.getOrNull(idx) ?: 0L
                            if (key.isNotEmpty() && paidAmt > 0L) {
                                paidMap[key] = (paidMap[key] ?: 0L) + paidAmt
                            }
                        }
                    } else if (payerKey.isNotEmpty()) {
                        paidMap[payerKey] = (paidMap[payerKey] ?: 0L) + entry.amountMinor
                    }
                    entry.participantNames.forEachIndexed { idx, partName ->
                        val key = partName.trim().lowercase()
                        val share = entry.participantSharesMinor.getOrNull(idx) ?: 0L
                        if (key.isNotEmpty() && share > 0L) {
                            shareMap[key] = (shareMap[key] ?: 0L) + share
                        }
                    }
                }
                SplitEntryType.SETTLEMENT -> {
                    val recipientKey = entry.participantNames.firstOrNull()?.trim()?.lowercase().orEmpty()
                    if (payerKey.isNotEmpty() && recipientKey.isNotEmpty() && payerKey != recipientKey) {
                        settledPaidMap[payerKey] = (settledPaidMap[payerKey] ?: 0L) + entry.amountMinor
                        settledReceivedMap[recipientKey] = (settledReceivedMap[recipientKey] ?: 0L) + entry.amountMinor
                    }
                }
            }
        }

        return orderedNames.entries.map { (key, displayName) ->
            val paid = paidMap[key] ?: 0L
            val share = shareMap[key] ?: 0L
            val sPaid = settledPaidMap[key] ?: 0L
            val sReceived = settledReceivedMap[key] ?: 0L
            val net = (paid - share) + sPaid - sReceived
            SplitMemberBalance(
                name = displayName,
                paidMinor = paid,
                shareMinor = share,
                settlementPaidMinor = sPaid,
                settlementReceivedMinor = sReceived,
                netMinor = net
            )
        }
    }

    /**
     * Formats single or multiple payers concisely for UI display.
     */
    fun formatPayersDisplay(entry: SplitExpense, language: AppLanguage): String {
        if (entry.payerNames.isNotEmpty() && entry.payerNames.size == entry.payerAmountsMinor.size) {
            val activePayers = entry.payerNames.zip(entry.payerAmountsMinor).filter { it.second > 0L }
            if (activePayers.size > 1) {
                return activePayers.joinToString(", ") { (name, amt) ->
                    "$name (${MoneyFormatter.formatBdt(amt, language)})"
                }
            } else if (activePayers.size == 1) {
                return activePayers.first().first
            }
        }
        return entry.paidByName
    }

    /**
     * Generates a clean WhatsApp/Messenger-friendly summary so all group members can view balances.
     */
    fun buildGroupShareSummary(
        groupName: String,
        balances: List<SplitMemberBalance>,
        settlements: List<SplitSettlementSuggestion>,
        totalSpendMinor: Long,
        language: AppLanguage,
        familyInviteCode: String = ""
    ): String = buildString {
        if (language == AppLanguage.BN) {
            appendLine("📊 গ্রুপ হিসাব: $groupName")
            appendLine("মোট খরচ: ${MoneyFormatter.formatBdt(totalSpendMinor, language)}")
            appendLine()
            appendLine("সদস্যদের নিট হিসাব:")
            balances.forEach { b ->
                val status = when {
                    b.netMinor > 0L -> "পাবে ${MoneyFormatter.formatBdt(b.netMinor, language)}"
                    b.netMinor < 0L -> "দেবে ${MoneyFormatter.formatBdt(-b.netMinor, language)}"
                    else -> "সমান"
                }
                appendLine("• ${b.name}: দিয়েছে ${MoneyFormatter.formatBdt(b.paidMinor, language)} | অংশ ${MoneyFormatter.formatBdt(b.shareMinor, language)} ➔ $status")
            }
            if (settlements.isNotEmpty()) {
                appendLine()
                appendLine("কে কাকে কত দেবে:")
                settlements.forEach { sug ->
                    appendLine("• ${sug.fromName} ➔ ${sug.toName}: ${MoneyFormatter.formatBdt(sug.amountMinor, language)}")
                }
            } else {
                appendLine()
                appendLine("সবার হিসাব পরিশোধিত আছে।")
            }
            if (familyInviteCode.isNotBlank()) {
                appendLine()
                appendLine("Expense Manager অ্যাপে লাইভ হিসাব দেখতে ফ্যামিলি কোড ব্যবহার করুন: $familyInviteCode")
            }
        } else {
            appendLine("📊 Group Account: $groupName")
            appendLine("Total Spend: ${MoneyFormatter.formatBdt(totalSpendMinor, language)}")
            appendLine()
            appendLine("Net Balances:")
            balances.forEach { b ->
                val status = when {
                    b.netMinor > 0L -> "Gets ${MoneyFormatter.formatBdt(b.netMinor, language)}"
                    b.netMinor < 0L -> "Owes ${MoneyFormatter.formatBdt(-b.netMinor, language)}"
                    else -> "Settled"
                }
                appendLine("• ${b.name}: Paid ${MoneyFormatter.formatBdt(b.paidMinor, language)} | Share ${MoneyFormatter.formatBdt(b.shareMinor, language)} ➔ $status")
            }
            if (settlements.isNotEmpty()) {
                appendLine()
                appendLine("Who Owes Whom:")
                settlements.forEach { sug ->
                    appendLine("• ${sug.fromName} ➔ ${sug.toName}: ${MoneyFormatter.formatBdt(sug.amountMinor, language)}")
                }
            } else {
                appendLine()
                appendLine("All settled!")
            }
            if (familyInviteCode.isNotBlank()) {
                appendLine()
                appendLine("Join live sync in Expense Manager with Family Code: $familyInviteCode")
            }
        }
    }.trim()

    /**
     * Minimizes the number of transactions needed to settle all balances.
     */
    fun computeSimplifiedSettlements(balances: List<SplitMemberBalance>): List<SplitSettlementSuggestion> {
        val debtors = balances.filter { it.netMinor < 0L }
            .map { it.name to (-it.netMinor) }
            .sortedByDescending { it.second }
            .toMutableList()
        val creditors = balances.filter { it.netMinor > 0L }
            .map { it.name to it.netMinor }
            .sortedByDescending { it.second }
            .toMutableList()

        val suggestions = mutableListOf<SplitSettlementSuggestion>()
        var dIdx = 0
        var cIdx = 0
        while (dIdx < debtors.size && cIdx < creditors.size) {
            val (debtorName, debtRemaining) = debtors[dIdx]
            val (creditorName, creditRemaining) = creditors[cIdx]
            val transfer = minOf(debtRemaining, creditRemaining)
            if (transfer > 0L) {
                suggestions += SplitSettlementSuggestion(
                    fromName = debtorName,
                    toName = creditorName,
                    amountMinor = transfer
                )
            }
            val newDebt = debtRemaining - transfer
            val newCredit = creditRemaining - transfer
            if (newDebt <= 0L) dIdx++ else debtors[dIdx] = debtorName to newDebt
            if (newCredit <= 0L) cIdx++ else creditors[cIdx] = creditorName to newCredit
        }
        return suggestions
    }
}
