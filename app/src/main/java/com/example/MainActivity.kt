package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.core.AppLanguage
import com.example.core.ConnectivityObserver
import com.example.core.LocalStrings
import com.example.core.stringsFor
import com.example.data.model.SyncState
import com.example.data.model.TransactionRecord
import com.example.data.model.TransactionType
import com.example.data.model.UiState
import com.example.data.repository.ExpenseRepository
import com.example.data.repository.PreferencesRepository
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
import com.example.ui.screens.WorkspaceOnboardingScreen
import com.example.ui.screens.signOutUser
import com.example.ui.theme.ExpenseCoral
import com.example.ui.theme.ExpenseManagerTheme
import com.example.ui.theme.IncomeGreen
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.TransferBlue
import com.example.ui.viewmodel.SessionViewModel
import com.example.ui.viewmodel.WorkspaceData
import com.example.ui.viewmodel.WorkspaceViewModel
import com.google.firebase.Firebase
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
    val scope = rememberCoroutineScope()

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    CompositionLocalProvider(LocalStrings provides stringsFor(language)) {
        ExpenseManagerTheme(themeMode = themeMode) {
            val user = currentUser
            if (user == null) {
                AuthScreen(
                    language = language,
                    onToggleLanguage = {
                        val next = if (language == AppLanguage.BN) AppLanguage.EN else AppLanguage.BN
                        scope.launch { prefsRepo.setLanguage(next) }
                    },
                    onAuthSuccess = { currentUser = Firebase.auth.currentUser }
                )
            } else {
                key(user.uid) {
                    AuthenticatedSessionHost(
                        user = user,
                        language = language,
                        themeMode = themeMode,
                        prefsRepo = prefsRepo
                    )
                }
            }
        }
    }
}

