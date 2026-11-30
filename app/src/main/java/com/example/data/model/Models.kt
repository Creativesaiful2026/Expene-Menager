package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class SyncState {
    SYNCED,
    PENDING,
    OFFLINE,
    ERROR
}

enum class VisibilityScope(val wire: String) {
    PERSONAL("personal"),
    SHARED("shared");

    companion object {
        fun fromWire(value: String?): VisibilityScope =
            entries.firstOrNull { it.wire == value } ?: PERSONAL
    }
}

enum class DashboardScopeFilter {
    ALL, PERSONAL, SHARED
}

enum class DatePeriodFilter {
    TODAY, WEEK, MONTH, YEAR, ALL
}

enum class TransactionType(val wire: String) {
    EXPENSE("expense"),
    INCOME("income"),
    TRANSFER("transfer");

    companion object {
        fun fromWire(value: String?): TransactionType =
            entries.firstOrNull { it.wire == value } ?: EXPENSE
    }
}

enum class AccountType(val wire: String) {
    CASH("cash"),
    BANK("bank"),
    BKASH("bkash"),
    NAGAD("nagad"),
    CARD("card"),
    OTHER("other");

    companion object {
        fun fromWire(value: String?): AccountType =
            entries.firstOrNull { it.wire == value } ?: CASH
    }
}

enum class DebtDirection(val wire: String) {
    LENT("lent"),
    BORROWED("borrowed");

    companion object {
        fun fromWire(value: String?): DebtDirection =
            entries.firstOrNull { it.wire == value } ?: LENT
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val photoUrl: String? = null,
    val activeFamilyId: String? = null,
    val language: String = "bn",
    val themeMode: String = "system",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Family(
    @DocumentId val id: String = "",
    val name: String = "",
    val ownerId: String = "",
    val inviteCode: String = "",
    val memberUids: List<String> = emptyList(),
    val adminUids: List<String> = emptyList(),
    val schemaVersion: Long = 1L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FamilyMember(
    @DocumentId val id: String = "",
    val userId: String = "",
    val familyId: String = "",
    val displayName: String = "",
    val role: String = "member",
    val memberUids: List<String> = emptyList(),
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FamilyInvite(
    @DocumentId val id: String = "",
    val familyId: String = "",
    val familyName: String = "",
    val createdBy: String = "",
    val adminUids: List<String> = emptyList(),
    val active: Boolean = true,
    val maxUses: Long = 20L,
    val usedCount: Long = 0L,
    val expiresAtMillis: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class JoinRequest(
    @DocumentId val id: String = "",
    val userId: String = "",
    val familyId: String = "",
    val displayName: String = "",
    val inviteCode: String = "",
    val status: String = "pending",
    val adminUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Account(
    @DocumentId val id: String = "",
    val familyId: String = "",
    val name: String = "",
    val accountType: String = "cash",
    val openingBalanceMinor: Long = 0L,
    val currency: String = "BDT",
    val visibility: String = "shared",
    val active: Boolean = true,
    val createdBy: String = "",
    val memberUids: List<String> = emptyList(),
    val schemaVersion: Long = 1L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Category(
    @DocumentId val id: String = "",
    val familyId: String = "",
    val key: String = "",
    val name: String = "",
    val categoryType: String = "expense",
    val iconKey: String = "other",
    val colorHex: String = "#0B6E4F",
    val visibility: String = "shared",
    val active: Boolean = true,
    val builtIn: Boolean = false,
    val createdBy: String = "",
    val memberUids: List<String> = emptyList(),
    val schemaVersion: Long = 1L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TransactionRecord(
    @DocumentId val id: String = "",
    val familyId: String = "",
    val type: String = "expense",
    val amountMinor: Long = 0L,
    val currency: String = "BDT",
    val categoryId: String = "other",
    val accountId: String = "",
    val toAccountId: String? = null,
    val transferId: String? = null,
    val paymentMethod: String = "",
    val occurredAtMillis: Long = 0L,
    val note: String = "",
    val visibility: String = "personal",
    val deleted: Boolean = false,
    val createdBy: String = "",
    val updatedBy: String = "",
    val memberUids: List<String> = emptyList(),
    val schemaVersion: Long = 1L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Budget(
    @DocumentId val id: String = "",
    val familyId: String = "",
    val categoryId: String = "all",
    val monthKey: String = "",
    val limitMinor: Long = 0L,
    val warningPercent: Long = 80L,
    val visibility: String = "personal",
    val active: Boolean = true,
    val createdBy: String = "",
    val memberUids: List<String> = emptyList(),
    val schemaVersion: Long = 1L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SavingsGoal(
    @DocumentId val id: String = "",
    val familyId: String = "",
    val title: String = "",
    val targetMinor: Long = 0L,
    val savedMinor: Long = 0L,
    val targetDateMillis: Long? = null,
    val accountId: String? = null,
    val visibility: String = "personal",
    val completed: Boolean = false,
    val deleted: Boolean = false,
    val createdBy: String = "",
    val memberUids: List<String> = emptyList(),
    val schemaVersion: Long = 1L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DebtRecord(
    @DocumentId val id: String = "",
    val familyId: String = "",
    val direction: String = "lent",
    val personName: String = "",
    val principalMinor: Long = 0L,
    val paidMinor: Long = 0L,
    val dueDateMillis: Long? = null,
    val note: String = "",
    val visibility: String = "personal",
    val settled: Boolean = false,
    val deleted: Boolean = false,
    val createdBy: String = "",
    val memberUids: List<String> = emptyList(),
    val schemaVersion: Long = 1L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class BackupPreview(
    val familyName: String,
    val exportedAtMillis: Long,
    val accountsCount: Int,
    val categoriesCount: Int,
    val transactionsCount: Int,
    val budgetsCount: Int,
    val goalsCount: Int,
    val debtsCount: Int,
    val rawJson: String
)
