package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.core.AppLanguage
import com.example.core.ConnectivityObserver
import com.example.core.GuestPreviewData
import com.example.core.LocalStrings
import com.example.core.stringsFor
import com.example.data.model.Family
import com.example.data.model.SplitExpense
import com.example.data.model.SyncState
import com.example.data.model.TransactionRecord
import com.example.data.model.TransactionType
import com.example.data.model.UiState
import com.example.data.repository.ExpenseRepository
import com.example.data.repository.PreferencesRepository
import com.example.ui.components.CustomBottomNavigationBar
import com.example.ui.components.NavTabSpec
import com.example.ui.components.OfflineBanner
import com.example.ui.components.SyncStatusPill
import com.example.ui.screens.AddTransactionSheet
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BudgetScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.SettingsAndMoreScreen
import com.example.ui.screens.SettingsSubScreen
import com.example.ui.screens.TransactionsScreen
import com.example.ui.screens.onGoogleSignInClicked
import com.example.ui.screens.signOutUser
import com.example.ui.theme.AppThemePalette
import com.example.ui.theme.BottomNavStyle
import com.example.ui.theme.ExpenseCoral
import com.example.ui.theme.ExpenseManagerTheme
import com.example.ui.theme.HeroCardStyle
import com.example.ui.theme.IncomeGreen
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.TransferBlue
import com.example.ui.viewmodel.SessionViewModel
import com.example.ui.viewmodel.WorkspaceData
import com.example.ui.viewmodel.WorkspaceViewModel
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

enum class MainTab {
    HOME,
    TRANSACTIONS,
    BUDGET,
    REPORTS,
    SETTINGS
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ExpenseManagerApp()
        }
    }
}

@Composable
fun ExpenseManagerApp() {
    val context = LocalContext.current
    val prefsRepo = remember(context) { PreferencesRepository(context) }
    val language by prefsRepo.languageFlow.collectAsStateWithLifecycle(initialValue = AppLanguage.BN)
    val themeMode by prefsRepo.themeModeFlow.collectAsStateWithLifecycle(initialValue = ThemeMode.SYSTEM)
    val themePalette by prefsRepo.themePaletteFlow.collectAsStateWithLifecycle(initialValue = AppThemePalette.EMERALD)
    val heroCardStyle by prefsRepo.heroCardStyleFlow.collectAsStateWithLifecycle(initialValue = HeroCardStyle.GRADIENT_WAVE)
    val bottomNavStyle by prefsRepo.bottomNavStyleFlow.collectAsStateWithLifecycle(initialValue = BottomNavStyle.SPOTLIGHT_GLOW)
    val scope = rememberCoroutineScope()

    val isFirebaseInitialized = remember(context) {
        runCatching {
            FirebaseApp.getApps(context).isNotEmpty() || FirebaseApp.initializeApp(context) != null
        }.getOrDefault(false)
    }

    CompositionLocalProvider(LocalStrings provides stringsFor(language)) {
        ExpenseManagerTheme(themeMode = themeMode, themePalette = themePalette) {
            if (!isFirebaseInitialized) {
                FirebaseSetupMissingScreen(
                    language = language,
                    onToggleLanguage = {
                        val next = if (language == AppLanguage.BN) AppLanguage.EN else AppLanguage.BN
                        scope.launch { prefsRepo.setLanguage(next) }
                    }
                )
            } else {
                FirebaseAuthenticatedRoot(
                    language = language,
                    themeMode = themeMode,
                    themePalette = themePalette,
                    heroCardStyle = heroCardStyle,
                    bottomNavStyle = bottomNavStyle,
                    prefsRepo = prefsRepo,
                    onToggleLanguage = {
                        val next = if (language == AppLanguage.BN) AppLanguage.EN else AppLanguage.BN
                        scope.launch { prefsRepo.setLanguage(next) }
                    }
                )
            }
        }
    }
}

