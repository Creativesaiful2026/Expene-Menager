package com.example

import com.example.core.AppLanguage
import com.example.core.MoneyFormatter
import com.example.core.SplitCalculator
import com.example.data.model.SplitEntryType
import com.example.data.model.SplitExpense
import com.example.data.model.SplitMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SplitCalculatorTest {

    @Test
    fun equalSharesDistributeRemainderWithoutLosingPaisa() {
        val shares = SplitCalculator.computeEqualShares(10000L, 3)
        assertEquals(listOf(3334L, 3333L, 3333L), shares)
        assertEquals(10000L, shares.sum())

        val fiveShares = SplitCalculator.computeEqualShares(50000L, 5)
        assertEquals(listOf(10000L, 10000L, 10000L, 10000L, 10000L), fiveShares)
    }

    @Test
    fun fivePersonGroupSupportsFullAndSubsetMealsAndSettlements() {
        val members = listOf("Saiful", "Karim", "Rahim", "Arif", "Hasan")

        // Meal 1: Lunch for all 5 (500 BDT = 50000 minor), Saiful pays -> 100 BDT each
        val mealAll5 = SplitExpense(
            id = "sp1",
            entryType = SplitEntryType.EXPENSE.wire,
            title = "Lunch",
            amountMinor = 50000L,
            paidByName = "Saiful",
            participantNames = members,
            participantSharesMinor = SplitCalculator.computeEqualShares(50000L, 5),
            splitMode = SplitMode.EQUAL.wire
        )

        // Meal 2: Snacks for only 3 of 5 (300 BDT = 30000 minor), Karim pays for Karim, Rahim, Arif -> 100 BDT each
        val meal3Of5 = SplitExpense(
            id = "sp2",
            entryType = SplitEntryType.EXPENSE.wire,
            title = "Tea & Snacks",
            amountMinor = 30000L,
            paidByName = "Karim",
            participantNames = listOf("Karim", "Rahim", "Arif"),
            participantSharesMinor = SplitCalculator.computeEqualShares(30000L, 3),
            splitMode = SplitMode.EQUAL.wire
        )

        // Meal 3: Dinner for only 2 of 5 (200 BDT = 20000 minor), Hasan pays for Hasan & Saiful -> 100 BDT each
        val meal2Of5 = SplitExpense(
            id = "sp3",
            entryType = SplitEntryType.EXPENSE.wire,
            title = "Dinner",
            amountMinor = 20000L,
            paidByName = "Hasan",
            participantNames = listOf("Hasan", "Saiful"),
            participantSharesMinor = SplitCalculator.computeEqualShares(20000L, 2),
            splitMode = SplitMode.EQUAL.wire
        )

        val balances = SplitCalculator.computeGroupBalances(members, listOf(mealAll5, meal3Of5, meal2Of5))
        // Zero-sum invariant across all group members
        assertEquals(0L, balances.sumOf { it.netMinor })

        val byName = balances.associateBy { it.name }
        // Saiful: paid 500, ate 100 + 100 = 200 -> net +300 (30000 minor)
        assertEquals(30000L, byName.getValue("Saiful").netMinor)
        // Karim: paid 300, ate 100 + 100 = 200 -> net +100 (10000 minor)
        assertEquals(10000L, byName.getValue("Karim").netMinor)
        // Rahim: paid 0, ate 100 + 100 = 200 -> net -200 (-20000 minor)
        assertEquals(-20000L, byName.getValue("Rahim").netMinor)
        // Arif: paid 0, ate 100 + 100 = 200 -> net -200 (-20000 minor)
        assertEquals(-20000L, byName.getValue("Arif").netMinor)
        // Hasan: paid 200, ate 100 + 100 = 200 -> net 0
        assertEquals(0L, byName.getValue("Hasan").netMinor)

        val suggestions = SplitCalculator.computeSimplifiedSettlements(balances)
        assertEquals(3, suggestions.size)
        assertEquals(40000L, suggestions.sumOf { it.amountMinor })

        // Apply all suggested settlements and verify every member balances to 0
        val settlementEntries = suggestions.mapIndexed { idx, sug ->
            SplitExpense(
                id = "settle_$idx",
                entryType = SplitEntryType.SETTLEMENT.wire,
                title = "Settle",
                amountMinor = sug.amountMinor,
                paidByName = sug.fromName,
                participantNames = listOf(sug.toName),
                participantSharesMinor = listOf(sug.amountMinor),
                splitMode = SplitMode.CUSTOM.wire
            )
        }
        val settledBalances = SplitCalculator.computeGroupBalances(
            members,
            listOf(mealAll5, meal3Of5, meal2Of5) + settlementEntries
        )
        assertTrue(settledBalances.all { it.netMinor == 0L })
        assertTrue(SplitCalculator.computeSimplifiedSettlements(settledBalances).isEmpty())
    }

    @Test
    fun multiplePayersCreditEachPayerAccuratelyAndStayZeroSum() {
        val members = listOf("Saiful", "Karim", "Rahim", "Arif")
        // Total bill = 1000 BDT (100000 minor). Saiful paid 600, Karim paid 400. All 4 ate equally (250 each).
        val multiPayerBill = SplitExpense(
            id = "mp1",
            entryType = SplitEntryType.EXPENSE.wire,
            title = "Biryani",
            amountMinor = 100000L,
            paidByName = "Saiful",
            payerNames = listOf("Saiful", "Karim"),
            payerAmountsMinor = listOf(60000L, 40000L),
            participantNames = members,
            participantSharesMinor = SplitCalculator.computeEqualShares(100000L, 4),
            splitMode = SplitMode.EQUAL.wire
        )

        val balances = SplitCalculator.computeGroupBalances(members, listOf(multiPayerBill))
        assertEquals(0L, balances.sumOf { it.netMinor })

        val byName = balances.associateBy { it.name }
        assertEquals(35000L, byName.getValue("Saiful").netMinor)
        assertEquals(15000L, byName.getValue("Karim").netMinor)
        assertEquals(-25000L, byName.getValue("Rahim").netMinor)
        assertEquals(-25000L, byName.getValue("Arif").netMinor)

        val display = SplitCalculator.formatPayersDisplay(multiPayerBill, AppLanguage.EN)
        assertTrue(display.contains("Saiful"))
        assertTrue(display.contains("Karim"))
    }

    @Test
    fun maskSensitiveNumberHidesLeadingCharacters() {
        assertEquals("", MoneyFormatter.maskSensitiveNumber("   "))
        assertEquals("•••• 5678", MoneyFormatter.maskSensitiveNumber("01712345678"))
        assertEquals("••••", MoneyFormatter.maskSensitiveNumber("1234"))
    }

    @Test
    fun parseParticipantNamesDeduplicatesAndTrims() {
        val parsed = SplitCalculator.parseParticipantNames("Saiful, Karim, saiful, Rahim\nArif । Hasan")
        assertEquals(listOf("Saiful", "Karim", "Rahim", "Arif", "Hasan"), parsed)
    }
}
