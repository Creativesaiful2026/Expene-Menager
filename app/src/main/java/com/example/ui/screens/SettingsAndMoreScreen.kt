package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddHomeWork
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.RestoreFromTrash
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import com.example.data.model.Account
import com.example.data.model.AccountType
import com.example.data.model.BackupPreview
import com.example.data.model.DebtDirection
import com.example.data.model.DebtRecord
import com.example.data.model.Family
import com.example.data.model.SavingsGoal
import com.example.data.model.SplitExpense
import com.example.data.model.TransactionType
import com.example.data.model.VisibilityScope
import com.example.data.model.isPersonalWorkspace
import com.example.ui.components.BottomNavStylePicker
import com.example.ui.components.HeroCardStylePicker
import com.example.ui.theme.AppThemePalette
import com.example.ui.theme.BottomNavStyle
import com.example.ui.theme.ExpenseCoral
import com.example.ui.theme.HeroCardStyle
import com.example.ui.theme.IncomeGreen
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.TransferBlue
import com.example.ui.viewmodel.WorkspaceData
import com.example.ui.viewmodel.WorkspaceViewModel

enum class SettingsSubScreen {
    HUB,
    FAMILY,
    ACCOUNTS,
    CATEGORIES,
    GROUP_SPLIT,
    SAVINGS,
    DEBTS,
    BACKUP,
    TRASH,
    USER_GUIDE
}

