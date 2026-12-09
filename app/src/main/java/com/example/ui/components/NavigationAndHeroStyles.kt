package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.MainTab
import com.example.core.AppLanguage
import com.example.core.LocalStrings
import com.example.core.MoneyFormatter
import com.example.ui.theme.BottomNavStyle
import com.example.ui.theme.ExpenseCoral
import com.example.ui.theme.HeroCardStyle
import com.example.ui.theme.IncomeGreen

data class NavTabSpec(
    val tab: MainTab,
    val label: String,
    val filledIcon: ImageVector,
    val outlinedIcon: ImageVector
)

@Composable
fun StyledHeroBalanceCard(
    style: HeroCardStyle,
    language: AppLanguage,
    totalBalanceMinor: Long,
    todayIncomeMinor: Long,
    todayExpenseMinor: Long,
    periodLabel: String,
    periodIncomeMinor: Long,
    periodExpenseMinor: Long,
    workspaceBadge: String,
    modifier: Modifier = Modifier
) {
    val s = LocalStrings.current
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val tertiary = MaterialTheme.colorScheme.tertiary
    val isDark = isSystemInDarkTheme()

    when (style) {
        HeroCardStyle.MINIMAL_LEDGER -> {
            Card(
                modifier = modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .width(6.dp)
                            .height(225.dp)
                            .background(Brush.verticalGradient(listOf(primary, secondary)))
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        HeroHeaderRow(
                            totalBalanceLabel = s.totalBalance,
                            balanceFormatted = MoneyFormatter.formatBdt(totalBalanceMinor, language),
                            workspaceBadge = workspaceBadge,
                            titleColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            balanceColor = MaterialTheme.colorScheme.onSurface,
                            badgeBg = primary.copy(alpha = 0.12f),
                            badgeFg = primary,
                            badgeBorder = primary.copy(alpha = 0.25f)
                        )
                        HeroTodayStrip(
                            todayLabel = s.todayLabel,
                            todayIncomeFormatted = "+${MoneyFormatter.formatBdt(todayIncomeMinor, language)}",
                            todayExpenseFormatted = "-${MoneyFormatter.formatBdt(todayExpenseMinor, language)}",
                            bgColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            borderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                            dotColor = primary,
                            labelColor = MaterialTheme.colorScheme.onSurface,
                            incomeColor = IncomeGreen,
                            expenseColor = ExpenseCoral
                        )
                        HeroKpiRow(
                            incomeTitle = "$periodLabel ${s.incomeLabel}",
                            incomeFormatted = MoneyFormatter.formatBdt(periodIncomeMinor, language),
                            expenseTitle = "$periodLabel ${s.expenseLabel}",
                            expenseFormatted = MoneyFormatter.formatBdt(periodExpenseMinor, language),
                            cardBg = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            borderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                            titleColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            valueColor = MaterialTheme.colorScheme.onSurface,
                            incomeAccent = IncomeGreen,
                            expenseAccent = ExpenseCoral
                        )
                    }
                }
            }
        }

        HeroCardStyle.SPLIT_DUOTONE -> {
            Card(
                modifier = modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.24f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.linearGradient(listOf(primary, secondary)))
                            .drawBehind {
                                drawCircle(
                                    color = Color.White.copy(alpha = 0.14f),
                                    radius = size.width * 0.25f,
                                    center = Offset(size.width * 0.94f, size.height * 0.15f)
                                )
                            }
                            .padding(horizontal = 20.dp, vertical = 18.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            HeroHeaderRow(
                                totalBalanceLabel = s.totalBalance,
                                balanceFormatted = MoneyFormatter.formatBdt(totalBalanceMinor, language),
                                workspaceBadge = workspaceBadge,
                                titleColor = Color.White.copy(alpha = 0.85f),
                                balanceColor = Color.White,
                                badgeBg = Color.White.copy(alpha = 0.20f),
                                badgeFg = Color.White,
                                badgeBorder = Color.White.copy(alpha = 0.30f)
                            )
                            HeroTodayStrip(
                                todayLabel = s.todayLabel,
                                todayIncomeFormatted = "+${MoneyFormatter.formatBdt(todayIncomeMinor, language)}",
                                todayExpenseFormatted = "-${MoneyFormatter.formatBdt(todayExpenseMinor, language)}",
                                bgColor = Color.Black.copy(alpha = 0.18f),
                                borderColor = Color.White.copy(alpha = 0.18f),
                                dotColor = Color(0xFFA7F3D0),
                                labelColor = Color.White,
                                incomeColor = Color(0xFFA7F3D0),
                                expenseColor = Color(0xFFFECACA)
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                if (isDark) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                else MaterialTheme.colorScheme.surface
                            )
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        HeroKpiRow(
                            incomeTitle = "$periodLabel ${s.incomeLabel}",
                            incomeFormatted = MoneyFormatter.formatBdt(periodIncomeMinor, language),
                            expenseTitle = "$periodLabel ${s.expenseLabel}",
                            expenseFormatted = MoneyFormatter.formatBdt(periodExpenseMinor, language),
                            cardBg = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.52f),
                            borderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.18f),
                            titleColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            valueColor = MaterialTheme.colorScheme.onSurface,
                            incomeAccent = IncomeGreen,
                            expenseAccent = ExpenseCoral
                        )
                    }
                }
            }
        }

        else -> {
            val (bgBrush, borderStroke, dotAccent, incomeTextColor, expenseTextColor, titleTint, balanceTint) = when (style) {
                HeroCardStyle.MIDNIGHT_GLASS -> HeroPaletteConfig(
                    bgBrush = Brush.linearGradient(
                        listOf(Color(0xFF0F172A), Color(0xFF1E293B), Color(0xFF111827))
                    ),
                    border = BorderStroke(1.dp, primary.copy(alpha = 0.38f)),
                    dotAccent = primary,
                    incomeColor = Color(0xFF6EE7B7),
                    expenseColor = Color(0xFFFDA4AF),
                    titleColor = Color(0xFFCBD5E1),
                    balanceColor = Color.White
                )
                HeroCardStyle.AURORA_MESH -> HeroPaletteConfig(
                    bgBrush = Brush.linearGradient(
                        listOf(
                            lerp(primary, Color(0xFF1E1B4B), 0.35f),
                            lerp(tertiary, secondary, 0.45f),
                            lerp(secondary, Color(0xFF0F172A), 0.30f)
                        )
                    ),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                    dotAccent = Color(0xFFFDE68A),
                    incomeColor = Color(0xFFA7F3D0),
                    expenseColor = Color(0xFFFECDD3),
                    titleColor = Color.White.copy(alpha = 0.88f),
                    balanceColor = Color.White
                )
                HeroCardStyle.ROYAL_GOLD -> HeroPaletteConfig(
                    bgBrush = Brush.linearGradient(
                        listOf(Color(0xFF1A1512), Color(0xFF2B2118), Color(0xFF17120E))
                    ),
                    border = BorderStroke(1.2.dp, Color(0xFFE2B957).copy(alpha = 0.58f)),
                    dotAccent = Color(0xFFF5D06F),
                    incomeColor = Color(0xFF86EFAC),
                    expenseColor = Color(0xFFFCA5A5),
                    titleColor = Color(0xFFE7D3A3),
                    balanceColor = Color(0xFFFFF7E0)
                )
                else -> HeroPaletteConfig(
                    bgBrush = Brush.linearGradient(listOf(primary, secondary, primary.copy(alpha = 0.92f))),
                    border = null,
                    dotAccent = Color(0xFFA7F3D0),
                    incomeColor = Color(0xFFA7F3D0),
                    expenseColor = Color(0xFFFECACA),
                    titleColor = Color.White.copy(alpha = 0.86f),
                    balanceColor = Color.White
                )
            }

            Card(
                modifier = modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                border = borderStroke,
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(bgBrush)
                        .drawBehind {
                            when (style) {
                                HeroCardStyle.MIDNIGHT_GLASS -> {
                                    if (size.minDimension > 1f) {
                                        drawCircle(
                                            brush = Brush.radialGradient(
                                                colors = listOf(primary.copy(alpha = 0.34f), Color.Transparent),
                                                center = Offset(size.width * 0.86f, size.height * 0.14f),
                                                radius = (size.width * 0.48f).coerceAtLeast(1f)
                                            ),
                                            radius = size.width * 0.48f,
                                            center = Offset(size.width * 0.86f, size.height * 0.14f)
                                        )
                                        drawCircle(
                                            brush = Brush.radialGradient(
                                                colors = listOf(tertiary.copy(alpha = 0.22f), Color.Transparent),
                                                center = Offset(size.width * 0.12f, size.height * 0.92f),
                                                radius = (size.width * 0.4f).coerceAtLeast(1f)
                                            ),
                                            radius = size.width * 0.4f,
                                            center = Offset(size.width * 0.12f, size.height * 0.92f)
                                        )
                                    }
                                }
                                HeroCardStyle.AURORA_MESH -> {
                                    drawCircle(
                                        color = Color.White.copy(alpha = 0.14f),
                                        radius = size.width * 0.42f,
                                        center = Offset(size.width * 0.15f, size.height * 0.12f)
                                    )
                                    drawCircle(
                                        color = tertiary.copy(alpha = 0.30f),
                                        radius = size.width * 0.38f,
                                        center = Offset(size.width * 0.92f, size.height * 0.78f)
                                    )
                                }
                                HeroCardStyle.ROYAL_GOLD -> {
                                    if (size.minDimension > 1f) {
                                        drawCircle(
                                            brush = Brush.radialGradient(
                                                colors = listOf(Color(0xFFE2B957).copy(alpha = 0.20f), Color.Transparent),
                                                center = Offset(size.width * 0.88f, size.height * 0.12f),
                                                radius = (size.width * 0.45f).coerceAtLeast(1f)
                                            ),
                                            radius = size.width * 0.45f,
                                            center = Offset(size.width * 0.88f, size.height * 0.12f)
                                        )
                                    }
                                }
                                else -> {
                                    drawCircle(
                                        color = Color.White.copy(alpha = 0.12f),
                                        radius = size.width * 0.36f,
                                        center = Offset(size.width * 0.92f, size.height * 0.08f)
                                    )
                                    drawCircle(
                                        color = tertiary.copy(alpha = 0.22f),
                                        radius = size.width * 0.28f,
                                        center = Offset(size.width * 0.08f, size.height * 0.95f)
                                    )
                                }
                            }
                        }
                        .padding(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        HeroHeaderRow(
                            totalBalanceLabel = s.totalBalance,
                            balanceFormatted = MoneyFormatter.formatBdt(totalBalanceMinor, language),
                            workspaceBadge = workspaceBadge,
                            titleColor = titleTint,
                            balanceColor = balanceTint,
                            badgeBg = if (style == HeroCardStyle.ROYAL_GOLD) Color(0xFFE2B957).copy(alpha = 0.16f) else Color.White.copy(alpha = 0.18f),
                            badgeFg = if (style == HeroCardStyle.ROYAL_GOLD) Color(0xFFF5D06F) else Color.White,
                            badgeBorder = if (style == HeroCardStyle.ROYAL_GOLD) Color(0xFFE2B957).copy(alpha = 0.42f) else Color.White.copy(alpha = 0.25f)
                        )
                        HeroTodayStrip(
                            todayLabel = s.todayLabel,
                            todayIncomeFormatted = "+${MoneyFormatter.formatBdt(todayIncomeMinor, language)}",
                            todayExpenseFormatted = "-${MoneyFormatter.formatBdt(todayExpenseMinor, language)}",
                            bgColor = Color.White.copy(alpha = if (style == HeroCardStyle.MIDNIGHT_GLASS || style == HeroCardStyle.ROYAL_GOLD) 0.08f else 0.13f),
                            borderColor = Color.White.copy(alpha = 0.16f),
                            dotColor = dotAccent,
                            labelColor = Color.White.copy(alpha = 0.92f),
                            incomeColor = incomeTextColor,
                            expenseColor = expenseTextColor
                        )
                        HeroKpiRow(
                            incomeTitle = "$periodLabel ${s.incomeLabel}",
                            incomeFormatted = MoneyFormatter.formatBdt(periodIncomeMinor, language),
                            expenseTitle = "$periodLabel ${s.expenseLabel}",
                            expenseFormatted = MoneyFormatter.formatBdt(periodExpenseMinor, language),
                            cardBg = Color.White.copy(alpha = if (style == HeroCardStyle.MIDNIGHT_GLASS || style == HeroCardStyle.ROYAL_GOLD) 0.09f else 0.16f),
                            borderColor = Color.White.copy(alpha = 0.18f),
                            titleColor = Color.White.copy(alpha = 0.85f),
                            valueColor = Color.White,
                            incomeAccent = incomeTextColor,
                            expenseAccent = expenseTextColor
                        )
                    }
                }
            }
        }
    }
}

