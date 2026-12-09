package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.AppLanguage
import com.example.core.LocalStrings
import com.example.core.MoneyFormatter
import com.example.core.SplitCalculator
import com.example.data.model.Family
import com.example.data.model.SplitEntryType
import com.example.data.model.SplitExpense
import com.example.data.model.SplitGroup
import com.example.data.model.SplitMemberBalance
import com.example.data.model.SplitMode
import com.example.data.model.SplitSettlementSuggestion
import com.example.data.model.VisibilityScope
import com.example.data.model.isPersonalWorkspace
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.ExpenseCoral
import com.example.ui.theme.IncomeGreen
import com.example.ui.theme.TransferBlue
import com.example.ui.viewmodel.WorkspaceData
import com.example.ui.viewmodel.WorkspaceViewModel

internal data class PendingSettlementConfirmation(
    val group: SplitGroup,
    val fromName: String,
    val toName: String,
    val amountMinor: Long,
    val note: String
)

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun GroupSplitScreen(
    data: WorkspaceData,
    viewModel: WorkspaceViewModel,
    language: AppLanguage,
    userDisplayName: String,
    allFamilies: List<Family> = emptyList(),
    pendingJoinFamilyName: String? = null,
    onSwitchFamily: (String) -> Unit = {},
    onSendJoinRequest: (String, (Boolean, String) -> Unit) -> Unit = { _, _ -> },
    onPromoteGroupToShared: (String, String, List<String>, List<SplitExpense>, (Boolean, String) -> Unit) -> Unit = { _, _, _, _, _ -> },
    onBack: () -> Unit
) {
    val s = LocalStrings.current
    val groups = data.splitGroups
    var selectedGroupId by remember(groups) {
        mutableStateOf(groups.firstOrNull()?.id.orEmpty())
    }
    val selectedGroup = remember(groups, selectedGroupId) {
        groups.firstOrNull { it.id == selectedGroupId } ?: groups.firstOrNull()
    }

    var showGroupDialog by remember { mutableStateOf(false) }
    var editingGroup by remember { mutableStateOf<SplitGroup?>(null) }
    var archiveConfirmGroup by remember { mutableStateOf<SplitGroup?>(null) }
    var showExpenseSheet by remember { mutableStateOf(false) }
    var editingExpense by remember { mutableStateOf<SplitExpense?>(null) }
    var settlingSuggestion by remember { mutableStateOf<SplitSettlementSuggestion?>(null) }
    var pendingSettlementConfirm by remember { mutableStateOf<PendingSettlementConfirmation?>(null) }
    var pendingDeleteEntry by remember { mutableStateOf<SplitExpense?>(null) }
    var showEnableLiveDialog by remember { mutableStateOf(false) }

    val groupEntries = remember(data.splitExpenses, selectedGroup) {
        if (selectedGroup == null) emptyList()
        else data.splitExpenses.filter { it.groupId == selectedGroup.id }
    }

    val balances = remember(selectedGroup, groupEntries) {
        if (selectedGroup == null) emptyList()
        else SplitCalculator.computeGroupBalances(selectedGroup.participantNames, groupEntries)
    }
    val settlements = remember(balances) {
        SplitCalculator.computeSimplifiedSettlements(balances)
    }
    val totalMealSpendMinor = remember(groupEntries) {
        groupEntries
            .filter { SplitEntryType.fromWire(it.entryType) == SplitEntryType.EXPENSE }
            .sumOf { it.amountMinor }
    }

    if (showEnableLiveDialog && selectedGroup != null) {
        EnableLiveInviteDialog(
            group = selectedGroup,
            sharedFamilies = allFamilies.filter { !it.isPersonalWorkspace() },
            pendingJoinFamilyName = pendingJoinFamilyName,
            onDismiss = { showEnableLiveDialog = false },
            onCreateSharedWithGroup = { workspaceName ->
                showEnableLiveDialog = false
                onPromoteGroupToShared(
                    workspaceName,
                    selectedGroup.name,
                    selectedGroup.participantNames,
                    groupEntries
                ) { ok, info ->
                    if (!ok) viewModel.showFeedback(info)
                }
            },
            onSwitchToExistingShared = { famId ->
                showEnableLiveDialog = false
                onSwitchFamily(famId)
            },
            onSendJoinRequest = { code, cb ->
                onSendJoinRequest(code) { ok, info ->
                    if (ok) viewModel.showFeedback("${s.joinRequestSent} ($info)")
                    else viewModel.showFeedback(info)
                    cb(ok, info)
                }
            }
        )
    }

    if (showGroupDialog) {
        SplitGroupDialog(
            data = data,
            userDisplayName = userDisplayName,
            existingGroup = editingGroup,
            allowLiveInviteToggle = true,
            onDismiss = {
                showGroupDialog = false
                editingGroup = null
            },
            onSave = { name, participants, visibility, createLiveSharedWorkspace ->
                if (editingGroup == null && data.isPersonalWorkspace && createLiveSharedWorkspace) {
                    showGroupDialog = false
                    editingGroup = null
                    onPromoteGroupToShared(
                        name.trim(),
                        name.trim(),
                        participants,
                        emptyList()
                    ) { ok, info ->
                        if (!ok) viewModel.showFeedback(info)
                    }
                } else {
                    viewModel.saveSplitGroup(
                        family = data.family,
                        existingId = editingGroup?.id,
                        name = name,
                        participantNames = participants,
                        visibility = visibility,
                        onCreated = { createdId -> selectedGroupId = createdId }
                    )
                    showGroupDialog = false
                    editingGroup = null
                }
            }
        )
    }

    if (showExpenseSheet && selectedGroup != null) {
        AddSplitExpenseSheet(
            data = data,
            group = selectedGroup,
            language = language,
            userDisplayName = userDisplayName,
            editingExpense = editingExpense,
            onDismiss = {
                showExpenseSheet = false
                editingExpense = null
            },
            onSave = { title, amountMinor, paidBy, payerNames, payerAmounts, participants, shares, mode, note, vis, accountId ->
                viewModel.saveSplitExpense(
                    family = data.family,
                    existingId = editingExpense?.id,
                    groupId = selectedGroup.id,
                    title = title,
                    amountMinor = amountMinor,
                    paidByName = paidBy,
                    participantNames = participants,
                    participantSharesMinor = shares,
                    splitMode = mode,
                    occurredAtMillis = editingExpense?.occurredAtMillis ?: System.currentTimeMillis(),
                    note = note,
                    visibility = vis,
                    alsoRecordAccountId = accountId,
                    payerNames = payerNames,
                    payerAmountsMinor = payerAmounts
                )
                showExpenseSheet = false
                editingExpense = null
            }
        )
    }

    if (settlingSuggestion != null && selectedGroup != null) {
        SplitSettlementAmountDialog(
            suggestion = settlingSuggestion!!,
            onDismiss = { settlingSuggestion = null },
            onProceedToConfirm = { amt, settleNote ->
                pendingSettlementConfirm = PendingSettlementConfirmation(
                    group = selectedGroup,
                    fromName = settlingSuggestion!!.fromName,
                    toName = settlingSuggestion!!.toName,
                    amountMinor = amt,
                    note = settleNote
                )
                settlingSuggestion = null
            }
        )
    }

    if (pendingSettlementConfirm != null) {
        SplitSettlementConfirmDialog(
            pending = pendingSettlementConfirm!!,
            language = language,
            onDismiss = { pendingSettlementConfirm = null },
            onConfirm = {
                val p = pendingSettlementConfirm!!
                viewModel.recordSplitSettlement(
                    family = data.family,
                    groupId = p.group.id,
                    fromName = p.fromName,
                    toName = p.toName,
                    amountMinor = p.amountMinor,
                    visibility = VisibilityScope.fromWire(p.group.visibility),
                    settlementTitle = "${s.settlementTag}: ${p.fromName} ➔ ${p.toName}",
                    note = p.note.ifBlank { "${p.fromName} -> ${p.toName}" }
                )
                pendingSettlementConfirm = null
            }
        )
    }

    if (pendingDeleteEntry != null) {
        SplitDeleteConfirmDialog(
            entry = pendingDeleteEntry!!,
            onDismiss = { pendingDeleteEntry = null },
            onConfirm = {
                viewModel.deleteSplitExpense(pendingDeleteEntry!!.id)
                pendingDeleteEntry = null
            }
        )
    }

    if (archiveConfirmGroup != null) {
        val target = archiveConfirmGroup!!
        AlertDialog(
            onDismissRequest = { archiveConfirmGroup = null },
            title = { Text("${s.closeBtn}: ${target.name}") },
            text = { Text(s.groupSplitSubtitle) },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.archiveSplitGroup(target.id)
                        archiveConfirmGroup = null
                    }
                ) { Text(s.confirmBtn) }
            },
            dismissButton = {
                TextButton(onClick = { archiveConfirmGroup = null }) { Text(s.cancelBtn) }
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("split_back_button")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(s.groupSplitTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(
                    s.groupSplitSubtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            OutlinedButton(
                onClick = {
                    editingGroup = null
                    showGroupDialog = true
                },
                modifier = Modifier.testTag("split_new_group_btn")
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(4.dp))
                Text(s.createGroupBtn)
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (groups.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                Icons.Filled.Group,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(42.dp)
                            )
                            Text(
                                s.noSplitGroupsTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                s.noSplitGroupsHint,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = {
                                    editingGroup = null
                                    showGroupDialog = true
                                },
                                modifier = Modifier.testTag("split_empty_create_group_btn")
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null)
                                Spacer(Modifier.size(6.dp))
                                Text(s.createGroupBtn)
                            }
                        }
                    }
                }
            } else {
                // Group selector row
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        groups.forEach { grp ->
                            FilterChip(
                                selected = selectedGroup?.id == grp.id,
                                onClick = { selectedGroupId = grp.id },
                                label = {
                                    Text("${grp.name} (${MoneyFormatter.formatNumber(grp.participantNames.size.toLong(), language)})")
                                },
                                leadingIcon = {
                                    Icon(Icons.Filled.Group, contentDescription = null, modifier = Modifier.size(16.dp))
                                }
                            )
                        }
                    }
                }

                if (selectedGroup != null) {
                    // Hero Summary + Add Bill CTA
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            selectedGroup.name,
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            selectedGroup.participantNames.joinToString(", "),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Row {
                                        IconButton(
                                            onClick = {
                                                editingGroup = selectedGroup
                                                showGroupDialog = true
                                            },
                                            modifier = Modifier.testTag("split_edit_group_btn")
                                        ) {
                                            Icon(Icons.Filled.Edit, contentDescription = s.editGroupBtn)
                                        }
                                        IconButton(
                                            onClick = { archiveConfirmGroup = selectedGroup },
                                            modifier = Modifier.testTag("split_archive_group_btn")
                                        ) {
                                            Icon(Icons.Filled.DeleteOutline, contentDescription = s.deleteBtn, tint = ExpenseCoral)
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            s.expenseLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            MoneyFormatter.formatBdt(totalMealSpendMinor, language),
                                            style = MaterialTheme.typography.headlineSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Button(
                                        onClick = {
                                            editingExpense = null
                                            showExpenseSheet = true
                                        },
                                        modifier = Modifier.testTag("split_add_bill_btn")
                                    ) {
                                        Icon(Icons.Filled.Restaurant, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.size(6.dp))
                                        Text(s.addSplitBillBtn)
                                    }
                                }

                                // Share Summary & Live Member Invite Strip
                                val context = LocalContext.current
                                val hasLiveCode = !data.isPersonalWorkspace && data.family.inviteCode.isNotBlank()
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (!hasLiveCode) {
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(12.dp),
                                                verticalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Icon(
                                                        Icons.Filled.Lock,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(16.dp),
                                                        tint = MaterialTheme.colorScheme.primary
                                                    )
                                                    Text(
                                                        text = s.personalGroupNoCodeWarning,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                }
                                                Button(
                                                    onClick = { showEnableLiveDialog = true },
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .testTag("split_enable_live_invite_btn")
                                                ) {
                                                    Icon(Icons.Filled.GroupAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                                                    Spacer(Modifier.size(6.dp))
                                                    Text(s.createGroupInviteCodeBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                }
                                            }
                                        }
                                    } else {
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(12.dp),
                                                verticalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Column(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(
                                                            text = s.liveCodeHeaderLabel,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                            modifier = Modifier.weight(1f)
                                                        )
                                                        Surface(
                                                            shape = RoundedCornerShape(8.dp),
                                                            color = MaterialTheme.colorScheme.primaryContainer,
                                                            modifier = Modifier.clickable {
                                                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                                cm.setPrimaryClip(ClipData.newPlainText("FamilyCode", data.family.inviteCode))
                                                                Toast.makeText(context, data.family.inviteCode, Toast.LENGTH_SHORT).show()
                                                            }
                                                        ) {
                                                            Text(
                                                                text = data.family.inviteCode,
                                                                style = MaterialTheme.typography.titleMedium,
                                                                fontFamily = FontFamily.Monospace,
                                                                fontWeight = FontWeight.ExtraBold,
                                                                color = MaterialTheme.colorScheme.primary,
                                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                            )
                                                        }
                                                    }
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        OutlinedButton(
                                                            onClick = {
                                                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                                cm.setPrimaryClip(ClipData.newPlainText("FamilyCode", data.family.inviteCode))
                                                                Toast.makeText(context, data.family.inviteCode, Toast.LENGTH_SHORT).show()
                                                            },
                                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                                            modifier = Modifier.weight(1f).testTag("split_copy_family_code_btn")
                                                        ) {
                                                            Icon(Icons.Filled.ContentCopy, contentDescription = s.copyCode, modifier = Modifier.size(15.dp))
                                                            Spacer(Modifier.size(4.dp))
                                                            Text(s.copyCode, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                        }
                                                        Button(
                                                            onClick = {
                                                                val inviteMsg = s.shareInviteCodeMessage(selectedGroup.name, data.family.inviteCode)
                                                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                                                    type = "text/plain"
                                                                    putExtra(Intent.EXTRA_TEXT, inviteMsg)
                                                                }
                                                                context.startActivity(Intent.createChooser(sendIntent, s.shareInviteCodeBtn))
                                                            },
                                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                                            modifier = Modifier.weight(1f).testTag("split_share_invite_code_btn")
                                                        ) {
                                                            Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(15.dp))
                                                            Spacer(Modifier.size(4.dp))
                                                            Text(s.shareInviteCodeBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                        }
                                                    }
                                                }

                                                if (data.members.isNotEmpty()) {
                                                    Text(
                                                        text = "${s.liveAppMembersLabel} (${MoneyFormatter.formatNumber(data.members.size.toLong(), language)})",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                    FlowRow(
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                                    ) {
                                                        data.members.forEach { member ->
                                                            Surface(
                                                                shape = RoundedCornerShape(10.dp),
                                                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                                                            ) {
                                                                Row(
                                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                                    verticalAlignment = Alignment.CenterVertically,
                                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                                ) {
                                                                    Icon(
                                                                        Icons.Filled.Person,
                                                                        contentDescription = null,
                                                                        modifier = Modifier.size(13.dp),
                                                                        tint = MaterialTheme.colorScheme.primary
                                                                    )
                                                                    Text(
                                                                        text = member.displayName,
                                                                        style = MaterialTheme.typography.labelSmall,
                                                                        fontWeight = FontWeight.Medium
                                                                    )
                                                                }
                                                            }
                                                        }
                                                    }
                                                }

                                                if (data.isAdmin && data.joinRequests.isNotEmpty()) {
                                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                        Text(
                                                            text = s.joinRequestsTitle,
                                                            style = MaterialTheme.typography.labelMedium,
                                                            fontWeight = FontWeight.Bold,
                                                            color = MaterialTheme.colorScheme.primary
                                                        )
                                                        data.joinRequests.forEach { req ->
                                                            Surface(
                                                                shape = RoundedCornerShape(10.dp),
                                                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                                                modifier = Modifier.fillMaxWidth()
                                                            ) {
                                                                Row(
                                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                                    verticalAlignment = Alignment.CenterVertically,
                                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                                ) {
                                                                    Text(
                                                                        text = req.displayName,
                                                                        style = MaterialTheme.typography.bodySmall,
                                                                        fontWeight = FontWeight.SemiBold,
                                                                        modifier = Modifier.weight(1f)
                                                                    )
                                                                    Button(
                                                                        onClick = { viewModel.approveJoinRequest(data.family, req) },
                                                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                                                    ) {
                                                                        Text(s.approveBtn, style = MaterialTheme.typography.labelSmall)
                                                                    }
                                                                    TextButton(
                                                                        onClick = { viewModel.rejectJoinRequest(req.userId) },
                                                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                                                    ) {
                                                                        Text(s.rejectBtn, style = MaterialTheme.typography.labelSmall)
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }

                                                if (selectedGroup.visibility == VisibilityScope.PERSONAL.wire) {
                                                    Surface(
                                                        shape = RoundedCornerShape(10.dp),
                                                        color = AmberAccent.copy(alpha = 0.14f),
                                                        modifier = Modifier.fillMaxWidth()
                                                    ) {
                                                        Row(
                                                            modifier = Modifier.padding(10.dp),
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                        ) {
                                                            Text(
                                                                text = s.splitGroupPrivateInSharedHint,
                                                                style = MaterialTheme.typography.labelSmall,
                                                                modifier = Modifier.weight(1f)
                                                            )
                                                            Button(
                                                                onClick = { viewModel.makeSplitGroupShared(data.family, selectedGroup, groupEntries) },
                                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                                modifier = Modifier.testTag("split_make_group_shared_btn")
                                                            ) {
                                                                Icon(Icons.Filled.Public, contentDescription = null, modifier = Modifier.size(14.dp))
                                                                Spacer(Modifier.size(4.dp))
                                                                Text(s.makeGroupSharedBtn, style = MaterialTheme.typography.labelSmall)
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    OutlinedButton(
                                        onClick = {
                                            val summaryText = SplitCalculator.buildGroupShareSummary(
                                                groupName = selectedGroup.name,
                                                balances = balances,
                                                settlements = settlements,
                                                totalSpendMinor = totalMealSpendMinor,
                                                language = language,
                                                familyInviteCode = data.family.inviteCode
                                            )
                                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(Intent.EXTRA_TEXT, summaryText)
                                            }
                                            context.startActivity(Intent.createChooser(sendIntent, s.shareGroupBtn))
                                        },
                                        modifier = Modifier.fillMaxWidth().testTag("split_share_summary_btn")
                                    ) {
                                        Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.size(6.dp))
                                        Text(s.shareGroupBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                    }

                    // Net Balances per member
                    item {
                        Text(
                            s.netBalancesTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            balances.forEach { bal ->
                                val debtorSuggestion = settlements.firstOrNull {
                                    it.fromName.equals(bal.name, ignoreCase = true)
                                }
                                MemberBalanceCard(
                                    balance = bal,
                                    language = language,
                                    onSettleClick = if (bal.netMinor < 0L && debtorSuggestion != null) {
                                        { settlingSuggestion = debtorSuggestion }
                                    } else null
                                )
                            }
                        }
                    }

                    // Simplified Who Owes Whom
                    item {
                        WhoOwesWhomCard(
                            settlements = settlements,
                            language = language,
                            onSettleClick = { settlingSuggestion = it }
                        )
                    }

                    // History header
                    item {
                        Text(
                            s.splitHistoryTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (groupEntries.isEmpty()) {
                        item {
                            Text(
                                s.noSplitBillsHint,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        items(groupEntries, key = { it.id }) { entry ->
                            SplitEntryCard(
                                entry = entry,
                                totalGroupMembers = selectedGroup.participantNames.size,
                                language = language,
                                onEdit = {
                                    if (SplitEntryType.fromWire(entry.entryType) == SplitEntryType.EXPENSE) {
                                        editingExpense = entry
                                        showExpenseSheet = true
                                    }
                                },
                                onDelete = { pendingDeleteEntry = entry }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun SplitSettlementAmountDialog(
    suggestion: SplitSettlementSuggestion,
    onDismiss: () -> Unit,
    onProceedToConfirm: (amountMinor: Long, note: String) -> Unit
) {
    val s = LocalStrings.current
    var settleText by remember(suggestion) {
        mutableStateOf(MoneyFormatter.minorToEditableString(suggestion.amountMinor))
    }
    var settleNote by remember(suggestion) { mutableStateOf("") }
    val parsedMinor = MoneyFormatter.parseBdtToMinor(settleText) ?: 0L

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(s.paidByDebtorTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "${suggestion.fromName} ➔ ${suggestion.toName}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                OutlinedTextField(
                    value = settleText,
                    onValueChange = { settleText = it },
                    label = { Text(s.amountLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("split_settle_amount_input")
                )
                OutlinedTextField(
                    value = settleNote,
                    onValueChange = { settleNote = it.take(120) },
                    label = { Text(s.noteLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("split_settle_note_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (parsedMinor > 0L) {
                        onProceedToConfirm(parsedMinor, settleNote.trim())
                    }
                },
                enabled = parsedMinor > 0L,
                modifier = Modifier.testTag("split_settle_proceed_btn")
            ) { Text(s.markAsPaidBtn) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(s.cancelBtn) }
        }
    )
}

@Composable
internal fun SplitSettlementConfirmDialog(
    pending: PendingSettlementConfirmation,
    language: AppLanguage,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val s = LocalStrings.current
    val formattedAmount = MoneyFormatter.formatBdt(pending.amountMinor, language)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(s.settleConfirmTitle) },
        text = {
            Text(s.settleConfirmBody(pending.fromName, pending.toName, formattedAmount))
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                modifier = Modifier.testTag("split_settle_confirm_btn")
            ) { Text(s.confirmBtn) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(s.cancelBtn) }
        }
    )
}

@Composable
internal fun SplitDeleteConfirmDialog(
    entry: SplitExpense,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val s = LocalStrings.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${s.deleteSplitConfirmTitle} (${entry.title})") },
        text = { Text(s.deleteSplitConfirmMessage) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                modifier = Modifier.testTag("split_delete_confirm_btn")
            ) { Text(s.deleteBtn) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(s.cancelBtn) }
        }
    )
}

@Composable
internal fun WhoOwesWhomCard(
    settlements: List<SplitSettlementSuggestion>,
    language: AppLanguage,
    onSettleClick: (SplitSettlementSuggestion) -> Unit
) {
    val s = LocalStrings.current
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.Payments, contentDescription = null, tint = AmberAccent)
                Text(
                    s.whoOwesWhomTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            if (settlements.isEmpty()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = IncomeGreen, modifier = Modifier.size(20.dp))
                    Text(
                        s.allSettledLabel,
                        style = MaterialTheme.typography.bodyMedium,
                        color = IncomeGreen,
                        fontWeight = FontWeight.Medium
                    )
                }
            } else {
                settlements.forEach { sug ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(sug.fromName, fontWeight = FontWeight.SemiBold, color = ExpenseCoral)
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(sug.toName, fontWeight = FontWeight.SemiBold, color = IncomeGreen)
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    MoneyFormatter.formatBdt(sug.amountMinor, language),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                OutlinedButton(
                                    onClick = { onSettleClick(sug) },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier.testTag("split_mark_paid_${sug.fromName}")
                                ) {
                                    Text(s.markAsPaidBtn, style = MaterialTheme.typography.labelMedium, maxLines = 1)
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
internal fun MemberBalanceCard(
    balance: SplitMemberBalance,
    language: AppLanguage,
    onSettleClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val s = LocalStrings.current
    val netColor = when {
        balance.netMinor > 0L -> IncomeGreen
        balance.netMinor < 0L -> ExpenseCoral
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val statusLabel = when {
        balance.netMinor > 0L -> "${s.receivableShort} ${MoneyFormatter.formatBdt(balance.netMinor, language)}"
        balance.netMinor < 0L -> "${s.payableShort} ${MoneyFormatter.formatBdt(-balance.netMinor, language)}"
        else -> s.settledZeroShort
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier.widthIn(min = 136.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                balance.name,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                statusLabel,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = netColor
            )
            Text(
                "${s.paidShort}: ${MoneyFormatter.formatBdt(balance.paidMinor, language)} • ${s.shareShort}: ${MoneyFormatter.formatBdt(balance.shareMinor, language)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (onSettleClick != null) {
                TextButton(
                    onClick = onSettleClick,
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                    modifier = Modifier.height(28.dp)
                ) {
                    Text(
                        s.markAsPaidBtn,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SplitEntryCard(
    entry: SplitExpense,
    totalGroupMembers: Int,
    language: AppLanguage,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val s = LocalStrings.current
    val isSettlement = SplitEntryType.fromWire(entry.entryType) == SplitEntryType.SETTLEMENT
    val splitCount = entry.participantNames.size
    val modeLabel = if (SplitMode.fromWire(entry.splitMode) == SplitMode.EQUAL) {
        s.equalSplitLabel
    } else {
        s.customSplitLabel
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSettlement) {
                TransferBlue.copy(alpha = 0.08f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSettlement) 0.dp else 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !isSettlement, onClick = onEdit)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(entry.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(
                        "${MoneyFormatter.formatDateTime(entry.occurredAtMillis, language)} • ${s.paidShort}: ${SplitCalculator.formatPayersDisplay(entry, language)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        MoneyFormatter.formatBdt(entry.amountMinor, language),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isSettlement) TransferBlue else MaterialTheme.colorScheme.primary
                    )
                    IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                        Icon(
                            Icons.Filled.DeleteOutline,
                            contentDescription = s.deleteBtn,
                            tint = ExpenseCoral,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            if (!isSettlement) {
                Text(
                    "$modeLabel (${MoneyFormatter.formatNumber(splitCount.toLong(), language)}/${MoneyFormatter.formatNumber(totalGroupMembers.coerceAtLeast(splitCount).toLong(), language)})",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    entry.participantNames.forEachIndexed { idx, person ->
                        val share = entry.participantSharesMinor.getOrNull(idx) ?: 0L
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                        ) {
                            Text(
                                text = "$person: ${MoneyFormatter.formatBdt(share, language)}",
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }
            if (entry.note.isNotBlank()) {
                Text(
                    entry.note,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
internal fun EnableLiveInviteDialog(
    group: SplitGroup,
    sharedFamilies: List<Family>,
    pendingJoinFamilyName: String?,
    onDismiss: () -> Unit,
    onCreateSharedWithGroup: (workspaceName: String) -> Unit,
    onSwitchToExistingShared: (familyId: String) -> Unit,
    onSendJoinRequest: (String, (Boolean, String) -> Unit) -> Unit
) {
    val s = LocalStrings.current
    var modeCreate by remember { mutableStateOf(true) }
    var workspaceName by remember(group) { mutableStateOf(group.name) }
    var joinCodeInput by remember { mutableStateOf("") }
    var isSendingJoin by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.QrCode2, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(s.enableLiveInviteTitle)
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = modeCreate,
                        onClick = { modeCreate = true },
                        label = { Text(s.roleChoiceAdminTab, maxLines = 1) }
                    )
                    FilterChip(
                        selected = !modeCreate,
                        onClick = { modeCreate = false },
                        label = { Text(s.roleChoiceMemberTab, maxLines = 1) }
                    )
                }

                if (modeCreate) {
                    Text(
                        text = s.enableLiveInviteHint,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = workspaceName,
                        onValueChange = { workspaceName = it },
                        label = { Text(s.sharedWorkspaceNameLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("enable_live_workspace_name_input")
                    )
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = s.moveGroupBillsHint,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                    if (sharedFamilies.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = s.myFamiliesTitle,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                            sharedFamilies.forEach { fam ->
                                OutlinedButton(
                                    onClick = { onSwitchToExistingShared(fam.id) },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("${fam.name} (${fam.inviteCode})", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                } else {
                    Text(
                        text = s.joinAnotherFamilyHint,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (!pendingJoinFamilyName.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = IncomeGreen.copy(alpha = 0.14f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "${s.pendingRequestTitle}: $pendingJoinFamilyName",
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                    OutlinedTextField(
                        value = joinCodeInput,
                        onValueChange = { joinCodeInput = it.uppercase() },
                        label = { Text(s.inviteCodeLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("enable_live_join_code_input")
                    )
                }
            }
        },
        confirmButton = {
            if (modeCreate) {
                Button(
                    onClick = { onCreateSharedWithGroup(workspaceName.trim()) },
                    enabled = workspaceName.trim().isNotEmpty(),
                    modifier = Modifier.testTag("enable_live_create_confirm_btn")
                ) {
                    Text(s.confirmBtn)
                }
            } else {
                Button(
                    onClick = {
                        isSendingJoin = true
                        onSendJoinRequest(joinCodeInput) { ok, _ ->
                            isSendingJoin = false
                            if (ok) {
                                joinCodeInput = ""
                                onDismiss()
                            }
                        }
                    },
                    enabled = !isSendingJoin && joinCodeInput.trim().length >= 4,
                    modifier = Modifier.testTag("enable_live_join_confirm_btn")
                ) {
                    Text(s.sendJoinRequestBtn)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(s.cancelBtn) }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SplitGroupDialog(
    data: WorkspaceData,
    userDisplayName: String,
    existingGroup: SplitGroup?,
    allowLiveInviteToggle: Boolean = false,
    onDismiss: () -> Unit,
    onSave: (String, List<String>, VisibilityScope, Boolean) -> Unit
) {
    val s = LocalStrings.current
    var name by remember(existingGroup) { mutableStateOf(existingGroup?.name ?: "") }
    val defaultNames = remember(existingGroup, data.members, userDisplayName) {
        if (existingGroup != null) {
            existingGroup.participantNames.joinToString(", ")
        } else {
            val famNames = data.members.map { it.displayName }.distinct()
            if (famNames.size >= 2) famNames.joinToString(", ") else userDisplayName
        }
    }
    var participantsRaw by remember(existingGroup) { mutableStateOf(defaultNames) }
    var quickMemberName by remember { mutableStateOf("") }
    var visibility by remember(existingGroup) {
        mutableStateOf(VisibilityScope.fromWire(existingGroup?.visibility ?: VisibilityScope.SHARED.wire))
    }
    var createWithLiveCode by remember(existingGroup, data.isPersonalWorkspace) {
        mutableStateOf(false)
    }
    val parsedNames = remember(participantsRaw) {
        SplitCalculator.parseParticipantNames(participantsRaw)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existingGroup == null) s.createGroupBtn else s.editGroupBtn) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(s.groupNameLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("split_group_name_input")
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = quickMemberName,
                        onValueChange = { quickMemberName = it },
                        label = { Text(s.addParticipantQuickHint) },
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("split_group_quick_member_input")
                    )
                    Button(
                        onClick = {
                            val candidate = quickMemberName.trim()
                            if (candidate.isNotEmpty()) {
                                val updated = (parsedNames + candidate).distinct()
                                participantsRaw = updated.joinToString(", ")
                                quickMemberName = ""
                            }
                        },
                        enabled = quickMemberName.trim().isNotEmpty(),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                        modifier = Modifier.testTag("split_group_quick_add_btn")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = s.addParticipantQuickHint)
                    }
                }
                OutlinedTextField(
                    value = participantsRaw,
                    onValueChange = { participantsRaw = it },
                    label = { Text(s.participantsInputLabel) },
                    placeholder = { Text(s.participantsInputHint) },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth().testTag("split_group_members_input")
                )
                if (data.members.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        data.members.forEach { member ->
                            val included = parsedNames.any { it.equals(member.displayName, ignoreCase = true) }
                            FilterChip(
                                selected = included,
                                onClick = {
                                    val updated = if (included) {
                                        parsedNames.filterNot { it.equals(member.displayName, ignoreCase = true) }
                                    } else {
                                        (parsedNames + member.displayName).distinct()
                                    }
                                    participantsRaw = updated.joinToString(", ")
                                },
                                label = { Text("+ ${member.displayName}") }
                            )
                        }
                    }
                }
                if (allowLiveInviteToggle && existingGroup == null && data.isPersonalWorkspace) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = !createWithLiveCode,
                            onClick = { createWithLiveCode = false },
                            label = { Text(s.groupScopePrivateOption) }
                        )
                        FilterChip(
                            selected = createWithLiveCode,
                            onClick = { createWithLiveCode = true },
                            label = { Text(s.groupScopeLiveInviteOption) }
                        )
                    }
                } else if (!data.isPersonalWorkspace) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        VisibilityScope.entries.forEach { v ->
                            FilterChip(
                                selected = visibility == v,
                                onClick = { visibility = v },
                                label = { Text(s.visibilityText(v)) }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val effectiveNames = if (quickMemberName.trim().isNotEmpty()) {
                        (parsedNames + quickMemberName.trim()).distinct()
                    } else parsedNames
                    onSave(name, effectiveNames, visibility, createWithLiveCode)
                },
                enabled = name.trim().isNotEmpty() && (parsedNames.isNotEmpty() || quickMemberName.trim().isNotEmpty()),
                modifier = Modifier.testTag("split_group_save_btn")
            ) { Text(s.saveBtn) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(s.cancelBtn) }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun AddSplitExpenseSheet(
    data: WorkspaceData,
    group: SplitGroup,
    language: AppLanguage,
    userDisplayName: String,
    editingExpense: SplitExpense?,
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        amountMinor: Long,
        paidByName: String,
        payerNames: List<String>,
        payerAmountsMinor: List<Long>,
        participantNames: List<String>,
        participantSharesMinor: List<Long>,
        splitMode: SplitMode,
        note: String,
        visibility: VisibilityScope,
        alsoRecordAccountId: String?
    ) -> Unit
) {
    val s = LocalStrings.current
    val allMembers = remember(group, editingExpense) {
        val base = group.participantNames.toMutableList()
        editingExpense?.participantNames?.forEach { p ->
            if (base.none { it.equals(p, ignoreCase = true) }) base += p
        }
        editingExpense?.payerNames?.forEach { p ->
            if (p.isNotBlank() && base.none { it.equals(p, ignoreCase = true) }) base += p
        }
        editingExpense?.paidByName?.let { payer ->
            if (payer.isNotBlank() && !payer.contains(",") && base.none { it.equals(payer, ignoreCase = true) }) base += payer
        }
        base.toList()
    }

    var title by remember(editingExpense) { mutableStateOf(editingExpense?.title ?: "") }
    var amountText by remember(editingExpense) {
        mutableStateOf(
            if (editingExpense != null && editingExpense.amountMinor > 0L) {
                MoneyFormatter.minorToEditableString(editingExpense.amountMinor)
            } else ""
        )
    }
    var isMultiPayer by remember(editingExpense) {
        mutableStateOf((editingExpense?.payerNames?.size ?: 0) > 1)
    }
    var paidByName by remember(editingExpense, allMembers) {
        mutableStateOf(
            editingExpense?.payerNames?.firstOrNull()?.takeIf { it.isNotBlank() }
                ?: editingExpense?.paidByName?.takeIf { it.isNotBlank() && !it.contains(",") }
                ?: allMembers.firstOrNull { it.equals(userDisplayName, ignoreCase = true) }
                ?: allMembers.firstOrNull().orEmpty()
        )
    }
    var selectedPayers by remember(editingExpense, allMembers) {
        mutableStateOf(
            editingExpense?.payerNames?.takeIf { it.isNotEmpty() }
                ?: listOfNotNull(allMembers.firstOrNull { it.equals(userDisplayName, ignoreCase = true) } ?: allMembers.firstOrNull())
        )
    }
    val payerInputs = remember(editingExpense) {
        mutableStateMapOf<String, String>().apply {
            editingExpense?.payerNames?.forEachIndexed { idx, name ->
                val amt = editingExpense.payerAmountsMinor.getOrNull(idx) ?: 0L
                this[name] = MoneyFormatter.minorToEditableString(amt)
            }
        }
    }
    var selectedParticipants by remember(editingExpense, allMembers) {
        mutableStateOf(
            editingExpense?.participantNames?.takeIf { it.isNotEmpty() } ?: allMembers
        )
    }
    var splitMode by remember(editingExpense) {
        mutableStateOf(SplitMode.fromWire(editingExpense?.splitMode))
    }
    val customInputs = remember(editingExpense) {
        mutableStateMapOf<String, String>().apply {
            editingExpense?.participantNames?.forEachIndexed { idx, name ->
                val share = editingExpense.participantSharesMinor.getOrNull(idx) ?: 0L
                this[name] = MoneyFormatter.minorToEditableString(share)
            }
        }
    }
    var note by remember(editingExpense) { mutableStateOf(editingExpense?.note ?: "") }
    var visibility by remember(editingExpense, group) {
        mutableStateOf(VisibilityScope.fromWire(editingExpense?.visibility ?: group.visibility))
    }
    var alsoRecordInAccount by remember { mutableStateOf(false) }
    val activeAccounts = remember(data.accounts) { data.accounts.filter { it.account.active } }
    var selectedAccountId by remember(activeAccounts) {
        mutableStateOf(activeAccounts.firstOrNull()?.account?.id.orEmpty())
    }

    val totalAmountMinor = MoneyFormatter.parseBdtToMinor(amountText) ?: 0L
    val orderedPayers = allMembers.filter { m -> selectedPayers.any { it.equals(m, ignoreCase = true) } }
    val payerAmounts = orderedPayers.map { name ->
        MoneyFormatter.parseBdtToMinor(payerInputs[name].orEmpty()) ?: 0L
    }
    val payerSumMinor = payerAmounts.sum()
    val payerDiffMinor = totalAmountMinor - payerSumMinor
    val payersValid = if (!isMultiPayer) {
        paidByName.isNotBlank()
    } else {
        orderedPayers.isNotEmpty() && payerAmounts.all { it >= 0L } && payerSumMinor == totalAmountMinor
    }

    val orderedSelected = allMembers.filter { m -> selectedParticipants.any { it.equals(m, ignoreCase = true) } }
    val equalShares = remember(totalAmountMinor, orderedSelected) {
        SplitCalculator.computeEqualShares(totalAmountMinor, orderedSelected.size)
    }
    val customShares = orderedSelected.map { name ->
        MoneyFormatter.parseBdtToMinor(customInputs[name].orEmpty()) ?: 0L
    }
    val customSumMinor = customShares.sum()
    val customDiffMinor = totalAmountMinor - customSumMinor

    val effectiveShares = if (splitMode == SplitMode.EQUAL) equalShares else customShares
    val canSave = title.trim().isNotEmpty() &&
        totalAmountMinor > 0L &&
        payersValid &&
        orderedSelected.isNotEmpty() &&
        effectiveShares.size == orderedSelected.size &&
        effectiveShares.sum() == totalAmountMinor

    val mealPresets = if (language == AppLanguage.BN) {
        listOf("দুপুরের খাবার", "রাতের খাবার", "সকালের নাস্তা", "চা ও নাস্তা", "বাজার")
    } else {
        listOf("Lunch", "Dinner", "Breakfast", "Snacks & Tea", "Groceries")
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                s.addSplitBillBtn,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            // Quick presets
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                mealPresets.forEach { preset ->
                    FilterChip(
                        selected = title == preset,
                        onClick = { title = preset },
                        label = { Text(preset) }
                    )
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text(s.billTitleLabel) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("split_bill_title_input")
            )

            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it },
                label = { Text(s.amountLabel) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("split_bill_amount_input")
            )

            // Who Paid (Single vs Multiple Payers)
            Text(s.whoPaidLabel, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !isMultiPayer,
                    onClick = { isMultiPayer = false },
                    label = { Text(s.singlePayerLabel) }
                )
                FilterChip(
                    selected = isMultiPayer,
                    onClick = {
                        if (!isMultiPayer && selectedPayers.isEmpty() && paidByName.isNotBlank()) {
                            selectedPayers = listOf(paidByName)
                        }
                        if (selectedPayers.size == 1 && totalAmountMinor > 0L && payerInputs[selectedPayers.first()].isNullOrBlank()) {
                            payerInputs[selectedPayers.first()] = MoneyFormatter.minorToEditableString(totalAmountMinor)
                        }
                        isMultiPayer = true
                    },
                    label = { Text(s.multiPayerLabel) },
                    modifier = Modifier.testTag("split_multi_payer_chip")
                )
            }
            if (!isMultiPayer) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    allMembers.forEach { person ->
                        FilterChip(
                            selected = paidByName.equals(person, ignoreCase = true),
                            onClick = { paidByName = person },
                            label = { Text(person) }
                        )
                    }
                }
            } else {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    allMembers.forEach { person ->
                        val isChecked = orderedPayers.any { it.equals(person, ignoreCase = true) }
                        FilterChip(
                            selected = isChecked,
                            onClick = {
                                selectedPayers = if (isChecked) {
                                    orderedPayers.filterNot { it.equals(person, ignoreCase = true) }
                                } else {
                                    orderedPayers + person
                                }
                            },
                            leadingIcon = if (isChecked) {
                                { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            } else null,
                            label = { Text(person) }
                        )
                    }
                }
                orderedPayers.forEach { person ->
                    OutlinedTextField(
                        value = payerInputs[person].orEmpty(),
                        onValueChange = { payerInputs[person] = it },
                        label = { Text("$person — ${s.paidShort} (৳)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (totalAmountMinor > 0L && orderedPayers.isNotEmpty()) {
                    val payerDiffColor = if (payerDiffMinor == 0L) IncomeGreen else ExpenseCoral
                    Text(
                        text = "${s.payerRemainderLabel}: ${MoneyFormatter.formatBdt(payerDiffMinor, language)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = payerDiffColor,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Who Ate / Participated + Select All / Select Fewer
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(s.whoAteLabel, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TextButton(
                        onClick = { selectedParticipants = allMembers },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier.testTag("split_select_all_btn")
                    ) {
                        Text("${s.selectAllLabel} (${MoneyFormatter.formatNumber(allMembers.size.toLong(), language)})")
                    }
                    TextButton(
                        onClick = { selectedParticipants = emptyList() },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier.testTag("split_select_fewer_btn")
                    ) {
                        Text(s.clearSelectionLabel)
                    }
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                allMembers.forEach { person ->
                    val isChecked = orderedSelected.any { it.equals(person, ignoreCase = true) }
                    FilterChip(
                        selected = isChecked,
                        onClick = {
                            selectedParticipants = if (isChecked) {
                                orderedSelected.filterNot { it.equals(person, ignoreCase = true) }
                            } else {
                                orderedSelected + person
                            }
                        },
                        leadingIcon = if (isChecked) {
                            { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        } else null,
                        label = { Text(person) }
                    )
                }
            }

            // Equal vs Custom split mode
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = splitMode == SplitMode.EQUAL,
                    onClick = { splitMode = SplitMode.EQUAL },
                    label = { Text(s.equalSplitLabel) }
                )
                FilterChip(
                    selected = splitMode == SplitMode.CUSTOM,
                    onClick = {
                        if (splitMode != SplitMode.CUSTOM && totalAmountMinor > 0L && orderedSelected.isNotEmpty()) {
                            val prefill = SplitCalculator.computeEqualShares(totalAmountMinor, orderedSelected.size)
                            orderedSelected.forEachIndexed { idx, name ->
                                if (customInputs[name].isNullOrBlank()) {
                                    customInputs[name] = MoneyFormatter.minorToEditableString(prefill[idx])
                                }
                            }
                        }
                        splitMode = SplitMode.CUSTOM
                    },
                    label = { Text(s.customSplitLabel) }
                )
            }

            if (splitMode == SplitMode.EQUAL && totalAmountMinor > 0L && orderedSelected.isNotEmpty()) {
                val perPerson = equalShares.firstOrNull() ?: 0L
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "${MoneyFormatter.formatNumber(orderedSelected.size.toLong(), language)}/${MoneyFormatter.formatNumber(allMembers.size.toLong(), language)} • ${s.perPersonShareLabel}: ${MoneyFormatter.formatBdt(perPerson, language)}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            } else if (splitMode == SplitMode.CUSTOM && orderedSelected.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    orderedSelected.forEach { person ->
                        OutlinedTextField(
                            value = customInputs[person].orEmpty(),
                            onValueChange = { customInputs[person] = it },
                            label = { Text("$person (৳)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (totalAmountMinor > 0L) {
                        val diffColor = if (customDiffMinor == 0L) IncomeGreen else ExpenseCoral
                        Text(
                            text = "${s.customRemainderLabel}: ${MoneyFormatter.formatBdt(customDiffMinor, language)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = diffColor,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text(s.noteLabel) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Optional personal/account sync for new bills
            if (editingExpense == null && activeAccounts.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        s.recordInMyAccountLabel,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = alsoRecordInAccount,
                        onCheckedChange = { alsoRecordInAccount = it }
                    )
                }
                if (alsoRecordInAccount) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        activeAccounts.forEach { acc ->
                            FilterChip(
                                selected = selectedAccountId == acc.account.id,
                                onClick = { selectedAccountId = acc.account.id },
                                label = { Text(acc.account.name) }
                            )
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                VisibilityScope.entries.forEach { v ->
                    FilterChip(
                        selected = visibility == v,
                        onClick = { visibility = v },
                        label = { Text(s.visibilityText(v)) }
                    )
                }
            }

            Button(
                onClick = {
                    val outPayers = if (isMultiPayer) orderedPayers else listOf(paidByName)
                    val outPayerAmts = if (isMultiPayer) payerAmounts else listOf(totalAmountMinor)
                    val outPaidBy = if (isMultiPayer) orderedPayers.joinToString(", ") else paidByName
                    onSave(
                        title.trim(),
                        totalAmountMinor,
                        outPaidBy,
                        outPayers,
                        outPayerAmts,
                        orderedSelected,
                        effectiveShares,
                        splitMode,
                        note.trim(),
                        visibility,
                        if (alsoRecordInAccount) selectedAccountId else null
                    )
                },
                enabled = canSave,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("split_bill_save_btn")
            ) {
                Text(s.saveBtn, fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}