@Composable
private fun FirebaseAuthenticatedRoot(
    language: AppLanguage,
    themeMode: ThemeMode,
    themePalette: AppThemePalette,
    heroCardStyle: HeroCardStyle,
    bottomNavStyle: BottomNavStyle,
    prefsRepo: PreferencesRepository,
    onToggleLanguage: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var isGuestMode by remember { mutableStateOf(false) }
    var startOnLoginPage by remember { mutableStateOf(false) }
    var skipAutoSignIn by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(currentUser) {
        if (currentUser != null) {
            isGuestMode = false
        }
    }

    val user = currentUser
    when {
        user == null && !isGuestMode -> {
            AuthScreen(
                language = language,
                startOnLoginPage = startOnLoginPage,
                skipAutoSignIn = skipAutoSignIn,
                onToggleLanguage = onToggleLanguage,
                onEnterGuestMode = { isGuestMode = true },
                onAuthSuccess = {
                    isGuestMode = false
                    currentUser = Firebase.auth.currentUser
                }
            )
        }
        user == null && isGuestMode -> {
            val guestPreview = remember(language) { GuestPreviewData.build(language) }
            key("guest_preview_session") {
                WorkspaceMainShell(
                    user = null,
                    isGuestMode = true,
                    familyId = GuestPreviewData.GUEST_FAMILY_ID,
                    allFamilies = listOf(guestPreview.family),
                    pendingJoinFamilyName = null,
                    language = language,
                    themeMode = themeMode,
                    themePalette = themePalette,
                    heroCardStyle = heroCardStyle,
                    bottomNavStyle = bottomNavStyle,
                    onChangeLanguage = { lang -> scope.launch { prefsRepo.setLanguage(lang) } },
                    onChangeTheme = { mode -> scope.launch { prefsRepo.setThemeMode(mode) } },
                    onChangeThemePalette = { pal -> scope.launch { prefsRepo.setThemePalette(pal) } },
                    onChangeHeroCardStyle = { style -> scope.launch { prefsRepo.setHeroCardStyle(style) } },
                    onChangeBottomNavStyle = { style -> scope.launch { prefsRepo.setBottomNavStyle(style) } },
                    onSwitchFamily = {},
                    onSwitchFamilyFromGroupSplit = {},
                    onSendJoinRequest = { _, _ -> },
                    onCreateWorkspace = { _, _ -> },
                    onPromoteGroupToShared = { _, _, _, _, _ -> },
                    onOpenPersonalWorkspace = {},
                    onSignOut = {
                        startOnLoginPage = true
                        skipAutoSignIn = true
                        isGuestMode = false
                    },
                    onGuestGoogleSignInSuccess = {
                        isGuestMode = false
                        currentUser = Firebase.auth.currentUser
                    },
                    onExitGuestToLogin = {
                        startOnLoginPage = true
                        skipAutoSignIn = true
                        isGuestMode = false
                    }
                )
            }
        }
        user != null -> {
            key(user.uid) {
                AuthenticatedSessionHost(
                    user = user,
                    language = language,
                    themeMode = themeMode,
                    themePalette = themePalette,
                    heroCardStyle = heroCardStyle,
                    bottomNavStyle = bottomNavStyle,
                    prefsRepo = prefsRepo
                )
            }
        }
    }
}