private data class HeroPaletteConfig(
    val bgBrush: Brush,
    val border: BorderStroke?,
    val dotAccent: Color,
    val incomeColor: Color,
    val expenseColor: Color,
    val titleColor: Color,
    val balanceColor: Color
)

@Composable
private fun HeroHeaderRow(
    totalBalanceLabel: String,
    balanceFormatted: String,
    workspaceBadge: String,
    titleColor: Color,
    balanceColor: Color,
    badgeBg: Color,
    badgeFg: Color,
    badgeBorder: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = totalBalanceLabel,
                style = MaterialTheme.typography.labelLarge,
                color = titleColor
            )
            Text(
                text = balanceFormatted,
                style = MaterialTheme.typography.displayLarge,
                color = balanceColor,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.testTag("hero_total_balance")
            )
        }
        Spacer(Modifier.width(8.dp))
        Surface(
            color = badgeBg,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, badgeBorder)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    Icons.Filled.AccountBalanceWallet,
                    contentDescription = null,
                    tint = badgeFg,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = workspaceBadge,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = badgeFg,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun HeroTodayStrip(
    todayLabel: String,
    todayIncomeFormatted: String,
    todayExpenseFormatted: String,
    bgColor: Color,
    borderColor: Color,
    dotColor: Color,
    labelColor: Color,
    incomeColor: Color,
    expenseColor: Color
) {
    Surface(
        color = bgColor,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = dotColor,
                    shape = CircleShape,
                    modifier = Modifier.size(8.dp)
                ) {}
                Text(
                    text = todayLabel,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Medium,
                    color = labelColor
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = todayIncomeFormatted,
                    style = MaterialTheme.typography.labelLarge,
                    color = incomeColor,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = todayExpenseFormatted,
                    style = MaterialTheme.typography.labelLarge,
                    color = expenseColor,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun HeroKpiRow(
    incomeTitle: String,
    incomeFormatted: String,
    expenseTitle: String,
    expenseFormatted: String,
    cardBg: Color,
    borderColor: Color,
    titleColor: Color,
    valueColor: Color,
    incomeAccent: Color,
    expenseAccent: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            color = cardBg,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, borderColor),
            modifier = Modifier.weight(1f)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = incomeAccent.copy(alpha = 0.22f),
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Filled.ArrowDownward,
                            contentDescription = incomeTitle,
                            tint = incomeAccent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Column {
                    Text(
                        text = incomeTitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = titleColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = incomeFormatted,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = valueColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        Surface(
            color = cardBg,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, borderColor),
            modifier = Modifier.weight(1f)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = expenseAccent.copy(alpha = 0.22f),
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Filled.ArrowUpward,
                            contentDescription = expenseTitle,
                            tint = expenseAccent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Column {
                    Text(
                        text = expenseTitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = titleColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = expenseFormatted,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = valueColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun CustomBottomNavigationBar(
    style: BottomNavStyle,
    items: List<NavTabSpec>,
    selectedTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    when (style) {
        BottomNavStyle.CLASSIC_M3 -> {
            Column(modifier = modifier) {
                HorizontalDivider(
                    thickness = 0.8.dp,
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                )
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 8.dp
                ) {
                    items.forEach { item ->
                        val isSelected = selectedTab == item.tab
                        val iconScale by animateFloatAsState(
                            targetValue = if (isSelected) 1.14f else 1.0f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium
                            ),
                            label = "classic_scale_${item.tab.name}"
                        )
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = { onSelectTab(item.tab) },
                            icon = {
                                Icon(
                                    imageVector = if (isSelected) item.filledIcon else item.outlinedIcon,
                                    contentDescription = item.label,
                                    modifier = Modifier.scale(iconScale)
                                )
                            },
                            label = {
                                Text(
                                    text = item.label,
                                    maxLines = 1,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                indicatorColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                            ),
                            modifier = Modifier.testTag("nav_${item.tab.name.lowercase()}")
                        )
                    }
                }
            }
        }

        BottomNavStyle.SPOTLIGHT_GLOW -> {
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                SpotlightGlowDock(
                    items = items,
                    selectedIndex = items.indexOfFirst { it.tab == selectedTab }.coerceAtLeast(0),
                    onSelectIndex = { idx -> onSelectTab(items[idx].tab) },
                    isPreview = false
                )
            }
        }

        BottomNavStyle.FLOATING_CAPSULE -> {
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                FloatingCapsuleDock(
                    items = items,
                    selectedIndex = items.indexOfFirst { it.tab == selectedTab }.coerceAtLeast(0),
                    onSelectIndex = { idx -> onSelectTab(items[idx].tab) },
                    isPreview = false
                )
            }
        }

        BottomNavStyle.NEON_BUBBLE_FLOAT -> {
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                NeonBubbleDock(
                    items = items,
                    selectedIndex = items.indexOfFirst { it.tab == selectedTab }.coerceAtLeast(0),
                    onSelectIndex = { idx -> onSelectTab(items[idx].tab) },
                    isPreview = false
                )
            }
        }

        BottomNavStyle.GRADIENT_UNDERLINE_DOCK -> {
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                GradientUnderlineDock(
                    items = items,
                    selectedIndex = items.indexOfFirst { it.tab == selectedTab }.coerceAtLeast(0),
                    onSelectIndex = { idx -> onSelectTab(items[idx].tab) },
                    isPreview = false
                )
            }
        }

        BottomNavStyle.DUAL_TONE_ISLAND -> {
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                DynamicIslandDock(
                    items = items,
                    selectedIndex = items.indexOfFirst { it.tab == selectedTab }.coerceAtLeast(0),
                    onSelectIndex = { idx -> onSelectTab(items[idx].tab) },
                    isPreview = false
                )
            }
        }

        BottomNavStyle.MINIMAL_DOT_STRIP -> {
            MinimalDotStripDock(
                items = items,
                selectedIndex = items.indexOfFirst { it.tab == selectedTab }.coerceAtLeast(0),
                onSelectIndex = { idx -> onSelectTab(items[idx].tab) },
                isPreview = false,
                modifier = modifier
            )
        }
    }
}

