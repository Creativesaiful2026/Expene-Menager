package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.AppLanguage
import com.example.core.CategoryDefaults
import com.example.core.LocalStrings
import com.example.core.MoneyFormatter
import com.example.data.model.Account
import com.example.data.model.Category
import com.example.data.model.DashboardScopeFilter
import com.example.data.model.DatePeriodFilter
import com.example.data.model.SyncState
import com.example.data.model.TransactionRecord
import com.example.data.model.TransactionType
import com.example.data.model.VisibilityScope
import com.example.ui.theme.ExpenseCoral
import com.example.ui.theme.IncomeGreen
import com.example.ui.theme.TransferBlue
import com.example.ui.theme.WarningAmber
import com.example.ui.viewmodel.CategoryBreakdownItem

@Composable
fun SyncStatusPill(
    syncState: SyncState,
    modifier: Modifier = Modifier
) {
    val s = LocalStrings.current
    val (bg, fg, icon) = when (syncState) {
        SyncState.SYNCED -> Triple(
            IncomeGreen.copy(alpha = 0.14f),
            IncomeGreen,
            Icons.Filled.CloudDone
        )
        SyncState.PENDING -> Triple(
            WarningAmber.copy(alpha = 0.16f),
            WarningAmber,
            Icons.Filled.CloudSync
        )
        SyncState.OFFLINE -> Triple(
            MaterialTheme.colorScheme.surfaceVariant,
            MaterialTheme.colorScheme.onSurfaceVariant,
            Icons.Filled.CloudOff
        )
        SyncState.ERROR -> Triple(
            ExpenseCoral.copy(alpha = 0.15f),
            ExpenseCoral,
            Icons.Filled.ErrorOutline
        )
    }
    Surface(
        modifier = modifier.testTag("sync_status_pill"),
        color = bg,
        shape = RoundedCornerShape(50)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = s.syncText(syncState),
                tint = fg,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = s.syncText(syncState),
                style = MaterialTheme.typography.labelSmall,
                color = fg,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun OfflineBanner(visible: Boolean) {
    val s = LocalStrings.current
    AnimatedVisibility(visible = visible) {
        Surface(
            color = WarningAmber.copy(alpha = 0.16f),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("offline_banner")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.CloudOff,
                    contentDescription = s.syncOffline,
                    tint = WarningAmber,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = s.offlineBanner,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ScopeFilterRow(
    selected: DashboardScopeFilter,
    onSelect: (DashboardScopeFilter) -> Unit,
    modifier: Modifier = Modifier,
    showSharedChip: Boolean = true,
    showGroupSplitChip: Boolean = false,
    groupSplitSelected: Boolean = false,
    onSelectGroupSplit: (() -> Unit)? = null
) {
    val s = LocalStrings.current
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        FilterChip(
            selected = !groupSplitSelected && selected == DashboardScopeFilter.ALL,
            onClick = { onSelect(DashboardScopeFilter.ALL) },
            label = { Text(s.filterAll, maxLines = 1, softWrap = false) },
            modifier = Modifier.testTag("scope_chip_all")
        )
        FilterChip(
            selected = !groupSplitSelected && selected == DashboardScopeFilter.PERSONAL,
            onClick = { onSelect(DashboardScopeFilter.PERSONAL) },
            leadingIcon = {
                Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
            },
            label = { Text(s.filterPersonal, maxLines = 1, softWrap = false) },
            modifier = Modifier.testTag("scope_chip_personal")
        )
        if (showSharedChip) {
            FilterChip(
                selected = !groupSplitSelected && selected == DashboardScopeFilter.SHARED,
                onClick = { onSelect(DashboardScopeFilter.SHARED) },
                leadingIcon = {
                    Icon(Icons.Filled.Group, contentDescription = null, modifier = Modifier.size(16.dp))
                },
                label = { Text(s.filterShared, maxLines = 1, softWrap = false) },
                modifier = Modifier.testTag("scope_chip_shared")
            )
        }
        if (showGroupSplitChip && onSelectGroupSplit != null) {
            FilterChip(
                selected = groupSplitSelected,
                onClick = onSelectGroupSplit,
                leadingIcon = {
                    Icon(Icons.Filled.Restaurant, contentDescription = null, modifier = Modifier.size(16.dp))
                },
                label = { Text(s.homeGroupTabLabel, maxLines = 1, softWrap = false) },
                modifier = Modifier.testTag("scope_chip_group_split")
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PeriodFilterRow(
    selected: DatePeriodFilter,
    onSelect: (DatePeriodFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalStrings.current
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        DatePeriodFilter.entries.forEach { period ->
            FilterChip(
                selected = selected == period,
                onClick = { onSelect(period) },
                label = { Text(s.periodText(period), maxLines = 1, softWrap = false) },
                modifier = Modifier.testTag("period_chip_${period.name.lowercase()}")
            )
        }
    }
}

@Composable
fun TransactionItemCard(
    tx: TransactionRecord,
    language: AppLanguage,
    categoryMap: Map<String, Category>,
    accountMap: Map<String, Account>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalStrings.current
    val txType = TransactionType.fromWire(tx.type)
    val vis = VisibilityScope.fromWire(tx.visibility)
    val cat = categoryMap[tx.categoryId]
    val acc = accountMap[tx.accountId]
    val toAcc = tx.toAccountId?.let { accountMap[it] }

    val (accentColor, typeIcon, amountPrefix) = when (txType) {
        TransactionType.INCOME -> Triple(IncomeGreen, Icons.Filled.ArrowDownward, "+")
        TransactionType.EXPENSE -> Triple(ExpenseCoral, Icons.Filled.ArrowUpward, "-")
        TransactionType.TRANSFER -> Triple(TransferBlue, Icons.AutoMirrored.Filled.CompareArrows, "⇄")
    }

    val catTitle = if (txType == TransactionType.TRANSFER) {
        "${acc?.name ?: tx.accountId} → ${toAcc?.name ?: tx.toAccountId.orEmpty()}"
    } else {
        s.categoryNameByKey(tx.categoryId, cat?.name ?: tx.categoryId)
    }

    val iconKey = if (txType == TransactionType.TRANSFER) "transfer" else (cat?.iconKey ?: "category")
    val badgeColor = if (txType == TransactionType.TRANSFER) TransferBlue else {
        CategoryDefaults.parseColorSafe(cat?.colorHex ?: "#0B6E4F", accentColor)
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("tx_card_${tx.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(badgeColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = CategoryDefaults.iconForKey(iconKey),
                    contentDescription = catTitle,
                    tint = badgeColor,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = catTitle,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = buildString {
                            if (txType != TransactionType.TRANSFER) {
                                append(acc?.name ?: tx.accountId)
                                append(" • ")
                            }
                            append(MoneyFormatter.formatDateTime(tx.occurredAtMillis, language))
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Surface(
                        color = if (vis == VisibilityScope.PERSONAL)
                            MaterialTheme.colorScheme.surfaceVariant
                        else
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = if (vis == VisibilityScope.PERSONAL) Icons.Filled.Lock else Icons.Filled.Group,
                                contentDescription = s.visibilityText(vis),
                                modifier = Modifier.size(11.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = s.visibilityText(vis),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                if (tx.note.isNotBlank() || tx.referenceNumber.isNotBlank()) {
                    val maskedRef = MoneyFormatter.maskSensitiveNumber(tx.referenceNumber)
                    val subLine = listOfNotNull(
                        tx.note.takeIf { it.isNotBlank() },
                        maskedRef.takeIf { it.isNotBlank() }
                    ).joinToString(" • ")
                    Text(
                        text = subLine,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }

            Spacer(Modifier.width(8.dp))

            Column(horizontalAlignment = Alignment.End) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = typeIcon,
                        contentDescription = s.transactionTypeText(txType),
                        tint = accentColor,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "$amountPrefix${MoneyFormatter.formatBdt(tx.amountMinor, language)}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = accentColor
                    )
                }
                Text(
                    text = s.transactionTypeText(txType),
                    style = MaterialTheme.typography.labelSmall,
                    color = accentColor.copy(alpha = 0.85f)
                )
            }
        }
    }
}

@Composable
fun CategoryDonutChart(
    items: List<CategoryBreakdownItem>,
    totalLabel: String,
    totalAmountFormatted: String,
    modifier: Modifier = Modifier
) {
    if (items.isEmpty()) return
    val total = items.sumOf { it.amountMinor }.coerceAtLeast(1L)

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier.size(140.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(136.dp)) {
                val strokeWidth = 22.dp.toPx()
                val diameter = size.minDimension - strokeWidth
                val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)
                val arcSize = Size(diameter, diameter)
                var startAngle = -90f
                for (item in items) {
                    val sweep = (item.amountMinor.toFloat() / total.toFloat()) * 360f
                    val color = CategoryDefaults.parseColorSafe(item.colorHex)
                    drawArc(
                        color = color,
                        startAngle = startAngle,
                        sweepAngle = (sweep - 2f).coerceAtLeast(2f),
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                    startAngle += sweep
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = totalLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = totalAmountFormatted,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items.take(5).forEach { item ->
                val color = CategoryDefaults.parseColorSafe(item.colorHex)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(color)
                    )
                    Text(
                        text = item.categoryName,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "${item.sharePercent}%",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