@Composable
private fun FirebaseSetupMissingScreen(
    language: AppLanguage,
    onToggleLanguage: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Scaffold(contentWindowInsets = WindowInsets.safeDrawing) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    OutlinedButton(onClick = onToggleLanguage) {
                        Icon(Icons.Filled.Translate, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.size(6.dp))
                        Text(if (language == AppLanguage.BN) "English" else "বাংলা")
                    }
                }

                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .widthIn(max = 520.dp)
                        .fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CloudOff,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            text = if (language == AppLanguage.BN) "Firebase কনফিগারেশন পাওয়া যায়নি" else "Firebase Configuration Missing",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = if (language == AppLanguage.BN) {
                                "এই APK বিল্ডে google-services.json যুক্ত ছিল না বলে লগইন ও ক্লাউড ডাটাবেস চালু করা যায়নি।\n\nGitHub Actions থেকে কাজ করা APK বানাতে GitHub Repo Settings → Secrets and variables → Actions-এ GOOGLE_SERVICES_JSON ও DEBUG_KEYSTORE_BASE64 যোগ করে আবার বিল্ড করুন (অথবা AI Studio থেকে সরাসরি APK ডাউনলোড করুন)।"
                            } else {
                                "This APK was built without app/google-services.json, so Firebase Auth and Firestore are not configured.\n\nAdd GOOGLE_SERVICES_JSON and DEBUG_KEYSTORE_BASE64 in GitHub Repository Settings → Secrets and variables → Actions and re-run Build Android APK, or export the APK directly from AI Studio."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun AuthenticatedSessionHost(
    user: FirebaseUser,
    language: AppLanguage,
    themeMode: ThemeMode,
    themePalette: AppThemePalette,
    heroCardStyle: HeroCardStyle,
    bottomNavStyle: BottomNavStyle,
    prefsRepo: PreferencesRepository
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val sessionVm: SessionViewModel = viewModel(
        key = user.uid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                SessionViewModel(
                    repository = ExpenseRepository(app),
                    prefsRepo = prefsRepo,
                    user = user
                )
            }
        }
    )

    val bootstrapState by sessionVm.bootstrapState.collectAsStateWithLifecycle()
    val isBusy by sessionVm.isBusy.collectAsStateWithLifecycle()
    val isProvisioningPersonal by sessionVm.isProvisioningPersonal.collectAsStateWithLifecycle()
    val actionMessage by sessionVm.actionMessage.collectAsStateWithLifecycle()
    val pendingJoinFamily by sessionVm.pendingJoinFamily.collectAsStateWithLifecycle()
    var pendingReturnTab by remember { mutableStateOf<MainTab?>(null) }
    var pendingReturnSettingsSub by remember { mutableStateOf<SettingsSubScreen?>(null) }
    val s = LocalStrings.current

    when (val state = bootstrapState) {
        UiState.Loading -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
        is UiState.Error -> {
            Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(state.message, color = MaterialTheme.colorScheme.error)
                    Button(onClick = { signOutUser(credentialManager, scope) }) {
                        Text(s.signOutBtn)
                    }
                }
            }
        }
        is UiState.Success -> {
            val families = state.data.families
            val profile = state.data.profile
            val activeFamily = families.firstOrNull { it.id == profile?.activeFamilyId }
                ?: families.firstOrNull()

            // Automatically start every signed-in user in their Personal Workspace (no forced role/family setup)
            LaunchedEffect(user.uid, families.isEmpty()) {
                if (families.isEmpty()) {
                    sessionVm.ensurePersonalWorkspaceOnFirstLogin(s.personalWorkspaceTitle)
                }
            }

            // Auto-switch into newly approved family when Admin approves join request
            LaunchedEffect(families, pendingJoinFamily) {
                val pendingId = pendingJoinFamily?.first
                if (!pendingId.isNullOrBlank() && families.any { it.id == pendingId }) {
                    sessionVm.switchActiveFamily(pendingId)
                    sessionVm.clearPendingJoinRequest()
                }
            }

            // Sync remote profile prefs into DataStore if present
            LaunchedEffect(profile?.language, profile?.themeMode) {
                profile?.let {
                    prefsRepo.setLanguage(AppLanguage.fromWire(it.language))
                    prefsRepo.setThemeMode(ThemeMode.fromWire(it.themeMode))
                }
            }

            if (activeFamily == null) {
                if (isProvisioningPersonal || actionMessage == null) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else {
                    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(actionMessage ?: "", color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center)
                            Button(
                                onClick = {
                                    sessionVm.ensurePersonalWorkspaceOnFirstLogin(s.personalWorkspaceTitle, forceRetry = true)
                                },
                                enabled = !isBusy
                            ) {
                                Text(s.retryBtn)
                            }
                            OutlinedButton(onClick = { signOutUser(credentialManager, scope) }) {
                                Text(s.signOutBtn)
                            }
                        }
                    }
                }
            } else {
                key("${user.uid}_${activeFamily.id}") {
                    val startTab = remember(activeFamily.id) { pendingReturnTab ?: MainTab.HOME }
                    val startSub = remember(activeFamily.id) { pendingReturnSettingsSub ?: SettingsSubScreen.HUB }
                    LaunchedEffect(activeFamily.id) {
                        pendingReturnTab = null
                        pendingReturnSettingsSub = null
                    }
                    WorkspaceMainShell(
                        user = user,
                        familyId = activeFamily.id,
                        allFamilies = families,
                        pendingJoinFamilyName = pendingJoinFamily?.second,
                        language = language,
                        themeMode = themeMode,
                        themePalette = themePalette,
                        heroCardStyle = heroCardStyle,
                        bottomNavStyle = bottomNavStyle,
                        initialTab = startTab,
                        initialSettingsSubScreen = startSub,
                        onChangeLanguage = sessionVm::setLanguage,
                        onChangeTheme = sessionVm::setThemeMode,
                        onChangeThemePalette = { pal -> scope.launch { prefsRepo.setThemePalette(pal) } },
                        onChangeHeroCardStyle = { style -> scope.launch { prefsRepo.setHeroCardStyle(style) } },
                        onChangeBottomNavStyle = { style -> scope.launch { prefsRepo.setBottomNavStyle(style) } },
                        onSwitchFamily = sessionVm::switchActiveFamily,
                        onSwitchFamilyFromGroupSplit = { targetFamilyId ->
                            pendingReturnTab = MainTab.SETTINGS
                            pendingReturnSettingsSub = SettingsSubScreen.GROUP_SPLIT
                            sessionVm.switchActiveFamily(targetFamilyId)
                        },
                        onSendJoinRequest = sessionVm::sendJoinRequest,
                        onCreateWorkspace = sessionVm::createWorkspace,
                        onPromoteGroupToShared = { workspaceName, groupName, participants, entries, cb ->
                            pendingReturnTab = MainTab.SETTINGS
                            pendingReturnSettingsSub = SettingsSubScreen.GROUP_SPLIT
                            sessionVm.promoteSplitGroupToSharedWorkspace(workspaceName, groupName, participants, entries) { ok, info ->
                                if (!ok) {
                                    pendingReturnTab = null
                                    pendingReturnSettingsSub = null
                                }
                                cb(ok, info)
                            }
                        },
                        onOpenPersonalWorkspace = { cb ->
                            sessionVm.openOrCreatePersonalWorkspace(s.personalWorkspaceTitle, cb)
                        },
                        onSignOut = { signOutUser(credentialManager, scope) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WorkspaceMainShell(
    user: FirebaseUser?,
    isGuestMode: Boolean = false,
    familyId: String,
    allFamilies: List<Family>,
    pendingJoinFamilyName: String?,
    language: AppLanguage,
    themeMode: ThemeMode,
    themePalette: AppThemePalette,
    heroCardStyle: HeroCardStyle,
    bottomNavStyle: BottomNavStyle,
    initialTab: MainTab = MainTab.HOME,
    initialSettingsSubScreen: SettingsSubScreen = SettingsSubScreen.HUB,
    onChangeLanguage: (AppLanguage) -> Unit,
    onChangeTheme: (ThemeMode) -> Unit,
    onChangeThemePalette: (AppThemePalette) -> Unit,
    onChangeHeroCardStyle: (HeroCardStyle) -> Unit,
    onChangeBottomNavStyle: (BottomNavStyle) -> Unit,
    onSwitchFamily: (String) -> Unit,
    onSwitchFamilyFromGroupSplit: (String) -> Unit,
    onSendJoinRequest: (String, (Boolean, String) -> Unit) -> Unit,
    onCreateWorkspace: (String, (Boolean, String) -> Unit) -> Unit,
    onPromoteGroupToShared: (String, String, List<String>, List<SplitExpense>, (Boolean, String) -> Unit) -> Unit,
    onOpenPersonalWorkspace: ((Boolean, String) -> Unit) -> Unit,
    onSignOut: () -> Unit,
    onGuestGoogleSignInSuccess: () -> Unit = {},
    onExitGuestToLogin: () -> Unit = {}
) {
    val s = LocalStrings.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val currentUid = if (isGuestMode) GuestPreviewData.GUEST_UID else requireNotNull(user).uid
    val resolvedDisplayName = if (isGuestMode) {
        if (language == AppLanguage.BN) "গেস্ট ভিজিটর" else "Guest Visitor"
    } else {
        user?.displayName ?: "User"
    }
    val resolvedEmail = if (isGuestMode) s.guestBannerText else (user?.email ?: "")
    val resolvedPhotoUrl = if (isGuestMode) null else user?.photoUrl?.toString()

    val workspaceVm: WorkspaceViewModel = viewModel(
        key = if (isGuestMode) "guest_preview_vm" else "${currentUid}_$familyId",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                if (isGuestMode) {
                    WorkspaceViewModel(
                        repository = null,
                        connectivityObserver = null,
                        currentUserId = GuestPreviewData.GUEST_UID,
                        familyId = GuestPreviewData.GUEST_FAMILY_ID,
                        isGuestMode = true,
                        guestPreviewData = GuestPreviewData.build(language)
                    )
                } else {
                    WorkspaceViewModel(
                        repository = ExpenseRepository(app),
                        connectivityObserver = ConnectivityObserver(app),
                        currentUserId = currentUid,
                        familyId = familyId
                    )
                }
            }
        }
    )

    LaunchedEffect(isGuestMode, language) {
        if (isGuestMode) {
            workspaceVm.updateGuestPreviewData(GuestPreviewData.build(language))
        }
    }

    val workspaceState by workspaceVm.workspaceState.collectAsStateWithLifecycle()
    val scopeFilter by workspaceVm.scopeFilter.collectAsStateWithLifecycle()
    val periodFilter by workspaceVm.periodFilter.collectAsStateWithLifecycle()
    val searchQuery by workspaceVm.searchQuery.collectAsStateWithLifecycle()
    val txTypeFilter by workspaceVm.txTypeFilter.collectAsStateWithLifecycle()
    val selectedMonthKey by workspaceVm.selectedMonthKey.collectAsStateWithLifecycle()
    val feedback by workspaceVm.feedbackMessage.collectAsStateWithLifecycle()
    val backupPreview by workspaceVm.backupPreview.collectAsStateWithLifecycle()
    val guestLoginPrompt by workspaceVm.guestLoginPrompt.collectAsStateWithLifecycle()

    LaunchedEffect(feedback) {
        feedback?.let {
            snackbarHostState.showSnackbar(it)
            workspaceVm.clearFeedback()
        }
    }

    var currentTab by remember(initialTab) { mutableStateOf(initialTab) }
    var settingsSubScreen by remember(initialSettingsSubScreen) { mutableStateOf(initialSettingsSubScreen) }
    var showFabMenu by remember { mutableStateOf(false) }
    var sheetType by remember { mutableStateOf<TransactionType?>(null) }
    var editingTx by remember { mutableStateOf<TransactionRecord?>(null) }
    var showPendingSignOutDialog by remember { mutableStateOf(false) }
    var isGuestSigningIn by remember { mutableStateOf(false) }
    var guestSignInError by remember { mutableStateOf<String?>(null) }

    if (isGuestMode) {
        BackHandler {
            if (currentTab != MainTab.HOME) {
                currentTab = MainTab.HOME
            } else {
                onExitGuestToLogin()
            }
        }
    }

    val navItems = listOf(
        NavTabSpec(MainTab.HOME, s.navHome, Icons.Filled.Home, Icons.Outlined.Home),
        NavTabSpec(MainTab.TRANSACTIONS, s.navTransactions, Icons.AutoMirrored.Filled.ReceiptLong, Icons.AutoMirrored.Outlined.ReceiptLong),
        NavTabSpec(MainTab.BUDGET, s.navBudget, Icons.Filled.PieChart, Icons.Outlined.PieChart),
        NavTabSpec(MainTab.REPORTS, s.navReports, Icons.Filled.Analytics, Icons.Outlined.Analytics),
        NavTabSpec(MainTab.SETTINGS, s.navSettings, Icons.Filled.Settings, Icons.Outlined.Settings)
    )

    val successData = (workspaceState as? UiState.Success<WorkspaceData>)?.data

    if (isGuestMode && guestLoginPrompt) {
        AlertDialog(
            onDismissRequest = {
                if (!isGuestSigningIn) {
                    guestSignInError = null
                    workspaceVm.dismissGuestLoginPrompt()
                }
            },
            icon = {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            title = {
                Text(s.guestLoginDialogTitle, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = s.guestLoginDialogBody,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (guestSignInError != null) {
                        Text(
                            text = guestSignInError ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        isGuestSigningIn = true
                        guestSignInError = null
                        val credMgr = CredentialManager.create(context)
                        onGoogleSignInClicked(
                            context = context,
                            credentialManager = credMgr,
                            onAuthSuccess = {
                                isGuestSigningIn = false
                                workspaceVm.dismissGuestLoginPrompt()
                                onGuestGoogleSignInSuccess()
                            },
                            onAuthError = { err ->
                                isGuestSigningIn = false
                                guestSignInError = err
                            },
                            scope = scope,
                            onAuthCancelled = {
                                isGuestSigningIn = false
                            }
                        )
                    },
                    enabled = !isGuestSigningIn,
                    modifier = Modifier.testTag("guest_dialog_google_login_btn")
                ) {
                    if (isGuestSigningIn) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(Modifier.size(8.dp))
                        Text(s.signingIn)
                    } else {
                        Text(s.signInWithGoogle, fontWeight = FontWeight.Bold)
                    }
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(
                        onClick = {
                            guestSignInError = null
                            workspaceVm.dismissGuestLoginPrompt()
                            onExitGuestToLogin()
                        },
                        enabled = !isGuestSigningIn
                    ) {
                        Text(s.guestExitToLoginBtn)
                    }
                    TextButton(
                        onClick = {
                            guestSignInError = null
                            workspaceVm.dismissGuestLoginPrompt()
                        },
                        enabled = !isGuestSigningIn
                    ) {
                        Text(s.guestContinueBrowsingBtn)
                    }
                }
            }
        )
    }

    if (showPendingSignOutDialog) {
        AlertDialog(
            onDismissRequest = { showPendingSignOutDialog = false },
            title = { Text(s.signOutBtn) },
            text = { Text(s.pendingSignOutWarning) },
            confirmButton = {
                Button(onClick = {
                    showPendingSignOutDialog = false
                    onSignOut()
                }) { Text(s.confirmBtn) }
            },
            dismissButton = {
                TextButton(onClick = { showPendingSignOutDialog = false }) { Text(s.cancelBtn) }
            }
        )
    }

    if (!isGuestMode && (sheetType != null || editingTx != null) && successData != null) {
        AddTransactionSheet(
            data = successData,
            language = language,
            initialType = sheetType ?: TransactionType.EXPENSE,
            editingTx = editingTx,
            onDismiss = { sheetType = null; editingTx = null },
            onSave = { existingId, type, amountMinor, catId, accId, toAccId, payMethod, occurredAt, note, vis, refNumber ->
                workspaceVm.saveTransaction(
                    successData.family, existingId, type, amountMinor, catId,
                    accId, toAccId, payMethod, occurredAt, note, vis, refNumber
                )
                sheetType = null
                editingTx = null
            }
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = {
                        AnimatedContent(
                            targetState = currentTab,
                            transitionSpec = {
                                (fadeIn(tween(200)) + slideInVertically(tween(200)) { it / 4 }) togetherWith
                                    (fadeOut(tween(150)) + slideOutVertically(tween(150)) { -it / 4 })
                            },
                            label = "topbar_title_transition"
                        ) { tab ->
                            Text(
                                text = when (tab) {
                                    MainTab.HOME -> s.appName
                                    MainTab.TRANSACTIONS -> s.navTransactions
                                    MainTab.BUDGET -> s.navBudget
                                    MainTab.REPORTS -> s.navReports
                                    MainTab.SETTINGS -> s.navSettings
                                },
                                fontWeight = FontWeight.Bold
                            )
                        }
                    },
                    actions = {
                        if (successData != null) {
                            IconButton(
                                onClick = {
                                    settingsSubScreen = SettingsSubScreen.USER_GUIDE
                                    currentTab = MainTab.SETTINGS
                                },
                                modifier = Modifier.testTag("topbar_user_guide_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                                    contentDescription = s.userGuideTitle,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            if (isGuestMode) {
                                Surface(
                                    onClick = { workspaceVm.requestGuestLogin() },
                                    shape = RoundedCornerShape(999.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                                    modifier = Modifier
                                        .padding(end = 12.dp)
                                        .testTag("topbar_guest_pill")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Explore,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = s.guestLoginNowBtn,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            } else {
                                SyncStatusPill(
                                    syncState = successData.syncState,
                                    modifier = Modifier.padding(end = 12.dp)
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            },
            floatingActionButton = {
                if (successData != null && (currentTab == MainTab.HOME || currentTab == MainTab.TRANSACTIONS)) {
                    Box {
                        FloatingActionButton(
                            onClick = { showFabMenu = true },
                            shape = RoundedCornerShape(18.dp),
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.testTag("main_add_fab")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = s.addExpense)
                        }
                        DropdownMenu(
                            expanded = showFabMenu,
                            onDismissRequest = { showFabMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text(s.addExpense, fontWeight = FontWeight.SemiBold) },
                                leadingIcon = { Icon(Icons.Filled.ArrowUpward, contentDescription = null, tint = ExpenseCoral) },
                                onClick = {
                                    showFabMenu = false
                                    if (isGuestMode) workspaceVm.requestGuestLogin() else sheetType = TransactionType.EXPENSE
                                },
                                modifier = Modifier.testTag("fab_add_expense")
                            )
                            DropdownMenuItem(
                                text = { Text(s.addIncome, fontWeight = FontWeight.SemiBold) },
                                leadingIcon = { Icon(Icons.Filled.ArrowDownward, contentDescription = null, tint = IncomeGreen) },
                                onClick = {
                                    showFabMenu = false
                                    if (isGuestMode) workspaceVm.requestGuestLogin() else sheetType = TransactionType.INCOME
                                },
                                modifier = Modifier.testTag("fab_add_income")
                            )
                            DropdownMenuItem(
                                text = { Text(s.addTransfer, fontWeight = FontWeight.SemiBold) },
                                leadingIcon = { Icon(Icons.AutoMirrored.Filled.CompareArrows, contentDescription = null, tint = TransferBlue) },
                                onClick = {
                                    showFabMenu = false
                                    if (isGuestMode) workspaceVm.requestGuestLogin() else sheetType = TransactionType.TRANSFER
                                },
                                modifier = Modifier.testTag("fab_add_transfer")
                            )
                            DropdownMenuItem(
                                text = { Text(s.groupSplitTitle, fontWeight = FontWeight.SemiBold) },
                                leadingIcon = { Icon(Icons.Filled.Restaurant, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                                onClick = {
                                    showFabMenu = false
                                    settingsSubScreen = SettingsSubScreen.GROUP_SPLIT
                                    currentTab = MainTab.SETTINGS
                                },
                                modifier = Modifier.testTag("fab_group_split")
                            )
                        }
                    }
                }
            },
            bottomBar = {
                if (!isWide) {
                    CustomBottomNavigationBar(
                        style = bottomNavStyle,
                        items = navItems,
                        selectedTab = currentTab,
                        onSelectTab = { targetTab ->
                            if (targetTab == MainTab.SETTINGS) settingsSubScreen = SettingsSubScreen.HUB
                            currentTab = targetTab
                        }
                    )
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isWide) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        navItems.forEach { item ->
                            val isSelected = currentTab == item.tab
                            val iconScale by animateFloatAsState(
                                targetValue = if (isSelected) 1.12f else 1.0f,
                                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                                label = "rail_scale_${item.tab.name}"
                            )
                            NavigationRailItem(
                                selected = isSelected,
                                onClick = {
                                    if (item.tab == MainTab.SETTINGS) settingsSubScreen = SettingsSubScreen.HUB
                                    currentTab = item.tab
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (isSelected) item.filledIcon else item.outlinedIcon,
                                        contentDescription = item.label,
                                        modifier = Modifier.scale(iconScale)
                                    )
                                },
                                label = {
                                    Text(
                                        item.label,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                    indicatorColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                )
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (isGuestMode) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.88f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Explore,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = s.guestBannerText,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.weight(1f)
                                )
                                Button(
                                    onClick = { workspaceVm.requestGuestLogin() },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .heightIn(min = 36.dp)
                                        .testTag("guest_banner_login_btn")
                                ) {
                                    Text(
                                        text = s.guestLoginNowBtn,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    } else {
                        OfflineBanner(visible = successData?.syncState == SyncState.OFFLINE)
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .widthIn(max = 840.dp)
                            .fillMaxWidth()
                    ) {
                        when (val st = workspaceState) {
                            UiState.Loading -> {
                                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    CircularProgressIndicator()
                                }
                            }
                            is UiState.Error -> {
                                Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(st.message, color = MaterialTheme.colorScheme.error)
                                        Spacer(Modifier.size(10.dp))
                                        Button(onClick = onSignOut) { Text(s.signOutBtn) }
                                    }
                                }
                            }
                            is UiState.Success -> {
                                val data = st.data
                                AnimatedContent(
                                    targetState = currentTab,
                                    transitionSpec = {
                                        val forward = targetState.ordinal >= initialState.ordinal
                                        (slideInHorizontally(
                                            animationSpec = tween(260, easing = FastOutSlowInEasing),
                                            initialOffsetX = { fullWidth -> if (forward) fullWidth / 6 else -fullWidth / 6 }
                                        ) + fadeIn(tween(240))) togetherWith (slideOutHorizontally(
                                            animationSpec = tween(200, easing = FastOutSlowInEasing),
                                            targetOffsetX = { fullWidth -> if (forward) -fullWidth / 8 else fullWidth / 8 }
                                        ) + fadeOut(tween(180)))
                                    },
                                    label = "workspace_tab_transition"
                                ) { tab ->
                                    when (tab) {
                                        MainTab.HOME -> DashboardScreen(
                                            data = data,
                                            viewModel = workspaceVm,
                                            language = language,
                                            scopeFilter = scopeFilter,
                                            periodFilter = periodFilter,
                                            heroCardStyle = heroCardStyle,
                                            userDisplayName = resolvedDisplayName,
                                            onEditTransaction = {
                                                if (isGuestMode) workspaceVm.requestGuestLogin() else editingTx = it
                                            },
                                            onSeeAllTransactions = { currentTab = MainTab.TRANSACTIONS },
                                            onOpenBudgets = { currentTab = MainTab.BUDGET },
                                            onOpenSavings = {
                                                settingsSubScreen = SettingsSubScreen.SAVINGS
                                                currentTab = MainTab.SETTINGS
                                            },
                                            onOpenDebts = {
                                                settingsSubScreen = SettingsSubScreen.DEBTS
                                                currentTab = MainTab.SETTINGS
                                            },
                                            onOpenGroupSplit = {
                                                settingsSubScreen = SettingsSubScreen.GROUP_SPLIT
                                                currentTab = MainTab.SETTINGS
                                            }
                                        )
                                        MainTab.TRANSACTIONS -> TransactionsScreen(
                                            data = data,
                                            viewModel = workspaceVm,
                                            language = language,
                                            scopeFilter = scopeFilter,
                                            periodFilter = periodFilter,
                                            searchQuery = searchQuery,
                                            typeFilter = txTypeFilter,
                                            onEditTransaction = {
                                                if (isGuestMode) workspaceVm.requestGuestLogin() else editingTx = it
                                            },
                                            onSoftDeleteTransaction = { workspaceVm.softDeleteTransaction(it.id) }
                                        )
                                        MainTab.BUDGET -> BudgetScreen(
                                            data = data,
                                            viewModel = workspaceVm,
                                            language = language,
                                            selectedMonthKey = selectedMonthKey
                                        )
                                        MainTab.REPORTS -> ReportsScreen(
                                            data = data,
                                            viewModel = workspaceVm,
                                            language = language,
                                            scopeFilter = scopeFilter,
                                            periodFilter = periodFilter
                                        )
                                        MainTab.SETTINGS -> SettingsAndMoreScreen(
                                            data = data,
                                            viewModel = workspaceVm,
                                            userDisplayName = resolvedDisplayName,
                                            userEmail = resolvedEmail,
                                            userPhotoUrl = resolvedPhotoUrl,
                                            currentUserId = currentUid,
                                            allFamilies = allFamilies,
                                            pendingJoinFamilyName = pendingJoinFamilyName,
                                            language = language,
                                            themeMode = themeMode,
                                            themePalette = themePalette,
                                            heroCardStyle = heroCardStyle,
                                            bottomNavStyle = bottomNavStyle,
                                            backupPreview = backupPreview,
                                            initialSubScreen = settingsSubScreen,
                                            onChangeLanguage = onChangeLanguage,
                                            onChangeTheme = onChangeTheme,
                                            onChangeThemePalette = onChangeThemePalette,
                                            onChangeHeroCardStyle = onChangeHeroCardStyle,
                                            onChangeBottomNavStyle = onChangeBottomNavStyle,
                                            onSwitchFamily = { targetId ->
                                                if (isGuestMode) workspaceVm.requestGuestLogin() else onSwitchFamily(targetId)
                                            },
                                            onSwitchFamilyFromGroupSplit = { targetId ->
                                                if (isGuestMode) workspaceVm.requestGuestLogin() else onSwitchFamilyFromGroupSplit(targetId)
                                            },
                                            onSendJoinRequest = { code, cb ->
                                                if (isGuestMode) workspaceVm.requestGuestLogin() else onSendJoinRequest(code, cb)
                                            },
                                            onCreateWorkspace = { name, cb ->
                                                if (isGuestMode) workspaceVm.requestGuestLogin() else onCreateWorkspace(name, cb)
                                            },
                                            onPromoteGroupToShared = { wName, gName, parts, entries, cb ->
                                                if (isGuestMode) workspaceVm.requestGuestLogin() else onPromoteGroupToShared(wName, gName, parts, entries, cb)
                                            },
                                            onOpenPersonalWorkspace = { cb ->
                                                if (isGuestMode) workspaceVm.requestGuestLogin() else onOpenPersonalWorkspace(cb)
                                            },
                                            isGuestMode = isGuestMode,
                                            onRequestSignOut = {
                                                if (isGuestMode) {
                                                    onExitGuestToLogin()
                                                } else if (data.hasPendingWrites) {
                                                    showPendingSignOutDialog = true
                                                } else {
                                                    onSignOut()
                                                }
                                            }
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