@Composable
private fun SpotlightGlowDock(
    items: List<NavTabSpec>,
    selectedIndex: Int,
    onSelectIndex: (Int) -> Unit,
    isPreview: Boolean
) {
    val primary = MaterialTheme.colorScheme.primary
    val glowAccent = lerp(primary, Color.White, 0.22f)
    val animatedIndex by animateFloatAsState(
        targetValue = selectedIndex.toFloat(),
        animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow),
        label = "spotlight_idx"
    )
    val dockHeight = if (isPreview) 54.dp else 66.dp

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(dockHeight)
            .shadow(10.dp, RoundedCornerShape(26.dp), ambientColor = Color.Black.copy(alpha = 0.45f)),
        shape = RoundedCornerShape(26.dp),
        color = Color(0xFF15161B),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    val count = items.size.coerceAtLeast(1)
                    val slotW = size.width / count
                    val centerX = (animatedIndex + 0.5f) * slotW
                    val topBarW = slotW * 0.46f
                    val bottomSpreadW = slotW * 0.92f

                    val conePath = Path().apply {
                        moveTo(centerX - topBarW * 0.48f, 3.dp.toPx())
                        lineTo(centerX + topBarW * 0.48f, 3.dp.toPx())
                        lineTo(centerX + bottomSpreadW * 0.5f, size.height)
                        lineTo(centerX - bottomSpreadW * 0.5f, size.height)
                        close()
                    }
                    drawPath(
                        path = conePath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                glowAccent.copy(alpha = 0.36f),
                                glowAccent.copy(alpha = 0.14f),
                                Color.Transparent
                            )
                        )
                    )
                    drawRoundRect(
                        color = glowAccent,
                        topLeft = Offset(centerX - topBarW / 2f, 0f),
                        size = Size(topBarW, 3.5.dp.toPx()),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )
                }
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEachIndexed { idx, item ->
                    val isSelected = idx == selectedIndex
                    val tint by animateColorAsState(
                        targetValue = if (isSelected) glowAccent else Color(0xFF8C919E),
                        animationSpec = tween(220),
                        label = "spotlight_tint_$idx"
                    )
                    val scale by animateFloatAsState(
                        targetValue = if (isSelected) 1.12f else 1.0f,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                        label = "spotlight_scale_$idx"
                    )
                    val itemModifier = if (isPreview) {
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    } else {
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onSelectIndex(idx) }
                            .testTag("nav_${item.tab.name.lowercase()}")
                    }
                    Column(
                        modifier = itemModifier,
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (isSelected) item.filledIcon else item.outlinedIcon,
                            contentDescription = if (isPreview) null else item.label,
                            tint = tint,
                            modifier = Modifier
                                .size(if (isPreview) 18.dp else 22.dp)
                                .scale(scale)
                        )
                        if (!isPreview) {
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = item.label,
                                fontSize = 10.sp,
                                lineHeight = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color.White else Color(0xFF8C919E),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FloatingCapsuleDock(
    items: List<NavTabSpec>,
    selectedIndex: Int,
    onSelectIndex: (Int) -> Unit,
    isPreview: Boolean
) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val isDark = isSystemInDarkTheme()
    val containerColor = if (isDark) Color(0xFF1D2230) else Color(0xFFFDFDFF)
    val dockHeight = if (isPreview) 54.dp else 68.dp

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(dockHeight)
            .shadow(12.dp, RoundedCornerShape(34.dp), ambientColor = primary.copy(alpha = 0.25f)),
        shape = RoundedCornerShape(34.dp),
        color = containerColor,
        border = BorderStroke(
            1.dp,
            if (isDark) Color.White.copy(alpha = 0.10f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.24f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items.forEachIndexed { idx, item ->
                val isSelected = idx == selectedIndex
                val elevation by animateDpAsState(
                    targetValue = if (isSelected) 8.dp else 0.dp,
                    animationSpec = tween(220),
                    label = "capsule_elev_$idx"
                )
                val pillModifier = if (isPreview) {
                    Modifier
                        .weight(if (isSelected) 1.15f else 1f)
                        .fillMaxHeight()
                } else {
                    Modifier
                        .weight(if (isSelected) 1.18f else 1f)
                        .fillMaxHeight()
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(26.dp))
                        .clickable { onSelectIndex(idx) }
                        .testTag("nav_${item.tab.name.lowercase()}")
                }
                Box(
                    modifier = pillModifier
                        .then(
                            if (isSelected) {
                                Modifier
                                    .shadow(
                                        elevation = elevation,
                                        shape = RoundedCornerShape(26.dp),
                                        ambientColor = primary,
                                        spotColor = primary
                                    )
                                    .background(
                                        brush = Brush.linearGradient(listOf(primary, secondary)),
                                        shape = RoundedCornerShape(26.dp)
                                    )
                            } else {
                                Modifier
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    ) {
                        Icon(
                            imageVector = if (isSelected) item.filledIcon else item.outlinedIcon,
                            contentDescription = if (isPreview) null else item.label,
                            tint = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                            modifier = Modifier.size(if (isPreview) 18.dp else 21.dp)
                        )
                        if (!isPreview) {
                            Spacer(Modifier.height(1.dp))
                            Text(
                                text = item.label,
                                fontSize = 10.sp,
                                lineHeight = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NeonBubbleDock(
    items: List<NavTabSpec>,
    selectedIndex: Int,
    onSelectIndex: (Int) -> Unit,
    isPreview: Boolean
) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val isDark = isSystemInDarkTheme()
    val containerBg = if (isDark) Color(0xFF1A1E2A) else Color.White
    val barHeight = if (isPreview) 54.dp else 66.dp

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = if (isPreview) 6.dp else 8.dp)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(barHeight)
                .shadow(10.dp, RoundedCornerShape(26.dp), ambientColor = primary.copy(alpha = 0.25f)),
            shape = RoundedCornerShape(26.dp),
            color = containerBg,
            border = BorderStroke(
                1.dp,
                if (isDark) Color.White.copy(alpha = 0.1f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)
            )
        ) {}

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(barHeight),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEachIndexed { idx, item ->
                val isSelected = idx == selectedIndex
                val lift by animateDpAsState(
                    targetValue = if (isSelected) (if (isPreview) (-7).dp else (-10).dp) else 0.dp,
                    animationSpec = spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessMediumLow),
                    label = "bubble_lift_$idx"
                )
                val itemModifier = if (isPreview) {
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                } else {
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onSelectIndex(idx) }
                        .testTag("nav_${item.tab.name.lowercase()}")
                }
                Column(
                    modifier = itemModifier,
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .offset(y = lift)
                            .size(
                                if (isSelected) (if (isPreview) 34.dp else 40.dp)
                                else (if (isPreview) 24.dp else 28.dp)
                            )
                            .then(
                                if (isSelected) {
                                    Modifier
                                        .shadow(
                                            elevation = 8.dp,
                                            shape = CircleShape,
                                            ambientColor = primary,
                                            spotColor = primary
                                        )
                                        .background(
                                            Brush.linearGradient(listOf(primary, secondary)),
                                            CircleShape
                                        )
                                        .border(2.dp, containerBg, CircleShape)
                                } else Modifier
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isSelected) item.filledIcon else item.outlinedIcon,
                            contentDescription = if (isPreview) null else item.label,
                            tint = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                            modifier = Modifier.size(if (isPreview) 16.dp else 20.dp)
                        )
                    }
                    if (!isPreview) {
                        Text(
                            text = item.label,
                            fontSize = 10.sp,
                            lineHeight = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.offset(y = if (isSelected) (-4).dp else 0.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GradientUnderlineDock(
    items: List<NavTabSpec>,
    selectedIndex: Int,
    onSelectIndex: (Int) -> Unit,
    isPreview: Boolean
) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val isDark = isSystemInDarkTheme()
    val containerBg = if (isDark) Color(0xFF171B24) else Color.White
    val animatedIndex by animateFloatAsState(
        targetValue = selectedIndex.toFloat(),
        animationSpec = spring(dampingRatio = 0.76f, stiffness = Spring.StiffnessMediumLow),
        label = "underline_idx"
    )
    val dockHeight = if (isPreview) 54.dp else 66.dp

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(dockHeight)
            .shadow(10.dp, RoundedCornerShape(24.dp), ambientColor = Color.Black.copy(alpha = 0.16f)),
        shape = RoundedCornerShape(24.dp),
        color = containerBg,
        border = BorderStroke(
            1.dp,
            if (isDark) Color.White.copy(alpha = 0.10f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    val count = items.size.coerceAtLeast(1)
                    val slotW = size.width / count
                    val centerX = (animatedIndex + 0.5f) * slotW
                    val barW = slotW * 0.52f
                    val barH = 4.dp.toPx()

                    if (slotW > 2f && size.height > 2f) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(primary.copy(alpha = 0.22f), Color.Transparent),
                                center = Offset(centerX, size.height * 0.65f),
                                radius = (slotW * 0.6f).coerceAtLeast(1f)
                            ),
                            radius = slotW * 0.6f,
                            center = Offset(centerX, size.height * 0.65f)
                        )
                    }
                    drawRoundRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(primary, secondary),
                            startX = centerX - barW / 2f,
                            endX = centerX + barW / 2f
                        ),
                        topLeft = Offset(centerX - barW / 2f, size.height - barH),
                        size = Size(barW, barH),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )
                }
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEachIndexed { idx, item ->
                    val isSelected = idx == selectedIndex
                    val tint by animateColorAsState(
                        targetValue = if (isSelected) primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.68f),
                        animationSpec = tween(220),
                        label = "underline_tint_$idx"
                    )
                    val scale by animateFloatAsState(
                        targetValue = if (isSelected) 1.12f else 1.0f,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                        label = "underline_scale_$idx"
                    )
                    val itemModifier = if (isPreview) {
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    } else {
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onSelectIndex(idx) }
                            .testTag("nav_${item.tab.name.lowercase()}")
                    }
                    Column(
                        modifier = itemModifier,
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (isSelected) item.filledIcon else item.outlinedIcon,
                            contentDescription = if (isPreview) null else item.label,
                            tint = tint,
                            modifier = Modifier
                                .size(if (isPreview) 18.dp else 22.dp)
                                .scale(scale)
                        )
                        if (!isPreview) {
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = item.label,
                                fontSize = 10.sp,
                                lineHeight = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = tint,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DynamicIslandDock(
    items: List<NavTabSpec>,
    selectedIndex: Int,
    onSelectIndex: (Int) -> Unit,
    isPreview: Boolean
) {
    val primary = MaterialTheme.colorScheme.primary
    val accent = lerp(primary, Color.White, 0.2f)
    val dockHeight = if (isPreview) 52.dp else 64.dp

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(dockHeight)
            .shadow(12.dp, RoundedCornerShape(34.dp), ambientColor = Color.Black.copy(alpha = 0.45f)),
        shape = RoundedCornerShape(34.dp),
        color = Color(0xFF12141A),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.10f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items.forEachIndexed { idx, item ->
                val isSelected = idx == selectedIndex
                val weightVal by animateFloatAsState(
                    targetValue = if (isSelected) 1.78f else 0.9f,
                    animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow),
                    label = "island_weight_$idx"
                )
                val itemModifier = if (isPreview) {
                    Modifier
                        .weight(weightVal)
                        .fillMaxHeight()
                } else {
                    Modifier
                        .weight(weightVal)
                        .fillMaxHeight()
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(28.dp))
                        .clickable { onSelectIndex(idx) }
                        .testTag("nav_${item.tab.name.lowercase()}")
                }
                Box(
                    modifier = itemModifier
                        .then(
                            if (isSelected) {
                                Modifier
                                    .background(
                                        color = primary.copy(alpha = 0.24f),
                                        shape = RoundedCornerShape(28.dp)
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = accent.copy(alpha = 0.45f),
                                        shape = RoundedCornerShape(28.dp)
                                    )
                            } else Modifier
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 6.dp)
                    ) {
                        Icon(
                            imageVector = if (isSelected) item.filledIcon else item.outlinedIcon,
                            contentDescription = if (isPreview) null else item.label,
                            tint = if (isSelected) accent else Color(0xFF9499A8),
                            modifier = Modifier.size(if (isPreview) 17.dp else 21.dp)
                        )
                        AnimatedVisibility(
                            visible = isSelected,
                            enter = fadeIn(tween(180)),
                            exit = fadeOut(tween(120))
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = item.label,
                                    fontSize = if (isPreview) 10.sp else 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MinimalDotStripDock(
    items: List<NavTabSpec>,
    selectedIndex: Int,
    onSelectIndex: (Int) -> Unit,
    isPreview: Boolean,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val animatedIndex by animateFloatAsState(
        targetValue = selectedIndex.toFloat(),
        animationSpec = spring(dampingRatio = 0.74f, stiffness = Spring.StiffnessMediumLow),
        label = "dot_idx"
    )
    val barHeight = if (isPreview) 52.dp else 64.dp

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (isPreview) Modifier.clip(RoundedCornerShape(16.dp))
                else Modifier
            ),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 3.dp,
        border = if (isPreview) BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)) else null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (isPreview) Modifier else Modifier.windowInsetsPadding(WindowInsets.navigationBars))
        ) {
            if (!isPreview) {
                HorizontalDivider(
                    thickness = 0.8.dp,
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.20f)
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(barHeight)
                    .drawBehind {
                        val count = items.size.coerceAtLeast(1)
                        val slotW = size.width / count
                        val centerX = (animatedIndex + 0.5f) * slotW
                        val dotRadius = if (isPreview) 3.dp.toPx() else 3.5.dp.toPx()
                        val dotY = size.height - (if (isPreview) 7.dp.toPx() else 8.dp.toPx())
                        drawCircle(
                            color = primary.copy(alpha = 0.24f),
                            radius = dotRadius * 2.1f,
                            center = Offset(centerX, dotY)
                        )
                        drawCircle(
                            color = primary,
                            radius = dotRadius,
                            center = Offset(centerX, dotY)
                        )
                    }
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items.forEachIndexed { idx, item ->
                        val isSelected = idx == selectedIndex
                        val tint by animateColorAsState(
                            targetValue = if (isSelected) primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.62f),
                            animationSpec = tween(200),
                            label = "dot_tint_$idx"
                        )
                        val itemModifier = if (isPreview) {
                            Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        } else {
                            Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onSelectIndex(idx) }
                                .testTag("nav_${item.tab.name.lowercase()}")
                        }
                        Column(
                            modifier = itemModifier.padding(bottom = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = if (isSelected) item.filledIcon else item.outlinedIcon,
                                contentDescription = if (isPreview) null else item.label,
                                tint = tint,
                                modifier = Modifier.size(if (isPreview) 18.dp else 22.dp)
                            )
                            if (!isPreview) {
                                Spacer(Modifier.height(1.dp))
                                Text(
                                    text = item.label,
                                    fontSize = 10.sp,
                                    lineHeight = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = tint,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HeroCardStylePicker(
    selected: HeroCardStyle,
    language: AppLanguage,
    onSelect: (HeroCardStyle) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalStrings.current
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = s.heroCardStyleLabel,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = s.tapPreviewToApplyHint,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        HeroCardStyle.entries.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                pair.forEach { style ->
                    HeroStylePreviewCard(
                        style = style,
                        isSelected = style == selected,
                        language = language,
                        onClick = { onSelect(style) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (pair.size == 1) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun HeroStylePreviewCard(
    style: HeroCardStyle,
    isSelected: Boolean,
    language: AppLanguage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalStrings.current
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val tertiary = MaterialTheme.colorScheme.tertiary

    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("hero_style_${style.wire}"),
        shape = RoundedCornerShape(18.dp),
        color = if (isSelected) primary.copy(alpha = 0.09f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.32f),
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)
        )
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Miniature visual hero preview
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .then(
                        when (style) {
                            HeroCardStyle.GRADIENT_WAVE -> Modifier.background(
                                Brush.linearGradient(listOf(primary, secondary))
                            )
                            HeroCardStyle.MIDNIGHT_GLASS -> Modifier
                                .background(Brush.linearGradient(listOf(Color(0xFF0F172A), Color(0xFF1E293B))))
                                .border(1.dp, primary.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                            HeroCardStyle.AURORA_MESH -> Modifier.background(
                                Brush.linearGradient(
                                    listOf(
                                        lerp(primary, Color(0xFF1E1B4B), 0.35f),
                                        lerp(tertiary, secondary, 0.45f)
                                    )
                                )
                            )
                            HeroCardStyle.MINIMAL_LEDGER -> Modifier
                                .background(MaterialTheme.colorScheme.surface)
                                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                            HeroCardStyle.ROYAL_GOLD -> Modifier
                                .background(Brush.linearGradient(listOf(Color(0xFF1A1512), Color(0xFF2B2118))))
                                .border(1.dp, Color(0xFFE2B957).copy(alpha = 0.7f), RoundedCornerShape(12.dp))
                            HeroCardStyle.SPLIT_DUOTONE -> Modifier
                                .background(MaterialTheme.colorScheme.surface)
                                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                        }
                    )
            ) {
                when (style) {
                    HeroCardStyle.MINIMAL_LEDGER -> {
                        Row(modifier = Modifier.fillMaxSize()) {
                            Box(
                                modifier = Modifier
                                    .width(4.dp)
                                    .fillMaxHeight()
                                    .background(primary)
                            )
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(8.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    MoneyFormatter.formatBdt(2450000L, language),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Box(
                                        Modifier
                                            .weight(1f)
                                            .height(14.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(IncomeGreen.copy(alpha = 0.18f))
                                    )
                                    Box(
                                        Modifier
                                            .weight(1f)
                                            .height(14.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(ExpenseCoral.copy(alpha = 0.18f))
                                    )
                                }
                            }
                        }
                    }
                    HeroCardStyle.SPLIT_DUOTONE -> {
                        Column(modifier = Modifier.fillMaxSize()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .background(Brush.linearGradient(listOf(primary, secondary)))
                                    .padding(horizontal = 8.dp, vertical = 5.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Text(
                                    MoneyFormatter.formatBdt(2450000L, language),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(0.75f)
                                    .padding(horizontal = 8.dp, vertical = 5.dp),
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    Modifier
                                        .weight(1f)
                                        .height(12.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(IncomeGreen.copy(alpha = 0.2f))
                                )
                                Box(
                                    Modifier
                                        .weight(1f)
                                        .height(12.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(ExpenseCoral.copy(alpha = 0.2f))
                                )
                            }
                        }
                    }
                    else -> {
                        val textColor = if (style == HeroCardStyle.ROYAL_GOLD) Color(0xFFFFF5D6) else Color.White
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(8.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                MoneyFormatter.formatBdt(2450000L, language),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = textColor
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Box(
                                    Modifier
                                        .weight(1f)
                                        .height(14.dp)
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(Color.White.copy(alpha = 0.20f))
                                )
                                Box(
                                    Modifier
                                        .weight(1f)
                                        .height(14.dp)
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(Color.White.copy(alpha = 0.20f))
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (language == AppLanguage.BN) style.nameBn else style.nameEn,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSelected) primary else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = s.activeStyleBadge,
                        tint = primary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun BottomNavStylePicker(
    selected: BottomNavStyle,
    language: AppLanguage,
    onSelect: (BottomNavStyle) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalStrings.current
    val previewTabs = listOf(
        NavTabSpec(MainTab.HOME, s.navHome, Icons.Filled.Home, Icons.Filled.Home),
        NavTabSpec(MainTab.TRANSACTIONS, s.navTransactions, Icons.AutoMirrored.Filled.ReceiptLong, Icons.AutoMirrored.Filled.ReceiptLong),
        NavTabSpec(MainTab.BUDGET, s.navBudget, Icons.Filled.PieChart, Icons.Filled.PieChart),
        NavTabSpec(MainTab.REPORTS, s.navReports, Icons.Filled.Analytics, Icons.Filled.Analytics),
        NavTabSpec(MainTab.SETTINGS, s.navSettings, Icons.Filled.Settings, Icons.Filled.Settings)
    )
    val primary = MaterialTheme.colorScheme.primary

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = s.bottomNavStyleLabel,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Surface(
                color = primary.copy(alpha = 0.12f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = s.livePreviewLabel,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = primary,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }

        BottomNavStyle.entries.forEach { style ->
            val isSelected = style == selected
            val activePreviewIndex = when (style) {
                BottomNavStyle.CLASSIC_M3 -> 0
                BottomNavStyle.SPOTLIGHT_GLOW -> 1
                BottomNavStyle.FLOATING_CAPSULE -> 2
                BottomNavStyle.NEON_BUBBLE_FLOAT -> 1
                BottomNavStyle.GRADIENT_UNDERLINE_DOCK -> 3
                BottomNavStyle.DUAL_TONE_ISLAND -> 0
                BottomNavStyle.MINIMAL_DOT_STRIP -> 2
            }
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { onSelect(style) }
                    .testTag("nav_style_${style.wire}"),
                shape = RoundedCornerShape(18.dp),
                color = if (isSelected) primary.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f),
                border = BorderStroke(
                    width = if (isSelected) 2.dp else 1.dp,
                    color = if (isSelected) primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (language == AppLanguage.BN) style.nameBn else style.nameEn,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                            color = if (isSelected) primary else MaterialTheme.colorScheme.onSurface
                        )
                        if (isSelected) {
                            Surface(
                                color = primary,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = s.activeStyleBadge,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    // Live miniature preview of this bottom navigator style
                    when (style) {
                        BottomNavStyle.CLASSIC_M3 -> {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    previewTabs.forEachIndexed { idx, tab ->
                                        val act = idx == activePreviewIndex
                                        Box(
                                            modifier = Modifier.weight(1f),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(12.dp),
                                                color = if (act) primary else Color.Transparent,
                                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
                                            ) {
                                                Icon(
                                                    imageVector = tab.filledIcon,
                                                    contentDescription = null,
                                                    tint = if (act) Color.White else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                                                    modifier = Modifier
                                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                                        .size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        BottomNavStyle.SPOTLIGHT_GLOW -> SpotlightGlowDock(
                            items = previewTabs,
                            selectedIndex = activePreviewIndex,
                            onSelectIndex = {},
                            isPreview = true
                        )
                        BottomNavStyle.FLOATING_CAPSULE -> FloatingCapsuleDock(
                            items = previewTabs,
                            selectedIndex = activePreviewIndex,
                            onSelectIndex = {},
                            isPreview = true
                        )
                        BottomNavStyle.NEON_BUBBLE_FLOAT -> NeonBubbleDock(
                            items = previewTabs,
                            selectedIndex = activePreviewIndex,
                            onSelectIndex = {},
                            isPreview = true
                        )
                        BottomNavStyle.GRADIENT_UNDERLINE_DOCK -> GradientUnderlineDock(
                            items = previewTabs,
                            selectedIndex = activePreviewIndex,
                            onSelectIndex = {},
                            isPreview = true
                        )
                        BottomNavStyle.DUAL_TONE_ISLAND -> DynamicIslandDock(
                            items = previewTabs,
                            selectedIndex = activePreviewIndex,
                            onSelectIndex = {},
                            isPreview = true
                        )
                        BottomNavStyle.MINIMAL_DOT_STRIP -> MinimalDotStripDock(
                            items = previewTabs,
                            selectedIndex = activePreviewIndex,
                            onSelectIndex = {},
                            isPreview = true
                        )
                    }
                }
            }
        }
    }
}
