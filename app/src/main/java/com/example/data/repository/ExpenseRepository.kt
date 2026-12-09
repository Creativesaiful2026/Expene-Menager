package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.core.AppLanguage
import com.example.core.CategoryDefaults
import com.example.core.MoneyFormatter
import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.example.data.model.Account
import com.example.data.model.AccountType
import com.example.data.model.BackupPreview
import com.example.data.model.Budget
import com.example.data.model.Category
import com.example.data.model.DebtDirection
import com.example.data.model.DebtRecord
import com.example.data.model.Family
import com.example.data.model.FamilyInvite
import com.example.data.model.FamilyMember
import com.example.data.model.JoinRequest
import com.example.data.model.SavingsGoal
import com.example.data.model.SplitEntryType
import com.example.data.model.SplitExpense
import com.example.data.model.SplitGroup
import com.example.data.model.SplitMode
import com.example.data.model.TransactionRecord
import com.example.data.model.TransactionType
import com.example.data.model.UserProfile
import com.example.data.model.VisibilityScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.firestoreSettings
import com.google.firebase.firestore.persistentCacheSettings
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class SyncSnapshot<T>(
    val items: List<T>,
    val hasPendingWrites: Boolean,
    val isFromCache: Boolean
)

class ExpenseRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    companion object {
        @Volatile
        private var configuredDb: FirebaseFirestore? = null
        private val profileMutex = Mutex()

