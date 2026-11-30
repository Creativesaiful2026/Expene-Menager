package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestoreFromTrash
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.core.AppLanguage
import com.example.core.CategoryDefaults
import com.example.core.LocalStrings
import com.example.core.MoneyFormatter
import com.example.data.model.AccountType
import com.example.data.model.BackupPreview
import com.example.data.model.DebtDirection
import com.example.data.model.DebtRecord
import com.example.data.model.SavingsGoal
import com.example.data.model.VisibilityScope
import com.example.ui.theme.ExpenseCoral
import com.example.ui.theme.IncomeGreen
import com.example.ui.theme.ThemeMode
import com.example.ui.viewmodel.WorkspaceData
import com.example.ui.viewmodel.WorkspaceViewModel

enum class SettingsSubScreen {
    HUB,
    FAMILY,
    ACCOUNTS,
    CATEGORIES,
    SAVINGS,
    DEBTS,
    BACKUP,
    TRASH
}

@Composable
fun SettingsAndMoreScreen(
    data: WorkspaceData,
    viewModel: WorkspaceViewModel,
    userDisplayName: String,
    userEmail: String,
    userPhotoUrl: String?,
    currentUserId: String,
    language: AppLanguage,
    themeMode: ThemeMode,
    backupPreview: BackupPreview?,
    initialSubScreen: SettingsSubScreen = SettingsSubScreen.HUB,
    onChangeLanguage: (AppLanguage) -> Unit,
    onChangeTheme: (ThemeMode) -> Unit,
    onRequestSignOut: () -> Unit
) {
    var subScreen by remember(initialSubScreen) { mutableStateOf(initialSubScreen) }
    val s = LocalStrings.current

    if (subScreen != SettingsSubScreen.HUB) {
        BackHandler { subScreen = SettingsSubScreen.HUB }
    }

    when (subScreen) {
        SettingsSubScreen.HUB -> SettingsHub(
            data = data,
            userDisplayName = userDisplayName,
            userEmail = userEmail,
            userPhotoUrl = userPhotoUrl,
            language = language,
            themeMode = themeMode,
            onNavigate = { subScreen = it },
            onChangeLanguage = onChangeLanguage,
            onChangeTheme = onChangeTheme,
            onRequestSignOut = onRequestSignOut
        )
        SettingsSubScreen.FAMILY -> FamilySubScreen(
            data = data,
            viewModel = viewModel,
            currentUserId = currentUserId,
            onBack = { subScreen = SettingsSubScreen.HUB }
        )
        SettingsSubScreen.ACCOUNTS -> AccountsSubScreen(
            data = data,
            viewModel = viewModel,
            language = language,
            onBack = { subScreen = SettingsSubScreen.HUB }
        )
        SettingsSubScreen.CATEGORIES -> CategoriesSubScreen(
            data = data,
            viewModel = viewModel,
            onBack = { subScreen = SettingsSubScreen.HUB }
        )
        SettingsSubScreen.SAVINGS -> SavingsSubScreen(
            data = data,
            viewModel = viewModel,
            language = language,
            onBack = { subScreen = SettingsSubScreen.HUB }
        )
        SettingsSubScreen.DEBTS -> DebtsSubScreen(
            data = data,
            viewModel = viewModel,
            language = language,
            onBack = { subScreen = SettingsSubScreen.HUB }
        )
        SettingsSubScreen.BACKUP -> BackupSubScreen(
            data = data,
            viewModel = viewModel,
            backupPreview = backupPreview,
            onBack = { subScreen = SettingsSubScreen.HUB }
        )
        SettingsSubScreen.TRASH -> TrashSubScreen(
            data = data,
            viewModel = viewModel,
            language = language,
            onBack = { subScreen = SettingsSubScreen.HUB }
        )
    }
}

