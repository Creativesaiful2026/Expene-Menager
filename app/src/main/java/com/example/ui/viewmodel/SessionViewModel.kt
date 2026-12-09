package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.AppLanguage
import com.example.data.model.Family
import com.example.data.model.SplitExpense
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.repository.ExpenseRepository
import com.example.data.repository.PreferencesRepository
import com.example.ui.theme.ThemeMode
import com.google.firebase.auth.FirebaseUser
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

data class SessionBootstrap(
    val profile: UserProfile?,
    val families: List<Family>
)

class SessionViewModel(
    private val repository: ExpenseRepository,
    private val prefsRepo: PreferencesRepository,
    private val user: FirebaseUser
) : ViewModel() {

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _joinRequestSentFamily = MutableStateFlow<String?>(null)
    val joinRequestSentFamily: StateFlow<String?> = _joinRequestSentFamily.asStateFlow()

    private val _isProvisioningPersonal = MutableStateFlow(false)
    val isProvisioningPersonal: StateFlow<Boolean> = _isProvisioningPersonal.asStateFlow()

    private var personalProvisionAttempted = false

    val pendingJoinFamily: StateFlow<Pair<String, String>?> = prefsRepo.pendingJoinFamilyFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = null
        )

    init {
        viewModelScope.launch {
            repository.ensureUserProfile(user, AppLanguage.BN.wire, ThemeMode.SYSTEM.wireValue)
        }
    }

    val bootstrapState: StateFlow<UiState<SessionBootstrap>> = combine(
        repository.observeUserProfile(user.uid),
        repository.observeUserFamilies(user.uid)
    ) { profile, families ->
        SessionBootstrap(profile = profile, families = families)
    }
        .map<SessionBootstrap, UiState<SessionBootstrap>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing session bootstrap", rootError)
            emit(UiState.Error(rootError.localizedMessage ?: "Failed to load account"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    fun ensurePersonalWorkspaceOnFirstLogin(personalName: String, forceRetry: Boolean = false) {
        if (personalProvisionAttempted && !forceRetry) return
        personalProvisionAttempted = true
        viewModelScope.launch {
            _isProvisioningPersonal.value = true
            _actionMessage.value = null
            repository.ensureUserProfile(user, AppLanguage.BN.wire, ThemeMode.SYSTEM.wireValue)
            val res = repository.ensurePersonalWorkspace(
                displayName = user.displayName ?: "User",
                personalName = personalName,
                switchActive = true,
                onlyIfNoFamilies = !forceRetry
            )
            _isProvisioningPersonal.value = false
            res.onFailure {
                _actionMessage.value = it.localizedMessage ?: "Failed to initialize personal workspace"
            }
        }
    }

    fun openOrCreatePersonalWorkspace(personalName: String, onResult: ((Boolean, String) -> Unit)? = null) {
        viewModelScope.launch {
            _isBusy.value = true
            _actionMessage.value = null
            val res = repository.ensurePersonalWorkspace(
                displayName = user.displayName ?: "User",
                personalName = personalName,
                switchActive = true,
                onlyIfNoFamilies = false
            )
            _isBusy.value = false
            res.onSuccess { famId ->
                onResult?.invoke(true, famId)
            }.onFailure { err ->
                val msg = err.localizedMessage ?: "Failed to open personal workspace"
                _actionMessage.value = msg
                onResult?.invoke(false, msg)
            }
        }
    }

    fun createWorkspace(name: String, onResult: ((Boolean, String) -> Unit)? = null) {
        viewModelScope.launch {
            _isBusy.value = true
            _actionMessage.value = null
            val res = repository.createFamilyWorkspace(name, user.displayName ?: "User")
            _isBusy.value = false
            res.onSuccess { famId ->
                onResult?.invoke(true, famId)
            }.onFailure { err ->
                val msg = err.localizedMessage ?: "Failed to create workspace"
                _actionMessage.value = msg
                onResult?.invoke(false, msg)
            }
        }
    }

    fun promoteSplitGroupToSharedWorkspace(
        workspaceName: String,
        groupName: String,
        participantNames: List<String>,
        existingEntries: List<SplitExpense>,
        onResult: ((Boolean, String) -> Unit)? = null
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            _actionMessage.value = null
            val res = repository.createSharedWorkspaceWithSplitGroup(
                workspaceName = workspaceName,
                displayName = user.displayName ?: "User",
                groupName = groupName,
                participantNames = participantNames,
                existingEntries = existingEntries
            )
            _isBusy.value = false
            res.onSuccess { famId ->
                onResult?.invoke(true, famId)
            }.onFailure { err ->
                val msg = err.localizedMessage ?: "Failed to create shared group"
                _actionMessage.value = msg
                onResult?.invoke(false, msg)
            }
        }
    }

    fun sendJoinRequest(
        inviteCode: String,
        onResult: ((Boolean, String) -> Unit)? = null
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            _actionMessage.value = null
            val res = repository.submitJoinRequestByCode(inviteCode, user.displayName ?: "Member")
            _isBusy.value = false
            res.onSuccess { (famId, famName) ->
                _joinRequestSentFamily.value = famName
                prefsRepo.setPendingJoinFamily(famId, famName)
                onResult?.invoke(true, famName)
            }.onFailure { err ->
                val msg = err.localizedMessage ?: "Invalid code"
                _actionMessage.value = msg
                onResult?.invoke(false, msg)
            }
        }
    }

    fun clearPendingJoinRequest() {
        viewModelScope.launch {
            _joinRequestSentFamily.value = null
            prefsRepo.clearPendingJoinFamily()
        }
    }

    fun switchActiveFamily(familyId: String) {
        viewModelScope.launch {
            repository.updateUserPreferences(user.uid, activeFamilyId = familyId)
        }
    }

    fun setLanguage(lang: AppLanguage) {
        viewModelScope.launch {
            prefsRepo.setLanguage(lang)
            repository.updateUserPreferences(user.uid, language = lang)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            prefsRepo.setThemeMode(mode)
            repository.updateUserPreferences(user.uid, themeMode = mode.wireValue)
        }
    }

    fun clearMessage() {
        _actionMessage.value = null
    }

    private companion object {
        const val TAG = "SessionVM"
    }
}