        fun getConfiguredFirestore(context: Context): FirebaseFirestore {
            configuredDb?.let { return it }
            synchronized(this) {
                configuredDb?.let { return it }
                val databaseId = context.applicationContext.getString(R.string.firestore_database_id)
                val instance = FirebaseFirestore.getInstance(databaseId)
                try {
                    instance.firestoreSettings = firestoreSettings {
                        setLocalCacheSettings(persistentCacheSettings {})
                    }
                } catch (_: Exception) {
                    // Already initialized on an earlier call
                }
                configuredDb = instance
                return instance
            }
        }
    }

    constructor(context: Context) : this(getConfiguredFirestore(context))

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun newId(prefix: String): String =
        "${prefix}_${UUID.randomUUID().toString().replace("-", "").take(16)}"

    private fun randomInviteCode(): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val suffix = (1..6).map { chars.random() }.joinToString("")
        return "EM$suffix"
    }

    private fun sanitizeId(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(64).ifBlank { newId("doc") }

    // --- USER PROFILE ---

    suspend fun ensureUserProfile(user: FirebaseUser, language: String, themeMode: String): Result<Unit> =
        profileMutex.withLock {
            val path = "users/${user.uid}"
            return@withLock try {
                val uid = requireUserId()
                check(uid == user.uid)
                val docRef = db.collection("users").document(uid)
                val existing = docRef.get().await()
                if (!existing.exists()) {
                    val payload = mapOf(
                        "userId" to uid,
                        "displayName" to (user.displayName?.take(80)?.ifBlank { "User" } ?: "User"),
                        "email" to (user.email ?: "").take(160),
                        "photoUrl" to user.photoUrl?.toString()?.take(500),
                        "language" to language,
                        "themeMode" to themeMode,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    ).filterValues { it != null }
                    docRef.set(payload).await()
                }
                Result.success(Unit)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.WRITE, path)
                Result.failure(e)
            }
        }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { it.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error -> logFlowError(error, OperationType.GET, path, uid) }
        )
    }

    suspend fun updateUserPreferences(
        userId: String,
        language: AppLanguage? = null,
        themeMode: String? = null,
        activeFamilyId: String? = null
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val updates = mutableMapOf<String, Any>(
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (language != null) updates["language"] = language.wire
            if (themeMode != null) updates["themeMode"] = themeMode
            if (activeFamilyId != null) updates["activeFamilyId"] = activeFamilyId
            db.collection("users").document(uid).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- FAMILIES, INVITES & JOIN REQUESTS ---

    fun observeUserFamilies(userId: String): Flow<List<Family>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "families"
        emitAll(
            db.collection("families")
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snap -> snap.toObjects(Family::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error -> logFlowError(error, OperationType.LIST, path, uid) }
        )
    }

    fun observeFamily(familyId: String): Flow<Family?> = flow {
        val uid = requireUserId()
        val path = "families/$familyId"
        emitAll(
            db.collection("families").document(familyId)
                .snapshots()
                .map { it.toObject(Family::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error -> logFlowError(error, OperationType.GET, path, uid) }
        )
    }

    fun observeFamilyMembers(familyId: String): Flow<List<FamilyMember>> = flow {
        val uid = requireUserId()
        val path = "families/$familyId/members"
        emitAll(
            db.collection("families").document(familyId).collection("members")
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snap -> snap.toObjects(FamilyMember::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error -> logFlowError(error, OperationType.LIST, path, uid) }
        )
    }

    fun observeAdminJoinRequests(familyId: String): Flow<List<JoinRequest>> = flow {
        val uid = requireUserId()
        val path = "families/$familyId/joinRequests"
        emitAll(
            db.collection("families").document(familyId).collection("joinRequests")
                .whereArrayContains("adminUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(JoinRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .filter { it.status == "pending" }
                }
                .catch { error -> logFlowError(error, OperationType.LIST, path, uid) }
        )
    }

    suspend fun ensurePersonalWorkspace(
        displayName: String,
        personalName: String = "ব্যক্তিগত হিসাব",
        switchActive: Boolean = false,
        onlyIfNoFamilies: Boolean = false
    ): Result<String> {
        val path = "families/personal"
        return try {
            val uid = requireUserId()
            val personalId = sanitizeId("personal_$uid")
            val famRef = db.collection("families").document(personalId)
            val memberFamilies = db.collection("families")
                .whereArrayContains("memberUids", uid)
                .get()
                .await()
            val existingPersonal = memberFamilies.documents.firstOrNull { it.id == personalId }
            if (existingPersonal != null) {
                if (switchActive) {
                    db.collection("users").document(uid).update(
                        mapOf(
                            "activeFamilyId" to personalId,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
                return Result.success(personalId)
            }

            if (onlyIfNoFamilies && !memberFamilies.isEmpty) {
                return Result.success(memberFamilies.documents.first().id)
            }

            // Ensure user profile doc exists before batch.update on users/{uid}
            val currentUser = auth.currentUser
                ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
            ensureUserProfile(currentUser, AppLanguage.BN.wire, "system").getOrThrow()

            val cleanName = personalName.trim().take(80).ifBlank { "Personal" }
            val cleanDisplay = displayName.trim().take(80).ifBlank { "Member" }
            val batch = db.batch()
            batch.set(
                famRef,
                mapOf(
                    "name" to cleanName,
                    "ownerId" to uid,
                    "inviteCode" to "",
                    "memberUids" to listOf(uid),
                    "adminUids" to listOf(uid),
                    "schemaVersion" to 1L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                famRef.collection("members").document(uid),
                mapOf(
                    "userId" to uid,
                    "familyId" to personalId,
                    "displayName" to cleanDisplay,
                    "role" to "admin",
                    "memberUids" to listOf(uid),
                    "active" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            for (acc in CategoryDefaults.starterAccounts) {
                batch.set(
                    famRef.collection("accounts").document("acc_${acc.idSuffix}"),
                    mapOf(
                        "familyId" to personalId,
                        "name" to acc.nameBn,
                        "accountType" to acc.type.wire,
                        "openingBalanceMinor" to 0L,
                        "currency" to "BDT",
                        "visibility" to VisibilityScope.PERSONAL.wire,
                        "active" to true,
                        "createdBy" to uid,
                        "memberUids" to listOf(uid),
                        "schemaVersion" to 1L,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            for (cat in CategoryDefaults.starterCategories) {
                batch.set(
                    famRef.collection("categories").document("cat_${cat.key}"),
                    mapOf(
                        "familyId" to personalId,
                        "key" to cat.key,
                        "name" to cat.nameBn,
                        "categoryType" to cat.type,
                        "iconKey" to cat.iconKey,
                        "colorHex" to cat.colorHex,
                        "visibility" to VisibilityScope.PERSONAL.wire,
                        "active" to true,
                        "builtIn" to true,
                        "createdBy" to uid,
                        "memberUids" to listOf(uid),
                        "schemaVersion" to 1L,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.update(
                db.collection("users").document(uid),
                mapOf(
                    "activeFamilyId" to personalId,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(personalId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun createFamilyWorkspace(familyName: String, displayName: String): Result<String> {
        val familyId = newId("fam")
        val path = "families/$familyId"
        return try {
            val uid = requireUserId()
            val cleanName = familyName.trim().take(80)
            require(cleanName.isNotEmpty()) { "Family name cannot be empty" }
            val cleanDisplay = displayName.trim().take(80).ifBlank { "Member" }
            val inviteCode = randomInviteCode()
            val expiresAt = System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000

            val currentUser = auth.currentUser
                ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
            ensureUserProfile(currentUser, AppLanguage.BN.wire, "system").getOrThrow()

            val batch = db.batch()
            val famRef = db.collection("families").document(familyId)
            batch.set(
                famRef,
                mapOf(
                    "name" to cleanName,
                    "ownerId" to uid,
                    "inviteCode" to inviteCode,
                    "memberUids" to listOf(uid),
                    "adminUids" to listOf(uid),
                    "schemaVersion" to 1L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                famRef.collection("members").document(uid),
                mapOf(
                    "userId" to uid,
                    "familyId" to familyId,
                    "displayName" to cleanDisplay,
                    "role" to "admin",
                    "memberUids" to listOf(uid),
                    "active" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                db.collection("familyInvites").document(inviteCode),
                mapOf(
                    "familyId" to familyId,
                    "familyName" to cleanName,
                    "createdBy" to uid,
                    "adminUids" to listOf(uid),
                    "active" to true,
                    "maxUses" to 20L,
                    "usedCount" to 0L,
                    "expiresAtMillis" to expiresAt,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            // Seed starter accounts
            for (acc in CategoryDefaults.starterAccounts) {
                batch.set(
                    famRef.collection("accounts").document("acc_${acc.idSuffix}"),
                    mapOf(
                        "familyId" to familyId,
                        "name" to acc.nameBn,
                        "accountType" to acc.type.wire,
                        "openingBalanceMinor" to 0L,
                        "currency" to "BDT",
                        "visibility" to VisibilityScope.SHARED.wire,
                        "active" to true,
                        "createdBy" to uid,
                        "memberUids" to listOf(uid),
                        "schemaVersion" to 1L,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            // Seed starter categories
            for (cat in CategoryDefaults.starterCategories) {
                batch.set(
                    famRef.collection("categories").document("cat_${cat.key}"),
                    mapOf(
                        "familyId" to familyId,
                        "key" to cat.key,
                        "name" to cat.nameBn,
                        "categoryType" to cat.type,
                        "iconKey" to cat.iconKey,
                        "colorHex" to cat.colorHex,
                        "visibility" to VisibilityScope.SHARED.wire,
                        "active" to true,
                        "builtIn" to true,
                        "createdBy" to uid,
                        "memberUids" to listOf(uid),
                        "schemaVersion" to 1L,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            batch.update(
                db.collection("users").document(uid),
                mapOf(
                    "activeFamilyId" to familyId,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            batch.commit().await()
            Result.success(familyId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun submitJoinRequestByCode(inviteCode: String, displayName: String): Result<Pair<String, String>> {
        val code = inviteCode.trim().uppercase()
        val path = "familyInvites/$code"
        return try {
            val uid = requireUserId()
            require(code.length in 4..24 && code.matches(Regex("^[A-Za-z0-9_\\-]+$"))) {
                "Invalid invite code format"
            }
            val inviteSnap = db.collection("familyInvites").document(code).get().await()
            val invite = inviteSnap.toObject(FamilyInvite::class.java)
                ?: return Result.failure(IllegalArgumentException("Invite code not found"))
            if (!invite.active || invite.expiresAtMillis < System.currentTimeMillis() || invite.usedCount >= invite.maxUses) {
                return Result.failure(IllegalStateException("Invite code expired or inactive"))
            }
            val reqRef = db.collection("families").document(invite.familyId)
                .collection("joinRequests").document(uid)
            val existingReq = runCatching { reqRef.get().await() }.getOrNull()
            if (existingReq != null && existingReq.exists()) {
                reqRef.delete().await()
            }
            reqRef.set(
                mapOf(
                    "userId" to uid,
                    "familyId" to invite.familyId,
                    "displayName" to displayName.trim().take(80).ifBlank { "Member" },
                    "inviteCode" to code,
                    "status" to "pending",
                    "adminUids" to invite.adminUids,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(invite.familyId to invite.familyName)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun approveJoinRequest(family: Family, req: JoinRequest): Result<Unit> {
        val path = "families/${family.id}/joinRequests/${req.userId}"
        return try {
            requireUserId()
            val updatedMembers = (family.memberUids + req.userId).distinct().take(20)
            val batch = db.batch()
            val famRef = db.collection("families").document(family.id)
            batch.update(
                famRef,
                mapOf(
                    "memberUids" to updatedMembers,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                famRef.collection("members").document(req.userId),
                mapOf(
                    "userId" to req.userId,
                    "familyId" to family.id,
                    "displayName" to req.displayName.take(80),
                    "role" to "member",
                    "memberUids" to updatedMembers,
                    "active" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                famRef.collection("joinRequests").document(req.userId),
                mapOf(
                    "status" to "approved",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (req.inviteCode.isNotBlank()) {
                batch.update(
                    db.collection("familyInvites").document(req.inviteCode),
                    mapOf(
                        "usedCount" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            syncMemberUidsAcrossSharedDocs(family.id, updatedMembers)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun rejectJoinRequest(familyId: String, requesterUid: String): Result<Unit> {
        val path = "families/$familyId/joinRequests/$requesterUid"
        return try {
            requireUserId()
            db.collection("families").document(familyId)
                .collection("joinRequests").document(requesterUid)
                .update(
                    mapOf(
                        "status" to "rejected",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun removeFamilyMember(family: Family, targetUid: String): Result<Unit> {
        val path = "families/${family.id}/members/$targetUid"
        return try {
            requireUserId()
            require(targetUid != family.ownerId) { "Cannot remove family owner" }
            val updatedMembers = family.memberUids.filter { it != targetUid }
            val updatedAdmins = family.adminUids.filter { it != targetUid }
            val batch = db.batch()
            val famRef = db.collection("families").document(family.id)
            batch.update(
                famRef,
                mapOf(
                    "memberUids" to updatedMembers,
                    "adminUids" to updatedAdmins,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.delete(famRef.collection("members").document(targetUid))
            batch.commit().await()
            syncMemberUidsAcrossSharedDocs(family.id, updatedMembers)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun updateMemberRole(family: Family, targetUid: String, makeAdmin: Boolean): Result<Unit> {
        val path = "families/${family.id}/members/$targetUid"
        return try {
            val uid = requireUserId()
            require(family.ownerId == uid || uid in family.adminUids) { "Only admin can change roles" }
            require(targetUid != family.ownerId) { "Cannot change owner role" }
            val updatedAdmins = if (makeAdmin) {
                (family.adminUids + targetUid).distinct().take(10)
            } else {
                family.adminUids.filter { it != targetUid }.ifEmpty { listOf(family.ownerId) }
            }
            val newRole = if (makeAdmin) "admin" else "member"
            val batch = db.batch()
            val famRef = db.collection("families").document(family.id)
            batch.update(
                famRef,
                mapOf(
                    "adminUids" to updatedAdmins,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                famRef.collection("members").document(targetUid),
                mapOf(
                    "role" to newRole,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun regenerateInviteCode(family: Family): Result<String> {
        val newCode = randomInviteCode()
        val path = "families/${family.id}"
        return try {
            val uid = requireUserId()
            val batch = db.batch()
            if (family.inviteCode.isNotBlank()) {
                batch.update(
                    db.collection("familyInvites").document(family.inviteCode),
                    mapOf(
                        "active" to false,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.set(
                db.collection("familyInvites").document(newCode),
                mapOf(
                    "familyId" to family.id,
                    "familyName" to family.name,
                    "createdBy" to uid,
                    "adminUids" to family.adminUids,
                    "active" to true,
                    "maxUses" to 20L,
                    "usedCount" to 0L,
                    "expiresAtMillis" to System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                db.collection("families").document(family.id),
                mapOf(
                    "inviteCode" to newCode,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(newCode)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    private suspend fun syncMemberUidsAcrossSharedDocs(familyId: String, updatedMembers: List<String>) {
        val uid = requireUserId()
        val famRef = db.collection("families").document(familyId)
        val collections = listOf("members", "accounts", "categories", "transactions", "budgets", "savingsGoals", "debts", "splitGroups", "splitExpenses")
        val batch = db.batch()
        var ops = 0
        for (col in collections) {
            val docs = if (col == "members") {
                famRef.collection(col)
                    .whereArrayContains("memberUids", uid)
                    .get().await().documents
            } else {
                famRef.collection(col)
                    .whereEqualTo("visibility", "shared")
                    .whereArrayContains("memberUids", uid)
                    .get().await().documents
            }
            for (d in docs) {
                batch.update(
                    d.reference,
                    mapOf(
                        "memberUids" to updatedMembers,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                ops++
                if (ops >= 400) break
            }
        }
        if (ops > 0) batch.commit().await()
    }

    // --- GENERIC PERSONAL + SHARED STREAM ---

    private fun <T> observePersonalAndShared(
        familyId: String,
        collectionName: String,
        clazz: Class<T>
    ): Flow<SyncSnapshot<T>> = flow {
        val uid = requireUserId()
        val colRef = db.collection("families").document(familyId).collection(collectionName)
        val path = "families/$familyId/$collectionName"

        val personalFlow = colRef.whereEqualTo("createdBy", uid)
            .snapshots(MetadataChanges.INCLUDE)
            .catch { error -> logFlowError(error, OperationType.LIST, path, uid) }

        val sharedFlow = colRef.whereEqualTo("visibility", "shared")
            .whereArrayContains("memberUids", uid)
            .snapshots(MetadataChanges.INCLUDE)
            .catch { error -> logFlowError(error, OperationType.LIST, path, uid) }

        emitAll(
            combine(personalFlow, sharedFlow) { pSnap, sSnap ->
                val pItems = pSnap.documents.mapNotNull { doc ->
                    doc.toObject(clazz, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                val sItems = sSnap.documents.mapNotNull { doc ->
                    doc.toObject(clazz, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                val mergedMap = LinkedHashMap<String, T>()
                for (item in pItems) {
                    val key = extractId(item)
                    mergedMap[key] = item
                }
                for (item in sItems) {
                    val key = extractId(item)
                    mergedMap.putIfAbsent(key, item)
                }
                SyncSnapshot(
                    items = mergedMap.values.toList(),
                    hasPendingWrites = pSnap.metadata.hasPendingWrites() || sSnap.metadata.hasPendingWrites(),
                    isFromCache = pSnap.metadata.isFromCache && sSnap.metadata.isFromCache
                )
            }
        )
    }

    private fun extractId(obj: Any?): String = when (obj) {
        is Account -> obj.id
        is Category -> obj.id
        is TransactionRecord -> obj.id
        is Budget -> obj.id
        is SavingsGoal -> obj.id
        is DebtRecord -> obj.id
        is SplitGroup -> obj.id
        is SplitExpense -> obj.id
        else -> obj.hashCode().toString()
    }

    fun observeAccounts(familyId: String): Flow<SyncSnapshot<Account>> =
        observePersonalAndShared(familyId, "accounts", Account::class.java)

    fun observeCategories(familyId: String): Flow<SyncSnapshot<Category>> =
        observePersonalAndShared(familyId, "categories", Category::class.java)

    fun observeTransactions(familyId: String): Flow<SyncSnapshot<TransactionRecord>> =
        observePersonalAndShared(familyId, "transactions", TransactionRecord::class.java)

    fun observeBudgets(familyId: String): Flow<SyncSnapshot<Budget>> =
        observePersonalAndShared(familyId, "budgets", Budget::class.java)

    fun observeSavingsGoals(familyId: String): Flow<SyncSnapshot<SavingsGoal>> =
        observePersonalAndShared(familyId, "savingsGoals", SavingsGoal::class.java)

    fun observeDebts(familyId: String): Flow<SyncSnapshot<DebtRecord>> =
        observePersonalAndShared(familyId, "debts", DebtRecord::class.java)

    fun observeSplitGroups(familyId: String): Flow<SyncSnapshot<SplitGroup>> =
        observePersonalAndShared(familyId, "splitGroups", SplitGroup::class.java)

    fun observeSplitExpenses(familyId: String): Flow<SyncSnapshot<SplitExpense>> =
        observePersonalAndShared(familyId, "splitExpenses", SplitExpense::class.java)

    // --- TRANSACTIONS CRUD ---

    suspend fun saveTransaction(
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
    ): Result<Unit> {
        val docId = existingId?.takeIf { it.isNotBlank() } ?: newId("tx")
        val path = "families/${family.id}/transactions/$docId"
        return try {
            val uid = requireUserId()
            require(amountMinor in 1L..100_000_000_000L) { "Amount must be positive" }
            require(accountId.isNotBlank()) { "Account required" }
            if (type == TransactionType.TRANSFER) {
                require(!toAccountId.isNullOrBlank() && toAccountId != accountId) {
                    "Destination account must differ from source account"
                }
            }
            val docRef = db.collection("families").document(family.id)
                .collection("transactions").document(docId)
            val cleanNote = note.trim().take(300)
            val cleanPayMethod = paymentMethod.trim().take(40)
            val cleanRefNumber = referenceNumber.trim().take(60)
            val transferId = if (type == TransactionType.TRANSFER) newId("trf") else null

            if (existingId.isNullOrBlank()) {
                val payload = mapOf(
                    "familyId" to family.id,
                    "type" to type.wire,
                    "amountMinor" to amountMinor,
                    "currency" to "BDT",
                    "categoryId" to categoryId.ifBlank { if (type == TransactionType.TRANSFER) "transfer" else "other" },
                    "accountId" to accountId,
                    "toAccountId" to if (type == TransactionType.TRANSFER) toAccountId else null,
                    "transferId" to transferId,
                    "paymentMethod" to cleanPayMethod,
                    "referenceNumber" to cleanRefNumber,
                    "occurredAtMillis" to occurredAtMillis,
                    "note" to cleanNote,
                    "visibility" to visibility.wire,
                    "deleted" to false,
                    "createdBy" to uid,
                    "updatedBy" to uid,
                    "memberUids" to family.memberUids,
                    "schemaVersion" to 1L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            } else {
                val updates = mutableMapOf<String, Any>(
                    "type" to type.wire,
                    "amountMinor" to amountMinor,
                    "categoryId" to categoryId.ifBlank { if (type == TransactionType.TRANSFER) "transfer" else "other" },
                    "accountId" to accountId,
                    "paymentMethod" to cleanPayMethod,
                    "referenceNumber" to cleanRefNumber,
                    "occurredAtMillis" to occurredAtMillis,
                    "note" to cleanNote,
                    "visibility" to visibility.wire,
                    "updatedBy" to uid,
                    "memberUids" to family.memberUids,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (type == TransactionType.TRANSFER && !toAccountId.isNullOrBlank()) {
                    updates["toAccountId"] = toAccountId
                    updates["transferId"] = transferId ?: newId("trf")
                }
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (existingId == null) OperationType.CREATE else OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun setTransactionDeleted(familyId: String, transactionId: String, deleted: Boolean): Result<Unit> {
        val path = "families/$familyId/transactions/$transactionId"
        return try {
            val uid = requireUserId()
            db.collection("families").document(familyId)
                .collection("transactions").document(transactionId)
                .update(
                    mapOf(
                        "deleted" to deleted,
                        "updatedBy" to uid,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun permanentlyDeleteTransaction(familyId: String, transactionId: String): Result<Unit> {
        val path = "families/$familyId/transactions/$transactionId"
        return try {
            requireUserId()
            db.collection("families").document(familyId)
                .collection("transactions").document(transactionId)
                .delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun restoreTransactions(familyId: String, transactionIds: List<String>): Result<Int> {
        val uniqueIds = transactionIds.filter { it.isNotBlank() }.distinct()
        if (uniqueIds.isEmpty()) return Result.success(0)
        val path = "families/$familyId/transactions"
        return try {
            val uid = requireUserId()
            val txCol = db.collection("families").document(familyId).collection("transactions")
            uniqueIds.chunked(450).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { txId ->
                    batch.update(
                        txCol.document(txId),
                        mapOf(
                            "deleted" to false,
                            "updatedBy" to uid,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                batch.commit().await()
            }
            Result.success(uniqueIds.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun permanentlyDeleteTransactions(familyId: String, transactionIds: List<String>): Result<Int> {
        val uniqueIds = transactionIds.filter { it.isNotBlank() }.distinct()
        if (uniqueIds.isEmpty()) return Result.success(0)
        val path = "families/$familyId/transactions"
        return try {
            requireUserId()
            val txCol = db.collection("families").document(familyId).collection("transactions")
            uniqueIds.chunked(450).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { txId ->
                    batch.delete(txCol.document(txId))
                }
                batch.commit().await()
            }
            Result.success(uniqueIds.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- ACCOUNTS ---

    suspend fun saveAccount(
        family: Family,
        existingId: String?,
        name: String,
        accountType: AccountType,
        openingBalanceMinor: Long,
        visibility: VisibilityScope,
        active: Boolean = true,
        accountNumber: String = ""
    ): Result<Unit> {
        val docId = existingId?.takeIf { it.isNotBlank() } ?: newId("acc")
        val path = "families/${family.id}/accounts/$docId"
        return try {
            val uid = requireUserId()
            val cleanName = name.trim().take(60)
            val cleanAccNum = accountNumber.trim().take(40)
            require(cleanName.isNotEmpty()) { "Account name required" }
            require(openingBalanceMinor in 0L..100_000_000_000L) { "Opening balance cannot be negative" }
            val docRef = db.collection("families").document(family.id).collection("accounts").document(docId)
            if (existingId.isNullOrBlank()) {
                docRef.set(
                    mapOf(
                        "familyId" to family.id,
                        "name" to cleanName,
                        "accountType" to accountType.wire,
                        "accountNumber" to cleanAccNum,
                        "openingBalanceMinor" to openingBalanceMinor,
                        "currency" to "BDT",
                        "visibility" to visibility.wire,
                        "active" to active,
                        "createdBy" to uid,
                        "memberUids" to family.memberUids,
                        "schemaVersion" to 1L,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "name" to cleanName,
                        "accountType" to accountType.wire,
                        "accountNumber" to cleanAccNum,
                        "openingBalanceMinor" to openingBalanceMinor,
                        "visibility" to visibility.wire,
                        "active" to active,
                        "memberUids" to family.memberUids,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- CATEGORIES ---

    suspend fun saveCategory(
        family: Family,
        existingId: String?,
        name: String,
        categoryType: String,
        iconKey: String,
        colorHex: String,
        visibility: VisibilityScope,
        active: Boolean = true
    ): Result<Unit> {
        val slug = sanitizeId(name.lowercase().replace(" ", "_"))
        val docId = existingId?.takeIf { it.isNotBlank() } ?: newId("cat")
        val path = "families/${family.id}/categories/$docId"
        return try {
            val uid = requireUserId()
            val cleanName = name.trim().take(60)
            require(cleanName.isNotEmpty()) { "Category name required" }
            val docRef = db.collection("families").document(family.id).collection("categories").document(docId)
            if (existingId.isNullOrBlank()) {
                docRef.set(
                    mapOf(
                        "familyId" to family.id,
                        "key" to "${slug}_${docId.takeLast(4)}",
                        "name" to cleanName,
                        "categoryType" to categoryType,
                        "iconKey" to iconKey,
                        "colorHex" to colorHex,
                        "visibility" to visibility.wire,
                        "active" to active,
                        "builtIn" to false,
                        "createdBy" to uid,
                        "memberUids" to family.memberUids,
                        "schemaVersion" to 1L,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "name" to cleanName,
                        "iconKey" to iconKey,
                        "colorHex" to colorHex,
                        "visibility" to visibility.wire,
                        "active" to active,
                        "memberUids" to family.memberUids,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- BUDGETS ---

    suspend fun saveBudget(
        family: Family,
        existingId: String?,
        categoryId: String,
        monthKey: String,
        limitMinor: Long,
        warningPercent: Long,
        visibility: VisibilityScope
    ): Result<Unit> {
        val docId = existingId?.takeIf { it.isNotBlank() } ?: newId("bud")
        val path = "families/${family.id}/budgets/$docId"
        return try {
            val uid = requireUserId()
            require(limitMinor > 0L) { "Budget limit must be positive" }
            val docRef = db.collection("families").document(family.id).collection("budgets").document(docId)
            if (existingId.isNullOrBlank()) {
                docRef.set(
                    mapOf(
                        "familyId" to family.id,
                        "categoryId" to categoryId,
                        "monthKey" to monthKey,
                        "limitMinor" to limitMinor,
                        "warningPercent" to warningPercent.coerceIn(1L, 100L),
                        "visibility" to visibility.wire,
                        "active" to true,
                        "createdBy" to uid,
                        "memberUids" to family.memberUids,
                        "schemaVersion" to 1L,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "categoryId" to categoryId,
                        "monthKey" to monthKey,
                        "limitMinor" to limitMinor,
                        "warningPercent" to warningPercent.coerceIn(1L, 100L),
                        "visibility" to visibility.wire,
                        "memberUids" to family.memberUids,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteBudget(familyId: String, budgetId: String): Result<Unit> {
        val path = "families/$familyId/budgets/$budgetId"
        return try {
            requireUserId()
            db.collection("families").document(familyId).collection("budgets").document(budgetId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- SAVINGS GOALS ---

    suspend fun saveSavingsGoal(
        family: Family,
        title: String,
        targetMinor: Long,
        initialSavedMinor: Long,
        accountId: String?,
        visibility: VisibilityScope
    ): Result<Unit> {
        val docId = newId("goal")
        val path = "families/${family.id}/savingsGoals/$docId"
        return try {
            val uid = requireUserId()
            require(title.trim().isNotEmpty() && targetMinor > 0L)
            val payload = mapOf(
                "familyId" to family.id,
                "title" to title.trim().take(80),
                "targetMinor" to targetMinor,
                "savedMinor" to initialSavedMinor.coerceAtLeast(0L),
                "accountId" to accountId?.takeIf { it.isNotBlank() },
                "visibility" to visibility.wire,
                "completed" to (initialSavedMinor >= targetMinor),
                "deleted" to false,
                "createdBy" to uid,
                "memberUids" to family.memberUids,
                "schemaVersion" to 1L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            db.collection("families").document(family.id).collection("savingsGoals").document(docId)
                .set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun contributeToSavingsGoal(familyId: String, goal: SavingsGoal, addMinor: Long): Result<Unit> {
        val path = "families/$familyId/savingsGoals/${goal.id}"
        return try {
            requireUserId()
            require(addMinor > 0L)
            val newSaved = goal.savedMinor + addMinor
            db.collection("families").document(familyId).collection("savingsGoals").document(goal.id)
                .update(
                    mapOf(
                        "savedMinor" to newSaved,
                        "completed" to (newSaved >= goal.targetMinor),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteSavingsGoal(familyId: String, goalId: String): Result<Unit> {
        val path = "families/$familyId/savingsGoals/$goalId"
        return try {
            requireUserId()
            db.collection("families").document(familyId).collection("savingsGoals").document(goalId)
                .update(mapOf("deleted" to true, "updatedAt" to FieldValue.serverTimestamp())).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- DEBTS & RECEIVABLES ---

    suspend fun saveDebt(
        family: Family,
        direction: DebtDirection,
        personName: String,
        principalMinor: Long,
        note: String,
        dueDateMillis: Long?,
        visibility: VisibilityScope
    ): Result<Unit> {
        val docId = newId("debt")
        val path = "families/${family.id}/debts/$docId"
        return try {
            val uid = requireUserId()
            require(personName.trim().isNotEmpty() && principalMinor > 0L)
            val payload = mapOf(
                "familyId" to family.id,
                "direction" to direction.wire,
                "personName" to personName.trim().take(80),
                "principalMinor" to principalMinor,
                "paidMinor" to 0L,
                "dueDateMillis" to dueDateMillis,
                "note" to note.trim().take(300),
                "visibility" to visibility.wire,
                "settled" to false,
                "deleted" to false,
                "createdBy" to uid,
                "memberUids" to family.memberUids,
                "schemaVersion" to 1L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            db.collection("families").document(family.id).collection("debts").document(docId)
                .set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordDebtPayment(familyId: String, debt: DebtRecord, paymentMinor: Long): Result<Unit> {
        val path = "families/$familyId/debts/${debt.id}"
        return try {
            requireUserId()
            require(paymentMinor > 0L)
            val newPaid = (debt.paidMinor + paymentMinor).coerceAtMost(debt.principalMinor)
            db.collection("families").document(familyId).collection("debts").document(debt.id)
                .update(
                    mapOf(
                        "paidMinor" to newPaid,
                        "settled" to (newPaid >= debt.principalMinor),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteDebt(familyId: String, debtId: String): Result<Unit> {
        val path = "families/$familyId/debts/$debtId"
        return try {
            requireUserId()
            db.collection("families").document(familyId).collection("debts").document(debtId)
                .update(mapOf("deleted" to true, "updatedAt" to FieldValue.serverTimestamp())).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- GROUP DINING & BILL SPLITTING ---

    suspend fun saveSplitGroup(
        family: Family,
        existingId: String?,
        name: String,
        participantNames: List<String>,
        visibility: VisibilityScope
    ): Result<String> {
        val docId = existingId ?: newId("sgrp")
        val path = "families/${family.id}/splitGroups/$docId"
        return try {
            val uid = requireUserId()
            val cleanedNames = participantNames.map { it.trim().take(80) }.filter { it.isNotEmpty() }.distinct().take(20)
            require(name.trim().isNotEmpty() && cleanedNames.isNotEmpty())
            val col = db.collection("families").document(family.id).collection("splitGroups")
            if (existingId == null) {
                col.document(docId).set(
                    mapOf(
                        "familyId" to family.id,
                        "name" to name.trim().take(80),
                        "participantNames" to cleanedNames,
                        "visibility" to visibility.wire,
                        "active" to true,
                        "createdBy" to uid,
                        "memberUids" to family.memberUids,
                        "schemaVersion" to 1L,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                col.document(docId).update(
                    mapOf(
                        "name" to name.trim().take(80),
                        "participantNames" to cleanedNames,
                        "visibility" to visibility.wire,
                        "memberUids" to family.memberUids,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(docId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (existingId == null) OperationType.CREATE else OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun archiveSplitGroup(familyId: String, groupId: String): Result<Unit> {
        val path = "families/$familyId/splitGroups/$groupId"
        return try {
            requireUserId()
            db.collection("families").document(familyId).collection("splitGroups").document(groupId)
                .update(mapOf("active" to false, "updatedAt" to FieldValue.serverTimestamp())).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveSplitExpense(
        family: Family,
        existingId: String?,
        groupId: String,
        entryType: SplitEntryType,
        title: String,
        amountMinor: Long,
        paidByName: String,
        participantNames: List<String>,
        participantSharesMinor: List<Long>,
        splitMode: SplitMode,
        occurredAtMillis: Long,
        note: String,
        visibility: VisibilityScope,
        payerNames: List<String> = emptyList(),
        payerAmountsMinor: List<Long> = emptyList()
    ): Result<Unit> {
        val docId = existingId ?: newId("spex")
        val path = "families/${family.id}/splitExpenses/$docId"
        return try {
            val uid = requireUserId()
            val cleanedParticipants = participantNames.map { it.trim().take(80) }
            val cleanedPayers = payerNames.map { it.trim().take(80) }.filter { it.isNotEmpty() }
            val hasMultiPayer = cleanedPayers.isNotEmpty()
            if (hasMultiPayer) {
                require(
                    cleanedPayers.size in 1..20 &&
                        payerAmountsMinor.size == cleanedPayers.size &&
                        payerAmountsMinor.all { it >= 0L } &&
                        payerAmountsMinor.sum() == amountMinor
                ) { "Invalid multi-payer allocation" }
            }
            val effectivePaidByName = if (cleanedPayers.isNotEmpty()) {
                cleanedPayers.joinToString(", ").take(80)
            } else {
                paidByName.trim().take(80)
            }
            require(
                groupId.isNotBlank() &&
                    title.trim().isNotEmpty() &&
                    amountMinor > 0L &&
                    effectivePaidByName.isNotEmpty() &&
                    cleanedParticipants.size in 1..20 &&
                    cleanedParticipants.all { it.isNotEmpty() } &&
                    participantSharesMinor.size == cleanedParticipants.size &&
                    participantSharesMinor.all { it >= 0L } &&
                    participantSharesMinor.sum() == amountMinor
            ) { "Invalid split expense allocation" }

            val col = db.collection("families").document(family.id).collection("splitExpenses")
            if (existingId == null) {
                val payload = mutableMapOf<String, Any>(
                    "familyId" to family.id,
                    "groupId" to groupId,
                    "entryType" to entryType.wire,
                    "title" to title.trim().take(120),
                    "amountMinor" to amountMinor,
                    "paidByName" to effectivePaidByName,
                    "participantNames" to cleanedParticipants,
                    "participantSharesMinor" to participantSharesMinor,
                    "splitMode" to splitMode.wire,
                    "occurredAtMillis" to occurredAtMillis,
                    "note" to note.trim().take(300),
                    "visibility" to visibility.wire,
                    "deleted" to false,
                    "createdBy" to uid,
                    "memberUids" to family.memberUids,
                    "schemaVersion" to 1L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (hasMultiPayer) {
                    payload["payerNames"] = cleanedPayers
                    payload["payerAmountsMinor"] = payerAmountsMinor
                }
                col.document(docId).set(payload).await()
            } else {
                val updates = mutableMapOf<String, Any>(
                    "entryType" to entryType.wire,
                    "title" to title.trim().take(120),
                    "amountMinor" to amountMinor,
                    "paidByName" to effectivePaidByName,
                    "participantNames" to cleanedParticipants,
                    "participantSharesMinor" to participantSharesMinor,
                    "splitMode" to splitMode.wire,
                    "occurredAtMillis" to occurredAtMillis,
                    "note" to note.trim().take(300),
                    "visibility" to visibility.wire,
                    "memberUids" to family.memberUids,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (hasMultiPayer) {
                    updates["payerNames"] = cleanedPayers
                    updates["payerAmountsMinor"] = payerAmountsMinor
                }
                col.document(docId).update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (existingId == null) OperationType.CREATE else OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun softDeleteSplitExpense(familyId: String, expenseId: String): Result<Unit> {
        val path = "families/$familyId/splitExpenses/$expenseId"
        return try {
            requireUserId()
            db.collection("families").document(familyId).collection("splitExpenses").document(expenseId)
                .update(mapOf("deleted" to true, "updatedAt" to FieldValue.serverTimestamp())).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun createSharedWorkspaceWithSplitGroup(
        workspaceName: String,
        displayName: String,
        groupName: String,
        participantNames: List<String>,
        existingEntries: List<SplitExpense> = emptyList()
    ): Result<String> {
        val cleanWorkspaceName = workspaceName.trim().take(80).ifBlank { groupName.trim().take(80) }
        val cleanGroupName = groupName.trim().take(80).ifBlank { cleanWorkspaceName }
        val cleanedNames = participantNames.map { it.trim().take(80) }.filter { it.isNotEmpty() }.distinct().take(20)
        return try {
            val uid = requireUserId()
            val familyId = createFamilyWorkspace(cleanWorkspaceName, displayName).getOrThrow()
            val famRef = db.collection("families").document(familyId)
            val newGroupId = newId("sgrp")

            // Commit group + copied bills after family doc exists so isFamilyMember(familyId) passes cleanly
            val effectiveParticipants = cleanedNames.ifEmpty { listOf(displayName.trim().take(80).ifBlank { "Member" }) }
            val batch = db.batch()
            batch.set(
                famRef.collection("splitGroups").document(newGroupId),
                mapOf(
                    "familyId" to familyId,
                    "name" to cleanGroupName,
                    "participantNames" to effectiveParticipants,
                    "visibility" to VisibilityScope.SHARED.wire,
                    "active" to true,
                    "createdBy" to uid,
                    "memberUids" to listOf(uid),
                    "schemaVersion" to 1L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            for (entry in existingEntries.filter { !it.deleted }.take(350)) {
                val entryId = newId("spex")
                val entryParticipants = entry.participantNames.map { it.trim().take(80) }.filter { it.isNotEmpty() }
                if (entryParticipants.isEmpty() || entry.participantSharesMinor.size != entryParticipants.size || entry.amountMinor <= 0L) {
                    continue
                }
                val payload = mutableMapOf<String, Any>(
                    "familyId" to familyId,
                    "groupId" to newGroupId,
                    "entryType" to entry.entryType.ifBlank { SplitEntryType.EXPENSE.wire },
                    "title" to entry.title.trim().take(120).ifBlank { "Expense" },
                    "amountMinor" to entry.amountMinor,
                    "paidByName" to entry.paidByName.trim().take(80).ifBlank { effectiveParticipants.first() },
                    "participantNames" to entryParticipants,
                    "participantSharesMinor" to entry.participantSharesMinor,
                    "splitMode" to entry.splitMode.ifBlank { SplitMode.EQUAL.wire },
                    "occurredAtMillis" to if (entry.occurredAtMillis > 0L) entry.occurredAtMillis else System.currentTimeMillis(),
                    "note" to entry.note.trim().take(300),
                    "visibility" to VisibilityScope.SHARED.wire,
                    "deleted" to false,
                    "createdBy" to uid,
                    "memberUids" to listOf(uid),
                    "schemaVersion" to 1L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                val cleanedPayers = entry.payerNames.map { it.trim().take(80) }.filter { it.isNotEmpty() }
                if (cleanedPayers.isNotEmpty() && entry.payerAmountsMinor.size == cleanedPayers.size) {
                    payload["payerNames"] = cleanedPayers
                    payload["payerAmountsMinor"] = entry.payerAmountsMinor
                }
                batch.set(famRef.collection("splitExpenses").document(entryId), payload)
            }
            batch.commit().await()
            Result.success(familyId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "families/shared_split")
            Result.failure(e)
        }
    }

    suspend fun shareSplitGroupWithMembers(
        family: Family,
        group: SplitGroup,
        entries: List<SplitExpense>
    ): Result<Unit> {
        val path = "families/${family.id}/splitGroups/${group.id}"
        return try {
            val uid = requireUserId()
            val isAdmin = uid in family.adminUids || family.ownerId == uid
            val famRef = db.collection("families").document(family.id)
            val batch = db.batch()
            batch.update(
                famRef.collection("splitGroups").document(group.id),
                mapOf(
                    "visibility" to VisibilityScope.SHARED.wire,
                    "memberUids" to family.memberUids,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            for (entry in entries.filter { !it.deleted }.take(350)) {
                if (entry.createdBy == uid || isAdmin) {
                    batch.update(
                        famRef.collection("splitExpenses").document(entry.id),
                        mapOf(
                            "visibility" to VisibilityScope.SHARED.wire,
                            "memberUids" to family.memberUids,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- BACKUP & RESTORE (JSON / CSV) ---

    fun exportBackupJson(
        family: Family,
        accounts: List<Account>,
        categories: List<Category>,
        transactions: List<TransactionRecord>,
        budgets: List<Budget>,
        goals: List<SavingsGoal>,
        debts: List<DebtRecord>
    ): String {
        val root = JSONObject()
        root.put("schemaVersion", 1)
        root.put("exportedAtMillis", System.currentTimeMillis())
        root.put("familyName", family.name)
        root.put("accounts", JSONArray().apply {
            accounts.forEach { a ->
                put(JSONObject().apply {
                    put("id", a.id)
                    put("name", a.name)
                    put("accountType", a.accountType)
                    if (a.accountNumber.isNotBlank()) put("accountNumber", a.accountNumber)
                    put("openingBalanceMinor", a.openingBalanceMinor)
                    put("currency", a.currency)
                    put("visibility", a.visibility)
                    put("active", a.active)
                })
            }
        })
        root.put("categories", JSONArray().apply {
            categories.forEach { c ->
                put(JSONObject().apply {
                    put("id", c.id)
                    put("key", c.key)
                    put("name", c.name)
                    put("categoryType", c.categoryType)
                    put("iconKey", c.iconKey)
                    put("colorHex", c.colorHex)
                    put("visibility", c.visibility)
                    put("active", c.active)
                    put("builtIn", c.builtIn)
                })
            }
        })
        root.put("transactions", JSONArray().apply {
            transactions.forEach { t ->
                put(JSONObject().apply {
                    put("id", t.id)
                    put("type", t.type)
                    put("amountMinor", t.amountMinor)
                    put("currency", t.currency)
                    put("categoryId", t.categoryId)
                    put("accountId", t.accountId)
                    if (t.toAccountId != null) put("toAccountId", t.toAccountId)
                    if (t.transferId != null) put("transferId", t.transferId)
                    put("paymentMethod", t.paymentMethod)
                    if (t.referenceNumber.isNotBlank()) put("referenceNumber", t.referenceNumber)
                    put("occurredAtMillis", t.occurredAtMillis)
                    put("note", t.note)
                    put("visibility", t.visibility)
                    put("deleted", t.deleted)
                })
            }
        })
        root.put("budgets", JSONArray().apply {
            budgets.forEach { b ->
                put(JSONObject().apply {
                    put("id", b.id)
                    put("categoryId", b.categoryId)
                    put("monthKey", b.monthKey)
                    put("limitMinor", b.limitMinor)
                    put("warningPercent", b.warningPercent)
                    put("visibility", b.visibility)
                    put("active", b.active)
                })
            }
        })
        root.put("savingsGoals", JSONArray().apply {
            goals.forEach { g ->
                put(JSONObject().apply {
                    put("id", g.id)
                    put("title", g.title)
                    put("targetMinor", g.targetMinor)
                    put("savedMinor", g.savedMinor)
                    put("visibility", g.visibility)
                    put("completed", g.completed)
                    put("deleted", g.deleted)
                })
            }
        })
        root.put("debts", JSONArray().apply {
            debts.forEach { d ->
                put(JSONObject().apply {
                    put("id", d.id)
                    put("direction", d.direction)
                    put("personName", d.personName)
                    put("principalMinor", d.principalMinor)
                    put("paidMinor", d.paidMinor)
                    put("note", d.note)
                    put("visibility", d.visibility)
                    put("settled", d.settled)
                    put("deleted", d.deleted)
                })
            }
        })
        return root.toString(2)
    }

    fun exportTransactionsCsv(
        transactions: List<TransactionRecord>,
        accounts: List<Account>,
        categories: List<Category>,
        includeNumbers: Boolean = false
    ): String {
        val accMap = accounts.associateBy { it.id }
        val catMap = categories.associateBy { it.key }
        val sb = StringBuilder()
        if (includeNumbers) {
            sb.appendLine("id,date,type,amount_bdt,currency,category,account,account_number,to_account,reference_number,visibility,note,deleted")
        } else {
            sb.appendLine("id,date,type,amount_bdt,currency,category,account,to_account,visibility,note,deleted")
        }
        for (tx in transactions.sortedByDescending { it.occurredAtMillis }) {
            val catName = (catMap[tx.categoryId]?.name ?: tx.categoryId).replace("\"", "\"\"")
            val acc = accMap[tx.accountId]
            val accName = (acc?.name ?: tx.accountId).replace("\"", "\"\"")
            val accNum = (acc?.accountNumber ?: "").replace("\"", "\"\"")
            val refNum = tx.referenceNumber.replace("\"", "\"\"")
            val toAccName = (tx.toAccountId?.let { accMap[it]?.name ?: it } ?: "").replace("\"", "\"\"")
            val noteEscaped = tx.note.replace("\"", "\"\"").replace("\n", " ")
            val dateStr = MoneyFormatter.formatDateTime(tx.occurredAtMillis, AppLanguage.EN).replace("\"", "\"\"")
            val amountStr = MoneyFormatter.minorToEditableString(tx.amountMinor)
            if (includeNumbers) {
                sb.appendLine(
                    "\"${tx.id}\",\"$dateStr\",\"${tx.type}\",$amountStr,\"${tx.currency}\",\"$catName\",\"$accName\",\"$accNum\",\"$toAccName\",\"$refNum\",\"${tx.visibility}\",\"$noteEscaped\",${tx.deleted}"
                )
            } else {
                sb.appendLine(
                    "\"${tx.id}\",\"$dateStr\",\"${tx.type}\",$amountStr,\"${tx.currency}\",\"$catName\",\"$accName\",\"$toAccName\",\"${tx.visibility}\",\"$noteEscaped\",${tx.deleted}"
                )
            }
        }
        return sb.toString()
    }

    fun parseBackupPreview(rawJson: String): Result<BackupPreview> = try {
        val root = JSONObject(rawJson)
        val preview = BackupPreview(
            familyName = root.optString("familyName", "Backup"),
            exportedAtMillis = root.optLong("exportedAtMillis", 0L),
            accountsCount = root.optJSONArray("accounts")?.length() ?: 0,
            categoriesCount = root.optJSONArray("categories")?.length() ?: 0,
            transactionsCount = root.optJSONArray("transactions")?.length() ?: 0,
            budgetsCount = root.optJSONArray("budgets")?.length() ?: 0,
            goalsCount = root.optJSONArray("savingsGoals")?.length() ?: 0,
            debtsCount = root.optJSONArray("debts")?.length() ?: 0,
            rawJson = rawJson
        )
        Result.success(preview)
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun restoreFromBackupJson(family: Family, rawJson: String): Result<Int> {
        val path = "families/${family.id}/restore"
        return try {
            val uid = requireUserId()
            val root = JSONObject(rawJson)
            val famRef = db.collection("families").document(family.id)
            var restoredCount = 0
            val batch = db.batch()

            fun commitBatchIfNeeded(currentBatch: com.google.firebase.firestore.WriteBatch, count: Int): Boolean =
                count > 0

            val accountsArr = root.optJSONArray("accounts") ?: JSONArray()
            for (i in 0 until accountsArr.length()) {
                val o = accountsArr.getJSONObject(i)
                val docId = sanitizeId(o.optString("id"))
                val payload = mapOf(
                    "familyId" to family.id,
                    "name" to o.optString("name", "Account").take(60),
                    "accountType" to o.optString("accountType", "cash"),
                    "accountNumber" to o.optString("accountNumber", "").take(40),
                    "openingBalanceMinor" to o.optLong("openingBalanceMinor", 0L).coerceAtLeast(0L),
                    "currency" to o.optString("currency", "BDT"),
                    "visibility" to o.optString("visibility", "personal"),
                    "active" to o.optBoolean("active", true),
                    "createdBy" to uid,
                    "memberUids" to family.memberUids,
                    "schemaVersion" to 1L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                batch.set(famRef.collection("accounts").document(docId), payload, SetOptions.merge())
                restoredCount++
                if (restoredCount >= 350) break
            }

            val txArr = root.optJSONArray("transactions") ?: JSONArray()
            for (i in 0 until txArr.length()) {
                if (restoredCount >= 400) break
                val o = txArr.getJSONObject(i)
                val docId = sanitizeId(o.optString("id"))
                val amt = o.optLong("amountMinor", 0L)
                if (amt <= 0L) continue
                val type = o.optString("type", "expense")
                val toAcc = o.optString("toAccountId").takeIf { it.isNotBlank() && type == "transfer" }
                val payload = mapOf(
                    "familyId" to family.id,
                    "type" to type,
                    "amountMinor" to amt,
                    "currency" to o.optString("currency", "BDT"),
                    "categoryId" to o.optString("categoryId", "other"),
                    "accountId" to o.optString("accountId", "acc_cash"),
                    "toAccountId" to toAcc,
                    "transferId" to o.optString("transferId").takeIf { it.isNotBlank() && type == "transfer" },
                    "paymentMethod" to o.optString("paymentMethod", "").take(40),
                    "referenceNumber" to o.optString("referenceNumber", "").take(60),
                    "occurredAtMillis" to o.optLong("occurredAtMillis", System.currentTimeMillis()),
                    "note" to o.optString("note", "").take(300),
                    "visibility" to o.optString("visibility", "personal"),
                    "deleted" to o.optBoolean("deleted", false),
                    "createdBy" to uid,
                    "updatedBy" to uid,
                    "memberUids" to family.memberUids,
                    "schemaVersion" to 1L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                batch.set(famRef.collection("transactions").document(docId), payload, SetOptions.merge())
                restoredCount++
            }

            if (commitBatchIfNeeded(batch, restoredCount)) {
                batch.commit().await()
            }
            Result.success(restoredCount)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    private fun logFlowError(error: Throwable, operationType: OperationType, path: String, uid: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
    }
}