@Composable
private fun SubScreenHeader(title: String, onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack, modifier = Modifier.testTag("subscreen_back_button")) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
        }
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun SettingsHub(
    data: WorkspaceData,
    userDisplayName: String,
    userEmail: String,
    userPhotoUrl: String?,
    language: AppLanguage,
    themeMode: ThemeMode,
    onNavigate: (SettingsSubScreen) -> Unit,
    onChangeLanguage: (AppLanguage) -> Unit,
    onChangeTheme: (ThemeMode) -> Unit,
    onRequestSignOut: () -> Unit
) {
    val s = LocalStrings.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Profile Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (!userPhotoUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = userPhotoUrl,
                            contentDescription = userDisplayName,
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                        )
                    } else {
                        Surface(
                            modifier = Modifier.size(52.dp),
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = userDisplayName.firstOrNull()?.uppercase() ?: "U",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(userDisplayName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(userEmail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            "${data.family.name} • ${if (data.isAdmin) s.roleAdmin else s.roleMember}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // Hub Navigation Tiles
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column {
                    HubRow(Icons.Filled.Group, s.familyTitle, "${data.members.size}", "hub_family") { onNavigate(SettingsSubScreen.FAMILY) }
                    HubRow(Icons.Filled.AccountBalanceWallet, s.accountsTitle, "${data.accounts.count { it.account.active }}", "hub_accounts") { onNavigate(SettingsSubScreen.ACCOUNTS) }
                    HubRow(Icons.Filled.Category, s.categoriesTitle, "${data.categories.count { it.active }}", "hub_categories") { onNavigate(SettingsSubScreen.CATEGORIES) }
                    HubRow(Icons.Filled.Savings, s.savingsGoalsTitle, "${data.savingsGoals.size}", "hub_savings") { onNavigate(SettingsSubScreen.SAVINGS) }
                    HubRow(Icons.Filled.Handshake, s.debtsTitle, "${data.debts.count { !it.settled }}", "hub_debts") { onNavigate(SettingsSubScreen.DEBTS) }
                    HubRow(Icons.Filled.Backup, s.backupRestoreTitle, "JSON / CSV", "hub_backup") { onNavigate(SettingsSubScreen.BACKUP) }
                    HubRow(Icons.Filled.DeleteOutline, s.trashTitle, "${data.deletedTransactions.size}", "hub_trash") { onNavigate(SettingsSubScreen.TRASH) }
                }
            }
        }

        // Language & Theme
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.Translate, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(s.languageLabel, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = language == AppLanguage.BN,
                            onClick = { onChangeLanguage(AppLanguage.BN) },
                            label = { Text("বাংলা") },
                            modifier = Modifier.testTag("lang_bn")
                        )
                        FilterChip(
                            selected = language == AppLanguage.EN,
                            onClick = { onChangeLanguage(AppLanguage.EN) },
                            label = { Text("English") },
                            modifier = Modifier.testTag("lang_en")
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(s.themeLabel, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = themeMode == ThemeMode.SYSTEM,
                            onClick = { onChangeTheme(ThemeMode.SYSTEM) },
                            label = { Text(s.themeSystem) }
                        )
                        FilterChip(
                            selected = themeMode == ThemeMode.LIGHT,
                            onClick = { onChangeTheme(ThemeMode.LIGHT) },
                            label = { Text(s.themeLight) }
                        )
                        FilterChip(
                            selected = themeMode == ThemeMode.DARK,
                            onClick = { onChangeTheme(ThemeMode.DARK) },
                            label = { Text(s.themeDark) }
                        )
                    }
                }
            }
        }

        item {
            OutlinedButton(
                onClick = onRequestSignOut,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("settings_sign_out_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = ExpenseCoral)
                Spacer(Modifier.size(8.dp))
                Text(s.signOutBtn, color = ExpenseCoral, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun HubRow(
    icon: ImageVector,
    title: String,
    badge: String,
    tag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, contentDescription = title, tint = MaterialTheme.colorScheme.primary)
        Text(title, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Text(badge, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun FamilySubScreen(
    data: WorkspaceData,
    viewModel: WorkspaceViewModel,
    currentUserId: String,
    onBack: () -> Unit
) {
    val s = LocalStrings.current
    val context = LocalContext.current

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenHeader(s.familyTitle, onBack)
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(shape = RoundedCornerShape(18.dp)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(s.familyCodeLabel, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = data.family.inviteCode.ifBlank { "—" },
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(onClick = {
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                cm.setPrimaryClip(ClipData.newPlainText("InviteCode", data.family.inviteCode))
                                Toast.makeText(context, data.family.inviteCode, Toast.LENGTH_SHORT).show()
                            }) {
                                Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.size(6.dp))
                                Text(s.copyCode)
                            }
                            if (data.isAdmin) {
                                OutlinedButton(onClick = { viewModel.regenerateInviteCode(data.family) }) {
                                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.size(6.dp))
                                    Text(s.regenerateCode)
                                }
                            }
                        }
                    }
                }
            }

            if (data.isAdmin && data.joinRequests.isNotEmpty()) {
                item {
                    Text(s.joinRequestsTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                items(data.joinRequests, key = { it.userId }) { req ->
                    Card(shape = RoundedCornerShape(14.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(req.displayName, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                            Button(onClick = { viewModel.approveJoinRequest(data.family, req) }) {
                                Text(s.approveBtn)
                            }
                            TextButton(onClick = { viewModel.rejectJoinRequest(req.userId) }) {
                                Text(s.rejectBtn)
                            }
                        }
                    }
                }
            }

            item {
                Text(s.membersTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            items(data.members, key = { it.userId }) { member ->
                Card(shape = RoundedCornerShape(14.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(member.displayName, style = MaterialTheme.typography.titleMedium)
                            Text(
                                if (member.role == "admin") s.roleAdmin else s.roleMember,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        if (data.isAdmin && member.userId != data.family.ownerId && member.userId != currentUserId) {
                            TextButton(onClick = { viewModel.removeMember(data.family, member.userId) }) {
                                Text(s.removeBtn, color = ExpenseCoral)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AccountsSubScreen(
    data: WorkspaceData,
    viewModel: WorkspaceViewModel,
    language: AppLanguage,
    onBack: () -> Unit
) {
    val s = LocalStrings.current
    var showAdd by remember { mutableStateOf(false) }

    if (showAdd) {
        var name by remember { mutableStateOf("") }
        var openingText by remember { mutableStateOf("0") }
        var accType by remember { mutableStateOf(AccountType.CASH) }
        var vis by remember { mutableStateOf(VisibilityScope.SHARED) }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text(s.addAccountBtn) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(s.accountLabel) }, singleLine = true)
                    OutlinedTextField(
                        value = openingText,
                        onValueChange = { openingText = it },
                        label = { Text(s.openingBalanceLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true
                    )
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        AccountType.entries.forEach { t ->
                            FilterChip(selected = accType == t, onClick = { accType = t }, label = { Text(s.accountTypeLabelFn(t)) })
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = vis == VisibilityScope.PERSONAL, onClick = { vis = VisibilityScope.PERSONAL }, label = { Text(s.filterPersonal) })
                        FilterChip(selected = vis == VisibilityScope.SHARED, onClick = { vis = VisibilityScope.SHARED }, label = { Text(s.filterShared) })
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val bal = MoneyFormatter.parseBdtToMinor(openingText) ?: 0L
                    if (name.isNotBlank()) {
                        viewModel.saveAccount(data.family, null, name, accType, bal, vis)
                        showAdd = false
                    }
                }) { Text(s.saveBtn) }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text(s.cancelBtn) } }
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenHeader(s.accountsTitle, onBack)
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                Button(onClick = { showAdd = true }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Spacer(Modifier.size(6.dp))
                    Text(s.addAccountBtn)
                }
            }
            items(data.accounts, key = { it.account.id }) { accBal ->
                Card(shape = RoundedCornerShape(14.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(accBal.account.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                "${s.currentBalanceLabel}: ${MoneyFormatter.formatBdt(accBal.currentBalanceMinor, language)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Switch(
                            checked = accBal.account.active,
                            onCheckedChange = { active ->
                                viewModel.saveAccount(
                                    data.family,
                                    accBal.account.id,
                                    accBal.account.name,
                                    AccountType.fromWire(accBal.account.accountType),
                                    accBal.account.openingBalanceMinor,
                                    VisibilityScope.fromWire(accBal.account.visibility),
                                    active
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoriesSubScreen(
    data: WorkspaceData,
    viewModel: WorkspaceViewModel,
    onBack: () -> Unit
) {
    val s = LocalStrings.current
    var showAdd by remember { mutableStateOf(false) }

    if (showAdd) {
        var name by remember { mutableStateOf("") }
        var catType by remember { mutableStateOf("expense") }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text(s.addCategoryBtn) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(s.categoryLabel) }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = catType == "expense", onClick = { catType = "expense" }, label = { Text(s.expenseLabel) })
                        FilterChip(selected = catType == "income", onClick = { catType = "income" }, label = { Text(s.incomeLabel) })
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (name.isNotBlank()) {
                        viewModel.saveCategory(
                            data.family, null, name, catType,
                            if (catType == "income") "wallet" else "category",
                            if (catType == "income") "#059669" else "#0B6E4F",
                            VisibilityScope.SHARED
                        )
                        showAdd = false
                    }
                }) { Text(s.saveBtn) }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text(s.cancelBtn) } }
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenHeader(s.categoriesTitle, onBack)
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                Button(onClick = { showAdd = true }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Spacer(Modifier.size(6.dp))
                    Text(s.addCategoryBtn)
                }
            }
            items(data.categories, key = { it.id }) { cat ->
                Card(shape = RoundedCornerShape(14.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            CategoryDefaults.iconForKey(cat.iconKey),
                            contentDescription = null,
                            tint = CategoryDefaults.parseColorSafe(cat.colorHex)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(s.categoryNameByKey(cat.key, cat.name), style = MaterialTheme.typography.titleMedium)
                            Text(
                                if (cat.categoryType == "income") s.incomeLabel else s.expenseLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = cat.active,
                            onCheckedChange = { active ->
                                viewModel.saveCategory(
                                    data.family, cat.id, cat.name, cat.categoryType,
                                    cat.iconKey, cat.colorHex, VisibilityScope.fromWire(cat.visibility), active
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SavingsSubScreen(
    data: WorkspaceData,
    viewModel: WorkspaceViewModel,
    language: AppLanguage,
    onBack: () -> Unit
) {
    val s = LocalStrings.current
    var showAdd by remember { mutableStateOf(false) }
    var contributingGoal by remember { mutableStateOf<SavingsGoal?>(null) }

    if (showAdd) {
        var title by remember { mutableStateOf("") }
        var targetText by remember { mutableStateOf("") }
        var savedText by remember { mutableStateOf("0") }
        var vis by remember { mutableStateOf(VisibilityScope.PERSONAL) }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text(s.addGoalBtn) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text(s.savingsLabel) }, singleLine = true)
                    OutlinedTextField(
                        value = targetText, onValueChange = { targetText = it },
                        label = { Text(s.targetAmountLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true
                    )
                    OutlinedTextField(
                        value = savedText, onValueChange = { savedText = it },
                        label = { Text(s.savedAmountLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = vis == VisibilityScope.PERSONAL, onClick = { vis = VisibilityScope.PERSONAL }, label = { Text(s.filterPersonal) })
                        FilterChip(selected = vis == VisibilityScope.SHARED, onClick = { vis = VisibilityScope.SHARED }, label = { Text(s.filterShared) })
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val target = MoneyFormatter.parseBdtToMinor(targetText) ?: return@Button
                    val saved = MoneyFormatter.parseBdtToMinor(savedText) ?: 0L
                    if (title.isNotBlank() && target > 0L) {
                        viewModel.saveSavingsGoal(data.family, title, target, saved, null, vis)
                        showAdd = false
                    }
                }) { Text(s.saveBtn) }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text(s.cancelBtn) } }
        )
    }

    if (contributingGoal != null) {
        var addText by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { contributingGoal = null },
            title = { Text("${s.contributeBtn}: ${contributingGoal?.title}") },
            text = {
                OutlinedTextField(
                    value = addText, onValueChange = { addText = it },
                    label = { Text(s.amountLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    val amt = MoneyFormatter.parseBdtToMinor(addText) ?: return@Button
                    if (amt > 0L) {
                        contributingGoal?.let { viewModel.contributeToGoal(it, amt) }
                        contributingGoal = null
                    }
                }) { Text(s.saveBtn) }
            },
            dismissButton = { TextButton(onClick = { contributingGoal = null }) { Text(s.cancelBtn) } }
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenHeader(s.savingsGoalsTitle, onBack)
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Button(onClick = { showAdd = true }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Spacer(Modifier.size(6.dp))
                    Text(s.addGoalBtn)
                }
            }
            items(data.savingsGoals, key = { it.id }) { goal ->
                val pct = if (goal.targetMinor > 0L) ((goal.savedMinor * 100L) / goal.targetMinor).toInt().coerceIn(0, 100) else 0
                Card(shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(goal.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            IconButton(onClick = { viewModel.deleteGoal(goal.id) }) {
                                Icon(Icons.Filled.DeleteOutline, contentDescription = s.deleteBtn)
                            }
                        }
                        LinearProgressIndicator(
                            progress = { pct / 100f },
                            color = IncomeGreen,
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${MoneyFormatter.formatBdt(goal.savedMinor, language)} / ${MoneyFormatter.formatBdt(goal.targetMinor, language)}", style = MaterialTheme.typography.bodySmall)
                            Text("$pct%", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(onClick = { contributingGoal = goal }, modifier = Modifier.fillMaxWidth()) {
                            Text(s.contributeBtn)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DebtsSubScreen(
    data: WorkspaceData,
    viewModel: WorkspaceViewModel,
    language: AppLanguage,
    onBack: () -> Unit
) {
    val s = LocalStrings.current
    var showAdd by remember { mutableStateOf(false) }
    var repayDebt by remember { mutableStateOf<DebtRecord?>(null) }

    if (showAdd) {
        var person by remember { mutableStateOf("") }
        var amountText by remember { mutableStateOf("") }
        var note by remember { mutableStateOf("") }
        var dir by remember { mutableStateOf(DebtDirection.LENT) }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text(s.addDebtBtn) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = dir == DebtDirection.LENT, onClick = { dir = DebtDirection.LENT }, label = { Text(s.lentLabel) })
                        FilterChip(selected = dir == DebtDirection.BORROWED, onClick = { dir = DebtDirection.BORROWED }, label = { Text(s.borrowedLabel) })
                    }
                    OutlinedTextField(value = person, onValueChange = { person = it }, label = { Text(s.personNameLabel) }, singleLine = true)
                    OutlinedTextField(
                        value = amountText, onValueChange = { amountText = it },
                        label = { Text(s.amountLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true
                    )
                    OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text(s.noteLabel) }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    val amt = MoneyFormatter.parseBdtToMinor(amountText) ?: return@Button
                    if (person.isNotBlank() && amt > 0L) {
                        viewModel.saveDebt(data.family, dir, person, amt, note, null, VisibilityScope.PERSONAL)
                        showAdd = false
                    }
                }) { Text(s.saveBtn) }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text(s.cancelBtn) } }
        )
    }

    if (repayDebt != null) {
        var payText by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { repayDebt = null },
            title = { Text("${s.repayBtn}: ${repayDebt?.personName}") },
            text = {
                OutlinedTextField(
                    value = payText, onValueChange = { payText = it },
                    label = { Text(s.amountLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    val amt = MoneyFormatter.parseBdtToMinor(payText) ?: return@Button
                    if (amt > 0L) {
                        repayDebt?.let { viewModel.repayDebt(it, amt) }
                        repayDebt = null
                    }
                }) { Text(s.saveBtn) }
            },
            dismissButton = { TextButton(onClick = { repayDebt = null }) { Text(s.cancelBtn) } }
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenHeader(s.debtsTitle, onBack)
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Button(onClick = { showAdd = true }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Spacer(Modifier.size(6.dp))
                    Text(s.addDebtBtn)
                }
            }
            items(data.debts, key = { it.id }) { debt ->
                val isLent = debt.direction == DebtDirection.LENT.wire
                val remaining = (debt.principalMinor - debt.paidMinor).coerceAtLeast(0L)
                Card(shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text(debt.personName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    if (isLent) s.lentLabel else s.borrowedLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isLent) IncomeGreen else ExpenseCoral
                                )
                            }
                            IconButton(onClick = { viewModel.deleteDebt(debt.id) }) {
                                Icon(Icons.Filled.DeleteOutline, contentDescription = s.deleteBtn)
                            }
                        }
                        Text(
                            "${s.remainingLabel}: ${MoneyFormatter.formatBdt(remaining, language)} / ${MoneyFormatter.formatBdt(debt.principalMinor, language)}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        if (!debt.settled) {
                            OutlinedButton(onClick = { repayDebt = debt }, modifier = Modifier.fillMaxWidth()) {
                                Text(s.repayBtn)
                            }
                        } else {
                            Text(s.settledLabel, color = IncomeGreen, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BackupSubScreen(
    data: WorkspaceData,
    viewModel: WorkspaceViewModel,
    backupPreview: BackupPreview?,
    onBack: () -> Unit
) {
    val s = LocalStrings.current
    val context = LocalContext.current

    val exportJsonLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                val json = viewModel.buildJsonBackup(data)
                context.contentResolver.openOutputStream(uri)?.use { it.write(json.toByteArray()) }
                Toast.makeText(context, "JSON Saved", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(context, e.localizedMessage, Toast.LENGTH_SHORT).show()
            }
        }
    }

    val exportCsvLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv")
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                val csv = viewModel.buildCsvExport(data)
                context.contentResolver.openOutputStream(uri)?.use { it.write(csv.toByteArray()) }
                Toast.makeText(context, "CSV Saved", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(context, e.localizedMessage, Toast.LENGTH_SHORT).show()
            }
        }
    }

    val restoreJsonLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                val raw = context.contentResolver.openInputStream(uri)?.bufferedReader()?.readText().orEmpty()
                viewModel.previewBackupJson(raw)
            } catch (e: Exception) {
                Toast.makeText(context, e.localizedMessage, Toast.LENGTH_SHORT).show()
            }
        }
    }

    if (backupPreview != null) {
        AlertDialog(
            onDismissRequest = viewModel::clearBackupPreview,
            title = { Text(s.restorePreviewTitle) },
            text = {
                Text(
                    "${backupPreview.familyName}\n" +
                        "• ${s.accountsTitle}: ${backupPreview.accountsCount}\n" +
                        "• ${s.navTransactions}: ${backupPreview.transactionsCount}\n" +
                        "• ${s.navBudget}: ${backupPreview.budgetsCount}"
                )
            },
            confirmButton = {
                Button(onClick = { viewModel.confirmRestore(data.family, backupPreview.rawJson) }) {
                    Text(s.restoreBtn)
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::clearBackupPreview) { Text(s.cancelBtn) }
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenHeader(s.backupRestoreTitle, onBack)
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = s.exportPrivacyWarning,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.padding(14.dp)
                )
            }

            Button(
                onClick = { exportJsonLauncher.launch("Expense_Manager_Backup.json") },
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) { Text(s.exportJsonBtn) }

            OutlinedButton(
                onClick = { exportCsvLauncher.launch("Expense_Manager_Transactions.csv") },
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) { Text(s.exportCsvBtn) }

            OutlinedButton(
                onClick = { restoreJsonLauncher.launch(arrayOf("application/json", "*/*")) },
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) { Text(s.restoreJsonBtn) }
        }
    }
}

@Composable
private fun TrashSubScreen(
    data: WorkspaceData,
    viewModel: WorkspaceViewModel,
    language: AppLanguage,
    onBack: () -> Unit
) {
    val s = LocalStrings.current
    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenHeader(s.trashTitle, onBack)
        if (data.deletedTransactions.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize().padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(s.emptyTrashHint, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(data.deletedTransactions, key = { it.id }) { tx ->
                    Card(shape = RoundedCornerShape(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(s.categoryNameByKey(tx.categoryId, tx.categoryId), fontWeight = FontWeight.Bold)
                                Text(MoneyFormatter.formatBdt(tx.amountMinor, language), style = MaterialTheme.typography.bodySmall)
                            }
                            IconButton(onClick = { viewModel.restoreTransaction(tx.id) }) {
                                Icon(Icons.Filled.RestoreFromTrash, contentDescription = s.restoreBtn, tint = IncomeGreen)
                            }
                            IconButton(onClick = { viewModel.permanentlyDeleteTransaction(tx.id) }) {
                                Icon(Icons.Filled.DeleteForever, contentDescription = s.deleteBtn, tint = ExpenseCoral)
                            }
                        }
                    }
                }
            }
        }
    }
}
