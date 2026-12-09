package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.AppLanguage
import com.example.core.CategoryDefaults
import com.example.core.LocalStrings
import com.example.core.MoneyFormatter
import com.example.data.model.TransactionRecord
import com.example.data.model.TransactionType
import com.example.data.model.VisibilityScope
import com.example.ui.viewmodel.WorkspaceData

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddTransactionSheet(
    data: WorkspaceData,
    language: AppLanguage,
    initialType: TransactionType,
    editingTx: TransactionRecord?,
    onDismiss: () -> Unit,
    onSave: (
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
        referenceNumber: String
    ) -> Unit
) {
    val s = LocalStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val activeAccounts = remember(data.accounts) { data.accounts.filter { it.account.active } }

    var txType by remember {
        mutableStateOf(editingTx?.let { TransactionType.fromWire(it.type) } ?: initialType)
    }
    var amountText by remember {
        mutableStateOf(editingTx?.let { MoneyFormatter.minorToEditableString(it.amountMinor) } ?: "")
    }
    var selectedAccountId by remember {
        mutableStateOf(editingTx?.accountId ?: activeAccounts.firstOrNull()?.account?.id.orEmpty())
    }
    var selectedToAccountId by remember {
        mutableStateOf(
            editingTx?.toAccountId
                ?: activeAccounts.getOrNull(1)?.account?.id
                ?: activeAccounts.firstOrNull()?.account?.id.orEmpty()
        )
    }
    var selectedCategoryKey by remember {
        mutableStateOf(
            editingTx?.categoryId ?: if (txType == TransactionType.INCOME) "salary" else "food"
        )
    }
    var visibility by remember {
        mutableStateOf(editingTx?.let { VisibilityScope.fromWire(it.visibility) } ?: VisibilityScope.PERSONAL)
    }
    var occurredAtMillis by remember {
        mutableLongStateOf(editingTx?.occurredAtMillis ?: System.currentTimeMillis())
    }
    var paymentMethod by remember { mutableStateOf(editingTx?.paymentMethod ?: "") }
    var referenceNumber by remember { mutableStateOf(editingTx?.referenceNumber ?: "") }
    var note by remember { mutableStateOf(editingTx?.note ?: "") }
    var showDatePicker by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val availableCategories = remember(data.categories, txType) {
        val catType = if (txType == TransactionType.INCOME) "income" else "expense"
        data.categories.filter { it.active && it.categoryType == catType }
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = occurredAtMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { picked ->
                        occurredAtMillis = picked
                    }
                    showDatePicker = false
                }) { Text(s.confirmBtn) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text(s.cancelBtn) }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = if (editingTx != null) s.editTransaction else s.transactionTypeText(txType),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            // Type Switcher
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                TransactionType.entries.forEachIndexed { idx, type ->
                    SegmentedButton(
                        selected = txType == type,
                        onClick = {
                            txType = type
                            if (type == TransactionType.INCOME && availableCategories.none { it.key == selectedCategoryKey }) {
                                selectedCategoryKey = "salary"
                            } else if (type == TransactionType.EXPENSE && availableCategories.none { it.key == selectedCategoryKey }) {
                                selectedCategoryKey = "food"
                            }
                        },
                        shape = SegmentedButtonDefaults.itemShape(index = idx, count = TransactionType.entries.size),
                        modifier = Modifier.testTag("sheet_type_${type.wire}")
                    ) {
                        Text(s.transactionTypeText(type), maxLines = 1)
                    }
                }
            }

            // Amount Input
            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it; validationError = null },
                label = { Text(s.amountLabel) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                textStyle = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tx_amount_input")
            )

            // Account Picker
            Text(
                text = if (txType == TransactionType.TRANSFER) s.fromAccountLabel else s.accountLabel,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                activeAccounts.forEach { accBal ->
                    FilterChip(
                        selected = selectedAccountId == accBal.account.id,
                        onClick = { selectedAccountId = accBal.account.id },
                        label = { Text(accBal.account.name) },
                        modifier = Modifier.testTag("tx_account_${accBal.account.id}")
                    )
                }
            }

            if (txType == TransactionType.TRANSFER) {
                Text(
                    text = s.toAccountLabel,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    activeAccounts.forEach { accBal ->
                        FilterChip(
                            selected = selectedToAccountId == accBal.account.id,
                            onClick = { selectedToAccountId = accBal.account.id },
                            label = { Text(accBal.account.name) },
                            modifier = Modifier.testTag("tx_to_account_${accBal.account.id}")
                        )
                    }
                }
            } else {
                // Category Grid
                Text(
                    text = s.categoryLabel,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    availableCategories.forEach { cat ->
                        val isSelected = selectedCategoryKey == cat.key
                        val catColor = CategoryDefaults.parseColorSafe(cat.colorHex)
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isSelected) catColor.copy(alpha = 0.18f)
                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                )
                                .border(
                                    width = if (isSelected) 1.5.dp else 0.dp,
                                    color = if (isSelected) catColor else MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { selectedCategoryKey = cat.key }
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                                .testTag("tx_cat_${cat.key}"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = CategoryDefaults.iconForKey(cat.iconKey),
                                contentDescription = null,
                                tint = catColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = s.categoryNameByKey(cat.key, cat.name),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }

            // Visibility Toggle (only shown when inside a shared family workspace)
            if (data.isPersonalWorkspace) {
                Text(
                    text = s.personalOnlyVisibilityHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Text(
                    text = s.visibilityLabel,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FilterChip(
                        selected = visibility == VisibilityScope.PERSONAL,
                        onClick = { visibility = VisibilityScope.PERSONAL },
                        leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text(s.filterPersonal) },
                        modifier = Modifier.testTag("tx_vis_personal")
                    )
                    FilterChip(
                        selected = visibility == VisibilityScope.SHARED,
                        onClick = { visibility = VisibilityScope.SHARED },
                        leadingIcon = { Icon(Icons.Filled.Group, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text(s.filterShared) },
                        modifier = Modifier.testTag("tx_vis_shared")
                    )
                }
            }

            // Date & Note
            OutlinedButton(
                onClick = { showDatePicker = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tx_date_button")
            ) {
                Icon(Icons.Filled.CalendarToday, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(8.dp))
                Text("${s.dateLabel}: ${MoneyFormatter.formatDate(occurredAtMillis, language)}")
            }

            OutlinedTextField(
                value = referenceNumber,
                onValueChange = { referenceNumber = it },
                label = { Text(s.digitalRefNumberLabel) },
                supportingText = { Text(s.digitalNumberHint, style = MaterialTheme.typography.labelSmall) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tx_ref_number_input")
            )

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text(s.noteLabel) },
                singleLine = false,
                maxLines = 2,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tx_note_input")
            )

            if (validationError != null) {
                Text(
                    text = validationError ?: "",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                ) { Text(s.cancelBtn) }

                Button(
                    onClick = {
                        val minor = MoneyFormatter.parseBdtToMinor(amountText)
                        if (minor == null || minor <= 0L) {
                            validationError = "${s.amountLabel} > 0"
                            return@Button
                        }
                        if (selectedAccountId.isBlank()) {
                            validationError = s.accountLabel
                            return@Button
                        }
                        if (txType == TransactionType.TRANSFER && selectedToAccountId == selectedAccountId) {
                            validationError = "${s.fromAccountLabel} != ${s.toAccountLabel}"
                            return@Button
                        }
                        onSave(
                            editingTx?.id,
                            txType,
                            minor,
                            if (txType == TransactionType.TRANSFER) "transfer" else selectedCategoryKey,
                            selectedAccountId,
                            if (txType == TransactionType.TRANSFER) selectedToAccountId else null,
                            paymentMethod,
                            occurredAtMillis,
                            note,
                            visibility,
                            referenceNumber.trim()
                        )
                    },
                    modifier = Modifier
                        .weight(1.5f)
                        .height(50.dp)
                        .testTag("tx_save_button")
                ) {
                    Text(s.saveBtn, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