@Composable
private fun AuthenticatedSessionHost(
    user: FirebaseUser,
    language: AppLanguage,
    themeMode: ThemeMode,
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
    val actionMessage by sessionVm.actionMessage.collectAsStateWithLifecycle()
    val joinSentFamily by sessionVm.joinRequestSentFamily.collectAsStateWithLifecycle()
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

            // Sync remote profile prefs into DataStore if present
            LaunchedEffect(profile?.language, profile?.themeMode) {
                profile?.let {
                    prefsRepo.setLanguage(AppLanguage.fromWire(it.language))
                    prefsRepo.setThemeMode(ThemeMode.fromWire(it.themeMode))
                }
            }

            if (activeFamily == null) {
                WorkspaceOnboardingScreen(
                    userDisplayName = user.displayName ?: "User",
                    language = language,
                    isBusy = isBusy,
                    errorMessage = actionMessage,
                    joinRequestSentFamily = joinSentFamily,
                    onCreateWorkspace = sessionVm::createWorkspace,
                    onSendJoinRequest = sessionVm::sendJoinRequest,
                    onSignOut = { signOutUser(credentialManager, scope) }
                )
            } else {
                key("${user.uid}_${activeFamily.id}") {
                    WorkspaceMainShell(
                        user = user,
                        familyId = activeFamily.id,
                        language = language,
                        themeMode = themeMode,
                        onChangeLanguage = sessionVm::setLanguage,
                        onChangeTheme = sessionVm::setThemeMode,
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
    user: FirebaseUser,
    familyId: String,
    language: AppLanguage,
    themeMode: ThemeMode,
    onChangeLanguage: (AppLanguage) -> Unit,
    onChangeTheme: (ThemeMode) -> Unit,
    onSignOut: () -> Unit
) {
    val s = LocalStrings.current
    val snackbarHostState = remember { SnackbarHostState() }

    val workspaceVm: WorkspaceViewModel = viewModel(
        key = "${user.uid}_$familyId",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                WorkspaceViewModel(
                    repository = ExpenseRepository(app),
                    connectivityObserver = ConnectivityObserver(app),
                    currentUserId = user.uid,
                    familyId = familyId
                )
            }
        }
    )

    val workspaceState by workspaceVm.workspaceState.collectAsStateWithLifecycle()
    val scopeFilter by workspaceVm.scopeFilter.collectAsStateWithLifecycle()
    val periodFilter by workspaceVm.periodFilter.collectAsStateWithLifecycle()
    val searchQuery by workspaceVm.searchQuery.collectAsStateWithLifecycle()
    val txTypeFilter by workspaceVm.txTypeFilter.collectAsStateWithLifecycle()
    val selectedMonthKey by workspaceVm.selectedMonthKey.collectAsStateWithLifecycle()
    val feedback by workspaceVm.feedbackMessage.collectAsStateWithLifecycle()
    val backupPreview by workspaceVm.backupPreview.collectAsStateWithLifecycle()

    LaunchedEffect(feedback) {
        feedback?.let {
            snackbarHostState.showSnackbar(it)
            workspaceVm.clearFeedback()
        }
    }

    var currentTab by remember { mutableStateOf(MainTab.HOME) }
    var settingsSubScreen by remember { mutableStateOf(SettingsSubScreen.HUB) }
    var showFabMenu by remember { mutableStateOf(false) }
    var sheetType by remember { mutableStateOf<TransactionType?>(null) }
    var editingTx by remember { mutableStateOf<TransactionRecord?>(null) }
    var showPendingSignOutDialog by remember { mutableStateOf(false) }

    val navItems: List<Triple<MainTab, String, ImageVector>> = listOf(
        Triple(MainTab.HOME, s.navHome, Icons.Filled.Home),
        Triple(MainTab.TRANSACTIONS, s.navTransactions, Icons.AutoMirrored.Filled.ReceiptLong),
        Triple(MainTab.BUDGET, s.navBudget, Icons.Filled.PieChart),
        Triple(MainTab.REPORTS, s.navReports, Icons.Filled.BarChart),
        Triple(MainTab.SETTINGS, s.navSettings, Icons.Filled.Settings)
    )

    val successData = (workspaceState as? UiState.Success<WorkspaceData>)?.data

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

    if ((sheetType != null || editingTx != null) && successData != null) {
        AddTransactionSheet(
            data = successData,
            language = language,
            initialType = sheetType ?: TransactionType.EXPENSE,
            editingTx = editingTx,
            onDismiss = { sheetType = null; editingTx = null },
            onSave = { existingId, type, amountMinor, catId, accId, toAccId, payMethod, occurredAt, note, vis ->
                workspaceVm.saveTransaction(
                    successData.family, existingId, type, amountMinor, catId,
                    accId, toAccId, payMethod, occurredAt, note, vis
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
                        Text(
                            text = when (currentTab) {
                                MainTab.HOME -> s.appName
                                MainTab.TRANSACTIONS -> s.navTransactions
                                MainTab.BUDGET -> s.navBudget
                                MainTab.REPORTS -> s.navReports
                                MainTab.SETTINGS -> s.navSettings
                            },
                            fontWeight = FontWeight.Bold
                        )
                    },
                    actions = {
                        if (successData != null) {
                            SyncStatusPill(
                                syncState = successData.syncState,
                                modifier = Modifier.padding(end = 12.dp)
                            )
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
                                onClick = { showFabMenu = false; sheetType = TransactionType.EXPENSE },
                                modifier = Modifier.testTag("fab_add_expense")
                            )
                            DropdownMenuItem(
                                text = { Text(s.addIncome, fontWeight = FontWeight.SemiBold) },
                                leadingIcon = { Icon(Icons.Filled.ArrowDownward, contentDescription = null, tint = IncomeGreen) },
                                onClick = { showFabMenu = false; sheetType = TransactionType.INCOME },
                                modifier = Modifier.testTag("fab_add_income")
                            )
                            DropdownMenuItem(
                                text = { Text(s.addTransfer, fontWeight = FontWeight.SemiBold) },
                                leadingIcon = { Icon(Icons.AutoMirrored.Filled.CompareArrows, contentDescription = null, tint = TransferBlue) },
                                onClick = { showFabMenu = false; sheetType = TransactionType.TRANSFER },
                                modifier = Modifier.testTag("fab_add_transfer")
                            )
                        }
                    }
                }
            },
            bottomBar = {
                if (!isWide) {
                    NavigationBar {
                        navItems.forEach { (tab, label, icon) ->
                            NavigationBarItem(
                                selected = currentTab == tab,
                                onClick = {
                                    if (tab == MainTab.SETTINGS) settingsSubScreen = SettingsSubScreen.HUB
                                    currentTab = tab
                                },
                                icon = { Icon(icon, contentDescription = label) },
                                label = { Text(label, maxLines = 1) },
                                modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isWide) {
                    NavigationRail {
                        navItems.forEach { (tab, label, icon) ->
                            NavigationRailItem(
                                selected = currentTab == tab,
                                onClick = {
                                    if (tab == MainTab.SETTINGS) settingsSubScreen = SettingsSubScreen.HUB
                                    currentTab = tab
                                },
                                icon = { Icon(icon, contentDescription = label) },
                                label = { Text(label) }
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
                    OfflineBanner(visible = successData?.syncState == SyncState.OFFLINE)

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
                                when (currentTab) {
                                    MainTab.HOME -> DashboardScreen(
                                        data = data,
                                        viewModel = workspaceVm,
                                        language = language,
                                        scopeFilter = scopeFilter,
                                        periodFilter = periodFilter,
                                        onEditTransaction = { editingTx = it },
                                        onSeeAllTransactions = { currentTab = MainTab.TRANSACTIONS },
                                        onOpenBudgets = { currentTab = MainTab.BUDGET },
                                        onOpenSavings = {
                                            settingsSubScreen = SettingsSubScreen.SAVINGS
                                            currentTab = MainTab.SETTINGS
                                        },
                                        onOpenDebts = {
                                            settingsSubScreen = SettingsSubScreen.DEBTS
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
                                        onEditTransaction = { editingTx = it },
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
                                        userDisplayName = user.displayName ?: "User",
                                        userEmail = user.email ?: "",
                                        userPhotoUrl = user.photoUrl?.toString(),
                                        currentUserId = user.uid,
                                        language = language,
                                        themeMode = themeMode,
                                        backupPreview = backupPreview,
                                        initialSubScreen = settingsSubScreen,
                                        onChangeLanguage = onChangeLanguage,
                                        onChangeTheme = onChangeTheme,
                                        onRequestSignOut = {
                                            if (data.hasPendingWrites) {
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