@Composable
fun SettingsAndMoreScreen(
    data: WorkspaceData,
    viewModel: WorkspaceViewModel,
    userDisplayName: String,
    userEmail: String,
    userPhotoUrl: String?,
    currentUserId: String,
    allFamilies: List<Family> = emptyList(),
    pendingJoinFamilyName: String? = null,
    language: AppLanguage,
    themeMode: ThemeMode,
    themePalette: AppThemePalette,
    heroCardStyle: HeroCardStyle = HeroCardStyle.GRADIENT_WAVE,
    bottomNavStyle: BottomNavStyle = BottomNavStyle.SPOTLIGHT_GLOW,
    backupPreview: BackupPreview?,
    initialSubScreen: SettingsSubScreen = SettingsSubScreen.HUB,
    onChangeLanguage: (AppLanguage) -> Unit,
    onChangeTheme: (ThemeMode) -> Unit,
    onChangeThemePalette: (AppThemePalette) -> Unit,
    onChangeHeroCardStyle: (HeroCardStyle) -> Unit = {},
    onChangeBottomNavStyle: (BottomNavStyle) -> Unit = {},
    onSwitchFamily: (String) -> Unit = {},
    onSwitchFamilyFromGroupSplit: (String) -> Unit = onSwitchFamily,
    onSendJoinRequest: (String, (Boolean, String) -> Unit) -> Unit = { _, _ -> },
    onCreateWorkspace: (String, (Boolean, String) -> Unit) -> Unit = { _, _ -> },
    onPromoteGroupToShared: (String, String, List<String>, List<SplitExpense>, (Boolean, String) -> Unit) -> Unit = { _, _, _, _, _ -> },
    onOpenPersonalWorkspace: ((Boolean, String) -> Unit) -> Unit = { _ -> },
    isGuestMode: Boolean = false,
    onRequestSignOut: () -> Unit
) {
    var subScreen by remember(initialSubScreen) { mutableStateOf(initialSubScreen) }
    val s = LocalStrings.current

    if (subScreen != SettingsSubScreen.HUB) {
        BackHandler { subScreen = SettingsSubScreen.HUB }
    }

    AnimatedContent(
        targetState = subScreen,
        transitionSpec = {
            val enteringSub = targetState != SettingsSubScreen.HUB
            (slideInHorizontally(
                animationSpec = tween(240, easing = FastOutSlowInEasing),
                initialOffsetX = { fullWidth -> if (enteringSub) fullWidth / 5 else -fullWidth / 5 }
            ) + fadeIn(tween(220))) togetherWith (slideOutHorizontally(
                animationSpec = tween(180, easing = FastOutSlowInEasing),
                targetOffsetX = { fullWidth -> if (enteringSub) -fullWidth / 6 else fullWidth / 6 }
            ) + fadeOut(tween(160)))
        },
        label = "settings_subscreen_transition"
    ) { activeSub ->
        when (activeSub) {
            SettingsSubScreen.HUB -> SettingsHub(
                data = data,
                allFamiliesCount = allFamilies.size,
                userDisplayName = userDisplayName,
                userEmail = userEmail,
                userPhotoUrl = userPhotoUrl,
                language = language,
                themeMode = themeMode,
                themePalette = themePalette,
                heroCardStyle = heroCardStyle,
                bottomNavStyle = bottomNavStyle,
                onNavigate = { subScreen = it },
                onChangeLanguage = onChangeLanguage,
                onChangeTheme = onChangeTheme,
                onChangeThemePalette = onChangeThemePalette,
                onChangeHeroCardStyle = onChangeHeroCardStyle,
                onChangeBottomNavStyle = onChangeBottomNavStyle,
                isGuestMode = isGuestMode,
                onRequestSignOut = onRequestSignOut
            )
            SettingsSubScreen.FAMILY -> FamilySubScreen(
                data = data,
                viewModel = viewModel,
                currentUserId = currentUserId,
                allFamilies = allFamilies,
                pendingJoinFamilyName = pendingJoinFamilyName,
                language = language,
                onSwitchFamily = onSwitchFamily,
                onSendJoinRequest = onSendJoinRequest,
                onCreateWorkspace = onCreateWorkspace,
                onOpenPersonalWorkspace = onOpenPersonalWorkspace,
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
            SettingsSubScreen.GROUP_SPLIT -> GroupSplitScreen(
                data = data,
                viewModel = viewModel,
                language = language,
                userDisplayName = userDisplayName,
                allFamilies = allFamilies,
                pendingJoinFamilyName = pendingJoinFamilyName,
                onSwitchFamily = onSwitchFamilyFromGroupSplit,
                onSendJoinRequest = onSendJoinRequest,
                onPromoteGroupToShared = onPromoteGroupToShared,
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
                onOpenGroupSplit = { subScreen = SettingsSubScreen.GROUP_SPLIT },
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
            SettingsSubScreen.USER_GUIDE -> UserGuideScreen(
                language = language,
                onBack = { subScreen = SettingsSubScreen.HUB }
            )
        }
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SettingsHub(
    data: WorkspaceData,
    allFamiliesCount: Int,
    userDisplayName: String,
    userEmail: String,
    userPhotoUrl: String?,
    language: AppLanguage,
    themeMode: ThemeMode,
    themePalette: AppThemePalette,
    heroCardStyle: HeroCardStyle,
    bottomNavStyle: BottomNavStyle,
    onNavigate: (SettingsSubScreen) -> Unit,
    onChangeLanguage: (AppLanguage) -> Unit,
    onChangeTheme: (ThemeMode) -> Unit,
    onChangeThemePalette: (AppThemePalette) -> Unit,
    onChangeHeroCardStyle: (HeroCardStyle) -> Unit,
    onChangeBottomNavStyle: (BottomNavStyle) -> Unit,
    isGuestMode: Boolean,
    onRequestSignOut: () -> Unit
) {
    val s = LocalStrings.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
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
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(userDisplayName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(userEmail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (data.isPersonalWorkspace) {
                                Surface(
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            Icons.Filled.Lock,
                                            contentDescription = null,
                                            modifier = Modifier.size(12.dp),
                                            tint = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                        Text(
                                            text = s.personalWorkspaceTitle,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    }
                                }
                            } else {
                                Text(
                                    text = data.family.name,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Surface(
                                    color = if (data.isAdmin) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = if (data.isAdmin) s.roleAdmin else s.roleMember,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (data.isAdmin) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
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
                    val familyBadge = when {
                        data.isPersonalWorkspace && allFamiliesCount <= 1 -> s.personalOnlyBadge
                        allFamiliesCount > 1 -> "${data.members.size} • $allFamiliesCount"
                        else -> "${data.members.size}"
                    }
                    HubRow(Icons.Filled.Group, s.familyTitle, familyBadge, "hub_family") { onNavigate(SettingsSubScreen.FAMILY) }
                    HubRow(Icons.Filled.AccountBalanceWallet, s.accountsTitle, "${data.accounts.count { it.account.active }}", "hub_accounts") { onNavigate(SettingsSubScreen.ACCOUNTS) }
                    HubRow(Icons.Filled.Category, s.categoriesTitle, "${data.categories.count { it.active }}", "hub_categories") { onNavigate(SettingsSubScreen.CATEGORIES) }
                    HubRow(Icons.Filled.Restaurant, s.groupSplitTitle, "${data.splitGroups.size}", "hub_group_split") { onNavigate(SettingsSubScreen.GROUP_SPLIT) }
                    HubRow(Icons.Filled.Savings, s.savingsGoalsTitle, "${data.savingsGoals.size}", "hub_savings") { onNavigate(SettingsSubScreen.SAVINGS) }
                    HubRow(Icons.Filled.Handshake, s.debtsTitle, "${data.debts.count { !it.settled }}", "hub_debts") { onNavigate(SettingsSubScreen.DEBTS) }
                    HubRow(Icons.Filled.Backup, s.backupRestoreTitle, "JSON / CSV", "hub_backup") { onNavigate(SettingsSubScreen.BACKUP) }
                    HubRow(Icons.Filled.DeleteOutline, s.trashTitle, "${data.deletedTransactions.size}", "hub_trash") { onNavigate(SettingsSubScreen.TRASH) }
                    HubRow(Icons.AutoMirrored.Filled.MenuBook, s.userGuideTitle, "?", "hub_user_guide") { onNavigate(SettingsSubScreen.USER_GUIDE) }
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

                    Text(
                        text = s.themeColorPaletteLabel,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AppThemePalette.entries.forEach { pal ->
                            val isSelected = pal == themePalette
                            FilterChip(
                                selected = isSelected,
                                onClick = { onChangeThemePalette(pal) },
                                leadingIcon = {
                                    Box(
                                        modifier = Modifier
                                            .size(18.dp)
                                            .clip(CircleShape)
                                            .background(pal.swatchColor)
                                            .border(
                                                width = if (isSelected) 2.dp else 1.dp,
                                                color = if (isSelected) MaterialTheme.colorScheme.onSurface else Color.White.copy(alpha = 0.6f),
                                                shape = CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isSelected) {
                                            Icon(
                                                Icons.Filled.Check,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(12.dp)
                                            )
                                        }
                                    }
                                },
                                label = { Text(if (language == AppLanguage.BN) pal.nameBn else pal.nameEn, maxLines = 1, softWrap = false) },
                                modifier = Modifier.testTag("palette_${pal.wire}")
                            )
                        }
                    }
                }
            }
        }

        // Card & Bottom Navigator Style Previews
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    HeroCardStylePicker(
                        selected = heroCardStyle,
                        language = language,
                        onSelect = onChangeHeroCardStyle
                    )
                    BottomNavStylePicker(
                        selected = bottomNavStyle,
                        language = language,
                        onSelect = onChangeBottomNavStyle
                    )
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
                Icon(
                    imageVector = if (isGuestMode) Icons.Filled.Lock else Icons.AutoMirrored.Filled.Logout,
                    contentDescription = null,
                    tint = if (isGuestMode) MaterialTheme.colorScheme.primary else ExpenseCoral
                )
                Spacer(Modifier.size(8.dp))
                Text(
                    text = if (isGuestMode) s.guestLoginNowBtn else s.signOutBtn,
                    color = if (isGuestMode) MaterialTheme.colorScheme.primary else ExpenseCoral,
                    fontWeight = FontWeight.SemiBold
                )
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FamilySubScreen(
    data: WorkspaceData,
    viewModel: WorkspaceViewModel,
    currentUserId: String,
    allFamilies: List<Family>,
    pendingJoinFamilyName: String?,
    language: AppLanguage,
    onSwitchFamily: (String) -> Unit,
    onSendJoinRequest: (String, (Boolean, String) -> Unit) -> Unit,
    onCreateWorkspace: (String, (Boolean, String) -> Unit) -> Unit,
    onOpenPersonalWorkspace: ((Boolean, String) -> Unit) -> Unit,
    onBack: () -> Unit
) {
    val s = LocalStrings.current
    val context = LocalContext.current
    var inviteInput by remember { mutableStateOf("") }
    var isSendingJoin by remember { mutableStateOf(false) }
    var newFamilyName by remember { mutableStateOf("") }
    var isCreatingFamily by remember { mutableStateOf(false) }
    var isOpeningPersonal by remember { mutableStateOf(false) }
    val hasPersonalWorkspace = remember(allFamilies) { allFamilies.any { it.isPersonalWorkspace() } }

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenHeader(s.familyTitle, onBack)
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Status Card: Personal Account Mode (No Role) OR Shared Family Card
            item {
                if (data.isPersonalWorkspace) {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = CircleShape,
                                    modifier = Modifier.size(38.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Filled.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = s.personalModeCardTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Text(
                                text = s.personalModeCardDesc,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    Card(shape = RoundedCornerShape(18.dp)) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = data.family.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Surface(
                                    color = if (data.isAdmin) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer,
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (data.isAdmin) Icons.Filled.AdminPanelSettings else Icons.Filled.Person,
                                            contentDescription = null,
                                            modifier = Modifier.size(14.dp),
                                            tint = if (data.isAdmin) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                        Text(
                                            text = if (data.family.ownerId == currentUserId) s.roleOwner else if (data.isAdmin) s.roleAdmin else s.roleMember,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (data.isAdmin) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    }
                                }
                            }
                            Text(s.familyCodeLabel, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text = data.family.inviteCode.ifBlank { "—" },
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = if (data.family.inviteCode.isNotBlank()) {
                                    Modifier.clickable {
                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        cm.setPrimaryClip(ClipData.newPlainText("InviteCode", data.family.inviteCode))
                                        Toast.makeText(context, data.family.inviteCode, Toast.LENGTH_SHORT).show()
                                    }
                                } else Modifier
                            )
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (data.family.inviteCode.isNotBlank()) {
                                    Button(
                                        onClick = {
                                            val inviteMsg = s.shareInviteCodeMessage(data.family.name, data.family.inviteCode)
                                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(Intent.EXTRA_TEXT, inviteMsg)
                                            }
                                            context.startActivity(Intent.createChooser(sendIntent, s.shareInviteCodeBtn))
                                        },
                                        modifier = Modifier.testTag("family_share_invite_code_btn")
                                    ) {
                                        Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.size(6.dp))
                                        Text(s.shareInviteCodeBtn)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            cm.setPrimaryClip(ClipData.newPlainText("InviteCode", data.family.inviteCode))
                                            Toast.makeText(context, data.family.inviteCode, Toast.LENGTH_SHORT).show()
                                        },
                                        modifier = Modifier.testTag("family_copy_invite_code_btn")
                                    ) {
                                        Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.size(6.dp))
                                        Text(s.copyCode)
                                    }
                                }
                                if (data.isAdmin) {
                                    OutlinedButton(
                                        onClick = { viewModel.regenerateInviteCode(data.family) },
                                        modifier = Modifier.testTag("family_regenerate_invite_code_btn")
                                    ) {
                                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.size(6.dp))
                                        Text(s.regenerateCode)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Switch between user's workspaces (Personal & any Shared Families)
            if (allFamilies.size > 1 || (!data.isPersonalWorkspace && !hasPersonalWorkspace)) {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.22f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Filled.SwapHoriz, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Text(s.myFamiliesTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            }
                            allFamilies.forEach { fam ->
                                val isCurrent = fam.id == data.family.id
                                val isFamPersonal = fam.isPersonalWorkspace()
                                val roleInFam = when {
                                    isFamPersonal -> s.personalOnlyBadge
                                    fam.ownerId == currentUserId -> s.roleOwner
                                    currentUserId in fam.adminUids -> s.roleAdmin
                                    else -> s.roleMember
                                }
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isCurrent) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = if (isFamPersonal) s.personalWorkspaceTitle else fam.name,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(roleInFam, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                        }
                                        if (isCurrent) {
                                            Surface(
                                                color = MaterialTheme.colorScheme.primary,
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Text(
                                                    text = s.currentWorkspaceBadge,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onPrimary,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                        } else {
                                            OutlinedButton(
                                                onClick = { onSwitchFamily(fam.id) },
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                                            ) {
                                                Text(s.switchBtn)
                                            }
                                        }
                                    }
                                }
                            }
                            if (!data.isPersonalWorkspace && !hasPersonalWorkspace) {
                                OutlinedButton(
                                    onClick = {
                                        isOpeningPersonal = true
                                        onOpenPersonalWorkspace { ok, msg ->
                                            isOpeningPersonal = false
                                            if (!ok) viewModel.showFeedback(msg)
                                        }
                                    },
                                    enabled = !isOpeningPersonal,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("open_personal_workspace_btn")
                                ) {
                                    Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.size(6.dp))
                                    Text(s.switchToPersonalBtn)
                                }
                            }
                        }
                    }
                }
            }

            // Join Another Family as Member using Invite Code
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.GroupAdd, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(s.joinAnotherFamilyTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }
                        Text(
                            text = s.joinAnotherFamilyHint,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (!pendingJoinFamilyName.isNullOrBlank()) {
                            Surface(
                                color = IncomeGreen.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = IncomeGreen, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = "${s.pendingRequestTitle}: $pendingJoinFamilyName",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                        OutlinedTextField(
                            value = inviteInput,
                            onValueChange = { inviteInput = it.uppercase() },
                            label = { Text(s.inviteCodeLabel) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("family_subscreen_join_code_input")
                        )
                        Button(
                            onClick = {
                                isSendingJoin = true
                                onSendJoinRequest(inviteInput) { ok, info ->
                                    isSendingJoin = false
                                    if (ok) {
                                        inviteInput = ""
                                        viewModel.showFeedback("${s.joinRequestSent} ($info)")
                                    } else {
                                        viewModel.showFeedback(info)
                                    }
                                }
                            },
                            enabled = !isSendingJoin && inviteInput.trim().length >= 4,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("family_subscreen_send_join_btn")
                        ) {
                            Text(s.sendJoinRequestBtn)
                        }
                    }
                }
            }

            // Optional: Create a New Shared Family Workspace (only if user wants to invite others)
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.22f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.AddHomeWork, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                            Text(s.createSharedFamilyOptionalTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }
                        Text(
                            text = s.createSharedFamilyOptionalHint,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedTextField(
                            value = newFamilyName,
                            onValueChange = { newFamilyName = it },
                            label = { Text(s.workspaceNameLabel) },
                            placeholder = { Text(if (language == AppLanguage.BN) "যেমন: আমাদের পরিবার" else "e.g., Rahman Family") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("family_subscreen_create_name_input")
                        )
                        OutlinedButton(
                            onClick = {
                                isCreatingFamily = true
                                onCreateWorkspace(newFamilyName) { ok, msg ->
                                    isCreatingFamily = false
                                    if (ok) {
                                        newFamilyName = ""
                                    } else {
                                        viewModel.showFeedback(msg)
                                    }
                                }
                            },
                            enabled = !isCreatingFamily && newFamilyName.isNotBlank(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("family_subscreen_create_family_btn")
                        ) {
                            Text(s.createWorkspaceBtn)
                        }
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Filled.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = s.familyCodeHowItWorksTitle,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                        Text(
                            text = s.familyCodeHowItWorksBody,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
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

            if (!data.isPersonalWorkspace) {
                item {
                    Text(s.membersTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                items(data.members, key = { it.userId }) { member ->
                    val isOwnerMember = member.userId == data.family.ownerId
                    val isMemberAdmin = isOwnerMember || member.role == "admin" || member.userId in data.family.adminUids
                    val canManageMember = data.isAdmin && !isOwnerMember && member.userId != currentUserId
                    Card(shape = RoundedCornerShape(14.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(member.displayName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                Text(
                                    text = when {
                                        isOwnerMember -> s.roleOwner
                                        isMemberAdmin -> s.roleAdmin
                                        else -> s.roleMember
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isMemberAdmin) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            if (data.family.ownerId == currentUserId && canManageMember) {
                                TextButton(onClick = {
                                    viewModel.updateMemberRole(data.family, member.userId, makeAdmin = !isMemberAdmin)
                                }) {
                                    Text(if (isMemberAdmin) s.makeMemberBtn else s.makeAdminBtn)
                                }
                            }
                            if (canManageMember) {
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
    var editingAccount by remember { mutableStateOf<Account?>(null) }

    if (showAdd || editingAccount != null) {
        val initial = editingAccount
        var name by remember(initial) { mutableStateOf(initial?.name.orEmpty()) }
        var openingText by remember(initial) {
            mutableStateOf(
                if (initial != null) MoneyFormatter.minorToEditableString(initial.openingBalanceMinor) else "0"
            )
        }
        var accType by remember(initial) {
            mutableStateOf(AccountType.fromWire(initial?.accountType))
        }
        var vis by remember(initial) {
            mutableStateOf(VisibilityScope.fromWire(initial?.visibility))
        }
        var accountNumber by remember(initial) { mutableStateOf(initial?.accountNumber.orEmpty()) }
        AlertDialog(
            onDismissRequest = {
                showAdd = false
                editingAccount = null
            },
            title = { Text(if (initial == null) s.addAccountBtn else initial.name) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text(s.accountLabel) },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = accountNumber,
                        onValueChange = { accountNumber = it.take(40) },
                        label = { Text(s.digitalNumberLabel) },
                        supportingText = { Text(s.digitalNumberHint) },
                        singleLine = true,
                        modifier = Modifier.testTag("account_number_input")
                    )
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
                    if (!data.isPersonalWorkspace) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = vis == VisibilityScope.PERSONAL, onClick = { vis = VisibilityScope.PERSONAL }, label = { Text(s.filterPersonal) })
                            FilterChip(selected = vis == VisibilityScope.SHARED, onClick = { vis = VisibilityScope.SHARED }, label = { Text(s.filterShared) })
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val bal = MoneyFormatter.parseBdtToMinor(openingText) ?: 0L
                    if (name.isNotBlank()) {
                        viewModel.saveAccount(
                            family = data.family,
                            existingId = initial?.id,
                            name = name,
                            type = accType,
                            openingBalanceMinor = bal,
                            visibility = vis,
                            active = initial?.active ?: true,
                            accountNumber = accountNumber
                        )
                        showAdd = false
                        editingAccount = null
                    }
                }) { Text(s.saveBtn) }
            },
            dismissButton = {
                TextButton(onClick = {
                    showAdd = false
                    editingAccount = null
                }) { Text(s.cancelBtn) }
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenHeader(s.accountsTitle, onBack)
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                Button(
                    onClick = {
                        editingAccount = null
                        showAdd = true
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Spacer(Modifier.size(6.dp))
                    Text(s.addAccountBtn)
                }
            }
            items(data.accounts, key = { it.account.id }) { accBal ->
                val maskedNum = MoneyFormatter.maskSensitiveNumber(accBal.account.accountNumber)
                Card(
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.clickable { editingAccount = accBal.account }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(accBal.account.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Icon(
                                    Icons.Filled.Edit,
                                    contentDescription = s.accountLabel,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            if (maskedNum.isNotBlank()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        Icons.Filled.Lock,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = maskedNum,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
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
                                    family = data.family,
                                    existingId = accBal.account.id,
                                    name = accBal.account.name,
                                    type = AccountType.fromWire(accBal.account.accountType),
                                    openingBalanceMinor = accBal.account.openingBalanceMinor,
                                    visibility = VisibilityScope.fromWire(accBal.account.visibility),
                                    active = active,
                                    accountNumber = accBal.account.accountNumber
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
                            if (data.isPersonalWorkspace) VisibilityScope.PERSONAL else VisibilityScope.SHARED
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
                    if (!data.isPersonalWorkspace) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = vis == VisibilityScope.PERSONAL, onClick = { vis = VisibilityScope.PERSONAL }, label = { Text(s.filterPersonal) })
                            FilterChip(selected = vis == VisibilityScope.SHARED, onClick = { vis = VisibilityScope.SHARED }, label = { Text(s.filterShared) })
                        }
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
    onOpenGroupSplit: () -> Unit,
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
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { showAdd = true }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Filled.Add, contentDescription = null)
                        Spacer(Modifier.size(6.dp))
                        Text(s.addDebtBtn)
                    }
                    OutlinedButton(onClick = onOpenGroupSplit, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Filled.Restaurant, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.size(6.dp))
                        Text(s.groupSplitTitle)
                    }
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
    var includeNumbersInCsv by remember { mutableStateOf(false) }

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
                val csv = viewModel.buildCsvExport(data, includeNumbers = includeNumbersInCsv)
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

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = s.includeNumbersInCsvLabel,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                )
                Switch(
                    checked = includeNumbersInCsv,
                    onCheckedChange = { includeNumbersInCsv = it },
                    modifier = Modifier.testTag("backup_csv_numbers_switch")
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

private data class TrashConfirmAction(
    val isDeleteForever: Boolean,
    val ids: List<String>
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TrashSubScreen(
    data: WorkspaceData,
    viewModel: WorkspaceViewModel,
    language: AppLanguage,
    onBack: () -> Unit
) {
    val s = LocalStrings.current
    var selectedIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var pendingConfirm by remember { mutableStateOf<TrashConfirmAction?>(null) }
    var isProcessing by remember { mutableStateOf(false) }

    val deletedTxs = data.deletedTransactions
    LaunchedEffect(deletedTxs) {
        val validIds = deletedTxs.map { it.id }.toSet()
        if (!selectedIds.all { it in validIds }) {
            selectedIds = selectedIds.intersect(validIds)
        }
    }

    val isSelectionMode = selectedIds.isNotEmpty()
    val allSelected = deletedTxs.isNotEmpty() && selectedIds.size == deletedTxs.size

    if (isSelectionMode) {
        BackHandler { selectedIds = emptySet() }
    }

    val accountNamesById = remember(data.accounts) {
        data.accounts.associate { it.account.id to it.account.name }
    }

    fun toggleSelect(txId: String) {
        selectedIds = if (txId in selectedIds) selectedIds - txId else selectedIds + txId
    }

    fun toggleSelectAll() {
        selectedIds = if (allSelected) emptySet() else deletedTxs.map { it.id }.toSet()
    }

    pendingConfirm?.let { action ->
        val count = action.ids.size
        AlertDialog(
            onDismissRequest = {
                if (!isProcessing) pendingConfirm = null
            },
            icon = {
                Icon(
                    imageVector = if (action.isDeleteForever) Icons.Filled.DeleteForever else Icons.Filled.RestoreFromTrash,
                    contentDescription = null,
                    tint = if (action.isDeleteForever) MaterialTheme.colorScheme.error else IncomeGreen,
                    modifier = Modifier.size(30.dp)
                )
            },
            title = {
                Text(
                    text = if (action.isDeleteForever) s.trashDeleteConfirmTitle(count) else s.trashRestoreConfirmTitle(count),
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = if (action.isDeleteForever) s.trashDeleteConfirmBody(count) else s.trashRestoreConfirmBody(count),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        isProcessing = true
                        if (action.isDeleteForever) {
                            viewModel.permanentlyDeleteTransactions(
                                txIds = action.ids,
                                successMessage = s.trashDeletedSuccess(count)
                            ) { ok ->
                                isProcessing = false
                                if (ok) {
                                    selectedIds = selectedIds - action.ids.toSet()
                                }
                                pendingConfirm = null
                            }
                        } else {
                            viewModel.restoreTransactions(
                                txIds = action.ids,
                                successMessage = s.trashRestoredSuccess(count)
                            ) { ok ->
                                isProcessing = false
                                if (ok) {
                                    selectedIds = selectedIds - action.ids.toSet()
                                }
                                pendingConfirm = null
                            }
                        }
                    },
                    enabled = !isProcessing,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (action.isDeleteForever) MaterialTheme.colorScheme.error else IncomeGreen,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.testTag("trash_confirm_action_btn")
                ) {
                    if (isProcessing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = Color.White
                        )
                    } else {
                        Text(
                            text = if (action.isDeleteForever) s.trashDeleteSelectedBtn else s.trashRestoreSelectedBtn,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { pendingConfirm = null },
                    enabled = !isProcessing,
                    modifier = Modifier.testTag("trash_confirm_cancel_btn")
                ) {
                    Text(s.cancelBtn)
                }
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenHeader(s.trashTitle, onBack)

        if (deletedTxs.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.DeleteOutline,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.size(56.dp)
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = s.emptyTrashHint,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        } else {
            // Contextual Selection / Select-All Bar
            Surface(
                color = if (isSelectionMode) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
                } else {
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isSelectionMode) {
                        IconButton(
                            onClick = { selectedIds = emptySet() },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("trash_clear_selection_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = s.trashDeselectAllLabel,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Text(
                            text = s.trashSelectedCountLabel(selectedIds.size),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.SelectAll,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = s.trashMultiSelectHint,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    TextButton(
                        onClick = { toggleSelectAll() },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("trash_select_all_toggle")
                    ) {
                        Text(
                            text = if (allSelected) s.trashDeselectAllLabel else s.trashSelectAllLabel,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 8.dp,
                    bottom = if (isSelectionMode) 16.dp else 96.dp
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(deletedTxs, key = { it.id }) { tx ->
                    val isSelected = tx.id in selectedIds
                    val txType = TransactionType.fromWire(tx.type)
                    val amountColor = when (txType) {
                        TransactionType.EXPENSE -> ExpenseCoral
                        TransactionType.INCOME -> IncomeGreen
                        TransactionType.TRANSFER -> TransferBlue
                    }
                    val amountPrefix = when (txType) {
                        TransactionType.EXPENSE -> "-"
                        TransactionType.INCOME -> "+"
                        TransactionType.TRANSFER -> ""
                    }
                    val accountLabel = accountNamesById[tx.accountId].orEmpty()
                    val dateLabel = MoneyFormatter.formatDateTime(tx.occurredAtMillis, language)
                    val subtitle = if (accountLabel.isNotBlank()) "$accountLabel • $dateLabel" else dateLabel

                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                            } else {
                                MaterialTheme.colorScheme.surface
                            }
                        ),
                        border = if (isSelected) {
                            BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                        } else {
                            BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .combinedClickable(
                                onClick = {
                                    if (isSelectionMode) toggleSelect(tx.id) else toggleSelect(tx.id)
                                },
                                onLongClick = { toggleSelect(tx.id) }
                            )
                            .testTag("trash_item_${tx.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = { toggleSelect(tx.id) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("trash_checkbox_${tx.id}")
                            ) {
                                Icon(
                                    imageVector = if (isSelected) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                                    contentDescription = if (isSelected) s.trashDeselectAllLabel else s.trashSelectAllLabel,
                                    tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = s.categoryNameByKey(tx.categoryId, tx.categoryId),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f).padding(end = 8.dp)
                                    )
                                    Text(
                                        text = "$amountPrefix${MoneyFormatter.formatBdt(tx.amountMinor, language)}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = amountColor
                                    )
                                }
                                Text(
                                    text = subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (tx.note.isNotBlank()) {
                                    Text(
                                        text = tx.note,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f),
                                        maxLines = 1
                                    )
                                }
                            }

                            if (!isSelectionMode) {
                                IconButton(
                                    onClick = {
                                        pendingConfirm = TrashConfirmAction(
                                            isDeleteForever = false,
                                            ids = listOf(tx.id)
                                        )
                                    },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("trash_restore_${tx.id}")
                                ) {
                                    Icon(
                                        Icons.Filled.RestoreFromTrash,
                                        contentDescription = s.restoreBtn,
                                        tint = IncomeGreen
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        pendingConfirm = TrashConfirmAction(
                                            isDeleteForever = true,
                                            ids = listOf(tx.id)
                                        )
                                    },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("trash_delete_${tx.id}")
                                ) {
                                    Icon(
                                        Icons.Filled.DeleteForever,
                                        contentDescription = s.deleteBtn,
                                        tint = ExpenseCoral
                                    )
                                }
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = isSelectionMode,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Surface(
                    tonalElevation = 6.dp,
                    shadowElevation = 8.dp,
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = {
                                pendingConfirm = TrashConfirmAction(
                                    isDeleteForever = false,
                                    ids = selectedIds.toList()
                                )
                            },
                            enabled = !isProcessing && selectedIds.isNotEmpty(),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = IncomeGreen,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("trash_batch_restore_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.RestoreFromTrash,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.size(6.dp))
                            Text(
                                text = s.trashRestoreSelectedBtn,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Button(
                            onClick = {
                                pendingConfirm = TrashConfirmAction(
                                    isDeleteForever = true,
                                    ids = selectedIds.toList()
                                )
                            },
                            enabled = !isProcessing && selectedIds.isNotEmpty(),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error,
                                contentColor = MaterialTheme.colorScheme.onError
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("trash_batch_delete_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DeleteForever,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.size(6.dp))
                            Text(
                                text = s.trashDeleteSelectedBtn,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
